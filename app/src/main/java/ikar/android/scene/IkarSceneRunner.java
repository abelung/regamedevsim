package ikar.android.scene;

import android.app.KeyguardManager;
import java.util.Vector;
import game.RdgsPerf;
import ikar.android.util.RdgsTrace;
import uilayer.UiLayer;
import uilayer.UiLayerHost;
import ikar.android.nativebridge.NativeBridge;
import kui.SystemUiBridge;
import kui.IkarMessageDialog;
import kui.IkarCanvas;
import kui.IApplication;
import kui.SoundPlayer;
import kui.IkarSurfaceView;
import ikar.android.util.ObjectList;

/**
 * Ikar scene stack runner — push/pop scenes, engine tick, render pass.
 * Game subclass: {@link game.GameTickLoop}.
 */
public class IkarSceneRunner implements Runnable {

    protected IkarScene deferredSnapshotScene;

    protected IkarScene overlaySnapshotScene;

    protected Thread snapshotRenderThread;

    protected IkarScene sceneRenderingGuard;

    protected boolean exitConfirmPending;

    protected boolean appExitConfirmed;

    protected boolean skipSceneTick;

    protected int slowFrameStreakCount;

    protected long lastDrawingCacheGcTimeMs;

    protected int drawingCacheGcCount;

    protected boolean forceFullRenderNextFrame;

    protected long lastGcCheckTimeMs;

    protected long lastGcDurationMs;

    protected boolean crossThreadSyncWaitFlag;

    protected boolean crossThreadSyncAckFlag;

    protected Thread engineThreadRef;

    protected boolean activeSceneResumePending;

    protected boolean keyguardLockedLastFrame;

    protected ObjectList sceneStack = new ObjectList();

    protected boolean shutdownPopRequested = false;

    protected boolean renderAllLayersNextFrame = true;

    protected boolean skipRenderThisTick = false;

    protected boolean surfaceCreatedOnce = true;

    protected boolean windowFocusedLastFrame = true;

    protected IkarSceneRunner() {
    }

    private void awaitCrossThreadSync() {
        while (true) {
            if (!this.crossThreadSyncWaitFlag && !this.crossThreadSyncAckFlag) {
                break;
            } else {
                try {
                    Thread.sleep(1L);
                } catch (Exception e) {
                }
            }
        }
        this.crossThreadSyncAckFlag = false;
        this.crossThreadSyncWaitFlag = true;
        while (!this.crossThreadSyncAckFlag) {
            try {
                Thread.sleep(1L);
            } catch (Exception e2) {
            }
        }
    }

    private void renderSnapshotScene(IkarCanvas canvas) {
        canvas.setTranslate(0, 0);
        canvas.resetClipToViewport();
        try {
            this.overlaySnapshotScene.renderScene(canvas);
        } catch (Exception e) {
        }
    }

    public static boolean isSceneActive(IkarScene scene) {
        return scene.sceneLifecycleState != 4;
    }

    public final void renderAllScenes(IkarCanvas canvas) {
        for (int stackIndex = 0; stackIndex < this.sceneStack.size; stackIndex++) {
            try {
                IkarScene scene = (IkarScene) this.sceneStack.items[stackIndex];
                if (this.renderAllLayersNextFrame || stackIndex == this.sceneStack.size - 1) {
                    try {
                        this.sceneRenderingGuard = scene;
                        if (scene.sceneLifecycleState != 0 && scene.sceneLifecycleState != 4) {
                            scene.renderScene(canvas);
                        }
                        this.sceneRenderingGuard = null;
                    } finally {
                    }
                }
            } catch (Exception e) {
            }
        }
        this.renderAllLayersNextFrame = false;
    }

    public final boolean resetToScene(IkarScene scene) {
        if (!this.appExitConfirmed) {
            boolean calledFromOtherThread = (this.engineThreadRef == null || this.engineThreadRef == Thread.currentThread()) ? false : true;
            if (calledFromOtherThread) {
                awaitCrossThreadSync();
            }
            try {
                int sceneIndex = this.sceneStack.indexOf(scene);
                if (sceneIndex != -1) {
                    this.sceneStack.removeAt(sceneIndex);
                }
                for (int stackIndex = 0; stackIndex < this.sceneStack.size; stackIndex++) {
                    ((IkarScene) this.sceneStack.items[stackIndex]).sceneLifecycleState = 4;
                }
                if (sceneIndex == -1) {
                    pushScene(null, scene);
                } else {
                    this.sceneStack.add(scene);
                    IkarSurfaceView.getInstance().setSoftkeyLabels(scene.pendingSoftkeyLeft, scene.pendingSoftkeyRight);
                }
                if (calledFromOtherThread) {
                    this.crossThreadSyncWaitFlag = false;
                }
            } catch (Throwable th) {
                if (calledFromOtherThread) {
                    this.crossThreadSyncWaitFlag = false;
                }
                throw th;
            }
        }
        return true;
    }

