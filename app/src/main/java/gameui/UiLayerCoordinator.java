package gameui;

import ikar.android.boot.IkarBootConfig;
import ikar.android.content.GameAssetLoader;
import ikar.android.scene.IkarScene;
import uilayer.UiLayerHost;
import kui.IkarCanvas;
import kui.IkarBitmap;
import kui.IApplication;
import kui.IkarSurfaceView;
import ikar.android.util.JarInflater;
import game.GameSimulation;
import game.ScreenNavigationState;
import game.GameTickLoop;
import runtime.GameRuntime;

/**
 * UI layer coordinator — loads {@link GameDataArchive} + {@link SystemUiBar} from {@code system.dat},
 * runs per-frame layout ({@link #updateViewportLayout()}), draws button ripple effects
 */
public final class UiLayerCoordinator extends UiLayerHost {

    protected static UiLayerCoordinator instance;

    public static GameDataArchive gameDataArchive;

    public static SystemUiBar systemUiBar;

    protected boolean preferLandscapeLayout;

    private UiLayerCoordinator() {
    }

    public static int officeViewportOffsetY(int viewportLogicHeight) {
        if (IkarBootConfig.debugCompactOfficeLayout) {
            return viewportLogicHeight > 240 ? viewportLogicHeight - 240 : 0;
        }
        return (viewportLogicHeight - 240) / 2;
    }

    public static boolean isOfficeCompactLayoutActive() {
        return isOfficeCompactLayout(GameTickLoop.getInstance());
    }

