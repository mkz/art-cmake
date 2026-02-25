package android.util;

/**
 * Android Log shim.
 * Routes to System.out/err; on OHOS these are visible via `hdc shell logcat`
 * or captured by the shell that launched dalvikvm64.
 * A future phase can wire this to OH_LOG_Print via JNI.
 */
public final class Log {
    public static final int VERBOSE = 2;
    public static final int DEBUG   = 3;
    public static final int INFO    = 4;
    public static final int WARN    = 5;
    public static final int ERROR   = 6;
    public static final int ASSERT  = 7;

    private Log() {}

    public static int v(String tag, String msg)                    { return println(VERBOSE, tag, msg); }
    public static int v(String tag, String msg, Throwable tr)      { return println(VERBOSE, tag, msg + '\n' + getStackTrace(tr)); }
    public static int d(String tag, String msg)                    { return println(DEBUG,   tag, msg); }
    public static int d(String tag, String msg, Throwable tr)      { return println(DEBUG,   tag, msg + '\n' + getStackTrace(tr)); }
    public static int i(String tag, String msg)                    { return println(INFO,    tag, msg); }
    public static int i(String tag, String msg, Throwable tr)      { return println(INFO,    tag, msg + '\n' + getStackTrace(tr)); }
    public static int w(String tag, String msg)                    { return println(WARN,    tag, msg); }
    public static int w(String tag, String msg, Throwable tr)      { return println(WARN,    tag, msg + '\n' + getStackTrace(tr)); }
    public static int w(String tag, Throwable tr)                  { return println(WARN,    tag, getStackTrace(tr)); }
    public static int e(String tag, String msg)                    { return println(ERROR,   tag, msg); }
    public static int e(String tag, String msg, Throwable tr)      { return println(ERROR,   tag, msg + '\n' + getStackTrace(tr)); }
    public static int wtf(String tag, String msg)                  { return println(ASSERT,  tag, msg); }
    public static int wtf(String tag, String msg, Throwable tr)    { return println(ASSERT,  tag, msg + '\n' + getStackTrace(tr)); }

    public static boolean isLoggable(String tag, int level) { return true; }

    public static int println(int priority, String tag, String msg) {
        String prefix = levelChar(priority) + "/" + tag + ": ";
        if (priority >= WARN) {
            System.err.println(prefix + msg);
        } else {
            System.out.println(prefix + msg);
        }
        return prefix.length() + (msg != null ? msg.length() : 4);
    }

    public static String getStackTraceString(Throwable tr) {
        return getStackTrace(tr);
    }

    private static char levelChar(int priority) {
        switch (priority) {
            case VERBOSE: return 'V';
            case DEBUG:   return 'D';
            case INFO:    return 'I';
            case WARN:    return 'W';
            case ERROR:   return 'E';
            case ASSERT:  return 'A';
            default:      return '?';
        }
    }

    private static String getStackTrace(Throwable tr) {
        if (tr == null) return "";
        java.io.StringWriter sw = new java.io.StringWriter();
        tr.printStackTrace(new java.io.PrintWriter(sw));
        return sw.toString();
    }
}
