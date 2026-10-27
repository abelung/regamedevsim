package game;

import ikar.android.boot.IkarBootConfig;
import ikar.android.util.RdgsLog;
import gameui.GameDataArchive;
import gameui.UiLayerCoordinator;
import runtime.GameRuntime;

/** Rolling per-frame timing for debug APK (logcat tag {@link RdgsLog#TAG}). */
public final class RdgsPerf {

    private static long windowStartMs;
    private static int framesInWindow;
    private static long accTickMs;
    private static long accSceneTickMs;
    private static long accRenderMs;
    private static long accSimMs;
    private static long accPacingMs;
    private static long accLayerSceneMs;
    private static long accLayerBlitMs;
    private static long accSystemBarMs;
    private static long accSurfaceLockMs;
    private static long accSurfaceDrawMs;
    private static long accSurfaceUnlockMs;
    private static long lastTickStartMs;
    private static long lastSceneTickStartNs;
    private static long lastRenderStartNs;
    private static long lastSimStartNs;
    private static long lastPacingStartNs;

    private RdgsPerf() {
    }

    public static void markTickStart() {
        lastTickStartMs = System.currentTimeMillis();
    }

    public static void markPacingStart() {
        lastPacingStartNs = System.nanoTime();
    }

    static void markPacingEnd() {
        accPacingMs += (System.nanoTime() - lastPacingStartNs) / 1_000_000L;
    }

    static void markSceneTickStart() {
        lastSceneTickStartNs = System.nanoTime();
    }

    static void markSceneTickEnd() {
        accSceneTickMs += (System.nanoTime() - lastSceneTickStartNs) / 1_000_000L;
    }

    static void markRenderStart() {
        lastRenderStartNs = System.nanoTime();
    }

    static void markRenderEnd() {
        accRenderMs += (System.nanoTime() - lastRenderStartNs) / 1_000_000L;
    }

    static void markSimStart() {
        lastSimStartNs = System.nanoTime();
    }

    static void markSimEnd() {
        accSimMs += (System.nanoTime() - lastSimStartNs) / 1_000_000L;
    }

    static void addRenderMs(long renderMs) {
        accRenderMs += renderMs;
    }

    public static void addLayerSceneMs(long layerSceneMs) {
        accLayerSceneMs += layerSceneMs;
    }

    public static void addLayerBlitMs(long layerBlitMs) {
        accLayerBlitMs += layerBlitMs;
    }

    public static void addSurfaceUnlockMs(long surfaceUnlockMs) {
        accSurfaceUnlockMs += surfaceUnlockMs;
    }

    public static void addSurfaceDrawMs(long surfaceDrawMs) {
        accSurfaceDrawMs += surfaceDrawMs;
    }

    public static void addSurfaceLockMs(long surfaceLockMs) {
        accSurfaceLockMs += surfaceLockMs;
    }

    public static void addSystemBarMs(long systemBarMs) {
        accSystemBarMs += systemBarMs;
    }

    public static void markFrameEnd(int measuredFps, int targetFps) {
        accRenderMs += ikar.android.util.RdgsTrace.takeRenderAccMs();
        long tickMs = System.currentTimeMillis() - lastTickStartMs;
        accTickMs += tickMs;
        framesInWindow++;
        if (windowStartMs == 0L) {
            windowStartMs = System.currentTimeMillis();
        }
        long elapsedMs = System.currentTimeMillis() - windowStartMs;
        if (elapsedMs >= 1000L) {
            int frameCount = framesInWindow > 0 ? framesInWindow : 1;
            long avgTickMs = accTickMs / frameCount;
            long avgRenderMs = accRenderMs / frameCount;
            long avgSceneTickMs = accSceneTickMs / frameCount;
            long avgSimMs = accSimMs / frameCount;
            long avgPaceMs = accPacingMs / frameCount;
            long avgLayerSceneMs = accLayerSceneMs / frameCount;
            long avgLayerBlitMs = accLayerBlitMs / frameCount;
            long avgSystemBarMs = accSystemBarMs / frameCount;
            long avgSurfaceLockMs = accSurfaceLockMs / frameCount;
            long avgSurfaceDrawMs = accSurfaceDrawMs / frameCount;
            long avgSurfaceUnlockMs = accSurfaceUnlockMs / frameCount;
            GameSimulation gameSim = GameRuntime.getRuntime().gameSim;
            if (gameSim != null) {
                GameSimulation.debug.profileTiming0 = avgTickMs;
                GameSimulation.debug.profileTiming1 = avgRenderMs;
                GameSimulation.debug.profileTiming2 = avgSceneTickMs;
                GameSimulation.debug.profileTiming3 = avgSimMs;
            }
            if (IkarBootConfig.showOfficeFpsHud) {
                String layoutSuffix = "";
                GameDataArchive archive = UiLayerCoordinator.gameDataArchive;
                if (archive != null) {
                    layoutSuffix = " layer=" + archive.getViewportWidth() + "x" + archive.getViewportHeight()
                            + " content=" + archive.getContentWidth() + "x" + archive.getContentHeight();
                }
                RdgsLog.i("RdgsPerf: fps=" + measuredFps + "/" + targetFps
                        + " tickMs=" + avgTickMs
                        + " renderMs=" + avgRenderMs
                        + " layerSceneMs=" + avgLayerSceneMs
                        + " layerBlitMs=" + avgLayerBlitMs
                        + " systemBarMs=" + avgSystemBarMs
                        + " surfLockMs=" + avgSurfaceLockMs
                        + " surfDrawMs=" + avgSurfaceDrawMs
                        + " surfUnlockMs=" + avgSurfaceUnlockMs
                        + " sceneTickMs=" + avgSceneTickMs
                        + " simMs=" + avgSimMs
                        + " paceMs=" + avgPaceMs
                        + layoutSuffix
                        + " screen=" + RdgsDiag.screenName(GameSimulation.screenNav.screenId));
            }
            windowStartMs = System.currentTimeMillis();
            framesInWindow = 0;
            accTickMs = 0L;
            accRenderMs = 0L;
            accSceneTickMs = 0L;
            accSimMs = 0L;
            accPacingMs = 0L;
            accLayerSceneMs = 0L;
            accLayerBlitMs = 0L;
            accSystemBarMs = 0L;
            accSurfaceLockMs = 0L;
            accSurfaceDrawMs = 0L;
            accSurfaceUnlockMs = 0L;
        }
    }
}
