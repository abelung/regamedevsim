package ikar.android.util;

import android.content.pm.ApplicationInfo;
import kui.IApplication;

/** Low-level game-loop trace (logcat tag {@link RdgsLog#TAG}). Debug builds only. */
public final class RdgsTrace {

    private static long loopSeq = 0L;
    private static long lastPulseMs = 0L;
    private static long lastStageMs = 0L;
    private static String lastStage = "";
    private static long syncWaitEnterMs = 0L;
    private static int syncWaitLogCount = 0;
    private static long renderEnterMs = 0L;
    private static long perfRenderAccMs = 0L;

    private RdgsTrace() {
    }

    public static boolean isEnabled() {
        IApplication app = IApplication.getInstance();
        return app != null
                && (app.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
    }

    public static void stage(String stage) {
        if (!isEnabled()) {
            return;
        }
        loopSeq++;
        if (stage.startsWith("runOneTick stack=")
                || stage.startsWith("earlyReturn after sceneTick")) {
            return;
        }
        long now = System.currentTimeMillis();
        boolean repeat = stage.equals(lastStage);
        if (repeat && now - lastStageMs < 400L) {
            return;
        }
        if (!repeat || now - lastPulseMs >= 2000L) {
            RdgsLog.d("Loop[" + loopSeq + "] " + stage);
            lastPulseMs = now;
        }
        lastStage = stage;
        lastStageMs = now;
    }

    public static void stageMs(String stage, long startMs) {
        if (!isEnabled()) {
            return;
        }
        long dt = System.currentTimeMillis() - startMs;
        loopSeq++;
        RdgsLog.d("Loop[" + loopSeq + "] " + stage + " +" + dt + "ms");
        if (dt > 200L) {
            RdgsLog.w("Loop SLOW " + stage + " " + dt + "ms");
        }
        lastStage = stage;
        lastStageMs = System.currentTimeMillis();
    }

    public static void pulseAlive() {
        if (!isEnabled()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastPulseMs >= 2000L) {
            RdgsLog.d("Loop: alive seq=" + loopSeq + " last=" + lastStage);
            lastPulseMs = now;
        }
    }

    public static void enterSyncWait() {
        if (!isEnabled()) {
            return;
        }
        syncWaitEnterMs = System.currentTimeMillis();
        syncWaitLogCount = 0;
        stage("crossThreadSync WAIT");
    }

    public static void pollSyncWait() {
        if (!isEnabled() || syncWaitEnterMs == 0L) {
            return;
        }
        long dt = System.currentTimeMillis() - syncWaitEnterMs;
        if (dt > 500L && syncWaitLogCount < 30) {
            syncWaitLogCount++;
            RdgsLog.w("Loop: crossThreadSync still waiting " + dt + "ms (#" + syncWaitLogCount + ")");
        }
    }

    public static void exitSyncWait() {
        if (!isEnabled() || syncWaitEnterMs == 0L) {
            return;
        }
        stageMs("crossThreadSync done", syncWaitEnterMs);
        syncWaitEnterMs = 0L;
    }

    public static void enterRender() {
        if (!isEnabled()) {
            return;
        }
        renderEnterMs = System.currentTimeMillis();
        stage("render enter");
    }

    public static void exitRender(boolean canvasNull) {
        if (!isEnabled()) {
            return;
        }
        stageMs("render done canvas=" + (canvasNull ? "null" : "ok"), renderEnterMs);
        renderEnterMs = 0L;
    }

    public static void addRenderMs(long renderMs) {
        if (renderMs > 0L) {
            perfRenderAccMs += renderMs;
        }
    }

    public static long takeRenderAccMs() {
        long renderMs = perfRenderAccMs;
        perfRenderAccMs = 0L;
        return renderMs;
    }
}
