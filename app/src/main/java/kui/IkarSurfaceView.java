package kui;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import java.util.Vector;
import game.GameTickLoop;
import ikar.android.scene.IkarSceneRunner;
import uilayer.UiLayer;
import uilayer.UiLayerHost;

/**
 * Ikar canvas {@link SurfaceView} — locks Android canvas, routes touch/keys, softkey labels.
 * Singleton via {@link #getInstance()}; wired from {@link IApplication#onCreate()}.
 */
public final class IkarSurfaceView extends SurfaceView implements SurfaceHolder.Callback {

    private static IkarCanvas sharedScratchCanvas;

    EditText textInputEditText;

    private boolean textInputDialogOpen;

    String textInputResultText;

    protected IkarCanvas activeLayerCanvas;

    protected int navBarColorArgb;

    protected IkarFontContext canvasClipState;

    protected FrameLayout rootFrameLayout;

    protected boolean surfaceReady;

    protected int touchEventPhase;

    protected UiLayerHost uiLayerCoordinator;

    protected int cachedStatusBarHeightPx;

    protected int cachedImeLayoutMode;

    protected int disabledKeyMask;

    protected String[] pendingSoftkeyLabels;

    protected String[] committedSoftkeyLabels;

    protected int keyHistoryWriteIndex;

    protected int[] keyHistoryRingBuffer;

    protected int keysDownThisFrame;

    protected int keysHeldState;

    protected int keysReleasedThisFrame;

    protected int pendingKeyFlags;

    protected int doubleTapWindowFrames;

    protected int backKeyGraceFrames;

    protected boolean fullscreenLayoutActive;

    protected boolean pendingSurfaceResize;

    protected boolean allowVolumeKeyPassthrough;

    protected static IkarSurfaceView instance = null;

    private static Rect visibleDisplayFrameScratch = new Rect();

    private static DisplayMetrics displayMetricsScratch = new DisplayMetrics();

    private static Rect emptySurfaceDirtyRect = new Rect(0, 0, 0, 0);

    private IkarSurfaceView() {
        super(IApplication.getInstance().getApplicationContext());
        this.activeLayerCanvas = null;
        this.cachedStatusBarHeightPx = -1;
        this.cachedImeLayoutMode = -1;
        this.pendingSoftkeyLabels = new String[]{"", ""};
        this.committedSoftkeyLabels = new String[]{"", ""};
        this.keyHistoryRingBuffer = new int[60];
        this.doubleTapWindowFrames = 10;
        this.backKeyGraceFrames = 4;
        this.allowVolumeKeyPassthrough = true;
        SurfaceHolder holder = getHolder();
        setKeepScreenOn(true);
        holder.addCallback(this);
        setFocusable(true);
        setFocusableInTouchMode(true);
        requestFocus();
        this.canvasClipState = new IkarFontContext();
    }

    public static IkarSurfaceView getInstance() {
        if (instance == null) {
            instance = new IkarSurfaceView();
        }
        return instance;
    }

