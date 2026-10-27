package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** One released-game catalog slot (32 slots). Save field order is fixed. */
public final class Game {

    public int releaseStatus;

    public String gameTitle = "";
    public int cumulativeUnitsSold;
    public int devCost;
    public int revenueYen;
    public int saleSlotIndex;
    public int reviewTotal;
    public int salesUnits;
    public int genreId;
    public int themeId;
    public int consoleId;
    public String snapshotTitle = "";
    public int hardSpriteIndex;
    public int releaseWeek;
    public int salesChartPeakWeek;
    public int platformDevPointsSpent;
    public String dexTitle = "";
    public int platformGamesReleasedCount;
    public int sequelUsedFlag;
    public int catalogSlotId;
    public int cumulativeSalesSortRank;
    public int releaseWeekSortRank;
    public final int[] devPoints = new int[6];

    public void readPayloadFrom(DataInputStream inputStream) throws IOException {
        gameTitle = inputStream.readUTF();
        cumulativeUnitsSold = inputStream.readInt();
        devCost = inputStream.readInt();
        revenueYen = inputStream.readInt();
        saleSlotIndex = inputStream.readInt();
        reviewTotal = inputStream.readInt();
        salesUnits = inputStream.readInt();
        genreId = inputStream.readInt();
        themeId = inputStream.readInt();
        consoleId = inputStream.readInt();
        snapshotTitle = inputStream.readUTF();
        hardSpriteIndex = inputStream.readInt();
        releaseWeek = inputStream.readInt();
        salesChartPeakWeek = inputStream.readInt();
        platformDevPointsSpent = inputStream.readInt();
        dexTitle = inputStream.readUTF();
        platformGamesReleasedCount = inputStream.readInt();
        sequelUsedFlag = inputStream.readInt();
        catalogSlotId = inputStream.readInt();
        for (int devPointIndex = 0; devPointIndex < devPoints.length; devPointIndex++) {
            devPoints[devPointIndex] = inputStream.readInt();
        }
    }

    public void writePayloadTo(DataOutputStream outputStream) throws IOException {
        outputStream.writeUTF(gameTitle != null ? gameTitle : "");
        outputStream.writeInt(cumulativeUnitsSold);
        outputStream.writeInt(devCost);
        outputStream.writeInt(revenueYen);
        outputStream.writeInt(saleSlotIndex);
        outputStream.writeInt(reviewTotal);
        outputStream.writeInt(salesUnits);
        outputStream.writeInt(genreId);
        outputStream.writeInt(themeId);
        outputStream.writeInt(consoleId);
        outputStream.writeUTF(snapshotTitle != null ? snapshotTitle : "");
        outputStream.writeInt(hardSpriteIndex);
        outputStream.writeInt(releaseWeek);
        outputStream.writeInt(salesChartPeakWeek);
        outputStream.writeInt(platformDevPointsSpent);
        outputStream.writeUTF(dexTitle != null ? dexTitle : "");
        outputStream.writeInt(platformGamesReleasedCount);
        outputStream.writeInt(sequelUsedFlag);
        outputStream.writeInt(catalogSlotId);
        for (int devPointIndex = 0; devPointIndex < devPoints.length; devPointIndex++) {
            outputStream.writeInt(devPoints[devPointIndex]);
        }
    }
}
