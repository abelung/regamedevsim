package game;

/** Staff menu sub-phases ({@link BoothState#subScreenPhase} on {@link GameSimulation#SCREEN_STAFF_MENU}). */
public enum StaffMenuPhase {
    JOB_TRAINING(0),
    FIRE_STAFF(1),
    HIRE_STAFF(2),
    ITEM_SHOP_STAFF(3),
    EDUCATION_STAFF(4),
    DEV_ASSIGN_PROGRAMMER(5),
    DEV_ASSIGN_BUDGET(6),
    DEV_ASSIGN_WRITER(7),
    ENGINE_CONTRACT_PICK(8),
    UNKNOWN(-1);

    public static final int DEV_ASSIGN_FIRST = DEV_ASSIGN_PROGRAMMER.id;
    public static final int DEV_ASSIGN_LAST = DEV_ASSIGN_WRITER.id;

    public final int id;

    StaffMenuPhase(int id) {
        this.id = id;
    }

    public boolean matches(int phase) {
        return this.id == phase;
    }

    public static StaffMenuPhase fromId(int phase) {
        for (StaffMenuPhase value : values()) {
            if (value.id == phase) {
                return value;
            }
        }
        return UNKNOWN;
    }

    public static boolean isDevAssignPhase(int phase) {
        return phase >= DEV_ASSIGN_FIRST && phase <= DEV_ASSIGN_LAST;
    }
}
