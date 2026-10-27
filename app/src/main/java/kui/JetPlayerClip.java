package kui;

import android.media.JetPlayer;
import android.media.MediaPlayer;
import ikar.android.util.IkarLogUtil;

public final class JetPlayerClip extends IkarSoundClip implements MediaPlayer.OnCompletionListener {

    private int playbackState;

    private JetPlayerClip(JetPlayer jetPlayer) {
        super(jetPlayer);
        this.playbackState = 0;
    }

    public static JetPlayerClip createFromResourceName(String resourceName) {
        int resolvedRawId = AssetPackLoader.resolveRawResourceId(resourceName);
        if (resolvedRawId == 0) {
            IkarLogUtil.logMessage("Failed to resolve resource ID for [" + resourceName + "].");
        }
        JetPlayer jetPlayer = JetPlayer.getJetPlayer();
        jetPlayer.loadJetFile(IApplication.getInstance().getResources().openRawResourceFd(resolvedRawId));
        return new JetPlayerClip(jetPlayer);
    }

    @Override
    public final void stopAndRelease() {
        if (this.playerHandle != null) {
            ((JetPlayer) this.playerHandle).clearQueue();
        }
        this.playbackState = 3;
    }

    @Override
    public final void playWithVolume(int volumeLevel, boolean muted) {
        stopAndRelease();
        if (this.channelIndex == 1 && muted) {
            return;
        }
        JetPlayer jetPlayer = (JetPlayer) this.playerHandle;
        this.playbackState = 2;
        jetPlayer.queueJetSegment(0, -1, 0, 0, 0, (byte) 0);
        jetPlayer.play();
    }

    @Override
    public final void dispose() {
        JetPlayer jetPlayer = (JetPlayer) this.playerHandle;
        jetPlayer.clearQueue();
        jetPlayer.closeJetFile();
        super.dispose();
    }

    @Override
    public final void applyVolume(int volumeLevel, boolean muted) {
    }

    @Override
    public final int getPlaybackState() {
        return this.playbackState;
    }

    @Override
    public final void onCompletion(MediaPlayer mediaPlayer) {
    }
}
