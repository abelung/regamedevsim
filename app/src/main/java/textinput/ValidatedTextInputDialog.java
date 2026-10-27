package textinput;

import ikar.android.textinput.TextInputDialogTitle;
import ikar.android.textinput.TextInputEditField;
import ikar.android.textinput.TextInputSoftkeyLabel;
import ikar.android.textinput.TextInputWidget;
import ikar.android.textinput.TextInputWidgetController;
import kui.IApplication;
import kui.IkarMessageDialog;
import kui.IkarSurfaceView;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;

/**
 * Blocking validated text-input dialog (company / game / project titles).
 * Validates display width, forbidden chars {@code /|<>}, and empty input.
 */
public final class ValidatedTextInputDialog extends TextInputWidgetController {

    public String textInputResult;

    public String openingEditTextSnapshot;

    public String defaultFallbackText;

    private int maxDisplayWidth;

    private char[] forbiddenChars;

    private String emptyFieldPromptKey;

    private boolean appendBackspaceSuffix;

    private boolean inputComplete;

    public ValidatedTextInputDialog() {
        this.forbiddenChars = new char[]{'/', '|', '<', '>'};
        this.emptyFieldPromptKey = "名前";
        this.appendBackspaceSuffix = true;
    }

    public ValidatedTextInputDialog(String titleKey, String defaultText) {
        this.forbiddenChars = new char[]{'/', '|', '<', '>'};
        this.emptyFieldPromptKey = "名前";
        this.appendBackspaceSuffix = true;
        this.defaultFallbackText = defaultText;
        this.maxDisplayWidth = 14;
        this.dialogTitle = new TextInputDialogTitle(titleKey);
        this.editField = new TextInputEditField(defaultText);
        this.positiveSoftkey = new TextInputSoftkeyLabel("決定");
        this.negativeSoftkey = new TextInputSoftkeyLabel("戻る");
        this.openingEditTextSnapshot = this.editField.editText;
        registerWidget(this.dialogTitle);
        registerWidget(this.editField);
        registerWidget(this.positiveSoftkey);
        registerWidget(this.negativeSoftkey);
    }

    public final String runBlockingUntilComplete(IkarSurfaceView surfaceView) {
        while ((surfaceView.getKeysDownThisFrame() & 1048576) != 0) {
            try {
                Thread.sleep(100L);
            } catch (InterruptedException e) {
            }
        }
        this.inputComplete = false;
        while (!this.inputComplete) {
            super.pollOrShowDialog();
            IApplication.runBlockingRenderPoll(1);
        }
        return this.textInputResult;
    }

    @Override
    public final void onTextInputDismiss(TextInputWidget textInputWidget, int buttonKind) {
        if (buttonKind != 1) {
            return;
        }
        if (textInputWidget != this.positiveSoftkey) {
            this.textInputResult = null;
            this.inputComplete = true;
            return;
        }
        String normalizedText = this.editField.editText.replace('\n', ' ');
        int displayWidth = 0;
        for (int i = 0; i < normalizedText.length(); i++) {
            char ch = normalizedText.charAt(i);
            displayWidth = (ch < 127 && ch >= ' ') || (ch > 65376 && ch <= 65439) ? displayWidth + 1 : displayWidth + 2;
        }
        char validationResult = displayWidth > this.maxDisplayWidth ? (char) 1 : (char) 0;
        for (int i = 0; i < this.forbiddenChars.length; i++) {
            if (normalizedText.indexOf(this.forbiddenChars[i]) != -1) {
                validationResult = 2;
                break;
            }
        }
        if (normalizedText.length() == 0) {
            validationResult = 3;
        }
        if (validationResult == 0) {
            this.textInputResult = normalizedText;
            if (this.textInputResult.equals(this.openingEditTextSnapshot)) {
                this.textInputResult = this.defaultFallbackText;
            } else {
                this.textInputResult += "\b";
            }
            if (!this.appendBackspaceSuffix && this.textInputResult.endsWith("\b")) {
                this.textInputResult = this.textInputResult.substring(0, this.textInputResult.length() - 1);
            }
            this.inputComplete = true;
            return;
        }
        if (validationResult == 1) {
            int maxWidthForMessage = this.maxDisplayWidth;
            if (UiStringTable.isJapaneseLocale()) {
                maxWidthForMessage /= 2;
            }
            IkarMessageDialog messageDialog = new IkarMessageDialog(1, "ﾒｯｾｰｼﾞ");
            messageDialog.setMessageContent(IkarStringUtil.formatIndexedPlaceholders(UiStringTable.formatUiString("全角<0>文字以内にして下さい"), String.valueOf(maxWidthForMessage)));
            messageDialog.showDialogAndWait();
            return;
        }
        if (validationResult == 3) {
            IkarMessageDialog messageDialog = new IkarMessageDialog(1, "ﾒｯｾｰｼﾞ");
            messageDialog.setMessageContent(IkarStringUtil.formatIndexedPlaceholders(UiStringTable.formatUiString("<0>を入力して下さい"), this.emptyFieldPromptKey));
            messageDialog.showDialogAndWait();
            return;
        }
        IkarMessageDialog messageDialog = new IkarMessageDialog(1, "ﾒｯｾｰｼﾞ");
        String forbiddenList = "";
        for (int i = 0; i < this.forbiddenChars.length; i++) {
            if (forbiddenList.length() > 0) {
                forbiddenList = forbiddenList + " ";
            }
            forbiddenList = forbiddenList + this.forbiddenChars[i];
        }
        messageDialog.setMessageContent(IkarStringUtil.formatIndexedPlaceholders(UiStringTable.formatUiString("システムの都合上 <0> は使えません"), forbiddenList));
        messageDialog.showDialogAndWait();
    }
}
