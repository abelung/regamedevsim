package game;

/** Game Expo booth, convention visitors, and job-fair recruitment state. */
public final class ExpoRecruitmentState {

    public final BoothState booth = new BoothState();

    public final JobFairState jobFair = new JobFairState();

    public void openHireStaffListSubmenu() {
        GameSimulation.menuNav.pickerIndex = 0;
        GameSimulation.menuNav.listRowIndex = 0;
        GameSimulation.menuNav.scrollOffset = 0;
        booth.subScreenPhase = 2;
    }
}