    public final boolean replaceScene(IkarScene anchorScene, IkarScene newScene) {
        return pushScene(anchorScene, newScene);
    }

    public final IkarScene getSceneAt(int sceneIndex) {
        return (IkarScene) this.sceneStack.items[sceneIndex];
    }

    public void requestEngineShutdown() {
        this.shutdownPopRequested = true;
        IkarSurfaceView surfaceView = IkarSurfaceView.getInstance();
        UiLayerHost uiCoordinator = surfaceView.getUiLayerCoordinator();
        if (uiCoordinator != null) {
            uiCoordinator.clearAllDrawLists();
        }
        surfaceView.clearInputState();
    }

    public final boolean pushScene(IkarScene newScene) {
        return pushScene(null, newScene);
    }

    public final boolean pushScene(IkarScene anchorScene, IkarScene newScene) {
        if (!this.appExitConfirmed) {
            boolean calledFromOtherThread = (this.engineThreadRef == null || this.engineThreadRef == Thread.currentThread()) ? false : true;
            if (calledFromOtherThread) {
                awaitCrossThreadSync();
            }
            try {
                int sceneIndex = this.sceneStack.indexOf(newScene);
                if (sceneIndex != -1) {
                    this.sceneStack.removeAt(sceneIndex);
                }
                int anchorIndex = (anchorScene == null || anchorScene.sceneLifecycleState == 0 || anchorScene.sceneLifecycleState == 4) ? -1 : this.sceneStack.indexOf(anchorScene);
                if (sceneIndex == -1) {
                    newScene.sceneLifecycleState = 0;
                }
                if (anchorIndex != -1) {
                    this.sceneStack.insertAt(newScene, anchorIndex + 1);
                } else {
                    this.sceneStack.add(newScene);
                }
                this.renderAllLayersNextFrame = true;
                if (this.sceneStack.size == 1 || ((IkarScene) this.sceneStack.items[0]).sceneLifecycleState == 4) {
                    IkarSurfaceView.getInstance().setSoftkeyLabels("", "");
                }
                IkarScene activeScene = getActiveScene();
                IkarSurfaceView.getInstance().setSoftkeyLabels(activeScene.pendingSoftkeyLeft, activeScene.pendingSoftkeyRight);
                newScene.sceneStackRunner = this;
                if (calledFromOtherThread) {
                    this.crossThreadSyncWaitFlag = false;
                }
            } catch (Throwable th) {
                if (calledFromOtherThread) {
                    this.crossThreadSyncWaitFlag = false;
                }
                throw th;
            }
        }
        return true;
    }

    protected void onSceneStackChanged() {
    }

    public final boolean popScene(IkarScene targetScene) {
        IkarScene poppedScene;
        if (this.sceneStack.size != 0) {
            boolean calledFromOtherThread = (this.engineThreadRef == null || this.engineThreadRef == Thread.currentThread()) ? false : true;
            if (calledFromOtherThread) {
                awaitCrossThreadSync();
            }
            if (targetScene == null) {
                try {
                    poppedScene = (IkarScene) this.sceneStack.peekLast();
                } catch (Throwable th) {
                    if (calledFromOtherThread) {
                        this.crossThreadSyncWaitFlag = false;
                    }
                    throw th;
                }
            } else {
                poppedScene = targetScene;
            }
            poppedScene.sceneLifecycleState = 4;
            this.renderAllLayersNextFrame = true;
            if (this.sceneStack.size > 1) {
                IkarSurfaceView surfaceView = IkarSurfaceView.getInstance();
                int stackIndex = this.sceneStack.size - 1;
                while (stackIndex >= 0) {
                    IkarScene exposedScene = (IkarScene) this.sceneStack.items[stackIndex];
                    if (exposedScene.sceneLifecycleState != 4) {
                        surfaceView.setSoftkeyLabels(exposedScene.pendingSoftkeyLeft, exposedScene.pendingSoftkeyRight);
                        if (exposedScene.sceneLifecycleState == 3) {
                            exposedScene.sceneLifecycleState = 1;
                        }
                        break;
                    }
                    stackIndex--;
                }
            }
            if (calledFromOtherThread) {
                this.crossThreadSyncWaitFlag = false;
            }
        }
        return true;
    }

