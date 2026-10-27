package game;

import ikar.android.util.IkarStringUtil;

/** Info-menu market release list, on-sale queries, and hardware platform picker gates ({@link GameMarketState#list}). */
public final class MarketListState {

    public static final int CATALOG_LIST_ITEM_ID_BASE = 1000;

    private static final int STARTER_HARDWARE_WEEK_RANK = 3;

    public boolean isHardwarePlatformSelectable(DevProjectSlot slot) {
        if (slot.slotState != 1 && slot.slotState != 2) {
            return false;
        }
        if (slot.salesEndWeek >= 0 && slot.salesEndWeek <= GameSimulation.clock.weekIndex) {
            return false;
        }
        if (slot.slotState == 2) {
            return slot.salesStartWeek <= GameSimulation.clock.weekIndex;
        }
        int marketWeekGate = GameSimulation.clock.weekIndex;
        if (GameSimulation.gameCatalog.gamesReleasedCount == 0) {
            int starterWeekCap = starterHardwarePlatformWeekCap();
            if (starterWeekCap > marketWeekGate) {
                marketWeekGate = starterWeekCap;
            }
        }
        return slot.salesStartWeek <= marketWeekGate;
    }

    public boolean isProjectSlotOnMarketNow(DevProjectSlot slot) {
        if (slot.slotState != 2) {
            return false;
        }
        if (slot.salesStartWeek > GameSimulation.clock.weekIndex) {
            return false;
        }
        if (slot.salesEndWeek >= 0 && slot.salesEndWeek <= GameSimulation.clock.weekIndex) {
            return false;
        }
        return slot.title != null && !slot.title.isEmpty();
    }

    public boolean isAddHardHardwareMarketSlot(int slotIndex) {
        DevProjectSlot slot = GameSimulation.devProject.slots[slotIndex];
        int releaseIndex = slot.genreId;
        if (releaseIndex < 0 || releaseIndex >= GameSimulation.devProject.slotByReleaseIndex.length) {
            return false;
        }
        return GameSimulation.devProject.slotByReleaseIndex[releaseIndex] == slotIndex;
    }

    public boolean isProjectSlotMarketSoftwareOnSale(int slotIndex) {
        return isProjectSlotOnMarketNow(GameSimulation.devProject.slots[slotIndex])
                && !isAddHardHardwareMarketSlot(slotIndex);
    }

    public boolean isGameCatalogOnSaleNow(Game game) {
        return game.releaseStatus == 2 && game.gameTitle != null && !game.gameTitle.isEmpty();
    }

    public boolean isCatalogListItemId(int listItemId) {
        return listItemId >= CATALOG_LIST_ITEM_ID_BASE;
    }

    public int catalogGameIndexFromListItemId(int listItemId) {
        return listItemId - CATALOG_LIST_ITEM_ID_BASE;
    }

    public int releaseListSortWeek(int listItemId) {
        if (isCatalogListItemId(listItemId)) {
            return GameSimulation.gameCatalog.games[catalogGameIndexFromListItemId(listItemId)].releaseWeek;
        }
        return GameSimulation.devProject.slots[listItemId].salesStartWeek;
    }

    public static int calendarYearFromWeek(int weekIndex) {
        return (weekIndex / 48) + 1;
    }

    public boolean isReleasedInCurrentYear(int releaseWeek) {
        return calendarYearFromWeek(releaseWeek) == calendarYearFromWeek(GameSimulation.clock.weekIndex);
    }

    public int catalogGameChartRank(Game game) {
        return game.salesChartPeakWeek;
    }

    public String formatChartRankLabel(int chartRank) {
        if (chartRank == 0) {
            return GameSimulation.zzData.strings[1067];
        }
        if (chartRank == 31) {
            return GameSimulation.zzData.strings[1068];
        }
        return IkarStringUtil.formatIndexedPlaceholders(
                GameSimulation.zzData.strings[1062], String.valueOf(chartRank));
    }

    public String chartRankLabelForListItemId(int listItemId) {
        if (isCatalogListItemId(listItemId)) {
            return formatChartRankLabel(
                    catalogGameChartRank(
                            GameSimulation.gameCatalog.games[catalogGameIndexFromListItemId(listItemId)]));
        }
        return formatChartRankLabel(0);
    }

