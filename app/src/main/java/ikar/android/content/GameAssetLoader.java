package ikar.android.content;

import ikar.android.util.ObjectList;
import ikar.android.boot.IkarBootConfig;

public final class GameAssetLoader {

    private static final int READ_SOURCE_MEMORY_CACHE = 2;

    private static final int READ_SOURCE_APK_ASSETS = 3;

    protected static int assetArchiveMode = 0;

    protected static int assetArchiveFlags = 0;

    private static String assetRootPrefix = null;

    private static ObjectList cachedAssetPaths = new ObjectList();

    private static ObjectList cachedAssetBytes = new ObjectList();

    private String scratchPath;

    private int readSourceKind = READ_SOURCE_APK_ASSETS;

    private GameAssetLoader() {
        this.scratchPath = null;
    }

    public static void setAssetRootPrefix(String rootPrefix) {
        assetArchiveMode = 2;
        assetArchiveFlags = 8;
        assetRootPrefix = rootPrefix;
        if (rootPrefix.endsWith("/")) {
            return;
        }
        assetRootPrefix += "/";
    }

    public static byte[] readAssetBytes(String assetPath) {
        String lookupPath = IkarBootConfig.normalizeAssetExtension(
                IkarBootConfig.normalizeAssetExtension(assetPath));
        GameAssetLoader loader = new GameAssetLoader();
        try {
            if (loader.readSourceKind == READ_SOURCE_MEMORY_CACHE) {
                return lookupMemoryCacheBytes(lookupPath);
            }
            if (loader.readSourceKind == READ_SOURCE_APK_ASSETS) {
                return AssetReader.readAssetBytes(lookupPath);
            }
            return null;
        } finally {
            loader.scratchPath = null;
        }
    }

    private static byte[] lookupMemoryCacheBytes(String lookupPath) {
        String cacheLookupPath = IkarBootConfig.normalizeAssetExtension(lookupPath);
        for (int pathIndex = 0; pathIndex < cachedAssetPaths.size; pathIndex++) {
            if (cacheLookupPath.compareTo((String) cachedAssetPaths.items[pathIndex]) == 0) {
                return (byte[]) cachedAssetBytes.items[pathIndex];
            }
        }
        return null;
    }
}
