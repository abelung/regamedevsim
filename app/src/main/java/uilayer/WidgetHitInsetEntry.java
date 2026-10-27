package uilayer;

/** One row of {@code widgetHitInsetLut}: touch hit-area padding and layout flags per widget kind. */
public final class WidgetHitInsetEntry {

    public final int insetLeft;
    public final int insetRight;
    public final int insetTop;
    public final int insetBottom;
    public final boolean overlapKind;
    public final boolean clampToContent;

    public WidgetHitInsetEntry(int insetLeft, int insetRight, int insetTop, int insetBottom,
            boolean overlapKind, boolean clampToContent) {
        this.insetLeft = insetLeft;
        this.insetRight = insetRight;
        this.insetTop = insetTop;
        this.insetBottom = insetBottom;
        this.overlapKind = overlapKind;
        this.clampToContent = clampToContent;
    }

    public static WidgetHitInsetEntry fromRow(int[] row) {
        return new WidgetHitInsetEntry(
                row[0], row[1], row[2], row[3], row[4] == 1, row[5] == 1);
    }

    public WidgetHitInsetEntry withInsets(int insetLeft, int insetRight, int insetTop, int insetBottom) {
        return new WidgetHitInsetEntry(insetLeft, insetRight, insetTop, insetBottom, overlapKind, clampToContent);
    }
}
