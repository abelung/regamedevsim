package ikar.android.textinput;

import ikar.android.util.UiStringTable;

/** Softkey label widget backed by the UI string table. */
public final class TextInputSoftkeyLabel extends TextInputWidget {

    public String softkeyLabel;

    public TextInputSoftkeyLabel(String labelKey) {
        this.softkeyLabel = UiStringTable.lookupSoftkey(UiStringTable.formatUiString(labelKey));
    }
}
