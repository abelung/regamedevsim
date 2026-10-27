package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.lang.reflect.Array;

/** Active dev project, picker slots, and training-chair dev progress ({@link DevPipelineState#devProject}). */
public final class DevProjectState {

    public enum DevProjectType {
        GAME(0),
        SEQUEL(1),
        CONSOLE(2),
        ENGINE_UPGRADE(5),
        STAFF_TRAINING(7),
        ADVANCED_TRAINING(8);

        public final int id;

        DevProjectType(int id) {
            this.id = id;
        }

        public boolean matches(int type) {
            return this.id == type;
        }

        public static boolean isGameOrSequel(int type) {
            return GAME.matches(type) || SEQUEL.matches(type);
        }

        public static boolean isAtMostConsoleDev(int type) {
            return type <= CONSOLE.id;
        }

        public static boolean isTraining(int type) {
            return STAFF_TRAINING.matches(type) || ADVANCED_TRAINING.matches(type);
        }

        public static boolean usesStatBubbleDev(int type) {
            return GAME.matches(type) || ENGINE_UPGRADE.matches(type) || isTraining(type);
        }

        public static boolean isGameOrInactive(int type) {
            return type <= GAME.id;
        }
    }

    public static final int SLOT_COUNT = 30;

    public int assignedStaffCount;
    public int currentBudgetMan;
    public int selectedGenreId;
    public int selectedThemeId;
    public int selectedConsoleId;
    public int genreId;
    public int themeId;
    public int consoleId;
    public int progress;
    public int teamSize;
    public int startWeek;
    public int type;
    public int milestoneTimer;
    public int statGainStreakCount;
    public int progressForceTickFlag;
    public int slotCountMax;
    public int activeSlot;
    public int pickerSlotCount;
    public int staffPickerDismissFlag = -1;

    public int progressTarget = 1;

    public final DevProjectSlot[] slots = new DevProjectSlot[SLOT_COUNT];
    public final int[] trainingChairPhaseDurations = new int[7];
    public final int[] consoleMilestoneFlag = new int[7];
    public final int[] statTargets = new int[4];
    public final int[][] trainingChairStatLinks =
            (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 7, 3);
    public final int[] trainingChairStatActive = new int[7];
    public final int[] pickerSlotOrder = new int[SLOT_COUNT];
    public final int[] slotByReleaseIndex = new int[SLOT_COUNT];
    public final int[] assignJobIdOrder = new int[256];

    public DevProjectState() {
        for (int slotIndex = 0; slotIndex < slots.length; slotIndex++) {
            slots[slotIndex] = new DevProjectSlot();
        }
    }

    public boolean isGame() {
        return DevProjectType.GAME.matches(type);
    }

    public boolean isSequel() {
        return DevProjectType.SEQUEL.matches(type);
    }

    public boolean isConsole() {
        return DevProjectType.CONSOLE.matches(type);
    }

    public boolean isEngineUpgrade() {
        return DevProjectType.ENGINE_UPGRADE.matches(type);
    }

    public boolean isStaffTraining() {
        return DevProjectType.STAFF_TRAINING.matches(type);
    }

    public boolean isAdvancedTraining() {
        return DevProjectType.ADVANCED_TRAINING.matches(type);
    }

    public boolean isGameOrSequel() {
        return DevProjectType.isGameOrSequel(type);
    }

    public boolean isAtMostConsole() {
        return DevProjectType.isAtMostConsoleDev(type);
    }

    public boolean isGameOrInactive() {
        return DevProjectType.isGameOrInactive(type);
    }

    public boolean isTraining() {
        return DevProjectType.isTraining(type);
    }

    public boolean usesStatBubble() {
        return DevProjectType.usesStatBubbleDev(type);
    }

    public void setTypeGame() {
        type = DevProjectType.GAME.id;
    }

    public void setTypeEngineUpgrade() {
        type = DevProjectType.ENGINE_UPGRADE.id;
    }

    public void readActiveProjectFieldsFromSave(DataInputStream in) throws IOException {
        for (int trainingPhaseIndex = 0; trainingPhaseIndex < trainingChairPhaseDurations.length; trainingPhaseIndex++) {
            trainingChairPhaseDurations[trainingPhaseIndex] = in.readInt();
        }
        currentBudgetMan = in.readInt();
        selectedGenreId = in.readInt();
        selectedThemeId = in.readInt();
        selectedConsoleId = in.readInt();
        genreId = in.readInt();
        themeId = in.readInt();
        consoleId = in.readInt();
        progress = in.readInt();
        progressTarget = in.readInt();
        teamSize = in.readInt();
        startWeek = in.readInt();
        type = in.readInt();
    }

    public void writeActiveProjectFieldsToSave(DataOutputStream out) throws IOException {
        for (int trainingPhaseIndex = 0; trainingPhaseIndex < trainingChairPhaseDurations.length; trainingPhaseIndex++) {
            out.writeInt(trainingChairPhaseDurations[trainingPhaseIndex]);
        }
        out.writeInt(currentBudgetMan);
        out.writeInt(selectedGenreId);
        out.writeInt(selectedThemeId);
        out.writeInt(selectedConsoleId);
        out.writeInt(genreId);
        out.writeInt(themeId);
        out.writeInt(consoleId);
        out.writeInt(progress);
        out.writeInt(progressTarget);
        out.writeInt(teamSize);
        out.writeInt(startWeek);
        out.writeInt(type);
    }

    public void readMilestoneTimerAndStatTargetsFromSave(DataInputStream in) throws IOException {
        milestoneTimer = in.readInt();
        for (int statTargetIndex = 0; statTargetIndex < statTargets.length; statTargetIndex++) {
            statTargets[statTargetIndex] = in.readInt();
        }
    }

    public void writeMilestoneTimerAndStatTargetsToSave(DataOutputStream out) throws IOException {
        out.writeInt(milestoneTimer);
        for (int statTargetIndex = 0; statTargetIndex < statTargets.length; statTargetIndex++) {
            out.writeInt(statTargets[statTargetIndex]);
        }
    }

    public void readProjectSlotsFromSave(DataInputStream in) throws IOException {
        for (int projectSlotIndex = 0; projectSlotIndex < slots.length; projectSlotIndex++) {
            slots[projectSlotIndex].readFromSave(in);
        }
    }

    public void writeProjectSlotsToSave(DataOutputStream out) throws IOException {
        for (int projectSlotIndex = 0; projectSlotIndex < slots.length; projectSlotIndex++) {
            slots[projectSlotIndex].writeToSave(out);
        }
    }
}
