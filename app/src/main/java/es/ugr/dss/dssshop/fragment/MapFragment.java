package es.ugr.dss.dssshop.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import org.osmdroid.config.Configuration;
import org.osmdroid.config.IConfigurationProvider;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.CopyrightOverlay;
import org.osmdroid.views.overlay.Marker;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Warehouse;
import es.ugr.dss.dssshop.util.MapFormat;
import es.ugr.dss.dssshop.util.Notifier;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Pestaña Almacenes. Muestra un mapa de OpenStreetMap con los almacenes como pines rojos y tu
 * ubicación GPS, y escribe la distancia en línea recta hasta el almacén elegido con los botones
 * o, si no hay ninguno, hasta el más cercano. Al elegir un almacén el mapa se centra en su pin. El botón Cómo llegar abre la aplicación de mapas
 * del móvil con las indicaciones hasta ese almacén. Solo escucha la ubicación mientras la
 * pestaña está visible, y el permiso se pide la primera vez que se abre.
 *
 * El código está agrupado por tecnología, y cada bloque lo indica con un encabezado.
 * Pantalla y selección de almacén, osmdroid (librería que dibuja el mapa con las teselas de
 * OpenStreetMap) y ubicación de Android (LocationManager).
 * */
public class MapFragment extends Fragment {

    // ==========================================================================
    // PANTALLA Y SELECCIÓN DE ALMACÉN
    // Vistas del fragment y almacén que el usuario ha elegido como destino.
    // ==========================================================================

    private TextView txtStatus;
    private ChipGroup chipWarehouses;

    // Almacenes que dio el servidor, vacía hasta que llega la respuesta
    private final List<Warehouse> warehouses = new ArrayList<>();
    private Call<List<Warehouse>> warehousesCall;

    // Destino, y null significa el almacén más cercano al origen
    private Warehouse selectedWarehouse;

    // ==========================================================================
    // OSMDROID (mapa de OpenStreetMap)
    // MapView y marcadores. Los datos y las teselas son de OpenStreetMap.
    // ==========================================================================

    private MapView map;
    private final List<Marker> warehouseMarkers = new ArrayList<>();
    private Marker originMarker;

    // Último almacén en el que se centró el mapa, para que las posiciones nuevas del GPS no lo muevan
    private Warehouse centeredOn;

    // ==========================================================================
    // UBICACIÓN DE ANDROID (LocationManager)
    // Permiso y escucha del GPS o la red.
    // ==========================================================================

    private LocationManager locationManager;
    private boolean listening;
    private boolean permissionAsked;

    // Origen, que es la última ubicación GPS conocida
    private Location userLocation;

