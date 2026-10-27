package kui;

import android.content.DialogInterface;
import android.view.KeyEvent;

final class TextInputDialogKeyListener implements DialogInterface.OnKeyListener {

    final TextInputDialogShowRunnable showRunnable;

    TextInputDialogKeyListener(TextInputDialogShowRunnable showRunnable) {
        this.showRunnable = showRunnable;
    }

    @Override
    public final boolean onKey(DialogInterface dialogInterface, int keyCode, KeyEvent keyEvent) {
        if (1 != keyEvent.getAction() || (keyCode != 25 && keyCode != 24)) {
            return false;
        }
        SoundPlayer.getInstance().refreshAllChannelVolumes();
        return true;
    }
}