    public static boolean openUrlInBrowser(String url) {
        if (url == null || url.length() == 0) {
            return false;
        }
        try {
            IApplication app = IApplication.getInstance();
            SystemUiBridge systemUiBridge = SystemUiBridge.getInstance();
            if (systemUiBridge != null) {
                systemUiBridge.notifyUiEvent(4);
            }
            Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(url));
            if (url.startsWith("market://")) {
                intent.setFlags(268435456);
            }
            app.startActivity(intent);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    static boolean clearTextInputDialogFlag(IkarSurfaceView IkarSurfaceView) {
        IkarSurfaceView.textInputDialogOpen = false;
        return false;
    }

    private static int mapAndroidKeyCodeToSoftkeyBit(int keyCode) {
        switch (keyCode) {
            case 1:
            case 29:
            case 59:
                return 21;
            case 2:
            case 47:
            case 52:
            case 60:
                return 22;
            case 3:
            case 4:
            case 5:
            case 6:
            case 24:
            case 25:
            case 26:
            case 27:
            case 28:
            case 30:
            case 31:
            case 32:
            case 33:
            case 34:
            case 35:
            case 36:
            case 37:
            case 38:
            case 39:
            case 40:
            case 41:
            case 42:
            case 43:
            case 44:
            case 45:
            case 46:
            case 48:
            case 49:
            case 50:
            case 51:
            case 53:
            case 55:
            case 56:
            case 57:
            case 58:
            case 61:
            case 63:
            case 64:
            case 65:
            default:
                return -1;
            case 7:
                return 0;
            case 8:
                return 1;
            case 9:
                return 2;
            case 10:
                return 3;
            case 11:
                return 4;
            case 12:
                return 5;
            case 13:
                return 6;
            case 14:
                return 7;
            case 15:
                return 8;
            case 16:
                return 9;
            case 17:
                return 10;
            case 18:
                return 11;
            case 19:
                return 17;
            case 20:
                return 19;
            case 21:
                return 16;
            case 22:
                return 18;
            case 23:
            case 54:
            case 62:
            case 66:
                return 20;
        }
    }

    public static void onPreRenderHook() {
    }

    public static void onPostInputHook() {
    }

    public static int getDisplayWidthPx() {
        return IApplication.getInstance().getDisplayWidthPx();
    }

    public final IkarCanvas prepareCanvas(IkarCanvas canvas) {
        SurfaceHolder holder;
        Canvas lockCanvas;
        boolean lockOk = false;
        if (canvas == null) {
            if (this.activeLayerCanvas == null) {
                if (this.surfaceReady && (holder = getHolder()) != null) {
                    lockCanvas = holder.lockCanvas();
                    lockOk = lockCanvas != null;
                    if (lockOk) {
                    if (sharedScratchCanvas == null) {
                        sharedScratchCanvas = new IkarCanvas(lockCanvas);
                    }
                    this.activeLayerCanvas = sharedScratchCanvas;
                    this.activeLayerCanvas.bindCanvas(lockCanvas, (IkarBitmap) null);
                    }
                }
            } else {
                lockOk = true;
            }
            if (this.activeLayerCanvas == null) {
                return null;
            }
            canvas = this.activeLayerCanvas;
        }
        canvas.resetDrawState();
        canvas.setFontContext(this.canvasClipState);
        return canvas;
    }

    public final void setPendingSoftkeyLabel(int softkeySlotIndex, String label) {
        this.pendingSoftkeyLabels[softkeySlotIndex] = label;
        commitSoftkeyLabels();
    }

    public final void setSoftkeyLabels(String leftLabel, String rightLabel) {
        this.pendingSoftkeyLabels[0] = leftLabel;
        this.pendingSoftkeyLabels[1] = rightLabel;
    }

    public final void setUiLayerCoordinator(UiLayerHost uiLayerHost) {
        this.uiLayerCoordinator = uiLayerHost;
    }

    public final void attachToActivity(IApplication iApplication) {
        if (this.rootFrameLayout != null) {
            return;
        }
        this.rootFrameLayout = new FrameLayout(iApplication);
        this.rootFrameLayout.addView(this);
        iApplication.setContentView(this.rootFrameLayout);
    }

    public final void setFullscreenLayoutActive(boolean fullscreen) {
        if ((Build.VERSION.SDK_INT >= 19 && Build.BRAND.contains("Amazon") && Build.MODEL.startsWith("KF")) || getInstance().getImeLayoutMode() == 2) {
            return;
        }
        this.pendingSurfaceResize = true;
        this.fullscreenLayoutActive = fullscreen;
        Handler mainHandler = IApplication.getInstance().getMainThreadHandler();
        if (fullscreen) {
            mainHandler.post(new SetFullscreenFlagsRunnable(this));
        } else {
            mainHandler.post(new ClearFullscreenFlagsRunnable(this));
        }
    }

    public final boolean isKeyHeld(int keyMask) {
        return (this.keysHeldState & keyMask) != 0;
    }

    public final String showBlockingTextInput(String defaultText) {
        IApplication app = IApplication.getInstance();
        this.textInputResultText = defaultText;
        this.textInputDialogOpen = true;
        app.mainThreadHandler.post(new TextInputDialogShowRunnable(this));
        while (this.textInputDialogOpen) {
            IApplication.runBlockingRenderPoll(0);
        }
        this.textInputEditText = null;
        return this.textInputResultText;
    }

    public final IkarCanvas lockCanvasForDraw() {
        return prepareCanvas(this.activeLayerCanvas);
    }

    public final void unlockCanvasAndPost(IkarCanvas canvas) {
        if (canvas != this.activeLayerCanvas || this.activeLayerCanvas == null) {
            return;
        }
        GameTickLoop.getInstance().awaitVsyncBeforePresent();
        getHolder().unlockCanvasAndPost((Canvas) this.activeLayerCanvas.getCanvasHandle());
        debugRecordPresent();
        this.activeLayerCanvas.detachCanvas();
        this.activeLayerCanvas = null;
    }

    private static long debugLastPresentNanos = 0L;
    private static long debugPresentCount = 0L;
    static boolean debugPresentCadence = true;

    private static void debugRecordPresent() {
        if (!debugPresentCadence) {
            return;
        }
        long now = System.nanoTime();
        long count = debugPresentCount++;
        if (debugLastPresentNanos != 0L) {
            long dtUs = (now - debugLastPresentNanos) / 1000L;
            boolean spike = dtUs > 60000L || dtUs < 33000L;
        }
        debugLastPresentNanos = now;
    }

    public final void setAllowVolumeKeyPassthrough(boolean allow) {
        this.allowVolumeKeyPassthrough = allow;
    }

    public final boolean consumeKeyReleased(int keyMask) {
        int releasedSnapshot = this.keysReleasedThisFrame;
        this.keysReleasedThisFrame = (keyMask ^ (-1)) & releasedSnapshot;
        return (releasedSnapshot & keyMask) != 0;
    }

    public final void refreshSurfaceIfIdle() {
        Canvas lockCanvas;
        if (this.activeLayerCanvas != null) {
            finishCanvasDraw();
            return;
        }
        SurfaceHolder holder = getHolder();
        if (holder == null || (lockCanvas = holder.lockCanvas(emptySurfaceDirtyRect)) == null) {
            return;
        }
        holder.unlockCanvasAndPost(lockCanvas);
    }

    public final boolean wasKeyDoubleTapped(int keyMask) {
        int doubleTapWindowFrames = this.doubleTapWindowFrames;
        if ((this.keyHistoryRingBuffer[((this.keyHistoryWriteIndex + this.keyHistoryRingBuffer.length) - 1) % this.keyHistoryRingBuffer.length] & keyMask) == 0) {
            return false;
        }
        if ((this.keyHistoryRingBuffer[((this.keyHistoryWriteIndex + this.keyHistoryRingBuffer.length) - 2) % this.keyHistoryRingBuffer.length] & keyMask) != 0) {
            for (int frameOffset = 1; frameOffset < doubleTapWindowFrames; frameOffset++) {
                int historySnapshot = this.keyHistoryRingBuffer[(((this.keyHistoryWriteIndex + this.keyHistoryRingBuffer.length) - 2) - frameOffset) % this.keyHistoryRingBuffer.length];
                int maskedKeys = historySnapshot & keyMask;
                if (historySnapshot - maskedKeys != 0 || maskedKeys == 0) {
                    return false;
                }
            }
        }
        return true;
    }

    public final void finishCanvasDraw() {
        unlockCanvasAndPost(this.activeLayerCanvas);
    }

    public final void keyDown(int keyMask) {
        if (keyMask == -1) {
            return;
        }
        this.pendingKeyFlags |= keyMask;
        this.keysDownThisFrame |= keyMask;
        if (this.uiLayerCoordinator != null) {
            this.uiLayerCoordinator.onPauseAllLayers();
        }
    }

    public final String getSoftkeyLeftLabel() {
        return this.committedSoftkeyLabels[0];
    }

    public final void keyUp(int keyMask) {
        if (keyMask == -1) {
            return;
        }
        this.keysDownThisFrame &= keyMask ^ (-1);
        if (this.uiLayerCoordinator != null) {
            this.uiLayerCoordinator.resetSharedStateAllLayers();
        }
    }

    public final String getSoftkeyRightLabel() {
        return this.committedSoftkeyLabels[1];
    }

    public final void keyTap(int keyMask) {
        if (keyMask == -1) {
            return;
        }
        this.pendingKeyFlags |= keyMask;
        if (this.uiLayerCoordinator != null) {
            this.uiLayerCoordinator.onPauseAllLayers();
            this.uiLayerCoordinator.resetSharedStateAllLayers();
        }
    }

    public final void commitSoftkeyLabels() {
        if (!this.committedSoftkeyLabels[0].equals(this.pendingSoftkeyLabels[0])) {
            this.committedSoftkeyLabels[0] = this.pendingSoftkeyLabels[0];
        }
        if (this.committedSoftkeyLabels[1].equals(this.pendingSoftkeyLabels[1])) {
            return;
        }
        this.committedSoftkeyLabels[1] = this.pendingSoftkeyLabels[1];
    }

    public final void setNavBarColorArgb(int navBarColorArgb) {
        this.navBarColorArgb = navBarColorArgb;
    }

    public final void resetDoubleTapWindow() {
        this.doubleTapWindowFrames = 10;
    }

    public final void resetBackKeyGraceFrames() {
        this.backKeyGraceFrames = 4;
    }

    public final void advanceInputFrame() {
        int keysThisFrame = this.keysDownThisFrame | this.pendingKeyFlags;
        this.pendingKeyFlags = 0;
        this.keysReleasedThisFrame = (this.keysHeldState ^ keysThisFrame) & keysThisFrame;
        this.keysHeldState = keysThisFrame;
        this.keysDownThisFrame &= -2097153;
        this.keysDownThisFrame &= -4194305;
        this.keyHistoryRingBuffer[this.keyHistoryWriteIndex] = keysThisFrame;
        this.keyHistoryWriteIndex = (this.keyHistoryWriteIndex + 1) % this.keyHistoryRingBuffer.length;
    }

    public final int getKeysHeldState() {
        return this.keysHeldState;
    }

    public final int getKeysDownThisFrame() {
        return this.keysDownThisFrame;
    }

    public final void clearInputState() {
        for (int ringIndex = 0; ringIndex < this.keyHistoryRingBuffer.length; ringIndex++) {
            this.keyHistoryRingBuffer[ringIndex] = 0;
        }
        this.keyHistoryWriteIndex = 0;
        this.keysReleasedThisFrame = 0;
        this.keysHeldState = 0;
        this.pendingKeyFlags = 0;
        this.keysDownThisFrame = 0;
    }

    @Override
    public final boolean onKeyDown(int keyCode, KeyEvent keyEvent) {
        int softkeyBitIndex;
        if (keyCode == 25 || keyCode == 24) {
            SoundPlayer.getInstance().refreshAllChannelVolumes();
        }
        if (this.uiLayerCoordinator != null) {
            this.uiLayerCoordinator.onResumeAllLayers();
        }
        if (keyEvent.getRepeatCount() == 0 && (softkeyBitIndex = mapAndroidKeyCodeToSoftkeyBit(keyCode)) != -1 && (this.disabledKeyMask & (1 << softkeyBitIndex)) == 0) {
            this.keysDownThisFrame = (1 << softkeyBitIndex) | this.keysDownThisFrame;
            if (this.uiLayerCoordinator != null) {
                this.uiLayerCoordinator.onPauseAllLayers();
            }
        }
        return true;
    }

    @Override
    public final boolean onKeyUp(int keyCode, KeyEvent keyEvent) {
        int softkeyBitIndex;
        if (keyCode == 25 || keyCode == 24) {
            AudioManager audioManager = (AudioManager) IApplication.getInstance().getSystemService("audio");
            int streamMaxVolume = audioManager.getStreamMaxVolume(3);
            int streamVolume = audioManager.getStreamVolume(3);
            if (keyCode == 25) {
                if (streamVolume > 0) {
                    streamVolume--;
                }
            } else if (streamVolume < streamMaxVolume) {
                streamVolume++;
            }
            audioManager.setStreamVolume(3, streamVolume, 1);
            SoundPlayer.getInstance().refreshAllChannelVolumes();
        }
        if (this.uiLayerCoordinator != null) {
            this.uiLayerCoordinator.onDestroyAllLayers();
        }
        if (keyEvent.getRepeatCount() == 0 && (softkeyBitIndex = mapAndroidKeyCodeToSoftkeyBit(keyCode)) != -1 && (this.disabledKeyMask & (1 << softkeyBitIndex)) == 0) {
            this.keysDownThisFrame = ((1 << softkeyBitIndex) ^ (-1)) & this.keysDownThisFrame;
            if (this.uiLayerCoordinator != null) {
                this.uiLayerCoordinator.resetSharedStateAllLayers();
            }
        }
        return true;
    }

    @Override
    public final boolean onTouchEvent(MotionEvent motionEvent) {
        if (this.surfaceReady) {
            this.touchEventPhase = (int) (System.currentTimeMillis() % 40);
            if (this.uiLayerCoordinator != null) {
                Vector<UiLayer> uiLayers = this.uiLayerCoordinator.getUiLayers();
                for (int layerIndex = uiLayers.size() - 1; layerIndex >= 0; layerIndex--) {
                    uiLayers.elementAt(layerIndex).ingestMotionEvent(motionEvent);
                }
            }
        }
        return true;
    }

    @Override
    public final boolean onTrackballEvent(MotionEvent motionEvent) {
        if (this.surfaceReady && this.uiLayerCoordinator != null) {
            Vector<UiLayer> uiLayers = this.uiLayerCoordinator.getUiLayers();
            for (int layerIndex = uiLayers.size() - 1; layerIndex >= 0; layerIndex--) {
                uiLayers.elementAt(layerIndex).onTrackballEvent();
            }
        }
        return true;
    }

    public final boolean isFullscreenLayoutActive() {
        return this.fullscreenLayoutActive;
    }

    public final UiLayerHost getUiLayerCoordinator() {
        return this.uiLayerCoordinator;
    }

    public final int getUsableHeightPx() {
        IApplication app = IApplication.getInstance();
        int usableHeightPx = this.fullscreenLayoutActive ? app.getDisplayHeightPx() : app.getDisplayHeightPx() - getStatusBarHeightPx();
        if (!Build.PRODUCT.contains("Kindle Fire") && (!Build.BRAND.contains("Amazon") || !Build.MODEL.startsWith("KF"))) {
            return usableHeightPx;
        }
        app.getWindow().getDecorView().getWindowVisibleDisplayFrame(visibleDisplayFrameScratch);
        ((WindowManager) app.getSystemService("window")).getDefaultDisplay().getMetrics(displayMetricsScratch);
        return usableHeightPx - (displayMetricsScratch.heightPixels - visibleDisplayFrameScratch.bottom);
    }

    @Override
    public final void surfaceChanged(SurfaceHolder surfaceHolder, int format, int widthPx, int heightPx) {
        if (this.pendingSurfaceResize) {
            this.pendingSurfaceResize = false;
        }
        IkarSceneRunner sceneRunner = IApplication.getInstance().getSceneRunner();
        if (sceneRunner != null) {
            sceneRunner.requestFullRender();
        }
    }

    @Override
    public final void surfaceCreated(SurfaceHolder surfaceHolder) {
        this.surfaceReady = true;
    }

    @Override
    public final void surfaceDestroyed(SurfaceHolder surfaceHolder) {
        this.surfaceReady = false;
    }

    public final int getStatusBarHeightPx() {
        if (hasCachedStatusBarHeight()) {
            return this.cachedStatusBarHeightPx;
        }
        IApplication app = IApplication.getInstance();
        int legacyStatusBarHeightPx = app.getLegacyStatusBarHeightPx();
        if (legacyStatusBarHeightPx > 0) {
            this.cachedStatusBarHeightPx = legacyStatusBarHeightPx;
            return legacyStatusBarHeightPx;
        }
        app.getWindow().getDecorView().getWindowVisibleDisplayFrame(visibleDisplayFrameScratch);
        ((WindowManager) app.getSystemService("window")).getDefaultDisplay().getMetrics(displayMetricsScratch);
        if (visibleDisplayFrameScratch.top >= visibleDisplayFrameScratch.bottom) {
            return 0;
        }
        this.cachedStatusBarHeightPx = visibleDisplayFrameScratch.top != 0 ? visibleDisplayFrameScratch.top : displayMetricsScratch.heightPixels - visibleDisplayFrameScratch.bottom;
        return this.cachedStatusBarHeightPx;
    }

    public final boolean hasCachedStatusBarHeight() {
        return this.cachedStatusBarHeightPx != -1;
    }

    public final boolean getAllowVolumeKeyPassthrough() {
        return this.allowVolumeKeyPassthrough;
    }

    public final int getImeLayoutMode() {
        IApplication app = IApplication.getInstance();
        if (app.getLegacyStatusBarHeightPx() > 0) {
            this.cachedImeLayoutMode = 2;
            return 2;
        }
        app.getWindow().getDecorView().getWindowVisibleDisplayFrame(visibleDisplayFrameScratch);
        ((WindowManager) app.getSystemService("window")).getDefaultDisplay().getMetrics(displayMetricsScratch);
        if (visibleDisplayFrameScratch.top > 0) {
        }
        this.cachedImeLayoutMode = visibleDisplayFrameScratch.bottom < displayMetricsScratch.heightPixels ? 2 : 0;
        if (this.cachedImeLayoutMode != -1) {
            return this.cachedImeLayoutMode;
        }
        return 0;
    }

    public final boolean hasCachedImeLayoutMode() {
        return this.cachedImeLayoutMode != -1;
    }
}
