package game;

/** Active screen id, pause overlay, tutorial phase, and menu screen constants ({@link MenuUiState#screenNav}). */
public final class ScreenNavigationState {

    public static final int SCREEN_OFFICE = 0;
    public static final int SCREEN_OVERLAY_2 = 2;
    public static final int SCREEN_OVERLAY_4 = 4;
    public static final int SCREEN_TITLE_HUB = 5;
    public static final int SCREEN_OPTIONS_MENU = 6;
    public static final int SCREEN_STAFF_GALLERY_BROWSE = 7;
    public static final int SCREEN_MAIN_MENU = 8;
    public static final int SCREEN_UNLOCK_PICKER = 9;
    public static final int SCREEN_ENGINE_MENU = 11;
    public static final int SCREEN_DEV_BUDGET = 13;
    public static final int SCREEN_MESSAGE = 14;
    public static final int SCREEN_CONFIRM = 15;
    public static final int SCREEN_BOOTH = 16;
    public static final int SCREEN_DEV_SETUP = 17;
    public static final int SCREEN_PAUSE = 18;
    public static final int SCREEN_STAFF_MENU = 19;
    public static final int SCREEN_STAFF_ASSIGN = 20;
    public static final int SCREEN_DEV_SLOT_PICK = 21;
    public static final int SCREEN_RELEASE_CONFIRM = 22;
    public static final int SCREEN_SEQUEL_PICK = 23;
    public static final int SCREEN_RESERVED_24 = 24;
    public static final int SCREEN_RELEASE_MESSAGE = 25;
    public static final int SCREEN_JOB_RETRAIN = 26;
    public static final int SCREEN_TRAINING_RESULT = 27;
    public static final int SCREEN_ENGINE_CONTRACT_LIST = 28;
    public static final int SCREEN_BOOTH_HUB = 29;
    public static final int SCREEN_STAFF_GALLERY_EDITOR = 30;
    public static final int SCREEN_RESERVED_31 = 31;
    public static final int SCREEN_DEV_PICKER = 32;
    public static final int SCREEN_DESK_SWAP = 33;
    public static final int SCREEN_RESERVED_34 = 34;
    public static final int SCREEN_JOB_FAIR_RECRUIT = 35;
    public static final int SCREEN_RELEASE_CUTSCENE = 37;
    public static final int SCREEN_SALES_CHART = 39;
    public static final int SCREEN_ITEM_SHOP = 40;
    public static final int SCREEN_ITEM_USE = 41;
    public static final int SCREEN_ENGINE_CONTRACT_CONFIRM = 42;
    public static final int SCREEN_TRAINING_POINTS = 43;
    public static final int SCREEN_GAME_EXPO_BOOTH = 44;
    public static final int SCREEN_DEV_BUDGET_CONFIRM = 45;
    public static final int SCREEN_CONVENTION = 47;
    public static final int SCREEN_YEAR_STATS = 49;
    public static final int SCREEN_EDUCATION_PICKER = 50;
    public static final int SCREEN_EDUCATION_SHOP = 51;
    public static final int SCREEN_EDUCATION_RESULT = 52;
    public static final int SCREEN_HALL_OF_FAME = 53;
    public static final int SCREEN_CONSOLE_RELEASE = 55;
    public static final int SCREEN_GAME_OVER = 56;
    public static final int SCREEN_ENDING = 57;
    public static final int SCREEN_DEBUG = 99;
    public static final int SCREEN_HOF_EDIT = 100;
    public static final int SCREEN_GOTY = 101;
    public static final int SCREEN_DEVELOP_DEBUG_MENU = 102;

    public static final int PAUSE_MENU_DEVELOP = 0;
    public static final int PAUSE_MENU_STAFF = 1;
    public static final int PAUSE_MENU_MAKE = 2;
    public static final int PAUSE_MENU_INFO = 3;
    public static final int PAUSE_MENU_SYSTEM = 4;
    public static final int PAUSE_MENU_ROW_COUNT = 5;
    public static final int PAUSE_MENU_LAST = PAUSE_MENU_SYSTEM;

