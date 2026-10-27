package game;

/** Walking staff body/face sprite crop and desk-facing layout ({@link OfficeSpriteState#walkingBodyCropPresets}). */
public final class WalkingBodyCropPreset {

    public final int srcY;

    public final int bodyWidthFacing0;

    public final int bodyHeight;

    public final int bodyWidthFacing1Or2;

    public final int faceWidth;
    public final int faceHeight;

    public final int faceOffsetX;
    public final int faceOffsetY;

    public final int offsetXFacing2;
    public final int offsetYFacing2;
    public final int offsetXFacing1;
    public final int offsetYFacing1;
    public final int offsetXFacing0;
    public final int offsetYFacing0;

    public WalkingBodyCropPreset(
            int srcY,
            int bodyWidthFacing0,
            int bodyHeight,
            int bodyWidthFacing1Or2,
            int faceWidth,
            int faceHeight,
            int faceOffsetX,
            int faceOffsetY,
            int offsetXFacing2,
            int offsetYFacing2,
            int offsetXFacing1,
            int offsetYFacing1,
            int offsetXFacing0,
            int offsetYFacing0) {
        this.srcY = srcY;
        this.bodyWidthFacing0 = bodyWidthFacing0;
        this.bodyHeight = bodyHeight;
        this.bodyWidthFacing1Or2 = bodyWidthFacing1Or2;
        this.faceWidth = faceWidth;
        this.faceHeight = faceHeight;
        this.faceOffsetX = faceOffsetX;
        this.faceOffsetY = faceOffsetY;
        this.offsetXFacing2 = offsetXFacing2;
        this.offsetYFacing2 = offsetYFacing2;
        this.offsetXFacing1 = offsetXFacing1;
        this.offsetYFacing1 = offsetYFacing1;
        this.offsetXFacing0 = offsetXFacing0;
        this.offsetYFacing0 = offsetYFacing0;
    }

    public int bodyFlipFlag() {
        return bodyHeight - 6;
    }

    public int bodySrcXForFacing(int deskFacing) {
        if (deskFacing == 0) {
            return 0;
        }
        if (deskFacing == 1) {
            return bodyWidthFacing0;
        }
        return bodyWidthFacing0 + bodyWidthFacing1Or2;
    }

    public int bodyWidthForFacing(int deskFacing) {
        if (deskFacing == 0) {
            return bodyWidthFacing0;
        }
        return bodyWidthFacing1Or2;
    }

    public int bodyOffsetXForFacing(int deskFacing) {
        if (deskFacing == 0) {
            return offsetXFacing0;
        }
        if (deskFacing == 1) {
            return offsetXFacing1;
        }
        return offsetXFacing2;
    }

    public int bodyOffsetYForFacing(int deskFacing) {
        if (deskFacing == 0) {
            return offsetYFacing0;
        }
        if (deskFacing == 1) {
            return offsetYFacing1;
        }
        return offsetYFacing2;
    }

    public int faceSrcX() {
        return bodyWidthFacing0 + (bodyWidthFacing1Or2 * 2);
    }

    public void layoutSprites(
            OfficeSpriteSlot bodySprite,
            OfficeSpriteSlot faceSprite,
            int deskBaseX,
            int deskBaseY,
            int deskFacing) {
        bodySprite.flipFlag = bodyFlipFlag();
        bodySprite.screenX = deskBaseX + bodyOffsetXForFacing(deskFacing);
        bodySprite.screenY = deskBaseY + bodyOffsetYForFacing(deskFacing);
        bodySprite.srcX = bodySrcXForFacing(deskFacing);
        bodySprite.srcY = srcY;
        bodySprite.width = bodyWidthForFacing(deskFacing);
        bodySprite.height = bodyHeight;
        if (deskFacing == 0) {
            faceSprite.screenX = bodySprite.screenX + faceOffsetX;
            faceSprite.screenY = bodySprite.screenY + faceOffsetY;
            faceSprite.srcX = faceSrcX();
            faceSprite.srcY = srcY;
            faceSprite.width = faceWidth;
            faceSprite.height = faceHeight;
        }
    }
}
