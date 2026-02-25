package android.app;

import android.content.Context;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Looper;
import android.util.Log;

import java.lang.reflect.Constructor;

/**
 * Minimal ActivityThread — the entry point when dalvikvm64 is invoked.
 *
 * Usage:
 *   dalvikvm64 -cp android-compat.dex:app.dex android.app.ActivityThread \
 *       com.example.hello.MainActivity
 *
 * Phase 3b: drives the full Android activity lifecycle synchronously so that
 * TextView.setText() output appears on stdout via Log.i().
 */
public final class ActivityThread {

    private static final String TAG = "ActivityThread";

    private ActivityThread() {}

    // ---------------------------------------------------------------------------
    // Entry point
    // ---------------------------------------------------------------------------

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.err.println("Usage: ActivityThread <fully-qualified-activity-class>");
            System.exit(1);
        }

        String activityClassName = args[0];
        Log.i(TAG, "Starting activity: " + activityClassName);

        Looper.prepareMainLooper();

        // Build the minimal context the activity needs.
        Context baseContext = createBaseContext();

        // Create and initialise the Application.
        Application app = new Application();
        app.attach(baseContext);
        app.onCreate();

        // Reflectively instantiate the Activity subclass.
        Class<?> activityClass = Class.forName(activityClassName);
        if (!Activity.class.isAssignableFrom(activityClass)) {
            throw new IllegalArgumentException(activityClassName + " is not an Activity");
        }
        Activity activity = (Activity) activityClass.getDeclaredConstructor().newInstance();
        activity.attach(baseContext, app);

        // --- Lifecycle ---
        Bundle savedState = null;
        activity.onCreate(savedState);
        activity.onStart();
        activity.onResume();

        Log.i(TAG, "Activity running — entering (stub) main loop");

        // Phase 3b: no real event loop; app is effectively single-shot.
        // In Phase 3c this will become the OHOS event loop.
        Looper.loop();

        // Graceful teardown.
        activity.onPause();
        activity.onStop();
        activity.onDestroy();

        Log.i(TAG, "ActivityThread exiting normally");
    }

    // ---------------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------------

    private static Context createBaseContext() {
        return new Context() {
            private final Resources  mResources    = new Resources(new AssetManager());
            private final String     mPackageName  = "com.example.hello";

            @Override public Resources getResources()            { return mResources; }
            @Override public String    getPackageName()          { return mPackageName; }
            @Override public Object    getSystemService(String name) { return null; }
        };
    }
}
