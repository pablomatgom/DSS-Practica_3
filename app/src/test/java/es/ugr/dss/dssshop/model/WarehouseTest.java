package es.ugr.dss.dssshop.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.junit.Test;

import java.lang.reflect.Type;
import java.util.List;

/** Contrato JSON de api/warehouses, que es de donde salen los almacenes del mapa. */
public class WarehouseTest {

    private final Gson gson = new Gson();

    @Test
    public void parsesTheListFromTheServer() {
        String json = "[{\"id\":1,\"name\":\"Almacén Centro\",\"city\":\"Granada\",\"latitude\":37.1773,\"longitude\":-3.5986},"
                + "{\"id\":2,\"name\":\"Almacén Juncaril\",\"city\":\"Peligros\",\"latitude\":37.233,\"longitude\":-3.648}]";
        Type type = new TypeToken<List<Warehouse>>() { }.getType();
        List<Warehouse> warehouses = gson.fromJson(json, type);

        assertEquals(2, warehouses.size());
        assertEquals("Almacén Centro", warehouses.get(0).getName());
        assertEquals("Granada", warehouses.get(0).getCity());
        assertEquals(37.1773, warehouses.get(0).getLatitude(), 0.0001);
        assertEquals(-3.648, warehouses.get(1).getLongitude(), 0.0001);
    }

    @Test
    public void emptyListGivesNoWarehouses() {
        Type type = new TypeToken<List<Warehouse>>() { }.getType();
        List<Warehouse> warehouses = gson.fromJson("[]", type);
        assertTrue(warehouses.isEmpty());
    }

    @Test
    public void ignoresUnknownFields() {
        Warehouse w = gson.fromJson(
                "{\"id\":9,\"name\":\"A\",\"city\":\"B\",\"latitude\":1,\"longitude\":2,\"extra\":true}", Warehouse.class);
        assertEquals("A", w.getName());
        assertEquals(2.0, w.getLongitude(), 0.0001);
    }
}
