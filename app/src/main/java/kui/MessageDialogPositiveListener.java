package kui;

import android.content.DialogInterface;

final class MessageDialogPositiveListener implements DialogInterface.OnClickListener {

    final MessageDialogShowRunnable showRunnable;

    MessageDialogPositiveListener(MessageDialogShowRunnable showRunnable) {
        this.showRunnable = showRunnable;
    }

    @Override
    public final void onClick(DialogInterface dialogInterface, int which) {
        IkarMessageDialog dialog = this.showRunnable.messageDialog;
        int dialogKind = dialog.dialogKind;
        if (dialogKind == 0 || dialogKind == 1 || dialogKind == 2) {
            dialog.dialogResult = 1;
        } else {
            dialog.dialogResult = 4;
        }
        IkarMessageDialog.releaseDialogWait(dialog);
        String linkUrl = dialog.linkUrl;
        if (linkUrl != null) {
            IkarSurfaceView.openUrlInBrowser(linkUrl);
        }
    }
}
