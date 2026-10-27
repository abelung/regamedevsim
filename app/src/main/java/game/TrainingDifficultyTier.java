package game;

/** Dual-role training difficulty ({@link TrainingPointsState#trainingDifficultyTier}). */
public enum TrainingDifficultyTier {
    NONE(0),
    ALSO_BUDGET(1),
    ALSO_BUDGET_AND_WRITER(2),
    ALSO_WRITER(3),
    UNKNOWN(-1);

    public final int id;

    TrainingDifficultyTier(int id) {
        this.id = id;
    }

    public boolean matches(int tier) {
        return this.id == tier;
    }

    public static TrainingDifficultyTier fromId(int tier) {
        for (TrainingDifficultyTier value : values()) {
            if (value.id == tier) {
                return value;
            }
        }
        return UNKNOWN;
    }
}