    protected void onBeginEngineTick() {
        IkarSurfaceView surfaceView = IkarSurfaceView.getInstance();
        if (this.surfaceCreatedOnce) {
            surfaceView.commitSoftkeyLabels();
        }
        this.surfaceCreatedOnce = true;
        IkarSurfaceView.onPostInputHook();
        surfaceView.advanceInputFrame();
        long currentTimeMillis = System.currentTimeMillis();
        long secondsSinceLastGcCheck = (currentTimeMillis - this.lastGcCheckTimeMs) / 1000;
        long lastGcDurationSec = (this.lastGcDurationMs * 100) / 1000;
        if (secondsSinceLastGcCheck < 0 || secondsSinceLastGcCheck > 20 + lastGcDurationSec || (secondsSinceLastGcCheck > (lastGcDurationSec / 2) + 5 && Runtime.getRuntime().freeMemory() < 2097152)) {
            long currentTimeMillis2 = System.currentTimeMillis();
            System.gc();
            this.lastGcDurationMs = System.currentTimeMillis() - currentTimeMillis2;
            this.lastGcCheckTimeMs = currentTimeMillis;
        }
    }

    public final boolean popTopScene() {
        return popScene(null);
    }

    public final boolean runOneTick() {
        NativeBridge nativeBridge = NativeBridge.getInstance();
        try {
            try {
                try {
                    this.engineThreadRef = Thread.currentThread();
                    IkarSurfaceView surfaceView = IkarSurfaceView.getInstance();
                    IApplication app = IApplication.getInstance();
                    if (this.sceneStack.size == 0) {
                        return true;
                    }
                    if (app.isShutdownRequested()) {
                        this.sceneStack.clear();
                        discardNativeBridgePendingEvents(nativeBridge);
                        return true;
                    }
                    SoundPlayer soundPlayer = SoundPlayer.getInstance();
                    SystemUiBridge systemUiBridge = SystemUiBridge.getInstance();
                    boolean inKeyguardRestrictedInputMode = ((KeyguardManager) app.getSystemService("keyguard")).inKeyguardRestrictedInputMode();
                    boolean activityStarted = app.isActivityStarted();
                    if (systemUiBridge != null) {
                        if (inKeyguardRestrictedInputMode != this.keyguardLockedLastFrame && inKeyguardRestrictedInputMode) {
                            systemUiBridge.notifyUiEvent(2);
                        }
                        if (activityStarted != this.windowFocusedLastFrame && !activityStarted) {
                            systemUiBridge.notifyUiEvent(1);
                        }
                    }
                    this.keyguardLockedLastFrame = inKeyguardRestrictedInputMode;
                    this.windowFocusedLastFrame = activityStarted;
                    if (inKeyguardRestrictedInputMode || !activityStarted) {
                        RdgsTrace.stage("earlyReturn keyguard/background");
                        soundPlayer.pauseForKeyguardOrBackground();
                        IApplication.runBlockingRenderPoll(100);
                        discardNativeBridgePendingEvents(nativeBridge);
                        return true;
                    }
                    if (!app.hasWindowFocus()) {
                        RdgsTrace.stage("earlyReturn noWindowFocus");
                        IApplication.runBlockingRenderPoll(100);
                        discardNativeBridgePendingEvents(nativeBridge);
                        return true;
                    }
                    soundPlayer.resumeAfterKeyguardPause();
                    UiLayerHost uiCoordinator = surfaceView.getUiLayerCoordinator();
                    if (systemUiBridge != null) {
                        systemUiBridge.acquireRenderLock();
                    }
                    if (this.shutdownPopRequested) {
                        try {
                            this.sceneRenderingGuard = (IkarScene) this.sceneStack.peekLast();
                            this.shutdownPopRequested = false;
                            this.sceneRenderingGuard = null;
                            discardNativeBridgePendingEvents(nativeBridge);
                            return false;
                        } catch (Throwable th) {
                            this.sceneRenderingGuard = null;
                            throw th;
                        }
                    }
                    for (int destroyIndex = this.sceneStack.size - 1; destroyIndex >= 0; destroyIndex--) {
                        IkarScene destroyingScene = (IkarScene) this.sceneStack.items[destroyIndex];
                        if (destroyingScene.sceneLifecycleState == 4) {
                            try {
                                this.sceneRenderingGuard = destroyingScene;
                                destroyingScene.destroyScene();
                                if (destroyingScene.sceneLifecycleState == 4) {
                                    this.sceneStack.removeAt(destroyIndex);
                                }
                                this.sceneRenderingGuard = null;
                                if (uiCoordinator != null) {
                                    Vector<UiLayer> uiLayers = uiCoordinator.getUiLayers();
                                    for (int layerIndex = 0; layerIndex < uiLayers.size(); layerIndex++) {
                                        UiLayer uiLayer = uiLayers.elementAt(layerIndex);
                                        if (uiLayer.shouldClearDrawListOnSceneTransition()) {
                                            uiLayer.clearDrawList();
                                        }
                                    }
                                }
                                surfaceView.clearInputState();
                                discardNativeBridgePendingEvents(nativeBridge);
                                return false;
                            } finally {
                                this.sceneRenderingGuard = null;
                            }
                        }
                    }
                    int initScanIndex = 0;
                    while (true) {
                        int sceneIndex = initScanIndex;
                        if (sceneIndex < this.sceneStack.size) {
                            IkarScene stackScene = (IkarScene) this.sceneStack.items[sceneIndex];
                            if (stackScene.sceneLifecycleState == 0) {
                                app.setOrientationHandlingEnabled(false);
                                try {
                                    this.sceneRenderingGuard = stackScene;
                                    stackScene.initScene();
                                    if (stackScene.sceneLifecycleState == 0) {
                                        stackScene.sceneLifecycleState = 1;
                                    }
                                    app.setOrientationHandlingEnabled(true);
                                    if (uiCoordinator != null) {
                                        Vector<UiLayer> uiLayers2 = uiCoordinator.getUiLayers();
                                        for (int layerIndex = 0; layerIndex < uiLayers2.size(); layerIndex++) {
                                            UiLayer uiLayer = uiLayers2.elementAt(layerIndex);
                                            if (uiLayer.shouldClearDrawListOnSceneTransition()) {
                                                uiLayer.clearDrawList();
                                            }
                                        }
                                    }
                                    surfaceView.clearInputState();
                                    discardNativeBridgePendingEvents(nativeBridge);
                                    return false;
                                } catch (Throwable th2) {
                                    app.setOrientationHandlingEnabled(true);
                                    throw th2;
                                }
                            }
                            initScanIndex = sceneIndex + 1;
                        } else {
                            if (this.deferredSnapshotScene != null) {
                                if (this.snapshotRenderThread == null && this.deferredSnapshotScene != null) {
                                    try {
                                        this.deferredSnapshotScene.destroyScene();
                                    } catch (Exception e) {
                                    }
                                }
                                this.deferredSnapshotScene = null;
                                if (this.deferredSnapshotScene != null) {
                                    try {
                                        this.deferredSnapshotScene.initScene();
                                    } catch (Exception e2) {
                                    }
                                }
                            }
                            if (app.isShutdownRequested()) {
                                this.sceneStack.clear();
                                discardNativeBridgePendingEvents(nativeBridge);
                                return true;
                            }
                            if (this.exitConfirmPending) {
                                this.exitConfirmPending = false;
                                IkarMessageDialog messageDialog = new IkarMessageDialog(3, "Confirm");
                                messageDialog.setMessageContent("Quit the game?");
                                if (messageDialog.showDialogAndWait() == 4) {
                                    if (systemUiBridge != null) {
                                        systemUiBridge.notifyUiEvent(8);
                                    }
                                    this.appExitConfirmed = true;
                                    clearSceneStack();
                                    discardNativeBridgePendingEvents(nativeBridge);
                                    return true;
                                }
                            }
                            if (uiCoordinator != null) {
                                uiCoordinator.notifyOrientationIdle();
                            }
                            if (uiCoordinator != null) {
                                uiCoordinator.runHitTestPass();
                            }
                            if (uiCoordinator != null) {
                                uiCoordinator.notifyOrientationIdle();
                            }
                            if (!this.skipSceneTick) {
                                if (!this.activeSceneResumePending) {
                                    this.activeSceneResumePending = true;
                                    IkarScene activeScene = getActiveScene();
                                    if (nativeBridge != null) {
                                        nativeBridge.onSceneTickIdle();
                                    }
                                    if (activeScene != getActiveScene()) {
                                        discardNativeBridgePendingEvents(nativeBridge);
                                        return true;
                                    }
                                }
                                for (int backgroundSceneIndex = 0; backgroundSceneIndex < this.sceneStack.size - 1; backgroundSceneIndex++) {
                                    ((IkarScene) this.sceneStack.items[backgroundSceneIndex]).sceneTickFrameCount = 0;
                                }
                                IkarScene topScene = (IkarScene) this.sceneStack.peekLast();
                                if (topScene.sceneLifecycleState == 1) {
                                    onSceneStackChanged();
                                    topScene.sceneLifecycleState = 2;
                                }
                                if (topScene.sceneLifecycleState == 2) {
                                    try {
                                        this.sceneRenderingGuard = topScene;
                                        if (topScene.tickScene() && topScene.sceneLifecycleState == 2) {
                                            topScene.sceneLifecycleState = 3;
                                        }
                                        this.sceneRenderingGuard = null;
                                        topScene.sceneTickFrameCount++;
                                        discardNativeBridgePendingEvents(nativeBridge);
                                        return false;
                                    } catch (Throwable th3) {
                                        this.sceneRenderingGuard = null;
                                        throw th3;
                                    }
                                }
                            }
                            if (systemUiBridge != null) {
                                systemUiBridge.releaseRenderLock(true);
                            }
                            onBeginEngineTick();
                            this.activeSceneResumePending = false;
                            if (uiCoordinator != null) {
                                uiCoordinator.notifyOrientationIdle();
                            }
                            while (this.crossThreadSyncWaitFlag) {
                                RdgsTrace.enterSyncWait();
                                RdgsTrace.pollSyncWait();
                                this.crossThreadSyncAckFlag = true;
                                while (this.crossThreadSyncWaitFlag) {
                                    try {
                                        Thread.sleep(1L);
                                    } catch (Exception e3) {
                                    }
                                    RdgsTrace.pollSyncWait();
                                }
                                this.crossThreadSyncAckFlag = false;
                                RdgsTrace.exitSyncWait();
                                try {
                                    Thread.yield();
                                    Thread.sleep(10L);
                                } catch (Exception e4) {
                                }
                            }
                            int renderGateIndex = 0;
                            while (true) {
                                int gateIndex = renderGateIndex;
                                if (gateIndex >= this.sceneStack.size) {
                                    if (uiCoordinator != null) {
                                        uiCoordinator.clearAllDrawLists();
                                    }
                                    if (!this.skipRenderThisTick) {
                                        if (uiCoordinator != null) {
                                            uiCoordinator.updateViewportLayout();
                                        }
                                        long currentTimeMillis = System.currentTimeMillis();
                                        long surfaceLockStartNs = System.nanoTime();
                                        IkarCanvas canvas = surfaceView.lockCanvasForDraw();
                                        RdgsPerf.addSurfaceLockMs((System.nanoTime() - surfaceLockStartNs) / 1_000_000L);
                                        if (canvas != null) {
                                            long surfaceDrawStartNs = System.nanoTime();
                                            if (this.forceFullRenderNextFrame) {
                                                this.renderAllLayersNextFrame = true;
                                                this.forceFullRenderNextFrame = false;
                                            }
                                            if (uiCoordinator != null) {
                                                uiCoordinator.layoutAllLayers(canvas);
                                            }
                                            if (uiCoordinator != null) {
                                                uiCoordinator.drawUiLayers(canvas);
                                            }
                                            if (this.overlaySnapshotScene != null) {
                                                renderSnapshotScene(canvas);
                                            }
                                            if (uiCoordinator != null) {
                                                uiCoordinator.drawAllLayersBackground(canvas);
                                            }
                                            if (uiCoordinator != null) {
                                                uiCoordinator.drawDebugHitOverlay(canvas);
                                            }
                                            RdgsPerf.addSurfaceDrawMs((System.nanoTime() - surfaceDrawStartNs) / 1_000_000L);
                                            long surfaceUnlockStartNs = System.nanoTime();
                                            surfaceView.finishCanvasDraw();
                                            RdgsPerf.addSurfaceUnlockMs((System.nanoTime() - surfaceUnlockStartNs) / 1_000_000L);
                                            long currentTimeMillis2 = System.currentTimeMillis();
                                            long frameDrawMs = currentTimeMillis2 - currentTimeMillis;
                                            RdgsTrace.addRenderMs(frameDrawMs);
                                            if (frameDrawMs < 100) {
                                                this.drawingCacheGcCount = 0;
                                            }
                                            if (currentTimeMillis2 - this.lastDrawingCacheGcTimeMs > (this.drawingCacheGcCount >= 2 ? 60000L : 4000L)) {
                                                if (frameDrawMs >= 200) {
                                                    int slowFrameStreak = this.slowFrameStreakCount + 1;
                                                    this.slowFrameStreakCount = slowFrameStreak;
                                                    if (slowFrameStreak >= 8) {
                                                        this.lastDrawingCacheGcTimeMs = currentTimeMillis2;
                                                        this.drawingCacheGcCount++;
                                                        this.slowFrameStreakCount = 0;
                                                    }
                                                } else {
                                                    this.slowFrameStreakCount = 0;
                                                }
                                            }
                                        }
                                    }
                                    IkarScene topSceneAfterRender = (IkarScene) this.sceneStack.peekLast();
                                    if (topSceneAfterRender.sceneLifecycleState != 0 && topSceneAfterRender.sceneLifecycleState != 4) {
                                        topSceneAfterRender.sceneLifecycleState = 1;
                                    }
                                    this.skipRenderThisTick = false;
                                    if (app.isShutdownRequested()) {
                                        this.sceneStack.clear();
                                    }
                                    if (uiCoordinator != null) {
                                        uiCoordinator.notifyOrientationIdle();
                                    }
                                    discardNativeBridgePendingEvents(nativeBridge);
                                    return true;
                                }
                                if (((IkarScene) this.sceneStack.items[gateIndex]).sceneLifecycleState == 0) {
                                    discardNativeBridgePendingEvents(nativeBridge);
                                    return true;
                                }
                                renderGateIndex = gateIndex + 1;
                            }
                        }
                    }
                } finally {
                    discardNativeBridgePendingEvents(nativeBridge);
                }
            } catch (Exception e6) {
                if (nativeBridge != null && !nativeBridge.nativeBridgeErrorFlag) {
                    nativeBridge.nativeBridgeErrorFlag = true;
                }
                throw e6;
            }
        } catch (Error e7) {
            if (nativeBridge != null && !nativeBridge.nativeBridgeErrorFlag) {
                nativeBridge.nativeBridgeErrorFlag = true;
            }
            throw e7;
        }
    }