    public enum OptionsMenuRow {
        SAVE(0),
        UNLOCK_PICKER(1),
        STAFF_GALLERY(2),
        HOF_EDIT(3),
        EXIT_GAME(4),
        UNKNOWN(-1);

        public static final int ROW_COUNT = 5;
        public static final OptionsMenuRow LAST = EXIT_GAME;

        public final int id;

        OptionsMenuRow(int id) {
            this.id = id;
        }

        public boolean matches(int rowIndex) {
            return this.id == rowIndex;
        }

        public static OptionsMenuRow fromId(int id) {
            for (OptionsMenuRow row : values()) {
                if (row.id == id) {
                    return row;
                }
            }
            return UNKNOWN;
        }
    }

    public enum UnlockPickerMenuRow {
        OFFICE_SPEED(0),
        BGM_VOLUME(1),
        SFX_VOLUME(2),
        VOLUME_KEY_PASSTHROUGH(3),
        UNKNOWN(-1);

        public static final int ROW_COUNT = 4;
        public static final UnlockPickerMenuRow LAST = VOLUME_KEY_PASSTHROUGH;

        public final int id;

        UnlockPickerMenuRow(int id) {
            this.id = id;
        }

        public boolean matches(int rowIndex) {
            return this.id == rowIndex;
        }

        public static UnlockPickerMenuRow fromId(int id) {
            for (UnlockPickerMenuRow row : values()) {
                if (row.id == id) {
                    return row;
                }
            }
            return UNKNOWN;
        }
    }

    public enum StaffHubMenuRow {
        TRAINING(0),
        STAFF_ASSIGN(1),
        JOB_FAIR(2),
        HIRE_FIRE(3),
        UNKNOWN(-1);

        public static final int ROW_COUNT = 4;
        public static final StaffHubMenuRow LAST = HIRE_FIRE;

        public final int id;

        StaffHubMenuRow(int id) {
            this.id = id;
        }

        public boolean matches(int rowIndex) {
            return this.id == rowIndex;
        }

        public static StaffHubMenuRow fromId(int id) {
            for (StaffHubMenuRow row : values()) {
                if (row.id == id) {
                    return row;
                }
            }
            return UNKNOWN;
        }
    }

    public enum DevelopMenuRow {
        NEW_GAME(0),
        ENGINE_CONTRACT(1),
        SEQUEL(2),
        CONSOLE_RELEASE(3),
        DEBUG(4),
        UNKNOWN(-1);

        public final int id;

        DevelopMenuRow(int id) {
            this.id = id;
        }

        public boolean matches(int rowIndex) {
            return this.id == rowIndex;
        }

        public static DevelopMenuRow fromId(int id) {
            for (DevelopMenuRow row : values()) {
                if (row.id == id) {
                    return row;
                }
            }
            return UNKNOWN;
        }
    }

    public enum DevBudgetNewGameMenuRow {
        GENRE(0),
        THEME(1),
        CONSOLE(2),
        DIRECTOR(3),
        CONFIRM(4),
        UNKNOWN(-1);

        public static final int ROW_COUNT = 5;
        public static final DevBudgetNewGameMenuRow LAST = CONFIRM;

        public final int id;

        DevBudgetNewGameMenuRow(int id) {
            this.id = id;
        }

        public boolean matches(int rowIndex) {
            return this.id == rowIndex;
        }

        public static DevBudgetNewGameMenuRow fromId(int id) {
            for (DevBudgetNewGameMenuRow row : values()) {
                if (row.id == id) {
                    return row;
                }
            }
            return UNKNOWN;
        }
    }

    public enum DevBudgetSequelConfirmMenuRow {
        GENRE(0),
        SOURCE(1),
        DIRECTOR(2),
        CONFIRM(3),
        UNKNOWN(-1);

