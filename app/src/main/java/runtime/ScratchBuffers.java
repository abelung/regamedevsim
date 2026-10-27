package runtime;

public final class ScratchBuffers {

    public static int[] salesProjectSlotSortOrder = null;

    public static int[] salesProjectSlotWeight = null;

    public static int[] scratchPerkFlagsA = null;

    public static int[] scratchPerkFlagsB = null;

    public static int[] scratchHallOfFame10 = null;

    public static int[] scratchTheme24 = null;

    public static int[] scratchConsole96 = null;

    public static int[][] scratchThemeConsoleGrid = null;

    public static int[][] scratchConsoleThemeGrid = null;

    public static int[] hallOfFameRankSortOrder = null;

    public static int[] devStaffStatPickPool = null;

    public static int[] randomDeskStaffPool = null;

    public static int[] staffArrivalFacingByDesk = null;

    public static int[] randomDeskSlotPool = null;

    public static int[] devPhaseDurationByIndex = null;

    public static int[][] devPhaseStatDeltaTable = null;

    public static int[] devStatBarAnimOffsetY = null;

    public static int[] devProgressBarWidthLut = null;

    public static void clearIntArray(int[] values) {
        for (int index = 0; index < values.length; index++) {
            values[index] = 0;
        }
    }

    public static void clearIntMatrix(int[][] matrix) {
        for (int rowIndex = 0; rowIndex < matrix.length; rowIndex++) {
            for (int colIndex = 0; colIndex < matrix[rowIndex].length; colIndex++) {
                matrix[rowIndex][colIndex] = 0;
            }
        }
    }
}
