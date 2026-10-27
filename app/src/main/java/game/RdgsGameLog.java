package game;

import android.content.pm.ApplicationInfo;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import kui.IApplication;
import ikar.android.util.RdgsLog;

/**
 * Persists RDGS debug events to {@code externalFilesDir/rdgs_game.log} (debuggable builds only).
 * Pull via {@code adb exec-out run-as ... cat} or Device File Explorer.
 */
public final class RdgsGameLog {

    private static final String LOG_FILE_NAME = "rdgs_game.log";
    private static final String LOG_FILE_OLD_NAME = "rdgs_game.log.old";
    private static final int MAX_BYTES = 512 * 1024;

    private static final Object LOCK = new Object();
    private static final SimpleDateFormat TIME_FMT =
            new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US);

    private static boolean enabled;
    private static File logFile;
    private static BufferedWriter writer;

    private RdgsGameLog() {
    }

    public static void initIfDebug() {
        IApplication app = IApplication.getInstance();
        if (app == null) {
            return;
        }
        if ((app.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) == 0) {
            return;
        }
        File dir = app.getExternalFilesDir(null);
        if (dir == null) {
            RdgsLog.w("RdgsGameLog: externalFilesDir unavailable");
            return;
        }
        synchronized (LOCK) {
            if (enabled) {
                return;
            }
            logFile = new File(dir, LOG_FILE_NAME);
            rotateIfNeeded();
            try {
                writer = new BufferedWriter(new OutputStreamWriter(
                        new FileOutputStream(logFile, true), StandardCharsets.UTF_8));
                enabled = true;
                appendUnlocked("I", "session start pid=" + android.os.Process.myPid()
                        + " path=" + logFile.getAbsolutePath());
            } catch (Exception error) {
                RdgsLog.w("RdgsGameLog: open failed", error);
                closeWriterUnlocked();
            }
        }
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static String logPath() {
        return logFile != null ? logFile.getAbsolutePath() : "";
    }

    static void append(String level, String message) {
        if (!enabled || message == null) {
            return;
        }
        appendUnlocked(level, message);
    }

    private static void appendUnlocked(String level, String message) {
        synchronized (LOCK) {
            if (!enabled || writer == null) {
                return;
            }
            try {
                rotateIfNeeded();
                writer.write(TIME_FMT.format(new Date()));
                writer.write(' ');
                writer.write(level);
                writer.write(' ');
                writer.write(message);
                writer.newLine();
                writer.flush();
            } catch (Exception error) {
                RdgsLog.w("RdgsGameLog: write failed", error);
                closeWriterUnlocked();
            }
        }
    }

    private static void rotateIfNeeded() {
        if (logFile == null || !logFile.exists() || logFile.length() < MAX_BYTES) {
            return;
        }
        closeWriterUnlocked();
        File oldFile = new File(logFile.getParentFile(), LOG_FILE_OLD_NAME);
        if (oldFile.exists() && !oldFile.delete()) {
            RdgsLog.w("RdgsGameLog: could not delete old log");
        }
        if (!logFile.renameTo(oldFile)) {
            RdgsLog.w("RdgsGameLog: rotate rename failed");
        }
        try {
            writer = new BufferedWriter(new OutputStreamWriter(
                    new FileOutputStream(logFile, true), StandardCharsets.UTF_8));
        } catch (Exception error) {
            RdgsLog.w("RdgsGameLog: reopen after rotate failed", error);
            enabled = false;
        }
    }

    private static void closeWriterUnlocked() {
        if (writer != null) {
            try {
                writer.close();
            } catch (Exception ignored) {
            }
            writer = null;
        }
    }
}