        public static final int ROW_COUNT = 4;
        public static final DevBudgetSequelConfirmMenuRow LAST = CONFIRM;

        public final int id;

        DevBudgetSequelConfirmMenuRow(int id) {
            this.id = id;
        }

        public boolean matches(int rowIndex) {
            return this.id == rowIndex;
        }

        public static DevBudgetSequelConfirmMenuRow fromId(int id) {
            for (DevBudgetSequelConfirmMenuRow row : values()) {
                if (row.id == id) {
                    return row;
                }
            }
            return UNKNOWN;
        }
    }

    public enum InfoMenuRow {
        SALES_HISTORY(0),
        ENGINE_MENU(1),
        STATS_REPORT(2),
        EDUCATION(3),
        RELEASES(4),
        UNKNOWN(-1);

        public static final int ROW_COUNT = 5;
        public static final InfoMenuRow LAST = RELEASES;

        public final int id;

        InfoMenuRow(int id) {
            this.id = id;
        }

        public boolean matches(int rowIndex) {
            return this.id == rowIndex;
        }

        public static InfoMenuRow fromId(int id) {
            for (InfoMenuRow row : values()) {
                if (row.id == id) {
                    return row;
                }
            }
            return UNKNOWN;
        }
    }

    public enum PauseOverlayState {
        CLOSED(0),
        OPEN(1);

        public final int id;

        PauseOverlayState(int id) {
            this.id = id;
        }

        public boolean matches(int state) {
            return this.id == state;
        }
    }

    public enum TutorialPhase {
        IDLE(0),
        RELEASE_CUTSCENE(3),
        PARADE(4),
        POST_BOOT(5),
        UNKNOWN(-1);

        public final int id;

        TutorialPhase(int id) {
            this.id = id;
        }

        public boolean matches(int phase) {
            return this.id == phase;
        }

        public static TutorialPhase fromId(int id) {
            for (TutorialPhase phase : values()) {
                if (phase.id == id) {
                    return phase;
                }
            }
            return UNKNOWN;
        }
    }

    public int screenId;

    public int pauseMenuCursorIndex;

    public int pauseOverlayFlag;

    public int tutorialPhase;

    int previousScreenId = -1;

    int titleTutorialPhaseSnapshot = -1;

    public boolean isTutorialIdle() {
        return TutorialPhase.IDLE.matches(tutorialPhase);
    }

    public boolean isTutorialReleaseCutscene() {
        return TutorialPhase.RELEASE_CUTSCENE.matches(tutorialPhase);
    }

    public boolean isTutorialParade() {
        return TutorialPhase.PARADE.matches(tutorialPhase);
    }

    public boolean isTutorialPostBoot() {
        return TutorialPhase.POST_BOOT.matches(tutorialPhase);
    }

    public void setTutorialIdle() {
        tutorialPhase = TutorialPhase.IDLE.id;
    }

    public void setTutorialReleaseCutscene() {
        tutorialPhase = TutorialPhase.RELEASE_CUTSCENE.id;
    }

    public void setTutorialParade() {
        tutorialPhase = TutorialPhase.PARADE.id;
    }

    public boolean isPauseOverlayClosed() {
        return PauseOverlayState.CLOSED.matches(pauseOverlayFlag);
    }

    public boolean isPauseOverlayOpen() {
        return PauseOverlayState.OPEN.matches(pauseOverlayFlag);
    }

    public void closePauseOverlay() {
        pauseOverlayFlag = PauseOverlayState.CLOSED.id;
    }

    public void openPauseOverlay() {
        pauseOverlayFlag = PauseOverlayState.OPEN.id;
    }

    public boolean isPauseSubmenuScreen(int activeScreenId) {
        switch (activeScreenId) {
        case SCREEN_MAIN_MENU:
        case SCREEN_TITLE_HUB:
        case SCREEN_BOOTH_HUB:
        case SCREEN_PAUSE:
        case SCREEN_OPTIONS_MENU:
            return true;
        default:
            return false;
        }
    }

