package android.content;

/**
 * Minimal Intent — stores action, component, and extras.
 * Phase 3c will wire startActivity to the OHOS router.
 */
public class Intent {
    public static final String ACTION_MAIN     = "android.intent.action.MAIN";
    public static final String ACTION_VIEW     = "android.intent.action.VIEW";
    public static final String ACTION_SEND     = "android.intent.action.SEND";
    public static final String ACTION_PICK     = "android.intent.action.PICK";
    public static final String ACTION_EDIT     = "android.intent.action.EDIT";
    public static final String CATEGORY_LAUNCHER = "android.intent.category.LAUNCHER";
    public static final String EXTRA_TEXT      = "android.intent.extra.TEXT";
    public static final int    FLAG_ACTIVITY_NEW_TASK              = 0x10000000;
    public static final int    FLAG_ACTIVITY_CLEAR_TOP             = 0x04000000;
    public static final int    FLAG_ACTIVITY_SINGLE_TOP            = 0x20000000;

    private String mAction;
    private String mData;
    private android.os.Bundle mExtras;
    private int mFlags;

    public Intent() {}
    public Intent(String action) { mAction = action; }
    public Intent(Context ctx, Class<?> cls) { mAction = ACTION_MAIN; }
    public Intent(String action, android.net.Uri data) { mAction = action; mData = data != null ? data.toString() : null; }

    public String getAction() { return mAction; }
    public Intent setAction(String action) { mAction = action; return this; }
    public int getFlags() { return mFlags; }
    public Intent addFlags(int flags) { mFlags |= flags; return this; }
    public Intent setFlags(int flags) { mFlags = flags; return this; }

    public Intent putExtra(String name, String value) { extras().putString(name, value); return this; }
    public Intent putExtra(String name, int value)    { extras().putInt(name, value); return this; }
    public Intent putExtra(String name, boolean value){ extras().putBoolean(name, value); return this; }
    public String getStringExtra(String name)          { return mExtras != null ? mExtras.getString(name) : null; }
    public int getIntExtra(String name, int def)       { return mExtras != null ? mExtras.getInt(name, def) : def; }
    public boolean getBooleanExtra(String name, boolean def) { return mExtras != null ? mExtras.getBoolean(name, def) : def; }
    public android.os.Bundle getExtras()               { return mExtras; }

    private android.os.Bundle extras() {
        if (mExtras == null) mExtras = new android.os.Bundle();
        return mExtras;
    }

    @Override
    public String toString() {
        return "Intent{action=" + mAction + ", flags=0x" + Integer.toHexString(mFlags) + "}";
    }
}
