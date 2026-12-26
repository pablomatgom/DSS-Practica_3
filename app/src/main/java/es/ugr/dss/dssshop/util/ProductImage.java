package es.ugr.dss.dssshop.util;

import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;

import es.ugr.dss.dssshop.R;

/**
 * Carga la imagen de un producto con Glide, que la descarga en segundo plano y la guarda en caché.
 * Si el producto no tiene imagen, o falla la descarga, se queda el icono de reserva.
 */
public final class ProductImage {

    private static final int CORNER_DP = 10;

    private ProductImage() { }

    /**
     * Muestra la imagen de la URL en la vista, o el icono de reserva si la URL es null o vacía.
     * */
    @SuppressWarnings("unchecked") // varargs genéricos de Glide, sin riesgo
    public static void load(@NonNull ImageView view, @Nullable String url) {
        if (url == null || url.trim().isEmpty()) {
            // Cancela una descarga anterior, porque RecyclerView reutiliza la vista de otra fila
            Glide.with(view).clear(view);
            view.setImageResource(R.drawable.ic_image_placeholder);
            return;
        }
        int corner = Math.round(CORNER_DP * view.getResources().getDisplayMetrics().density);
        Glide.with(view)
                .load(url.trim())
                .placeholder(R.drawable.ic_image_placeholder)
                .error(R.drawable.ic_image_placeholder)
                .transform(new CenterCrop(), new RoundedCorners(corner))
                .into(view);
    }
}
