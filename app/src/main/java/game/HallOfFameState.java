package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Hall of Fame persistent data: profile records and top-selling rank list. */
public final class HallOfFameState {

    public static final int RECORD_COUNT = 2;
    public static final int RANK_ENTRY_COUNT = 10;

    public int entryCount;

    public final HallOfFameRecord[] records = new HallOfFameRecord[RECORD_COUNT];

    public final HallOfFameRankEntry[] rankEntries = new HallOfFameRankEntry[RANK_ENTRY_COUNT];

    public HallOfFameState() {
        for (int recordIndex = 0; recordIndex < records.length; recordIndex++) {
            records[recordIndex] = new HallOfFameRecord();
        }
        for (int rankIndex = 0; rankIndex < rankEntries.length; rankIndex++) {
            rankEntries[rankIndex] = new HallOfFameRankEntry();
        }
    }

    public void refreshEntryCount() {
        entryCount = 0;
        for (int rankScanIndex = 0;
                rankScanIndex < RANK_ENTRY_COUNT && rankEntries[rankScanIndex].gameSlotId != -1;
                rankScanIndex++) {
            entryCount++;
        }
    }

    public void resetRankEntries() {
        for (int rankResetIndex = 0; rankResetIndex < rankEntries.length; rankResetIndex++) {
            rankEntries[rankResetIndex].title = "";
            rankEntries[rankResetIndex].gameSlotId = -1;
        }
        entryCount = 0;
    }

    public void readRankEntriesFromSave(DataInputStream in) throws IOException {
        for (int rankIndex = 0; rankIndex < rankEntries.length; rankIndex++) {
            rankEntries[rankIndex].readFromSave(in);
        }
    }

    public void writeRankEntriesToSave(DataOutputStream out) throws IOException {
        for (int rankIndex = 0; rankIndex < rankEntries.length; rankIndex++) {
            rankEntries[rankIndex].writeToSave(out);
        }
    }

    public synchronized void updateRecords(GameSimulation sim) {
        boolean recordUpdated = false;
        synchronized (sim) {
            for (int releasedGameIndex = 0; releasedGameIndex < GameSimulation.gameCatalog.games.length; releasedGameIndex++) {
                Game game = GameSimulation.gameCatalog.games[releasedGameIndex];
                if ((game.releaseStatus == 2 || game.releaseStatus == 3 || game.releaseStatus == 4)
                        && records[0].value < game.cumulativeUnitsSold) {
                    records[0].title = game.gameTitle;
                    records[0].value = game.cumulativeUnitsSold;
                    records[0].category = 0;
                    recordUpdated = true;
                }
            }
            if (GameSimulation.clock.companyFoundingYear >= (GameSimulation.clock.weekIndex / 48) + 1
                    && records[1].value < GameSimulation.economy.moneyYenMan) {
                records[1].title = GameSimulation.economy.activeCompanyName;
                records[1].value = GameSimulation.economy.moneyYenMan;
                records[1].category = 0;
                recordUpdated = true;
            }
            if (recordUpdated) {
                sim.commitCompanySavePhase(0);
            }
        }
    }
}
