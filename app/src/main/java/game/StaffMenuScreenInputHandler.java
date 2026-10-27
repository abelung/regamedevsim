package game;

import java.util.function.Supplier;

import ikar.android.util.IkarStringUtil;

/** Input handling for staff dev-assign submenus ({@link GameSimulation#SCREEN_STAFF_MENU}). */
final class StaffMenuScreenInputHandler {

    @FunctionalInterface
    interface WrappedPickerNav {
        void advance(int delta, int itemCount);
    }

    @FunctionalInterface
    interface InsufficientFundsConfirm {
        void open(int returnScreenId);
    }

    private final WrappedPickerNav pickerNav;
    private final InsufficientFundsConfirm insufficientFundsConfirm;
    private final Supplier<GameSimulation> gameSim;

    StaffMenuScreenInputHandler(
            WrappedPickerNav pickerNav,
            InsufficientFundsConfirm insufficientFundsConfirm,
            Supplier<GameSimulation> gameSim) {
        this.pickerNav = pickerNav;
        this.insufficientFundsConfirm = insufficientFundsConfirm;
        this.gameSim = gameSim;
    }

    void handleInput() {
        ItemCatalogEntry selectedCatalogItem = GameSimulation.catalog.itemCatalogEntries[GameSimulation.catalog.selectedItemCatalogIndex];
        switch (StaffMenuPhase.fromId(GameSimulation.booth.subScreenPhase)) {
            case JOB_TRAINING:
                handleJobTrainingInput();
                break;
            case FIRE_STAFF:
                handleFireStaffInput();
                break;
            case HIRE_STAFF:
                handleHireStaffInput();
                break;
            case ITEM_SHOP_STAFF:
                handleItemShopStaffInput(selectedCatalogItem);
                break;
            case EDUCATION_STAFF:
                handleEducationStaffInput();
                break;
            case DEV_ASSIGN_PROGRAMMER:
            case DEV_ASSIGN_BUDGET:
            case DEV_ASSIGN_WRITER:
                handleDevAssignInput();
                break;
            case ENGINE_CONTRACT_PICK:
                handleEngineContractPickInput();
                break;
            default:
                break;
        }
        gameSim.get().updateSoftkeyBar();
    }

