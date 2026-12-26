package es.ugr.dss.dssshop.util;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.model.Product;

/**
 * Modal para crear o editar un producto (el mismo diseño para las dos cosas).
 * Con existing igual a null crea uno nuevo y, si no, edita ese producto con sus datos
 * ya rellenados. No llama a la API, sino que entrega los datos validados a onSave.
 */
public final class ProductDialog {

    private ProductDialog() { }

    /**
     * Se llama con los datos ya validados cuando el usuario pulsa Guardar o Añadir.
     * */
    public interface OnSave {
        void onSave(String name, double price, int stock, String imageUrl);
    }

    /**
     * Muestra el modal y valida nombre, precio y stock antes de cerrarlo.
     * */
    public static void show(@NonNull Context context, @Nullable Product existing,
                            @NonNull OnSave onSave) {
        View content = LayoutInflater.from(context).inflate(R.layout.dialog_product, null);
        TextInputLayout tilName = content.findViewById(R.id.tilDlgName);
        TextInputLayout tilPrice = content.findViewById(R.id.tilDlgPrice);
        TextInputLayout tilStock = content.findViewById(R.id.tilDlgStock);
        TextInputEditText editName = content.findViewById(R.id.dlgName);
        TextInputEditText editPrice = content.findViewById(R.id.dlgPrice);
        TextInputEditText editStock = content.findViewById(R.id.dlgStock);
        TextInputLayout tilImage = content.findViewById(R.id.tilDlgImage);
        TextInputEditText editImage = content.findViewById(R.id.dlgImage);

        boolean editing = existing != null;
        if (editing) {
            editName.setText(existing.getName());
            editPrice.setText(String.format(Locale.US, "%.2f", existing.getPrice()));
            editStock.setText(String.valueOf(existing.getStock()));
            editImage.setText(existing.getImageUrl());
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(editing ? "Editar producto" : "Nuevo producto")
                .setView(content)
                .setNegativeButton("Cancelar", null)
                // Se enlaza abajo para que el modal no se cierre solo cuando hay errores
                .setPositiveButton(editing ? "Guardar" : "Añadir", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String name = text(editName);
                    String priceText = text(editPrice).replace(',', '.');
                    String stockText = text(editStock);
                    String imageUrl = text(editImage);

                    tilName.setError(null);
                    tilPrice.setError(null);
                    tilStock.setError(null);
                    tilImage.setError(null);

                    boolean ok = true;
                    if (name.isEmpty()) {
                        tilName.setError("Obligatorio");
                        ok = false;
                    }
                    double price = 0;
                    try {
                        price = Double.parseDouble(priceText);
                        if (price < 0) {
                            tilPrice.setError("No puede ser negativo");
                            ok = false;
                        }
                    } catch (NumberFormatException e) {
                        tilPrice.setError("Número no válido");
                        ok = false;
                    }
                    int stock = 0;
                    try {
                        stock = Integer.parseInt(stockText);
                        if (stock < 0) {
                            tilStock.setError("No puede ser negativo");
                            ok = false;
                        }
                    } catch (NumberFormatException e) {
                        tilStock.setError("Número entero no válido");
                        ok = false;
                    }

                    // La imagen es opcional, pero si se escribe debe ser una dirección web
                    if (!imageUrl.isEmpty() && !isWebUrl(imageUrl)) {
                        tilImage.setError("Debe empezar por http:// o https://");
                        ok = false;
                    }

                    if (ok) {
                        dialog.dismiss();
                        onSave.onSave(name, price, stock, imageUrl);
                    }
                }));

        dialog.show();
    }

    /**
     * Indica si el texto es una dirección http o https.
     * */
    static boolean isWebUrl(String text) {
        return text.startsWith("http://") || text.startsWith("https://");
    }

    /**
     * Texto del campo sin espacios sobrantes, o vacío si no hay ninguno.
     * */
    private static String text(TextInputEditText edit) {
        return edit.getText() == null ? "" : edit.getText().toString().trim();
    }
}
