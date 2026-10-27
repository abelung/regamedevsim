package ikar.android.textinput;

import android.content.DialogInterface;

final class TextInputWidgetNegativeListener implements DialogInterface.OnClickListener {

    final TextInputWidgetShowRunnable showRunnable;

    TextInputWidgetNegativeListener(TextInputWidgetShowRunnable showRunnable) {
        this.showRunnable = showRunnable;
    }

    @Override
    public final void onClick(DialogInterface dialogInterface, int i) {
        TextInputWidgetController controller = this.showRunnable.controller;
        controller.editField.editText = controller.platformEditText.getText().toString();
        controller.pendingDismiss = new Object[]{controller.negativeSoftkey, 1};
    }
}
