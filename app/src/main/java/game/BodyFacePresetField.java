package game;

/** Column indices in {@link StaffGalleryState#presetTable} rows (AddBodyFace data). */
public enum BodyFacePresetField {
    BODY_DEST_OFFSET_X(0),
    BODY_DEST_OFFSET_Y(1),
    BODY_SRC_X(2),
    BODY_SRC_Y(3),
    BODY_WIDTH(4),
    BODY_HEIGHT(5),
    FACE_DEST_OFFSET_X(6),
    FACE_DEST_OFFSET_Y(7),
    FACE_SRC_X(8),
    FACE_SRC_Y(9),
    FACE_WIDTH(10),
    FACE_HEIGHT(11),
    GALLERY_BADGE_OFFSET_X(12),
    GALLERY_BADGE_OFFSET_Y(13);

    public static final int COUNT = 14;

    public final int id;

    BodyFacePresetField(int id) {
        this.id = id;
    }
}
