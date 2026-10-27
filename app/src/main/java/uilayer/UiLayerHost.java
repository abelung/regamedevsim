package uilayer;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.os.Build;
import java.lang.reflect.Array;
import java.util.Vector;
import ikar.android.scene.IkarSceneRunner;
import ikar.android.anim.AnimEaseUtil;
import kui.IkarCanvas;
import kui.IkarBitmap;
import kui.IApplication;
import kui.IkarSurfaceView;

public abstract class UiLayerHost {

    private IkarBitmap[] rotationBitmapBuffers;

    private IkarCanvas[] rotationCanvasBuffers;

    private int[][] rotationBufferSizes;

    private boolean[] rotationBufferReady;

    private boolean orientationAnimInProgress;

    private int rotationFromBufferIndex;

    private int rotationToBufferIndex;

    protected Vector<UiLayer> uiLayers = new Vector<>();

    private UiWidget[] hitTestSortScratch = new UiWidget[0];

    protected int lastOrientationIndex = -1;

    private int[] compositeBoundsScratch = new int[4];

    protected UiLayerHost() {
        IApplication app = IApplication.getInstance();
        int longEdgePx = app.getDisplayWidthPx() > app.getDisplayHeightPx() ? app.getDisplayWidthPx() : app.getDisplayHeightPx();
        this.rotationBitmapBuffers = new IkarBitmap[2];
        this.rotationCanvasBuffers = new IkarCanvas[2];
        this.rotationBufferSizes = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, this.rotationBitmapBuffers.length, 2);
        this.rotationBufferReady = new boolean[2];
        for (int bufferIndex = 0; bufferIndex < this.rotationBitmapBuffers.length; bufferIndex++) {
            this.rotationBitmapBuffers[bufferIndex] = IkarBitmap.createRgb565Unscaled(longEdgePx, longEdgePx);
            this.rotationCanvasBuffers[bufferIndex] = this.rotationBitmapBuffers[bufferIndex].createCanvas();
        }
    }

    private int[] computeCompositeBounds() {
        int[] bounds = this.compositeBoundsScratch;
        if (this.uiLayers.size() == 0) {
            bounds[3] = 0;
            bounds[2] = 0;
            bounds[1] = 0;
            bounds[0] = 0;
            return bounds;
        }
        int minContentY = Integer.MAX_VALUE;
        int maxContentRight = Integer.MIN_VALUE;
        int minContentX = Integer.MAX_VALUE;
        int maxContentBottom = Integer.MIN_VALUE;
        for (int layerIndex = 0; layerIndex < this.uiLayers.size(); layerIndex++) {
            UiLayer uiLayer = this.uiLayers.elementAt(layerIndex);
            if (uiLayer.getContentX() < minContentX) {
                minContentX = uiLayer.getContentX();
            }
            if (uiLayer.getContentY() < minContentY) {
                minContentY = uiLayer.getContentY();
            }
            if (uiLayer.getContentX() + uiLayer.getContentWidth() > maxContentRight) {
                maxContentRight = uiLayer.getContentX() + uiLayer.getContentWidth();
            }
            if (uiLayer.getContentY() + uiLayer.getContentHeight() > maxContentBottom) {
                maxContentBottom = uiLayer.getContentY() + uiLayer.getContentHeight();
            }
        }
        bounds[0] = minContentX;
        bounds[1] = minContentY;
        bounds[2] = maxContentRight - minContentX;
        bounds[3] = maxContentBottom - minContentY;
        return bounds;
    }

    public final Vector<UiLayer> getUiLayers() {
        return this.uiLayers;
    }

    public final void layoutAllLayers(IkarCanvas canvas) {
        for (int poolIndex = 0; poolIndex < WidgetHitStyle.hitStyleObjectPool.size; poolIndex++) {
            WidgetHitStyle.hitStyleObjectPool.getAt(poolIndex).poolInUse = false;
        }
        for (int layerIndex = this.uiLayers.size() - 1; layerIndex >= 0; layerIndex--) {
            this.uiLayers.elementAt(layerIndex).beginLayoutPass(canvas);
        }
    }

    public final void handleOrientationChange(boolean skipOrientationAnimation) {
        int animTotalDurationMs;
        int animStartHeightPx;
        float rotationDeltaDeg;
        int animHalfDurationMs;
        long animStartMs;
        IkarCanvas frameCanvas;
        int animDrawWidthPx;
        int animDrawHeightPx;
        float animRotationDeg;
        int drawBufferIndex;
        IApplication app = IApplication.getInstance();
        IkarSurfaceView surfaceView = IkarSurfaceView.getInstance();
        UiLayerHost uiCoordinator = IkarSurfaceView.getInstance().getUiLayerCoordinator();
        if (app.isOrientationHandlingEnabled()) {
            int prevOrientationIndex = this.lastOrientationIndex;
            if (app.isOrientationUnlocked()) {
                this.lastOrientationIndex = app.getDisplayOrientation();
                if (prevOrientationIndex == -1 || prevOrientationIndex == app.getDisplayOrientation() || uiCoordinator == null || skipOrientationAnimation) {
                    return;
                }
                this.orientationAnimInProgress = true;
                for (int layerIndex = 0; layerIndex < this.uiLayers.size(); layerIndex++) {
                    this.uiLayers.elementAt(layerIndex).onOrientationAnimBegin();
                }
                int displayOrientation = app.getDisplayOrientation();
                if (this.rotationBitmapBuffers != null) {
                    IkarSceneRunner sceneRunner = app.getSceneRunner();
                    if (!(Build.VERSION.SDK_INT >= 11)) {
                        if (this.rotationBitmapBuffers[0] == null) {
                            int longEdgePx = app.getDisplayWidthPx() > app.getDisplayHeightPx() ? app.getDisplayWidthPx() : app.getDisplayHeightPx();
                            this.rotationBitmapBuffers = new IkarBitmap[2];
                            this.rotationCanvasBuffers = new IkarCanvas[2];
                            this.rotationBufferSizes = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, this.rotationBitmapBuffers.length, 2);
                            this.rotationBufferReady = new boolean[2];
                            IkarBitmap.setEnableOomRecovery(false);
                            for (int bufferIndex = 0; bufferIndex < this.rotationBitmapBuffers.length; bufferIndex++) {
                                try {
                                    try {
                                        this.rotationBitmapBuffers[bufferIndex] = IkarBitmap.createRgb565Unscaled(longEdgePx, longEdgePx);
                                        this.rotationCanvasBuffers[bufferIndex] = this.rotationBitmapBuffers[bufferIndex].createCanvas();
                                    } finally {
                                        IkarBitmap.setEnableOomRecovery(true);
                                    }
                                } catch (Throwable th2) {
                                    disposeRotationBuffers();
                                    IkarBitmap.setEnableOomRecovery(true);
                                }
                            }
                        }
                        for (int bufferIndex = 0; bufferIndex < this.rotationBufferSizes.length; bufferIndex++) {
                            int[] bufferSize = this.rotationBufferSizes[bufferIndex];
                            this.rotationBufferSizes[bufferIndex][1] = 0;
                            bufferSize[0] = 0;
                            this.rotationBufferReady[bufferIndex] = false;
                        }
                        int surfaceDisplayWidthPx = IkarSurfaceView.getDisplayWidthPx();
                        int usableHeightPx = surfaceView.getUsableHeightPx();
                        if (prevOrientationIndex % 2 == displayOrientation % 2) {
                            usableHeightPx = IkarSurfaceView.getDisplayWidthPx();
                            surfaceDisplayWidthPx = surfaceView.getUsableHeightPx();
                            IkarCanvas clearFrameCanvas = surfaceView.lockCanvasForDraw();
                            if (clearFrameCanvas != null) {
                                clearFrameCanvas.setDrawColorRgb(0, 0, 0);
                                clearFrameCanvas.fillRect(0.0f, 0.0f, surfaceView.getWidth(), surfaceView.getHeight());
                                surfaceView.finishCanvasDraw();
                            }
                        }
                        this.rotationFromBufferIndex = prevOrientationIndex % 2;
                        this.rotationToBufferIndex = displayOrientation % 2;
                        this.rotationBufferReady[this.rotationFromBufferIndex] = true;
                        IkarBitmap fromRotationBitmap = this.rotationBitmapBuffers[this.rotationFromBufferIndex];
                        IkarCanvas fromBufferCanvas = this.rotationCanvasBuffers[this.rotationFromBufferIndex];
                        int[] fromBufferSize = this.rotationBufferSizes[this.rotationFromBufferIndex];
                        int[] compositeBounds = computeCompositeBounds();
                        fromBufferSize[0] = compositeBounds[2] - compositeBounds[0];
                        fromBufferSize[1] = compositeBounds[3] - compositeBounds[1];
                        IkarCanvas preparedCanvas = surfaceView.prepareCanvas(fromBufferCanvas);
                        if (preparedCanvas != null) {
                            if (sceneRunner != null) {
                                sceneRunner.requestFullLayerRender();
                            }
                            preparedCanvas.setDrawColorRgb(0, 0, 0);
                            preparedCanvas.fillRect(0.0f, 0.0f, fromRotationBitmap.getLogicWidth(), fromRotationBitmap.getLogicHeight());
                            preparedCanvas.setViewportRect(0, 0, fromBufferSize[0], fromBufferSize[1]);
                            drawUiLayers(preparedCanvas);
                            surfaceView.unlockCanvasAndPost(preparedCanvas);
                            preparedCanvas.resetViewport();
                        }
                        int rotationBaseDeg = (prevOrientationIndex * 90) - (displayOrientation * 90);
                        float normalizedRotationDelta = 0 - rotationBaseDeg;
                        if (normalizedRotationDelta < 0.0f) {
                            normalizedRotationDelta += 360.0f;
                        }
                        if (normalizedRotationDelta > 180.0f) {
                            normalizedRotationDelta -= 360.0f;
                        }
                        int initialAnimDurationMs = (((int) Math.abs(normalizedRotationDelta)) * 1300) / 180;
                        if (initialAnimDurationMs > 650) {
                            initialAnimDurationMs = 650;
                        }
                        float runningRotationBaseDeg = rotationBaseDeg;
                        int animStartWidthPx = surfaceDisplayWidthPx;
                        float runningRotationDeltaDeg = normalizedRotationDelta;
                        animStartHeightPx = usableHeightPx;
                        long initialAnimStartMs = System.currentTimeMillis();
                        int initialAnimHalfDurationMs = initialAnimDurationMs / 2;
                        int runningAnimDurationMs = initialAnimDurationMs;
                        while (true) {
                            if (sceneRunner.isExitConfirmPending()) {
                                break;
                            }
                            if (displayOrientation != app.getDisplayOrientation()) {
                                this.lastOrientationIndex = app.getDisplayOrientation();
                                if (displayOrientation % 2 == app.getDisplayOrientation() % 2) {
                                    IkarCanvas clearFrameCanvas = surfaceView.lockCanvasForDraw();
                                    if (clearFrameCanvas == null) {
                                        break;
                                    }
                                    clearFrameCanvas.setDrawColorRgb(0, 0, 0);
                                    clearFrameCanvas.fillRect(0.0f, 0.0f, surfaceView.getWidth(), surfaceView.getHeight());
                                    surfaceView.finishCanvasDraw();
                                }
                                this.rotationToBufferIndex = this.lastOrientationIndex % 2;
                                int adjustedRotationBaseDeg = ((int) runningRotationBaseDeg) - ((this.lastOrientationIndex - displayOrientation) * 90);
                                float adjustedRotationDelta = 0 - adjustedRotationBaseDeg;
                                if (adjustedRotationDelta < 0.0f) {
                                    adjustedRotationDelta += 360.0f;
                                }
                                if (adjustedRotationDelta > 180.0f) {
                                    adjustedRotationDelta -= 360.0f;
                                }
                                int adjustedAnimDurationMs = (((int) Math.abs(adjustedRotationDelta)) * 1300) / 180;
                                if (adjustedAnimDurationMs > 650) {
                                    adjustedAnimDurationMs = 650;
                                }
                                int newDisplayOrientation = this.lastOrientationIndex;
                                updateViewportLayout();
                                displayOrientation = newDisplayOrientation;
                                rotationBaseDeg = adjustedRotationBaseDeg;
                                rotationDeltaDeg = adjustedRotationDelta;
                                animStartWidthPx = usableHeightPx;
                                animStartHeightPx = surfaceDisplayWidthPx;
                                animHalfDurationMs = adjustedAnimDurationMs / 2;
                                animTotalDurationMs = adjustedAnimDurationMs;
                                animStartMs = System.currentTimeMillis();
                            } else {
                                animTotalDurationMs = runningAnimDurationMs;
                                animStartHeightPx = usableHeightPx;
                                rotationDeltaDeg = runningRotationDeltaDeg;
                                animHalfDurationMs = initialAnimHalfDurationMs;
                                animStartMs = initialAnimStartMs;
                            }
                            if (!this.rotationBufferReady[this.rotationToBufferIndex]) {
                                updateViewportLayout();
                                this.rotationBufferReady[this.rotationToBufferIndex] = true;
                                if (this.rotationBufferSizes[this.rotationToBufferIndex][0] <= 0) {
                                    IkarBitmap toRotationBitmap = this.rotationBitmapBuffers[this.rotationToBufferIndex];
                                    IkarCanvas toBufferCanvas = this.rotationCanvasBuffers[this.rotationToBufferIndex];
                                    int[] toBufferSize = this.rotationBufferSizes[this.rotationToBufferIndex];
                                    int[] targetCompositeBounds = computeCompositeBounds();
                                    int targetContentWidth = targetCompositeBounds[2] - targetCompositeBounds[0];
                                    int targetContentHeight = targetCompositeBounds[3] - targetCompositeBounds[1];
                                    IkarCanvas targetPreparedCanvas = surfaceView.prepareCanvas(toBufferCanvas);
                                    if (targetPreparedCanvas != null) {
                                        if (sceneRunner != null) {
                                            sceneRunner.requestFullLayerRender();
                                        }
                                        targetPreparedCanvas.setDrawColorRgb(0, 0, 0);
                                        targetPreparedCanvas.fillRect(0.0f, 0.0f, toRotationBitmap.getLogicWidth(), toRotationBitmap.getLogicHeight());
                                        targetPreparedCanvas.setViewportRect(0, 0, targetContentWidth, targetContentHeight);
                                        drawUiLayers(targetPreparedCanvas);
                                        surfaceView.unlockCanvasAndPost(targetPreparedCanvas);
                                        targetPreparedCanvas.resetViewport();
                                    }
                                    toBufferSize[0] = targetContentWidth;
                                    toBufferSize[1] = targetContentHeight;
                                }
                            }
                            if (app.isShutdownRequested() || (frameCanvas = surfaceView.lockCanvasForDraw()) == null) {
                                break;
                            }
                            try {
                                int elapsedAnimMs = (int) (System.currentTimeMillis() - animStartMs);
                                if (elapsedAnimMs < animHalfDurationMs) {
                                    animDrawWidthPx = AnimEaseUtil.lerpInt(animStartHeightPx, ((surfaceView.getWidth() - animStartHeightPx) / 2) + animStartHeightPx, animHalfDurationMs, elapsedAnimMs, -90);
                                    animDrawHeightPx = AnimEaseUtil.lerpInt(animStartWidthPx, ((surfaceView.getHeight() - animStartWidthPx) / 2) + animStartWidthPx, animHalfDurationMs, elapsedAnimMs, -90);
                                    animRotationDeg = AnimEaseUtil.lerpFloat(rotationBaseDeg, rotationBaseDeg + (rotationDeltaDeg / 2.0f), animHalfDurationMs, elapsedAnimMs, -90.0f);
                                    drawBufferIndex = this.rotationFromBufferIndex;
                                } else {
                                    animDrawWidthPx = AnimEaseUtil.lerpInt(((surfaceView.getWidth() - animStartHeightPx) / 2) + animStartHeightPx, surfaceView.getWidth(), animHalfDurationMs, elapsedAnimMs - animHalfDurationMs, 90);
                                    animDrawHeightPx = AnimEaseUtil.lerpInt(((surfaceView.getHeight() - animStartWidthPx) / 2) + animStartWidthPx, surfaceView.getHeight(), animHalfDurationMs, elapsedAnimMs - animHalfDurationMs, 90);
                                    animRotationDeg = AnimEaseUtil.lerpFloat(rotationBaseDeg + (rotationDeltaDeg / 2.0f), rotationBaseDeg + rotationDeltaDeg, animHalfDurationMs, elapsedAnimMs - animHalfDurationMs, 90.0f);
                                    drawBufferIndex = this.rotationToBufferIndex;
                                    this.rotationFromBufferIndex = this.rotationToBufferIndex;
                                }
                                if (this.rotationBufferSizes[drawBufferIndex][0] <= 0) {
                                    drawBufferIndex = (drawBufferIndex + 1) % 2;
                                }
                                int[] drawBufferSize = this.rotationBufferSizes[drawBufferIndex];
                                IkarBitmap rotationBitmap = this.rotationBitmapBuffers[drawBufferIndex];
                                frameCanvas.setDrawColorRgb(0, 0, 0);
                                frameCanvas.fillRect(0.0f, 0.0f, surfaceView.getWidth(), surfaceView.getHeight());
                                Canvas canvas = (Canvas) frameCanvas.getCanvasHandle();
                                Matrix matrix = new Matrix();
                                matrix.postTranslate((-drawBufferSize[0]) / 2, (-drawBufferSize[1]) / 2);
                                matrix.postScale(animDrawWidthPx / drawBufferSize[0], animDrawHeightPx / drawBufferSize[1]);
                                matrix.postRotate(animRotationDeg);
                                matrix.postTranslate(surfaceView.getWidth() / 2, surfaceView.getHeight() / 2);
                                Paint paint = new Paint();
                                paint.setFilterBitmap(true);
                                canvas.drawBitmap((Bitmap) rotationBitmap.getBitmapHandle(), matrix, paint);
                                if (displayOrientation != app.getDisplayOrientation()) {
                                    if (displayOrientation % 2 == app.getDisplayOrientation() % 2) {
                                        IkarCanvas clearFrameCanvas = surfaceView.lockCanvasForDraw();
                                        if (clearFrameCanvas == null) {
                                            break;
                                        }
                                        clearFrameCanvas.setDrawColorRgb(0, 0, 0);
                                        clearFrameCanvas.fillRect(0.0f, 0.0f, surfaceView.getWidth(), surfaceView.getHeight());
                                        surfaceView.finishCanvasDraw();
                                    }
                                    surfaceView.finishCanvasDraw();
                                    initialAnimStartMs = animStartMs;
                                    initialAnimHalfDurationMs = animHalfDurationMs;
                                    runningAnimDurationMs = animTotalDurationMs;
                                    surfaceDisplayWidthPx = animDrawWidthPx;
                                    runningRotationDeltaDeg = rotationDeltaDeg;
                                    animStartHeightPx = surfaceDisplayWidthPx;
                                    usableHeightPx = animDrawHeightPx;
                                    runningRotationBaseDeg = animRotationDeg;
                                } else {
                                    if (elapsedAnimMs >= animTotalDurationMs) {
                                        surfaceView.finishCanvasDraw();
                                        break;
                                    }
                                    surfaceView.finishCanvasDraw();
                                    initialAnimStartMs = animStartMs;
                                    initialAnimHalfDurationMs = animHalfDurationMs;
                                    runningAnimDurationMs = animTotalDurationMs;
                                    surfaceDisplayWidthPx = animDrawWidthPx;
                                    runningRotationDeltaDeg = rotationDeltaDeg;
                                    usableHeightPx = animDrawHeightPx;
                                    runningRotationBaseDeg = animRotationDeg;
                                }
                            } finally {
                                surfaceView.finishCanvasDraw();
                            }
                        }
                    } else {
                        disposeRotationBuffers();
                    }
                }
                this.orientationAnimInProgress = false;
            }
        }
    }

    public abstract void updateViewportLayout();

    public final void drawAllLayersBackground(IkarCanvas canvas) {
        for (int layerIndex = this.uiLayers.size() - 1; layerIndex >= 0; layerIndex--) {
            this.uiLayers.elementAt(layerIndex).endLayoutPass(canvas);
        }
    }

    public final void clearAllDrawLists() {
        for (int layerIndex = this.uiLayers.size() - 1; layerIndex >= 0; layerIndex--) {
            this.uiLayers.elementAt(layerIndex).clearDrawList();
        }
    }

    public void drawUiLayers(IkarCanvas canvas) {
        for (int layerIndex = 0; layerIndex < this.uiLayers.size(); layerIndex++) {
            this.uiLayers.elementAt(layerIndex).drawLayer(canvas);
        }
    }

    public final void runHitTestPass() {
        for (int layerIndex = 0; layerIndex < this.uiLayers.size(); layerIndex++) {
            this.uiLayers.elementAt(layerIndex).beginTouchBatch();
        }
        int hitTargetCount = 0;
        for (int layerIndex = 0; layerIndex < this.uiLayers.size(); layerIndex++) {
            hitTargetCount += this.uiLayers.elementAt(layerIndex).getDrawComponentCount();
        }
        if (this.hitTestSortScratch.length < hitTargetCount) {
            this.hitTestSortScratch = new UiWidget[hitTargetCount];
        }
        int scratchIndex = 0;
        for (int layerIndex = 0; layerIndex < this.uiLayers.size(); layerIndex++) {
            UiLayer uiLayer = this.uiLayers.elementAt(layerIndex);
            for (int componentIndex = 0; componentIndex < uiLayer.getDrawComponentCount(); componentIndex++) {
                this.hitTestSortScratch[scratchIndex] = uiLayer.getDrawComponentAt(componentIndex);
                scratchIndex++;
            }
        }
        for (int sortPass = 0; sortPass < hitTargetCount - 1; sortPass++) {
            for (int bubbleIndex = hitTargetCount - 1; bubbleIndex > sortPass; bubbleIndex--) {
                if (this.hitTestSortScratch[bubbleIndex - 1].getHitTestSortKey() > this.hitTestSortScratch[bubbleIndex].getHitTestSortKey()) {
                    UiWidget swapWidget = this.hitTestSortScratch[bubbleIndex];
                    this.hitTestSortScratch[bubbleIndex] = this.hitTestSortScratch[bubbleIndex - 1];
                    this.hitTestSortScratch[bubbleIndex - 1] = swapWidget;
                }
            }
        }
        for (int hitIndex = hitTargetCount - 1; hitIndex >= 0; hitIndex--) {
            UiWidget hitWidget = this.hitTestSortScratch[hitIndex];
            if (hitWidget.ownerUiComponent.routeHitTestToComponent(hitWidget)) {
                break;
            }
        }
        for (int layerIndex = this.uiLayers.size() - 1; layerIndex >= 0; layerIndex--) {
            this.uiLayers.elementAt(layerIndex).flushTouchBatch();
        }
    }

    public void drawDebugHitOverlay(IkarCanvas canvas) {
        for (int layerIndex = 0; layerIndex < this.uiLayers.size(); layerIndex++) {
            UiLayer uiLayer = this.uiLayers.elementAt(layerIndex);
            double layoutScale = uiLayer.getLayoutScalePercent() / 100.0d;
            for (int componentIndex = uiLayer.getDrawComponentCount() - 1; componentIndex >= 0; componentIndex--) {
                UiWidget layoutWidget = uiLayer.getDrawComponentAt(componentIndex);
                canvas.setDrawColorRgb(0, 255, 255);
                canvas.setBlendMode(1, 32, 223);
                canvas.fillRect(uiLayer.getContentX() + ((int) (layoutWidget.layoutX * layoutScale)), uiLayer.getContentY() + ((int) (layoutWidget.layoutY * layoutScale)), (int) (layoutWidget.layoutWidth * layoutScale), (int) (layoutWidget.layoutHeight * layoutScale));
                canvas.resetBlendMode();
                canvas.setDrawColorRgb(255, 0, 0);
                canvas.drawRectOutline(uiLayer.getContentX() + ((int) (layoutWidget.layoutX * layoutScale)), uiLayer.getContentY() + ((int) (layoutWidget.layoutY * layoutScale)), ((int) (layoutWidget.layoutWidth * layoutScale)) - 1, ((int) (layoutWidget.layoutHeight * layoutScale)) - 1);
            }
        }
    }

    public final void notifyOrientationIdle() {
        handleOrientationChange(false);
    }

    public final void onPauseAllLayers() {
        for (int layerIndex = this.uiLayers.size() - 1; layerIndex >= 0; layerIndex--) {
            this.uiLayers.elementAt(layerIndex).onLayerPause();
        }
    }

    public final void resetSharedStateAllLayers() {
        for (int layerIndex = this.uiLayers.size() - 1; layerIndex >= 0; layerIndex--) {
            this.uiLayers.elementAt(layerIndex);
            UiLayer.resetSharedLayerStaticState();
        }
    }

    public final void onResumeAllLayers() {
        for (int layerIndex = this.uiLayers.size() - 1; layerIndex >= 0; layerIndex--) {
            this.uiLayers.elementAt(layerIndex).onLayerResume();
        }
    }

    public final void onDestroyAllLayers() {
        for (int layerIndex = this.uiLayers.size() - 1; layerIndex >= 0; layerIndex--) {
            this.uiLayers.elementAt(layerIndex).onLayerDestroy();
        }
    }

    public final void disposeRotationBuffers() {
        if (this.rotationBitmapBuffers == null || this.rotationBitmapBuffers[0] == null) {
            return;
        }
        for (int bufferIndex = this.rotationBitmapBuffers.length - 1; bufferIndex >= 0; bufferIndex--) {
            if (this.rotationCanvasBuffers[bufferIndex] != null) {
                this.rotationCanvasBuffers[bufferIndex].releaseCanvas();
            }
            this.rotationCanvasBuffers[bufferIndex] = null;
            if (this.rotationBitmapBuffers[bufferIndex] != null) {
                this.rotationBitmapBuffers[bufferIndex].dispose();
            }
            this.rotationBitmapBuffers[bufferIndex] = null;
        }
    }
}
