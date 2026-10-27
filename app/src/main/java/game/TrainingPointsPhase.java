package game;

/** Training chair sub-phases ({@link BoothState#subScreenPhase} on {@link GameSimulation#SCREEN_TRAINING_POINTS}). */
public enum TrainingPointsPhase {
    CHOICE(0),
    BUDGET(1),
    ITEM_USE_CUTSCENE(2),
    BUBBLE_GAME(3),
    RESULT(4),
    UNKNOWN(-1);

    public final int id;

    TrainingPointsPhase(int id) {
        this.id = id;
    }

    public boolean matches(int phase) {
        return this.id == phase;
    }

    public static TrainingPointsPhase fromId(int phase) {
        for (TrainingPointsPhase value : values()) {
            if (value.id == phase) {
                return value;
            }
        }
        return UNKNOWN;
    }
}
