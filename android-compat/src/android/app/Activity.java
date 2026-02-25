package android.app;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.util.Log;
import android.graphics.Canvas;
import android.view.View;

/**
 * Base class for all Android activities.
 *
 * Phase 3b: Lifecycle stubs + setContentView() that calls draw() on the
 * view tree so TextView.onDraw() produces visible output.
 *
 * Phase 3c: setContentView() will hand the view tree to an OHOS XComponent.
 */
public class Activity extends ContextWrapper {

    private static final String TAG = "Activity";

    private Application mApplication;
    private View        mContentView;
    private String      mTitle = "";

    public Activity() {
        super(null);  // base context attached via attach()
    }

    // --- Lifecycle ---

    protected void onCreate(Bundle savedInstanceState) {
        Log.i(TAG, getClass().getSimpleName() + ".onCreate()");
    }

    protected void onStart()   { Log.i(TAG, getClass().getSimpleName() + ".onStart()"); }
    protected void onResume()  { Log.i(TAG, getClass().getSimpleName() + ".onResume()"); }
    protected void onPause()   { Log.i(TAG, getClass().getSimpleName() + ".onPause()"); }
    protected void onStop()    { Log.i(TAG, getClass().getSimpleName() + ".onStop()"); }
    protected void onDestroy() { Log.i(TAG, getClass().getSimpleName() + ".onDestroy()"); }

    // --- Content view ---

    /**
     * Phase 3b: stores the view, performs a measure/layout/draw pass so
     * any setText() output appears on stdout.
     */
    public void setContentView(View view) {
        mContentView = view;
        Log.i(TAG, "setContentView: " + view);

        // Trigger a synthetic measure + layout + draw so TextView logs its text.
        int screenW = 1080, screenH = 1920;
        int wSpec = View.MeasureSpec.makeMeasureSpec(screenW, View.MeasureSpec.EXACTLY);
        int hSpec = View.MeasureSpec.makeMeasureSpec(screenH, View.MeasureSpec.EXACTLY);
        view.measure(wSpec, hSpec);
        view.layout(0, 0, screenW, screenH);
        view.draw(new Canvas());   // stub Canvas — no-op draw in Phase 3b
    }

    public void setContentView(int layoutResId) {
        Log.i(TAG, "setContentView(resId=0x" + Integer.toHexString(layoutResId) + ") — no-op in Phase 3b");
    }

    public View getContentView() { return mContentView; }

    /** Convenience: find a view inside the content view tree by id. */
    @SuppressWarnings("unchecked")
    public <T extends View> T findViewById(int id) {
        if (mContentView == null) return null;
        return (T) mContentView.findViewById(id);
    }

    // --- Window / title ---

    public void setTitle(CharSequence title) { mTitle = title != null ? title.toString() : ""; }
    public void setTitle(int resId)          { mTitle = "@string/0x" + Integer.toHexString(resId); }
    public CharSequence getTitle()           { return mTitle; }

    // --- Finish ---

    public void finish() { Log.i(TAG, getClass().getSimpleName() + ".finish()"); }

    // --- Application ---

    public Application getApplication() { return mApplication; }

    // --- Intent ---

    public Intent getIntent() { return new Intent(); }

    public void startActivity(Intent intent) {
        Log.i(TAG, "startActivity: " + intent);
    }

    // --- Called by ActivityThread ---

    /* package */ void attach(Context base, Application app) {
        attachBaseContext(base);
        mApplication = app;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "@" + Integer.toHexString(hashCode());
    }
}
