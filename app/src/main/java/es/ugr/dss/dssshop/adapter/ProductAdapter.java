package es.ugr.dss.dssshop.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.cart.CartManager;
import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.util.Notifier;
import es.ugr.dss.dssshop.util.ProductImage;

/**
 * Lista de productos del catálogo, con un selector de cantidad y un botón para añadir
 * cada producto al carrito.
 * */
public class ProductAdapter extends
        RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private final List<Product> products;

    // Cantidad elegida en cada fila. Se guarda aquí y no en las vistas porque RecyclerView
    // recicla las filas, y si estuviera en la vista una fila heredaría la cantidad de otro
    // producto al hacer scroll.
    private final int[] selectedQty;

    /**
     * Recibe la lista de productos que se va a mostrar.
     * */
    public ProductAdapter(List<Product> products) {
        this.products = products;
        this.selectedQty = new int[products.size()];
        Arrays.fill(selectedQty, 1);
    }

    /**
     * Número de productos de la lista.
     * */
    @Override
    public int getItemCount() {
        return products.size();
    }

    /**
     * Crea la vista de una fila.
     * */
    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(row);
    }

    /**
     * Rellena una fila con los datos de su producto y conecta los botones de cantidad y de añadir.
     * */
    @Override
    public void onBindViewHolder(
            @NonNull ProductViewHolder holder, int position) {
        Product p = products.get(position);
        holder.txtName.setText(p.getName());
        ProductImage.load(holder.imgProduct, p.getImageUrl());
        holder.txtPrice.setText(String.format(
                Locale.getDefault(), "%.2f EUR", p.getPrice()));
        holder.txtStock.setText(String.format(
                Locale.getDefault(), "Stock: %d uds.", p.getStock()));
        holder.txtQty.setText(String.valueOf(selectedQty[position]));

        // Sin stock no tiene sentido elegir cantidad ni añadir
        boolean available = p.getStock() > 0;
        holder.btnQtyMinus.setEnabled(available);
        holder.btnQtyPlus.setEnabled(available);
        holder.btnAddToCart.setEnabled(available);

        holder.btnQtyMinus.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && selectedQty[pos] > 1) {
                selectedQty[pos]--;
                holder.txtQty.setText(String.valueOf(selectedQty[pos]));
            }
        });

        holder.btnQtyPlus.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && selectedQty[pos] < p.getStock()) {
                selectedQty[pos]++;
                holder.txtQty.setText(String.valueOf(selectedQty[pos]));
            }
        });

        holder.btnAddToCart.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) {
                return;
            }
            int requested = selectedQty[pos];
            int added = CartManager.getInstance(v.getContext()).add(p, requested);

            String message;
            if (added == 0) {
                message = "No quedan más unidades de " + p.getName();
            } else if (added < requested) {
                message = "Solo se han añadido " + added + " de " + p.getName()
                        + " (stock máximo)";
            } else {
                message = added + " x " + p.getName() + " añadido al carrito";
            }
            if (added == 0) {
                Notifier.error(v, message);
            } else {
                Notifier.success(v, message);
            }

            // Tras añadir, el selector vuelve a 1
            selectedQty[pos] = 1;
            holder.txtQty.setText("1");
        });
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgProduct;
        final TextView txtName;
        final TextView txtPrice;
        final TextView txtStock;
        final TextView txtQty;
        final Button btnQtyMinus;
        final Button btnQtyPlus;
        final Button btnAddToCart;

        ProductViewHolder(View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            txtName = itemView.findViewById(R.id.txtProductName);
            txtPrice = itemView.findViewById(R.id.txtProductPrice);
            txtStock = itemView.findViewById(R.id.txtProductStock);
            txtQty = itemView.findViewById(R.id.txtQty);
            btnQtyMinus = itemView.findViewById(R.id.btnQtyMinus);
            btnQtyPlus = itemView.findViewById(R.id.btnQtyPlus);
            btnAddToCart = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}
