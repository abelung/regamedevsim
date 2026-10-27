package game;

/** Staff/booth portrait body+face blit preset ({@link BodyFacePresetField} / AddBodyFace row). */
public final class BodyFacePreset {

    public int bodyDestOffsetX;
    public int bodyDestOffsetY;
    public int bodySrcX;
    public int bodySrcY;
    public int bodyWidth;
    public int bodyHeight;
    public int faceDestOffsetX;
    public int faceDestOffsetY;
    public int faceSrcX;
    public int faceSrcY;
    public int faceWidth;
    public int faceHeight;
    public int galleryBadgeOffsetX;
    public int galleryBadgeOffsetY;

    public BodyFacePreset(
            int bodyDestOffsetX,
            int bodyDestOffsetY,
            int bodySrcX,
            int bodySrcY,
            int bodyWidth,
            int bodyHeight,
            int faceDestOffsetX,
            int faceDestOffsetY,
            int faceSrcX,
            int faceSrcY,
            int faceWidth,
            int faceHeight,
            int galleryBadgeOffsetX,
            int galleryBadgeOffsetY) {
        this.bodyDestOffsetX = bodyDestOffsetX;
        this.bodyDestOffsetY = bodyDestOffsetY;
        this.bodySrcX = bodySrcX;
        this.bodySrcY = bodySrcY;
        this.bodyWidth = bodyWidth;
        this.bodyHeight = bodyHeight;
        this.faceDestOffsetX = faceDestOffsetX;
        this.faceDestOffsetY = faceDestOffsetY;
        this.faceSrcX = faceSrcX;
        this.faceSrcY = faceSrcY;
        this.faceWidth = faceWidth;
        this.faceHeight = faceHeight;
        this.galleryBadgeOffsetX = galleryBadgeOffsetX;
        this.galleryBadgeOffsetY = galleryBadgeOffsetY;
    }

    public boolean hasGalleryBadge() {
        return galleryBadgeOffsetX != 0 || galleryBadgeOffsetY != 0;
    }
}
