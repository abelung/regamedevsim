package gameui;

import android.widget.Toast;
import kui.IApplication;

final class ScreenshotResultToastShortRunnable implements Runnable {

    final GameDataArchive archive;

    ScreenshotResultToastShortRunnable(GameDataArchive archive) {
        this.archive = archive;
    }

    @Override
    public final void run() {
        IApplication app = this.archive.app;
        String message = this.archive.screenshotResultMessage;
        Toast.makeText(app, message, Toast.LENGTH_SHORT).show();
    }
}
