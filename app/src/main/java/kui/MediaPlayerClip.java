package kui;

import android.media.MediaPlayer;
import android.os.Build;
import ikar.android.util.IkarLogUtil;

public final class MediaPlayerClip extends IkarSoundClip implements MediaPlayer.OnCompletionListener, Runnable {

    private static int needsStopBeforeRelease = -1;

    private int rawResourceId;

    private int playbackState;

    private MediaPlayerClip() {
        super(null);
        this.playbackState = 0;
        if (needsStopBeforeRelease == -1) {
            String[] nexusModelNames = {"Nexus 4", "Nexus 5", "Nexus 7", "Nexus 10"};
            boolean isNexusDevice = false;
            for (int modelIndex = 0; modelIndex < nexusModelNames.length; modelIndex++) {
                if (Build.MODEL.equals(nexusModelNames[modelIndex])) {
                    isNexusDevice = true;
                    break;
                }
            }
            needsStopBeforeRelease = isNexusDevice ? 0 : 1;
        }
    }

    public static MediaPlayerClip createFromResourceName(String resourceName) {
        int resolvedRawId = AssetPackLoader.resolveRawResourceId(resourceName);
        if (resolvedRawId == 0) {
            IkarLogUtil.logMessage("Failed to resolve resource ID for [" + resourceName + "].");
        }
        MediaPlayerClip clip = new MediaPlayerClip();
        clip.rawResourceId = resolvedRawId;
        return clip;
    }

    @Override
    public final void stopAndRelease() {
        try {
            SoundPlayer soundPlayer = SoundPlayer.getInstance();
            soundPlayer.releaseClipFromAllSlots(this);
            if (this.loopMode != 0) {
                soundPlayer.unregisterActiveClip(this);
            }
            if (this.playerHandle != null) {
                MediaPlayer mediaPlayer = (MediaPlayer) this.playerHandle;
                if (needsStopBeforeRelease == 1) {
                    int stopRetryCount = 0;
                    while (true) {
                        try {
                            mediaPlayer.stop();
                            break;
                        } catch (IllegalStateException e) {
                            stopRetryCount++;
                            if (stopRetryCount > 10) {
                                break;
                            } else {
                                Thread.yield();
                            }
                        }
                    }
                }
                mediaPlayer.setOnCompletionListener(null);
                mediaPlayer.release();
            }
        } catch (Throwable th) {
        } finally {
            this.playerHandle = null;
            this.playbackState = 3;
        }
    }

    @Override
    public final void playWithVolume(int volumeLevel, boolean muted) {
        SoundPlayer soundPlayer = SoundPlayer.getInstance();
        try {
            if (this.playerHandle != null && this.playbackState == 2 && ((MediaPlayer) this.playerHandle).isPlaying()) {
                MediaPlayer mediaPlayer = (MediaPlayer) this.playerHandle;
                applyVolume(volumeLevel, muted);
                mediaPlayer.seekTo(0);
                return;
            }
            stopAndRelease();
            if (this.channelIndex == 1 && muted) {
                return;
            }
            if (this.loopMode != 0) {
                this.streamPriority = 2;
            } else if (this.channelIndex == 0) {
                this.streamPriority = 1;
            } else {
                this.streamPriority = 0;
            }
            int slotIndex = soundPlayer.findStreamSlotForPriority(this.streamPriority);
            if (slotIndex != -1) {
                soundPlayer.releaseStreamSlot(slotIndex);
                MediaPlayer mediaPlayer = MediaPlayer.create(IApplication.getInstance(), this.rawResourceId);
                this.playerHandle = mediaPlayer;
                applyVolume(volumeLevel, muted);
                if (this.loopMode != 0) {
                    soundPlayer.registerActiveClip(this);
                }
                mediaPlayer.setOnCompletionListener(this);
                this.playbackState = 2;
                soundPlayer.assignStreamSlot(slotIndex, this);
                mediaPlayer.start();
            }
        } catch (Throwable th) {
            stopAndRelease();
        }
    }

    @Override
    public final void dispose() {
        stopAndRelease();
        super.dispose();
    }

    @Override
    public final void applyVolume(int volumeLevel, boolean muted) {
        if (this.playerHandle == null) {
            return;
        }
        try {
            MediaPlayer mediaPlayer = (MediaPlayer) this.playerHandle;
            if (muted) {
                mediaPlayer.setVolume(0.0f, 0.0f);
            } else {
                mediaPlayer.setVolume(volumeLevel / 255.0f, volumeLevel / 255.0f);
            }
        } catch (Throwable th) {
            stopAndRelease();
        }
    }

    @Override
    public final int getPlaybackState() {
        return this.playbackState;
    }

    @Override
    public final void onCompletion(MediaPlayer mediaPlayer) {
        if (this.loopMode == 0) {
            stopAndRelease();
            return;
        }
        try {
            new Thread(this).start();
        } catch (Throwable th) {
            stopAndRelease();
        }
    }

    @Override
    public final void run() {
        int startRetryCount = 0;
        try {
            MediaPlayer mediaPlayer = (MediaPlayer) this.playerHandle;
            if (mediaPlayer == null) {
                return;
            }
            mediaPlayer.seekTo(0);
            while (true) {
                try {
                    if (startRetryCount == 0) {
                        throw new IllegalStateException();
                    }
                    mediaPlayer.start();
                    return;
                } catch (IllegalStateException e) {
                    startRetryCount++;
                    if (startRetryCount > 10) {
                        return;
                    } else {
                        Thread.yield();
                    }
                }
            }
        } catch (Throwable th) {
            if (this.playerHandle != null) {
                stopAndRelease();
            }
        }
    }
}
