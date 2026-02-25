package android.graphics;

/** Axis-aligned rectangle with integer coordinates. */
public final class Rect {
    public int left, top, right, bottom;

    public Rect() {}
    public Rect(int left, int top, int right, int bottom) {
        this.left = left; this.top = top; this.right = right; this.bottom = bottom;
    }
    public Rect(Rect src) {
        if (src != null) { left = src.left; top = src.top; right = src.right; bottom = src.bottom; }
    }

    public int width()  { return right - left; }
    public int height() { return bottom - top; }
    public boolean isEmpty() { return left >= right || top >= bottom; }

    public void set(int left, int top, int right, int bottom) {
        this.left = left; this.top = top; this.right = right; this.bottom = bottom;
    }
    public void set(Rect src) { set(src.left, src.top, src.right, src.bottom); }
    public void offset(int dx, int dy) { left += dx; right += dx; top += dy; bottom += dy; }
    public boolean contains(int x, int y) { return x >= left && x < right && y >= top && y < bottom; }
    public void union(int x, int y) {
        if (x < left) left = x; if (x > right) right = x;
        if (y < top) top = y;   if (y > bottom) bottom = y;
    }

    @Override public String toString() { return "Rect(" + left + "," + top + "-" + right + "," + bottom + ")"; }
}