    public int salesCountForListItemId(int listItemId) {
        if (isCatalogListItemId(listItemId)) {
            return GameSimulation.gameCatalog.games[catalogGameIndexFromListItemId(listItemId)].cumulativeUnitsSold;
        }
        return GameSimulation.devProject.slots[listItemId].cumulativeSales;
    }

    public void enqueueCompetitorReleaseBanner(int slotIndex) {
        if (isAddHardHardwareMarketSlot(slotIndex)) {
            return;
        }
        DevProjectSlot slot = GameSimulation.devProject.slots[slotIndex];
        if (slot.title == null || slot.title.isEmpty()) {
            return;
        }
        GameSimulation.enqueueScrollingBanner(
                IkarStringUtil.formatIndexedPlaceholders(
                        GameSimulation.zzData.str(ZzDataStringId.COMPETITOR_GAME_RELEASE_BANNER),
                        slot.title + "\t" + GameSimulation.resolveCompanyDisplayName(slot.leadStaffRosterId)));
    }

    public void buildInfoMenuReleaseList() {
        GameSimulation.menuNav.listItemCount = 0;
        for (int gameIndex = 0; gameIndex < GameSimulation.gameCatalog.games.length; gameIndex++) {
            Game game = GameSimulation.gameCatalog.games[gameIndex];
            if (game.releaseStatus > 0 && isReleasedInCurrentYear(game.releaseWeek)) {
                GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.listItemCount++] =
                        CATALOG_LIST_ITEM_ID_BASE + gameIndex;
            }
        }
        for (int slotIndex = 0; slotIndex < GameSimulation.devProject.slotCountMax; slotIndex++) {
            DevProjectSlot slot = GameSimulation.devProject.slots[slotIndex];
            if (slot.slotState >= 2
                    && slot.title != null
                    && !slot.title.isEmpty()
                    && !isAddHardHardwareMarketSlot(slotIndex)
                    && isReleasedInCurrentYear(slot.salesStartWeek)) {
                GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.listItemCount++] = slotIndex;
            }
        }
        for (int sortRowIndex = 0; sortRowIndex < GameSimulation.menuNav.listItemCount; sortRowIndex++) {
            for (int sortInnerIndex = sortRowIndex; sortInnerIndex > 0
                    && releaseListSortWeek(GameSimulation.menuNav.listItemIds[sortInnerIndex])
                            > releaseListSortWeek(GameSimulation.menuNav.listItemIds[sortInnerIndex - 1]);
                    sortInnerIndex--) {
                int swapTemp = GameSimulation.menuNav.listItemIds[sortInnerIndex - 1];
                GameSimulation.menuNav.listItemIds[sortInnerIndex - 1] =
                        GameSimulation.menuNav.listItemIds[sortInnerIndex];
                GameSimulation.menuNav.listItemIds[sortInnerIndex] = swapTemp;
            }
        }
    }

    private int starterHardwarePlatformWeekCap() {
        int[] launchWeeks = new int[GameSimulation.devProject.slotCountMax];
        int launchWeekCount = 0;
        for (int slotIndex = 0; slotIndex < GameSimulation.devProject.slotCountMax; slotIndex++) {
            DevProjectSlot slot = GameSimulation.devProject.slots[slotIndex];
            if (slot.slotState != 1) {
                continue;
            }
            launchWeeks[launchWeekCount++] = slot.salesStartWeek;
        }
        for (int sortOuterIndex = 0; sortOuterIndex < launchWeekCount; sortOuterIndex++) {
            for (int sortInnerIndex = sortOuterIndex; sortInnerIndex > 0; sortInnerIndex--) {
                if (launchWeeks[sortInnerIndex - 1] > launchWeeks[sortInnerIndex]) {
                    int swapWeek = launchWeeks[sortInnerIndex - 1];
                    launchWeeks[sortInnerIndex - 1] = launchWeeks[sortInnerIndex];
                    launchWeeks[sortInnerIndex] = swapWeek;
                }
            }
        }
        if (launchWeekCount <= STARTER_HARDWARE_WEEK_RANK) {
            return launchWeekCount > 0 ? launchWeeks[launchWeekCount - 1] : 0;
        }
        return launchWeeks[STARTER_HARDWARE_WEEK_RANK];
    }
}
