package ikar.android.textinput;

import ikar.android.util.IkarStringUtil;

/**
 * EditText field spec for native text-input dialog.
 * {@code inputKind}: 0 = numeric, 1 = alphanumeric, 2 = free text.
 */
public final class TextInputEditField extends TextInputWidget {

    public String editText;

    public int defaultMaxLength = 20;

    public int inputKind = 2;

    public int maxLengthFilter;

    public TextInputEditField(String initialText) {
        this.editText = IkarStringUtil.replaceAllLiteral(initialText, "\b", "");
    }
}
