package android.content;

import android.content.res.Resources;

/**
 * Android Context — base class for anything that needs access to
 * application resources and system services.
 *
 * Abstract methods are the minimum a concrete subclass must provide.
 * Concrete helpers (getString, etc.) delegate to getResources().
 */
public abstract class Context {

    // System service name constants (most commonly used subset)
    public static final String WINDOW_SERVICE          = "window";
    public static final String LAYOUT_INFLATER_SERVICE = "layout_inflater";
    public static final String ACTIVITY_SERVICE        = "activity";
    public static final String ALARM_SERVICE           = "alarm";
    public static final String CONNECTIVITY_SERVICE    = "connectivity";
    public static final String SENSOR_SERVICE          = "sensor";
    public static final String AUDIO_SERVICE           = "audio";
    public static final String VIBRATOR_SERVICE        = "vibrator";
    public static final String INPUT_METHOD_SERVICE    = "input_method";
    public static final String NOTIFICATION_SERVICE    = "notification";
    public static final String DOWNLOAD_SERVICE        = "download";
    public static final String STORAGE_SERVICE         = "storage";
    public static final String CAMERA_SERVICE          = "camera";
    public static final String LOCATION_SERVICE        = "location";

    // --- Abstract interface (concrete subclasses must implement) ---

    public abstract Resources getResources();
    public abstract String    getPackageName();
    public abstract Object    getSystemService(String name);

    // --- Convenience methods with default implementations ---

    public String getString(int resId) {
        Resources r = getResources();
        return (r != null) ? r.getString(resId) : "@string/0x" + Integer.toHexString(resId);
    }

    public String getString(int resId, Object... formatArgs) {
        return getString(resId);
    }

    public Resources.DisplayMetrics getDisplayMetrics() {
        Resources r = getResources();
        return (r != null) ? r.getDisplayMetrics() : new Resources.DisplayMetrics();
    }

    public ClassLoader getClassLoader() {
        return getClass().getClassLoader();
    }

    public android.content.res.AssetManager getAssets() {
        return null;  // Phase 3c
    }

    public String getPackageCodePath() {
        return "/data/local/tmp";
    }

    public java.io.File getFilesDir() {
        return new java.io.File("/data/local/tmp");
    }

    public java.io.File getCacheDir() {
        return new java.io.File("/data/local/tmp/cache");
    }

    /** Start another activity (stub — Phase 3c will wire to OHOS router). */
    public void startActivity(Intent intent) {
        android.util.Log.i("Context", "startActivity: " + intent);
    }

    /** Send an ordered broadcast (stub). */
    public void sendBroadcast(Intent intent) {}

    /** Register a broadcast receiver (stub). */
    public android.content.Intent registerReceiver(Object receiver, Object filter) { return null; }

    /** Bind to a service (stub). */
    public boolean bindService(Intent service, Object conn, int flags) { return false; }
    public void unbindService(Object conn) {}

    /** Run on main thread (stub — posts immediately for now). */
    public void runOnUiThread(Runnable action) { action.run(); }
}
