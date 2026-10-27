package kui;

final class ClearFullscreenFlagsRunnable implements Runnable {

    final IkarSurfaceView IkarSurfaceView;

    ClearFullscreenFlagsRunnable(IkarSurfaceView surfaceView) {
        this.IkarSurfaceView = surfaceView;
    }

    @Override
    public final void run() {
        IApplication.getInstance().getWindow().clearFlags(1024);
    }
}
