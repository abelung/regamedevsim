package game;

/** Booth picker sub-phases ({@link BoothState#subScreenPhase}, {@link GameSimulation#SCREEN_BOOTH}). */
public enum BoothSubScreenPhase {
    DEV_BUDGET_PLACEHOLDER(0),
    GENRE_PICK(1),
    THEME_PICK(2),
    CONSOLE_PICK(3),
    SEQUEL_PICK(5),
    JOB_FAIR(6),
    MARKETING(7),
    CONSOLE_RELEASE_GENRE(8),
    CONSOLE_RELEASE_THEME(9),
    CONSOLE_RELEASE_CONSOLE(10),
    MARKET_RELEASES(11),
    UNKNOWN(-1);

    public static final int DEV_BUDGET_LAST = CONSOLE_PICK.id;
    public static final int CONSOLE_RELEASE_FIRST = CONSOLE_RELEASE_GENRE.id;

    public final int id;

    BoothSubScreenPhase(int id) {
        this.id = id;
    }

    public boolean matches(int phase) {
        return this.id == phase;
    }

    public static BoothSubScreenPhase fromId(int phase) {
        for (BoothSubScreenPhase value : values()) {
            if (value.id == phase) {
                return value;
            }
        }
        return UNKNOWN;
    }
}
