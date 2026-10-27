package ikar.android.util;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import java.util.Timer;
import kui.IApplication;

/** android.util.a}. */
public final class ClockTime {

    private static ClockTime instance;

    private long accumulatedElapsedMs = -1;

    private long lastTickWallClockMs;

    private long tickIntervalMs;

    private Timer timer;

    private boolean alarmScheduled;

    private boolean tickInProgress;

    private int countdownMs;

    public static class ClockReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            ClockTime clockTime = ClockTime.getInstance();
            ClockTime.resetCountdown(clockTime);
            clockTime.recordTick();
        }
    }

    protected ClockTime() {
    }

    static int resetCountdown(ClockTime clockTime) {
        clockTime.countdownMs = 0;
        return 0;
    }

    protected static ClockTime getInstance() {
        if (instance == null) {
            instance = new ClockTime();
        }
        return instance;
    }

    public static void cancelAlarmAndTimer() {
        ClockTime clockTime = getInstance();
        if (clockTime.alarmScheduled) {
            try {
                IApplication app = IApplication.getInstance();
                ((AlarmManager) app.getSystemService("alarm")).cancel(PendingIntent.getBroadcast(app, 0, new Intent(app, (Class<?>) ClockReceiver.class), 0));
                clockTime.timer.cancel();
                clockTime.alarmScheduled = false;
            } catch (Exception e) {
            }
        }
    }

    public synchronized void recordTick() {
        synchronized (this) {
            if (!this.tickInProgress) {
                this.tickInProgress = true;
                long currentTimeMillis = System.currentTimeMillis();
                long elapsedSinceLastTickMs = currentTimeMillis - this.lastTickWallClockMs;
                long maxGapMs = 45000 < this.tickIntervalMs ? this.tickIntervalMs : 45000L;
                if (0 <= elapsedSinceLastTickMs && elapsedSinceLastTickMs < maxGapMs) {
                    this.accumulatedElapsedMs += elapsedSinceLastTickMs;
                    if (this.countdownMs > 0) {
                        this.countdownMs = (int) (this.countdownMs - elapsedSinceLastTickMs);
                    }
                }
                this.lastTickWallClockMs = currentTimeMillis;
                this.tickInProgress = false;
            }
        }
    }
}
