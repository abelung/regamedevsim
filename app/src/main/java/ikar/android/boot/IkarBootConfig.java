package ikar.android.boot;

import ikar.android.util.IkarStringUtil;

/**
 * Boot-time platform config — locale override, debug HUD flags, optional store URL.
 * Initialized from {@link #initPlatformUrls()} in {@link runtime.GameRuntime#getRuntime()}.
 * The game runs offline with locally exported assets.
 */
public final class IkarBootConfig {

    public static int canvasTickTimestampMs;

    public static String storeListingUrl;

    public static int newGameSetupPhase;

    public static int dataFileLoadPhase;

    public static boolean showHouseAdBanner = false;

    public static boolean enableCanvasAlphaBlend = true;

    public static int forcedLocaleIndex = 1;

    public static String defaultCarrierUid = "android_id";

    public static boolean bootLoadDebugToggle = false;

    public static boolean showOfficeFpsHud = false;

    public static boolean debugCompactOfficeLayout = false;

    public static int debugMaxLayoutScalePercent = 0;

    public static String normalizeAssetExtension(String assetPath) {
        return IkarStringUtil.replaceAllLiteral(IkarStringUtil.replaceAllLiteral(assetPath, ".gif", ".png"), ".mld", ".ogg");
    }

    /** Clears optional remote URLs; the game runs fully offline with local assets. */
    public static void initPlatformUrls() {
        storeListingUrl = null;
    }
}
