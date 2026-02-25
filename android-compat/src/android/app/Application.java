package android.app;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;

/**
 * Base class for the global application state.
 * Phase 3b: minimal stub — onCreate() is called by ActivityThread.
 */
public class Application extends ContextWrapper {

    public Application() {
        super(null);  // base is attached later via attach()
    }

    /** Called by ActivityThread before Activity.onCreate(). */
    public void onCreate() {}

    /** Called by ActivityThread to wire up the base context. */
    /* package */ final void attach(Context base) {
        attachBaseContext(base);
    }
}
