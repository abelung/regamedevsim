package kui;

final class SetFullscreenFlagsRunnable implements Runnable {

    final IkarSurfaceView IkarSurfaceView;

    SetFullscreenFlagsRunnable(IkarSurfaceView surfaceView) {
        this.IkarSurfaceView = surfaceView;
    }

    @Override
    public final void run() {
        IApplication.getInstance().getWindow().addFlags(1024);
    }
}
