package game;

/** Extended debug menu rows (ids 14+) on {@link ScreenNavigationState#SCREEN_DEVELOP_DEBUG_MENU}. */
enum DevelopDebugMenuExtraAction {

    GAME_EXPO_INVITE(14, DeferredGameEventKind.GAME_EXPO_BOOTH_INTRO, 0, 0),
    GAME_EXPO_DIALOG(15, DeferredGameEventKind.GAME_EXPO_DIALOG, 0, 0),
    GOTY_CEREMONY(16, DeferredGameEventKind.RELEASE_OR_GOTY, 0, 1),
    HARDWARE_ANNOUNCE(17, DeferredGameEventKind.RELEASE_OR_GOTY, 3, 0),
    YEAR_END_FORECAST(18, DeferredGameEventKind.YEAR_END_FORECAST, 0, 0),
    POWER_OUTAGE_BURNOUT(19, DeferredGameEventKind.NONE, 0, 0),
    JOB_FAIR_CANDIDATES(20, DeferredGameEventKind.NONE, 0, 0),
    RELEASE_CUTSCENE(21, DeferredGameEventKind.NONE, 0, 0),
    SALES_CHART_NUMBER_ONE(22, DeferredGameEventKind.NONE, 0, 0),
    SALES_MILESTONE_10M(23, DeferredGameEventKind.NONE, 0, 10),
    SALES_MILESTONE_20M(24, DeferredGameEventKind.NONE, 0, 11),
    THEME_SALES_MILESTONE(25, DeferredGameEventKind.NONE, 0, 0),
    CONSOLE_SALES_MILESTONE(26, DeferredGameEventKind.NONE, 0, 0),
    SALES_AWARD_BANNER(27, DeferredGameEventKind.NONE, 0, 0),
    DEV_PERK_BONUS_MONEY(28, DeferredGameEventKind.DEV_PERK_BONUS_MONEY, 0, 0),
    HIGH_STAT_PERK_UNLOCK(29, DeferredGameEventKind.NONE, 0, 0),
    CONSOLE_DEV_BURNOUT(30, DeferredGameEventKind.NONE, 0, 0),
    CONSOLE_DEV_CUTSCENE(31, DeferredGameEventKind.NONE, 0, 0),
    YEAR_END_AWARDS_BASIC(32, DeferredGameEventKind.YEAR_END_AWARD_CEREMONY, 15, 0),
    YEAR_END_AWARDS_TIERS(33, DeferredGameEventKind.NONE, 0, 0),
    YEAR_END_STAT_BOOST(34, DeferredGameEventKind.YEAR_END_STAT_BOOST, 0, 0),
    MARKET_SLUMP(35, DeferredGameEventKind.SEQUEL_FAN_MATCH, 1, 0),
    SEQUEL_FAN_MISMATCH(36, DeferredGameEventKind.SEQUEL_FAN_MATCH, 4, 0),
    COMPETITOR_CALENDAR(37, DeferredGameEventKind.RELEASE_OR_GOTY, 0, 0),
    SECOND_GAME_MILESTONE(38, DeferredGameEventKind.RANDOM_MILESTONE_DIALOG, 4, 0),
    MONEY_MILESTONE(39, DeferredGameEventKind.RANDOM_MILESTONE_DIALOG, 15, 0),
    ENGINE_SHOP_UNLOCK(40, DeferredGameEventKind.RANDOM_MILESTONE_DIALOG, 13, 0),
    JOB_FAIR_RECRUIT_FLOW(41, DeferredGameEventKind.NONE, 0, 0),
    SALARY_LOTTERY(42, DeferredGameEventKind.NONE, 0, 0),
    RANDOM_MARKET_GAME(43, DeferredGameEventKind.NONE, 0, 0),
    ADD_CAREER_CHANGE_BOOK(44, DeferredGameEventKind.NONE, 0, 0);

    public static final int BASE_ROW_INDEX = 14;
    public static final int ROW_COUNT = 31;

