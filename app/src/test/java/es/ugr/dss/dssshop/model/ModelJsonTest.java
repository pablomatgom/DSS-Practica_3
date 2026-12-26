package es.ugr.dss.dssshop.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.junit.Test;

import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;

/** El contrato JSON con el servidor: lo que se lee de la API y lo que se envía. */
public class ModelJsonTest {

    private final Gson gson = new Gson();

    @Test
    public void productListIsParsedFromServerJson() {
        String json = "[{\"id\":1,\"name\":\"Boli\",\"price\":2.5,\"stock\":10},"
                + "{\"id\":2,\"name\":\"Cuaderno\",\"price\":3.0,\"stock\":0}]";
        Type type = new TypeToken<List<Product>>() { }.getType();

        List<Product> products = gson.fromJson(json, type);

        assertEquals(2, products.size());
        assertEquals(1L, (long) products.get(0).getId());
        assertEquals("Boli", products.get(0).getName());
        assertEquals(2.5, products.get(0).getPrice(), 1e-9);
        assertEquals(0, products.get(1).getStock());
    }

    @Test
    public void unknownFieldsFromServerAreIgnored() {
        Product p = gson.fromJson("{\"id\":1,\"name\":\"Boli\",\"price\":1,\"stock\":1,\"extra\":true}",
                Product.class);

        assertEquals("Boli", p.getName());
    }

    @Test
    public void newProductIsSentWithoutIdSoTheServerAssignsIt() {
        String json = gson.toJson(new Product("Lápiz", 1.20, 7, null));

        assertFalse("el id lo asigna el servidor", json.contains("\"id\""));
        assertTrue(json.contains("\"name\":\"Lápiz\""));
        assertTrue(json.contains("\"stock\":7"));
    }

    @Test
    public void imageUrlIsReadFromTheServerAndMayBeMissing() {
        Product with = gson.fromJson(
                "{\"id\":1,\"name\":\"Boli\",\"price\":1,\"stock\":1,\"imageUrl\":\"https://x.test/a.png\"}", Product.class);
        Product without = gson.fromJson("{\"id\":2,\"name\":\"Lápiz\",\"price\":1,\"stock\":1}", Product.class);

        assertEquals("https://x.test/a.png", with.getImageUrl());
        assertEquals(null, without.getImageUrl());
    }

    @Test
    public void imageUrlIsSentWhenTheProductHasOne() {
        String json = gson.toJson(new Product("Lápiz", 1.20, 7, "https://x.test/a.png"));

        assertTrue(json.contains("\"imageUrl\":\"https://x.test/a.png\""));
    }

    @Test
    public void orderRequestSendsOnlyIdsAndQuantities() {
        OrderRequest request = new OrderRequest(Arrays.asList(
                new OrderRequest.Line(1, 2), new OrderRequest.Line(5, 1)));

        // Nunca se envían precios: el servidor los lee de su base de datos
        assertEquals("{\"items\":[{\"productId\":1,\"quantity\":2},{\"productId\":5,\"quantity\":1}]}",
                gson.toJson(request));
    }

    @Test
    public void orderResponseIsParsedFromServerJson() {
        String json = "{\"username\":\"user\",\"total\":7.5,\"items\":["
                + "{\"productId\":1,\"name\":\"Boli\",\"quantity\":3,\"unitPrice\":2.5,\"subtotal\":7.5}]}";

        OrderResponse response = gson.fromJson(json, OrderResponse.class);

        assertNotNull(response);
        assertEquals(7.5, response.getTotal(), 1e-9);
        assertEquals(1, response.getItems().size());
        assertEquals("Boli", response.getItems().get(0).getName());
        assertEquals(3, response.getItems().get(0).getQuantity());
        assertEquals(7.5, response.getItems().get(0).getSubtotal(), 1e-9);
    }

    @Test
    public void userInfoIsParsedFromMeEndpoint() {
        UserInfo info = gson.fromJson("{\"username\":\"admin\",\"roles\":[\"ADMIN\"]}", UserInfo.class);

        assertEquals("admin", info.getUsername());
        assertEquals(Arrays.asList("ADMIN"), info.getRoles());
    }

    @Test
    public void cartItemSubtotalIsPriceTimesQuantity() {
        Product p = gson.fromJson("{\"id\":1,\"name\":\"Boli\",\"price\":2.5,\"stock\":10}", Product.class);

        assertEquals(7.5, new CartItem(p, 3).getSubtotal(), 1e-9);
    }
}
