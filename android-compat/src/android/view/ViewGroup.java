package android.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import java.util.ArrayList;

/**
 * A View that can contain other Views.
 * Phase 3b: addView/removeView work; measure/layout/draw iterate children.
 */
public abstract class ViewGroup extends View implements ViewParent {

    protected final ArrayList<View> mChildren = new ArrayList<>();

    public ViewGroup(Context context) {
        super(context);
    }

    // --- Child management ---

    public void addView(View child) {
        if (child == null) throw new IllegalArgumentException("child is null");
        child.setParent(this);
        mChildren.add(child);
    }

    public void addView(View child, int index) {
        child.setParent(this);
        mChildren.add(index, child);
    }

    public void addView(View child, LayoutParams params) {
        child.setLayoutParams(params);
        addView(child);
    }

    public void addView(View child, int width, int height) {
        child.setLayoutParams(new LayoutParams(width, height));
        addView(child);
    }

    public void removeView(View child) {
        if (mChildren.remove(child)) child.setParent(null);
    }

    public void removeAllViews() {
        for (View c : mChildren) c.setParent(null);
        mChildren.clear();
    }

    public int  getChildCount()         { return mChildren.size(); }
    public View getChildAt(int index)   { return mChildren.get(index); }

    @Override
    public View findViewWithTag(Object tag) {
        if (tag != null && tag.equals(getTag())) return this;
        for (View c : mChildren) {
            View v = c.findViewWithTag(tag);
            if (v != null) return v;
        }
        return null;
    }

    @Override
    public View findViewById(int id) {
        if (id == getId()) return this;
        for (View c : mChildren) {
            View v = c.findViewById(id);
            if (v != null) return v;
        }
        return null;
    }

    // --- ViewParent implementation ---

    @Override public void requestLayout()                               { super.requestLayout(); }
    @Override public void invalidateChild(View child, Rect dirty)       { invalidate(); }
    @Override public ViewParent getParent()                             { return super.getParent(); }
    @Override public boolean requestChildFocus(View child, View focused){ return false; }
    @Override public boolean isLayoutRequested()                        { return false; }

    // --- Measure / layout / draw children ---

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        for (View child : mChildren) {
            child.measure(widthSpec, heightSpec);
        }
        super.onMeasure(widthSpec, heightSpec);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        for (View child : mChildren) {
            child.layout(left, top, right, bottom);
        }
    }

    @Override
    public void draw(Canvas canvas) {
        super.draw(canvas);
        for (View child : mChildren) {
            if (child.getVisibility() == VISIBLE) child.draw(canvas);
        }
    }

    // --- LayoutParams ---

    public static class LayoutParams {
        public static final int MATCH_PARENT  = -1;
        public static final int WRAP_CONTENT  = -2;
        public static final int FILL_PARENT   = -1;  // deprecated alias

        public int width;
        public int height;

        public LayoutParams(int width, int height) {
            this.width = width;
            this.height = height;
        }

        public LayoutParams(LayoutParams src) {
            this.width = src.width;
            this.height = src.height;
        }
    }

    public static class MarginLayoutParams extends LayoutParams {
        public int leftMargin, topMargin, rightMargin, bottomMargin;

        public MarginLayoutParams(int width, int height) { super(width, height); }
        public MarginLayoutParams(LayoutParams src) { super(src); }

        public void setMargins(int l, int t, int r, int b) {
            leftMargin = l; topMargin = t; rightMargin = r; bottomMargin = b;
        }
    }
}
