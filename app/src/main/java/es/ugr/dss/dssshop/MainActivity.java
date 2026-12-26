package es.ugr.dss.dssshop;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import es.ugr.dss.dssshop.fragment.AdminFragment;
import es.ugr.dss.dssshop.fragment.CartFragment;
import es.ugr.dss.dssshop.fragment.CatalogFragment;
import es.ugr.dss.dssshop.fragment.MapFragment;

public class MainActivity extends AppCompatActivity {

    private static final String TAG_CATALOG = "catalog";
    private static final String TAG_CART = "cart";
    private static final String TAG_MAP = "map";
    private static final String TAG_ADMIN = "admin";
    private static final String[] TAGS = {TAG_CATALOG, TAG_CART, TAG_MAP, TAG_ADMIN};

    /**
     * Prepara la pantalla principal. Ajusta los margenes a las barras del sistema,
     * crea las cuatro pestañas y conecta la barra inferior para cambiar entre ellas.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Ajuste de los margenes de la aplicacion a las barras del sistema y al teclado
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return windowInsets;
        });

        // Creacion de los 4 fragments principales (solo al arrancar, porque al girar Android los restaura)
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .add(R.id.fragmentContainer, new CatalogFragment(), TAG_CATALOG)
                    .add(R.id.fragmentContainer, new CartFragment(), TAG_CART)
                    .add(R.id.fragmentContainer, new MapFragment(), TAG_MAP)
                    .add(R.id.fragmentContainer, new AdminFragment(), TAG_ADMIN)
                    .commitNow();
            showOnly(TAG_CATALOG);
        }

        // Cada boton de la barra inferior muestra su fragment y oculta los demas
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_catalog) {
                showOnly(TAG_CATALOG);
            } else if (id == R.id.nav_cart) {
                showOnly(TAG_CART);
            } else if (id == R.id.nav_map) {
                showOnly(TAG_MAP);
            } else if (id == R.id.nav_admin) {
                showOnly(TAG_ADMIN);
            } else {
                return false;
            }
            return true;
        });
    }

    /**
     * Muestra el fragment cuya etiqueta se indica y oculta los otros tres.
     * Se usa show/hide en lugar de replace para no destruir los fragments,
     * asi el carrito y el mapa conservan su estado al cambiar de pestaña.
     *
     * @param visibleTag etiqueta del fragment que debe quedar visible (TAG_CATALOG, TAG_CART, TAG_MAP o TAG_ADMIN)
     */
    private void showOnly(String visibleTag) {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction tx = fm.beginTransaction();
        for (String tag : TAGS) {
            Fragment fragment = fm.findFragmentByTag(tag);
            // Si el fragment aun no existe, se ignora
            if (fragment == null) {
                continue;
            }
            if (tag.equals(visibleTag)) {
                tx.show(fragment);
            } else {
                tx.hide(fragment);
            }
        }
        tx.commit();
    }
}
