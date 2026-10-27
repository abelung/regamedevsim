package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Item shop vendor visits and per-project item use counters (save). */
public final class ItemCommerceState {

    public final ItemShopState itemShop = new ItemShopState();

    public final ItemInventoryState itemInventory = new ItemInventoryState();

    public final ItemUseRules useRules = new ItemUseRules(this);

    public void resetUseCounts() {
        itemInventory.resetUseCounts();
    }

    public int calcCatalogPriceMan(int catalogIndex) {
        return itemShop.calcCatalogPriceMan(catalogIndex);
    }

    public int calcUseDevPointCost(int catalogIndex) {
        ItemCatalogEntry catalogEntry = GameSimulation.catalog.itemCatalogEntries[catalogIndex];
        int devPointCostBase = (GameSimulation.economy.totalDevPoints * 20) / 100;
        if (catalogEntry.effectTypeId == 0) {
            return 0;
        }
        int devPointCostRounded = (devPointCostBase / 10) * 10;
        if (devPointCostRounded >= 30) {
            return devPointCostRounded;
        }
        return 30;
    }

    public void clearWeekVisitPending() {
        itemShop.clearWeekStart();
    }

    public void tickAnnualVisitSchedule(int weekIndex, int weekTick, int ticksPerWeek) {
        itemShop.tickAnnualVisitSchedule(weekIndex, weekTick, ticksPerWeek);
    }

    public void tickOfficeVisit() {
        itemShop.tickScheduledVisit();
    }

    public void writeSaveBeforeDevContractBlueprints(DataOutputStream out) throws IOException {
        for (int typeIndex = 0; typeIndex < itemInventory.useCountByTypeId.length; typeIndex++) {
            out.writeInt(itemInventory.useCountByTypeId[typeIndex]);
        }
    }

    public void readSaveBeforeDevContractBlueprints(DataInputStream in) throws IOException {
        for (int typeIndex = 0; typeIndex < itemInventory.useCountByTypeId.length; typeIndex++) {
            itemInventory.useCountByTypeId[typeIndex] = in.readInt();
        }
    }

    public void writeSaveAfterDevContractBlueprints(DataOutputStream out) throws IOException {
        out.writeInt(GameSimulation.catalog.itemCatalogCount);
        for (int itemCatalogIndex = 0; itemCatalogIndex < GameSimulation.catalog.itemCatalogCount; itemCatalogIndex++) {
            out.writeInt(GameSimulation.catalog.itemCatalogEntries[itemCatalogIndex].ownedCount);
        }
    }

    public void readSaveAfterDevContractBlueprints(DataInputStream in) throws IOException {
        GameSimulation.catalog.itemCatalogCount = in.readInt();
        for (int itemCatalogIndex = 0; itemCatalogIndex < GameSimulation.catalog.itemCatalogCount; itemCatalogIndex++) {
            GameSimulation.catalog.itemCatalogEntries[itemCatalogIndex].ownedCount = in.readInt();
        }
    }
}
