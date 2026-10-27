package game;

/** Release cutscene message dismiss actions ({@link ReleaseCutsceneState#releaseCutscenePhase}). */
public enum ReleaseCutscenePhase {
    RETURN_SCREEN(0),
    STAFF_SOCIAL_CHOICE(1),
    OFFICE_UPGRADE(2),
    MASTERPIECE_FOLLOWUP(3),
    DEV_SLOT_PICK(5),
    DEV_BURNOUT_CLEAR(6),
    ITEM_STAT_DRAIN(7),
    ITEM_FAN_DRAIN(8),
    UNKNOWN(-1);

    public final int id;

    ReleaseCutscenePhase(int id) {
        this.id = id;
    }

    public boolean matches(int phase) {
        return this.id == phase;
    }

    public static ReleaseCutscenePhase fromId(int phase) {
        for (ReleaseCutscenePhase value : values()) {
            if (value.id == phase) {
                return value;
            }
        }
        return UNKNOWN;
    }
}
