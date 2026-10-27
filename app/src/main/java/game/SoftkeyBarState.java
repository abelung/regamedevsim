package game;

import ikar.android.scene.IkarScene;
import runtime.GameRuntime;
import runtime.SoftkeyLabelId;

/** Left/right softkey labels and pause/hub menu layout animation ({@link MenuUiState#softkeyBar}). */
public final class SoftkeyBarState {

    public static final int PAUSE_MENU_MAX_SCALE = 3;

    public static final class PauseMenuLayout {

        public int panelScale;

        public int menuRowAnimScale;

        public void resetPanelScale() {
            panelScale = PAUSE_MENU_MAX_SCALE;
        }

        public void incrementPanelScale() {
            panelScale++;
            if (panelScale > PAUSE_MENU_MAX_SCALE) {
                panelScale = PAUSE_MENU_MAX_SCALE;
            }
        }

        public void resetMenuRowAnim() {
            menuRowAnimScale = PAUSE_MENU_MAX_SCALE;
        }

        public void clearMenuRowAnim() {
            menuRowAnimScale = 0;
        }

        public int advanceMenuRowAnim() {
            int animScale = menuRowAnimScale + 1;
            if (animScale > PAUSE_MENU_MAX_SCALE) {
                animScale = PAUSE_MENU_MAX_SCALE;
            }
            menuRowAnimScale = animScale;
            return animScale;
        }
    }

    public String leftLabel = "";

    public String rightLabel = "";

    public final PauseMenuLayout pauseMenu = new PauseMenuLayout();

    public void updateForCurrentScreen(GameSimulation sim) {
        ScreenNavigationState nav = GameSimulation.screenNav;
        if (shouldPreserveLabelsOnTitleOffice(nav)) {
            return;
        }

        String nextLeftLabel = leftLabel;
        String nextRightLabel = rightLabel;
        if (isOfficeHubSoftkeys(nav)) {
            nextLeftLabel = sk(SoftkeyLabelId.SAVE);
            nextRightLabel = sk(SoftkeyLabelId.MENU);
        } else if (allowsGenericSoftkeyBar(nav)) {
            String[] generic = computeGenericSoftkeys(nav, nextLeftLabel, nextRightLabel);
            nextLeftLabel = generic[0];
            nextRightLabel = generic[1];
        } else if (nav.screenId == ScreenNavigationState.SCREEN_GAME_EXPO_BOOTH) {
            nextLeftLabel = sk(SoftkeyLabelId.OK);
            nextRightLabel = sk(SoftkeyLabelId.BACK);
        } else {
            nextLeftLabel = "";
            nextRightLabel = "";
        }

        commitSoftkeyLabels(sim, nextLeftLabel, nextRightLabel);
    }

    private static String[] computeGenericSoftkeys(
            ScreenNavigationState nav, String currentLeft, String currentRight) {
        String[] out = new String[] {currentLeft, currentRight};
        if (nav.isTutorialPostBoot() && nav.screenId == ScreenNavigationState.SCREEN_OFFICE) {
            applyPostBootOfficeSoftkeys(out);
            return out;
        }

        int boothPhase = GameSimulation.booth.subScreenPhase;
        if (nav.screenId == ScreenNavigationState.SCREEN_STAFF_MENU
                && (boothPhase == 6 || boothPhase == 7)) {
            out[0] = "";
            out[1] = sk(SoftkeyLabelId.CANCEL);
            return out;
        }
        if (nav.screenId == ScreenNavigationState.SCREEN_SEQUEL_PICK && boothPhase == 1) {
            out[0] = sk(SoftkeyLabelId.CANCEL);
            out[1] = sk(SoftkeyLabelId.OK);
            return out;
        }

        out[0] = resolveGenericLeftLabel(nav, boothPhase);
        out[1] = sk(SoftkeyLabelId.BACK);
        return out;
    }

    private static boolean shouldPreserveLabelsOnTitleOffice(ScreenNavigationState nav) {
        IkarScene activeScene = GameTickLoop.getInstance().getActiveScene();
        return activeScene != null && activeScene.getSceneKindId() == 1
                && nav.isTutorialIdle()
                && nav.screenId == ScreenNavigationState.SCREEN_OFFICE
                && nav.isPauseOverlayClosed();
    }

    private static boolean isOfficeHubSoftkeys(ScreenNavigationState nav) {
        return nav.isTutorialIdle()
                && nav.screenId == ScreenNavigationState.SCREEN_OFFICE
                && nav.isPauseOverlayClosed();
    }

