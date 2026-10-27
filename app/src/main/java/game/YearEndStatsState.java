package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Year-end stat grid, rollover totals, and stats-screen display mode ({@link GameSimulation#SCREEN_YEAR_STATS}). */
public final class YearEndStatsState {

    public static final int ROW_COUNT = 6;
    public static final int COLUMN_COUNT = 2;

    public int devPointsSum;

    public int displayMode;

    public final YearStatCell[][] grid = new YearStatCell[ROW_COUNT][COLUMN_COUNT];

    public YearEndStatsState() {
        for (int rowIndex = 0; rowIndex < grid.length; rowIndex++) {
            for (int columnIndex = 0; columnIndex < grid[rowIndex].length; columnIndex++) {
                grid[rowIndex][columnIndex] = new YearStatCell();
            }
        }
    }

    public void recomputeDevPointsSum() {
        devPointsSum = 0;
        for (int flatIndex = 0; flatIndex < 10; flatIndex++) {
            devPointsSum += grid[flatIndex % 5][flatIndex / 5].points;
        }
    }

    public void readFromSave(DataInputStream in) throws IOException {
        devPointsSum = in.readInt();
        for (int flatIndex = 0; flatIndex < 10; flatIndex++) {
            grid[flatIndex % 5][flatIndex / 5].points = in.readInt();
        }
    }

    public void writeToSave(DataOutputStream out) throws IOException {
        out.writeInt(devPointsSum);
        for (int flatIndex = 0; flatIndex < 10; flatIndex++) {
            out.writeInt(grid[flatIndex % 5][flatIndex / 5].points);
        }
    }
}
