package es.ugr.dss.dssshop.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import es.ugr.dss.dssshop.model.Product;

/** Búsqueda de productos por nombre en el catálogo. */
public class ProductFilterTest {

    private final List<Product> catalog = Arrays.asList(
            new Product("Camiseta de algodón", 12.0, 37, null),
            new Product("Camiseta técnica", 18.5, 2, null),
            new Product("Taza de cerámica", 7.5, 0, null),
            new Product("Sudadera con capucha", 34.99, 14, null));

    @Test
    public void emptyOrNullQueryReturnsEveryProduct() {
        assertEquals(4, ProductFilter.byName(catalog, "").size());
        assertEquals(4, ProductFilter.byName(catalog, "   ").size());
        assertEquals(4, ProductFilter.byName(catalog, null).size());
    }

    @Test
    public void queryMatchesPartOfTheNameKeepingTheOrder() {
        List<Product> found = ProductFilter.byName(catalog, "camiseta");

        assertEquals(2, found.size());
        assertEquals("Camiseta de algodón", found.get(0).getName());
        assertEquals("Camiseta técnica", found.get(1).getName());
    }

    @Test
    public void queryIgnoresCase() {
        assertEquals(1, ProductFilter.byName(catalog, "TAZA").size());
    }

    @Test
    public void queryIgnoresAccentsInBothDirections() {
        assertEquals("Camiseta técnica", ProductFilter.byName(catalog, "tecnica").get(0).getName());
        assertEquals("Taza de cerámica", ProductFilter.byName(catalog, "CERÁMICA").get(0).getName());
        assertEquals("Camiseta de algodón", ProductFilter.byName(catalog, "algodon").get(0).getName());
    }

    @Test
    public void queryWithoutMatchesGivesAnEmptyList() {
        assertTrue(ProductFilter.byName(catalog, "zapatillas").isEmpty());
    }

    @Test
    public void resultIsANewListAndDoesNotChangeTheCatalog() {
        List<Product> found = ProductFilter.byName(catalog, "taza");
        found.clear();

        assertEquals(4, catalog.size());
    }
}
