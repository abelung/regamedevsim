package game;

/** Staff gallery editor menu rows ({@link StaffGalleryState#cursorRow}, layout mode 0). */
public enum StaffGalleryEditorRow {
    FACE(0, 48, false),
    BODY(1, 25, false),
    FACING(2, 4, false),
    ANIM_TOGGLE(3, 2, true),
    BODY_GRID_TOGGLE(4, 2, true),
    EXTENDED_FRAMES_TOGGLE(5, 2, true),
    UNKNOWN(-1, 0, false);

    public static final int ROW_COUNT = 6;

    public final int id;
    public final int wrapCount;
    public final boolean dualAxisAdvance;

    StaffGalleryEditorRow(int id, int wrapCount, boolean dualAxisAdvance) {
        this.id = id;
        this.wrapCount = wrapCount;
        this.dualAxisAdvance = dualAxisAdvance;
    }

    public boolean matches(int row) {
        return this.id == row;
    }

    public static StaffGalleryEditorRow fromId(int row) {
        for (StaffGalleryEditorRow value : values()) {
            if (value.id == row) {
                return value;
            }
        }
        return UNKNOWN;
    }
}
