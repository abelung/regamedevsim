package game;

/** Active dev project, stat bars, training roster, and training-points minigame. */
public final class DevPipelineState {

    public final DevProjectState devProject = new DevProjectState();

    public final StaffDevStatsState staffDevStats = new StaffDevStatsState();

    public final TrainingStaffRosterState trainingStaffRoster = new TrainingStaffRosterState();

    public final TrainingPointsState trainingPoints = new TrainingPointsState();

    public void resetDevProgressStats() {
        devProject.milestoneTimer = 0;
        staffDevStats.stats.resetAll();
    }
}
