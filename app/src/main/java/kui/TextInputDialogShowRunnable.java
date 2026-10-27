package kui;

import android.app.AlertDialog;
import android.widget.EditText;

final class TextInputDialogShowRunnable implements Runnable {

    final IkarSurfaceView IkarSurfaceView;

    TextInputDialogShowRunnable(IkarSurfaceView surfaceView) {
        this.IkarSurfaceView = surfaceView;
    }

    @Override
    public final void run() {
        IApplication app = IApplication.getInstance();
        IkarSurfaceView surfaceView = this.IkarSurfaceView;
        surfaceView.textInputEditText = new EditText(app);
        surfaceView.textInputEditText.setText(surfaceView.textInputResultText);
        AlertDialog.Builder builder = new AlertDialog.Builder(app);
        builder.setView(surfaceView.textInputEditText);
        builder.setOnCancelListener(new TextInputDialogCancelListener(this));
        builder.setOnKeyListener(new TextInputDialogKeyListener(this));
        builder.show();
    }
}
