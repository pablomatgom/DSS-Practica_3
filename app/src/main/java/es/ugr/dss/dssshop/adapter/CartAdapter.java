package es.ugr.dss.dssshop.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Locale;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.cart.CartManager;
import es.ugr.dss.dssshop.model.CartItem;
import es.ugr.dss.dssshop.util.Notifier;

/**
 * Lista de las líneas del carrito, con botones para restar, sumar y quitar unidades.
 * Cada cambio avisa con onCartChanged para que la pantalla se vuelva a pintar.
 * */
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private final CartManager cart;
    private final Runnable onCartChanged;

    /**
     * Recibe el carrito y la acción que se ejecuta cada vez que cambia.
     * */
    public CartAdapter(CartManager cart, Runnable onCartChanged) {
        this.cart = cart;
        this.onCartChanged = onCartChanged;
    }

    /**
     * Número de líneas del carrito.
     * */
    @Override
    public int getItemCount() {
        return cart.getItems().size();
    }

    /**
     * Crea la vista de una fila.
     * */
    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(row);
    }

    /**
     * Rellena una fila con los datos de su línea y conecta los botones de restar, sumar y quitar.
     * */
    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cart.getItems().get(position);
        Long productId = item.getProduct().getId();

        holder.txtName.setText(item.getProduct().getName());
        holder.txtQuantity.setText(String.format(
                Locale.getDefault(), "%d x %.2f EUR",
                item.getQuantity(), item.getProduct().getPrice()));
        holder.txtSubtotal.setText(String.format(
                Locale.getDefault(), "%.2f EUR", item.getSubtotal()));

        holder.btnDecrease.setOnClickListener(v -> {
            cart.decrease(productId);
            onCartChanged.run();
        });
        holder.btnIncrease.setOnClickListener(v -> {
            if (cart.add(item.getProduct(), 1) == 0) {
                Notifier.error(v,
                        "No quedan más unidades de " + item.getProduct().getName());
                return;
            }
            onCartChanged.run();
        });
        holder.btnRemove.setOnClickListener(v -> {
            cart.remove(productId);
            onCartChanged.run();
        });
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        final TextView txtName;
        final TextView txtQuantity;
        final TextView txtSubtotal;
        final Button btnDecrease;
        final Button btnIncrease;
        final Button btnRemove;

        CartViewHolder(View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtCartName);
            txtQuantity = itemView.findViewById(R.id.txtCartQuantity);
            txtSubtotal = itemView.findViewById(R.id.txtCartSubtotal);
            btnDecrease = itemView.findViewById(R.id.btnCartDecrease);
            btnIncrease = itemView.findViewById(R.id.btnCartIncrease);
            btnRemove = itemView.findViewById(R.id.btnCartRemove);
        }
    }
}
