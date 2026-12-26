package es.ugr.dss.dssshop.cart;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;

import es.ugr.dss.dssshop.model.CartItem;
import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.testutil.FakeContext;
import es.ugr.dss.dssshop.testutil.TestData;

/** Lógica del carrito: topes por stock, cantidades, totales y persistencia. */
public class CartManagerTest {

    private static final double DELTA = 1e-9;

    private FakeContext context;
    private CartManager cart;

    @Before
    public void setUp() throws Exception {
        context = new FakeContext();
        resetSingleton();
        cart = CartManager.getInstance(context);
    }

    /** CartManager es un singleton: lo vaciamos para que cada test empiece limpio. */
    private static void resetSingleton() throws Exception {
        Field instance = CartManager.class.getDeclaredField("instance");
        instance.setAccessible(true);
        instance.set(null, null);
    }

    @Test
    public void newCartIsEmpty() {
        assertTrue(cart.getItems().isEmpty());
        assertEquals(0.0, cart.getTotal(), DELTA);
        assertEquals(0, cart.getTotalUnits());
    }

    @Test
    public void addCreatesLine() {
        Product pen = TestData.product(1, "Boli", 2.50, 10);

        int added = cart.add(pen, 3);

        assertEquals(3, added);
        assertEquals(1, cart.getItems().size());
        assertEquals(3, cart.getItems().get(0).getQuantity());
        assertEquals(7.50, cart.getTotal(), DELTA);
    }

    @Test
    public void addingSameProductAccumulatesInOneLine() {
        Product pen = TestData.product(1, "Boli", 2.50, 10);

        cart.add(pen, 2);
        cart.add(pen, 3);

        assertEquals(1, cart.getItems().size());
        assertEquals(5, cart.getItems().get(0).getQuantity());
    }

    @Test
    public void addIsClampedToStock() {
        Product pen = TestData.product(1, "Boli", 2.50, 3);

        assertEquals(3, cart.add(pen, 5));
        assertEquals(3, cart.getItems().get(0).getQuantity());
    }

    @Test
    public void stockLimitCountsWhatIsAlreadyInTheCart() {
        Product pen = TestData.product(1, "Boli", 2.50, 3);

        assertEquals(2, cart.add(pen, 2));
        // Solo queda 1 disponible aunque se pidan 5
        assertEquals(1, cart.add(pen, 5));
        // Ya no queda nada
        assertEquals(0, cart.add(pen, 1));
        assertEquals(3, cart.getItems().get(0).getQuantity());
    }

    @Test
    public void productWithoutStockIsNotAdded() {
        Product soldOut = TestData.product(1, "Agotado", 1.0, 0);

        assertEquals(0, cart.add(soldOut, 1));
        assertTrue(cart.getItems().isEmpty());
    }

    @Test
    public void invalidQuantityIsIgnored() {
        Product pen = TestData.product(1, "Boli", 2.50, 10);

        assertEquals(0, cart.add(pen, 0));
        assertEquals(0, cart.add(pen, -4));
        assertTrue(cart.getItems().isEmpty());
    }

    @Test
    public void decreaseLowersQuantityAndRemovesLineAtOne() {
        Product pen = TestData.product(1, "Boli", 2.50, 10);
        cart.add(pen, 2);

        cart.decrease(1L);
        assertEquals(1, cart.getItems().get(0).getQuantity());

        cart.decrease(1L);
        assertTrue(cart.getItems().isEmpty());
    }

    @Test
    public void decreaseOfUnknownProductDoesNothing() {
        cart.add(TestData.product(1, "Boli", 2.50, 10), 2);

        cart.decrease(99L);

        assertEquals(2, cart.getTotalUnits());
    }

    @Test
    public void removeDeletesWholeLine() {
        cart.add(TestData.product(1, "Boli", 2.50, 10), 4);
        cart.add(TestData.product(2, "Cuaderno", 3.00, 10), 1);

        cart.remove(1L);

        assertEquals(1, cart.getItems().size());
        assertEquals(2L, (long) cart.getItems().get(0).getProduct().getId());
    }

    @Test
    public void clearEmptiesTheCart() {
        cart.add(TestData.product(1, "Boli", 2.50, 10), 4);

        cart.clear();

        assertTrue(cart.getItems().isEmpty());
        assertEquals(0.0, cart.getTotal(), DELTA);
    }

    @Test
    public void totalAndUnitsAddUpAllLines() {
        cart.add(TestData.product(1, "Boli", 2.50, 10), 2);       // 5.00
        cart.add(TestData.product(2, "Cuaderno", 10.00, 10), 1);  // 10.00

        assertEquals(15.0, cart.getTotal(), DELTA);
        assertEquals(3, cart.getTotalUnits());
    }

    @Test
    public void itemsListCannotBeModifiedFromOutside() {
        cart.add(TestData.product(1, "Boli", 2.50, 10), 1);

        assertThrows(UnsupportedOperationException.class, () -> cart.getItems().clear());
    }

    @Test
    public void cartSurvivesAppRestart() throws Exception {
        cart.add(TestData.product(1, "Boli", 2.50, 10), 3);
        cart.add(TestData.product(2, "Cuaderno", 10.00, 10), 1);

        // "Reiniciar la app": se pierde el singleton pero SharedPreferences se conserva
        resetSingleton();
        CartManager reloaded = CartManager.getInstance(context);

        assertEquals(2, reloaded.getItems().size());
        CartItem first = reloaded.getItems().get(0);
        assertEquals("Boli", first.getProduct().getName());
        assertEquals(3, first.getQuantity());
        assertEquals(17.50, reloaded.getTotal(), DELTA);
    }

    @Test
    public void corruptSavedDataStartsWithEmptyCart() throws Exception {
        context.getSharedPreferences("dssshop_cart", 0)
                .edit().putString("items", "esto no es json{").apply();
        resetSingleton();

        CartManager reloaded = CartManager.getInstance(context);

        assertTrue(reloaded.getItems().isEmpty());
    }
}
