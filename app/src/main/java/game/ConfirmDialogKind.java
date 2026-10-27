package game;

/** Special confirm dialogs with custom BACK-on-choice-0 handling ({@link ConfirmDialogState#dialogKind}). */
public enum ConfirmDialogKind {
    EXIT_GAME(150),
    LITE_STORE_LINK(151),
    RETURN_OFFICE(152),
    CANCEL_DEV_PROJECT(153),
    DEV_COMPLETE_EVENT(154),
    TRIGGER_PHASE_13(155),
    LITE_NOOP(156),
    HIRE_STAFF(200),
    DEV_RELEASE_CONFIRM(201),
    UNKNOWN(-1);

    public static final int CHOICE_COUNT = 2;

    public final int id;

    ConfirmDialogKind(int id) {
        this.id = id;
    }

    public boolean matches(int kind) {
        return this.id == kind;
    }

    public static ConfirmDialogKind fromId(int kind) {
        for (ConfirmDialogKind value : values()) {
            if (value.id == kind) {
                return value;
            }
        }
        return UNKNOWN;
    }
}
