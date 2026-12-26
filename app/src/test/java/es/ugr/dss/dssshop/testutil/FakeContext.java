package es.ugr.dss.dssshop.testutil;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.Map;

/**
 * Context mínimo para los tests: solo sirve SharedPreferences en memoria.
 * Pedir dos veces el mismo nombre devuelve el mismo objeto, igual que Android,
 * así se puede comprobar que el carrito se recupera tras "reiniciar la app".
 */
public class FakeContext extends ContextWrapper {

    private final Map<String, SharedPreferences> preferences = new HashMap<>();

    public FakeContext() {
        super(null);
    }

    @Override
    public Context getApplicationContext() {
        return this;
    }

    @Override
    public SharedPreferences getSharedPreferences(String name, int mode) {
        return preferences.computeIfAbsent(name, n -> new FakeSharedPreferences());
    }
}
