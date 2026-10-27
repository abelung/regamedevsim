package game;

import java.util.function.Supplier;

/** Input handling for the education course picker ({@link GameSimulation#SCREEN_CONVENTION}). */
final class ConventionScreenInputHandler {

    private static final int TRAINING_CUTSCENE_PHASE = 1;

    @FunctionalInterface
    interface BoothGridNav {
        void advance();
    }

    @FunctionalInterface
    interface BoothSelectionCheck {
        boolean inRange();
    }

    @FunctionalInterface
    interface BoothSelectionId {
        int selectedItemId();
    }

    @FunctionalInterface
    interface InsufficientFundsConfirm {
        void open(int returnScreenId);
    }

    private final BoothGridNav boothGridNav;
    private final BoothSelectionCheck boothSelectionCheck;
    private final BoothSelectionId boothSelectionId;
    private final InsufficientFundsConfirm insufficientFundsConfirm;
    private final Supplier<GameSimulation> gameSim;

    ConventionScreenInputHandler(
            BoothGridNav boothGridNav,
            BoothSelectionCheck boothSelectionCheck,
            BoothSelectionId boothSelectionId,
            InsufficientFundsConfirm insufficientFundsConfirm,
            Supplier<GameSimulation> gameSim) {
        this.boothGridNav = boothGridNav;
        this.boothSelectionCheck = boothSelectionCheck;
        this.boothSelectionId = boothSelectionId;
        this.insufficientFundsConfirm = insufficientFundsConfirm;
        this.gameSim = gameSim;
    }

