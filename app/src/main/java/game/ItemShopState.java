package game;

import ikar.android.boot.IkarBootConfig;

/** Item shop vendor visits, catalog menus, and booth-NPC routing ({@link GameSimulation#SCREEN_ITEM_SHOP}). */
public final class ItemShopState {

    public int introRemainingShows;

    public int visitPendingFlag;

    public void clearWeekStart() {
        visitPendingFlag = 0;
    }

    public void tickAnnualVisitSchedule(int weekIndex, int weekTick, int ticksPerWeek) {
        if (weekTick == (ticksPerWeek * 30) / 100
                && (weekIndex / 48) + 1 >= 2
                && ((weekIndex / 4) - ((weekIndex / 48) * 12)) + 1 == 5
                && (weekIndex % 4) + 1 == 1) {
            visitPendingFlag = 1;
        }
    }

    public void tickScheduledVisit() {
        if (visitPendingFlag != 1) {
            return;
        }
        int boothEntityIndex = findIdleBoothVendorEntityIndex();
        if (boothEntityIndex < 0) {
            return;
        }
        applyVendorPortrait(boothEntityIndex);
        dispatchToMidFloor(boothEntityIndex);
        visitPendingFlag = 0;
    }

    public void initBoothStaff() {
        IkarBootConfig.newGameSetupPhase = 13;
        for (int boothStaffSlotPass = 0; boothStaffSlotPass < 2; boothStaffSlotPass++) {
            GameSimulation.menuNav.listItemCount = 0;
            for (int boothCandidateScanIndex = 0;
                    boothCandidateScanIndex < GameSimulation.office.staffRosterSize;
                    boothCandidateScanIndex++) {
                StaffMember candidate = GameSimulation.office.staffMembers[boothCandidateScanIndex];
                if (candidate.employmentStatus == 1 && candidate.hireRoleCategory == 2) {
                    GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.listItemCount] = boothCandidateScanIndex;
                    GameSimulation.menuNav.listItemCount++;
                }
            }
            GameSimulation.office.selectedStaffRosterId =
                    GameSimulation.menuNav.listItemIds[GameSimulation.randomInt(GameSimulation.menuNav.listItemCount)];
            GameSimulation.hireOrFireStaff(0, GameSimulation.office.selectedStaffRosterId, 2);
            StaffMember staffMember = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId];
            staffMember.assignedDeskSlot = 10;
            GameSimulation.booth.staffSlots[boothStaffSlotPass].officeEntityIndex =
                    GameSimulation.office.currentOfficeEntityIndex;
            OfficeEntity officeEntity = GameSimulation.office.officeEntities[GameSimulation.office.currentOfficeEntityIndex];
            officeEntity.boothStaffSlotIndex = boothStaffSlotPass;
            officeEntity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN;
            officeEntity.atDeskFlag = 0;
            GameSimulation.office.setEntityBehavior(
                    GameSimulation.office.currentOfficeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.IDLE);
            officeEntity.walkTargetDesk = OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN;
            OfficeWalkCoordHelper.assignStaffTargetCoords(officeEntity.deskSlot, GameSimulation.office.currentOfficeEntityIndex, 0);
        }
    }

    public void registerVendorPortrait(MessageDialogState message, String[] zzDataStrings) {
        DialogPortraitSlot dialogPortraitSlot = message.dialogPortraitSlots[message.dialogPortraitSlotWriteIndex];
        dialogPortraitSlot.name = zzDataStrings[4];
        dialogPortraitSlot.bodySpriteId = 22;
        dialogPortraitSlot.faceSpriteId = 9;
        message.dialogPortraitSlotWriteIndex++;
    }

    public void populatePurchaseMenu() {
        GameSimulation.menuNav.listItemCount = 0;
        for (int shopItemScanIndex = 0; shopItemScanIndex < GameSimulation.catalog.itemCatalogCount; shopItemScanIndex++) {
            ItemCatalogEntry shopItem = GameSimulation.catalog.itemCatalogEntries[shopItemScanIndex];
            if ((shopItem.unlockState == 0 && shopItem.ownedCount == 0) || shopItem.unlockState == 1) {
                int shopMenuWriteIndex = GameSimulation.menuNav.listItemCount;
                GameSimulation.menuNav.listItemCount = shopMenuWriteIndex + 1;
                GameSimulation.menuNav.listItemIds[shopMenuWriteIndex] = shopItemScanIndex;
            }
        }
    }

    public void populateOwnedMenu() {
        GameSimulation.menuNav.listItemCount = 0;
        for (int itemCatalogIndex = 0; itemCatalogIndex < GameSimulation.catalog.itemCatalogCount; itemCatalogIndex++) {
            ItemCatalogEntry catalogItem = GameSimulation.catalog.itemCatalogEntries[itemCatalogIndex];
            if (catalogItem.ownedCount > 0) {
                int itemMenuWriteIndex = GameSimulation.menuNav.listItemCount;
                GameSimulation.menuNav.listItemCount = itemMenuWriteIndex + 1;
                GameSimulation.menuNav.listItemIds[itemMenuWriteIndex] = itemCatalogIndex;
            }
        }
    }

    public void dispatchIntro(GameSimulation sim) {
        introRemainingShows = 3;
        populatePurchaseMenu();
        GameSimulation.message.dialogPortraitSlotIndex = 0;
        String introMessageText;
        if (GameSimulation.tutorialMilestones.itemShopVendorIntro == 0) {
            GameSimulation.tutorialMilestones.itemShopVendorIntro = 1;
            introMessageText = GameSimulation.zzData.strings[1380];
        } else {
            introMessageText = GameSimulation.zzData.strings[1386];
        }
        DialogPortraitSlot dialogPortraitSlot =
                GameSimulation.message.dialogPortraitSlots[GameSimulation.message.dialogPortraitSlotIndex];
        sim.openMessageScreen(
                introMessageText,
                ScreenNavigationState.SCREEN_ITEM_SHOP,
                1,
                14,
                4,
                dialogPortraitSlot.name,
                dialogPortraitSlot.bodySpriteId,
                dialogPortraitSlot.faceSpriteId);
        GameSimulation.menuNav.pickerIndex = 0;
        GameSimulation.booth.subScreenPhase = ItemShopPhase.PURCHASE.id;
    }

    public int calcCatalogPriceMan(int catalogIndex) {
        ItemCatalogEntry catalogEntry = GameSimulation.catalog.itemCatalogEntries[catalogIndex];
        int baseUnlockCostMan = catalogEntry.unlockCostMan;
        int priceMan = baseUnlockCostMan;
        if (catalogEntry.unlockState == 0) {
            int ownedLockedItemCount = 0;
            for (int itemIndex = 0; itemIndex < GameSimulation.catalog.itemCatalogCount; itemIndex++) {
                ItemCatalogEntry item = GameSimulation.catalog.itemCatalogEntries[itemIndex];
                if (item.unlockState == 0 && item.ownedCount > 0) {
                    ownedLockedItemCount++;
                }
            }
            if (ownedLockedItemCount == 1) {
                priceMan = baseUnlockCostMan + 1000;
            } else if (ownedLockedItemCount == 2) {
                priceMan = baseUnlockCostMan + 2000;
            } else if (ownedLockedItemCount == 3) {
                priceMan = baseUnlockCostMan + 6000;
            } else if (ownedLockedItemCount == 4) {
                priceMan = baseUnlockCostMan + 20000;
            } else if (ownedLockedItemCount == 5) {
                priceMan = baseUnlockCostMan + 48000;
            }
        }
        if (GameSimulation.sprites.officeSizeTier == 1) {
            priceMan += 1500;
        } else if (GameSimulation.sprites.officeSizeTier == 2) {
            priceMan += 5000;
        }
        return priceMan;
    }

    public static int resolveExitWalkNode(OfficeEntity entity) {
        return entity.roleType == 2
                ? OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN
                : OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN;
    }

    public static void dispatchToMidFloor(int officeEntityIndex) {
        OfficeEntity entity = GameSimulation.office.officeEntities[officeEntityIndex];
        entity.atDeskFlag = 0;
        entity.walkStepCount = 0;
        entity.idleAnimTick = 0;
        GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE);
        GameSimulation.office.setEntityBehavior(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.BOOTH_TRAINING);
        entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN;
        entity.walkTargetDesk = OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR;
        OfficeWalkCoordHelper.assignStaffTargetCoords(
                OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN, officeEntityIndex, 0);
        GameSimulation.onStaffArrivedAtTarget(officeEntityIndex);
    }

    public static void dispatchLeaveToBooth(int officeEntityIndex) {
        OfficeEntity entity = GameSimulation.office.officeEntities[officeEntityIndex];
        entity.atDeskFlag = 0;
        entity.walkTargetDesk = resolveExitWalkNode(entity);
        entity.walkStepCount = 0;
        GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE);
        GameSimulation.office.setEntityBehavior(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_SPAWN);
    }

    public boolean debugDispatchVendorVisit() {
        int boothEntityIndex = findIdleBoothVendorEntityIndex();
        if (boothEntityIndex < 0) {
            boothEntityIndex = resetBoothVendorToSpawn();
        }
        if (boothEntityIndex < 0) {
            return false;
        }
        applyVendorPortrait(boothEntityIndex);
        dispatchToMidFloor(boothEntityIndex);
        visitPendingFlag = 0;
        return true;
    }

    private int resetBoothVendorToSpawn() {
        for (int boothStaffSlotIndex = 0; boothStaffSlotIndex < GameSimulation.booth.staffSlots.length; boothStaffSlotIndex++) {
            int entityIndex = GameSimulation.booth.staffSlots[boothStaffSlotIndex].officeEntityIndex;
            if (entityIndex < 0 || entityIndex >= GameSimulation.office.officeEntities.length) {
                continue;
            }
            OfficeEntity entity = GameSimulation.office.officeEntities[entityIndex];
            if (entity.active <= 0 || entity.roleType != 2) {
                continue;
            }
            entity.atDeskFlag = 0;
            entity.walkStepCount = 0;
            entity.idleAnimTick = 0;
            entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN;
            entity.walkTargetDesk = OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN;
            GameSimulation.office.setStaffIdle(entityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE);
            GameSimulation.office.setEntityBehavior(entityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.IDLE);
            OfficeWalkCoordHelper.assignStaffTargetCoords(
                    OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN, entityIndex, 0);
            return entityIndex;
        }
        return -1;
    }

    private int findIdleBoothVendorEntityIndex() {
        for (int boothStaffSpawnScanIndex = 0; boothStaffSpawnScanIndex < 2; boothStaffSpawnScanIndex++) {
            int entityIndex = GameSimulation.booth.staffSlots[boothStaffSpawnScanIndex].officeEntityIndex;
            if (GameSimulation.office.officeEntities[entityIndex].deskSlot
                    == OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN) {
                return entityIndex;
            }
        }
        return -1;
    }

    private void applyVendorPortrait(int boothEntityIndex) {
        OfficeEntity boothEntity = GameSimulation.office.officeEntities[boothEntityIndex];
        StaffMember boothStaff = GameSimulation.office.staffMembers[boothEntity.rosterId];
        DialogPortraitSlot vendorPortrait = GameSimulation.message.dialogPortraitSlots[0];
        boothStaff.defaultName = vendorPortrait.name;
        boothStaff.bodySpriteId = (byte) vendorPortrait.bodySpriteId;
        boothStaff.faceSpriteId = (byte) vendorPortrait.faceSpriteId;
        boothEntity.bodySpriteId = boothStaff.bodySpriteId;
        boothEntity.faceSpriteId = boothStaff.faceSpriteId;
    }
}
