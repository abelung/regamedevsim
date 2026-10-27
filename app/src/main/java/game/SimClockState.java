package game;

/** In-game calendar, week tick cadence, and global UI animation counters. */
public final class SimClockState {

    public int weekIndex;
    public int weekTick;
    public int ticksPerWeek = 140;
    public int salesPeriodWeeks = 10;
    public int companyFoundingYear = 20;

    public int animTick;

    public int newGameCutsceneTick;

    public int titleAnimTick;

    public static String formatCalendarWeekForLog(int calendarWeekIndex) {
        return "Y" + ((calendarWeekIndex / 48) + 1)
                + " M" + (((calendarWeekIndex / 4) - ((calendarWeekIndex / 48) * 12)) + 1)
                + " W" + ((calendarWeekIndex % 4) + 1)
                + " (weekIndex=" + calendarWeekIndex + ")";
    }
}
