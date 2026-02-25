package android.graphics;

/** Paint stub — holds drawing attributes. */
public class Paint {
    public enum Style { FILL, STROKE, FILL_AND_STROKE }
    public enum Align { LEFT, CENTER, RIGHT }
    public enum Cap   { BUTT, ROUND, SQUARE }
    public enum Join  { MITER, ROUND, BEVEL }

    private int   mColor = Color.BLACK;
    private float mTextSize = 12f;
    private float mStrokeWidth = 0f;
    private Style mStyle = Style.FILL;
    private boolean mAntiAlias = false;

    public Paint() {}
    public Paint(Paint src) {
        if (src != null) {
            mColor = src.mColor; mTextSize = src.mTextSize;
            mStrokeWidth = src.mStrokeWidth; mStyle = src.mStyle;
            mAntiAlias = src.mAntiAlias;
        }
    }

    public void   setColor(int color)         { mColor = color; }
    public int    getColor()                  { return mColor; }
    public void   setAlpha(int a)             { mColor = (mColor & 0x00FFFFFF) | (a << 24); }
    public int    getAlpha()                  { return Color.alpha(mColor); }
    public void   setTextSize(float size)     { mTextSize = size; }
    public float  getTextSize()               { return mTextSize; }
    public void   setStrokeWidth(float w)     { mStrokeWidth = w; }
    public float  getStrokeWidth()            { return mStrokeWidth; }
    public void   setStyle(Style style)       { mStyle = style; }
    public Style  getStyle()                  { return mStyle; }
    public void   setAntiAlias(boolean aa)    { mAntiAlias = aa; }
    public boolean isAntiAlias()              { return mAntiAlias; }
    public void   setTextAlign(Align align)   {}
    public void   setStrokeCap(Cap cap)       {}
    public void   setStrokeJoin(Join join)    {}
    public float  measureText(String text)    { return text == null ? 0f : text.length() * mTextSize * 0.6f; }
    public float  measureText(CharSequence text, int start, int end) {
        return (end - start) * mTextSize * 0.6f;
    }
    public float  descent()                   { return mTextSize * 0.2f; }
    public float  ascent()                    { return -mTextSize * 0.8f; }
    public float  getFontSpacing()            { return mTextSize; }
}
