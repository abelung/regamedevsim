package game;

import kui.IkarBitmap;

/** Boot splash progress, load-from-slot flags, and sim-running gate. */
public final class BootLoadState {

    public int bootLoadProgressTicks;

    public int bootLoadAssetRetryCount;

    public int simulationRunning;

    public int bootSceneTransitionFlag;

    public int bootLoadTextureWarmupFlag;

    public int textureLoadCounter;

    public int gameSessionActive;

    public int pendingLoadFromSlot;

    public String lastLoadPhase = "";

    public int bootLoadSkipTitleAssets = 1;

    public int bootLoadSpinnerFrame;

    public IkarBitmap bootLoadOffscreenBitmap;

    public boolean isGameSessionActive() {
        return gameSessionActive == 1;
    }
}
