package game;

/** Company sales catalog, global game market, and sequel sales tracking. */
public final class SalesAnalyticsState {

    public final GameCatalogState gameCatalog = new GameCatalogState();

    public final GameMarketState market = new GameMarketState();

    public final SequelSalesState sequelSales = new SequelSalesState();

    public long totalRevenueMan;

    public int saveBestSellerUnits;

    public void resetForNewGame() {
        gameCatalog.gamesReleasedCount = 0;
        gameCatalog.invalidateSortCache();
        totalRevenueMan = 0;
        saveBestSellerUnits = 0;
    }

    public void resetSaleChartSlots() {
        for (int saleSlotResetIndex = 0; saleSlotResetIndex < gameCatalog.saleSlots.length; saleSlotResetIndex++) {
            gameCatalog.saleSlots[saleSlotResetIndex].gameIndex = -1;
        }
    }

    public void clearSequelSource() {
        sequelSales.sourceGameIndex = -1;
    }

    public int refreshActiveSaleSlotOrder() {
        for (int activeSaleSlotResetIndex = 0; activeSaleSlotResetIndex < gameCatalog.activeSaleSlotOrder.length; activeSaleSlotResetIndex++) {
            gameCatalog.activeSaleSlotOrder[activeSaleSlotResetIndex] = 0;
        }
        int activeSaleSlotCount = 0;
        for (int saleSlotScanIndex = 0; saleSlotScanIndex < gameCatalog.saleSlots.length; saleSlotScanIndex++) {
            if (gameCatalog.saleSlots[saleSlotScanIndex].gameIndex >= 0
                    && gameCatalog.saleSlots[saleSlotScanIndex].gameIndex != 999) {
                gameCatalog.activeSaleSlotOrder[activeSaleSlotCount] = saleSlotScanIndex;
                activeSaleSlotCount++;
            }
        }
        for (int saleSlotSortOuterIndex = 0; saleSlotSortOuterIndex < activeSaleSlotCount; saleSlotSortOuterIndex++) {
            for (int saleSlotSortInnerIndex = saleSlotSortOuterIndex; saleSlotSortInnerIndex > 0
                    && gameCatalog.games[gameCatalog.saleSlots[gameCatalog.activeSaleSlotOrder[saleSlotSortInnerIndex]].gameIndex].releaseWeek
                            > gameCatalog.games[gameCatalog.saleSlots[gameCatalog.activeSaleSlotOrder[saleSlotSortInnerIndex - 1]].gameIndex].releaseWeek;
                    saleSlotSortInnerIndex--) {
                int saleSlotSwapTemp = gameCatalog.activeSaleSlotOrder[saleSlotSortInnerIndex - 1];
                gameCatalog.activeSaleSlotOrder[saleSlotSortInnerIndex - 1] =
                        gameCatalog.activeSaleSlotOrder[saleSlotSortInnerIndex];
                gameCatalog.activeSaleSlotOrder[saleSlotSortInnerIndex] = saleSlotSwapTemp;
            }
        }
        return activeSaleSlotCount;
    }
}
