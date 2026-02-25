package android.graphics;

/**
 * Drawing canvas stub.
 * Phase 3b: no-op implementation sufficient for View.onDraw() to compile.
 * Phase 3c will connect this to OHOS native_drawing APIs via JNI.
 */
public class Canvas {
    public Canvas() {}

    // Geometry
    public void drawColor(int color) {}
    public void drawRect(float left, float top, float right, float bottom, Paint paint) {}
    public void drawRect(Rect r, Paint paint) {}
    public void drawCircle(float cx, float cy, float radius, Paint paint) {}
    public void drawLine(float x0, float y0, float x1, float y1, Paint paint) {}
    public void drawBitmap(Bitmap bitmap, float left, float top, Paint paint) {}
    public void drawText(String text, float x, float y, Paint paint) {}
    public void drawText(CharSequence text, int start, int end, float x, float y, Paint paint) {}

    // Transform
    public void save() {}
    public void restore() {}
    public int saveCount() { return 0; }
    public void translate(float dx, float dy) {}
    public void scale(float sx, float sy) {}
    public void rotate(float degrees) {}
    public void clipRect(float left, float top, float right, float bottom) {}

    // Dimensions
    public int getWidth()  { return 0; }
    public int getHeight() { return 0; }
}