    void handleInput() {
        if (GameSimulation.booth.subScreenPhase != 0) {
            handleTrainingCutsceneInput();
            return;
        }
        boothGridNav.advance();
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            cancelToStaffMenu();
        }
        if ((GameSimulation.input.actionCode == GameInputState.INPUT_BACK
                || GameSimulation.input.actionCode == GameInputState.INPUT_OK)
                && boothSelectionCheck.inRange()) {
            confirmEducationCourse();
        }
    }

    private void handleTrainingCutsceneInput() {
        if (GameSimulation.booth.subScreenPhase != TRAINING_CUTSCENE_PHASE
                || GameSimulation.input.actionCode != GameInputState.INPUT_BACK
                || GameSimulation.cutsceneOverlay.ready != 1) {
            return;
        }
        GameSimulation.cutsceneOverlay.ready = 0;
        GameSimulation.booth.subScreenPhase = 0;
        applyTrainingStatDeltas();
        applyTrainingStaminaCost();
    }

    private void applyTrainingStatDeltas() {
        StaffMember staff = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId];
        for (int trainedStatSlotIndex = 0; trainedStatSlotIndex < 4; trainedStatSlotIndex++) {
            staff.stats.axes[trainedStatSlotIndex].trainedPoints =
                    staff.stats.axes[trainedStatSlotIndex].trainedPoints
                            + GameSimulation.trainingStaffRoster.lastStatDeltas[trainedStatSlotIndex];
        }
    }

    private void applyTrainingStaminaCost() {
        StaffMember staff = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId];
        OfficeEntity officeEntity = GameSimulation.office.officeEntities[staff.officeEntityIndex];
        int staminaCost = GameSimulation.catalog.educationCourseDefinitions[GameSimulation.catalog.selectedEducationCourseIndex]
                .statEffects[4].delta;
        officeEntity.staminaCurrent -= staminaCost;
        if (officeEntity.staminaCurrent <= 0) {
            officeEntity.staminaCurrent = 0;
        }
    }

    private void cancelToStaffMenu() {
        ScreenMenuState staffMenuState = GameSimulation.menuNav.screenStates[ScreenNavigationState.SCREEN_STAFF_MENU];
        GameSimulation.menuNav.pickerIndex = staffMenuState.pickerSnapshot;
        GameSimulation.menuNav.listRowIndex = staffMenuState.listRowIndex;
        GameSimulation.menuNav.scrollOffset = staffMenuState.scrollOffset;
        GameSimulation.booth.subScreenPhase = StaffMenuPhase.EDUCATION_STAFF.id;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_STAFF_MENU;
    }

    private void confirmEducationCourse() {
        GameSimulation.catalog.selectedEducationCourseIndex = boothSelectionId.selectedItemId();
        EducationCourseDefinition course =
                GameSimulation.catalog.educationCourseDefinitions[GameSimulation.catalog.selectedEducationCourseIndex];
        if (GameSimulation.economy.moneyYenMan < course.costMan) {
            insufficientFundsConfirm.open(GameSimulation.screenNav.screenId);
            return;
        }
        StaffMember staff = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId];
        if (GameSimulation.office.officeEntities[staff.officeEntityIndex].staminaCurrent <= 20) {
            gameSim.get().openMessageScreen(
                    GameSimulation.zzData.strings[1440],
                    GameSimulation.screenNav.screenId,
                    1,
                    14,
                    4,
                    staff.defaultName,
                    staff.bodySpriteId,
                    staff.faceSpriteId);
            return;
        }
        unlockConsolesForCourse(staff, course);
        GameSimulation.announceNextConsoleUnlock();
        GameSimulation.trainingPoints.trainingResultAnimPhase = 0;
        GameSimulation.economy.addMoney(-course.costMan, 6);
        GameSimulation.screenNav.previousScreenId = -1;
        int educationSuccessRoll = GameSimulation.randomInt(100);
        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.EDUCATION_COURSE_ATTEMPTS.index]++;
        rollTrainingSuccess(staff, course);
        computeTrainingStatDeltas(staff, course, educationSuccessRoll);
        GameSimulation.booth.subScreenPhase = TRAINING_CUTSCENE_PHASE;
        GameSimulation.cutsceneOverlay.animTick = 0;
        GameSimulation.cutsceneOverlay.step = 0;
    }

    private void unlockConsolesForCourse(StaffMember staff, EducationCourseDefinition course) {
        GameSimulation.scrollingBanner.educationConsoleUnlockBannerText = "";
        for (int consoleUnlockIndex = 0; consoleUnlockIndex < GameSimulation.catalog.internalConsoleCount; consoleUnlockIndex++) {
            ConsoleDefinition console = GameSimulation.catalog.consoleDefinitions[consoleUnlockIndex];
            if (console.unlockState != 0
                    || console.educationUnlockReq[0] < 0
                    || course.externalId != console.educationUnlockReq[0]
                    || console.educationUnlockReq[1] != staff.jobId
                    || console.educationUnlockReq[2] > staff.jobLevelByJobId[staff.jobId]) {
                continue;
            }
            console.unlockState = 1;
        }
    }

    private void rollTrainingSuccess(StaffMember staff, EducationCourseDefinition course) {
        if (!GameSimulation.scrollingBanner.educationConsoleUnlockBannerText.equals("")
                || course.externalId == 8
                || staff.trainingStaminaRemaining <= 0) {
            return;
        }
        int attemptCount = GameSimulation.perks.perkCounterFlags[PerkCounterSlot.EDUCATION_COURSE_ATTEMPTS.index];
        if (GameSimulation.randomInt(course.successRollMax) != 0 && attemptCount != 3) {
            return;
        }
        staff.trainingStaminaRemaining--;
        GameSimulation.trainingPoints.trainingResultAnimPhase = 1;
    }

    private void computeTrainingStatDeltas(StaffMember staff, EducationCourseDefinition course, int educationSuccessRoll) {
        for (int statSlotIndex = 0; statSlotIndex < 4; statSlotIndex++) {
            int statDeltaPoints = trainingStatDeltaForSlot(staff, course, statSlotIndex, educationSuccessRoll);
            if (staff.stats.axes[statSlotIndex].trainedPoints + statDeltaPoints > 999) {
                statDeltaPoints = 999 - staff.stats.axes[statSlotIndex].trainedPoints;
            }
            int trainedStatPointsAfter = GameSimulation.calcStaffStatPoints(
                    GameSimulation.office.selectedStaffRosterId,
                    statSlotIndex,
                    staff.jobId,
                    statDeltaPoints);
            GameSimulation.trainingStaffRoster.lastStatDeltas[statSlotIndex] = trainedStatPointsAfter
                    - GameSimulation.calcStaffStatPointsSimple(
                            GameSimulation.office.selectedStaffRosterId,
                            statSlotIndex,
                            staff.jobId);
        }
    }

    private int trainingStatDeltaForSlot(
            StaffMember staff,
            EducationCourseDefinition course,
            int statSlotIndex,
            int educationSuccessRoll) {
        if (course.externalId == 8) {
            if (educationSuccessRoll <= 30) {
                return (-course.statEffects[statSlotIndex].delta) * 3;
            }
            return 0;
        }
        if (GameSimulation.trainingPoints.trainingResultAnimPhase != 0) {
            return course.statEffects[statSlotIndex].delta * 3;
        }
        if (staff.stats.axes[statSlotIndex].trainedPoints < course.statEffects[statSlotIndex].cap) {
            return course.statEffects[statSlotIndex].delta;
        }
        return 0;
    }
}
