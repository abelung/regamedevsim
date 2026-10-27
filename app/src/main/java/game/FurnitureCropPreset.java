package game;

/** Desk/chair furniture sprite crop and layout preset (per office furniture tier). */
public final class FurnitureCropPreset {

    public int srcX;
    public int srcYBase;
    public int width;
    public int atlasSrcYStep;
    public int pack4;
    public int pack5;
    public int pack6;
    public int pack7;
    public int pack8;
    public int pack9;
    public int pack10;
    public int workOverlayOffsetX;
    public int workOverlayOffsetY;
    public int workOverlaySrcX;
    public int workOverlaySrcYBase;
    public int workOverlayWidth;
    public int workOverlayFrameHeight;

    public FurnitureCropPreset(
            int srcX,
            int srcYBase,
            int width,
            int atlasSrcYStep,
            int pack4,
            int pack5,
            int pack6,
            int pack7,
            int pack8,
            int pack9,
            int pack10,
            int workOverlayOffsetX,
            int workOverlayOffsetY,
            int workOverlaySrcX,
            int workOverlaySrcYBase,
            int workOverlayWidth,
            int workOverlayFrameHeight) {
        this.srcX = srcX;
        this.srcYBase = srcYBase;
        this.width = width;
        this.atlasSrcYStep = atlasSrcYStep;
        this.pack4 = pack4;
        this.pack5 = pack5;
        this.pack6 = pack6;
        this.pack7 = pack7;
        this.pack8 = pack8;
        this.pack9 = pack9;
        this.pack10 = pack10;
        this.workOverlayOffsetX = workOverlayOffsetX;
        this.workOverlayOffsetY = workOverlayOffsetY;
        this.workOverlaySrcX = workOverlaySrcX;
        this.workOverlaySrcYBase = workOverlaySrcYBase;
        this.workOverlayWidth = workOverlayWidth;
        this.workOverlayFrameHeight = workOverlayFrameHeight;
    }

    public int srcYForFacing(int deskFacing) {
        return srcYBase + (atlasSrcYStep * deskFacing);
    }

    public int heightForFacing(int deskFacing) {
        if (deskFacing == 0) {
            return atlasSrcYStep;
        }
        if (deskFacing == 1) {
            return pack4;
        }
        return pack5;
    }

    public int offsetXForFacing(int deskFacing) {
        if (deskFacing == 0) {
            return pack7;
        }
        if (deskFacing == 1) {
            return pack5;
        }
        return atlasSrcYStep;
    }

    public int offsetYForFacing(int deskFacing) {
        if (deskFacing == 0) {
            return pack8;
        }
        if (deskFacing == 1) {
            return pack6;
        }
        return pack4;
    }

    public int flipFlagForFacing(int deskFacing) {
        if (deskFacing == 0) {
            return pack10;
        }
        if (deskFacing == 1) {
            return pack9;
        }
        return pack8;
    }
}
