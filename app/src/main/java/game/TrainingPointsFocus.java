package game;

/** Training bubble stat focus ({@link MenuNavigationState#pageIndex} on {@link GameSimulation#SCREEN_TRAINING_POINTS}). */
public enum TrainingPointsFocus {
    PROGRAMMER(0),
    BUDGET(1),
    WRITER(2),
    UNKNOWN(-1);

    public final int id;

    TrainingPointsFocus(int id) {
        this.id = id;
    }

    public boolean matches(int page) {
        return this.id == page;
    }

    public static TrainingPointsFocus fromId(int page) {
        for (TrainingPointsFocus value : values()) {
            if (value.id == page) {
                return value;
            }
        }
        return UNKNOWN;
    }
}
