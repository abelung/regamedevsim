package game;

/** Dev progress milestones that open staff/outsource assign UI ({@link GameSimulation#SCREEN_STAFF_MENU}). */
public final class DevAssignMilestone {

    public static final DevAssignMilestone GRAPHICS_40 = new DevAssignMilestone(
            40,
            7,
            StaffMenuPhase.DEV_ASSIGN_BUDGET.id,
            MessageActionId.TRIGGER_PHASE_7.id,
            "graphics");

    public static final DevAssignMilestone SOUND_80 = new DevAssignMilestone(
            80,
            8,
            StaffMenuPhase.DEV_ASSIGN_WRITER.id,
            MessageActionId.TRIGGER_PHASE_8.id,
            "sound");

    public final int progressPercent;
    public final int assignPhaseId;
    public final int staffMenuBoothPhase;
    public final int messageActionId;
    public final String roleLabel;

    private DevAssignMilestone(
            int progressPercent,
            int assignPhaseId,
            int staffMenuBoothPhase,
            int messageActionId,
            String roleLabel) {
        this.progressPercent = progressPercent;
        this.assignPhaseId = assignPhaseId;
        this.staffMenuBoothPhase = staffMenuBoothPhase;
        this.messageActionId = messageActionId;
        this.roleLabel = roleLabel;
    }

    public static DevAssignMilestone forProgressPercent(int progressPercent) {
        return progressPercent >= SOUND_80.progressPercent ? SOUND_80 : GRAPHICS_40;
    }
}
