package game;

import java.lang.reflect.Array;

/** Staff gallery browse/editor state ({@link GameSimulation#SCREEN_STAFF_GALLERY_BROWSE}). */
public final class StaffGalleryState {

    public int bodySpriteId;
    public int faceSpriteId;
    public int showBodyGrid;
    public int showExtendedFrames;
    public int layoutMode;
    public int cursorRow;
    public int pageIndex;
    public int animEnabled = 1;
    public int facingIndex = 1;
    public int presetCount;
    public final int[][] presetTable =
            (int[][]) Array.newInstance(Integer.TYPE, 64, BodyFacePresetField.COUNT);
}
