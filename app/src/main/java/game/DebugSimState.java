package game;

/** Debug overlay, cheat menu, compat-matrix editor, and RDGS perf HUD scratch. */
public final class DebugSimState {

    public static final int DEBUG_WINDOW_TAB_CHEATS = 0;
    public static final int DEBUG_WINDOW_TAB_STAFF_TOOLS = 1;
    public static final int DEBUG_WINDOW_TAB_COMPAT_MATRIX = 99;

    public static final int DEBUG_EVENT_TRIGGER_JOY = 0;
    public static final int DEBUG_EVENT_TRIGGER_SAD = 1;
    public static final int DEBUG_EVENT_TRIGGER_HARDWARE_ANNOUNCE = 2;
    public static final int DEBUG_EVENT_TRIGGER_FUN_RATING = 3;
    public static final int DEBUG_EVENT_TRIGGER_MOVE_COORDS = 4;
    public static final int DEBUG_EVENT_TRIGGER_BUY_ITEM = 5;
    public static final int DEBUG_EVENT_TRIGGER_GAMEDEX = 6;
    public static final int DEBUG_EVENT_TRIGGER_MOVE_EVENT = 7;
    public static final int DEBUG_EVENT_TRIGGER_POWER_OUTAGE = 8;
    public static final int DEBUG_EVENT_TRIGGER_BUG_FIX_SMALL = 9;
    public static final int DEBUG_EVENT_TRIGGER_BUG_FIX_LARGE = 10;
    public static final int DEBUG_EVENT_TRIGGER_MAGAZINE = 11;
    public static final int DEBUG_EVENT_TRIGGER_JP_AWARDS = 12;
    public static final int DEBUG_EVENT_TRIGGER_NEW_YEAR_LOTTERY = 13;
    public static final int DEBUG_EVENT_TRIGGER_FAN_SHIFT = 14;
    public static final int DEBUG_EVENT_TRIGGER_QUEUE_FORMS = 15;
    public static final int DEBUG_EVENT_TRIGGER_ENDING = 16;

    public static final int[] YEAR_END_AWARD_TIER_ARGS = {15, 16, 30, 31, 32, 33, 34};

    public static final int[] MARKET_SLUMP_VARIANTS = {1, 2, 3};

    public static final int SECOND_GAME_MILESTONE_RELEASE_COUNT = 2;

    public int animFrameToggle;
    public int compatEditReturnScreenId;
    public int eventTriggerIndex;
    public int officeMoveIndex;
    public int windowTabIndex;
    public int cheatActionIndex;
    public int forcePerfectReviewFlag;
    public int compatMatrixThemeIndex;
    public int compatMatrixConsoleColBase;
    public int compatMatrixConsoleColOffset;
    public int overlaySubMode;
    public int softkeyTapCount;

    public final int[] featureToggleFlags = new int[10];

    public long profileTiming0;
    public long profileTiming1;
    public long profileTiming2;
    public long profileTiming3;

    public int yearEndAwardTierCursor;
    public int marketSlumpCursor;
    public int competitorCalendarCursor;

    public boolean isEventTrigger(int triggerIndex) {
        return eventTriggerIndex == triggerIndex;
    }

    public int nextYearEndAwardTierArg() {
        int tierArg = YEAR_END_AWARD_TIER_ARGS[yearEndAwardTierCursor % YEAR_END_AWARD_TIER_ARGS.length];
        yearEndAwardTierCursor++;
        return tierArg;
    }

    public int nextMarketSlumpVariant() {
        int variant = MARKET_SLUMP_VARIANTS[marketSlumpCursor % MARKET_SLUMP_VARIANTS.length];
        marketSlumpCursor++;
        return variant;
    }

    public int nextCompetitorCalendarSlotIndex(int scheduledSlotCount) {
        return competitorCalendarCursor++ % scheduledSlotCount;
    }
}
