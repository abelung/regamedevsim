package kui;

import android.app.AlertDialog;

final class MessageDialogShowRunnable implements Runnable {

    final IkarMessageDialog messageDialog;

    MessageDialogShowRunnable(IkarMessageDialog messageDialog) {
        this.messageDialog = messageDialog;
    }

    @Override
    public final void run() {
        AlertDialog.Builder builder = new AlertDialog.Builder(IApplication.getInstance());
        builder.setTitle(this.messageDialog.dialogTitle);
        builder.setMessage(this.messageDialog.messageBody);
        String[] buttonLabels = null;
        switch (IkarMessageDialog.MessageDialogKind.fromId(this.messageDialog.dialogKind)) {
            case INFO:
            case MESSAGE:
            case ERROR:
                buttonLabels = new String[]{"OK"};
                break;
            case YES_NO:
                buttonLabels = new String[]{"YES", "NO"};
                break;
            case YES_NO_CANCEL:
                buttonLabels = new String[]{"YES", "NO", "CANCEL"};
                break;
            default:
                break;
        }
        if (buttonLabels.length > 0) {
            builder.setPositiveButton(buttonLabels[0], new MessageDialogPositiveListener(this));
        }
        if (1 < buttonLabels.length) {
            builder.setNegativeButton(buttonLabels[1], new MessageDialogNegativeListener(this));
        }
        if (2 < buttonLabels.length) {
            builder.setNeutralButton(buttonLabels[2], new MessageDialogNeutralListener(this));
        }
        builder.setOnCancelListener(new MessageDialogCancelListener(this));
        builder.setOnKeyListener(new MessageDialogKeyListener(this));
        builder.show();
    }
}
