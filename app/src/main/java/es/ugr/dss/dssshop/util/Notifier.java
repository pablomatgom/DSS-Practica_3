package es.ugr.dss.dssshop.util;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.color.MaterialColors;
import com.google.android.material.snackbar.Snackbar;

import es.ugr.dss.dssshop.R;

/**
 * Mensajes breves al usuario con un aspecto uniforme en toda la app.
 * */
public final class Notifier {

    private Notifier() { }

    /**
     * Confirmación o información con el aspecto por defecto del tema.
     * Si la vista es null (el fragment ya no está en pantalla) no hace nada.
     */
    public static void success(@Nullable View anchor, @NonNull String message) {
        if (anchor == null) {
            return;
        }
        build(anchor, message).show();
    }

    /**
     * Error o acción rechazada con el fondo en color de error.
     * Si la vista es null (el fragment ya no está en pantalla) no hace nada.
     */
    public static void error(@Nullable View anchor, @NonNull String message) {
        if (anchor == null) {
            return;
        }
        Snackbar snackbar = build(anchor, message);
        snackbar.setBackgroundTint(MaterialColors.getColor(
                anchor, com.google.android.material.R.attr.colorErrorContainer));
        snackbar.setTextColor(MaterialColors.getColor(
                anchor, com.google.android.material.R.attr.colorOnErrorContainer));
        snackbar.show();
    }

    private static Snackbar build(View anchor, String message) {
        Snackbar snackbar = Snackbar.make(anchor, message, Snackbar.LENGTH_SHORT);
        // Que no quede tapado por la barra de navegación inferior
        View bottomNav = anchor.getRootView().findViewById(R.id.bottomNav);
        if (bottomNav != null && bottomNav.getVisibility() == View.VISIBLE) {
            snackbar.setAnchorView(bottomNav);
        }
        return snackbar;
    }
}