    public int screenIdForPauseMenuCursor(int pauseMenuRow) {
        switch (pauseMenuRow) {
        case PAUSE_MENU_DEVELOP:
            return SCREEN_MAIN_MENU;
        case PAUSE_MENU_STAFF:
            return SCREEN_TITLE_HUB;
        case PAUSE_MENU_MAKE:
            return SCREEN_BOOTH_HUB;
        case PAUSE_MENU_INFO:
            return SCREEN_PAUSE;
        case PAUSE_MENU_SYSTEM:
            return SCREEN_OPTIONS_MENU;
        default:
            return SCREEN_OFFICE;
        }
    }

    public void applyPauseMenuCursorSelection(int newCursorIndex) {
        pauseMenuCursorIndex = newCursorIndex;
        if (!isPauseOverlayOpen()) {
            return;
        }
        if (screenId == SCREEN_OFFICE) {
            GameSimulation.softkeyBar.pauseMenu.resetMenuRowAnim();
            GameSimulation.menuNav.listRowIndex = 0;
            GameSimulation.viewport.clearMainUiDrawPending();
            GameSimulation.input.backKeyHandledFlag = 1;
            screenId = screenIdForPauseMenuCursor(newCursorIndex);
            return;
        }
        if (!isPauseSubmenuScreen(screenId)) {
            return;
        }
        int targetScreenId = screenIdForPauseMenuCursor(newCursorIndex);
        if (screenId == targetScreenId) {
            return;
        }
        screenId = targetScreenId;
        GameSimulation.menuNav.listRowIndex = 0;
        GameSimulation.viewport.clearMainUiDrawPending();
        GameSimulation.softkeyBar.pauseMenu.resetMenuRowAnim();
    }

    public OptionsMenuRow optionsMenuRow() {
        return OptionsMenuRow.fromId(GameSimulation.menuNav.listRowIndex);
    }

    public UnlockPickerMenuRow unlockPickerMenuRow() {
        return UnlockPickerMenuRow.fromId(GameSimulation.menuNav.listRowIndex);
    }

    public StaffHubMenuRow staffHubMenuRow() {
        return StaffHubMenuRow.fromId(GameSimulation.menuNav.listRowIndex);
    }

    public DevelopMenuRow developMenuRow() {
        return developMenuRowAt(GameSimulation.menuNav.listRowIndex);
    }

    public DevelopMenuRow developMenuRowAt(int listRowIndex) {
        if (RdgsDiag.isEnabled() && listRowIndex == developMenuBaseRowCount()) {
            return DevelopMenuRow.DEBUG;
        }
        return DevelopMenuRow.fromId(listRowIndex);
    }

    public DevBudgetNewGameMenuRow devBudgetNewGameMenuRow() {
        return DevBudgetNewGameMenuRow.fromId(GameSimulation.menuNav.listRowIndex);
    }

    public DevBudgetSequelConfirmMenuRow devBudgetSequelConfirmMenuRow() {
        return DevBudgetSequelConfirmMenuRow.fromId(GameSimulation.menuNav.listRowIndex);
    }

    public InfoMenuRow infoMenuRow() {
        return InfoMenuRow.fromId(GameSimulation.menuNav.listRowIndex);
    }

    private int developMenuBaseRowCount() {
        if (GameSimulation.sprites.officeSizeTier >= 2) {
            return 4;
        }
        return GameSimulation.economy.masterpieceGameCount > 0 ? 3 : 2;
    }

    public int developMenuVisibleRowCount() {
        return developMenuBaseRowCount() + (RdgsDiag.isEnabled() ? 1 : 0);
    }

    public int devBudgetMenuRowCount() {
        return screenId == SCREEN_DEV_BUDGET
                ? DevBudgetNewGameMenuRow.ROW_COUNT
                : DevBudgetSequelConfirmMenuRow.ROW_COUNT;
    }

}
