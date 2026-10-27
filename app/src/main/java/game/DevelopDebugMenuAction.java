package game;

/** Base rows on {@link ScreenNavigationState#SCREEN_DEVELOP_DEBUG_MENU} (debug APK only). */
enum DevelopDebugMenuAction {

    ITEM_SHOP_VENDOR(0, DeferredGameEventKind.NONE, 0, 0),
    STAFF_SALARY_PAYOUT(1, DeferredGameEventKind.STAFF_SALARY_REWARD, 0, 0),
    FAN_LETTER_ARRIVAL(2, DeferredGameEventKind.RANDOM_YEAR_EVENT, 10, 0),
    ENGINE_CONTRACT_SUCCESS(3, DeferredGameEventKind.NONE, 0, 0),
    ENGINE_CONTRACT_FAIL(4, DeferredGameEventKind.NONE, 0, 0),
    ADD_ONE_MILLION(5, DeferredGameEventKind.NONE, 0, 0),
    ADD_TEN_MILLION(6, DeferredGameEventKind.NONE, 0, 0),
    ADD_HUNDRED_MILLION(7, DeferredGameEventKind.NONE, 0, 0),
    STAFF_MEGA_BURN(8, DeferredGameEventKind.NONE, 0, 0),
    STAFF_MEGA_BURN_ALL(9, DeferredGameEventKind.NONE, 0, 0),
    STAFF_STAT_IMPROVE(10, DeferredGameEventKind.NONE, 0, 0),
    ADD_TEN_PROJECT_STATS(11, DeferredGameEventKind.NONE, 0, 0),
    FAN_PARADE_QUEUE(12, DeferredGameEventKind.RELEASE_FAN_PARADE, 10, 0),
    ADD_HUNDRED_DEV_POINTS(13, DeferredGameEventKind.NONE, 0, 0);

    public static final int ROW_COUNT = 14;
    public static final int DEBUG_GRANT_MONEY_1MLN_MAN = 10000;
    public static final int DEBUG_GRANT_MONEY_10MLN_MAN = 100000;
    public static final int DEBUG_GRANT_MONEY_100MLN_MAN = 1000000;
    public static final int DEBUG_PROJECT_STAT_GRANT = 10;
    public static final int DEBUG_GRANT_DEV_POINTS = 100;

    public final int id;
    public final DeferredGameEventKind eventKind;
    public final int pendingSlotIndex;
    public final int eventArg;

    DevelopDebugMenuAction(int id, DeferredGameEventKind eventKind, int pendingSlotIndex, int eventArg) {
        this.id = id;
        this.eventKind = eventKind;
        this.pendingSlotIndex = pendingSlotIndex;
        this.eventArg = eventArg;
    }

    static DevelopDebugMenuAction fromRowIndex(int rowIndex) {
        for (DevelopDebugMenuAction action : values()) {
            if (action.id == rowIndex) {
                return action;
            }
        }
        return ITEM_SHOP_VENDOR;
    }

    String label() {
        switch (this) {
            case ITEM_SHOP_VENDOR:
                return "Call vendor";
            case STAFF_SALARY_PAYOUT:
                return "Pay salaries";
            case FAN_LETTER_ARRIVAL:
                return "Fan letter";
            case FAN_PARADE_QUEUE:
                return "Fan queue";
            case ENGINE_CONTRACT_SUCCESS:
                return "Complete contract";
            case ENGINE_CONTRACT_FAIL:
                return "Fail contract";
            case ADD_ONE_MILLION:
                return "+$1M";
            case ADD_TEN_MILLION:
                return "+$10M";
            case ADD_HUNDRED_MILLION:
                return "+$100M";
            case STAFF_MEGA_BURN:
                return "Ignite staff";
            case STAFF_MEGA_BURN_ALL:
                return "Ignite all";
            case STAFF_STAT_IMPROVE:
                return "Improve stat";
            case ADD_TEN_PROJECT_STATS:
                return "+10 stats";
            case ADD_HUNDRED_DEV_POINTS:
                return "+100 dev pts";
            default:
                return "?";
        }
    }
}