    public final void requestFullLayerRender() {
        this.renderAllLayersNextFrame = true;
    }

    public final int getSceneStackSize() {
        return this.sceneStack.size;
    }

    public final IkarScene getActiveScene() {
        if (this.sceneStack.size == 0) {
            return null;
        }
        return (IkarScene) this.sceneStack.peekLast();
    }

    private static void discardNativeBridgePendingEvents(NativeBridge nativeBridge) {
        if (nativeBridge != null && nativeBridge.nativeBridgeErrorFlag && nativeBridge.pendingNativeEventCount != 0) {
            nativeBridge.pendingNativeEventCount = 0;
        }
    }

    public final boolean clearSceneStack() {
        for (int stackIndex = 0; stackIndex < this.sceneStack.size; stackIndex++) {
            ((IkarScene) this.sceneStack.items[stackIndex]).sceneLifecycleState = 4;
        }
        SystemUiBridge systemUiBridge = SystemUiBridge.getInstance();
        if (systemUiBridge == null) {
            return true;
        }
        systemUiBridge.notifyUiEvent(8);
        return true;
    }

    public final IkarScene getRenderingScene() {
        return this.sceneRenderingGuard == null ? getActiveScene() : this.sceneRenderingGuard;
    }

    public final void requestAppExitConfirm() {
        this.exitConfirmPending = true;
    }

    public final boolean isExitConfirmPending() {
        return this.exitConfirmPending;
    }

    public final boolean isSkipSceneTick() {
        return this.skipSceneTick;
    }

    public final void requestFullRender() {
        this.forceFullRenderNextFrame = true;
    }

    @Override
    public void run() {
        IkarScene snapshotScene = this.deferredSnapshotScene;
        while (this.deferredSnapshotScene != null) {
            try {
                IkarSurfaceView surfaceView = IkarSurfaceView.getInstance();
                IkarCanvas canvas = surfaceView.lockCanvasForDraw();
                this.deferredSnapshotScene.renderScene(canvas);
                if (this.overlaySnapshotScene != null) {
                    renderSnapshotScene(canvas);
                }
                surfaceView.finishCanvasDraw();
                Thread.sleep(50L);
            } catch (Exception e) {
            }
        }
        if (snapshotScene != null) {
            try {
                snapshotScene.destroyScene();
            } catch (Exception e2) {
            }
        }
        this.snapshotRenderThread = null;
    }
}
