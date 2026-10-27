package game;

/** Dev picker title-bar pages ({@link MenuNavigationState#pageIndex} on {@link GameSimulation#SCREEN_DEV_PICKER}). */
public enum DevPickerPage {
    STATS(0),
    YEAR_STATS(1),
    RELEASED_GAMES(2),
    UNKNOWN(-1);

    public static final int PAGE_COUNT = 3;

    public final int id;

    DevPickerPage(int id) {
        this.id = id;
    }

    public boolean matches(int page) {
        return this.id == page;
    }

    public static DevPickerPage fromId(int page) {
        for (DevPickerPage value : values()) {
            if (value.id == page) {
                return value;
            }
        }
        return UNKNOWN;
    }
}
