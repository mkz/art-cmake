package android.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;

/**
 * Base class for all Android UI widgets.
 * Phase 3b: layout and drawing are stubs.
 * Phase 3c will connect measure/layout/draw to OHOS XComponent rendering.
 */
public class View {

    // Visibility constants
    public static final int VISIBLE   = 0x00000000;
    public static final int INVISIBLE = 0x00000004;
    public static final int GONE      = 0x00000008;

    // MeasureSpec modes
    public static final int UNSPECIFIED = 0;
    public static final int EXACTLY     = 0x40000000;
    public static final int AT_MOST     = 0x80000000;

    // Common IDs
    public static final int NO_ID = -1;

    private Context     mContext;
    private ViewParent  mParent;
    private int         mId          = NO_ID;
    private int         mVisibility  = VISIBLE;
    private int         mLeft, mTop, mRight, mBottom;
    private int         mMeasuredWidth, mMeasuredHeight;
    private int         mPaddingLeft, mPaddingTop, mPaddingRight, mPaddingBottom;
    private ViewGroup.LayoutParams mLayoutParams;
    private OnClickListener mClickListener;
    private boolean     mClickable;
    private Object      mTag;

    public View(Context context) {
        mContext = context;
    }

    // --- Identity & hierarchy ---

    public Context getContext()              { return mContext; }
    public int     getId()                   { return mId; }
    public void    setId(int id)             { mId = id; }
    public ViewParent getParent()            { return mParent; }
    void  setParent(ViewParent parent)       { mParent = parent; }

    public Object getTag()                   { return mTag; }
    public void   setTag(Object tag)         { mTag = tag; }
    public View   findViewWithTag(Object tag){ return (tag != null && tag.equals(mTag)) ? this : null; }
    public View   findViewById(int id)       { return (id == mId) ? this : null; }

    // --- Visibility ---

    public int  getVisibility()              { return mVisibility; }
    public void setVisibility(int visibility){ mVisibility = visibility; }

    // --- Geometry ---

    public int getLeft()   { return mLeft; }
    public int getTop()    { return mTop; }
    public int getRight()  { return mRight; }
    public int getBottom() { return mBottom; }
    public int getWidth()  { return mRight - mLeft; }
    public int getHeight() { return mBottom - mTop; }

    public void layout(int l, int t, int r, int b) {
        mLeft = l; mTop = t; mRight = r; mBottom = b;
        onLayout(true, l, t, r, b);
    }

    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {}

    public void measure(int widthMeasureSpec, int heightMeasureSpec) {
        onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(
            MeasureSpec.getSize(widthSpec),
            MeasureSpec.getSize(heightSpec));
    }

    protected final void setMeasuredDimension(int w, int h) { mMeasuredWidth = w; mMeasuredHeight = h; }
    public int getMeasuredWidth()  { return mMeasuredWidth; }
    public int getMeasuredHeight() { return mMeasuredHeight; }

    // --- Padding ---

    public void setPadding(int l, int t, int r, int b) { mPaddingLeft=l; mPaddingTop=t; mPaddingRight=r; mPaddingBottom=b; }
    public int getPaddingLeft()   { return mPaddingLeft; }
    public int getPaddingTop()    { return mPaddingTop; }
    public int getPaddingRight()  { return mPaddingRight; }
    public int getPaddingBottom() { return mPaddingBottom; }

    // --- LayoutParams ---

    public ViewGroup.LayoutParams getLayoutParams()                          { return mLayoutParams; }
    public void setLayoutParams(ViewGroup.LayoutParams params)               { mLayoutParams = params; }

    // --- Click handling ---

    public interface OnClickListener  { void onClick(View v); }
    public interface OnLongClickListener { boolean onLongClick(View v); }

    public void    setOnClickListener(OnClickListener l)  { mClickListener = l; mClickable = (l != null); }
    public boolean isClickable()                           { return mClickable; }
    public void    setClickable(boolean clickable)         { mClickable = clickable; }
    public boolean performClick() {
        if (mClickListener != null) { mClickListener.onClick(this); return true; }
        return false;
    }

    // --- Drawing ---

    public void draw(Canvas canvas)      { onDraw(canvas); }
    protected void onDraw(Canvas canvas) {}

    public void invalidate()             {}
    public void requestLayout()          { if (mParent != null) mParent.requestLayout(); }
    public void postInvalidate()         {}

    // --- Background ---

    public void setBackgroundColor(int color) {}
    public void setBackground(Object drawable) {}

    // --- Alpha / translation (animation stubs) ---

    public float getAlpha()           { return 1f; }
    public void  setAlpha(float a)    {}
    public float getTranslationX()    { return 0f; }
    public float getTranslationY()    { return 0f; }
    public void  setTranslationX(float x) {}
    public void  setTranslationY(float y) {}

    @Override
    public String toString() {
        return getClass().getSimpleName() + "@" + Integer.toHexString(hashCode());
    }

    // --- MeasureSpec nested class ---

    public static class MeasureSpec {
        private static final int MODE_SHIFT = 30;
        public static final int UNSPECIFIED = 0;
        public static final int EXACTLY     = 0x40000000;
        public static final int AT_MOST     = 0x80000000;

        public static int makeMeasureSpec(int size, int mode) {
            return (size & ~(0x3 << MODE_SHIFT)) | (mode & (0x3 << MODE_SHIFT));
        }
        public static int getMode(int spec)  { return spec & (0x3 << MODE_SHIFT); }
        public static int getSize(int spec)  { return spec & ~(0x3 << MODE_SHIFT); }
    }
}
