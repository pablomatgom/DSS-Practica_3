package es.ugr.dss.dssshop.fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.adapter.CartAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.cart.CartManager;
import es.ugr.dss.dssshop.model.CartItem;
import es.ugr.dss.dssshop.model.OrderRequest;
import es.ugr.dss.dssshop.model.OrderResponse;
import es.ugr.dss.dssshop.session.SessionManager;
import es.ugr.dss.dssshop.util.ApiErrors;
import es.ugr.dss.dssshop.util.LoginDialog;
import es.ugr.dss.dssshop.util.Notifier;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Pestaña Carrito. Muestra los productos añadidos y permite comprarlos.
 * */
public class CartFragment extends Fragment {

    private final SessionManager session = SessionManager.getInstance();

    private CartManager cart;
    private CartAdapter adapter;
    private RecyclerView recyclerCart;
    private View txtEmpty;
    private TextView txtTotal;
    private Button btnCheckout;

    // Mientras hay una compra en curso, el botón no se puede volver a pulsar
    private boolean ordering = false;

    public CartFragment() {
        super(R.layout.fragment_cart);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        cart = CartManager.getInstance(requireContext());

        recyclerCart = view.findViewById(R.id.recyclerCart);
        txtEmpty = view.findViewById(R.id.txtCartEmpty);
        txtTotal = view.findViewById(R.id.txtCartTotal);
        btnCheckout = view.findViewById(R.id.btnCheckout);

        adapter = new CartAdapter(cart, this::refresh);
        recyclerCart.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerCart.setAdapter(adapter);

        btnCheckout.setOnClickListener(v -> onCheckoutClicked());

        refresh();
    }

    /**
     * Al entrar en la pestaña se refresca el carrito, porque pudo cambiar desde el catálogo.
     * */
    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            refresh();
        }
    }

    /**
     * Redibuja la lista, el estado vacío, el botón de comprar y el total.
     * */
    private void refresh() {
        if (adapter == null) {
            return;
        }
        adapter.notifyDataSetChanged();

        boolean empty = cart.getItems().isEmpty();
        txtEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerCart.setVisibility(empty ? View.GONE : View.VISIBLE);
        btnCheckout.setEnabled(!empty && !ordering);
        txtTotal.setText(String.format(
                Locale.getDefault(), "Total: %.2f EUR", cart.getTotal()));
    }

    /**
     * Comprar exige haber iniciado sesión. Si no la hay, pide login y continúa con la confirmación.
     * */
    private void onCheckoutClicked() {
        if (!session.isLoggedIn()) {
            LoginDialog.show(requireContext(), requireView(), this::confirmOrder);
            return;
        }
        confirmOrder();
    }

    /**
     * Pide confirmar la compra, mostrando las unidades y el total, y solo entonces la envía.
     * */
    private void confirmOrder() {
        // Puede llegar desde el login, cuando el fragment ya no esta en pantalla
        if (!isAdded() || ordering || cart.getItems().isEmpty()) {
            return;
        }

        int units = cart.getTotalUnits();
        String unitsText = units == 1 ? "1 unidad" : units + " unidades";

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Confirmar compra")
                .setMessage(String.format(Locale.getDefault(),
                        "Vas a comprar %s por un total de %.2f EUR. ¿Quieres confirmar la compra?",
                        unitsText, cart.getTotal()))
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Comprar", (dialog, which) -> sendOrder())
                .show();
    }

    /**
     * Envía el pedido al servidor. Si va bien vacía el carrito y muestra el recibo.
     * */
    private void sendOrder() {
        if (!isAdded() || ordering || cart.getItems().isEmpty()) {
            return;
        }

        // Solo viajan ids y cantidades, porque el servidor pone los precios
        List<OrderRequest.Line> lines = new ArrayList<>();
        for (CartItem item : cart.getItems()) {
            lines.add(new OrderRequest.Line(item.getProduct().getId(), item.getQuantity()));
        }

        ordering = true;
        refresh();

        ApiClient.getProductApi().createOrder(new OrderRequest(lines))
                .enqueue(new Callback<OrderResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<OrderResponse> call,
                                           @NonNull Response<OrderResponse> response) {
                        ordering = false;
                        // La respuesta puede llegar cuando el fragment ya no esta en pantalla
                        if (!isAdded()) {
                            return;
                        }
                        if (response.isSuccessful() && response.body() != null) {
                            // Compra hecha, se vacía el carrito y se confirma al usuario
                            cart.clear();
                            refresh();
                            showReceipt(response.body());
                        } else {
                            refresh();
                            handleOrderError(response);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<OrderResponse> call, @NonNull Throwable t) {
                        ordering = false;
                        refresh();
                        // El carrito se conserva, así que se puede reintentar sin perder nada
                        Notifier.error(getView(),
                                "Sin conexión con el servidor. Tu carrito sigue guardado");
                    }
                });
    }

    /**
     * Muestra en un diálogo el recibo de la compra, con cada línea y el total.
     * */
    private void showReceipt(OrderResponse order) {
        StringBuilder text = new StringBuilder();
        for (OrderResponse.Line line : order.getItems()) {
            text.append(String.format(Locale.getDefault(), "%d x %s — %.2f EUR%n",
                    line.getQuantity(), line.getName(), line.getSubtotal()));
        }
        text.append(String.format(Locale.getDefault(), "%nTotal: %.2f EUR", order.getTotal()));

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Compra realizada")
                .setMessage(text.toString())
                .setPositiveButton("Aceptar", null)
                .show();
    }

    /**
     * Traduce el fallo del servidor y avisa al usuario. En ningún caso se vacía el carrito.
     * */
    private void handleOrderError(Response<OrderResponse> response) {
        int code = response.code();
        if (code == 401) {
            // Credenciales rechazadas, así que se cierra la sesión para volver a pedirlas
            session.logout();
            Notifier.error(requireView(), "La sesión no es válida. Pulsa Comprar para entrar de nuevo");
            return;
        }

        String serverMessage = ApiErrors.message(response, "Error del servidor: HTTP " + code);
        String title;
        switch (code) {
            case 409:
                title = "Stock insuficiente";
                break;
            case 404:
                title = "Producto no disponible";
                break;
            default:
                title = "No se pudo completar la compra";
        }

        // El mensaje puede ser largo (lista de productos sin stock), por eso es mejor un diálogo
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(title)
                .setMessage(serverMessage + "\n\nTu carrito no se ha modificado.")
                .setPositiveButton("Aceptar", null)
                .show();
    }
}
