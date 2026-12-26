package es.ugr.dss.dssshop.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.util.ProductImage;

/**
 * Lista de productos de la pestaña Gestión, con los botones Editar y Borrar en cada fila.
 * Borrar solo se muestra si el usuario puede borrar (ADMIN).
 * */
public class ManageProductAdapter
        extends RecyclerView.Adapter<ManageProductAdapter.ManageViewHolder> {

    private final List<Product> products;
    private final boolean canDelete;
    private final Consumer<Product> onEditClicked;
    private final Consumer<Product> onDeleteClicked;

    /**
     * Recibe los productos y lo que hay que hacer al pulsar Editar o Borrar.
     */
    public ManageProductAdapter(List<Product> products, boolean canDelete,
                                Consumer<Product> onEditClicked,
                                Consumer<Product> onDeleteClicked) {
        this.products = products;
        this.canDelete = canDelete;
        this.onEditClicked = onEditClicked;
        this.onDeleteClicked = onDeleteClicked;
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
    public ManageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_manage_product, parent, false);
        return new ManageViewHolder(row);
    }

    /**
     * Rellena una fila con los datos de su producto y conecta los botones Editar y Borrar.
     * */
    @Override
    public void onBindViewHolder(@NonNull ManageViewHolder holder, int position) {
        Product p = products.get(position);
        holder.txtName.setText(p.getName());
        ProductImage.load(holder.imgProduct, p.getImageUrl());
        holder.txtDetails.setText(String.format(
                Locale.getDefault(), "%.2f EUR · Stock: %d", p.getPrice(), p.getStock()));
        holder.btnEdit.setOnClickListener(v -> onEditClicked.accept(p));
        holder.btnDelete.setVisibility(canDelete ? View.VISIBLE : View.GONE);
        holder.btnDelete.setOnClickListener(v -> onDeleteClicked.accept(p));
    }

    public static class ManageViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgProduct;
        final TextView txtName;
        final TextView txtDetails;
        final Button btnEdit;
        final Button btnDelete;

        ManageViewHolder(View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgManageProduct);
            txtName = itemView.findViewById(R.id.txtManageName);
            txtDetails = itemView.findViewById(R.id.txtManageDetails);
            btnEdit = itemView.findViewById(R.id.btnManageEdit);
            btnDelete = itemView.findViewById(R.id.btnManageDelete);
        }
    }
}
