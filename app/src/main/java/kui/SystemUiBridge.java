package kui;

public abstract class SystemUiBridge {

    protected static SystemUiBridge instance;

    private int[] eventHideModeByBit;

    private long[] lastNotifyTimeMs;

    private long[] systemBarHideTimestampsMs;

    private boolean[] pendingHideByIndex;

    private Thread renderLockOwnerThread;

    private int renderLockDepth;

    public static SystemUiBridge getInstance() {
        return instance;
    }

    private synchronized void flushPendingHide() {
        acquireRenderLock();
        releaseRenderLock(false);
    }

    public final void notifyUiEvent(int eventBit) {
        int eventBitIndex = 0;
        while (true) {
            if (eventBitIndex >= this.eventHideModeByBit.length) {
                eventBitIndex = -1;
                break;
            } else if ((1 << eventBitIndex) == eventBit) {
                break;
            } else {
                eventBitIndex++;
            }
        }
        if (eventBitIndex == -1 || this.eventHideModeByBit[eventBitIndex] == 0) {
            return;
        }
        long nowMs = System.currentTimeMillis();
        if (eventBit == 8) {
            long elapsedSinceLastNotifyMs = System.currentTimeMillis() - this.lastNotifyTimeMs[eventBitIndex];
            if (0 < elapsedSinceLastNotifyMs && elapsedSinceLastNotifyMs < 5000) {
                return;
            }
        }
        this.lastNotifyTimeMs[eventBitIndex] = nowMs;
        try {
            if (isSystemUiHidingEnabled()) {
                int hideMode = this.eventHideModeByBit[eventBitIndex];
                for (int barIndex = 0; barIndex < 2; barIndex++) {
                    if ((barIndex != 0 || hideMode == 1 || hideMode == 3) && (barIndex != 1 || hideMode == 2 || hideMode == 3)) {
                        long elapsedSinceBarHideMs = nowMs - this.systemBarHideTimestampsMs[barIndex];
                        if (elapsedSinceBarHideMs < 0 || 2000 < elapsedSinceBarHideMs) {
                            this.systemBarHideTimestampsMs[barIndex] = nowMs;
                            flushPendingHide();
                        }
                    }
                }
            }
        } catch (Throwable th) {
        }
    }

    public final void releaseRenderLock(boolean forceReleaseAll) {
        this.renderLockDepth--;
        if (this.renderLockDepth <= 0 || forceReleaseAll) {
            this.renderLockDepth = 0;
            this.renderLockOwnerThread = null;
        }
        if (forceReleaseAll) {
            for (int pendingIndex = 0; pendingIndex < this.pendingHideByIndex.length; pendingIndex++) {
                if (this.pendingHideByIndex[pendingIndex]) {
                    try {
                        this.pendingHideByIndex[pendingIndex] = false;
                        flushPendingHide();
                    } catch (Throwable th) {
                    }
                }
            }
        }
    }

    protected abstract boolean isSystemUiHidingEnabled();

    public final void acquireRenderLock() {
        Thread currentThread = Thread.currentThread();
        while (this.renderLockDepth > 0 && this.renderLockOwnerThread != currentThread) {
            try {
                Thread.sleep(10L);
            } catch (InterruptedException e) {
            }
        }
        this.renderLockOwnerThread = Thread.currentThread();
        this.renderLockDepth++;
    }
}
