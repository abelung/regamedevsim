package game;

/** Post-close side effect for {@link MessageDialogState#pendingMessageActionId}. */
public enum MessageActionId {
    DEV_CONFIRM_SEQUEL_RELEASE(1),
    STAFF_ASSIGN_PHASE(2),
    ENGINE_UPGRADE_CUTSCENE(3),
    DEV_OVER_BUDGET_RELEASE(4),
    JOB_FAIR_HIRE(5),
    TUTORIAL_RELEASE_CUTSCENE(6),
    TUTORIAL_IDLE_BGM_OFF(7),
    THEME_POP_DECLINE(9),
    THEME_POP_RELEASE(10),
    TRAINING_POINTS(11),
    ITEM_SHOP_INTRO(13),
    MORALE_PERK_RELEASE(14),
    GAME_EXPO_PARADE(15),
    TUTORIAL_END_IDLE(16),
    OFFICE_UPGRADE_ANNOUNCE(17),
    RELEASE_HYPE_FLAG(18),
    YEAR_END_STATS(19),
    TRIGGER_PHASE_7(21),
    TRIGGER_PHASE_8(22),
    FAN_EVENT_RELEASE(23),
    STAFF_SALARY_DEDUCT(24),
    GENERIC_RELEASE_ANNOUNCE(25),
    HALL_OF_FAME_CUTSCENE(26),
    SEQUEL_SALES_START(27),
    YEAR_STATS_OVERLAY(28),
    OPEN_CONFIRM_155(29),
    TRIGGER_PHASE_14(30),
    LITE_STORE_SHUTDOWN(31),
    UNKNOWN(-1);

    public final int id;

    MessageActionId(int id) {
        this.id = id;
    }

    public boolean matches(int actionId) {
        return this.id == actionId;
    }

    public static MessageActionId fromId(int actionId) {
        for (MessageActionId value : values()) {
            if (value.id == actionId) {
                return value;
            }
        }
        return UNKNOWN;
    }
}
