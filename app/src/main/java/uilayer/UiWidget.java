package uilayer;

import ikar.android.util.IntBitUtil;

public final class UiWidget {

    public enum WidgetKind {
        SPRITE(0),
        BUTTON(1),
        FULLSCREEN_PANEL(2),
        DIALOG_CELL(3),
        CAROUSEL(4),
        CAROUSEL_KEYS(5),
        RADIO_GROUP(6),
        MENU_LIST_ROW(7),
        SELECTABLE(8),
        SOFTKEY_MENU_ITEM(9),
        SCROLL_LIST(10),
        SLIDER(11),
        SCROLL_BAR(12),
        PICKER_ROW(13),
        VOLUME_CONTROL(14),
        FOCUS_OVERLAY(15),
        SOFTKEY_CHORD_DOWN(16),
        SOFTKEY_CHORD_UP(17),
        PLACEHOLDER_18(18),
        BUTTON_ALT(19),
        CAROUSEL_PREV(20),
        CAROUSEL_NEXT(21),
        TOGGLE_ON(22),
        CAROUSEL_KEYS_ALT(23),
        UNKNOWN(-1);

        public final int id;

        WidgetKind(int id) {
            this.id = id;
        }

        public static WidgetKind fromId(int id) {
            for (WidgetKind kind : values()) {
                if (kind.id == id) {
                    return kind;
                }
            }
            return UNKNOWN;
        }
    }

    public UiLayer ownerUiComponent;

    public int componentKindId;

    public int layoutX;

    public int layoutY;

    public int layoutWidth;

    public int layoutHeight;

    public int componentCellIndex;

    public WidgetHitStyle hitStyle;

    public int hitTestX;

    public int hitTestY;

    public int zOrderLayer;

    protected boolean inHitTestList;

    public UiWidget() {
        reset();
    }

    public final void reset() {
        this.hitTestY = Integer.MAX_VALUE;
        this.hitTestX = Integer.MAX_VALUE;
        this.ownerUiComponent = null;
        this.componentKindId = -1;
        this.layoutX = 0;
        this.layoutY = 0;
        this.layoutWidth = 0;
        this.layoutHeight = 0;
        this.componentCellIndex = 0;
        this.hitStyle = null;
        this.hitTestX = Integer.MAX_VALUE;
        this.hitTestY = Integer.MAX_VALUE;
        this.zOrderLayer = 0;
        this.inHitTestList = false;
    }

    public final void setHitTestPoint(int x, int y) {
        this.hitTestX = x;
        this.hitTestY = y;
    }

    public final boolean hasHitStyleFlag(int flag) {
        return ((this.hitStyle != null ? this.hitStyle.styleFlags : 0) & flag) != 0;
    }

    public final long packKindAndCellIndex() {
        return IntBitUtil.packInt32PairToLong(this.componentKindId, this.componentCellIndex);
    }

    public final int getInputRoutingMode() {
        if (this.hitStyle == null) {
            return 1;
        }
        int mode = (this.hitStyle.styleFlags & 2) != 0 ? 0 : 1;
        if ((this.hitStyle.styleFlags & 4) != 0) {
            mode = 2;
        }
        if ((this.hitStyle.styleFlags & 8) != 0) {
            return 3;
        }
        return mode;
    }

    public final int getHitTestSortKey() {
        return getInputRoutingMode();
    }
}
