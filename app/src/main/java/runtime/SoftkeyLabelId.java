package runtime;

/** Named softkey bar labels (indices match {@link GameRuntime#softkeyLabels}). */
public enum SoftkeyLabelId {
    EMPTY(0, ""),
    OK(1, "OK"),
    EXIT(2, "Exit"),
    BACK(3, "Back"),
    YES(4, "Yes"),
    NO(5, "No"),
    CONFIRM(6, "Confirm"),
    SAVE(7, "Save"),
    MENU(8, "Menu"),
    SITE(9, "Site"),
    HELP(10, "Help"),
    COMPANY(11, "Co."),
    SWITCH(12, "Switch"),
    RANK(13, "Rank"),
    SELF(14, "Self"),
    CANCEL(15, "Cancel");

    public final int legacyIndex;
    public final String label;

    SoftkeyLabelId(int legacyIndex, String label) {
        this.legacyIndex = legacyIndex;
        this.label = label;
    }

    public static SoftkeyLabelId fromLegacyIndex(int legacyIndex) {
        for (SoftkeyLabelId value : values()) {
            if (value.legacyIndex == legacyIndex) {
                return value;
            }
        }
        return EMPTY;
    }
}
