package game;

import java.util.function.Supplier;

/** Input for the develop-menu debug action list ({@link ScreenNavigationState#SCREEN_DEVELOP_DEBUG_MENU}). */
final class DevelopDebugMenuInputHandler {

    @FunctionalInterface
    interface WrappedMenuRowNav {
        void advance(int delta, int rowCount);
    }

    private final WrappedMenuRowNav wrappedMenuRowNav;
    private final Supplier<GameSimulation> gameSim;

    DevelopDebugMenuInputHandler(WrappedMenuRowNav wrappedMenuRowNav, Supplier<GameSimulation> gameSim) {
        this.wrappedMenuRowNav = wrappedMenuRowNav;
        this.gameSim = gameSim;
    }

    void handleInput() {
        if (GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_DEVELOP_DEBUG_MENU) {
            return;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            wrappedMenuRowNav.advance(-1, DevelopDebugMenuScreenDrawer.selectableRowsOnCurrentPage());
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            wrappedMenuRowNav.advance(1, DevelopDebugMenuScreenDrawer.selectableRowsOnCurrentPage());
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN) {
            advancePage(1);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            if (GameSimulation.menuNav.pageIndex == 0) {
                resetMenuNav();
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_MAIN_MENU;
                GameSimulation.input.holdTickCount = -999;
                return;
            }
            advancePage(-1);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            resetMenuNav();
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_MAIN_MENU;
            GameSimulation.input.holdTickCount = -999;
            return;
        }
        if (GameSimulation.input.actionCode != GameInputState.INPUT_BACK
                && GameSimulation.input.actionCode != GameInputState.INPUT_OK) {
            return;
        }
        if (DevelopDebugMenuScreenDrawer.isRetailDebugButtonFocused()) {
            DevelopDebugMenuExtraActionHandler.openRetailDebugWindow();
            resetMenuNav();
            GameSimulation.screenNav.closePauseOverlay();
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEBUG;
            GameSimulation.input.actionCode = GameInputState.INPUT_NONE;
            GameSimulation.input.holdTickCount = -999;
            return;
        }
        if (!isSelectionInRange()) {
            return;
        }
        int selectedRowIndex = DevelopDebugMenuScreenDrawer.selectedFlatRowIndex();
        if (!triggerDebugAction(selectedRowIndex)) {
            return;
        }
        resetMenuNav();
        GameSimulation.screenNav.closePauseOverlay();
        GameSimulation.screenNav.screenId = DevelopDebugMenuRegistry.postTriggerScreenId(selectedRowIndex);
        GameSimulation.input.actionCode = GameInputState.INPUT_NONE;
        GameSimulation.input.holdTickCount = -999;
    }

    private static void resetMenuNav() {
        GameSimulation.menuNav.listRowIndex = 0;
        GameSimulation.menuNav.pageIndex = 0;
    }

    private static int rowsOnCurrentPage() {
        return DevelopDebugMenuScreenDrawer.rowsOnCurrentPage();
    }

    private static int lastPageIndex() {
        return DevelopDebugMenuScreenDrawer.pageCount() - 1;
    }

    private static void advancePage(int delta) {
        int nextPageIndex = GameSimulation.menuNav.pageIndex + delta;
        if (nextPageIndex < 0) {
            GameSimulation.menuNav.pageIndex = lastPageIndex();
        } else if (nextPageIndex > lastPageIndex()) {
            GameSimulation.menuNav.pageIndex = 0;
        } else {
            GameSimulation.menuNav.pageIndex = nextPageIndex;
        }
        int maxRowIndex = rowsOnCurrentPage() - 1;
        if (GameSimulation.menuNav.listRowIndex > maxRowIndex
                && !DevelopDebugMenuScreenDrawer.isRetailDebugButtonFocused()) {
            GameSimulation.menuNav.listRowIndex = maxRowIndex;
        }
    }

    private static boolean isSelectionInRange() {
        return DevelopDebugMenuScreenDrawer.selectedFlatRowIndex() < DevelopDebugMenuRegistry.ROW_COUNT;
    }

