package android.content.res;

/** AssetManager stub — real asset loading is Phase 3c. */
public final class AssetManager {
    public java.io.InputStream open(String fileName) throws java.io.IOException {
        throw new java.io.IOException("AssetManager not implemented (Phase 3c)");
    }
    public String[] list(String path) throws java.io.IOException { return new String[0]; }
    public void close() {}
}
