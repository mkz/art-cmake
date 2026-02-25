package android.content;

import android.content.res.Resources;

/**
 * Proxies all Context calls to a wrapped base Context.
 * Activity and Application extend this.
 */
public class ContextWrapper extends Context {

    private Context mBase;

    public ContextWrapper(Context base) {
        mBase = base;
    }

    protected void attachBaseContext(Context base) {
        if (mBase != null) {
            throw new IllegalStateException("Base context already set");
        }
        mBase = base;
    }

    public Context getBaseContext() { return mBase; }

    // --- Context abstract method implementations ---

    @Override
    public Resources getResources() {
        return mBase != null ? mBase.getResources() : null;
    }

    @Override
    public String getPackageName() {
        return mBase != null ? mBase.getPackageName() : "unknown";
    }

    @Override
    public Object getSystemService(String name) {
        return mBase != null ? mBase.getSystemService(name) : null;
    }

    // --- Override forwarding methods ---

    @Override
    public ClassLoader getClassLoader() {
        return mBase != null ? mBase.getClassLoader() : super.getClassLoader();
    }

    @Override
    public java.io.File getFilesDir() {
        return mBase != null ? mBase.getFilesDir() : super.getFilesDir();
    }

    @Override
    public java.io.File getCacheDir() {
        return mBase != null ? mBase.getCacheDir() : super.getCacheDir();
    }

    @Override
    public void startActivity(Intent intent) {
        if (mBase != null) mBase.startActivity(intent);
        else super.startActivity(intent);
    }
}
