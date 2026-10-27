package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Company released games and sales charts ({@link SalesAnalyticsState#gameCatalog}). */
public final class GameCatalogState {

    public static final int SLOT_COUNT = 32;

    public static final int SALE_CHART_SLOT_COUNT = 8;

    public int gamesReleasedCount;

    public int currentGameIndex;

    public String defaultNoReleaseGamesLabel = "No released games";

    public final Game[] games = new Game[SLOT_COUNT];

    public final SaleSlot[] saleSlots = new SaleSlot[SALE_CHART_SLOT_COUNT];

    public int[] recentGameTitleSlotRing = new int[3];

    public int[] activeSaleSlotOrder = new int[128];

    int sortCacheReleasedCount = -1;
    int sortCacheWeekIndex = -1;

    public GameCatalogState() {
        for (int gameSlotIndex = 0; gameSlotIndex < games.length; gameSlotIndex++) {
            games[gameSlotIndex] = new Game();
        }
        for (int saleSlotIndex = 0; saleSlotIndex < saleSlots.length; saleSlotIndex++) {
            saleSlots[saleSlotIndex] = new SaleSlot();
        }
    }

    int gameSlotAtCumulativeSalesSortRank(int sortRank, int releasedCount) {
        int sortCap = releasedCount > SLOT_COUNT ? SLOT_COUNT : releasedCount;
        for (int gameSlotIndex = 0; gameSlotIndex < sortCap; gameSlotIndex++) {
            if (games[gameSlotIndex].cumulativeSalesSortRank == sortRank) {
                return gameSlotIndex;
            }
        }
        return 0;
    }

    int gameSlotAtReleaseWeekSortRank(int sortRank, int releasedCount) {
        int sortCap = releasedCount > SLOT_COUNT ? SLOT_COUNT : releasedCount;
        for (int gameSlotIndex = 0; gameSlotIndex < sortCap; gameSlotIndex++) {
            if (games[gameSlotIndex].releaseWeekSortRank == sortRank) {
                return gameSlotIndex;
            }
        }
        return 0;
    }

    public void invalidateSortCache() {
        sortCacheReleasedCount = -1;
        sortCacheWeekIndex = -1;
    }

    public void refreshSortRanks(int weekIndex) {
        int releasedSortCap = gamesReleasedCount;
        if (releasedSortCap > SLOT_COUNT) {
            releasedSortCap = SLOT_COUNT;
        }
        if (releasedSortCap <= 1) {
            return;
        }
        if (releasedSortCap == sortCacheReleasedCount && weekIndex == sortCacheWeekIndex) {
            return;
        }
        for (int sortInitIndex = 0; sortInitIndex < releasedSortCap; sortInitIndex++) {
            Game sortInitGame = games[sortInitIndex];
            sortInitGame.cumulativeSalesSortRank = sortInitIndex;
            sortInitGame.releaseWeekSortRank = sortInitIndex;
        }
        for (int cumSalesSortOuterIndex = 0; cumSalesSortOuterIndex < releasedSortCap; cumSalesSortOuterIndex++) {
            for (int cumSalesSortInnerIndex = cumSalesSortOuterIndex; cumSalesSortInnerIndex > 0; cumSalesSortInnerIndex--) {
                int slotAtRank = gameSlotAtCumulativeSalesSortRank(cumSalesSortInnerIndex, releasedSortCap);
                int slotAtPrevRank = gameSlotAtCumulativeSalesSortRank(cumSalesSortInnerIndex - 1, releasedSortCap);
                Game slotGame = games[slotAtRank];
                Game prevSlotGame = games[slotAtPrevRank];
                if (slotGame.cumulativeUnitsSold > prevSlotGame.cumulativeUnitsSold) {
                    slotGame.cumulativeSalesSortRank = cumSalesSortInnerIndex - 1;
                    prevSlotGame.cumulativeSalesSortRank = cumSalesSortInnerIndex;
                }
            }
        }
        for (int releaseWeekSortOuterIndex = 0; releaseWeekSortOuterIndex < releasedSortCap; releaseWeekSortOuterIndex++) {
            for (int releaseWeekSortInnerIndex = releaseWeekSortOuterIndex; releaseWeekSortInnerIndex > 0; releaseWeekSortInnerIndex--) {
                int slotAtRank = gameSlotAtReleaseWeekSortRank(releaseWeekSortInnerIndex, releasedSortCap);
                int slotAtPrevRank = gameSlotAtReleaseWeekSortRank(releaseWeekSortInnerIndex - 1, releasedSortCap);
                Game slotGame = games[slotAtRank];
                Game prevSlotGame = games[slotAtPrevRank];
                if (slotGame.releaseWeek > prevSlotGame.releaseWeek) {
                    slotGame.releaseWeekSortRank = releaseWeekSortInnerIndex - 1;
                    prevSlotGame.releaseWeekSortRank = releaseWeekSortInnerIndex;
                }
            }
        }
        sortCacheReleasedCount = releasedSortCap;
        sortCacheWeekIndex = weekIndex;
    }

    public void addSaleSlotHype(int saleSlotIndex, int hypeGain) {
        SaleSlot saleSlot = saleSlots[saleSlotIndex];
        int previousHypeLevel = saleSlot.flags[2];
        saleSlot.flags[2] = saleSlot.flags[2] + hypeGain;
        if (saleSlot.flags[2] >= 20) {
            saleSlot.flags[2] = 20;
        }
        saleSlot.hypePrice = (((saleSlot.flags[2] - previousHypeLevel) + 100) * saleSlot.hypePrice) / 100;
    }

    public void buildCompanyReleaseList(MenuNavigationState menuNav) {
        menuNav.listItemCount = 0;
        for (int releasedGameScanIndex = 0; releasedGameScanIndex < games.length; releasedGameScanIndex++) {
            if (games[releasedGameScanIndex].releaseStatus > 0) {
                menuNav.listItemIds[menuNav.listItemCount++] = releasedGameScanIndex;
            }
        }
        for (int releaseListSortRowIndex = 0; releaseListSortRowIndex < menuNav.listItemCount; releaseListSortRowIndex++) {
            for (int releaseWeekSortInnerIndex = releaseListSortRowIndex; releaseWeekSortInnerIndex > 0
                    && games[menuNav.listItemIds[releaseWeekSortInnerIndex]].releaseWeek
                            > games[menuNav.listItemIds[releaseWeekSortInnerIndex - 1]].releaseWeek;
                    releaseWeekSortInnerIndex--) {
                int releaseWeekSortSwapTemp = menuNav.listItemIds[releaseWeekSortInnerIndex - 1];
                menuNav.listItemIds[releaseWeekSortInnerIndex - 1] = menuNav.listItemIds[releaseWeekSortInnerIndex];
                menuNav.listItemIds[releaseWeekSortInnerIndex] = releaseWeekSortSwapTemp;
            }
        }
    }

    public void readGamesFromSave(DataInputStream in) throws IOException {
        for (int gameIndex = 0; gameIndex < games.length; gameIndex++) {
            Game game = games[gameIndex];
            game.releaseStatus = in.readInt();
            if (game.releaseStatus != 0) {
                game.readPayloadFrom(in);
            }
        }
    }

    public void writeGamesToSave(DataOutputStream out) throws IOException {
        for (int gameIndex = 0; gameIndex < games.length; gameIndex++) {
            Game game = games[gameIndex];
            out.writeInt(game.releaseStatus);
            if (game.releaseStatus != 0) {
                game.writePayloadTo(out);
            }
        }
    }

    public void readSaleSlotsFromSave(DataInputStream in) throws IOException {
        for (int saleSlotIndex = 0; saleSlotIndex < saleSlots.length; saleSlotIndex++) {
            saleSlots[saleSlotIndex].readFromSave(in);
        }
    }

    public void writeSaleSlotsToSave(DataOutputStream out) throws IOException {
        for (int saleSlotIndex = 0; saleSlotIndex < saleSlots.length; saleSlotIndex++) {
            saleSlots[saleSlotIndex].writeToSave(out);
        }
    }

    public void readRecentGameTitleSlotRingFromSave(DataInputStream in) throws IOException {
        for (int recentTitleSlotIndex = 0; recentTitleSlotIndex < recentGameTitleSlotRing.length; recentTitleSlotIndex++) {
            recentGameTitleSlotRing[recentTitleSlotIndex] = in.readInt();
        }
    }

    public void writeRecentGameTitleSlotRingToSave(DataOutputStream out) throws IOException {
        for (int recentTitleSlotIndex = 0; recentTitleSlotIndex < recentGameTitleSlotRing.length; recentTitleSlotIndex++) {
            out.writeInt(recentGameTitleSlotRing[recentTitleSlotIndex]);
        }
    }
}