    private static boolean allowsGenericSoftkeyBar(ScreenNavigationState nav) {
        if (nav.isTutorialReleaseCutscene() || nav.isTutorialParade()) {
            return false;
        }
        if (nav.screenId == ScreenNavigationState.SCREEN_MESSAGE) {
            return false;
        }
        if (nav.screenId == ScreenNavigationState.SCREEN_CONFIRM
                && GameSimulation.confirm.dialogKind >= 150) {
            return false;
        }
        if (nav.screenId == ScreenNavigationState.SCREEN_DEV_SETUP
                && GameSimulation.devProject.isConsole()) {
            return false;
        }
        switch (nav.screenId) {
        case ScreenNavigationState.SCREEN_RELEASE_CONFIRM:
        case ScreenNavigationState.SCREEN_RELEASE_MESSAGE:
        case ScreenNavigationState.SCREEN_TRAINING_RESULT:
        case ScreenNavigationState.SCREEN_RELEASE_CUTSCENE:
        case ScreenNavigationState.SCREEN_YEAR_STATS:
        case ScreenNavigationState.SCREEN_GAME_EXPO_BOOTH:
        case ScreenNavigationState.SCREEN_EDUCATION_RESULT:
        case ScreenNavigationState.SCREEN_HALL_OF_FAME:
        case ScreenNavigationState.SCREEN_GAME_OVER:
        case ScreenNavigationState.SCREEN_ENDING:
            return false;
        case ScreenNavigationState.SCREEN_TRAINING_POINTS:
            return allowsTrainingPointsSoftkeys();
        case ScreenNavigationState.SCREEN_CONVENTION:
            return GameSimulation.booth.subScreenPhase != 1;
        default:
            return true;
        }
    }

    private static boolean allowsTrainingPointsSoftkeys() {
        int phase = GameSimulation.booth.subScreenPhase;
        if (phase == 0 || phase == 2 || phase == 3 || phase == 4) {
            return false;
        }
        return phase != 1 || GameSimulation.cutsceneOverlay.animTick <= 0;
    }

    private static void applyPostBootOfficeSoftkeys(String[] out) {
        out[0] = sk(SoftkeyLabelId.SITE);
        int taps = GameSimulation.debug.softkeyTapCount;
        if (taps == 5) {
            out[1] = "★";
        } else if (taps == 10) {
            out[1] = "★★";
        } else {
            out[1] = "";
        }
    }

    private static String resolveGenericLeftLabel(ScreenNavigationState nav, int boothPhase) {
        switch (nav.screenId) {
        case ScreenNavigationState.SCREEN_OPTIONS_MENU:
            return sk(SoftkeyLabelId.SITE);
        case ScreenNavigationState.SCREEN_UNLOCK_PICKER:
            return "";
        case ScreenNavigationState.SCREEN_STAFF_MENU:
            return boothPhase == 2 ? sk(SoftkeyLabelId.COMPANY) : "";
        case ScreenNavigationState.SCREEN_STAFF_GALLERY_EDITOR:
            return sk(SoftkeyLabelId.SWITCH);
        case ScreenNavigationState.SCREEN_EDUCATION_SHOP:
            return sk(SoftkeyLabelId.HELP);
        case ScreenNavigationState.SCREEN_CONVENTION:
            return boothPhase == 0 ? sk(SoftkeyLabelId.OK) : "";
        case ScreenNavigationState.SCREEN_JOB_RETRAIN:
            return sk(SoftkeyLabelId.OK);
        case ScreenNavigationState.SCREEN_HOF_EDIT:
            if (GameSimulation.debug.overlaySubMode != 2) {
                return "";
            }
            return GameSimulation.hallOfFameEdit.softkeyMode == 0
                    ? sk(SoftkeyLabelId.RANK)
                    : sk(SoftkeyLabelId.SELF);
        case ScreenNavigationState.SCREEN_OFFICE:
            return nav.isTutorialIdle() && nav.isPauseOverlayOpen() ? sk(SoftkeyLabelId.SITE) : "";
        default:
            return "";
        }
    }

    private void commitSoftkeyLabels(GameSimulation sim, String nextLeftLabel, String nextRightLabel) {
        if (!nextLeftLabel.equals(leftLabel) || !nextRightLabel.equals(rightLabel)) {
            sim.setSoftkeyLabels(nextLeftLabel, nextRightLabel);
        }
        leftLabel = nextLeftLabel;
        rightLabel = nextRightLabel;
    }

    private static String sk(SoftkeyLabelId id) {
        return GameRuntime.softkeyLabel(id);
    }
}
