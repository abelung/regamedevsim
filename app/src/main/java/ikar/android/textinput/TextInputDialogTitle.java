package ikar.android.textinput;

import ikar.android.util.UiStringTable;

/** Dialog title widget backed by the UI string table. */
public final class TextInputDialogTitle extends TextInputWidget {

    public String titleText;

    public TextInputDialogTitle() {
        this.titleText = "";
    }

    public TextInputDialogTitle(String titleKey) {
        this.titleText = UiStringTable.formatUiString(titleKey);
    }
}
