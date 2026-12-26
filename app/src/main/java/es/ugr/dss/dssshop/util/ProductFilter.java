package es.ugr.dss.dssshop.util;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.model.Product;

/**
 * Búsqueda de productos por nombre en el catálogo. Ignora las mayúsculas y los acentos, de modo
 * que «tecnica» encuentra «Camiseta técnica».
 * */
public final class ProductFilter {

    private ProductFilter() { }

    /**
     * Devuelve los productos cuyo nombre contiene el texto buscado, en el mismo orden que la lista
     * original. Con un texto vacío o null devuelve todos.
     * */
    public static List<Product> byName(List<Product> products, String query) {
        String wanted = normalize(query);
        List<Product> result = new ArrayList<>();
        for (Product product : products) {
            if (wanted.isEmpty() || normalize(product.getName()).contains(wanted)) {
                result.add(product);
            }
        }
        return result;
    }

    /**
     * Pasa el texto a minúsculas y le quita los acentos y los espacios de los extremos.
     * */
    private static String normalize(String text) {
        if (text == null) {
            return "";
        }
        String decomposed = Normalizer.normalize(text.trim(), Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
    }
}
