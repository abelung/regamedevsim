package ikar.android.textinput;

import android.content.DialogInterface;

final class TextInputWidgetPositiveListener implements DialogInterface.OnClickListener {

    final TextInputWidgetShowRunnable showRunnable;

    TextInputWidgetPositiveListener(TextInputWidgetShowRunnable showRunnable) {
        this.showRunnable = showRunnable;
    }

    @Override
    public final void onClick(DialogInterface dialogInterface, int i) {
        TextInputWidgetController controller = this.showRunnable.controller;
        controller.editField.editText = controller.platformEditText.getText().toString();
        controller.pendingDismiss = new Object[]{controller.positiveSoftkey, 1};
    }
}
