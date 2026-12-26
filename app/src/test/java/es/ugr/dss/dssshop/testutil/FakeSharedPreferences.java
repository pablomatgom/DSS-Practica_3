package es.ugr.dss.dssshop.testutil;

import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** SharedPreferences en memoria para los tests unitarios (no hay Android en la JVM). */
public class FakeSharedPreferences implements SharedPreferences {

    private final Map<String, Object> data = new HashMap<>();

    @Override
    public Map<String, ?> getAll() {
        return new HashMap<>(data);
    }

    @Override
    public String getString(String key, String defValue) {
        return data.containsKey(key) ? (String) data.get(key) : defValue;
    }

    @SuppressWarnings("unchecked")
    @Override
    public Set<String> getStringSet(String key, Set<String> defValues) {
        return data.containsKey(key) ? (Set<String>) data.get(key) : defValues;
    }

    @Override
    public int getInt(String key, int defValue) {
        return data.containsKey(key) ? (Integer) data.get(key) : defValue;
    }

    @Override
    public long getLong(String key, long defValue) {
        return data.containsKey(key) ? (Long) data.get(key) : defValue;
    }

    @Override
    public float getFloat(String key, float defValue) {
        return data.containsKey(key) ? (Float) data.get(key) : defValue;
    }

    @Override
    public boolean getBoolean(String key, boolean defValue) {
        return data.containsKey(key) ? (Boolean) data.get(key) : defValue;
    }

    @Override
    public boolean contains(String key) {
        return data.containsKey(key);
    }

    @Override
    public Editor edit() {
        return new FakeEditor();
    }

    @Override
    public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) { }

    @Override
    public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) { }

    /** Aplica los cambios a la vez al llamar a apply()/commit(), como el editor real. */
    private class FakeEditor implements Editor {

        private final Map<String, Object> pending = new HashMap<>();
        private boolean clear;

        @Override
        public Editor putString(String key, String value) {
            pending.put(key, value);
            return this;
        }

        @Override
        public Editor putStringSet(String key, Set<String> values) {
            pending.put(key, values);
            return this;
        }

        @Override
        public Editor putInt(String key, int value) {
            pending.put(key, value);
            return this;
        }

        @Override
        public Editor putLong(String key, long value) {
            pending.put(key, value);
            return this;
        }

        @Override
        public Editor putFloat(String key, float value) {
            pending.put(key, value);
            return this;
        }

        @Override
        public Editor putBoolean(String key, boolean value) {
            pending.put(key, value);
            return this;
        }

        @Override
        public Editor remove(String key) {
            pending.put(key, null);
            return this;
        }

        @Override
        public Editor clear() {
            clear = true;
            return this;
        }

        @Override
        public boolean commit() {
            if (clear) {
                data.clear();
            }
            for (Map.Entry<String, Object> entry : pending.entrySet()) {
                if (entry.getValue() == null) {
                    data.remove(entry.getKey());
                } else {
                    data.put(entry.getKey(), entry.getValue());
                }
            }
            return true;
        }

        @Override
        public void apply() {
            commit();
        }
    }
}
