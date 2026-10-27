package kui;

import android.content.DialogInterface;

final class MessageDialogNeutralListener implements DialogInterface.OnClickListener {

    final MessageDialogShowRunnable showRunnable;

    MessageDialogNeutralListener(MessageDialogShowRunnable showRunnable) {
        this.showRunnable = showRunnable;
    }

    @Override
    public final void onClick(DialogInterface dialogInterface, int which) {
        this.showRunnable.messageDialog.dialogResult = 2;
        IkarMessageDialog.releaseDialogWait(this.showRunnable.messageDialog);
    }
}
