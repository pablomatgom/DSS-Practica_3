package es.ugr.dss.dssshop.cart;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import es.ugr.dss.dssshop.model.CartItem;
import es.ugr.dss.dssshop.model.Product;

/**
 * Carrito privado del dispositivo, guardado en SharedPreferences como JSON.
 * Limita la cantidad al stock conocido y acumula las líneas del mismo producto.
 * */
public class CartManager {

    private static final String PREFS = "dssshop_cart";
    private static final String KEY_ITEMS = "items";
    private static final Type LIST_TYPE = new TypeToken<List<CartItem>>() { }.getType();

    private static CartManager instance;

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();
    private List<CartItem> items;

    private CartManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        items = load();
    }

    /**
     * Devuelve la única instancia del carrito, y la crea la primera vez.
     * */
    public static synchronized CartManager getInstance(Context context) {
        if (instance == null) {
            instance = new CartManager(context);
        }
        return instance;
    }

    /**
     * Añade hasta quantity unidades sin superar el stock del producto, contando lo que ya
     * hay en el carrito. Devuelve las unidades realmente añadidas, o 0 si no queda stock.
     * */
    public int add(Product product, int quantity) {
        if (quantity < 1) {
            return 0;
        }
        CartItem line = find(product.getId());
        int inCart = (line == null) ? 0 : line.getQuantity();
        // Usamos el stock más reciente que conocemos del servidor.
        int remaining = product.getStock() - inCart;
        int toAdd = Math.min(quantity, remaining);
        if (toAdd < 1) {
            return 0;
        }
        if (line == null) {
            items.add(new CartItem(product, toAdd));
        } else {
            line.setQuantity(inCart + toAdd);
        }
        save();
        return toAdd;
    }

    /**
     * Quita una unidad de la línea del producto y la elimina si era la última.
     * */
    public void decrease(Long productId) {
        CartItem line = find(productId);
        if (line == null) {
            return;
        }
        if (line.getQuantity() > 1) {
            line.setQuantity(line.getQuantity() - 1);
        } else {
            items.remove(line);
        }
        save();
    }

    /**
     * Elimina del carrito la línea del producto.
     * */
    public void remove(Long productId) {
        CartItem line = find(productId);
        if (line != null) {
            items.remove(line);
            save();
        }
    }

    /**
     * Vacía el carrito.
     * */
    public void clear() {
        items.clear();
        save();
    }

    /**
     * Líneas del carrito, en una lista que no se puede modificar.
     * */
    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * Importe total del carrito.
     * */
    public double getTotal() {
        double total = 0;
        for (CartItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    /**
     * Número total de unidades de todas las líneas.
     * */
    public int getTotalUnits() {
        int units = 0;
        for (CartItem item : items) {
            units += item.getQuantity();
        }
        return units;
    }

    /**
     * Busca la línea de un producto y devuelve null si no está en el carrito.
     * */
    private CartItem find(Long productId) {
        for (CartItem item : items) {
            if (item.getProduct().getId().equals(productId)) {
                return item;
            }
        }
        return null;
    }

    /**
     * Lee el carrito guardado. Si no hay nada o el JSON está corrupto, empieza vacío.
     * */
    private List<CartItem> load() {
        String json = prefs.getString(KEY_ITEMS, null);
        if (json == null) {
            return new ArrayList<>();
        }
        try {
            List<CartItem> loaded = gson.fromJson(json, LIST_TYPE);
            return loaded != null ? new ArrayList<>(loaded) : new ArrayList<>();
        } catch (RuntimeException e) {
            return new ArrayList<>();
        }
    }

    /**
     * Guarda el carrito en SharedPreferences.
     * */
    private void save() {
        prefs.edit().putString(KEY_ITEMS, gson.toJson(items)).apply();
    }
}
