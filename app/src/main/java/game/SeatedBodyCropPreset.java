package game;

/** Seated staff body sprite crop and desk-facing layout ({@link OfficeSpriteState#seatedBodyCropPresets}). */
public final class SeatedBodyCropPreset {

    public final int srcY;

    public final int widthFacing1;

    public final int height;

    public final int widthFacing0;

    public final int widthFacing2;

    public final int offsetXFacing2;
    public final int offsetYFacing2;
    public final int offsetXFacing1;
    public final int offsetYFacing1;
    public final int offsetXFacing0;
    public final int offsetYFacing0;

    public final int flipFacing1Or2;

    public final int flipFacing0;

    public final int bodyTextureIndex;

    public SeatedBodyCropPreset(
            int srcY,
            int widthFacing1,
            int height,
            int widthFacing0,
            int widthFacing2,
            int offsetXFacing2,
            int offsetYFacing2,
            int offsetXFacing1,
            int offsetYFacing1,
            int offsetXFacing0,
            int offsetYFacing0,
            int flipFacing1Or2,
            int flipFacing0,
            int bodyTextureIndex) {
        this.srcY = srcY;
        this.widthFacing1 = widthFacing1;
        this.height = height;
        this.widthFacing0 = widthFacing0;
        this.widthFacing2 = widthFacing2;
        this.offsetXFacing2 = offsetXFacing2;
        this.offsetYFacing2 = offsetYFacing2;
        this.offsetXFacing1 = offsetXFacing1;
        this.offsetYFacing1 = offsetYFacing1;
        this.offsetXFacing0 = offsetXFacing0;
        this.offsetYFacing0 = offsetYFacing0;
        this.flipFacing1Or2 = flipFacing1Or2;
        this.flipFacing0 = flipFacing0;
        this.bodyTextureIndex = bodyTextureIndex;
    }

    public int bodyImageId() {
        return bodyTextureIndex + OfficeSpriteState.OFFICE_BODY_TEXTURE_ID_OFFSET;
    }

    public int srcXForFacing(int deskFacing) {
        if (deskFacing == 0) {
            return widthFacing1;
        }
        if (deskFacing == 1) {
            return 0;
        }
        return widthFacing1 + widthFacing2;
    }

    public int widthForFacing(int deskFacing) {
        if (deskFacing == 0) {
            return widthFacing0;
        }
        if (deskFacing == 1) {
            return widthFacing1;
        }
        return widthFacing2;
    }

    public int offsetXForFacing(int deskFacing) {
        if (deskFacing == 0) {
            return offsetXFacing0;
        }
        if (deskFacing == 1) {
            return offsetXFacing1;
        }
        return offsetXFacing2;
    }

    public int offsetYForFacing(int deskFacing) {
        if (deskFacing == 0) {
            return offsetYFacing0;
        }
        if (deskFacing == 1) {
            return offsetYFacing1;
        }
        return offsetYFacing2;
    }

    public int flipFlagForFacing(int deskFacing) {
        if (deskFacing == 0) {
            return flipFacing0;
        }
        return flipFacing1Or2;
    }

    public void layoutSprite(OfficeSpriteSlot sprite, int deskBaseX, int deskBaseY, int deskFacing, int officeSizeTier) {
        sprite.imageId = bodyImageId();
        sprite.screenX = deskBaseX + offsetXForFacing(deskFacing);
        sprite.screenY = deskBaseY + offsetYForFacing(deskFacing);
        sprite.flipFlag = flipFlagForFacing(deskFacing);
        sprite.screenY -= officeSizeTier == 0 ? 7 : 9;
        sprite.srcX = srcXForFacing(deskFacing);
        sprite.srcY = srcY;
        sprite.width = widthForFacing(deskFacing);
        sprite.height = height;
    }
}
