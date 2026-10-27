package ikar.android.content;

import android.content.res.AssetManager;
import android.util.DisplayMetrics;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Locale;
import kui.IApplication;
import ikar.android.util.Crc32Util;
import ikar.android.util.XorCipherUtil;
import ikar.android.util.IkarIntegrityException;
import ikar.android.util.UiStringTable;
import ikar.android.util.BinaryStreamUtil;
import ikar.android.util.IkarStringUtil;
import ikar.android.boot.IkarBootConfig;

public final class AssetReader {

    protected static String cachedLocaleCountry;

    protected static String cachedLocaleLanguage;

    protected static int drawableDensityTier;

    protected static final String[] DRAWABLE_DENSITY_FOLDERS = {"drawable-ldpi", "drawable-mdpi", "drawable-hdpi", "drawable-xhdpi"};

    private static long[] integrityHashPairs;

    private static boolean xorDecryptEnabled;

    private static InputStream openAssetFromManager(AssetManager assetManager, String assetPath) {
        try {
            return assetManager.open(IkarBootConfig.normalizeAssetExtension(assetPath));
        } catch (Exception e) {
            return null;
        }
    }

    public static InputStream openAssetAsStream(String assetPath) {
        return new ByteArrayInputStream(readAssetBytes(assetPath));
    }

    private static void ensureLocaleAndDensityInit() {
        IApplication app = IApplication.getInstance();
        DisplayMetrics displayMetrics = new DisplayMetrics();
        app.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int densityDpi = (int) ((160.0f * displayMetrics.density) + 0.5f);
        if (densityDpi >= 0 && densityDpi < 140) {
            drawableDensityTier = 0;
        } else if (140 <= densityDpi && densityDpi < 180) {
            drawableDensityTier = 1;
        } else if (190 <= densityDpi && densityDpi < 250) {
            drawableDensityTier = 2;
        } else if (250 <= densityDpi) {
            drawableDensityTier = 3;
        }
        Locale locale = Locale.getDefault();
        cachedLocaleLanguage = locale.getLanguage().toLowerCase();
        cachedLocaleCountry = locale.getCountry().toLowerCase();
    }

    public static void setIntegrityHashPairs(long[] pathAndContentCrcPairs) {
        integrityHashPairs = pathAndContentCrcPairs;
        xorDecryptEnabled = true;
    }

    public static String[] buildAssetCandidatePaths(String assetPath) {
        int writeIndex = 0;
        if (cachedLocaleCountry == null) {
            ensureLocaleAndDensityInit();
        }
        String[] pathSegments = IkarStringUtil.splitString(IkarBootConfig.normalizeAssetExtension(assetPath), "/", true);
        String fileName = pathSegments[pathSegments.length - 1];
        String dirPrefix = "";
        for (int segmentIndex = 0; segmentIndex < pathSegments.length - 1; segmentIndex++) {
            dirPrefix = dirPrefix + pathSegments[segmentIndex] + "/";
        }
        String[] candidatePaths = new String[(DRAWABLE_DENSITY_FOLDERS.length * 2) + 2];
        for (int densityIndex = drawableDensityTier; densityIndex < DRAWABLE_DENSITY_FOLDERS.length; densityIndex++) {
            int nextIndex = writeIndex + 1;
            candidatePaths[writeIndex] = dirPrefix + DRAWABLE_DENSITY_FOLDERS[densityIndex] + "/" + UiStringTable.getLocaleFolderName() + "/" + fileName;
            writeIndex = nextIndex + 1;
            candidatePaths[nextIndex] = dirPrefix + DRAWABLE_DENSITY_FOLDERS[densityIndex] + "/" + fileName;
        }
        for (int densityIndex = drawableDensityTier - 1; densityIndex >= 0; densityIndex--) {
            int nextIndex = writeIndex + 1;
            candidatePaths[writeIndex] = dirPrefix + DRAWABLE_DENSITY_FOLDERS[densityIndex] + "/" + UiStringTable.getLocaleFolderName() + "/" + fileName;
            writeIndex = nextIndex + 1;
            candidatePaths[nextIndex] = dirPrefix + DRAWABLE_DENSITY_FOLDERS[densityIndex] + "/" + fileName;
        }
        candidatePaths[writeIndex] = dirPrefix + UiStringTable.getLocaleFolderName() + "/" + fileName;
        candidatePaths[writeIndex + 1] = dirPrefix + fileName;
        return candidatePaths;
    }

    public static byte[] readAssetBytes(String assetPath) {
        if (cachedLocaleCountry == null) {
            ensureLocaleAndDensityInit();
        }
        InputStream inputStream = openFirstAvailableAsset(assetPath);
        if (inputStream == null) {
            return null;
        }
        try {
            byte[] bytes = BinaryStreamUtil.readAllBytes(inputStream);
            if (integrityHashPairs != null) {
                long pathCrc = Crc32Util.crc32(assetPath.getBytes());
                boolean integrityVerified = false;
                for (int pairIndex = 0; pairIndex < integrityHashPairs.length; pairIndex += 2) {
                    if (integrityHashPairs[pairIndex] == pathCrc) {
                        if (Crc32Util.crc32(bytes) == integrityHashPairs[pairIndex + 1]) {
                            integrityVerified = true;
                        }
                        break;
                    }
                }
                if (!integrityVerified) {
                    throw new RuntimeException(new IkarIntegrityException());
                }
            }
            if (xorDecryptEnabled) {
                XorCipherUtil.xorDecryptInPlace(bytes);
            }
            return bytes;
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                inputStream.close();
            } catch (Exception e) {
            }
        }
    }

    public static boolean assetExists(String assetPath) {
        if (cachedLocaleCountry == null) {
            ensureLocaleAndDensityInit();
        }
        InputStream stream = null;
        try {
            stream = openFirstAvailableAsset(assetPath);
            return stream != null;
        } catch (Exception e) {
            return false;
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (Exception e) {
                }
            }
        }
    }

    private static InputStream openFirstAvailableAsset(String assetPath) {
        AssetManager assets = IApplication.getInstance().getAssets();
        for (String candidatePath : buildAssetCandidatePaths(IkarBootConfig.normalizeAssetExtension(assetPath))) {
            InputStream stream = openAssetFromManager(assets, candidatePath);
            if (stream != null) {
                return stream;
            }
        }
        return null;
    }
}
