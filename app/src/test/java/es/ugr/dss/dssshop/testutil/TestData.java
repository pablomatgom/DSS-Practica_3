package es.ugr.dss.dssshop.testutil;

import com.google.gson.Gson;

import es.ugr.dss.dssshop.model.Product;

/** Datos de prueba. Product no tiene setter de id (lo pone el servidor): se crea desde JSON. */
public final class TestData {

    private TestData() { }

    public static Product product(long id, String name, double price, int stock) {
        String json = String.format(java.util.Locale.US,
                "{\"id\":%d,\"name\":\"%s\",\"price\":%s,\"stock\":%d}", id, name, price, stock);
        return new Gson().fromJson(json, Product.class);
    }
}
