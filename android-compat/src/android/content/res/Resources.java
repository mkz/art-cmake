package android.content.res;

/**
 * Minimal Resources stub.
 * Real resource loading (XML layouts, strings, drawables) is Phase 3c.
 * For Phase 3b, programmatic UI does not need this to actually resolve IDs.
 */
public class Resources {
    public Resources() {}
    public Resources(AssetManager assets) {}

    public static final class NotFoundException extends RuntimeException {
        public NotFoundException(String msg) { super(msg); }
    }

    public String getString(int id)                     { return "@string/0x" + Integer.toHexString(id); }
    public String getString(int id, Object... args)     { return getString(id); }
    public String[] getStringArray(int id)              { return new String[0]; }
    public int getInteger(int id)                       { return 0; }
    public int[] getIntArray(int id)                    { return new int[0]; }
    public float getDimension(int id)                   { return 0f; }
    public int getDimensionPixelSize(int id)            { return 0; }
    public int getDimensionPixelOffset(int id)          { return 0; }
    public int getColor(int id)                         { return android.graphics.Color.BLACK; }
    public boolean getBoolean(int id)                   { return false; }
    public android.graphics.Bitmap getBitmap(int id)   { return null; }

    public DisplayMetrics getDisplayMetrics() { return new DisplayMetrics(); }

    public static class DisplayMetrics {
        public float density      = 2.0f;   // hdpi placeholder
        public float scaledDensity = 2.0f;
        public float xdpi         = 320f;
        public float ydpi         = 320f;
        public int   widthPixels  = 1080;
        public int   heightPixels = 1920;
        public int   densityDpi   = 320;
        public static final int DENSITY_DEFAULT = 160;
    }
}
