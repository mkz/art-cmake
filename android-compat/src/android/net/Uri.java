package android.net;

/** Minimal Uri — wraps a string URI. */
public final class Uri {
    private final String mUri;
    private Uri(String uri) { mUri = uri; }

    public static Uri parse(String uriString) { return new Uri(uriString); }
    public static Uri fromFile(java.io.File file) { return new Uri("file://" + file.getAbsolutePath()); }

    public String getScheme()   { int i = mUri.indexOf("://"); return i < 0 ? null : mUri.substring(0, i); }
    public String getPath()     { int i = mUri.indexOf("://"); if (i < 0) return mUri; int j = mUri.indexOf('/', i + 3); return j < 0 ? "" : mUri.substring(j); }
    public String getHost()     { int i = mUri.indexOf("://"); if (i < 0) return null; int j = mUri.indexOf('/', i + 3); return j < 0 ? mUri.substring(i + 3) : mUri.substring(i + 3, j); }
    public boolean isEmpty()    { return mUri == null || mUri.isEmpty(); }

    @Override public String toString() { return mUri; }
    @Override public boolean equals(Object o) { return o instanceof Uri && mUri.equals(((Uri) o).mUri); }
    @Override public int hashCode() { return mUri.hashCode(); }
}
