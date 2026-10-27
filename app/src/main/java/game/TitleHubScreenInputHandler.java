package game;

import java.util.function.Supplier;

/** Input handling for the staff hub title menu ({@link GameSimulation#SCREEN_TITLE_HUB}). */
final class TitleHubScreenInputHandler {

    private final Supplier<GameSimulation> gameSim;

    TitleHubScreenInputHandler(Supplier<GameSimulation> gameSim) {
        this.gameSim = gameSim;
    }

    void handleInput() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            int prevRowIndex = GameSimulation.menuNav.listRowIndex - 1;
            GameSimulation.menuNav.listRowIndex = prevRowIndex;
            if (prevRowIndex < 0) {
                GameSimulation.menuNav.listRowIndex = ScreenNavigationState.StaffHubMenuRow.LAST.id;
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            int nextRowIndex = GameSimulation.menuNav.listRowIndex + 1;
            GameSimulation.menuNav.listRowIndex = nextRowIndex;
            if (nextRowIndex > ScreenNavigationState.StaffHubMenuRow.LAST.id) {
                GameSimulation.menuNav.listRowIndex = 0;
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL || GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
            GameSimulation.input.holdTickCount = -999;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK || GameSimulation.input.actionCode == GameInputState.INPUT_DOWN) {
            GameSimulation.screenNav.closePauseOverlay();
            switch (GameSimulation.screenNav.staffHubMenuRow()) {
                case TRAINING:
                    GameSimulation.trainingStaffRoster.listCount = 0;
                    for (int deskSlotIndex = 1; deskSlotIndex < GameSimulation.office.staffSlotCount; deskSlotIndex++) {
                        if (GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId >= 0) {
                            int[] trainingStaffRosterIds = GameSimulation.trainingStaffRoster.rosterIds;
                            int trainingStaffWriteIndex = GameSimulation.trainingStaffRoster.listCount;
                            GameSimulation.trainingStaffRoster.listCount = trainingStaffWriteIndex + 1;
                            trainingStaffRosterIds[trainingStaffWriteIndex] = GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId;
                        }
                    }
                    GameSimulation.menuNav.pageIndex = 0;
                    GameSimulation.menuNav.scrollOffset = 0;
                    GameSimulation.menuNav.pickerIndex = 0;
                    GameSimulation.menuNav.listRowIndex = 0;
                    GameSimulation.booth.subScreenPhase = 4;
                    break;
                case STAFF_ASSIGN:
                    GameSimulation.menuNav.listItemCount = 0;
                    for (int deskSlotIndex = 1; deskSlotIndex < GameSimulation.office.staffSlotCount; deskSlotIndex++) {
                        if (GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId >= 0) {
                            int[] menuListItemIds = GameSimulation.menuNav.listItemIds;
                            int menuListWriteIndex = GameSimulation.menuNav.listItemCount;
                            GameSimulation.menuNav.listItemCount = menuListWriteIndex + 1;
                            menuListItemIds[menuListWriteIndex] = deskSlotIndex;
                        }
                    }
                    GameSimulation.menuNav.pickerIndex = 0;
                    GameSimulation.menuNav.listRowIndex = 0;
                    GameSimulation.menuNav.scrollOffset = 0;
                    GameSimulation.booth.subScreenPhase = 0;
                    break;
                case JOB_FAIR:
                    if (GameSimulation.jobFair.visitorCountdown > 0) {
                        gameSim.get().showMessageDialog(GameSimulation.zzData.strings[1430], 0);
                        return;
                    }
                    GameSimulation.menuNav.pageIndex = 0;
                    GameSimulation.menuNav.scrollOffset = 0;
                    GameSimulation.menuNav.pickerIndex = 0;
                    GameSimulation.menuNav.listRowIndex = 0;
                    GameSimulation.jobFair.populateActiveEntryPicker();
                    GameSimulation.booth.subScreenPhase = 6;
                    GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_BOOTH;
                    return;
                case HIRE_FIRE:
                    GameSimulation.menuNav.pageIndex = 0;
                    GameSimulation.menuNav.scrollOffset = 0;
                    GameSimulation.menuNav.pickerIndex = 0;
                    GameSimulation.menuNav.listRowIndex = 0;
                    GameSimulation.booth.subScreenPhase = 1;
                    GameSimulation.jobFair.hireViaJobFairFlag = 0;
                    GameSimulation.menuNav.listItemCount = 0;
                    for (int deskSlotIndex = 1; deskSlotIndex < GameSimulation.office.staffSlotCount; deskSlotIndex++) {
                        if (GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId >= 0) {
                            int[] menuListItemIds = GameSimulation.menuNav.listItemIds;
                            int menuListWriteIndex = GameSimulation.menuNav.listItemCount;
                            GameSimulation.menuNav.listItemCount = menuListWriteIndex + 1;
                            menuListItemIds[menuListWriteIndex] = deskSlotIndex;
                        }
                    }
                    break;
                default:
                    return;
            }
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_STAFF_MENU;
        }
    }
}
