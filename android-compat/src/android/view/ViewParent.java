package android.view;

/** Subset of ViewParent used by View and ViewGroup. */
public interface ViewParent {
    void requestLayout();
    void invalidateChild(View child, android.graphics.Rect dirty);
    ViewParent getParent();
    boolean requestChildFocus(View child, View focused);
    boolean isLayoutRequested();
}
