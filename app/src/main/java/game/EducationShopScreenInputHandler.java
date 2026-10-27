package game;

import java.util.function.Supplier;

import ikar.android.util.IkarStringUtil;

/** Input handling for dev monthly budget allocation ({@link GameSimulation#SCREEN_EDUCATION_SHOP}). */
final class EducationShopScreenInputHandler {

    @FunctionalInterface
    interface WrappedMenuRowNav {
        void advance(int delta, int rowCount);
    }

    private final WrappedMenuRowNav wrappedMenuRowNav;
    private final Supplier<GameSimulation> gameSim;

    EducationShopScreenInputHandler(WrappedMenuRowNav wrappedMenuRowNav, Supplier<GameSimulation> gameSim) {
        this.wrappedMenuRowNav = wrappedMenuRowNav;
        this.gameSim = gameSim;
    }

    void handleInput() {
        MonthlyBudgetState budget = GameSimulation.monthlyBudget;
        handleNavigation();
        boolean readyToConfirm = budget.isReadyToConfirm(GameSimulation.menuNav.listRowIndex);
        handleOkOnCategory(budget, readyToConfirm);
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL && !readyToConfirm) {
            cancelToDevBudget();
            return;
        }
        adjustCategoryBudget(budget);
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK
                || (readyToConfirm
                && (GameSimulation.input.actionCode == GameInputState.INPUT_OK
                || GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL))) {
            handleConfirmOrSnapToConfirmRow();
        }
    }

    private void handleNavigation() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            wrappedMenuRowNav.advance(-1, MonthlyBudgetState.EDUCATION_SHOP_ROW_COUNT);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            wrappedMenuRowNav.advance(1, MonthlyBudgetState.EDUCATION_SHOP_ROW_COUNT);
        }
    }

    private void handleOkOnCategory(MonthlyBudgetState budget, boolean readyToConfirm) {
        if (GameSimulation.input.actionCode != GameInputState.INPUT_OK || readyToConfirm) {
            return;
        }
        if (budget.shouldRejectOkOnCategory(GameSimulation.menuNav.listRowIndex)) {
            gameSim.get().showMessageDialog(GameSimulation.zzData.strings[1333], GameSimulation.screenNav.screenId);
        }
    }

    private void cancelToDevBudget() {
        GameSimulation.economy.moneyYenMan += GameSimulation.devProject.currentBudgetMan;
        if (GameSimulation.sequelSales.sourceGameIndex == -1) {
            GameSimulation.menuNav.listRowIndex = 4;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_BUDGET;
        } else {
            GameSimulation.menuNav.listRowIndex = 3;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_BUDGET_CONFIRM;
        }
    }

    private void adjustCategoryBudget(MonthlyBudgetState budget) {
        if (!budget.isCategoryMenuRow(GameSimulation.menuNav.listRowIndex)) {
            return;
        }
        int selectedCategory = GameSimulation.menuNav.listRowIndex;
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN
                || GameSimulation.input.actionCode == GameInputState.INPUT_OK) {
            if (budget.increaseCategory(selectedCategory)) {
                GameSimulation.menuNav.listRowIndex = MonthlyBudgetState.CONFIRM_ROW;
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            budget.decreaseCategory(selectedCategory);
        }
    }

    private void handleConfirmOrSnapToConfirmRow() {
        if (GameSimulation.menuNav.listRowIndex != MonthlyBudgetState.CONFIRM_ROW) {
            GameSimulation.menuNav.listRowIndex = MonthlyBudgetState.CONFIRM_ROW;
            return;
        }
        confirmDevStart();
    }

    private void confirmDevStart() {
        GameSimulation.devProject.progress = 1;
        GameSimulation.devProject.setTypeGame();
        GameSimulation.devContracts.activeContractSlotIndex = 0;
        GameSimulation.devProject.milestoneTimer = 0;
        GameSimulation.staffDevStats.stats.resetAll();
        shiftBoothStaffAssignGrid();
        resetPlayerPerkFlags();
        GameSimulation.devProject.progressTarget = computeDevProgressTarget();
        applyDirectorStatBoosts();
        GameSimulation.devProject.startWeek = GameSimulation.clock.weekIndex;
        GameSimulation.devProject.teamSize = GameSimulation.devProject.assignedStaffCount;
        GameSimulation.devProject.slots[GameSimulation.devProject.selectedGenreId].genreLevel++;
        applyThemeSalesMilestones();
        applyConsoleSalesMilestones();
        GameSimulation.itemInventory.resetUseCounts();
        GameSimulation.projectBanner.selectedPage = 1;
        gameSim.get().showMessageDialog(buildDevStartMessage(), 0);
        GameSimulation.message.pendingMessageActionId = 2;
    }

    private void shiftBoothStaffAssignGrid() {
        for (int boothAssignShiftIndex = 0;
                boothAssignShiftIndex < GameSimulation.booth.staffAssignGrid.length - 1;
                boothAssignShiftIndex++) {
            int destIndex = (GameSimulation.booth.staffAssignGrid.length - boothAssignShiftIndex) - 1;
            int srcIndex = destIndex - 1;
            GameSimulation.booth.staffAssignGrid[destIndex][0] = GameSimulation.booth.staffAssignGrid[srcIndex][0];
            GameSimulation.booth.staffAssignGrid[destIndex][1] = GameSimulation.booth.staffAssignGrid[srcIndex][1];
            GameSimulation.booth.staffAssignGrid[destIndex][2] = GameSimulation.booth.staffAssignGrid[srcIndex][2];
        }
        GameSimulation.booth.staffAssignGrid[0][0] = 0;
        GameSimulation.booth.staffAssignGrid[0][1] = 0;
        GameSimulation.booth.staffAssignGrid[0][2] = 0;
    }

    private void resetPlayerPerkFlags() {
        GameSimulation.perks.playerPerkFlags.clearAll();
        GameSimulation.perks.playerPerkFlags.focusStat = PlayerPerkFlags.FOCUS_STAT_DISABLED;
    }

    private int computeDevProgressTarget() {
        int devProgressFromGenre = GameSimulation.devProject.slots[GameSimulation.devProject.selectedGenreId].genrePoints;
        int devProgressWithTheme = devProgressFromGenre
                + GameSimulation.catalog.themeDefinitions[GameSimulation.devProject.selectedThemeId].genrePointsBonus;
        int devProgressWithConsole = devProgressWithTheme
                + GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId].fanRequirement;
        int devProgressTarget = devProgressWithConsole * 100;
        if (GameSimulation.catalog.selectedDirectorIndex == 1) {
            devProgressTarget = (devProgressTarget * 75) / 100;
        }
        if (GameSimulation.catalog.selectedDirectorIndex == 2) {
            devProgressTarget = (devProgressTarget * 115) / 100;
        }
        return devProgressTarget;
    }

    private void applyDirectorStatBoosts() {
        if (GameSimulation.catalog.selectedDirectorIndex != 4) {
            return;
        }
        for (int directorBoostPassIndex = 0;
                directorBoostPassIndex < GameSimulation.office.staffSlotCount / 2;
                directorBoostPassIndex++) {
            GameSimulation.menuNav.listItemCount = 0;
            for (int deskSlotIndex = 1; deskSlotIndex < GameSimulation.office.staffSlotCount; deskSlotIndex++) {
                if (GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId > 0
                        && GameSimulation.office.officeDeskAssignments[deskSlotIndex].statBoostUsedFlag == 0) {
                    GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.listItemCount++] = deskSlotIndex;
                }
            }
            if (GameSimulation.menuNav.listItemCount > 0) {
                int pickedDeskSlot = GameSimulation.menuNav.listItemIds[
                        GameSimulation.randomInt(GameSimulation.menuNav.listItemCount)];
                GameSimulation.office.officeDeskAssignments[pickedDeskSlot].statBoostUsedFlag = 1;
            }
        }
    }

    private void applyThemeSalesMilestones() {
        ThemeDefinition theme = GameSimulation.catalog.themeDefinitions[GameSimulation.devProject.selectedThemeId];
        if (theme.salesPoints < 10) {
            theme.salesPoints = 10;
            return;
        }
        for (int tierIndex = 0; tierIndex < 3; tierIndex++) {
            if (theme.budgetCategoryByTier[tierIndex] < 0 || theme.salesPoints / 10 > 4) {
                continue;
            }
            theme.salesMilestonePoints += GameSimulation.monthlyBudget.byCategory[theme.budgetCategoryByTier[tierIndex]];
            int threshold = GameSimulation.catalog.themeSalesMilestoneThresholds[theme.salesPoints / 10];
            if (theme.salesMilestonePoints > threshold) {
                theme.salesMilestonePoints = threshold;
            }
        }
    }

    private void applyConsoleSalesMilestones() {
        ConsoleDefinition console = GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId];
        if (console.salesPoints < 10) {
            console.salesPoints = 10;
            return;
        }
        for (int tierIndex = 0; tierIndex < 3; tierIndex++) {
            if (console.budgetCategoryByTier[tierIndex] < 0 || console.salesPoints / 10 > 4) {
                continue;
            }
            console.salesMilestonePoints += GameSimulation.monthlyBudget.byCategory[console.budgetCategoryByTier[tierIndex]];
            int threshold = GameSimulation.catalog.consoleSalesMilestoneThresholds[console.salesPoints / 10];
            if (console.salesMilestonePoints > threshold) {
                console.salesMilestonePoints = threshold;
            }
        }
    }

    private String buildDevStartMessage() {
        if (GameSimulation.sequelSales.sourceGameIndex != -1) {
            return IkarStringUtil.formatIndexedPlaceholders(
                    GameSimulation.zzData.strings[2154],
                    GameSimulation.gameCatalog.games[GameSimulation.sequelSales.sourceGameIndex].gameTitle
                            + "\t"
                            + GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId].displayName
                            + "\t"
                            + GameSimulation.catalog.themeDefinitions[GameSimulation.devProject.selectedThemeId].name);
        }
        if (GameSimulation.gameCatalog.gamesReleasedCount == 0) {
            return GameSimulation.zzData.strings[1334];
        }
        return IkarStringUtil.formatIndexedPlaceholders(
                GameSimulation.zzData.strings[2153],
                (GameSimulation.gameCatalog.gamesReleasedCount + 1)
                        + "\t"
                        + GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId].displayName
                        + "\t"
                        + GameSimulation.catalog.themeDefinitions[GameSimulation.devProject.selectedThemeId].name);
    }
}
