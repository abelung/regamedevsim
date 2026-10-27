package game;

import gameui.UiLayerCoordinator;
import ikar.android.util.UiStringTable;
import kui.IkarBitmap;
import kui.IkarCanvas;
import kui.IkarFontContext;
import runtime.GameRuntime;

/** Logical viewport size, render-pass flags, and shared UI font context. */
public final class RenderViewportState {

    public static final int DEFAULT_VIEWPORT_WIDTH_PX = 240;
    public static final int DEFAULT_VIEWPORT_HEIGHT_PX = 216;
    public static final int SOFTKEY_BAR_HEIGHT_PX = 24;
    public static final int OFFICE_CANVAS_SIZE_PX = 240;

    public int viewportWidthPx = DEFAULT_VIEWPORT_WIDTH_PX;

    public int viewportHeightPx = DEFAULT_VIEWPORT_HEIGHT_PX;

    public int displayScalePercent = 100;

    public int renderPassState;

    public int renderSubPassIndex;

    private int mainUiDrawPendingFlag;

    private int uiDrawScratchCounter;

    public IkarFontContext uiFontRenderer;

    public void syncViewportForRender(int bridgeWidthPx, int bridgeHeightPx, int scalePercent) {
        viewportWidthPx = (bridgeWidthPx * 100) / scalePercent;
        viewportHeightPx = ((bridgeHeightPx - SOFTKEY_BAR_HEIGHT_PX) * 100) / scalePercent;
        renderPassState = 2;
        renderSubPassIndex = 0;
    }

    public void finishSceneRender() {
        renderPassState = -1;
    }

    public void resetSubPassIndex() {
        renderSubPassIndex = 0;
    }

    public void beginSimTickRender() {
        renderPassState = 1;
        renderSubPassIndex = 0;
    }

    public void endSimTickRender() {
        renderPassState = -1;
    }

    public int resolveStatusBarBitmapWidth(int bridgeWidthPx) {
        if (bridgeWidthPx > 0) {
            return bridgeWidthPx;
        }
        return viewportWidthPx > 0 ? viewportWidthPx : DEFAULT_VIEWPORT_WIDTH_PX;
    }

    public void recreateOffscreenStatusBarBitmap(GameRuntime runtime, int bridgeWidthPx) {
        int barWidth = resolveStatusBarBitmapWidth(bridgeWidthPx);
        if (runtime.offscreenBitmap != null) {
            runtime.offscreenCanvas.releaseCanvas();
            runtime.offscreenBitmap.dispose();
        }
        runtime.offscreenBitmap = IkarBitmap.createRgb565Scaled(barWidth, SOFTKEY_BAR_HEIGHT_PX);
        runtime.offscreenCanvas = runtime.offscreenBitmap.createCanvas();
        IkarCanvas canvas = runtime.offscreenCanvas;
        canvas.setDrawColor(IkarCanvas.rgbColor(0, 0, 0));
        canvas.fillRect(0.0f, 0.0f, runtime.offscreenBitmap.getLogicWidth(), runtime.offscreenBitmap.getLogicHeight());
    }

    public void renderOfficeSceneCanvas(IkarCanvas canvas, GameSimulation sim) {
        syncViewportForRender(sim.uiBridge.getViewportWidth(), sim.uiBridge.getViewportHeight(), displayScalePercent);
        int officeCenterX = (sim.uiBridge.getViewportWidth() - OFFICE_CANVAS_SIZE_PX) / 2;
        int viewportLogicHeight = sim.uiBridge.getViewportHeight();
        int officeCenterY = UiLayerCoordinator.officeViewportOffsetY(viewportLogicHeight);
        canvas.setDrawColorRgb(0, 0, 0);
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE) {
            canvas.setTranslate(officeCenterX, officeCenterY);
            canvas.fillRect(0.0f, 0.0f, OFFICE_CANVAS_SIZE_PX, OFFICE_CANVAS_SIZE_PX);
        } else {
            canvas.fillRect(0.0f, 0.0f, sim.uiBridge.getViewportWidth(), sim.uiBridge.getViewportHeight());
            sim.runtime.dataArchive.blitArchiveAnimStrip(canvas, sim.uiBridge.getViewportHeight() + 1);
            canvas.setTranslate(officeCenterX, officeCenterY);
        }
        if (GameSimulation.input.dispatchEnabled == 1) {
            canvas.setFontContext(uiFontRenderer);
            OfficeMainLayerDrawer.draw(canvas, sim);
            resetSubPassIndex();
        }
        canvas.setTranslate(0, 0);
        finishSceneRender();
    }

    public boolean isMainUiDrawPending() {
        return mainUiDrawPendingFlag != 0;
    }

    public int getMainUiDrawPendingFlag() {
        return mainUiDrawPendingFlag;
    }

    public void clearMainUiDrawPending() {
        mainUiDrawPendingFlag = 0;
    }

    public void markMainUiDrawPending() {
        mainUiDrawPendingFlag = 1;
    }

    public boolean advanceMainUiDrawGate(int screenId, Runnable redrawMessageOverlay) {
        if (!isMainUiDrawPending()) {
            return false;
        }
        if (screenId == ScreenNavigationState.SCREEN_MESSAGE) {
            redrawMessageOverlay.run();
        } else if (screenId == ScreenNavigationState.SCREEN_OFFICE) {
            clearMainUiDrawPending();
        } else {
            return true;
        }
        return screenId != ScreenNavigationState.SCREEN_OFFICE;
    }

    public void resetUiDrawScratchCounter() {
        uiDrawScratchCounter = 0;
    }

    public void incrementUiDrawScratchCounter() {
        uiDrawScratchCounter++;
    }

    public void initSceneDefaults() {
        displayScalePercent = 100;
    }

    public void initUiFontRenderer() {
        uiFontRenderer = new IkarFontContext();
        if (!UiStringTable.isJapaneseLocale()) {
            uiFontRenderer.setTypefaceStyle(1);
            uiFontRenderer.setTypefaceFamilyIndex(2);
        }
    }
}
