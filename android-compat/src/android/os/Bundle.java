package android.os;

import java.util.HashMap;
import java.util.Set;

/**
 * Minimal Bundle: a typed key-value store.
 * Covers the methods most commonly used in Activity.onCreate and similar.
 */
public final class Bundle {
    private final HashMap<String, Object> map = new HashMap<>();

    public Bundle() {}
    public Bundle(Bundle b) { if (b != null) map.putAll(b.map); }

    // --- String ---
    public void putString(String key, String value)           { map.put(key, value); }
    public String getString(String key)                       { return (String) map.get(key); }
    public String getString(String key, String defaultValue)  { Object v = map.get(key); return v instanceof String ? (String) v : defaultValue; }

    // --- int ---
    public void putInt(String key, int value)                 { map.put(key, value); }
    public int getInt(String key)                             { return getInt(key, 0); }
    public int getInt(String key, int defaultValue)           { Object v = map.get(key); return v instanceof Integer ? (Integer) v : defaultValue; }

    // --- long ---
    public void putLong(String key, long value)               { map.put(key, value); }
    public long getLong(String key)                           { return getLong(key, 0L); }
    public long getLong(String key, long defaultValue)        { Object v = map.get(key); return v instanceof Long ? (Long) v : defaultValue; }

    // --- boolean ---
    public void putBoolean(String key, boolean value)         { map.put(key, value); }
    public boolean getBoolean(String key)                     { return getBoolean(key, false); }
    public boolean getBoolean(String key, boolean defaultValue){ Object v = map.get(key); return v instanceof Boolean ? (Boolean) v : defaultValue; }

    // --- float ---
    public void putFloat(String key, float value)             { map.put(key, value); }
    public float getFloat(String key)                         { return getFloat(key, 0f); }
    public float getFloat(String key, float defaultValue)     { Object v = map.get(key); return v instanceof Float ? (Float) v : defaultValue; }

    // --- Object (Parcelable compat stub) ---
    public void putParcelable(String key, Object value)       { map.put(key, value); }
    @SuppressWarnings("unchecked")
    public <T> T getParcelable(String key)                    { return (T) map.get(key); }
    public void putSerializable(String key, java.io.Serializable value) { map.put(key, value); }
    @SuppressWarnings("unchecked")
    public <T extends java.io.Serializable> T getSerializable(String key) { return (T) map.get(key); }

    // --- Utility ---
    public boolean containsKey(String key)  { return map.containsKey(key); }
    public void remove(String key)          { map.remove(key); }
    public void clear()                     { map.clear(); }
    public boolean isEmpty()               { return map.isEmpty(); }
    public int size()                      { return map.size(); }
    public Set<String> keySet()            { return map.keySet(); }

    @Override
    public String toString() { return "Bundle" + map.toString(); }
}
