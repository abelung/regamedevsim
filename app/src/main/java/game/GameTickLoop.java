package game;

import ikar.android.scene.IkarScene;
import ikar.android.scene.IkarSceneRunner;
import ikar.android.util.RdgsTrace;
import uilayer.UiLayerHost;
import kui.IkarSurfaceView;
import runtime.GameRuntime;

/**
 * Main game tick loop (~21 FPS default)
 *
 * <p>Drives frame pacing ({@link #targetTicksPerSecond}), exposes {@link #engineTick}
 * for idle animations, and meters {@link #measuredFps}.
 */
public final class GameTickLoop extends IkarSceneRunner {

    private static GameTickLoop instance = null;

    private long fpsWindowStartMs;

    private boolean skipFramePacing;

    private int framesThisSecond;

    private int surfaceRefreshCountdownMs;

    private int surfaceRefreshPhase;

    private int snapshotGameScreenField;

    public int engineTick;

    private long lastTickTimeMs = System.currentTimeMillis();

    private int targetTicksPerSecond = 20;

    private int measuredFps = 1;

    private int lastActiveSceneKind = -1;

    private int snapshotGameScreenPane = -1;

    protected GameTickLoop() {
    }

    public static GameTickLoop getInstance() {
        if (instance == null) {
            instance = new GameTickLoop();
        }
        return instance;
    }

    public final void setTargetTickRate(int fps) {
        this.targetTicksPerSecond = fps;
    }

    @Override
    public final void requestEngineShutdown() {
        super.requestEngineShutdown();
    }

    @Override
    protected final void onSceneStackChanged() {
        super.onSceneStackChanged();
        IkarScene activeScene = getActiveScene();
        if (activeScene.getSceneKindId() == 4) {
            GameScreenLayer gameUiLayer = (GameScreenLayer) activeScene;
            this.snapshotGameScreenPane = gameUiLayer.uiLayerMode;
            this.snapshotGameScreenField = gameUiLayer.uiLayerSnapshotField;
        }
        this.lastActiveSceneKind = activeScene.getSceneKindId();
    }

    @Override
    protected final void onBeginEngineTick() {
        RdgsPerf.markPacingStart();
        GameRuntime.getRuntime();
        int frameBudgetMs = 1000 / this.targetTicksPerSecond;
        if (!this.skipFramePacing) {
            try {
                UiLayerHost graphics = IkarSurfaceView.getInstance().getUiLayerCoordinator();
                if (graphics != null) {
                    graphics.notifyOrientationIdle();
                }
            } catch (Exception e) {
            }
        }
        RdgsPerf.markPacingEnd();
        this.lastTickTimeMs = System.currentTimeMillis();
        long elapsedMs = System.currentTimeMillis() - this.lastTickTimeMs;
        if (elapsedMs < 0) {
            elapsedMs = frameBudgetMs;
        }
        if (System.currentTimeMillis() - this.fpsWindowStartMs >= 1000) {
            this.measuredFps = this.framesThisSecond;
            if (this.measuredFps <= 0) {
                this.measuredFps = 1;
            }
            this.framesThisSecond = 0;
            this.fpsWindowStartMs = System.currentTimeMillis();
        } else {
            this.framesThisSecond++;
        }
        int refreshPhase = this.surfaceRefreshPhase;
        if (refreshPhase == 1) {
            IkarSurfaceView.onPreRenderHook();
            this.surfaceRefreshPhase = 2;
        } else if (refreshPhase == 2) {
            this.surfaceRefreshCountdownMs = (int) (this.surfaceRefreshCountdownMs - elapsedMs);
            if (this.surfaceRefreshCountdownMs <= 0) {
                IkarSurfaceView.onPreRenderHook();
                this.surfaceRefreshPhase = 0;
                this.surfaceRefreshCountdownMs = 0;
            }
        }
        this.engineTick = (this.engineTick + 1) % Integer.MAX_VALUE;
        RdgsTrace.pulseAlive();
        super.onBeginEngineTick();
    }

    public final int getMeasuredFps() {
        return this.measuredFps;
    }

    public final int getTargetTicksPerSecond() {
        return this.targetTicksPerSecond;
    }

    public final boolean isFramePacingSkipped() {
        return this.skipFramePacing;
    }

    public final void awaitVsyncBeforePresent() {
        RdgsVsyncPacer.awaitPresentSlot(this.targetTicksPerSecond, this.skipFramePacing);
    }

    public final int getTargetTickRate() {
        return this.targetTicksPerSecond - 1;
    }
}
