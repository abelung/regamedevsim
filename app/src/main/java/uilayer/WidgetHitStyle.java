package uilayer;

import ikar.android.util.ObjectList;

/**

 * Pooled hit-test / draw style descriptor for {@link UiWidget} (flags, grid, custom rects).

 */

public final class WidgetHitStyle {

    public static final int GRID_LAYOUT_ORIGIN_X = 0;

    public static final int GRID_LAYOUT_ORIGIN_Y = 1;

    public static final int GRID_LAYOUT_WIDTH = 2;

    public static final int GRID_LAYOUT_HEIGHT = 3;

    public static final int GRID_LAYOUT_COLUMN_COUNT = 4;

    public static final int GRID_LAYOUT_ROW_COUNT = 5;

    public static final int GRID_LAYOUT_CLAMP_ORIGIN = 6;

    public static final int GRID_LAYOUT_CLAMP_SPAN = 7;

    public static final int SCROLL_STYLE_TOTAL_ROWS = 0;

    public static final int SCROLL_STYLE_VISIBLE_ROWS = 1;

    public static final int HIGHLIGHT_OVERLAY_X = 0;

    public static final int HIGHLIGHT_OVERLAY_Y = 1;

    public static final int HIGHLIGHT_OVERLAY_WIDTH = 2;

    public static final int HIGHLIGHT_OVERLAY_HEIGHT = 3;

    public static ObjectList<WidgetHitStyle> hitStyleObjectPool = new ObjectList<>();

    public int styleFlags;

    public int gridColumnCount;

    public int gridRowCount;

    public int[] gridLayoutParams;

    public int[] customStyleParams;

    public int[] hitRectBounds;

    public int styleParamG;

    public int[] styleParamH;

    protected boolean poolInUse;

    public WidgetHitStyle() {

        resetForPoolReuse();

    }

    public static WidgetHitStyle acquireHitStyle() {

        WidgetHitStyle hitStyle;

        int poolScanIndex = 0;

        while (true) {

            int scanIndex = poolScanIndex;

            if (scanIndex >= hitStyleObjectPool.size) {

                hitStyle = null;

                break;

            }

            if (!hitStyleObjectPool.getAt(scanIndex).poolInUse) {

                hitStyle = hitStyleObjectPool.getAt(scanIndex);

                hitStyle.resetForPoolReuse();

                break;

            }

            poolScanIndex = scanIndex + 1;

        }

        if (hitStyle == null) {

            ObjectList<WidgetHitStyle> pool = hitStyleObjectPool;

            hitStyle = new WidgetHitStyle();

            pool.add(hitStyle);

        }

        hitStyle.poolInUse = true;

        return hitStyle;

    }

    public static WidgetHitStyle withStyleFlags(int styleFlags) {

        WidgetHitStyle hitStyle = acquireHitStyle();

        hitStyle.styleFlags = styleFlags;

        return hitStyle;

    }

    public static WidgetHitStyle withSliderGridAnchor(int anchorX, int anchorY) {

        WidgetHitStyle hitStyle = acquireHitStyle();

        hitStyle.gridLayoutParams = new int[]{anchorX, anchorY, 60, 0, 6, 0};

        hitStyle.styleFlags = 0;

        return hitStyle;

    }

    public static WidgetHitStyle withGridLayout(int gridColumnCount, int gridRowCount, int styleFlags) {

        WidgetHitStyle hitStyle = acquireHitStyle();

        hitStyle.gridColumnCount = gridColumnCount;

        hitStyle.gridRowCount = gridRowCount;

        hitStyle.styleFlags = styleFlags;

        return hitStyle;

    }

    public static WidgetHitStyle withCustomStyleParams(int[] customStyleParams) {

        WidgetHitStyle hitStyle = acquireHitStyle();

        hitStyle.customStyleParams = customStyleParams;

        return hitStyle;

    }

    public static WidgetHitStyle defaultMenuGridStyle() {

        return withGridLayout(8, 0, 0);

    }

    private void resetForPoolReuse() {

        this.styleFlags = 0;

        this.gridColumnCount = 0;

        this.gridRowCount = 0;

        this.gridLayoutParams = null;

        this.customStyleParams = null;

        this.hitRectBounds = null;

        this.styleParamG = 0;

        this.styleParamH = null;

        this.poolInUse = false;

    }

    public final WidgetHitStyle withHitRectInsets(int insetLeft, int insetTop, int insetRight, int insetBottom) {

        this.hitRectBounds = new int[]{insetLeft, insetTop, insetRight, insetBottom};

        return this;

    }

    public final WidgetHitStyle markSliderTrackStyle() {

        this.styleFlags = 4;

        return this;

    }

}

