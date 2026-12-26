package es.ugr.dss.dssshop.util;

import static org.junit.Assert.assertEquals;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Locale;

/** Texto de distancia del mapa. */
public class MapFormatTest {

    private Locale original;

    @Before
    public void setUp() {
        original = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("es-ES")); // coma decimal, como en el móvil del usuario
    }

    @After
    public void tearDown() {
        Locale.setDefault(original);
    }

    @Test
    public void distanceUnderOneKilometerIsInMeters() {
        assertEquals("616 m", MapFormat.distance(616.4));
        assertEquals("0 m", MapFormat.distance(0));
        assertEquals("999 m", MapFormat.distance(999));
    }

    @Test
    public void distanceFromOneKilometerIsInKilometers() {
        assertEquals("1,0 km", MapFormat.distance(1000));
        assertEquals("2,3 km", MapFormat.distance(2340));
        assertEquals("12,5 km", MapFormat.distance(12500));
    }
}
