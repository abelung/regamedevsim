package game;

/** Y-offset keyframes for release-cutscene staff portrait bounce ({@link ReleaseCutsceneState}). */
public final class StaffPortraitBounceCurve {

    public static final int PHASE_TO_KEYFRAME_NUMERATOR = 30;
    public static final int PHASE_TO_KEYFRAME_DENOMINATOR = 100;

    public final int[] yOffsetsPx;

    public StaffPortraitBounceCurve(int[] yOffsetsPx) {
        this.yOffsetsPx = yOffsetsPx;
    }

    public int offsetAtPhase(int phase) {
        if (phase < 0) {
            return yOffsetsPx[0];
        }
        int keyframeIndex = (phase * PHASE_TO_KEYFRAME_NUMERATOR) / PHASE_TO_KEYFRAME_DENOMINATOR;
        if (keyframeIndex >= yOffsetsPx.length) {
            return yOffsetsPx[yOffsetsPx.length - 1];
        }
        return yOffsetsPx[keyframeIndex];
    }

    public static final StaffPortraitBounceCurve RELEASE_PANEL = new StaffPortraitBounceCurve(
            new int[]{10, 9, 8, 7, 6, 5, 4, 3, 2, 1, 0, 0, 0, 0, 0, 0, 1, 2, 3, 4, 4, 3, 2, 1, 0});

    public static final StaffPortraitBounceCurve LEGACY_RISE = new StaffPortraitBounceCurve(
            new int[]{0, 0, 1, 1, 2, 2, 3, 4, 4, 5, 5, 6, 6, 7, 7, 6, 5, 4, 3, 2, 1, 1, 1, 2, 3, 3, 3, 3, 2, 2, 1, 1, 0, 0});
}
