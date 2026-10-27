package uilayer;

/** One row of a UI sprite LUT ({@code buttonEffectSpriteLut}, {@code softkeySpriteLut}, etc.). */
public final class UiSpriteLutEntry {

    public final int sheet;
    public final int offsetX;
    public final int offsetY;
    public final int srcX;
    public final int srcY;
    public final int width;
    public final int height;

    public UiSpriteLutEntry(int sheet, int offsetX, int offsetY, int srcX, int srcY, int width, int height) {
        this.sheet = sheet;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.srcX = srcX;
        this.srcY = srcY;
        this.width = width;
        this.height = height;
    }

    public static UiSpriteLutEntry fromRow(int[] row) {
        return new UiSpriteLutEntry(
                row[UiSpriteLut.SHEET],
                row[UiSpriteLut.OFFSET_X],
                row[UiSpriteLut.OFFSET_Y],
                row[UiSpriteLut.SRC_X],
                row[UiSpriteLut.SRC_Y],
                row[UiSpriteLut.WIDTH],
                row[UiSpriteLut.HEIGHT]);
    }
}
