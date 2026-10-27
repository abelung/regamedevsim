package gameui;

import android.widget.Toast;
import kui.IApplication;

final class ScreenshotResultToastLongRunnable implements Runnable {

    final GameDataArchive archive;

    ScreenshotResultToastLongRunnable(GameDataArchive archive) {
        this.archive = archive;
    }

    @Override
    public final void run() {
        IApplication app = this.archive.app;
        String message = this.archive.screenshotResultMessage;
        Toast.makeText(app, message, Toast.LENGTH_LONG).show();
    }
}
