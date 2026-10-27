package game;

/** Shared item-use validation and effects (shop instant use + staff stat-boost flow). */
public final class ItemUseRules {

    public static final char REJECT_NONE = 0;

    public static final char REJECT_INSUFFICIENT_DEV_POINTS = 1;

    public static final char REJECT_STAT_AT_CAP = 2;

    private final ItemCommerceState commerce;

    ItemUseRules(ItemCommerceState commerce) {
        this.commerce = commerce;
    }

    public boolean isInstantUseType(int typeId) {
        return (typeId < 0 || typeId > 5) && typeId != 7;
    }

    public boolean isStaminaRestoreType(int typeId) {
        return typeId == 6;
    }

    public char rejectStatBoostUseReason(ItemCatalogEntry item, int catalogIndex) {
        if (item.typeId <= 5
                && GameSimulation.economy.totalDevPoints < commerce.calcUseDevPointCost(catalogIndex)) {
            return REJECT_INSUFFICIENT_DEV_POINTS;
        }
        if (GameSimulation.devProject.isEngineUpgrade()) {
            if (item.typeId <= 3
                    && GameSimulation.staffDevStats.stats.get(item.typeId)
                            >= GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex]
                                    .upgradeStatTargets[item.typeId]) {
                return REJECT_STAT_AT_CAP;
            }
            if (item.typeId == 4) {
                return REJECT_STAT_AT_CAP;
            }
        } else if (GameSimulation.devProject.isTraining()) {
            if (item.typeId <= 3
                    && GameSimulation.staffDevStats.stats.get(item.typeId)
                            >= GameSimulation.devProject.statTargets[item.typeId]) {
                return REJECT_STAT_AT_CAP;
            }
            if (item.typeId == 4) {
                return REJECT_STAT_AT_CAP;
            }
        }
        return REJECT_NONE;
    }

    public int recordUse(ItemCatalogEntry item) {
        int typeId = item.typeId;
        commerce.itemInventory.useCountByTypeId[typeId] = commerce.itemInventory.useCountByTypeId[typeId] + 1;
        return commerce.itemInventory.useCountByTypeId[typeId];
    }

    public int getUseCount(int typeId) {
        return commerce.itemInventory.useCountByTypeId[typeId];
    }

    public void beginUseSession(int catalogIndex) {
        commerce.itemInventory.activeUseCatalogIndex = catalogIndex;
    }

    public void cancelUseSession() {
        commerce.itemInventory.activeUseCatalogIndex = -1;
    }

    public void consumeOwnedCopyIfReusable(ItemCatalogEntry item) {
        if (item.unlockState == 1 && item.ownedCount > 0) {
            item.ownedCount = item.ownedCount - 1;
        }
    }

    public void completeUseSessionConsume() {
        int catalogIndex = commerce.itemInventory.activeUseCatalogIndex;
        if (catalogIndex < 0 || catalogIndex >= GameSimulation.catalog.itemCatalogCount) {
            return;
        }
        consumeOwnedCopyIfReusable(GameSimulation.catalog.itemCatalogEntries[catalogIndex]);
        commerce.itemInventory.activeUseCatalogIndex = -1;
    }

    public void applyStaminaRestoreAllDesks() {
        for (int deskSlotIndex = 0; deskSlotIndex < GameSimulation.office.staffSlotCount; deskSlotIndex++) {
            int staffRosterId = GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId;
            if (staffRosterId >= 0) {
                StaffMember staff = GameSimulation.office.staffMembers[staffRosterId];
                GameSimulation.office.officeEntities[staff.officeEntityIndex].staminaCurrent = staff.staminaMax;
            }
        }
    }
}
