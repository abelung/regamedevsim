package game;

/** Deferred office event queue kind ({@link GameEventQueueEntry#eventType}). */
public enum DeferredGameEventKind {

    NONE(0),
    DEV_COMPLETE(1),
    RELEASE_OR_GOTY(2),
    JOB_FAIR_RECRUIT(3),
    ENGINE_CONTRACT_DONE(4),
    BOOTH_MID_FLOOR_TRAINING(5),
    BOOTH_PRESENT_B_LEAVE(6),
    ITEM_SHOP_INTRO(7),
    GAME_EXPO_BOOTH_INTRO(8),
    RELEASE_FAN_PARADE(9),
    GAME_EXPO_DIALOG(10),
    SALES_CHART_MILESTONE(11),
    SALES_AWARD_BANNER(12),
    THEME_AWARD_BANNER(13),
    RANDOM_MILESTONE_DIALOG(14),
    YEAR_END_AWARD_CEREMONY(15),
    CONSOLE_DEV_ANNOUNCE(16),
    GAME_SALES_MILESTONE(17),
    BUG_RECALL(18),
    MEDIA_PRAISE(19),
    STAFF_SALARY_REWARD(20),
    RANDOM_YEAR_EVENT(21),
    YEAR_END_FORECAST(22),
    THEME_CONSOLE_SALES_MILESTONE(23),
    SEQUEL_FAN_MATCH(24),
    HIGH_STAT_PERK_UNLOCK(25),
    PROJECT_SALES_END(26),
    DEV_PERK_BONUS_MONEY(27),
    YEAR_END_STAT_BOOST(28),
    HALL_OF_FAME_YEAR_END(30),
    CONSOLE_DEV_CUTSCENE(31);

    public final int id;

    DeferredGameEventKind(int id) {
        this.id = id;
    }

    public boolean matches(int eventType) {
        return this.id == eventType;
    }

    public static DeferredGameEventKind fromId(int eventType) {
        for (DeferredGameEventKind kind : values()) {
            if (kind.id == eventType) {
                return kind;
            }
        }
        return NONE;
    }
}
