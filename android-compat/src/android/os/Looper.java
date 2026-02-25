package android.os;

/**
 * A stub Looper — no message queue is needed for Phase 3b/3c.
 * The main Looper is a singleton that Activity code can reference.
 */
public final class Looper {

    private static final Looper sMainLooper = new Looper();

    private Looper() {}

    public static void prepareMainLooper() { /* no-op */ }
    public static void prepare()           { /* no-op */ }

    /** Returns the main-thread Looper (never null). */
    public static Looper getMainLooper()   { return sMainLooper; }
    public static Looper myLooper()        { return sMainLooper; }

    /**
     * Phase 3b: loop() does nothing — our stub ActivityThread drives
     * the lifecycle directly.
     */
    public static void loop() { /* no-op */ }

    public void quit()     { /* no-op */ }
    public void quitSafely() { /* no-op */ }

    public boolean isCurrentThread() { return true; }

    @Override
    public String toString() { return "Looper{main}"; }
}
