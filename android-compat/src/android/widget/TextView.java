package android.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.Log;
import android.view.View;
import android.view.Gravity;

/**
 * A view that displays text.
 *
 * Phase 3b: setText() stores the text and logs it to HiLog/stdout.
 *           draw() paints it using the stub Canvas.
 * Phase 3c: draw() will call OHOS OH_Drawing_CanvasDrawString.
 */
public class TextView extends View {

    private static final String TAG = "TextView";

    private CharSequence mText    = "";
    private float        mTextSize = 14f;   // sp
    private int          mTextColor = Color.BLACK;
    private int          mGravity  = Gravity.TOP | Gravity.LEFT;
    private int          mMaxLines = Integer.MAX_VALUE;
    private boolean      mSingleLine = false;
    private int          mHint      = 0;
    private CharSequence mHintText  = null;
    protected final Paint mPaint    = new Paint();

    public TextView(Context context) {
        super(context);
        mPaint.setTextSize(mTextSize);
        mPaint.setColor(mTextColor);
    }

    // --- Text ---

    public void setText(CharSequence text) {
        mText = (text != null) ? text : "";
        Log.i(TAG, "setText: \"" + mText + "\"");
        invalidate();
    }

    public void setText(String text)   { setText((CharSequence) text); }
    public void setText(int resId)     { setText("@string/0x" + Integer.toHexString(resId)); }

    public CharSequence getText()      { return mText; }
    public String       getTextString(){ return mText.toString(); }

    // --- Hint ---

    public void setHint(CharSequence hint) { mHintText = hint; }
    public void setHint(int resId)         { mHintText = "@string/0x" + Integer.toHexString(resId); }
    public CharSequence getHint()          { return mHintText; }

    // --- Text appearance ---

    public void setTextSize(float size)      { mTextSize = size; mPaint.setTextSize(size); invalidate(); }
    public void setTextSize(int unit, float size) { setTextSize(size); }
    public float getTextSize()               { return mTextSize; }

    public void setTextColor(int color)      { mTextColor = color; mPaint.setColor(color); invalidate(); }
    public int  getCurrentTextColor()        { return mTextColor; }

    public void setTypeface(Object typeface) {}
    public void setTypeface(Object typeface, int style) {}

    // --- Layout ---

    public void setGravity(int gravity)     { mGravity = gravity; invalidate(); }
    public int  getGravity()                { return mGravity; }

    public void setSingleLine()              { mSingleLine = true; }
    public void setSingleLine(boolean single){ mSingleLine = single; }
    public boolean isSingleLine()            { return mSingleLine; }

    public void setMaxLines(int maxLines)    { mMaxLines = maxLines; }
    public int  getMaxLines()                { return mMaxLines; }

    public void setLines(int lines)          { mMaxLines = lines; }
    public void setEllipsize(Object where)   {}

    // --- Measure ---

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int w = (int) mPaint.measureText(mText.toString()) + getPaddingLeft() + getPaddingRight();
        int h = (int) (mPaint.getFontSpacing() + getPaddingTop() + getPaddingBottom());
        setMeasuredDimension(
            resolveSize(w, widthSpec),
            resolveSize(h, heightSpec));
    }

    private int resolveSize(int desired, int spec) {
        int mode = MeasureSpec.getMode(spec);
        int size = MeasureSpec.getSize(spec);
        switch (mode) {
            case MeasureSpec.EXACTLY: return size;
            case MeasureSpec.AT_MOST: return Math.min(desired, size);
            default:                  return desired;
        }
    }

    // --- Draw ---

    @Override
    protected void onDraw(Canvas canvas) {
        // Phase 3b: logs text; Phase 3c will call OHOS drawing API
        float x = getPaddingLeft();
        float y = getPaddingTop() - mPaint.ascent();
        canvas.drawText(mText.toString(), x, y, mPaint);
    }

    @Override
    public String toString() {
        return "TextView{text=\"" + mText + "\"}";
    }
}
