package game;

import java.lang.reflect.Array;

/**
 * Boot-loaded fixed-point trig LUT for office sprite walk and parade motion.
 * zz_data rows 2501–2740 (ΔX), 2741–2980 (ΔY), 2981+ (16×16 angle grid).
 */
public final class OfficeWalkMotionLut {

    public static final int HEADING_STEP_COUNT = 240;
    public static final int COORD_GRID_SIZE = 16;

    public final HeadingStepDelta[] headingSteps = new HeadingStepDelta[HEADING_STEP_COUNT];

    public final int[][] coordDeltaAngleGrid =
            (int[][]) Array.newInstance(Integer.TYPE, COORD_GRID_SIZE, COORD_GRID_SIZE);

    public OfficeWalkMotionLut() {
        for (int stepIndex = 0; stepIndex < headingSteps.length; stepIndex++) {
            headingSteps[stepIndex] = new HeadingStepDelta();
        }
    }

    public int headingLutIndex(int headingDeg) {
        return ((((headingDeg + 90) + 360) * 2) / 3) % HEADING_STEP_COUNT;
    }

    public int deltaXForHeading(int headingDeg, int scaleHundredths) {
        return (headingSteps[headingLutIndex(headingDeg)].deltaX * scaleHundredths) / 100;
    }

    public int deltaYForHeading(int headingDeg, int scaleHundredths) {
        return (headingSteps[headingLutIndex(headingDeg)].deltaY * scaleHundredths) / 100;
    }

    public int calcWalkAngleDeg(int fromX, int fromY, int toX, int toY) {
        int gridStepX;
        int gridStepY;
        int deltaX = (-fromX) + toX;
        int deltaY = -((-fromY) + toY);
        if (deltaX == 0 && deltaY == 0) {
            return 0;
        }
        int absDeltaX = deltaX < 0 ? -deltaX : deltaX;
        int absDeltaY = deltaY < 0 ? -deltaY : deltaY;
        try {
            if (absDeltaX >= absDeltaY) {
                gridStepX = (deltaX * 15) / absDeltaX;
                gridStepY = (deltaY * 15) / absDeltaX;
            } else {
                gridStepX = (deltaX * 15) / absDeltaY;
                gridStepY = (deltaY * 15) / absDeltaY;
            }
            if (gridStepX >= 0 && gridStepY >= 0) {
                return (coordDeltaAngleGrid[gridStepY][gridStepX] * 360) / 4096;
            }
            if (gridStepX < 0 && gridStepY >= 0) {
                return (((-coordDeltaAngleGrid[gridStepY][-gridStepX]) * 360) / 4096) + 180;
            }
            if (gridStepX < 0 && gridStepY < 0) {
                return ((coordDeltaAngleGrid[-gridStepY][-gridStepX] * 360) / 4096) + 180;
            }
            if (gridStepX < 0 || gridStepY >= 0) {
                return 0;
            }
            return (((-coordDeltaAngleGrid[-gridStepY][gridStepX]) * 360) / 4096) + 360;
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("x=" + deltaX + "y=" + deltaY);
            return 0;
        }
    }
}
