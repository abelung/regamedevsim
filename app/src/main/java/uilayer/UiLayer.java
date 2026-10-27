package uilayer;

import android.os.Build;
import android.view.MotionEvent;
import java.lang.reflect.Array;
import kui.IkarCanvas;
import ikar.android.util.IntBitUtil;
import ikar.android.util.ObjectList;

public abstract class UiLayer {

    private static MotionStateSnapshot sharedMotionStateScratch = new MotionStateSnapshot();

    private int contentWidthPx;

    private int contentHeightPx;

    private int touchYOffsetPx;

    protected int layoutScalePercent;

    public int scrollOffsetX;

    public int scrollOffsetY;

    public boolean needsLayoutPass;

    private boolean pointerDownActive;

    private ObjectList<TouchEvent> frameTouchEventScratch;

    private ObjectList<TouchEvent>[] touchEventPools;

    private int[] touchEventPoolWriteIndex;

    private MotionStateSnapshot[] motionStateRingBuffer;

    private int motionStateRingCount;

    private boolean batchingMotionEvents;

    private boolean multiTouchSupported;

    private int[][] scrollBoundsTable;

    private int accumulatedDragDelta;

    private int[][] dragGridScratch;

    private boolean dragGridDirty;

    private int scrollOriginX;

    private int scrollOriginY;

    private ObjectList<UiWidget> hitTestComponents = new ObjectList<>();

    private ObjectList<UiWidget> sortedDrawComponents = new ObjectList<>();

    private MotionStateSnapshot previousMotionState = new MotionStateSnapshot();

    private MotionStateSnapshot currentMotionState = new MotionStateSnapshot();

    private ObjectList<PointerState> activePointerStates = new ObjectList<>();

    private ObjectList<PointerState> capturedPointerStates = new ObjectList<>();

    private ObjectList<PointerState> recycledPointerStates = new ObjectList<>();

    private ObjectList<TouchEvent> dispatchTouchQueue = new ObjectList<>();

    private static class MotionStateSnapshot {

        private static MotionEventWrapper motionEventWrapper;

        public int motionAction = -1;

        public float primaryX;

        public float primaryY;

        public int pointerCount;

        public int[] pointerIds;

        public float[] pointerXY;

        private class MotionEventWrapper {

            private MotionEvent wrappedMotionEvent;

            private MotionEventWrapper() {
            }

            public final int getPointerCount() {
                return this.wrappedMotionEvent.getPointerCount();
            }

            public final int getPointerIdAt(int pointerIndex) {
                return this.wrappedMotionEvent.getPointerId(pointerIndex);
            }

            public final void setMotionEvent(MotionEvent motionEvent) {
                this.wrappedMotionEvent = motionEvent;
            }

            public final float getXAt(int pointerIndex) {
                try {
                    return this.wrappedMotionEvent.getX(pointerIndex);
                } catch (Exception e) {
                    return 0.0f;
                }
            }

            public final float getYAt(int pointerIndex) {
                try {
                    return this.wrappedMotionEvent.getY(pointerIndex);
                } catch (Exception e) {
                    return 0.0f;
                }
            }
        }

        public final void copyFrom(MotionStateSnapshot sourceSnapshot) {
            this.motionAction = sourceSnapshot.motionAction;
            this.primaryX = sourceSnapshot.primaryX;
            this.primaryY = sourceSnapshot.primaryY;
            this.pointerCount = sourceSnapshot.pointerCount;
            if (this.pointerIds == null || this.pointerIds.length != sourceSnapshot.pointerIds.length) {
                this.pointerIds = new int[sourceSnapshot.pointerIds.length];
            }
            System.arraycopy(sourceSnapshot.pointerIds, 0, this.pointerIds, 0, this.pointerIds.length);
            if (this.pointerXY == null || this.pointerXY.length != sourceSnapshot.pointerXY.length) {
                this.pointerXY = new float[sourceSnapshot.pointerXY.length];
            }
            System.arraycopy(sourceSnapshot.pointerXY, 0, this.pointerXY, 0, this.pointerXY.length);
        }

        public final void ingestFromMotionEvent(UiLayer uiLayer, MotionEvent motionEvent) {
            this.motionAction = motionEvent.getAction();
            this.primaryX = motionEvent.getX();
            this.primaryY = motionEvent.getY() + uiLayer.touchYOffsetPx;
            if (Build.VERSION.SDK_INT < 7) {
                this.pointerCount = 1;
                if (this.pointerIds == null || this.pointerIds.length != this.pointerCount) {
                    this.pointerIds = new int[this.pointerCount];
                    this.pointerXY = new float[this.pointerCount * 2];
                }
                this.pointerIds[0] = 0;
                this.pointerXY[0] = this.primaryX;
                this.pointerXY[1] = this.primaryY;
                return;
            }
            if (motionEventWrapper == null) {
                motionEventWrapper = new MotionEventWrapper();
            }
            motionEventWrapper.setMotionEvent(motionEvent);
            this.pointerCount = motionEventWrapper.getPointerCount();
            if (this.pointerIds == null || this.pointerIds.length != this.pointerCount) {
                this.pointerIds = new int[this.pointerCount];
                this.pointerXY = new float[this.pointerCount * 2];
            }
            for (int pointerIndex = 0; pointerIndex < this.pointerCount; pointerIndex++) {
                this.pointerIds[pointerIndex] = motionEventWrapper.getPointerIdAt(pointerIndex);
                this.pointerXY[(pointerIndex * 2) + 0] = motionEventWrapper.getXAt(pointerIndex);
                this.pointerXY[(pointerIndex * 2) + 1] = motionEventWrapper.getYAt(pointerIndex);
            }
        }