    private boolean triggerDebugAction(int selectedRowIndex) {
        if (DevelopDebugMenuRegistry.isExtraRow(selectedRowIndex)) {
            return DevelopDebugMenuExtraActionHandler.trigger(
                    DevelopDebugMenuExtraAction.fromRowIndex(selectedRowIndex), gameSim);
        }
        DevelopDebugMenuAction selectedAction = DevelopDebugMenuAction.fromRowIndex(selectedRowIndex);
        if (selectedAction == DevelopDebugMenuAction.ITEM_SHOP_VENDOR) {
            if (!GameSimulation.itemShop.debugDispatchVendorVisit()) {
                gameSim.get().showMessageDialog(noItemShopVendorMessage(), 0);
                return false;
            }
            return true;
        }
        if (selectedAction == DevelopDebugMenuAction.ADD_ONE_MILLION) {
            grantDebugMoney(DevelopDebugMenuAction.DEBUG_GRANT_MONEY_1MLN_MAN);
            return true;
        }
        if (selectedAction == DevelopDebugMenuAction.ADD_TEN_MILLION) {
            grantDebugMoney(DevelopDebugMenuAction.DEBUG_GRANT_MONEY_10MLN_MAN);
            return true;
        }
        if (selectedAction == DevelopDebugMenuAction.ADD_HUNDRED_MILLION) {
            grantDebugMoney(DevelopDebugMenuAction.DEBUG_GRANT_MONEY_100MLN_MAN);
            return true;
        }
        if (selectedAction == DevelopDebugMenuAction.STAFF_MEGA_BURN) {
            if (!gameSim.get().debugTriggerRandomStaffMegaBurn()) {
                gameSim.get().showMessageDialog(noSeatedStaffForBurnMessage(), 0);
                return false;
            }
            return true;
        }
        if (selectedAction == DevelopDebugMenuAction.STAFF_MEGA_BURN_ALL) {
            if (!gameSim.get().debugTriggerAllStaffMegaBurn()) {
                gameSim.get().showMessageDialog(noSeatedStaffForBurnMessage(), 0);
                return false;
            }
            return true;
        }
        if (selectedAction == DevelopDebugMenuAction.STAFF_STAT_IMPROVE) {
            if (!gameSim.get().debugTriggerRandomStaffStatImprovement()) {
                gameSim.get().showMessageDialog(noSeatedStaffForBurnMessage(), 0);
                return false;
            }
            return true;
        }
        if (selectedAction == DevelopDebugMenuAction.ADD_TEN_PROJECT_STATS) {
            if (!gameSim.get().debugAddTenProjectCoreStats()) {
                gameSim.get().showMessageDialog(noActiveDevProjectMessage(), 0);
                return false;
            }
            return true;
        }
        if (selectedAction == DevelopDebugMenuAction.ADD_HUNDRED_DEV_POINTS) {
            grantDebugDevPoints(DevelopDebugMenuAction.DEBUG_GRANT_DEV_POINTS);
            return true;
        }
        if (selectedAction == DevelopDebugMenuAction.ENGINE_CONTRACT_SUCCESS) {
            return triggerEngineContractSuccess();
        }
        if (selectedAction == DevelopDebugMenuAction.ENGINE_CONTRACT_FAIL) {
            return triggerEngineContractFail();
        }
        GameSimulation.events.enqueueGameEvent(
                selectedAction.eventKind, selectedAction.pendingSlotIndex, selectedAction.eventArg);
        return true;
    }

    private boolean triggerEngineContractSuccess() {
        int contractSlotIndex = findActivecontractSlotIndex();
        if (contractSlotIndex < 0) {
            gameSim.get().showMessageDialog(noActiveEngineContractMessage(), 0);
            return false;
        }
        syncActiveEngineContractDevState(contractSlotIndex);
        GameSimulation.staffDevStats.meetEngineUpgradeStatTargets(
                GameSimulation.devContracts.contractSlots[contractSlotIndex]);
        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.DEV_COMPLETE, 0, 0);
        return true;
    }

    private boolean triggerEngineContractFail() {
        int contractSlotIndex = findActivecontractSlotIndex();
        if (contractSlotIndex < 0) {
            gameSim.get().showMessageDialog(noActiveEngineContractMessage(), 0);
            return false;
        }
        syncActiveEngineContractDevState(contractSlotIndex);
        GameSimulation.devContracts.contractSlots[contractSlotIndex].upgradeWeeksRemaining = 0;
        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.ENGINE_CONTRACT_DONE, contractSlotIndex, 0);
        return true;
    }

    private static void syncActiveEngineContractDevState(int contractSlotIndex) {
        GameSimulation.devContracts.activeContractSlotIndex = contractSlotIndex;
        if (!GameSimulation.devProject.isEngineUpgrade()) {
            GameSimulation.devProject.progress = 1;
            GameSimulation.devProject.setTypeEngineUpgrade();
        }
    }

    private static int findActivecontractSlotIndex() {
        if (GameSimulation.devProject.isEngineUpgrade()) {
            int activeUpgradeSlotIndex = GameSimulation.devContracts.activeContractSlotIndex;
            if (activeUpgradeSlotIndex >= 0
                    && activeUpgradeSlotIndex < GameSimulation.devContracts.contractSlots.length
                    && GameSimulation.devContracts.contractSlots[activeUpgradeSlotIndex].slotState == 2) {
                return activeUpgradeSlotIndex;
            }
        }
        for (int contractSlotIndex = 0; contractSlotIndex < GameSimulation.devContracts.contractSlots.length; contractSlotIndex++) {
            if (GameSimulation.devContracts.contractSlots[contractSlotIndex].slotState == 2) {
                return contractSlotIndex;
            }
        }
        return -1;
    }

    private static String noItemShopVendorMessage() {
        return "No item shop vendor available";
    }

    private static String noActiveEngineContractMessage() {
        return "No active engine contract";
    }

    private static String noSeatedStaffForBurnMessage() {
        return "No seated staff available";
    }

    private static String noActiveDevProjectMessage() {
        return "No active dev project";
    }

    private static void grantDebugMoney(int amountMan) {
        GameSimulation.economy.addMoney(amountMan, 0);
        if (GameSimulation.economy.moneyYenMan >= 999999999) {
            GameSimulation.economy.moneyYenMan = 999999999;
        }
    }

    private static void grantDebugDevPoints(int amount) {
        GameSimulation.economy.totalDevPoints += amount;
        if (GameSimulation.economy.totalDevPoints > 999) {
            GameSimulation.economy.totalDevPoints = 999;
        }
    }
}
