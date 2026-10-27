package ikar.android.textinput;

import android.widget.EditText;
import kui.IApplication;

public abstract class TextInputWidgetController {

    protected TextInputDialogTitle dialogTitle;

    protected TextInputEditField editField;

    protected TextInputSoftkeyLabel positiveSoftkey;

    protected TextInputSoftkeyLabel negativeSoftkey;

    protected EditText platformEditText;

    protected boolean dialogShowPosted;

    Object[] pendingDismiss;

    public final void pollOrShowDialog() {
        if (this.pendingDismiss != null) {
            onTextInputDismiss((TextInputWidget) this.pendingDismiss[0], ((Integer) this.pendingDismiss[1]).intValue());
            this.pendingDismiss = null;
            this.dialogShowPosted = false;
        } else {
            if (this.dialogShowPosted) {
                return;
            }
            this.dialogShowPosted = true;
            IApplication.getInstance().getMainThreadHandler().post(new TextInputWidgetShowRunnable(this));
        }
    }

    public final void registerWidget(TextInputWidget textInputWidget) {
        if (textInputWidget instanceof TextInputDialogTitle) {
            this.dialogTitle = (TextInputDialogTitle) textInputWidget;
        }
        if (textInputWidget instanceof TextInputEditField) {
            this.editField = (TextInputEditField) textInputWidget;
        }
        if (textInputWidget instanceof TextInputSoftkeyLabel) {
            if (this.positiveSoftkey == null) {
                this.positiveSoftkey = (TextInputSoftkeyLabel) textInputWidget;
            } else {
                this.negativeSoftkey = (TextInputSoftkeyLabel) textInputWidget;
            }
        }
    }

    public abstract void onTextInputDismiss(TextInputWidget textInputWidget, int buttonKind);
}
