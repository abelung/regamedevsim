package game;

import android.os.Handler;
import android.os.Looper;
import android.view.Choreographer;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Blocks the game thread on {@link Choreographer} vsync before Surface post.
 * Uses {@code frameTimeNanos} (vsync-aligned) and a minimum interval derived from target FPS,
 * so 30fps on 60Hz waits every 2nd vsync, 20fps every 3rd, etc., without wall-clock drift.
 */
final class RdgsVsyncPacer {

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Object VSYNC_LOCK = new Object();

    private static volatile long lastVsyncTimeNanos;
    private static volatile boolean vsyncSignaled;
    private static volatile boolean callbackRegistered;

    private static long lastPresentVsyncNanos;

    private static final Choreographer.FrameCallback VSYNC_CALLBACK = new Choreographer.FrameCallback() {
        @Override
        public void doFrame(long frameTimeNanos) {
            synchronized (VSYNC_LOCK) {
                lastVsyncTimeNanos = frameTimeNanos;
                vsyncSignaled = true;
                VSYNC_LOCK.notifyAll();
            }
            Choreographer.getInstance().postFrameCallback(this);
        }
    };

    private RdgsVsyncPacer() {
    }

    static void awaitPresentSlot(int targetFps, boolean pacingDisabled) {
        if (pacingDisabled || targetFps <= 0) {
            return;
        }
        ensureCallbackRegistered();
        long intervalNs = 1_000_000_000L / targetFps;

        while (true) {
            waitForVsyncPulse();
            long vsyncTime = lastVsyncTimeNanos;
            if (lastPresentVsyncNanos == 0) {
                lastPresentVsyncNanos = vsyncTime;
                return;
            }
            if (vsyncTime - lastPresentVsyncNanos >= intervalNs - 2_000_000L) {
                lastPresentVsyncNanos = vsyncTime;
                return;
            }
        }
    }

    static void resetPresentPhase() {
        lastPresentVsyncNanos = 0L;
    }

    private static void ensureCallbackRegistered() {
        if (callbackRegistered) {
            return;
        }
        synchronized (VSYNC_LOCK) {
            if (callbackRegistered) {
                return;
            }
            CountDownLatch ready = new CountDownLatch(1);
            MAIN_HANDLER.post(() -> {
                Choreographer.getInstance().postFrameCallback(VSYNC_CALLBACK);
                callbackRegistered = true;
                ready.countDown();
            });
            try {
                ready.await(500L, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static void waitForVsyncPulse() {
        synchronized (VSYNC_LOCK) {
            vsyncSignaled = false;
            long deadlineNs = System.nanoTime() + 250_000_000L;
            while (!vsyncSignaled) {
                long waitMs = (deadlineNs - System.nanoTime()) / 1_000_000L;
                if (waitMs <= 0L) {
                    return;
                }
                try {
                    VSYNC_LOCK.wait(Math.min(waitMs, 32L));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }
}
