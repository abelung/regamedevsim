package game;

/** How the current dev pick matches the two most recent releases ({@link SequelSalesState#themeMatchKind}). */
public enum SequelReleaseMatchKind {
    NONE(0),
    FIRST_RELEASE(1),
    BOTH_RELEASES(2),
    SECOND_RELEASE(3),
    UNKNOWN(-1);

    public final int id;

    SequelReleaseMatchKind(int id) {
        this.id = id;
    }

    public boolean matches(int kind) {
        return this.id == kind;
    }

    public static SequelReleaseMatchKind fromId(int kind) {
        for (SequelReleaseMatchKind value : values()) {
            if (value.id == kind) {
                return value;
            }
        }
        return UNKNOWN;
    }
}