    public static void initUiLayers() {
        if (instance != null) {
            return;
        }
        instance = new UiLayerCoordinator();
        IApplication app = IApplication.getInstance();
        if (app.isDisplayLandscape()) {
            instance.preferLandscapeLayout = app.getDisplayWidthPx() < app.getDisplayHeightPx();
        } else {
            instance.preferLandscapeLayout = app.getDisplayWidthPx() > app.getDisplayHeightPx();
        }
        IkarSurfaceView.getInstance().setUiLayerCoordinator(instance);
        try {
            JarInflater jarInflater = new JarInflater(GameAssetLoader.readAssetBytes("system.dat"));
            try {
                GameDataArchive.loadFromSystemArchive(jarInflater);
                SystemUiBar.loadFromSystemArchive(jarInflater);
            } finally {
                jarInflater.release();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        gameDataArchive = GameDataArchive.getInstance();
        instance.uiLayers.add(gameDataArchive);
        systemUiBar = SystemUiBar.getInstance();
        instance.uiLayers.add(systemUiBar);
    }

    @Override
    public final void updateViewportLayout() {
        int referenceHeightPx;
        GameRuntime gameRuntime = GameRuntime.getRuntime();
        IkarSurfaceView surfaceView = IkarSurfaceView.getInstance();
        UiEffectRuntime effectRuntime = UiEffectRuntime.getInstance();
        GameTickLoop tickLoop = GameTickLoop.getInstance();
        if (!surfaceView.hasCachedStatusBarHeight()) {
            surfaceView.getStatusBarHeightPx();
        }
        if (!surfaceView.hasCachedImeLayoutMode()) {
            surfaceView.getImeLayoutMode();
        }
        IApplication app = IApplication.getInstance();
        int displayWidthPx = app.getDisplayWidthPx();
        int displayHeightPx = app.getDisplayHeightPx();
        int surfaceDisplayWidthPx = IkarSurfaceView.getDisplayWidthPx();
        int usableHeightPx = surfaceView.getUsableHeightPx();
        if ((this.preferLandscapeLayout || (app.isDisplayLandscape() ? displayWidthPx >= displayHeightPx : displayWidthPx <= displayHeightPx)) && (!this.preferLandscapeLayout || (app.isDisplayLandscape() ? displayWidthPx <= displayHeightPx : displayWidthPx >= displayHeightPx))) {
            referenceHeightPx = displayHeightPx;
        } else {
            usableHeightPx = surfaceDisplayWidthPx;
            referenceHeightPx = displayWidthPx;
        }
        int layoutScalePercent = app.getLayoutScalePercent();
        if (IkarBootConfig.debugMaxLayoutScalePercent > 0
                && layoutScalePercent > IkarBootConfig.debugMaxLayoutScalePercent) {
            layoutScalePercent = IkarBootConfig.debugMaxLayoutScalePercent;
        }
        gameDataArchive.setLayoutScalePercent(layoutScalePercent);
        systemUiBar.setLayoutScalePercent((((layoutScalePercent * 240) / 100) * 100) / 320);
        int prevGameContentWidth = gameDataArchive.getContentWidth();
        int prevGameContentHeight = gameDataArchive.getContentHeight();
        int prevBarContentWidth = systemUiBar.getContentWidth();
        int prevBarContentHeight = systemUiBar.getContentHeight();
        int gameLayoutScalePercent = gameDataArchive.getLayoutScalePercent();
        int barLayoutScalePercent = systemUiBar.getLayoutScalePercent();
        gameDataArchive.setViewportSize((gameLayoutScalePercent * 240) / 100, (gameLayoutScalePercent * 240) / 100);
        systemUiBar.setViewportSize(gameDataArchive.getContentWidth(), usableHeightPx);
        int softkeyBarHeightPx = (barLayoutScalePercent * 160) / 100;
        int compactBarMaxHeightPx = (barLayoutScalePercent * 90) / 100;
        int hiddenBarThresholdPx = (barLayoutScalePercent * 40) / 100;
        int contentBottomGapPx = referenceHeightPx - gameDataArchive.getContentHeight();
        boolean titleScreenLayout = tickLoop.getActiveScene() != null && tickLoop.getActiveScene().getSceneKindId() == 1;
        systemUiBar.getSoftkeyBarLayoutMode();
        int softkeyBarLayoutMode = contentBottomGapPx < hiddenBarThresholdPx ? 2 : contentBottomGapPx < softkeyBarHeightPx ? 1 : (gameRuntime.activeSaveSlot == null || gameRuntime.activeSaveSlot.saveSlotIntFields == null) ? 0 : gameRuntime.activeSaveSlot.saveSlotIntFields[13];
        if (titleScreenLayout) {
            softkeyBarLayoutMode = 1;
            softkeyBarHeightPx = compactBarMaxHeightPx;
        }
        if (softkeyBarLayoutMode != systemUiBar.getSoftkeyBarLayoutMode()) {
            systemUiBar.setSoftkeyBarLayoutMode(softkeyBarLayoutMode);
        }
        if (softkeyBarLayoutMode != 0) {
            if (softkeyBarLayoutMode == 1) {
                softkeyBarHeightPx = contentBottomGapPx - surfaceView.getStatusBarHeightPx();
                if (softkeyBarHeightPx >= compactBarMaxHeightPx) {
                    softkeyBarHeightPx = compactBarMaxHeightPx;
                }
            } else {
                softkeyBarHeightPx = 0;
            }
        }
        systemUiBar.setContentHeightPx(softkeyBarHeightPx);
        boolean useFullscreenLayout = softkeyBarLayoutMode == 2 ? true : (gameDataArchive.getContentHeight() + softkeyBarHeightPx) + surfaceView.getStatusBarHeightPx() > referenceHeightPx;
        if (tickLoop.isSkipSceneTick()) {
            useFullscreenLayout = true;
        }
        if (useFullscreenLayout != surfaceView.isFullscreenLayoutActive()) {
            surfaceView.setFullscreenLayoutActive(useFullscreenLayout);
        }
        int refreshedDisplayWidthPx = IkarSurfaceView.getDisplayWidthPx();
        int refreshedUsableHeightPx = surfaceView.getUsableHeightPx();
        if (isOfficeCompactLayout(tickLoop)) {
            int squarePx = officeCompactSquarePx(gameLayoutScalePercent);
            int gameH = officeCompactLayerHeightPx(
                    refreshedUsableHeightPx,
                    compactBarMaxHeightPx,
                    squarePx,
                    softkeyBarHeightPx,
                    softkeyBarLayoutMode);
            int gameY = refreshedUsableHeightPx - compactBarMaxHeightPx - gameH;
            if (gameY < 0) {
                gameY = 0;
            }
            gameDataArchive.setViewportSize(squarePx, gameH);
            gameDataArchive.setContentOrigin((refreshedDisplayWidthPx - squarePx) / 2, gameY);
        } else if (softkeyBarLayoutMode == 2) {
            gameDataArchive.setViewportSize(refreshedDisplayWidthPx, refreshedUsableHeightPx);
            gameDataArchive.setContentOrigin(0, 0);
        } else if (titleScreenLayout) {
            int gameSidePx = (gameLayoutScalePercent * 240) / 100;
            int decorativeGapPx = (barLayoutScalePercent * 70) / 100;
            int gameLayerHeightPx = gameSidePx + decorativeGapPx;
            int gameY = refreshedUsableHeightPx - softkeyBarHeightPx - gameLayerHeightPx;
            if (gameY < 0) {
                gameY = 0;
            }
            gameDataArchive.setViewportSize(gameSidePx, gameLayerHeightPx);
            gameDataArchive.setContentOrigin((refreshedDisplayWidthPx - gameSidePx) / 2, gameY);
        } else {
            int gameContentHeightPx = refreshedUsableHeightPx - softkeyBarHeightPx;
            gameDataArchive.setContentHeightPx(gameContentHeightPx);
            gameDataArchive.setContentOrigin((refreshedDisplayWidthPx - gameDataArchive.getContentWidth()) / 2, refreshedUsableHeightPx - (softkeyBarHeightPx + gameContentHeightPx));
        }
        systemUiBar.setViewportSize(refreshedDisplayWidthPx, refreshedUsableHeightPx);
        int systemBarOriginY = refreshedUsableHeightPx - softkeyBarHeightPx;
        if (softkeyBarLayoutMode == 2 || isOfficeCompactLayout(tickLoop)) {
            systemBarOriginY = refreshedUsableHeightPx - compactBarMaxHeightPx;
        }
        systemUiBar.setContentOrigin((refreshedDisplayWidthPx - systemUiBar.getContentWidth()) / 2, systemBarOriginY);
        if (gameDataArchive.getContentY() < 0) {
            gameDataArchive.setContentOrigin(gameDataArchive.getContentX(), 0);
        }
        if (prevBarContentWidth != systemUiBar.getContentWidth() || prevBarContentHeight != systemUiBar.getContentHeight()) {
            effectRuntime.clearEffectsForLayer(systemUiBar);
        }
        debugLogOfficeLayerLayout(tickLoop, gameLayoutScalePercent);
        if (prevGameContentWidth == gameDataArchive.getContentWidth() && prevGameContentHeight == gameDataArchive.getContentHeight()) {
            return;
        }
        effectRuntime.clearEffectsForLayer(gameDataArchive);
    }

    private static int debugLayoutFrameCounter = 0;
    private static int debugLastLayoutVpW = -1;
    private static int debugLastLayoutVpH = -1;
    private static int debugLastLayoutContentW = -1;
    private static int debugLastLayoutContentH = -1;
    private static int debugLastLayoutContentX = -1;
    private static int debugLastLayoutContentY = -1;

    private static void debugLogOfficeLayerLayout(GameTickLoop tickLoop, int gameLayoutScalePercent) {
        if (!IkarBootConfig.debugCompactOfficeLayout || !isOfficeCompactLayout(tickLoop)) {
            return;
        }
        int vpW = gameDataArchive.getViewportWidth();
        int vpH = gameDataArchive.getViewportHeight();
        int cW = gameDataArchive.getContentWidth();
        int cH = gameDataArchive.getContentHeight();
        int cX = gameDataArchive.getContentX();
        int cY = gameDataArchive.getContentY();
        boolean changed = vpW != debugLastLayoutVpW || vpH != debugLastLayoutVpH
                || cW != debugLastLayoutContentW || cH != debugLastLayoutContentH
                || cX != debugLastLayoutContentX || cY != debugLastLayoutContentY;
        debugLayoutFrameCounter++;
        if (changed || (debugLayoutFrameCounter % 30) == 0) {
            int scaleXpermille = vpW > 0 ? (cW * 1000) / vpW : 0;
            debugLastLayoutVpW = vpW;
            debugLastLayoutVpH = vpH;
            debugLastLayoutContentW = cW;
            debugLastLayoutContentH = cH;
            debugLastLayoutContentX = cX;
            debugLastLayoutContentY = cY;
        }
    }

    private static boolean isOfficeCompactLayout(GameTickLoop tickLoop) {
        if (!IkarBootConfig.debugCompactOfficeLayout) {
            return false;
        }
        IkarScene activeScene = tickLoop.getActiveScene();
        if (activeScene == null) {
            return false;
        }
        int sceneKindId = activeScene.getSceneKindId();
        if (sceneKindId == 2) {
            return true;
        }
        return sceneKindId == 4 && GameSimulation.isGameSessionActive();
    }

    private static int officeCompactSquarePx(int gameLayoutScalePercent) {
        return (gameLayoutScalePercent * 240) / 100;
    }

    private static int officeCompactLayerHeightPx(
            int usableHeightPx,
            int compactBarMaxHeightPx,
            int squarePx,
            int softkeyBarHeightPx,
            int softkeyBarLayoutMode) {
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE
                && !GameSimulation.screenNav.isPauseOverlayOpen()) {
            return squarePx;
        }
        int tallHeightPx = usableHeightPx - compactBarMaxHeightPx;
        if (softkeyBarLayoutMode != 2 && softkeyBarHeightPx > compactBarMaxHeightPx) {
            tallHeightPx = usableHeightPx - softkeyBarHeightPx;
        }
        if (tallHeightPx < squarePx) {
            return squarePx;
        }
        return tallHeightPx;
    }

    @Override
    public final void drawUiLayers(IkarCanvas canvas) {
        IkarSurfaceView surfaceView = IkarSurfaceView.getInstance();
        UiEffectRuntime effectRuntime = UiEffectRuntime.getInstance();
        canvas.setDrawColorRgb(0, 0, 0);
        if (isOfficeCompactLayoutActive()) {
            int surfaceWidthPx = surfaceView.getWidth();
            int surfaceHeightPx = surfaceView.getHeight();
            int gameTopPx = gameDataArchive.getContentY();
            if (gameTopPx > 0) {
                canvas.fillRect(0.0f, 0.0f, surfaceWidthPx, gameTopPx);
            }
            int gameBottomPx = gameDataArchive.getContentY() + gameDataArchive.getContentHeight();
            if (gameBottomPx < surfaceHeightPx) {
                canvas.fillRect(0.0f, gameBottomPx, surfaceWidthPx, surfaceHeightPx - gameBottomPx);
            }
        } else {
            canvas.fillRect(0.0f, 0.0f, surfaceView.getWidth(), surfaceView.getHeight());
        }
        super.drawUiLayers(canvas);
        for (int effectIndex = 0; effectIndex < effectRuntime.activeEffects.size; effectIndex++) {
            try {
                ButtonRippleEffect ripple = effectRuntime.activeEffects.getAt(effectIndex);
                float layoutScale = ripple.ownerUiLayer.getLayoutScalePercent() / 100.0f;
                int rippleAnimFrame = ((int) (System.currentTimeMillis() - ripple.startTimeMs)) / 50;
                if (ripple.animKind == 0) {
                    Object[] animPayloadObjects = (Object[]) ripple.animPayload;
                    IkarBitmap rippleBitmap = (IkarBitmap) animPayloadObjects[0];
                    float[] spriteUvRect = (float[]) animPayloadObjects[1];
                    int rippleAlpha = 160 - (rippleAnimFrame * 18);
                    if (rippleAlpha > 0) {
                        float rippleSize = 2.5f * rippleAnimFrame * layoutScale;
                        float rippleDrawX = (ripple.ownerUiLayer.getContentX() + (ripple.posX * layoutScale)) - (rippleSize / 2.0f);
                        float rippleDrawY = ((ripple.posY * layoutScale) + ripple.ownerUiLayer.getContentY()) - (rippleSize / 2.0f);
                        float destWidth = spriteUvRect[0] * layoutScale;
                        float destHeight = spriteUvRect[1] * layoutScale;
                        canvas.setBlendMode(1, rippleAlpha, 255 - rippleAlpha);
                        canvas.drawBitmapScaled(rippleBitmap, rippleDrawX, rippleDrawY, destWidth + rippleSize, destHeight + rippleSize, (int) (spriteUvRect[2] + 0.5f), (int) (spriteUvRect[3] + 0.5f), (int) (spriteUvRect[4] + 0.5f), (int) (spriteUvRect[5] + 0.5f));
                        canvas.setBlendMode(0, 255, 0);
                    }
                }
            } catch (Exception e) {
            }
        }
        for (int cleanupIndex = effectRuntime.activeEffects.size - 1; cleanupIndex >= 0; cleanupIndex--) {
            if (effectRuntime.activeEffects.getAt(cleanupIndex).tickRippleAnim()) {
                effectRuntime.activeEffects.removeAt(cleanupIndex);
            }
        }
    }

    @Override
    public final void drawDebugHitOverlay(IkarCanvas canvas) {
        if (systemUiBar.showSystemBar) {
            if (systemUiBar.isPointerDown() || gameDataArchive.isPointerDown()) {
                super.drawDebugHitOverlay(canvas);
            }
        }
    }
}