    private final ActivityResultLauncher<String[]> permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                if (hasLocationPermission()) {
                    startLocation();
                } else if (txtStatus != null) {
                    txtStatus.setText("Sin permiso de ubicación. Actívalo en los Ajustes del móvil para ver la distancia");
                }
            });

    private final LocationListener listener = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location location) {
            userLocation = location;
            refresh();
        }

        @SuppressWarnings("deprecation")
        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) { }

        @Override
        public void onProviderEnabled(@NonNull String provider) { }

        @Override
        public void onProviderDisabled(@NonNull String provider) { }
    };

    // ==========================================================================
    // CICLO DE VIDA DEL FRAGMENT
    // ==========================================================================

    public MapFragment() {
        super(R.layout.fragment_map);
    }

    /**
     * Configura osmdroid antes de crear el MapView. La caché va a la carpeta de caché
     * de la app (no hace falta permiso de almacenamiento) y el servidor de teselas de
     * OpenStreetMap exige un User-Agent que identifique la app.
     * */
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        IConfigurationProvider config = Configuration.getInstance();
        config.load(context, context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE));
        File base = new File(context.getCacheDir(), "osmdroid");
        config.setOsmdroidBasePath(base);
        config.setOsmdroidTileCache(new File(base, "tiles"));
        config.setUserAgentValue(context.getPackageName());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        locationManager = (LocationManager) requireContext().getSystemService(Context.LOCATION_SERVICE);
        txtStatus = view.findViewById(R.id.txtMapStatus);
        chipWarehouses = view.findViewById(R.id.chipWarehouses);

        setUpMap(view);
        setUpWarehouseButtons();
        view.findViewById(R.id.btnDirections).setOnClickListener(v -> openDirections());

        txtStatus.setText(R.string.map_hint);
        loadWarehouses();
    }

    /**
     * Reanuda el mapa y empieza a escuchar la ubicación si la pestaña está visible.
     * */
    @Override
    public void onResume() {
        super.onResume();
        map.onResume();
        // Los fragments ocultos también reciben onResume, así que solo se actúa si se ven
        if (!isHidden()) {
            startLocation();
        }
    }

    /**
     * Deja de escuchar la ubicación y pausa el mapa.
     * */
    @Override
    public void onPause() {
        stopLocation();
        map.onPause();
        super.onPause();
    }

    /**
     * Escucha la ubicación solo mientras la pestaña está visible.
     * */
    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (hidden) {
            stopLocation();
        } else {
            startLocation();
            // Si la primera carga falló, se reintenta al volver a la pestaña
            if (warehouses.isEmpty()) {
                loadWarehouses();
            }
        }
    }

    /**
     * Cancela las peticiones pendientes y libera el mapa.
     * */
    @Override
    public void onDestroyView() {
        if (warehousesCall != null) {
            warehousesCall.cancel();
            warehousesCall = null;
        }
        warehouses.clear();
        map.onDetach();
        map = null;
        originMarker = null;
        centeredOn = null;
        warehouseMarkers.clear();
        super.onDestroyView();
    }

    // ==========================================================================
    // PANTALLA Y SELECCIÓN DE ALMACÉN
    // Botones por almacén, cuál es el destino y cálculos de cercanía.
    // ==========================================================================

    /**
     * Descarga los almacenes del servidor y, al llegar, crea sus botones y sus pines.
     * */
    private void loadWarehouses() {
        if (warehousesCall != null) {
            return;
        }
        warehousesCall = ApiClient.getProductApi().getWarehouses();
        warehousesCall.enqueue(new Callback<List<Warehouse>>() {

            @Override
            public void onResponse(@NonNull Call<List<Warehouse>> call,
                                   @NonNull Response<List<Warehouse>> response) {
                warehousesCall = null;
                if (map == null) {
                    return;
                }
                if (!response.isSuccessful() || response.body() == null) {
                    Notifier.error(getView(), "Error del servidor, HTTP " + response.code());
                    return;
                }
                warehouses.clear();
                warehouses.addAll(response.body());
                showWarehouses();
            }

            @Override
            public void onFailure(@NonNull Call<List<Warehouse>> call, @NonNull Throwable t) {
                warehousesCall = null;
                if (!call.isCanceled()) {
                    Notifier.error(getView(), "Error de conexión, " + t.getMessage());
                }
            }
        });
    }

    /** Dibuja los botones y los pines de los almacenes que ha dado el servidor. */
    private void showWarehouses() {
        chipWarehouses.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (int i = 0; i < warehouses.size(); i++) {
            Chip chip = (Chip) inflater.inflate(R.layout.item_warehouse_chip, chipWarehouses, false);
            chip.setId(View.generateViewId());
            // Los ids cambian entre ejecuciones, así que Android no debe restaurar qué chip estaba marcado
            chip.setSaveEnabled(false);
            chip.setText(warehouses.get(i).getName());
            chip.setTag(i);
            chipWarehouses.addView(chip);
        }
        addWarehouseMarkers();
        map.invalidate();
        refresh();
    }

    /** Escucha qué botón de almacén se marca, y si se desmarca vuelve a ser el más cercano. */
    private void setUpWarehouseButtons() {
        chipWarehouses.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                // Se ha desmarcado, así que vuelve a ser el almacén más cercano
                selectedWarehouse = null;
                refresh();
                Warehouse target = currentTarget();
                if (target != null) {
                    centerOn(target);
                }
                return;
            }
            int index = (Integer) group.findViewById(checkedIds.get(0)).getTag();
            onWarehouseChosen(index);
        });
    }

    /**
     * Elige un almacén como destino y centra el mapa en su pin. Si ya se conoce la ubicación del
     * usuario actualiza la distancia, y si no, pide activarla.
     * */
    private void onWarehouseChosen(int index) {
        selectedWarehouse = warehouses.get(index);
        warehouseMarkers.get(index).showInfoWindow();
        centerOn(selectedWarehouse);
        if (currentOrigin() == null) {
            txtStatus.setText(String.format(Locale.getDefault(),
                    "%s (%s). Activa tu ubicación para ver la distancia",
                    selectedWarehouse.getName(), selectedWarehouse.getCity()));
        } else {
            refresh();
        }
    }

    /**
     * Pone al día el marcador de origen y la distancia hasta el almacén de destino. El mapa solo se
     * centra cuando el destino cambia, para que las posiciones nuevas del GPS no lo muevan.
     * */
    private void refresh() {
        if (map == null) {
            return;
        }
        GeoPoint origin = currentOrigin();
        updateOriginMarker(origin);
        map.invalidate();
        if (origin == null) {
            if (selectedWarehouse == null) {
                txtStatus.setText(R.string.map_hint);
            }
            return;
        }

        Warehouse target = currentTarget();
        if (target == null) {
            return;
        }
        showDistance(origin, target);
        if (target != centeredOn) {
            centerOn(target);
        }
    }

    /**
     * El almacén de destino, que es el elegido con los botones o, si no hay ninguno, el más cercano
     * al origen. Devuelve null si no hay ninguno elegido y se desconoce el origen, o si aún no han
     * llegado los almacenes.
     * */
    @Nullable
    private Warehouse currentTarget() {
        if (selectedWarehouse != null) {
            return selectedWarehouse;
        }
        GeoPoint origin = currentOrigin();
        return origin == null ? null : nearestTo(origin);
    }

    /**
     * Abre la aplicación de mapas del móvil con las indicaciones en coche hasta el almacén de destino.
     * */
    private void openDirections() {
        Warehouse target = currentTarget();
        if (target == null) {
            Notifier.error(getView(), "Elige un almacén o activa tu ubicación para ver cómo llegar");
            return;
        }
        Uri uri = Uri.parse(String.format(Locale.US,
                "https://www.google.com/maps/dir/?api=1&destination=%f,%f&travelmode=driving",
                target.getLatitude(), target.getLongitude()));
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException e) {
            Notifier.error(getView(), "No hay ninguna aplicación que pueda mostrar las indicaciones");
        }
    }

    /**
     * Escribe la distancia en línea recta hasta el almacén de destino.
     * */
    private void showDistance(GeoPoint origin, Warehouse target) {
        GeoPoint destination = new GeoPoint(target.getLatitude(), target.getLongitude());
        txtStatus.setText(String.format(Locale.getDefault(), "%s (%s) · %s en línea recta",
                target.getName(), target.getCity(), MapFormat.distance(distanceMeters(origin, destination))));
    }

    /**
     * Devuelve el almacén más cercano al punto indicado, o null si no hay almacenes.
     * */
    @Nullable
    private Warehouse nearestTo(GeoPoint origin) {
        Warehouse nearest = null;
        double best = Double.MAX_VALUE;
        for (Warehouse w : warehouses) {
            double d = distanceMeters(origin, new GeoPoint(w.getLatitude(), w.getLongitude()));
            if (d < best) {
                best = d;
                nearest = w;
            }
        }
        return nearest;
    }

    /**
     * Distancia en metros entre dos puntos.
     * */
    private static double distanceMeters(GeoPoint a, GeoPoint b) {
        float[] result = new float[1];
        Location.distanceBetween(a.getLatitude(), a.getLongitude(),
                b.getLatitude(), b.getLongitude(), result);
        return result[0];
    }

    // ==========================================================================
    // OSMDROID (mapa de OpenStreetMap)
    // Todo lo que usa MapView y Marker.
    // ==========================================================================

    /**
     * Crea el mapa, centrado en Granada hasta que se elija un almacén.
     * */
    private void setUpMap(View view) {
        map = view.findViewById(R.id.mapView);
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);
        map.getController().setZoom(12.0);
        map.getController().setCenter(new GeoPoint(37.19, -3.61));
    }

    /**
     * Pone un pin rojo en cada almacén, quitando antes los que hubiera.
     * */
    private void addWarehouseMarkers() {
        map.getOverlays().removeAll(warehouseMarkers);
        warehouseMarkers.clear();
        for (Warehouse w : warehouses) {
            Marker marker = new Marker(map);
            marker.setPosition(new GeoPoint(w.getLatitude(), w.getLongitude()));
            marker.setIcon(ContextCompat.getDrawable(requireContext(), R.drawable.ic_warehouse_pin));
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setTitle(w.getName());
            marker.setSnippet(w.getCity());
            map.getOverlays().add(marker);
            warehouseMarkers.add(marker);
        }
    }

    /**
     * Coloca, actualiza o quita el marcador de origen según haya o no origen.
     * */
    private void updateOriginMarker(@Nullable GeoPoint origin) {
        if (origin == null) {
            if (originMarker != null) {
                map.getOverlays().remove(originMarker);
                originMarker = null;
            }
            return;
        }
        if (originMarker == null) {
            originMarker = new Marker(map);
            originMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
            map.getOverlays().add(originMarker);
        }
        originMarker.setTitle("Tu ubicación");
        originMarker.setIcon(ContextCompat.getDrawable(requireContext(),
                android.R.drawable.ic_menu_mylocation));
        originMarker.setPosition(origin);
    }

    /**
     * Centra el mapa en el pin del almacén indicado.
     * */
    private void centerOn(Warehouse warehouse) {
        centeredOn = warehouse;
        map.getController().setZoom(15.0);
        map.getController().setCenter(new GeoPoint(warehouse.getLatitude(), warehouse.getLongitude()));
    }

    // ==========================================================================
    // UBICACIÓN DE ANDROID (LocationManager)
    // ==========================================================================

    /**
     * Indica si la app tiene permiso de ubicación, ya sea precisa o aproximada.
     * */
    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Pide al usuario el permiso de ubicación.
     * */
    private void requestLocationPermission() {
        permissionLauncher.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION});
    }

    /**
     * Empieza a escuchar el GPS y la red. Si falta el permiso lo pide una sola vez al abrir la pestaña.
     * */
    @SuppressLint("MissingPermission") // se comprueba en hasLocationPermission()
    private void startLocation() {
        if (listening || map == null) {
            return;
        }
        if (!hasLocationPermission()) {
            // Se pide una sola vez al abrir la pestaña
            if (!isHidden() && !permissionAsked) {
                permissionAsked = true;
                requestLocationPermission();
            }
            return;
        }

        boolean any = false;
        for (String provider : new String[]{LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER}) {
            if (locationManager.isProviderEnabled(provider)) {
                any = true;
                locationManager.requestLocationUpdates(provider, 5000, 10, listener);
                Location last = locationManager.getLastKnownLocation(provider);
                if (last != null && (userLocation == null || last.getTime() > userLocation.getTime())) {
                    userLocation = last;
                }
            }
        }
        listening = any;
        if (!any) {
            txtStatus.setText("Activa la ubicación del dispositivo");
        } else if (userLocation != null) {
            refresh();
        } else if (currentOrigin() == null) {
            txtStatus.setText("Buscando tu ubicación…");
        }
    }

    /**
     * Deja de escuchar la ubicación.
     * */
    private void stopLocation() {
        if (listening) {
            locationManager.removeUpdates(listener);
            listening = false;
        }
    }

    /**
     * El origen de la distancia, que es la última ubicación GPS conocida o null si aún no se tiene.
     * */
    @Nullable
    private GeoPoint currentOrigin() {
        if (userLocation == null) {
            return null;
        }
        return new GeoPoint(userLocation.getLatitude(), userLocation.getLongitude());
    }
}
