package kui;

import android.content.DialogInterface;
import android.widget.EditText;

final class TextInputDialogCancelListener implements DialogInterface.OnCancelListener {

    final TextInputDialogShowRunnable showRunnable;

    TextInputDialogCancelListener(TextInputDialogShowRunnable showRunnable) {
        this.showRunnable = showRunnable;
    }

    @Override
    public final void onCancel(DialogInterface dialogInterface) {
        IkarSurfaceView surfaceView = this.showRunnable.IkarSurfaceView;
        surfaceView.textInputResultText = surfaceView.textInputEditText.getText().toString();
        IkarSurfaceView.clearTextInputDialogFlag(surfaceView);
    }
}
