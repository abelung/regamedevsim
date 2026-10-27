package game;

/**
 * Named indices into {@link PerkProgressState#perkCounterFlags} ({@code int[200]}).
 * Wire format unchanged — only documents and replaces magic slot numbers.
 */
public enum PerkCounterSlot {
    RELEASE_HYPE_FLAG(0),
    MARKETING_CHAIN_STAGE(1),
    DEV_BURNOUT_ROLL(2),
    DEV_BURNOUT_EVENT_DELAY(3),
    CUMULATIVE_SALES_100K(4),
    CUMULATIVE_SALES_250K(5),
    CUMULATIVE_SALES_500K(6),
    CUMULATIVE_SALES_1M(7),
    CUMULATIVE_SALES_2M(8),
    CUMULATIVE_SALES_5M(9),
    CUMULATIVE_SALES_10M(10),
    CUMULATIVE_SALES_20M(11),
    OFFICE_UPGRADE_PROMPT_COOLDOWN(14),
    YEAR_END_AWARD_PROG(15),
    YEAR_END_AWARD_SCENARIO(16),
    LOW_MONEY_EVENT(17),
    EDUCATION_COURSE_ATTEMPTS(18),
    LAST_RELEASE_WEEK(19),
    FAN_SLUMP_STAGE(20),
    RELEASE_WEEK_YEAR_STATS(21),
    NEW_YEAR_EVENT(22),
    GOTY_AWARD_COUNTER(23),
    WEEKLY_EVENT_TICK(24),
    STAFF_MORALE_BOOST(25),
    COMPETITOR_CALENDAR_QUOTE_INDEX(26),
    GENRE_TREND_ACTION(30),
    GENRE_TREND_SIMULATION(31),
    GENRE_TREND_RPG(32),
    GENRE_TREND_STRATEGY(33),
    GENRE_TREND_SPORTS(34),
    HOF_SALES_300K(70),
    HOF_SALES_1M(71),
    HOF_SALES_5M(72),
    HOF_SALES_10M(73),
    HOF_SALES_20M(74);

    public static final int DEV_BURNOUT_ROLL_WEEK_FACTOR = 64;
    public static final int DEV_BURNOUT_EVENT_DELAY_TICKS = 30;
    public static final int WEEKLY_EVENT_TICK_THRESHOLD = 140;
    public static final int MARKETING_CHAIN_COMPLETE = 4;
    public static final int OFFICE_UPGRADE_PROMPT_WEEKS = 7;
    public static final int STAFF_MORALE_BOOST_CAP = 5;

    public final int index;

    PerkCounterSlot(int index) {
        this.index = index;
    }

    public static int hofSalesIndex(int tierOffset) {
        return HOF_SALES_300K.index + tierOffset;
    }

    public enum UnlockState {
        LOCKED(0),
        UNLOCKED(1),
        ACTIVATED(2);

        public final int value;

        UnlockState(int value) {
            this.value = value;
        }
    }

    public enum ReleaseWeekYearStatsState {
        IDLE(0),
        ARMED(1),
        QUEUED(2);

        public final int value;

        ReleaseWeekYearStatsState(int value) {
            this.value = value;
        }
    }
}