    private void handlePickerNav(int itemCount) {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN) {
            pickerNav.advance(1, itemCount);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            pickerNav.advance(-1, itemCount);
        }
    }

    private void handleScrollNav(int maxScrollOffset) {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            GameSimulation.menuNav.listRowIndex--;
            if (GameSimulation.menuNav.scrollOffset == 0) {
                if (GameSimulation.menuNav.listRowIndex < 0) {
                    GameSimulation.menuNav.listRowIndex = 0;
                }
            } else if (GameSimulation.menuNav.scrollOffset == 1) {
                if (GameSimulation.menuNav.listRowIndex < 0) {
                    GameSimulation.menuNav.listRowIndex = 0;
                    GameSimulation.menuNav.scrollOffset = 0;
                }
            } else if (GameSimulation.menuNav.scrollOffset == maxScrollOffset && GameSimulation.menuNav.listRowIndex < 0) {
                GameSimulation.menuNav.listRowIndex = 0;
                GameSimulation.menuNav.scrollOffset = maxScrollOffset - 1;
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            GameSimulation.menuNav.listRowIndex++;
            if (GameSimulation.menuNav.scrollOffset == 0) {
                if (GameSimulation.menuNav.listRowIndex > 0) {
                    GameSimulation.menuNav.listRowIndex = 0;
                    GameSimulation.menuNav.scrollOffset++;
                }
            } else if (GameSimulation.menuNav.scrollOffset == 1 && GameSimulation.menuNav.listRowIndex > 0) {
                GameSimulation.menuNav.listRowIndex = 0;
            }
        }
    }

    private void handleHireScrollNav() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            if (GameSimulation.menuNav.scrollOffset == 1) {
                GameSimulation.menuNav.scrollOffset = 0;
                GameSimulation.menuNav.listRowIndex = 0;
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            if (GameSimulation.menuNav.scrollOffset == 0) {
                GameSimulation.menuNav.listRowIndex = 0;
                GameSimulation.menuNav.scrollOffset = 1;
            } else {
                GameSimulation.menuNav.listRowIndex = 0;
            }
        }
    }

    private int countOccupiedStaffSlots() {
        int occupiedStaffCount = 0;
        for (int staffSlotScanIndex = 0; staffSlotScanIndex < GameSimulation.office.staffSlotCount; staffSlotScanIndex++) {
            if (GameSimulation.office.officeDeskAssignments[staffSlotScanIndex].staffRosterId >= 0) {
                occupiedStaffCount++;
            }
        }
        return occupiedStaffCount;
    }

    private void rebuildMenuListFromOccupiedStaffSlots() {
        GameSimulation.menuNav.listItemCount = 0;
        for (int staffSlotIndex = 1; staffSlotIndex < GameSimulation.office.staffSlotCount; staffSlotIndex++) {
            if (GameSimulation.office.officeDeskAssignments[staffSlotIndex].staffRosterId >= 0) {
                int staffMenuWriteIndex = GameSimulation.menuNav.listItemCount;
                GameSimulation.menuNav.listItemCount = staffMenuWriteIndex + 1;
                GameSimulation.menuNav.listItemIds[staffMenuWriteIndex] = staffSlotIndex;
            }
        }
    }
    private void handleJobTrainingInput() {
        if (GameSimulation.simPerf.isDeviceCompatQaProfile() && GameSimulation.input.actionCode == GameInputState.INPUT_OK) {
            for (int jobLevelIndex = 0; jobLevelIndex < 8; jobLevelIndex++) {
                GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobLevelByJobId[jobLevelIndex] = 5;
            }
            GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobId = 6;
        }
        handlePickerNav(GameSimulation.menuNav.listItemCount);
        handleScrollNav(2);
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK && GameSimulation.menuNav.scrollOffset == 0 && GameSimulation.menuNav.listRowIndex == 0) {
            int selectedStaffJobId = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobId;
            int selectedStaffJobLevel = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobLevelByJobId[selectedStaffJobId];
            int jobTrainingCost = GameSimulation.catalog.jobDefinitions[selectedStaffJobId].trainingCostByLevel[selectedStaffJobLevel];
            if (GameSimulation.catalog.jobDefinitions[selectedStaffJobId].trainingCostByLevel.length - 1 <= selectedStaffJobLevel) {
                gameSim.get().showMessageDialog(IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2179], GameSimulation.catalog.jobDefinitions[selectedStaffJobId].title), GameSimulation.screenNav.screenId);
            } else if (GameSimulation.economy.totalDevPoints < jobTrainingCost) {
                gameSim.get().showMessageDialog(GameSimulation.zzData.strings[2180], GameSimulation.screenNav.screenId);
            } else {
                GameSimulation.economy.totalDevPoints -= jobTrainingCost;
                GameSimulation.trainingPoints.trainingResultAnimPhase = 0;
                for (int trainingStatAxisIndex = 0; trainingStatAxisIndex < 4; trainingStatAxisIndex++) {
                    GameSimulation.trainingStaffRoster.lastStatDeltas[trainingStatAxisIndex] = GameSimulation.catalog.jobLevelStatDeltas[GameSimulation.catalog.jobDefinitions[selectedStaffJobId].unlockOfficeTier][selectedStaffJobLevel - 1].statDelta[trainingStatAxisIndex];
                }
                GameSimulation.screenNav.previousScreenId = -1;
                GameSimulation.menuNav.screenStates[19].pickerSnapshot = GameSimulation.menuNav.pickerIndex;
                GameSimulation.cutsceneOverlay.animTick = 1;
                GameSimulation.cutsceneOverlay.step = 0;
                GameSimulation.cutsceneOverlay.ready = 0;
                GameSimulation.menuNav.pickerIndex = 0;
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_TRAINING_RESULT;
            }
        }
    }

    private void handleFireStaffInput() {
        handlePickerNav(GameSimulation.menuNav.listItemCount);
        handleScrollNav(1);
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            if (GameSimulation.jobFair.hireViaJobFairFlag == 1) {
                for (int trainingStaffListIndex = 0; trainingStaffListIndex < GameSimulation.trainingStaffRoster.listCount; trainingStaffListIndex++) {
                    if (GameSimulation.trainingStaffRoster.rosterIds[trainingStaffListIndex] == GameSimulation.jobFair.targetStaffRosterId) {
                        GameSimulation.menuNav.pickerIndex = trainingStaffListIndex;
                    }
                }
                GameSimulation.menuNav.listRowIndex = 0;
                GameSimulation.menuNav.scrollOffset = 0;
                GameSimulation.booth.subScreenPhase = StaffMenuPhase.HIRE_STAFF.id;
                gameSim.get().showMessageDialog(GameSimulation.zzData.strings[2178], 19);
            } else {
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK
                && GameSimulation.input.backKeyHandledFlag == 0
                && (GameSimulation.menuNav.scrollOffset == 0 || GameSimulation.menuNav.scrollOffset == 1)) {
            if (countOccupiedStaffSlots() <= 2) {
                GameSimulation.confirm.returnScreenId = GameSimulation.screenNav.screenId;
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONFIRM;
                GameSimulation.confirm.dialogKind = 7;
            } else {
                GameSimulation.confirm.dialogChoiceIndex = 1;
                GameSimulation.confirm.returnScreenId = GameSimulation.screenNav.screenId;
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONFIRM;
                GameSimulation.confirm.dialogKind = ConfirmDialogKind.HIRE_STAFF.id;
            }
        }
    }

    private void handleHireStaffInput() {
        if (GameSimulation.trainingStaffRoster.listCount > 0) {
            handlePickerNav(GameSimulation.trainingStaffRoster.listCount);
            if (GameSimulation.menuNav.pickerIndex >= GameSimulation.trainingStaffRoster.listCount) {
                GameSimulation.menuNav.pickerIndex = GameSimulation.trainingStaffRoster.listCount - 1;
            } else if (GameSimulation.menuNav.pickerIndex < 0) {
                GameSimulation.menuNav.pickerIndex = 0;
            }
        }
        handleHireScrollNav();
        if (GameSimulation.input.actionCode == GameInputState.INPUT_OK) {
            GameSimulation.menuNav.pageIndex = 0;
            GameSimulation.menuNav.scrollOffset = 0;
            GameSimulation.menuNav.pickerIndex = 0;
            GameSimulation.menuNav.listRowIndex = 0;
            GameSimulation.booth.subScreenPhase = StaffMenuPhase.ENGINE_CONTRACT_PICK.id;
            rebuildMenuListFromOccupiedStaffSlots();
            gameSim.get().showMessageDialog(GameSimulation.zzData.strings[2020], GameSimulation.screenNav.screenId);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            GameSimulation.confirm.dialogChoiceIndex = 0;
            GameSimulation.confirm.returnScreenId = ScreenNavigationState.SCREEN_STAFF_MENU;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONFIRM;
            GameSimulation.confirm.dialogKind = ConfirmDialogKind.RETURN_OFFICE.id;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK) {
            GameSimulation.jobFair.targetStaffRosterId = GameSimulation.office.selectedStaffRosterId;
            if (GameSimulation.office.staffSlotCount <= countOccupiedStaffSlots()) {
                GameSimulation.menuNav.pageIndex = 0;
                GameSimulation.menuNav.scrollOffset = 0;
                GameSimulation.menuNav.pickerIndex = 0;
                GameSimulation.menuNav.listRowIndex = 0;
                GameSimulation.booth.subScreenPhase = StaffMenuPhase.FIRE_STAFF.id;
                GameSimulation.jobFair.hireViaJobFairFlag = 1;
                rebuildMenuListFromOccupiedStaffSlots();
                gameSim.get().showMessageDialog(IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1980], GameSimulation.office.staffMembers[GameSimulation.jobFair.targetStaffRosterId].defaultName), 19);
            } else if (GameSimulation.economy.moneyYenMan < GameSimulation.office.staffMembers[GameSimulation.jobFair.targetStaffRosterId].hireFeeMan) {
                insufficientFundsConfirm.open(GameSimulation.screenNav.screenId);
            } else {
                GameSimulation.economy.addMoney(-GameSimulation.office.staffMembers[GameSimulation.jobFair.targetStaffRosterId].hireFeeMan, 5);
                gameSim.get().runGamePhaseAction(1, GameSimulation.jobFair.targetStaffRosterId);
            }
        }
    }

    private void beginItemShopStaffItemUse(ItemCatalogEntry item) {
        GameSimulation.economy.totalDevPoints -= GameSimulation.calcItemUseDevPointCost(GameSimulation.catalog.selectedItemCatalogIndex);
        GameSimulation.booth.subScreenPhase = StaffMenuPhase.HIRE_STAFF.id;
        GameSimulation.cutsceneOverlay.animTick = 1;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_TRAINING_POINTS;
        GameSimulation.trainingPoints.reviewStatCategoryIndex = item.typeId;
        GameSimulation.trainingPoints.itemUseCutsceneActive = 1;
        int useCount = GameSimulation.items.useRules.recordUse(item);
        for (int bubbleStatIndex = 0; bubbleStatIndex < 5; bubbleStatIndex++) {
            GameSimulation.trainingPoints.trainingBubbles[bubbleStatIndex].statValue = 0;
        }
        if (item.typeId <= 3) {
            if (useCount == 1) {
                GameSimulation.trainingPoints.itemEffectDurationWeeks = GameSimulation.randomInt(4) + 12;
            } else if (useCount == 2) {
                GameSimulation.trainingPoints.itemEffectDurationWeeks = GameSimulation.randomInt(3) + 6;
            } else if (useCount == 3) {
                GameSimulation.trainingPoints.itemEffectDurationWeeks = GameSimulation.randomInt(3) + 3;
            } else {
                GameSimulation.trainingPoints.itemEffectDurationWeeks = GameSimulation.randomInt(3);
            }
            if (item.typeId == 0) {
                if (GameSimulation.catalog.jobDefinitions[GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobId].unlockOfficeTier == 0) {
                    GameSimulation.trainingPoints.itemEffectDurationWeeks = (GameSimulation.trainingPoints.itemEffectDurationWeeks * 150) / 100;
                }
                if (GameSimulation.catalog.jobDefinitions[GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobId].unlockOfficeTier == 4) {
                    GameSimulation.trainingPoints.itemEffectDurationWeeks = (GameSimulation.trainingPoints.itemEffectDurationWeeks * 180) / 100;
                }
            } else if (item.typeId == 1) {
                if (GameSimulation.catalog.jobDefinitions[GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobId].unlockOfficeTier == 1) {
                    GameSimulation.trainingPoints.itemEffectDurationWeeks = (GameSimulation.trainingPoints.itemEffectDurationWeeks * 150) / 100;
                }
                if (GameSimulation.catalog.jobDefinitions[GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobId].unlockOfficeTier == 5) {
                    GameSimulation.trainingPoints.itemEffectDurationWeeks = (GameSimulation.trainingPoints.itemEffectDurationWeeks * 180) / 100;
                }
            } else if (item.typeId == 2) {
                if (GameSimulation.catalog.jobDefinitions[GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobId].unlockOfficeTier == 2) {
                    GameSimulation.trainingPoints.itemEffectDurationWeeks = (GameSimulation.trainingPoints.itemEffectDurationWeeks * 150) / 100;
                }
                if (GameSimulation.catalog.jobDefinitions[GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobId].unlockOfficeTier == 7) {
                    GameSimulation.trainingPoints.itemEffectDurationWeeks = (GameSimulation.trainingPoints.itemEffectDurationWeeks * 180) / 100;
                }
            } else if (item.typeId == 3) {
                if (GameSimulation.catalog.jobDefinitions[GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobId].unlockOfficeTier == 3) {
                    GameSimulation.trainingPoints.itemEffectDurationWeeks = (GameSimulation.trainingPoints.itemEffectDurationWeeks * 150) / 100;
                }
                if (GameSimulation.catalog.jobDefinitions[GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobId].unlockOfficeTier == 7) {
                    GameSimulation.trainingPoints.itemEffectDurationWeeks = (GameSimulation.trainingPoints.itemEffectDurationWeeks * 180) / 100;
                }
            }
            if (GameSimulation.devProject.isEngineUpgrade()) {
                if (GameSimulation.staffDevStats.stats.get(GameSimulation.trainingPoints.reviewStatCategoryIndex) + GameSimulation.trainingPoints.itemEffectDurationWeeks > GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].upgradeStatTargets[GameSimulation.trainingPoints.reviewStatCategoryIndex]) {
                    GameSimulation.trainingPoints.itemEffectDurationWeeks = GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].upgradeStatTargets[GameSimulation.trainingPoints.reviewStatCategoryIndex] - GameSimulation.staffDevStats.stats.get(GameSimulation.trainingPoints.reviewStatCategoryIndex);
                }
            } else if (GameSimulation.devProject.isTraining()) {
                if (GameSimulation.staffDevStats.stats.get(GameSimulation.trainingPoints.reviewStatCategoryIndex) + GameSimulation.trainingPoints.itemEffectDurationWeeks > GameSimulation.devProject.statTargets[GameSimulation.trainingPoints.reviewStatCategoryIndex]) {
                    GameSimulation.trainingPoints.itemEffectDurationWeeks = GameSimulation.devProject.statTargets[GameSimulation.trainingPoints.reviewStatCategoryIndex] - GameSimulation.staffDevStats.stats.get(GameSimulation.trainingPoints.reviewStatCategoryIndex);
                }
            } else if (GameSimulation.staffDevStats.stats.get(GameSimulation.trainingPoints.reviewStatCategoryIndex) + GameSimulation.trainingPoints.itemEffectDurationWeeks > 999) {
                GameSimulation.trainingPoints.itemEffectDurationWeeks = 999 - GameSimulation.staffDevStats.stats.get(GameSimulation.trainingPoints.reviewStatCategoryIndex);
            }
        } else if (item.typeId == 4) {
            int fanStatDrain = 0;
            if (useCount == 1) {
                int fanStatHalf = GameSimulation.staffDevStats.stats.creativity / 2;
                fanStatDrain = fanStatHalf + GameSimulation.randomInt(5);
            } else if (useCount == 2) {
                int fanStatQuarter = GameSimulation.staffDevStats.stats.creativity / 4;
                fanStatDrain = fanStatQuarter + GameSimulation.randomInt(3);
            } else if (useCount == 3) {
                fanStatDrain = GameSimulation.randomInt(3) + 2;
            }
            if (GameSimulation.staffDevStats.stats.creativity < fanStatDrain) {
                fanStatDrain = GameSimulation.staffDevStats.stats.creativity;
            }
            GameSimulation.trainingPoints.itemEffectDurationWeeks = fanStatDrain;
        } else if (item.typeId == 5) {
            int deskBoostPickCount;
            if (useCount == 1) {
                deskBoostPickCount = 2;
            } else if (useCount == 2) {
                deskBoostPickCount = GameSimulation.randomInt(2) + 1;
            } else {
                deskBoostPickCount = GameSimulation.randomInt(2);
            }
            GameSimulation.trainingPoints.itemEffectDurationWeeks = 0;
            for (int deskBoostPickAttempt = 0; deskBoostPickAttempt < deskBoostPickCount; deskBoostPickAttempt++) {
                GameSimulation.menuNav.listItemCount = 0;
                for (int deskStaffSlotIndex = 1; deskStaffSlotIndex < GameSimulation.office.staffSlotCount; deskStaffSlotIndex++) {
                    if (GameSimulation.office.officeDeskAssignments[deskStaffSlotIndex].staffRosterId > 0 && GameSimulation.office.officeDeskAssignments[deskStaffSlotIndex].statBoostUsedFlag == 0) {
                        int deskMenuWriteIndex = GameSimulation.menuNav.listItemCount;
                        GameSimulation.menuNav.listItemCount = deskMenuWriteIndex + 1;
                        GameSimulation.menuNav.listItemIds[deskMenuWriteIndex] = deskStaffSlotIndex;
                    }
                }
                if (GameSimulation.menuNav.listItemCount > 0) {
                    GameSimulation.office.officeDeskAssignments[GameSimulation.menuNav.listItemIds[GameSimulation.randomInt(GameSimulation.menuNav.listItemCount)]].statBoostUsedFlag = 1;
                    GameSimulation.trainingPoints.itemEffectDurationWeeks++;
                }
            }
        }
    }

    private void handleItemShopStaffInput(ItemCatalogEntry selectedCatalogItem) {
        handlePickerNav(GameSimulation.trainingStaffRoster.listCount);
        handleScrollNav(1);
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            GameSimulation.items.useRules.cancelUseSession();
            GameSimulation.menuNav.pickerIndex = GameSimulation.menuNav.screenStates[40].pickerSnapshot;
            GameSimulation.menuNav.scrollOffset = GameSimulation.menuNav.screenStates[40].scrollOffset;
            GameSimulation.booth.subScreenPhase = ItemShopPhase.USE.id;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_ITEM_SHOP;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK) {
            GameSimulation.office.selectedStaffRosterId = GameSimulation.trainingStaffRoster.rosterIds[GameSimulation.menuNav.pickerIndex];
            if (selectedCatalogItem.typeId == 7) {
                GameSimulation.menuNav.retrainJobCount = 0;
                for (int jobTypeIndex = 0; jobTypeIndex < GameSimulation.catalog.jobTypeCount; jobTypeIndex++) {
                    if (GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobId != jobTypeIndex && (GameSimulation.catalog.jobDefinitions[jobTypeIndex].unlockOfficeTier <= 3 || ((GameSimulation.catalog.jobDefinitions[jobTypeIndex].unlockOfficeTier == 4 && GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobLevelByJobId[0] == 5 && GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobLevelByJobId[1] == 5) || ((GameSimulation.catalog.jobDefinitions[jobTypeIndex].unlockOfficeTier == 5 && GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobLevelByJobId[2] == 5 && GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobLevelByJobId[3] == 5) || ((GameSimulation.catalog.jobDefinitions[jobTypeIndex].unlockOfficeTier == 6 && GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobLevelByJobId[4] == 5 && GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobLevelByJobId[5] == 5) || (GameSimulation.catalog.jobDefinitions[jobTypeIndex].unlockOfficeTier == 7 && GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobLevelByJobId[4] == 5 && GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobLevelByJobId[5] == 5 && GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobLevelByJobId[6] == 5)))))) {
                        int retrainJobWriteIndex = GameSimulation.menuNav.retrainJobCount;
                        GameSimulation.menuNav.retrainJobCount = retrainJobWriteIndex + 1;
                        GameSimulation.devProject.assignJobIdOrder[retrainJobWriteIndex] = jobTypeIndex;
                    }
                }
                GameSimulation.menuNav.scrollOffset = 0;
                GameSimulation.menuNav.listRowIndex = 0;
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_JOB_RETRAIN;
            } else {
                beginItemShopStaffItemUse(selectedCatalogItem);
            }
        }
    }

    private void handleEducationStaffInput() {
        if (GameSimulation.simPerf.isDeviceCompatQaProfile() && GameSimulation.input.actionCode == GameInputState.INPUT_OK) {
            for (int baseStatAxisIndex = 0; baseStatAxisIndex < 4; baseStatAxisIndex++) {
                GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].stats.axes[baseStatAxisIndex].basePoints = 400;
            }
        }
        handlePickerNav(GameSimulation.trainingStaffRoster.listCount);
        handleScrollNav(1);
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK) {
            GameSimulation.office.selectedStaffRosterId = GameSimulation.trainingStaffRoster.rosterIds[GameSimulation.menuNav.pickerIndex];
            GameSimulation.menuNav.screenStates[19].pickerSnapshot = GameSimulation.menuNav.pickerIndex;
            GameSimulation.menuNav.screenStates[19].listRowIndex = GameSimulation.menuNav.listRowIndex;
            GameSimulation.menuNav.screenStates[19].scrollOffset = GameSimulation.menuNav.scrollOffset;
            GameSimulation.menuNav.listItemCount = 0;
            for (int educationCourseIndex = 0; educationCourseIndex < GameSimulation.catalog.educationCourseCount; educationCourseIndex++) {
                if (GameSimulation.catalog.educationCourseDefinitions[educationCourseIndex].minOfficeTier <= GameSimulation.sprites.officeSizeTier) {
                    int courseMenuWriteIndex = GameSimulation.menuNav.listItemCount;
                    GameSimulation.menuNav.listItemCount = courseMenuWriteIndex + 1;
                    GameSimulation.menuNav.listItemIds[courseMenuWriteIndex] = educationCourseIndex;
                }
            }
            GameSimulation.menuNav.pageIndex = 0;
            GameSimulation.booth.subScreenPhase = StaffMenuPhase.JOB_TRAINING.id;
            GameSimulation.menuNav.pickerIndex = 0;
            GameSimulation.menuNav.listRowIndex = 0;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONVENTION;
        }
    }

    private void confirmDevAssign(int phase, int specialStaffEntityCount, int[] specialStaffEntityIds) {
        if (StaffMenuPhase.DEV_ASSIGN_PROGRAMMER.matches(phase)) {
            confirmProgrammerAssign(specialStaffEntityCount, specialStaffEntityIds);
        } else if (StaffMenuPhase.DEV_ASSIGN_BUDGET.matches(phase)) {
            confirmBudgetAssign();
        } else if (StaffMenuPhase.DEV_ASSIGN_WRITER.matches(phase)) {
            confirmWriterAssign();
        }
    }

    private void confirmProgrammerAssign(int specialStaffEntityCount, int[] specialStaffEntityIds) {
        int themeCompatRowIndex = GameSimulation.catalog.themeInternalIndexById[GameSimulation.devProject.selectedThemeId];
        int consoleUnlockIndex = GameSimulation.catalog.consoleInternalIndexById[GameSimulation.devProject.selectedConsoleId];
        ThemeConsoleCompatCell themeConsoleUnlockCell =
                GameSimulation.catalog.themeConsoleCompatGrid[themeCompatRowIndex][consoleUnlockIndex];
        themeConsoleUnlockCell.unlocked = (byte) (themeConsoleUnlockCell.unlocked + 1);
        themeConsoleUnlockCell.unlocked = (byte) (themeConsoleUnlockCell.unlocked % 99);
        if (specialStaffEntityCount > 0) {
            int pickedOfficeEntityIndex = specialStaffEntityIds[GameSimulation.randomInt(specialStaffEntityCount)];
            GameSimulation.startOfficeEntityAction(pickedOfficeEntityIndex, 16, 40, 0, 1);
        }
        GameSimulation.devProject.assignedStaffCount++;
        GameSimulation.economy.moneyYenMan += GameSimulation.devProject.currentBudgetMan;
        GameSimulation.economy.addMoney(-GameSimulation.devProject.currentBudgetMan, 0);
        StaffMember selectedStaff = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId];
        ThemeDefinition selectedTheme = GameSimulation.catalog.themeDefinitions[GameSimulation.devProject.selectedThemeId];
        ConsoleDefinition selectedConsole = GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId];
        GameSimulation.economy.addMoney(-selectedStaff.promotionCostMan, 0);
        gameSim.get().triggerGamePhase(2);
        updateSequelMatchKinds();
        openDevAssignBubbleMessage(
                buildProgrammerAssignMessage(selectedTheme, selectedConsole),
                TrainingPointsFocus.PROGRAMMER);
    }

    private void confirmBudgetAssign() {
        StaffMember selectedStaff = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId];
        ConsoleDefinition selectedConsole = GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId];
        applyOutsourceAssignPayment(selectedStaff);
        openDevAssignBubbleMessage(
                buildBudgetAssignMessage(selectedStaff, selectedConsole),
                TrainingPointsFocus.BUDGET);
    }

    private void confirmWriterAssign() {
        StaffMember selectedStaff = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId];
        ConsoleDefinition selectedConsole = GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId];
        applyOutsourceAssignPayment(selectedStaff);
        openDevAssignBubbleMessage(
                buildWriterAssignMessage(selectedStaff, selectedConsole),
                TrainingPointsFocus.WRITER);
    }

    private void applyOutsourceAssignPayment(StaffMember selectedStaff) {
        GameSimulation.economy.addMoney(-selectedStaff.promotionCostMan, 0);
        GameSimulation.devProject.currentBudgetMan += selectedStaff.promotionCostMan;
    }

    private void openDevAssignBubbleMessage(String message, TrainingPointsFocus focus) {
        StaffMember selectedStaff = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId];
        GameSimulation.booth.subScreenPhase = TrainingPointsPhase.CHOICE.id;
        GameSimulation.cutsceneOverlay.animTick = 0;
        GameSimulation.menuNav.pageIndex = focus.id;
        GameSimulation.trainingPoints.reviewStatCategoryIndex = focus.id + 1;
        GameSimulation.trainingPoints.devAssignBubbleGame = true;
        GameSimulation.message.pendingMessageActionId = MessageActionId.TRAINING_POINTS.id;
        gameSim.get().openMessageScreen(message, 43, 1, 14, 4,
                selectedStaff.defaultName, selectedStaff.bodySpriteId, selectedStaff.faceSpriteId);
    }

    private static void updateSequelMatchKinds() {
        GameSimulation.sequelSales.themeMatchKind = SequelReleaseMatchKind.NONE.id;
        GameSimulation.sequelSales.consoleMatchKind = SequelReleaseMatchKind.NONE.id;
        if (GameSimulation.gameCatalog.gamesReleasedCount < 2) {
            return;
        }
        Game firstReleasedGame = GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[0]];
        Game secondReleasedGame = GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[1]];
        if (GameSimulation.devProject.selectedThemeId == firstReleasedGame.themeId
                && GameSimulation.devProject.selectedThemeId == secondReleasedGame.themeId) {
            GameSimulation.sequelSales.themeMatchKind = SequelReleaseMatchKind.BOTH_RELEASES.id;
        } else if (GameSimulation.devProject.selectedThemeId == firstReleasedGame.themeId) {
            GameSimulation.sequelSales.themeMatchKind = SequelReleaseMatchKind.FIRST_RELEASE.id;
        } else if (GameSimulation.devProject.selectedThemeId == secondReleasedGame.themeId) {
            GameSimulation.sequelSales.themeMatchKind = SequelReleaseMatchKind.SECOND_RELEASE.id;
        }
        if (GameSimulation.devProject.selectedConsoleId == firstReleasedGame.consoleId
                && GameSimulation.devProject.selectedConsoleId == secondReleasedGame.consoleId) {
            GameSimulation.sequelSales.consoleMatchKind = SequelReleaseMatchKind.BOTH_RELEASES.id;
        } else if (GameSimulation.devProject.selectedConsoleId == firstReleasedGame.consoleId) {
            GameSimulation.sequelSales.consoleMatchKind = SequelReleaseMatchKind.FIRST_RELEASE.id;
        } else if (GameSimulation.devProject.selectedConsoleId == secondReleasedGame.consoleId) {
            GameSimulation.sequelSales.consoleMatchKind = SequelReleaseMatchKind.SECOND_RELEASE.id;
        }
    }

    private static String buildProgrammerAssignMessage(
            ThemeDefinition selectedTheme, ConsoleDefinition selectedConsole) {
        if (TrainingDifficultyTier.ALSO_BUDGET_AND_WRITER.matches(GameSimulation.trainingPoints.trainingDifficultyTier)) {
            return GameSimulation.zzData.strings[1310];
        }
        if (TrainingDifficultyTier.ALSO_WRITER.matches(GameSimulation.trainingPoints.trainingDifficultyTier)) {
            return IkarStringUtil.formatIndexedPlaceholders(
                    GameSimulation.zzData.strings[1815], selectedConsole.displayName);
        }
        int randomDirectorMessageKind = GameSimulation.randomInt(4);
        if (randomDirectorMessageKind == 0) {
            return IkarStringUtil.formatIndexedPlaceholders(
                    GameSimulation.zzData.strings[1960], selectedTheme.name);
        }
        if (randomDirectorMessageKind == 1) {
            return IkarStringUtil.formatIndexedPlaceholders(
                    GameSimulation.zzData.strings[1962], selectedConsole.displayName);
        }
        if (randomDirectorMessageKind == 2) {
            return IkarStringUtil.formatIndexedPlaceholders(
                    GameSimulation.zzData.strings[1963], selectedTheme.name);
        }
        return IkarStringUtil.formatIndexedPlaceholders(
                GameSimulation.zzData.strings[1965], selectedTheme.name);
    }

    private static String buildBudgetAssignMessage(StaffMember selectedStaff, ConsoleDefinition selectedConsole) {
        if (TrainingDifficultyTier.ALSO_BUDGET_AND_WRITER.matches(GameSimulation.trainingPoints.trainingDifficultyTier)) {
            return GameSimulation.zzData.strings[1311];
        }
        if (TrainingDifficultyTier.ALSO_WRITER.matches(GameSimulation.trainingPoints.trainingDifficultyTier)) {
            return IkarStringUtil.formatIndexedPlaceholders(
                    GameSimulation.zzData.strings[1816], selectedConsole.displayName);
        }
        if (selectedStaff.hireRoleCategory != 0) {
            return IkarStringUtil.formatIndexedPlaceholders(
                    GameSimulation.zzData.strings[1972], selectedConsole.displayName);
        }
        int randomBudgetMessageKind = GameSimulation.randomInt(3);
        if (randomBudgetMessageKind == 0) {
            return IkarStringUtil.formatIndexedPlaceholders(
                    GameSimulation.zzData.strings[1967],
                    GameSimulation.economy.activeCompanyName + "\t" + selectedConsole.displayName);
        }
        if (randomBudgetMessageKind == 1) {
            return IkarStringUtil.formatIndexedPlaceholders(
                    GameSimulation.zzData.strings[1970], selectedConsole.displayName);
        }
        return IkarStringUtil.formatIndexedPlaceholders(
                GameSimulation.zzData.strings[1971], selectedConsole.displayName);
    }

    private static String buildWriterAssignMessage(StaffMember selectedStaff, ConsoleDefinition selectedConsole) {
        if (TrainingDifficultyTier.ALSO_BUDGET_AND_WRITER.matches(GameSimulation.trainingPoints.trainingDifficultyTier)) {
            return GameSimulation.zzData.strings[1312];
        }
        if (TrainingDifficultyTier.ALSO_WRITER.matches(GameSimulation.trainingPoints.trainingDifficultyTier)) {
            return IkarStringUtil.formatIndexedPlaceholders(
                    GameSimulation.zzData.strings[1817], selectedConsole.displayName);
        }
        if (selectedStaff.hireRoleCategory == 0) {
            return IkarStringUtil.formatIndexedPlaceholders(
                    GameSimulation.zzData.strings[1974], selectedConsole.displayName);
        }
        return IkarStringUtil.formatIndexedPlaceholders(
                GameSimulation.zzData.strings[1976], selectedConsole.displayName);
    }

    private void handleDevAssignInput() {
        handleDevAssignScrollInput();
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            handleDevAssignCancel();
            return;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK) {
            handleDevAssignConfirmBack();
        }
    }

    private void handleDevAssignScrollInput() {
        if (GameSimulation.menuNav.scrollOffset == 0) {
            handleDevAssignListNav(GameSimulation.trainingStaffRoster.listCount);
        } else if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            GameSimulation.menuNav.scrollOffset = 0;
            GameSimulation.menuNav.listRowIndex = 0;
        }
    }

    private void handleDevAssignCancel() {
        if (StaffMenuPhase.DEV_ASSIGN_PROGRAMMER.matches(GameSimulation.booth.subScreenPhase)) {
            GameSimulation.economy.moneyYenMan += GameSimulation.devProject.currentBudgetMan;
            GameSimulation.devProject.progress = 0;
            GameSimulation.projectBanner.selectedPage = 0;
            if (GameSimulation.sequelSales.sourceGameIndex == -1) {
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_BUDGET;
            } else {
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_BUDGET_CONFIRM;
            }
        } else {
            GameSimulation.confirm.dialogChoiceIndex = 1;
            GameSimulation.confirm.returnScreenId = GameSimulation.screenNav.screenId;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONFIRM;
            GameSimulation.confirm.dialogKind = ConfirmDialogKind.CANCEL_DEV_PROJECT.id;
        }
    }

    private void handleDevAssignConfirmBack() {
        if (suppressStrayAssignBack()) {
            return;
        }
        GameSimulation.office.selectedStaffRosterId = GameSimulation.trainingStaffRoster.rosterIds[GameSimulation.menuNav.pickerIndex];
        StaffMember pickedStaff = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId];
        if (!canAffordDevAssign(pickedStaff)) {
            insufficientFundsConfirm.open(GameSimulation.screenNav.screenId);
            return;
        }
        int[] specialStaffEntityIds = new int[32];
        int specialStaffEntityCount = collectSpecialStaffEntityIds(specialStaffEntityIds);
        resetAssignTrainingBubbles();
        int assignColumn = GameSimulation.booth.subScreenPhase - StaffMenuPhase.DEV_ASSIGN_FIRST;
        recordDevAssignSelection(assignColumn, GameSimulation.office.selectedStaffRosterId);
        confirmDevAssign(GameSimulation.booth.subScreenPhase, specialStaffEntityCount, specialStaffEntityIds);
    }

    private boolean suppressStrayAssignBack() {
        if (!GameSimulation.trainingPoints.devAssignSuppressConfirmBack) {
            return false;
        }
        GameSimulation.trainingPoints.devAssignSuppressConfirmBack = false;
        GameSimulation.input.actionCode = GameInputState.INPUT_NONE;
        GameSimulation.input.holdTickCount = -999;
        return true;
    }

    private static boolean canAffordDevAssign(StaffMember staff) {
        return staff.promotionCostMan <= 0 || GameSimulation.economy.moneyYenMan >= staff.promotionCostMan;
    }

    private static int collectSpecialStaffEntityIds(int[] specialStaffEntityIds) {
        int specialStaffEntityCount = 0;
        for (int officeEntityIndex = 0; officeEntityIndex < GameSimulation.office.officeEntityHighWater; officeEntityIndex++) {
            OfficeEntity entity = GameSimulation.office.officeEntities[officeEntityIndex];
            if (isSpecialStaffAtDesk(entity)) {
                specialStaffEntityIds[specialStaffEntityCount] = officeEntityIndex;
                specialStaffEntityCount++;
            }
        }
        return specialStaffEntityCount;
    }

    private static boolean isSpecialStaffAtDesk(OfficeEntity entity) {
        return entity.active > 0 && entity.actionTimer == 0 && entity.roleType == 0 && entity.atDeskFlag == 1
                && entity.deskSlot >= 0 && entity.deskSlot <= 8
                && GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[entity.deskSlotIndex].staffRosterId].specialStaffSlot > 0;
    }

    private static void resetAssignTrainingBubbles() {
        for (int bubbleStatIndex = 0; bubbleStatIndex < 5; bubbleStatIndex++) {
            GameSimulation.trainingPoints.trainingBubbles[bubbleStatIndex].statValue = 0;
        }
    }

    private static void recordDevAssignSelection(int assignColumn, int rosterId) {
        GameSimulation.booth.staffAssignGrid[0][assignColumn] = rosterId;
        GameSimulation.devProject.milestoneTimer = 0;
        GameSimulation.trainingPoints.trainingDifficultyTier = TrainingDifficultyTier.NONE.id;
        if (rosterId == GameSimulation.booth.staffAssignGrid[1][assignColumn]
                && rosterId == GameSimulation.booth.staffAssignGrid[2][assignColumn]) {
            GameSimulation.trainingPoints.trainingDifficultyTier = TrainingDifficultyTier.ALSO_BUDGET_AND_WRITER.id;
        } else if (rosterId == GameSimulation.booth.staffAssignGrid[1][assignColumn]) {
            GameSimulation.trainingPoints.trainingDifficultyTier = TrainingDifficultyTier.ALSO_BUDGET.id;
        } else if (rosterId == GameSimulation.booth.staffAssignGrid[2][assignColumn]) {
            GameSimulation.trainingPoints.trainingDifficultyTier = TrainingDifficultyTier.ALSO_WRITER.id;
        }
    }

    private void handleDevAssignListNav(int itemCount) {
        if (itemCount <= 0) {
            return;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN
                || GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            pickerNav.advance(1, itemCount);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            pickerNav.advance(-1, itemCount);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_OK) {
            GameSimulation.menuNav.scrollOffset = 1;
            GameSimulation.menuNav.listRowIndex = 0;
        }
    }

    private void handleEngineContractPickInput() {
        handlePickerNav(GameSimulation.menuNav.listItemCount);
        handleScrollNav(1);
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            GameSimulation.menuNav.pickerIndex = 0;
            GameSimulation.menuNav.listRowIndex = 0;
            GameSimulation.menuNav.scrollOffset = 0;
            GameSimulation.booth.subScreenPhase = StaffMenuPhase.HIRE_STAFF.id;
            gameSim.get().showMessageDialog(GameSimulation.zzData.strings[2178], 19);
        }
    }
}