        public final boolean isUninitialized() {
            return this.motionAction == -1;
        }
    }

    private static class PointerState {

        public long pointerId;

        public int componentKindId;

        public int componentCellIndex;

        public float downX;

        public float downY;

        public float lastX;

        public float lastY;

        public UiWidget hitComponent;

        private PointerState() {
        }
    }

    protected UiLayer() {
        this.multiTouchSupported = Build.VERSION.SDK_INT >= 7;
        this.scrollBoundsTable = new int[][]{new int[]{0, 0, -1}, new int[]{0, 0, -1}};
        this.dragGridScratch = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 2, 2);
        this.dragGridDirty = false;
        this.layoutScalePercent = 100;
        this.motionStateRingBuffer = new MotionStateSnapshot[0];
        this.motionStateRingCount = 0;
        this.batchingMotionEvents = false;
        this.touchEventPools = new ObjectList[]{new ObjectList<>(), new ObjectList<>()};
        this.touchEventPoolWriteIndex = new int[2];
        this.touchYOffsetPx = -18;
    }

    private static int findPointerStateIndex(ObjectList<PointerState> pointerStates, long packedKindAndCell) {
        int scanIndex = 0;
        while (true) {
            int stateIndex = scanIndex;
            if (stateIndex >= pointerStates.size) {
                return -1;
            }
            if (pointerStates.getAt(stateIndex).pointerId == packedKindAndCell) {
                return stateIndex;
            }
            scanIndex = stateIndex + 1;
        }
    }

    private PointerState acquirePointerState(long packedKindAndCell, float downX, float downY, UiWidget hitComponent) {
        PointerState recycledState;
        int scanIndex = 0;
        while (true) {
            if (scanIndex >= this.recycledPointerStates.size) {
                recycledState = null;
                break;
            }
            recycledState = this.recycledPointerStates.getAt(scanIndex);
            if (!this.activePointerStates.contains(recycledState) && !this.capturedPointerStates.contains(recycledState)) {
                break;
            }
            scanIndex++;
        }
        if (recycledState == null) {
            ObjectList<PointerState> pointerPool = this.recycledPointerStates;
            recycledState = new PointerState();
            pointerPool.add(recycledState);
        }
        int[] int32Pair = IntBitUtil.splitLongToInt32Pair(packedKindAndCell);
        recycledState.pointerId = packedKindAndCell;
        recycledState.downX = downX;
        recycledState.downY = downY;
        recycledState.componentKindId = int32Pair[0];
        recycledState.componentCellIndex = int32Pair[1];
        recycledState.lastX = downX;
        recycledState.lastY = downY;
        recycledState.hitComponent = hitComponent;
        return recycledState;
    }

    private TouchEvent borrowPooledTouchEvent(int touchEventType, UiWidget hitComponent) {
        char poolIndex = (touchEventType == 12 || touchEventType == 11) ? (char) 1 : (char) 0;
        if (this.touchEventPoolWriteIndex[poolIndex] >= this.touchEventPools[poolIndex].size) {
            this.touchEventPools[poolIndex].add(new TouchEvent());
        }
        TouchEvent touchEvent = this.touchEventPools[poolIndex].getAt(this.touchEventPoolWriteIndex[poolIndex]);
        int[] poolWriteIndex = this.touchEventPoolWriteIndex;
        poolWriteIndex[poolIndex] = poolWriteIndex[poolIndex] + 1;
        if (poolIndex == 1 && touchEvent.gridStateA == null) {
            touchEvent.gridStateA = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 2, 2);
            touchEvent.gridStateB = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 2, 2);
        }
        touchEvent.reset();
        touchEvent.touchEventType = touchEventType;
        touchEvent.touchHitComponent = hitComponent;
        return touchEvent;
    }

    private synchronized void ingestMotionState(MotionStateSnapshot motionSnapshot) {
        int previousPinchSpanPx;
        int currentPinchSpanPx;
        synchronized (this) {
            if (this.batchingMotionEvents) {
                if (this.motionStateRingCount >= this.motionStateRingBuffer.length) {
                    MotionStateSnapshot[] expandedRing = new MotionStateSnapshot[this.motionStateRingBuffer.length + 1];
                    System.arraycopy(this.motionStateRingBuffer, 0, expandedRing, 0, this.motionStateRingBuffer.length);
                    expandedRing[expandedRing.length - 1] = new MotionStateSnapshot();
                    this.motionStateRingBuffer = expandedRing;
                }
                this.motionStateRingBuffer[this.motionStateRingCount].copyFrom(motionSnapshot);
                this.motionStateRingCount++;
            } else {
                if (this.previousMotionState.isUninitialized()) {
                    this.previousMotionState.copyFrom(motionSnapshot);
                }
                this.currentMotionState.copyFrom(motionSnapshot);
                if (this.multiTouchSupported) {
                    int motionAction = motionSnapshot.motionAction;
                    if (motionAction == 3 || motionAction == 4) {
                        int[] primaryScrollBound = this.scrollBoundsTable[0];
                        this.scrollBoundsTable[1][2] = -1;
                        primaryScrollBound[2] = -1;
                        this.accumulatedDragDelta = 0;
                    } else {
                        if (this.scrollBoundsTable[0][2] == -1 || this.scrollBoundsTable[1][2] == -1) {
                            previousPinchSpanPx = -1;
                        } else {
                            int pinchDeltaX = this.scrollBoundsTable[1][0] - this.scrollBoundsTable[0][0];
                            int pinchDeltaY = this.scrollBoundsTable[1][1] - this.scrollBoundsTable[0][1];
                            previousPinchSpanPx = (int) Math.sqrt((pinchDeltaX * pinchDeltaX) + (pinchDeltaY * pinchDeltaY));
                        }
                        int[] primaryScrollBound2 = this.scrollBoundsTable[0];
                        this.scrollBoundsTable[1][2] = -1;
                        primaryScrollBound2[2] = -1;
                        int pointerCount = motionSnapshot.pointerCount;
                        for (int pointerIndex = 0; pointerIndex < pointerCount; pointerIndex++) {
                            int pointerId = motionSnapshot.pointerIds[pointerIndex];
                            if (pointerId < 2 && ((pointerId != 0 || (motionAction & 6) != 6) && (pointerId != 1 || (motionAction & 262) != 262))) {
                                this.scrollBoundsTable[pointerIndex][0] = (int) motionSnapshot.pointerXY[(pointerIndex * 2) + 0];
                                this.scrollBoundsTable[pointerIndex][1] = ((int) motionSnapshot.pointerXY[(pointerIndex * 2) + 1]) + this.touchYOffsetPx;
                                this.scrollBoundsTable[pointerIndex][2] = pointerId;
                            }
                        }
                        if (this.scrollBoundsTable[0][2] == -1 || this.scrollBoundsTable[1][2] == -1) {
                            currentPinchSpanPx = -1;
                        } else {
                            int pinchDeltaX2 = this.scrollBoundsTable[1][0] - this.scrollBoundsTable[0][0];
                            int pinchDeltaY2 = this.scrollBoundsTable[1][1] - this.scrollBoundsTable[0][1];
                            currentPinchSpanPx = (int) Math.sqrt((pinchDeltaX2 * pinchDeltaX2) + (pinchDeltaY2 * pinchDeltaY2));
                        }
                        if (previousPinchSpanPx == -1 && currentPinchSpanPx != -1) {
                            this.dragGridScratch[0][0] = this.scrollBoundsTable[0][0];
                            this.dragGridScratch[0][1] = this.scrollBoundsTable[0][1];
                            this.dragGridScratch[1][0] = this.scrollBoundsTable[1][0];
                            this.dragGridScratch[1][1] = this.scrollBoundsTable[1][1];
                            this.dragGridDirty = true;
                        }
                        if (previousPinchSpanPx == -1 || currentPinchSpanPx == -1) {
                            this.accumulatedDragDelta = 0;
                        } else {
                            this.accumulatedDragDelta = (currentPinchSpanPx - previousPinchSpanPx) + this.accumulatedDragDelta;
                        }
                    }
                }
            }
        }
    }

    private static boolean hitTestPointInWidgetBounds(int x, int y, int layoutX, int layoutY, int layoutWidth, int layoutHeight) {
        return layoutX <= x && x < layoutX + layoutWidth && layoutY <= y && y < layoutY + layoutHeight;
    }

    private static boolean hasPointerStateForKind(ObjectList<PointerState> pointerStates, int componentKindId) {
        int scanIndex = 0;
        while (true) {
            if (scanIndex >= pointerStates.size) {
                scanIndex = -1;
                break;
            }
            if (pointerStates.getAt(scanIndex).componentKindId == componentKindId) {
                break;
            }
            scanIndex++;
        }
        return scanIndex != -1;
    }

    private static boolean containsPointerStateForComponent(ObjectList<PointerState> pointerStates, long packedKindAndCell) {
        return findPointerStateIndex(pointerStates, packedKindAndCell) != -1;
    }

    public static void resetSharedLayerStaticState() {
    }

    public final UiWidget getDrawComponentAt(int drawIndex) {
        return this.sortedDrawComponents.getAt(drawIndex);
    }

    public final UiWidget addLayoutComponent(int componentKindId, int layoutX, int layoutY, int layoutWidth, int layoutHeight, int componentCellIndex, WidgetHitStyle hitStyle) {
        UiWidget recycledWidget;
        if (!this.needsLayoutPass) {
            return null;
        }
        int scanIndex = 0;
        while (true) {
            int widgetIndex = scanIndex;
            if (widgetIndex >= this.hitTestComponents.size) {
                recycledWidget = null;
                break;
            }
            if (!this.hitTestComponents.getAt(widgetIndex).inHitTestList) {
                recycledWidget = this.hitTestComponents.getAt(widgetIndex);
                recycledWidget.reset();
                break;
            }
            scanIndex = widgetIndex + 1;
        }
        if (recycledWidget == null) {
            ObjectList<UiWidget> widgetPool = this.hitTestComponents;
            recycledWidget = new UiWidget();
            widgetPool.add(recycledWidget);
        }
        recycledWidget.ownerUiComponent = this;
        recycledWidget.componentKindId = componentKindId;
        recycledWidget.layoutX = layoutX;
        recycledWidget.layoutY = layoutY;
        recycledWidget.layoutWidth = layoutWidth;
        recycledWidget.layoutHeight = layoutHeight;
        recycledWidget.componentCellIndex = componentCellIndex;
        recycledWidget.hitStyle = hitStyle;
        recycledWidget.inHitTestList = true;
        this.sortedDrawComponents.add(recycledWidget);
        return recycledWidget;
    }

    protected final TouchEvent findTouchEvent(long packedKindAndCell, int touchEventTypeId) {
        int queueIndex = 0;
        while (true) {
            int scanIndex = queueIndex;
            if (scanIndex >= this.dispatchTouchQueue.size) {
                return null;
            }
            TouchEvent touchEvent = this.dispatchTouchQueue.getAt(scanIndex);
            if (touchEvent.touchHitComponent.packKindAndCellIndex() == packedKindAndCell && (touchEventTypeId == -1 || touchEvent.touchEventType == touchEventTypeId)) {
                return touchEvent;
            }
            queueIndex = scanIndex + 1;
        }
    }

    public final void clearDrawList() {
        this.sortedDrawComponents.size = 0;
    }

    public synchronized void ingestMotionEvent(MotionEvent motionEvent) {
        sharedMotionStateScratch.ingestFromMotionEvent(this, motionEvent);
        ingestMotionState(sharedMotionStateScratch);
    }

    protected abstract void dispatchTouchEvent(TouchEvent touchEvent);

    public void beginLayoutPass(IkarCanvas canvas) {
        for (int widgetIndex = 0; widgetIndex < this.hitTestComponents.size; widgetIndex++) {
            this.hitTestComponents.getAt(widgetIndex).inHitTestList = false;
        }
        for (int drawIndex = 0; drawIndex < this.sortedDrawComponents.size; drawIndex++) {
            UiWidget drawWidget = this.sortedDrawComponents.getAt(drawIndex);
            drawWidget.inHitTestList = true;
            if (drawWidget.hitStyle != null) {
                drawWidget.hitStyle.poolInUse = true;
            }
        }
        for (int activeIndex = 0; activeIndex < this.activePointerStates.size; activeIndex++) {
            UiWidget activeWidget = this.activePointerStates.getAt(activeIndex).hitComponent;
            if (activeWidget != null) {
                activeWidget.inHitTestList = true;
                if (activeWidget.hitStyle != null) {
                    activeWidget.hitStyle.poolInUse = true;
                }
            }
        }
        for (int capturedIndex = 0; capturedIndex < this.capturedPointerStates.size; capturedIndex++) {
            UiWidget capturedWidget = this.capturedPointerStates.getAt(capturedIndex).hitComponent;
            if (capturedWidget != null) {
                capturedWidget.inHitTestList = true;
                if (capturedWidget.hitStyle != null) {
                    capturedWidget.hitStyle.poolInUse = true;
                }
            }
        }
        this.needsLayoutPass = true;
    }

    public final boolean isComponentCaptured(int componentKindId, int componentCellIndex) {
        return containsPointerStateForComponent(this.capturedPointerStates, IntBitUtil.packInt32PairToLong(componentKindId, componentCellIndex));
    }

    protected final boolean routeHitTestToComponent(UiWidget hitWidget) {
        int gridStepX;
        int gridStepY;
        if (this.currentMotionState.isUninitialized()) {
            return false;
        }
        double scaleFactor = this.layoutScalePercent / 100.0f;
        int touchX = (int) ((this.currentMotionState.primaryX - this.scrollOriginX) / scaleFactor);
        int touchY = (int) ((this.currentMotionState.primaryY - this.scrollOriginY) / scaleFactor);
        int prevTouchX = (int) ((this.previousMotionState.primaryX - this.scrollOriginX) / scaleFactor);
        int prevTouchY = (int) ((this.previousMotionState.primaryY - this.scrollOriginY) / scaleFactor);
        int motionAction = this.currentMotionState.motionAction;
        WidgetHitStyle hitStyle = hitWidget.hitStyle;
        if (!hitTestPointInWidgetBounds(touchX, touchY, hitWidget.layoutX, hitWidget.layoutY, hitWidget.layoutWidth, hitWidget.layoutHeight)) {
            return false;
        }
        boolean wasInsideOnPreviousFrame = hitTestPointInWidgetBounds(prevTouchX, prevTouchY, hitWidget.layoutX, hitWidget.layoutY, hitWidget.layoutWidth, hitWidget.layoutHeight);
        boolean isCaptured = containsPointerStateForComponent(this.capturedPointerStates, hitWidget.packKindAndCellIndex());
        int activePointerIndex = findPointerStateIndex(this.activePointerStates, hitWidget.packKindAndCellIndex());
        int scratchInsertIndex = this.frameTouchEventScratch.size;
        switch (motionAction) {
            case 0:
                if (!isCaptured) {
                    this.frameTouchEventScratch.add(borrowPooledTouchEvent(2, hitWidget));
                    if (activePointerIndex == -1) {
                        this.frameTouchEventScratch.add(borrowPooledTouchEvent(0, hitWidget));
                        this.activePointerStates.add(acquirePointerState(hitWidget.packKindAndCellIndex(), touchX, touchY, hitWidget));
                        break;
                    }
                }
                break;
            case 1:
            case 3:
                if (!isCaptured) {
                    if (!wasInsideOnPreviousFrame || this.previousMotionState.motionAction != 0) {
                        this.frameTouchEventScratch.add(borrowPooledTouchEvent(2, hitWidget));
                        this.frameTouchEventScratch.add(borrowPooledTouchEvent(1, hitWidget));
                        this.frameTouchEventScratch.add(borrowPooledTouchEvent(3, hitWidget));
                        break;
                    } else {
                        this.frameTouchEventScratch.add(borrowPooledTouchEvent(0, hitWidget));
                        this.frameTouchEventScratch.add(borrowPooledTouchEvent(5, hitWidget));
                        this.frameTouchEventScratch.add(borrowPooledTouchEvent(1, hitWidget));
                        this.frameTouchEventScratch.add(borrowPooledTouchEvent(3, hitWidget));
                        this.frameTouchEventScratch.add(borrowPooledTouchEvent(6, hitWidget));
                        break;
                    }
                } else {
                    if (activePointerIndex != -1) {
                        this.frameTouchEventScratch.add(borrowPooledTouchEvent(5, hitWidget));
                    }
                    this.frameTouchEventScratch.add(borrowPooledTouchEvent(1, hitWidget));
                    break;
                }
            case 2:
                if (!isCaptured) {
                    this.frameTouchEventScratch.add(borrowPooledTouchEvent(2, hitWidget));
                    if (wasInsideOnPreviousFrame && this.previousMotionState.motionAction == 0) {
                        this.frameTouchEventScratch.add(borrowPooledTouchEvent(0, hitWidget));
                        TouchEvent dragStartEvent = borrowPooledTouchEvent(7, hitWidget);
                        dragStartEvent.localY = touchX - prevTouchX;
                        dragStartEvent.gridCellX = touchY - prevTouchY;
                        this.frameTouchEventScratch.add(dragStartEvent);
                        if (activePointerIndex != -1) {
                            this.activePointerStates.removeAt(activePointerIndex);
                        }
                        this.activePointerStates.add(acquirePointerState(hitWidget.packKindAndCellIndex(), touchX, touchY, hitWidget));
                        break;
                    }
                } else if (activePointerIndex == -1) {
                    this.frameTouchEventScratch.add(borrowPooledTouchEvent(4, hitWidget));
                    break;
                } else {
                    PointerState pointerState = this.activePointerStates.getAt(activePointerIndex);
                    if (hitStyle != null && (hitStyle.gridColumnCount > 0 || hitStyle.gridRowCount > 0)) {
                        float deltaX = touchX - pointerState.lastX;
                        float deltaY = touchY - pointerState.lastY;
                        gridStepX = hitStyle.gridColumnCount > 0 ? (int) (deltaX / hitStyle.gridColumnCount) : 0;
                        if (hitStyle.gridRowCount > 0) {
                            gridStepY = (int) (deltaY / hitStyle.gridRowCount);
                            if (gridStepX != 0 && gridStepY == 0) {
                                if (hitStyle.gridLayoutParams != null) {
                                    TouchEvent gridScrollEvent = borrowPooledTouchEvent(9, hitWidget);
                                    if (hitStyle.gridLayoutParams[WidgetHitStyle.GRID_LAYOUT_COLUMN_COUNT] > 1) {
                                        gridScrollEvent.localY = (touchX - hitStyle.gridLayoutParams[WidgetHitStyle.GRID_LAYOUT_ORIGIN_X]) / (hitStyle.gridLayoutParams[WidgetHitStyle.GRID_LAYOUT_WIDTH] / hitStyle.gridLayoutParams[WidgetHitStyle.GRID_LAYOUT_COLUMN_COUNT]);
                                    }
                                    if (hitStyle.gridLayoutParams[WidgetHitStyle.GRID_LAYOUT_ROW_COUNT] > 1) {
                                        gridScrollEvent.gridCellX = (touchY - hitStyle.gridLayoutParams[WidgetHitStyle.GRID_LAYOUT_ORIGIN_Y]) / (hitStyle.gridLayoutParams[WidgetHitStyle.GRID_LAYOUT_HEIGHT] / hitStyle.gridLayoutParams[WidgetHitStyle.GRID_LAYOUT_ROW_COUNT]);
                                    }
                                    if (WidgetHitStyle.GRID_LAYOUT_CLAMP_SPAN < hitStyle.gridLayoutParams.length) {
                                        int gridClampOrigin = hitStyle.gridLayoutParams[WidgetHitStyle.GRID_LAYOUT_CLAMP_ORIGIN];
                                        int gridClampSpan = hitStyle.gridLayoutParams[WidgetHitStyle.GRID_LAYOUT_CLAMP_SPAN];
                                        if (gridClampOrigin < gridScrollEvent.localY && gridScrollEvent.localY < gridClampOrigin + gridClampSpan) {
                                            gridScrollEvent.localY = gridClampOrigin;
                                        } else if (gridClampOrigin + gridClampSpan <= gridScrollEvent.localY) {
                                            gridScrollEvent.localY -= gridClampSpan - 1;
                                        }
                                        if (gridClampOrigin < gridScrollEvent.gridCellX && gridScrollEvent.gridCellX < gridClampOrigin + gridClampSpan) {
                                            gridScrollEvent.gridCellX = gridClampOrigin;
                                        } else if (gridClampOrigin + gridClampSpan <= gridScrollEvent.gridCellX) {
                                            gridScrollEvent.gridCellX -= gridClampSpan - 1;
                                        }
                                    }
                                    if (gridScrollEvent.localY >= hitStyle.gridLayoutParams[WidgetHitStyle.GRID_LAYOUT_COLUMN_COUNT]) {
                                        gridScrollEvent.localY = hitStyle.gridLayoutParams[WidgetHitStyle.GRID_LAYOUT_COLUMN_COUNT] - 1;
                                    }
                                    if (gridScrollEvent.localY < 0) {
                                        gridScrollEvent.localY = 0;
                                    }
                                    if (gridScrollEvent.gridCellX >= hitStyle.gridLayoutParams[WidgetHitStyle.GRID_LAYOUT_ROW_COUNT]) {
                                        gridScrollEvent.gridCellX = hitStyle.gridLayoutParams[WidgetHitStyle.GRID_LAYOUT_ROW_COUNT] - 1;
                                    }
                                    if (gridScrollEvent.gridCellX < 0) {
                                        gridScrollEvent.gridCellX = 0;
                                    }
                                    this.frameTouchEventScratch.add(gridScrollEvent);
                                    break;
                                } else {
                                    TouchEvent dragMoveEvent = borrowPooledTouchEvent(7, hitWidget);
                                    dragMoveEvent.localY = (int) (touchX - pointerState.downX);
                                    dragMoveEvent.gridCellX = (int) (touchY - pointerState.downY);
                                    this.frameTouchEventScratch.add(dragMoveEvent);
                                    break;
                                }
                            } else {
                                TouchEvent gridStepEvent = borrowPooledTouchEvent(8, hitWidget);
                                gridStepEvent.localY = gridStepX;
                                gridStepEvent.gridCellX = gridStepY;
                                this.frameTouchEventScratch.add(gridStepEvent);
                                pointerState.lastX += hitStyle.gridColumnCount * gridStepX;
                                pointerState.lastY += hitStyle.gridRowCount * gridStepY;
                                break;
                            }
                        }
                    }
                    gridStepX = hitStyle != null && hitStyle.gridColumnCount > 0 ? (int) ((touchX - pointerState.lastX) / hitStyle.gridColumnCount) : 0;
                    gridStepY = 0;
                    if (gridStepX != 0) {
                    }
                    TouchEvent gridNudgeEvent = borrowPooledTouchEvent(8, hitWidget);
                    gridNudgeEvent.localY = gridStepX;
                    gridNudgeEvent.gridCellX = gridStepY;
                    this.frameTouchEventScratch.add(gridNudgeEvent);
                    if (hitStyle != null) {
                        pointerState.lastX += hitStyle.gridColumnCount * gridStepX;
                        pointerState.lastY += hitStyle.gridRowCount * gridStepY;
                    }
                }
                break;
        }
        if (this.multiTouchSupported && this.accumulatedDragDelta / scaleFactor != 0.0d) {
            int[][] pinchGrid = this.dragGridScratch;
            if (hitTestPointInWidgetBounds((int) ((pinchGrid[0][0] - this.scrollOriginX) / scaleFactor), (int) ((pinchGrid[0][1] - this.scrollOriginY) / scaleFactor), hitWidget.layoutX, hitWidget.layoutY, hitWidget.layoutWidth, hitWidget.layoutHeight) && hitTestPointInWidgetBounds((int) ((pinchGrid[1][0] - this.scrollOriginX) / scaleFactor), (int) ((pinchGrid[1][1] - this.scrollOriginY) / scaleFactor), hitWidget.layoutX, hitWidget.layoutY, hitWidget.layoutWidth, hitWidget.layoutHeight)) {
                int insertIndex = scratchInsertIndex;
                while (insertIndex < this.frameTouchEventScratch.size && this.frameTouchEventScratch.getAt(insertIndex).isActivePhase()) {
                    insertIndex++;
                }
                if (this.dragGridDirty) {
                    TouchEvent pinchBeginEvent = borrowPooledTouchEvent(11, hitWidget);
                    pinchBeginEvent.dragDeltaPixels = 0;
                    System.arraycopy(this.dragGridScratch[0], 0, pinchBeginEvent.gridStateA[0], 0, 2);
                    System.arraycopy(this.dragGridScratch[1], 0, pinchBeginEvent.gridStateA[1], 0, 2);
                    System.arraycopy(this.scrollBoundsTable[0], 0, pinchBeginEvent.gridStateA[0], 0, 2);
                    System.arraycopy(this.scrollBoundsTable[1], 0, pinchBeginEvent.gridStateA[1], 0, 2);
                    this.frameTouchEventScratch.insertAt(pinchBeginEvent, insertIndex);
                    insertIndex++;
                }
                TouchEvent pinchMoveEvent = borrowPooledTouchEvent(12, hitWidget);
                pinchMoveEvent.dragDeltaPixels = (int) (this.accumulatedDragDelta / scaleFactor);
                System.arraycopy(this.dragGridScratch[0], 0, pinchMoveEvent.gridStateA[0], 0, 2);
                System.arraycopy(this.dragGridScratch[1], 0, pinchMoveEvent.gridStateA[1], 0, 2);
                System.arraycopy(this.scrollBoundsTable[0], 0, pinchMoveEvent.gridStateB[0], 0, 2);
                System.arraycopy(this.scrollBoundsTable[1], 0, pinchMoveEvent.gridStateB[1], 0, 2);
                this.frameTouchEventScratch.insertAt(pinchMoveEvent, insertIndex);
                this.accumulatedDragDelta = 0;
            }
        }
        return !hitWidget.hasHitStyleFlag(1);
    }

    protected final void beginTouchBatch() {
        this.batchingMotionEvents = true;
        double scaleFactor = this.layoutScalePercent / 100.0f;
        this.dispatchTouchQueue.size = 0;
        for (int poolIndex = 0; poolIndex < this.touchEventPoolWriteIndex.length; poolIndex++) {
            this.touchEventPoolWriteIndex[poolIndex] = 0;
        }
        for (int pointerListKind = 0; pointerListKind < 2; pointerListKind++) {
            ObjectList<PointerState> pointerStateList = pointerListKind == 0 ? this.activePointerStates : this.capturedPointerStates;
            for (int pointerIndex = pointerStateList.size - 1; pointerIndex >= 0; pointerIndex--) {
                boolean emitCancelForOrphan = true;
                for (int drawIndex = 0; drawIndex < this.sortedDrawComponents.size; drawIndex++) {
                    if (containsPointerStateForComponent(pointerStateList, this.sortedDrawComponents.getAt(drawIndex).packKindAndCellIndex())) {
                        emitCancelForOrphan = false;
                        break;
                    }
                }
                if (emitCancelForOrphan) {
                    this.dispatchTouchQueue.add(borrowPooledTouchEvent(10, pointerStateList.getAt(pointerIndex).hitComponent));
                    pointerStateList.removeAt(pointerIndex);
                }
            }
        }
        for (int sortPass = 0; sortPass < this.sortedDrawComponents.size - 1; sortPass++) {
            for (int bubbleIndex = this.sortedDrawComponents.size - 1; bubbleIndex > sortPass; bubbleIndex--) {
                UiWidget leftWidget = this.sortedDrawComponents.getAt(bubbleIndex - 1);
                UiWidget rightWidget = this.sortedDrawComponents.getAt(bubbleIndex);
                if (leftWidget.getHitTestSortKey() > rightWidget.getHitTestSortKey()) {
                    this.sortedDrawComponents.setAt(bubbleIndex, leftWidget);
                    this.sortedDrawComponents.setAt(bubbleIndex - 1, rightWidget);
                }
            }
        }
        if (!this.currentMotionState.isUninitialized()) {
            this.scrollOffsetX = (int) ((this.currentMotionState.primaryX - this.scrollOriginX) / scaleFactor);
            this.scrollOffsetY = (int) ((this.currentMotionState.primaryY - this.scrollOriginY) / scaleFactor);
        }
        if (this.frameTouchEventScratch == null) {
            this.frameTouchEventScratch = new ObjectList<>();
        }
        this.frameTouchEventScratch.size = 0;
    }

    public void endLayoutPass(IkarCanvas canvas) {
        this.needsLayoutPass = false;
    }

    public final boolean isKindCaptured(int componentKindId) {
        return hasPointerStateForKind(this.capturedPointerStates, componentKindId);
    }

    public final boolean isComponentActive(int componentKindId, int componentCellIndex) {
        return containsPointerStateForComponent(this.activePointerStates, IntBitUtil.packInt32PairToLong(componentKindId, componentCellIndex));
    }

    protected void flushTouchBatch() {
        int hoverInsertIndex;
        boolean removeUncapturedActive;
        boolean hasActiveTouchOnWidget;
        double scaleFactor = this.layoutScalePercent / 100.0f;
        int dispatchQueueBaseSize = this.dispatchTouchQueue.size;
        if (!this.currentMotionState.isUninitialized()) {
            int touchX = (int) ((this.currentMotionState.primaryX - this.scrollOriginX) / scaleFactor);
            int touchY = (int) ((this.currentMotionState.primaryY - this.scrollOriginY) / scaleFactor);
            for (int capturedIndex = this.capturedPointerStates.size - 1; capturedIndex >= 0; capturedIndex--) {
                PointerState capturedPointer = this.capturedPointerStates.getAt(capturedIndex);
                int scratchScanIndex = 0;
                int releaseInsertIndex = this.frameTouchEventScratch.size;
                while (true) {
                    int eventIndex = scratchScanIndex;
                    if (eventIndex >= this.frameTouchEventScratch.size) {
                        break;
                    }
                    TouchEvent touchEvent = this.frameTouchEventScratch.getAt(eventIndex);
                    if (touchEvent.touchHitComponent.packKindAndCellIndex() == capturedPointer.pointerId) {
                        releaseInsertIndex = touchEvent.isActivePhase() ? -1 : eventIndex + 1;
                    }
                    scratchScanIndex = eventIndex + 1;
                }
                if (releaseInsertIndex != -1) {
                    int capturedKindId = capturedPointer.componentKindId;
                    int capturedCellIndex = capturedPointer.componentCellIndex;
                    int widgetScanIndex = 0;
                    UiWidget releaseWidget;
                    while (true) {
                        int widgetIndex = widgetScanIndex;
                        if (widgetIndex >= this.sortedDrawComponents.size) {
                            releaseWidget = null;
                            break;
                        }
                        releaseWidget = this.sortedDrawComponents.getAt(widgetIndex);
                        if (releaseWidget.componentKindId == capturedKindId && releaseWidget.componentCellIndex == capturedCellIndex) {
                            break;
                        } else {
                            widgetScanIndex = widgetIndex + 1;
                        }
                    }
                    if (releaseWidget != null) {
                        this.frameTouchEventScratch.insertAt(borrowPooledTouchEvent(3, releaseWidget), releaseInsertIndex);
                        if (containsPointerStateForComponent(this.activePointerStates, releaseWidget.packKindAndCellIndex())) {
                            this.frameTouchEventScratch.insertAt(borrowPooledTouchEvent(6, releaseWidget), releaseInsertIndex + 1);
                        }
                    }
                }
            }
            this.capturedPointerStates.size = 0;
            int drawScanIndex = 0;
            while (true) {
                int drawIndex = drawScanIndex;
                if (drawIndex >= this.sortedDrawComponents.size) {
                    break;
                }
                UiWidget drawWidget = this.sortedDrawComponents.getAt(drawIndex);
                int scratchIndex = this.frameTouchEventScratch.size - 1;
                while (true) {
                    if (scratchIndex < 0) {
                        hasActiveTouchOnWidget = false;
                        break;
                    }
                    TouchEvent touchEvent2 = this.frameTouchEventScratch.getAt(scratchIndex);
                    if (touchEvent2.touchHitComponent == drawWidget && touchEvent2.isActivePhase()) {
                        hasActiveTouchOnWidget = true;
                        break;
                    }
                    scratchIndex--;
                }
                if (hasActiveTouchOnWidget) {
                    this.capturedPointerStates.add(acquirePointerState(drawWidget.packKindAndCellIndex(), touchX, touchY, drawWidget));
                }
                drawScanIndex = drawIndex + 1;
            }
            for (int activeIndex = this.activePointerStates.size - 1; activeIndex >= 0; activeIndex--) {
                PointerState activePointer = this.activePointerStates.getAt(activeIndex);
                int capturedScanIndex = 0;
                while (true) {
                    int capturedIndex = capturedScanIndex;
                    if (capturedIndex >= this.capturedPointerStates.size) {
                        removeUncapturedActive = true;
                        break;
                    }
                    if (activePointer.pointerId == this.capturedPointerStates.getAt(capturedIndex).pointerId) {
                        removeUncapturedActive = false;
                        break;
                    }
                    capturedScanIndex = capturedIndex + 1;
                }
                if (removeUncapturedActive) {
                    this.activePointerStates.removeAt(activeIndex);
                }
            }
            this.dragGridDirty = false;
            for (int scratchIndex = 0; scratchIndex < this.frameTouchEventScratch.size; scratchIndex++) {
                this.dispatchTouchQueue.add(this.frameTouchEventScratch.getAt(scratchIndex));
            }
            this.pointerDownActive = this.currentMotionState.motionAction == 0 || this.currentMotionState.motionAction == 2;
            if (!this.pointerDownActive) {
                this.capturedPointerStates.size = 0;
                this.activePointerStates.size = 0;
            }
        }
        int capturedHoverIndex = 0;
        while (true) {
            int hoverIndex = capturedHoverIndex;
            if (hoverIndex >= this.capturedPointerStates.size) {
                break;
            }
            PointerState hoverPointer = this.capturedPointerStates.getAt(hoverIndex);
            int queueScanIndex = dispatchQueueBaseSize;
            while (true) {
                if (queueScanIndex >= this.dispatchTouchQueue.size) {
                    hoverInsertIndex = -1;
                    break;
                } else {
                    if (this.dispatchTouchQueue.getAt(queueScanIndex).isActivePhase()) {
                        hoverInsertIndex = queueScanIndex + 1;
                        break;
                    }
                    queueScanIndex++;
                }
            }
            if (hoverInsertIndex == -1) {
                hoverInsertIndex = this.dispatchTouchQueue.size;
            }
            this.dispatchTouchQueue.insertAt(borrowPooledTouchEvent(13, hoverPointer.hitComponent), hoverInsertIndex);
            capturedHoverIndex = hoverIndex + 1;
        }
        if (!this.currentMotionState.isUninitialized()) {
            int touchX = (int) ((this.currentMotionState.primaryX - this.scrollOriginX) / scaleFactor);
            int touchY = (int) ((this.currentMotionState.primaryY - this.scrollOriginY) / scaleFactor);
            int queueIndex = 0;
            while (true) {
                int dispatchIndex = queueIndex;
                if (dispatchIndex >= this.dispatchTouchQueue.size) {
                    break;
                }
                TouchEvent touchEvent3 = this.dispatchTouchQueue.getAt(dispatchIndex);
                if (touchEvent3.touchEventType != 10) {
                    touchEvent3.touchPointerIndex = touchX;
                    touchEvent3.localX = touchY;
                }
                queueIndex = dispatchIndex + 1;
            }
        }
        while (this.dispatchTouchQueue.size > 0) {
            TouchEvent touchEvent4 = this.dispatchTouchQueue.getAt(0);
            this.dispatchTouchQueue.removeAt(0);
            dispatchTouchEvent(touchEvent4);
        }
        this.previousMotionState.motionAction = -1;
        this.currentMotionState.motionAction = -1;
        this.batchingMotionEvents = false;
        for (int ringIndex = 0; ringIndex < this.motionStateRingCount; ringIndex++) {
            ingestMotionState(this.motionStateRingBuffer[ringIndex]);
        }
        this.motionStateRingCount = 0;
    }

    public final void setContentOrigin(int originX, int originY) {
        this.scrollOriginX = originX;
        this.scrollOriginY = originY;
    }

    public abstract void drawLayer(IkarCanvas canvas);

    public final boolean isComponentKindActive(int componentKindId) {
        return hasPointerStateForKind(this.activePointerStates, componentKindId);
    }

    protected final TouchEvent findScrollBarTouchEvent(int touchEventTypeId) {
        int queueIndex = 0;
        while (true) {
            if (queueIndex >= this.dispatchTouchQueue.size) {
                return null;
            }
            TouchEvent touchEvent = this.dispatchTouchQueue.getAt(queueIndex);
            if (touchEvent.touchHitComponent.componentKindId == 12 && (touchEventTypeId == -1 || touchEvent.touchEventType == touchEventTypeId)) {
                return touchEvent;
            }
            queueIndex++;
        }
    }

    public final void setViewportSize(int widthPx, int heightPx) {
        this.contentWidthPx = widthPx;
        this.contentHeightPx = heightPx;
    }

    public final boolean isPointerDown() {
        return this.pointerDownActive;
    }

    public final void setLayoutScalePercent(int layoutScalePercent) {
        this.layoutScalePercent = layoutScalePercent;
    }

    public abstract boolean shouldClearDrawListOnSceneTransition();

    public abstract void onOrientationAnimBegin();

    public final void setContentHeightPx(int contentHeightPx) {
        this.contentHeightPx = contentHeightPx;
    }

    public final int getDrawComponentCount() {
        return this.sortedDrawComponents.size;
    }

    public final UiWidget getScrollPaneComponent() {
        int scanIndex = 0;
        while (true) {
            int widgetIndex = scanIndex;
            if (widgetIndex >= this.sortedDrawComponents.size) {
                return null;
            }
            UiWidget drawWidget = this.sortedDrawComponents.getAt(widgetIndex);
            if (drawWidget.componentKindId == 6) {
                return drawWidget;
            }
            scanIndex = widgetIndex + 1;
        }
    }

    public final int getLayoutScalePercent() {
        return this.layoutScalePercent;
    }

    public final int getContentX() {
        return this.scrollOriginX;
    }

    public final int getContentY() {
        return this.scrollOriginY;
    }

    public final int getContentWidth() {
        return this.contentWidthPx;
    }

    public final int getContentHeight() {
        return this.contentHeightPx;
    }

    public final synchronized void onTrackballEvent() {
    }

    public void onLayerPause() {
    }

    public void onLayerResume() {
    }

    public void onLayerDestroy() {
    }
}
