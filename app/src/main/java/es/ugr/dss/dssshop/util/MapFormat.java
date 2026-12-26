package es.ugr.dss.dssshop.util;

import java.util.Locale;

/**
 * Texto de distancia para la pestaña Almacenes.
 * */
public final class MapFormat {

    private MapFormat() { }

    /** Distancia en metros o en kilómetros, por ejemplo 616 m o 2,3 km. */
    public static String distance(double meters) {
        if (meters < 1000) {
            return String.format(Locale.getDefault(), "%d m", Math.round(meters));
        }
        return String.format(Locale.getDefault(), "%.1f km", meters / 1000);
    }
}
