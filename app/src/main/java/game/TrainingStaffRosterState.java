package game;

/** Training / job-fair / dev-assign staff picker roster and last stat deltas ({@link DevPipelineState#trainingStaffRoster}). */
public final class TrainingStaffRosterState {

    public static final int ROSTER_CAPACITY = 64;
    public static final int STAT_DELTA_COUNT = 6;

    public int listCount;

    public final int[] rosterIds = new int[ROSTER_CAPACITY];

    public final int[] lastStatDeltas = new int[STAT_DELTA_COUNT];

    public void clear() {
        listCount = 0;
    }

    public void addRosterId(int rosterId) {
        rosterIds[listCount++] = rosterId;
    }
}