    public final int id;
    public final DeferredGameEventKind eventKind;
    public final int pendingSlotIndex;
    public final int eventArg;

    DevelopDebugMenuExtraAction(int id, DeferredGameEventKind eventKind, int pendingSlotIndex, int eventArg) {
        this.id = id;
        this.eventKind = eventKind;
        this.pendingSlotIndex = pendingSlotIndex;
        this.eventArg = eventArg;
    }

    static DevelopDebugMenuExtraAction fromRowIndex(int rowIndex) {
        for (DevelopDebugMenuExtraAction action : values()) {
            if (action.id == rowIndex) {
                return action;
            }
        }
        return GAME_EXPO_INVITE;
    }

    boolean opensStaffMenuAfterTrigger() {
        return this == JOB_FAIR_CANDIDATES;
    }

    boolean opensReleaseMessageAfterTrigger() {
        return this == THEME_SALES_MILESTONE || this == CONSOLE_SALES_MILESTONE
                || this == YEAR_END_AWARDS_BASIC || this == YEAR_END_AWARDS_TIERS
                || this == MARKET_SLUMP || this == SEQUEL_FAN_MISMATCH;
    }

    boolean opensMessageAfterTrigger() {
        return this == SALES_AWARD_BANNER || this == DEV_PERK_BONUS_MONEY
                || this == COMPETITOR_CALENDAR || this == SECOND_GAME_MILESTONE;
    }

    boolean opensYearStatsAfterTrigger() {
        return this == YEAR_END_STAT_BOOST;
    }

    String label() {
        switch (this) {
            case GAME_EXPO_INVITE:
                return "Game Expo invite";
            case GAME_EXPO_DIALOG:
                return "Office relocation";
            case GOTY_CEREMONY:
                return "GOTY ceremony";
            case HARDWARE_ANNOUNCE:
                return "Hardware announce";
            case YEAR_END_FORECAST:
                return "Year-end forecast";
            case POWER_OUTAGE_BURNOUT:
                return "Power outage";
            case JOB_FAIR_CANDIDATES:
                return "Job fair candidates";
            case RELEASE_CUTSCENE:
                return "Release cutscene";
            case SALES_CHART_NUMBER_ONE:
                return "Sales chart #1";
            case SALES_MILESTONE_10M:
                return "Sales milestone 10M";
            case SALES_MILESTONE_20M:
                return "Sales milestone 2B";
            case THEME_SALES_MILESTONE:
                return "Theme sales milestone";
            case CONSOLE_SALES_MILESTONE:
                return "Console sales milestone";
            case SALES_AWARD_BANNER:
                return "Sales award banner";
            case DEV_PERK_BONUS_MONEY:
                return "Dev perk bonus money";
            case HIGH_STAT_PERK_UNLOCK:
                return "High-stat perk unlock";
            case CONSOLE_DEV_BURNOUT:
                return "Console dev burnout";
            case CONSOLE_DEV_CUTSCENE:
                return "Console dev cutscene";
            case YEAR_END_AWARDS_BASIC:
                return "Year-end awards (basic)";
            case YEAR_END_AWARDS_TIERS:
                return "Year-end awards (tiers)";
            case YEAR_END_STAT_BOOST:
                return "Year-end stat boost (random)";
            case MARKET_SLUMP:
                return "Market slump";
            case SEQUEL_FAN_MISMATCH:
                return "Sequel fan mismatch";
            case COMPETITOR_CALENDAR:
                return "Competitor calendar";
            case SECOND_GAME_MILESTONE:
                return "2nd game milestone";
            case MONEY_MILESTONE:
                return "Money milestone";
            case ENGINE_SHOP_UNLOCK:
                return "Engine shop unlock";
            case JOB_FAIR_RECRUIT_FLOW:
                return "Job fair recruit flow";
            case SALARY_LOTTERY:
                return "Salary lottery";
            case RANDOM_MARKET_GAME:
                return "Random market game";
            case ADD_CAREER_CHANGE_BOOK:
                return "Add career change book";
            default:
                return "?";
        }
    }
}
