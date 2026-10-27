package game;

/** Desk swap two-step selection ({@link CutsceneOverlayState#animTick} on {@link GameSimulation#SCREEN_DESK_SWAP}). */
public enum DeskSwapSelectPhase {
    PRIMARY(0),
    SECONDARY(1),
    UNKNOWN(-1);

    public final int id;

    DeskSwapSelectPhase(int id) {
        this.id = id;
    }

    public boolean matches(int phase) {
        return this.id == phase;
    }

    public static DeskSwapSelectPhase fromId(int phase) {
        for (DeskSwapSelectPhase value : values()) {
            if (value.id == phase) {
                return value;
            }
        }
        return UNKNOWN;
    }
}
