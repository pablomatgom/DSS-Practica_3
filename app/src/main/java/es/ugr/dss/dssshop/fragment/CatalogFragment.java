package es.ugr.dss.dssshop.fragment;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.adapter.ProductAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.util.Notifier;
import es.ugr.dss.dssshop.util.ProductFilter;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Pestaña Catálogo. Lista los productos que devuelve el servidor y permite buscarlos por nombre.
 * */
public class CatalogFragment extends Fragment {

    private RecyclerView recyclerProducts;
    private TextInputEditText editSearch;

    // Todos los productos que dio el servidor, de los que la búsqueda muestra solo algunos
    private List<Product> allProducts = new ArrayList<>();

    public CatalogFragment() {
        super(R.layout.fragment_catalog);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerProducts = view.findViewById(R.id.recyclerProducts);
        recyclerProducts.setLayoutManager(new LinearLayoutManager(requireContext()));

        editSearch = view.findViewById(R.id.editCatalogSearch);
        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                showProducts();
            }
        });
        editSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                requireContext().getSystemService(InputMethodManager.class)
                        .hideSoftInputFromWindow(v.getWindowToken(), 0);
                return true;
            }
            return false;
        });

        loadProducts();
    }

    /**
     * Al entrar en la pestaña se recarga la lista, porque el catálogo pudo cambiar desde Gestión.
     * */
    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            loadProducts();
        }
    }

    /**
     * Descarga los productos del servidor y los muestra, o el aviso de catálogo vacío si no hay ninguno.
     * */
    private void loadProducts() {
        ApiClient.getProductApi()
                .getProducts()
                .enqueue(new Callback<List<Product>>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<List<Product>> call,
                            @NonNull Response<List<Product>> response) {

                        if (!response.isSuccessful()) {
                            Notifier.error(getView(), "Error del servidor, HTTP " + response.code());
                            return;
                        }

                        // Siempre se sustituye la lista, por si se mostraban productos ya borrados
                        allProducts = response.body() != null
                                ? response.body()
                                : new ArrayList<>();
                        showProducts();
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<List<Product>> call,
                            @NonNull Throwable t) {

                        Notifier.error(getView(), "Error de conexión, " + t.getMessage());
                    }
                });
    }

    /**
     * Muestra los productos que coinciden con el texto buscado, o el aviso que corresponda si no hay ninguno.
     * */
    private void showProducts() {
        String query = editSearch.getText() == null ? "" : editSearch.getText().toString();
        List<Product> shown = ProductFilter.byName(allProducts, query);

        recyclerProducts.setAdapter(new ProductAdapter(shown));
        setEmptyVisible(shown.isEmpty(), query.trim().isEmpty()
                ? R.string.catalog_empty
                : R.string.catalog_no_results);
    }

    /**
     * Muestra u oculta el texto de catálogo vacío, con el mensaje indicado.
     * */
    private void setEmptyVisible(boolean empty, int messageId) {
        View root = getView();
        if (root != null) {
            TextView message = root.findViewById(R.id.txtCatalogEmpty);
            message.setText(messageId);
            message.setVisibility(empty ? View.VISIBLE : View.GONE);
        }
    }
}
