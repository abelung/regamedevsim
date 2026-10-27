package kui;

import ikar.android.util.UiStringTable;
import ikar.android.util.IkarStringUtil;

/**
 * Blocking {@link android.app.AlertDialog} builder — kinds 0 info, 1 message, 2 error, 3 yes/no, 4 yes/no/cancel.
 * Posted on main thread via {@link MessageDialogShowRunnable}; result codes 1/2/4/8.
 */
public final class IkarMessageDialog {

    public enum MessageDialogKind {
        INFO(0),
        MESSAGE(1),
        ERROR(2),
        YES_NO(3),
        YES_NO_CANCEL(4),
        UNKNOWN(-1);

        public final int id;

        MessageDialogKind(int id) {
            this.id = id;
        }

        public static MessageDialogKind fromId(int id) {
            for (MessageDialogKind kind : values()) {
                if (kind.id == id) {
                    return kind;
                }
            }
            return UNKNOWN;
        }
    }

    public enum MessageDialogResult {
        OK(1),
        CANCEL(2),
        YES(4),
        NO(8);

        public final int code;

        MessageDialogResult(int code) {
            this.code = code;
        }
    }

    String dialogTitle;

    int dialogKind;

    boolean dialogWaitFlag;

    String linkUrl;

    IkarFontContext fontContext = new IkarFontContext();

    String messageBody = "";

    private int platformDrawFlags = IkarCanvas.getPlatformDrawFlags();

    int dialogResult = -1;

    public IkarMessageDialog(int dialogKind, String title) {
        this.dialogKind = dialogKind;
        this.dialogTitle = UiStringTable.formatUiString(title);
    }

    static boolean releaseDialogWait(IkarMessageDialog dialog) {
        dialog.dialogWaitFlag = false;
        return false;
    }

    public final int showDialogAndWait() {
        IApplication app = IApplication.getInstance();
        this.dialogResult = -1;
        this.dialogWaitFlag = true;
        app.mainThreadHandler.post(new MessageDialogShowRunnable(this));
        while (this.dialogWaitFlag) {
            IApplication.runBlockingRenderPoll(1);
        }
        return this.dialogResult;
    }

    public final void setMessageContent(String messageText) {
        String[] tabSplitParts = IkarStringUtil.splitString(messageText, "\t", true);
        this.messageBody = UiStringTable.formatUiString(tabSplitParts[0]);
        this.messageBody = IkarStringUtil.replaceAllLiteral(this.messageBody, "<br>", "\n");
        this.linkUrl = null;
        if (1 < tabSplitParts.length) {
            this.linkUrl = tabSplitParts[1];
        }
    }
}
