package ikar.android.util;

import android.util.Log;

/** Debug logging for RDGS boot / runtime diagnosis (logcat tag {@code RDGS}). */
public final class RdgsLog {

    public static final String TAG = "RDGS";

    private RdgsLog() {
    }

    public static void d(String message) {
        Log.d(TAG, message);
        mirrorToGameLog("D", message);
    }

    public static void i(String message) {
        Log.i(TAG, message);
        mirrorToGameLog("I", message);
    }

    public static void w(String message) {
        Log.w(TAG, message);
        mirrorToGameLog("W", message);
    }

    public static void w(String message, Throwable error) {
        Log.w(TAG, message, error);
        mirrorToGameLog("W", message + " " + error);
    }

    public static void e(String message) {
        Log.e(TAG, message);
        mirrorToGameLog("E", message);
    }

    public static void e(String message, Throwable error) {
        Log.e(TAG, message, error);
        mirrorToGameLog("E", message + " " + error);
    }

    public static void event(String category, String detail) {
        i("EVT[" + category + "] " + detail);
    }

    private static void mirrorToGameLog(String level, String message) {
        try {
            Class<?> gameLogClass = Class.forName("game.RdgsGameLog");
            gameLogClass.getMethod("append", String.class, String.class).invoke(null, level, message);
        } catch (Exception ignored) {
        }
    }
}
