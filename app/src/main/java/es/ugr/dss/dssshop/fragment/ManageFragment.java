package es.ugr.dss.dssshop.fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.adapter.ManageProductAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.session.SessionManager;
import es.ugr.dss.dssshop.util.Notifier;
import es.ugr.dss.dssshop.util.ProductDialog;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Pantalla de gestión, con la sesión iniciada. Según los roles que devolvió el servidor
 * permite el alta y la edición de productos (ADMIN y MANAGER) y el borrado (solo ADMIN).
 * Alta y edición usan el mismo modal (ProductDialog).
 *
 * Ocultar botones solo es comodidad. La seguridad real está en el servidor,
 * que responde 401 o 403 aunque alguien intentara saltarse la interfaz.
 */
public class ManageFragment extends Fragment {

    private final SessionManager session = SessionManager.getInstance();

    private View btnAddProduct;
    private TextView txtAdminUser;
    private TextView txtNoPermission;
    private TextView txtListTitle;
    private RecyclerView recyclerManage;

    public ManageFragment() {
        super(R.layout.fragment_manage);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        btnAddProduct = view.findViewById(R.id.btnAddProduct);
        txtAdminUser = view.findViewById(R.id.txtAdminUser);
        txtNoPermission = view.findViewById(R.id.txtNoPermission);
        txtListTitle = view.findViewById(R.id.txtListTitle);
        recyclerManage = view.findViewById(R.id.recyclerManage);

        recyclerManage.setLayoutManager(new LinearLayoutManager(requireContext()));

        // Sin producto previo (null) el modal crea uno nuevo
        btnAddProduct.setOnClickListener(v ->
                ProductDialog.show(requireContext(), null, this::createProduct));
        view.findViewById(R.id.btnLogout).setOnClickListener(v -> logout());

        refresh();
    }

    /**
     * Ajusta la pantalla a los roles de la sesión y recarga la lista. La llama AdminFragment.
     * */
    public void refresh() {
        if (getView() == null || !session.isLoggedIn()) {
            return;
        }
        boolean canManage = session.canManage();

        txtAdminUser.setText(String.format(Locale.getDefault(), "Sesión: %s (%s)",
                session.getUsername(), String.join(", ", session.getRoles())));
        txtNoPermission.setVisibility(canManage ? View.GONE : View.VISIBLE);
        btnAddProduct.setVisibility(canManage ? View.VISIBLE : View.GONE);
        txtListTitle.setVisibility(canManage ? View.VISIBLE : View.GONE);
        recyclerManage.setVisibility(canManage ? View.VISIBLE : View.GONE);

        if (canManage) {
            loadProducts();
        }
    }

    /**
     * Cierra la sesión y avisa a AdminFragment para que vuelva a mostrar el login.
     * */
    private void logout() {
        session.logout();
        recyclerManage.setAdapter(null);

        Fragment parent = getParentFragment();
        if (parent instanceof AdminFragment) {
            ((AdminFragment) parent).showCorrectScreen();
        }
    }

    /**
     * Descarga los productos y rellena la lista de gestión.
     * */
    private void loadProducts() {
        ApiClient.getProductApi().getProducts().enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(@NonNull Call<List<Product>> call, @NonNull Response<List<Product>> response) {
                if (!isAdded() || !response.isSuccessful() || response.body() == null) {
                    return;
                }
                // Borrar solo lo ve ADMIN y Editar lo ven ADMIN y MANAGER
                recyclerManage.setAdapter(new ManageProductAdapter(
                        response.body(),
                        session.canDelete(),
                        ManageFragment.this::showEditDialog,
                        ManageFragment.this::confirmDelete));
            }

            @Override
            public void onFailure(@NonNull Call<List<Product>> call, @NonNull Throwable t) {
                Notifier.error(getView(), "Error de conexión: " + t.getMessage());
            }
        });
    }

    /**
     * Da de alta un producto nuevo y recarga la lista si el servidor lo acepta.
     * */
    private void createProduct(String name, double price, int stock, String imageUrl) {
        ApiClient.getProductApi().createProduct(new Product(name, price, stock, imageUrl))
                .enqueue(new Callback<Product>() {
                    @Override
                    public void onResponse(@NonNull Call<Product> call, @NonNull Response<Product> response) {
                        if (!isAdded()) {
                            return;
                        }
                        if (response.isSuccessful()) {
                            Notifier.success(getView(), "Producto añadido: " + name);
                            loadProducts();
                        } else {
                            handleError(response.code());
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Product> call, @NonNull Throwable t) {
                        Notifier.error(getView(), "Error de conexión: " + t.getMessage());
                    }
                });
    }

    /**
     * Abre el mismo modal que el alta, pero con los datos del producto ya rellenados.
     * */
    private void showEditDialog(Product product) {
        ProductDialog.show(requireContext(), product,
                (name, price, stock, imageUrl) -> updateProduct(product, name, price, stock, imageUrl));
    }

    /**
     * Guarda los cambios de un producto y recarga la lista si el servidor los acepta.
     * */
    private void updateProduct(Product product, String name, double price, int stock, String imageUrl) {
        // El id va en la URL y el cuerpo solo lleva los campos que se pueden cambiar
        ApiClient.getProductApi().updateProduct(product.getId(), new Product(name, price, stock, imageUrl))
                .enqueue(new Callback<Product>() {
                    @Override
                    public void onResponse(@NonNull Call<Product> call, @NonNull Response<Product> response) {
                        if (!isAdded()) {
                            return;
                        }
                        if (response.isSuccessful()) {
                            Notifier.success(getView(), "Producto actualizado: " + name);
                            loadProducts();
                        } else {
                            handleError(response.code());
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Product> call, @NonNull Throwable t) {
                        Notifier.error(getView(), "Error de conexión: " + t.getMessage());
                    }
                });
    }

    /**
     * Borrar es destructivo, así que se pide confirmación antes de llamar al servidor.
     * */
    private void confirmDelete(Product product) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Borrar producto")
                .setMessage("¿Seguro que quieres borrar \"" + product.getName() + "\"?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Borrar", (dialog, which) -> deleteProduct(product))
                .show();
    }

    /**
     * Borra un producto en el servidor y recarga la lista si lo acepta.
     * */
    private void deleteProduct(Product product) {
        ApiClient.getProductApi().deleteProduct(product.getId())
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                        if (!isAdded()) {
                            return;
                        }
                        if (response.isSuccessful()) {
                            Notifier.success(getView(), "Producto borrado: " + product.getName());
                            loadProducts();
                        } else {
                            handleError(response.code());
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                        Notifier.error(getView(), "Error de conexión: " + t.getMessage());
                    }
                });
    }

    /**
     * Traduce los códigos de error de la API a mensajes para el usuario.
     * */
    private void handleError(int code) {
        switch (code) {
            case 401:
                // El mensaje se muestra antes de cerrar la sesión, con la vista aún en pantalla
                Notifier.error(getView(), "La sesión no es válida. Inicia sesión de nuevo");
                logout();
                break;
            case 403:
                Notifier.error(getView(), "No tienes permisos para esta operación");
                break;
            case 404:
                Notifier.error(getView(), "El producto ya no existe");
                loadProducts();
                break;
            case 400:
                Notifier.error(getView(), "El servidor ha rechazado los datos");
                break;
            default:
                Notifier.error(getView(), "Error del servidor: HTTP " + code);
        }
    }
}
