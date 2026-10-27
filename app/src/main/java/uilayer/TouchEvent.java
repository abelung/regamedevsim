package uilayer;

public final class TouchEvent {

    public enum TouchEventType {
        DOWN(0),
        UP(1),
        ENTER(2),
        LEAVE(3),
        MOVE(4),
        CLICK(5),
        LOST(6),
        DRAG(7),
        GRID_DRAG(8),
        CELL_DRAG(9),
        CANCEL(10),
        PINCH_BEGIN(11),
        PINCH_MOVE(12),
        ON(13),
        UNKNOWN(-1);

        public final int id;

        TouchEventType(int id) {
            this.id = id;
        }

        public static TouchEventType fromId(int id) {
            for (TouchEventType type : values()) {
                if (type.id == id) {
                    return type;
                }
            }
            return UNKNOWN;
        }
    }

    public int touchEventType;

    public int touchPointerIndex;

    public int localX;

    public int localY;

    public int gridCellX;

    public int dragDeltaPixels;

    public int[][] gridStateA;

    public int[][] gridStateB;

    public UiWidget touchHitComponent;

    public TouchEvent() {
        reset();
    }

    public final void reset() {
        this.touchHitComponent = null;
        this.touchEventType = 0;
        this.touchPointerIndex = 0;
        this.localX = 0;
        this.localY = 0;
        this.gridCellX = 0;
        this.dragDeltaPixels = 0;
        if (this.gridStateA != null) {
            for (int rowIndex = 0; rowIndex < this.gridStateA.length; rowIndex++) {
                for (int colIndex = 0; colIndex < this.gridStateA[rowIndex].length; colIndex++) {
                    this.gridStateA[rowIndex][colIndex] = 0;
                }
            }
        }
        if (this.gridStateB != null) {
            for (int rowIndex = 0; rowIndex < this.gridStateB.length; rowIndex++) {
                for (int colIndex = 0; colIndex < this.gridStateB[rowIndex].length; colIndex++) {
                    this.gridStateB[rowIndex][colIndex] = 0;
                }
            }
        }
    }

    public final boolean isActivePhase() {
        switch (TouchEventType.fromId(this.touchEventType)) {
            case DOWN:
            case ENTER:
            case MOVE:
            case DRAG:
            case GRID_DRAG:
            case CELL_DRAG:
                return true;
            case UP:
            case LEAVE:
            case CLICK:
            case LOST:
            default:
                return false;
        }
    }

    public final String toString() {
        if (this.touchHitComponent == null) {
            return this + ":component=" + ((Object) null);
        }
        return "TouchEvent:" + (this.touchEventType == 0 ? "TYPE_DOWN" : this.touchEventType == 1 ? "TYPE_UP" : this.touchEventType == 2 ? "TYPE_ENTER" : this.touchEventType == 3 ? "TYPE_LEAVE" : this.touchEventType == 4 ? "TYPE_MOVE" : this.touchEventType == 5 ? "TYPE_CLICK" : this.touchEventType == 6 ? "TYPE_LOST" : this.touchEventType == 7 ? "TYPE_DRAG" : this.touchEventType == 8 ? "TYPE_GRID_DRAG" : this.touchEventType == 9 ? "TYPE_CELL_DRAG" : this.touchEventType == 10 ? "TYPE_CANCEL" : this.touchEventType == 13 ? "TYPE_ON" : "NONE[" + this.touchEventType + "]") + " (" + this.touchHitComponent.componentKindId + "," + this.touchHitComponent.componentCellIndex + ")";
    }
}
