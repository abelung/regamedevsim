package ikar.android.textinput;

import android.content.DialogInterface;

final class TextInputWidgetCancelListener implements DialogInterface.OnCancelListener {

    final TextInputWidgetShowRunnable showRunnable;

    TextInputWidgetCancelListener(TextInputWidgetShowRunnable showRunnable) {
        this.showRunnable = showRunnable;
    }

    @Override
    public final void onCancel(DialogInterface dialogInterface) {
        TextInputWidgetController controller = this.showRunnable.controller;
        controller.editField.editText = controller.platformEditText.getText().toString();
        controller.pendingDismiss = new Object[]{controller.negativeSoftkey, 1};
    }
}
