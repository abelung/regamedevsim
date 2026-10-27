package ikar.android.textinput;

import android.content.DialogInterface;
import android.view.KeyEvent;
import kui.SoundPlayer;

final class TextInputWidgetKeyListener implements DialogInterface.OnKeyListener {

    final TextInputWidgetShowRunnable showRunnable;

    TextInputWidgetKeyListener(TextInputWidgetShowRunnable showRunnable) {
        this.showRunnable = showRunnable;
    }

    @Override
    public final boolean onKey(DialogInterface dialogInterface, int i, KeyEvent keyEvent) {
        if (1 != keyEvent.getAction() || (i != 25 && i != 24)) {
            return false;
        }
        SoundPlayer.getInstance().refreshAllChannelVolumes();
        return true;
    }
}
