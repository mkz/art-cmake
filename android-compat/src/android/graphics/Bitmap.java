package android.graphics;

/** Bitmap stub — pixel buffer placeholder for Phase 3b. */
public final class Bitmap {
    public enum Config { ALPHA_8, RGB_565, ARGB_8888 }

    private final int mWidth, mHeight;
    private final Config mConfig;

    private Bitmap(int w, int h, Config c) { mWidth = w; mHeight = h; mConfig = c; }

    public static Bitmap createBitmap(int width, int height, Config config) {
        return new Bitmap(width, height, config);
    }

    public int getWidth()   { return mWidth; }
    public int getHeight()  { return mHeight; }
    public Config getConfig() { return mConfig; }
    public boolean isRecycled() { return false; }
    public void recycle() {}
    public int getPixel(int x, int y) { return 0; }
    public void setPixel(int x, int y, int color) {}

    @Override public String toString() { return "Bitmap(" + mWidth + "x" + mHeight + ")"; }
}
