package game;

/** Unified row lookup for the develop debug menu (base + extended rows). */
final class DevelopDebugMenuRegistry {

    public static final int ROW_COUNT =
            DevelopDebugMenuAction.ROW_COUNT + DevelopDebugMenuExtraAction.ROW_COUNT;

    private DevelopDebugMenuRegistry() {
    }

    static boolean isExtraRow(int rowIndex) {
        return rowIndex >= DevelopDebugMenuExtraAction.BASE_ROW_INDEX;
    }

    static String labelForRow(int rowIndex) {
        if (isExtraRow(rowIndex)) {
            return DevelopDebugMenuExtraAction.fromRowIndex(rowIndex).label();
        }
        return DevelopDebugMenuAction.fromRowIndex(rowIndex).label();
    }

    static int postTriggerScreenId(int rowIndex) {
        if (isExtraRow(rowIndex)) {
            DevelopDebugMenuExtraAction action = DevelopDebugMenuExtraAction.fromRowIndex(rowIndex);
            if (action.opensStaffMenuAfterTrigger()) {
                return ScreenNavigationState.SCREEN_STAFF_MENU;
            }
            if (action.opensReleaseMessageAfterTrigger()) {
                return ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
            }
            if (action.opensMessageAfterTrigger()) {
                return ScreenNavigationState.SCREEN_MESSAGE;
            }
            if (action.opensYearStatsAfterTrigger()) {
                return ScreenNavigationState.SCREEN_YEAR_STATS;
            }
        }
        return ScreenNavigationState.SCREEN_OFFICE;
    }
}
