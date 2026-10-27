package kui;

import android.content.DialogInterface;

final class MessageDialogNegativeListener implements DialogInterface.OnClickListener {

    final MessageDialogShowRunnable showRunnable;

    MessageDialogNegativeListener(MessageDialogShowRunnable showRunnable) {
        this.showRunnable = showRunnable;
    }

    @Override
    public final void onClick(DialogInterface dialogInterface, int which) {
        this.showRunnable.messageDialog.dialogResult = 8;
        IkarMessageDialog.releaseDialogWait(this.showRunnable.messageDialog);
    }
}
