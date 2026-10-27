package kui;

import android.content.DialogInterface;

final class MessageDialogCancelListener implements DialogInterface.OnCancelListener {

    final MessageDialogShowRunnable showRunnable;

    MessageDialogCancelListener(MessageDialogShowRunnable showRunnable) {
        this.showRunnable = showRunnable;
    }

    @Override
    public final void onCancel(DialogInterface dialogInterface) {
        IkarMessageDialog dialog = this.showRunnable.messageDialog;
        switch (IkarMessageDialog.MessageDialogKind.fromId(dialog.dialogKind)) {
            case INFO:
            case MESSAGE:
            case ERROR:
                dialog.dialogResult = IkarMessageDialog.MessageDialogResult.OK.code;
                break;
            case YES_NO:
                dialog.dialogResult = IkarMessageDialog.MessageDialogResult.NO.code;
                break;
            case YES_NO_CANCEL:
                dialog.dialogResult = IkarMessageDialog.MessageDialogResult.CANCEL.code;
                break;
            default:
                break;
        }
        IkarMessageDialog.releaseDialogWait(dialog);
    }
}
