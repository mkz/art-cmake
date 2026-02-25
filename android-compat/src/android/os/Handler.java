package android.os;

/**
 * A stub Handler — posts/sends run synchronously (or are dropped) in Phase 3b.
 *
 * Phase 3c will wire this up to a real OHOS event-loop if needed.
 */
public class Handler {

    public interface Callback {
        boolean handleMessage(Message msg);
    }

    private final Callback mCallback;

    public Handler() {
        this.mCallback = null;
    }

    public Handler(Looper looper) {
        this.mCallback = null;
    }

    public Handler(Callback callback) {
        this.mCallback = callback;
    }

    public Handler(Looper looper, Callback callback) {
        this.mCallback = callback;
    }

    // --- Post ---

    /** Phase 3b: run immediately (no queue). */
    public final boolean post(Runnable r) {
        if (r != null) r.run();
        return true;
    }

    public final boolean postDelayed(Runnable r, long delayMillis) {
        if (r != null) r.run();
        return true;
    }

    public final boolean postAtFrontOfQueue(Runnable r) {
        if (r != null) r.run();
        return true;
    }

    public final void removeCallbacks(Runnable r) { /* no-op */ }

    // --- Send / obtain ---

    public final Message obtainMessage()                     { return new Message(); }
    public final Message obtainMessage(int what)             { Message m = new Message(); m.what = what; return m; }
    public final Message obtainMessage(int what, Object obj) { Message m = new Message(); m.what = what; m.obj = obj; return m; }

    public final boolean sendMessage(Message msg)            { return dispatchMessage(msg); }
    public final boolean sendEmptyMessage(int what)          { return sendMessage(obtainMessage(what)); }
    public final boolean sendMessageDelayed(Message msg, long delayMillis) { return dispatchMessage(msg); }
    public final void removeMessages(int what)               { /* no-op */ }

    public boolean dispatchMessage(Message msg) {
        if (mCallback != null) return mCallback.handleMessage(msg);
        handleMessage(msg);
        return true;
    }

    public void handleMessage(Message msg) { /* override */ }

    // --- Minimal Message class ---

    public static final class Message {
        public int    what;
        public int    arg1;
        public int    arg2;
        public Object obj;

        public Message() {}
    }
}
