package game;

/** Dev slot picker sub-phases ({@link BoothState#subScreenPhase} on {@link GameSimulation#SCREEN_DEV_SLOT_PICK}). */
public enum DevSlotPickPhase {
    NEW_GAME(0),
    DEV_PICKER_RETURN(1),
    SEQUEL_BUDGET(2),
    OFFICE_ONLY(3),
    UNKNOWN(-1);

    public final int id;

    DevSlotPickPhase(int id) {
        this.id = id;
    }

    public boolean matches(int phase) {
        return this.id == phase;
    }

    public static DevSlotPickPhase fromId(int phase) {
        for (DevSlotPickPhase value : values()) {
            if (value.id == phase) {
                return value;
            }
        }
        return UNKNOWN;
    }
}
