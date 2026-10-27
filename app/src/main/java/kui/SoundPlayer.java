package kui;

import android.app.KeyguardManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import ikar.android.util.ObjectList;

/**
 * Ikar audio manager — BGM/SE channel volumes, stream slots, keyguard pause.
 * Channels: 0 = BGM, 1 = SE
 */
public class SoundPlayer extends BroadcastReceiver {

    private static SoundPlayer instance = null;

    private int[] channelVolumeLevels = new int[2];

    private boolean[] channelMutedFlags = new boolean[2];

    private ObjectList activeClips;

    private IkarSoundClip[] streamSlots;

    private boolean audioPausedForKeyguard;

    private IkarSoundClip[] clipsToResumeOnUnlock;

    private boolean audioShutdownFlag;

    private SoundPlayer() {
        this.activeClips = null;
        this.audioShutdownFlag = false;
        this.activeClips = new ObjectList();
        this.channelVolumeLevels[0] = 127;
        this.channelVolumeLevels[1] = 127;
        this.channelMutedFlags[0] = false;
        this.channelMutedFlags[1] = false;
        this.streamSlots = new IkarSoundClip[4];
        IApplication app = IApplication.getInstance();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.media.RINGER_MODE_CHANGED");
        app.registerReceiver(this, intentFilter);
        this.audioShutdownFlag = false;
    }

    public static SoundPlayer getInstance() {
        if (instance == null) {
            instance = new SoundPlayer();
        }
        return instance;
    }

    protected final int findStreamSlotForPriority(int minPriority) {
        for (int slotIndex = 0; slotIndex < this.streamSlots.length; slotIndex++) {
            if (this.streamSlots[slotIndex] == null) {
                return slotIndex;
            }
        }
        for (int priorityScan = 0; priorityScan <= minPriority; priorityScan++) {
            for (int slotIndex = 0; slotIndex < this.streamSlots.length; slotIndex++) {
                if (this.streamSlots[slotIndex].streamPriority == priorityScan) {
                    return -1;
                }
            }
        }
        return -1;
    }

    public final void setChannelVolume(int channelIndex, int volumeLevel) {
        this.channelVolumeLevels[channelIndex] = volumeLevel;
        for (int clipIndex = 0; clipIndex < this.activeClips.size; clipIndex++) {
            IkarSoundClip soundClip = (IkarSoundClip) this.activeClips.items[clipIndex];
            if (channelIndex == soundClip.channelIndex) {
                soundClip.applyVolume(this.channelVolumeLevels[channelIndex], this.channelMutedFlags[channelIndex]);
            }
        }
    }

    protected final void assignStreamSlot(int slotIndex, IkarSoundClip soundClip) {
        if (this.streamSlots[slotIndex] != null) {
            releaseStreamSlot(slotIndex);
        }
        this.streamSlots[slotIndex] = soundClip;
    }

    public final void setChannelMuted(int channelIndex, boolean muted) {
        this.channelMutedFlags[channelIndex] = muted;
        for (int clipIndex = 0; clipIndex < this.activeClips.size; clipIndex++) {
            IkarSoundClip soundClip = (IkarSoundClip) this.activeClips.items[clipIndex];
            if (channelIndex == soundClip.channelIndex) {
                soundClip.applyVolume(this.channelVolumeLevels[channelIndex], this.channelMutedFlags[channelIndex]);
            }
        }
    }

    protected final void registerActiveClip(IkarSoundClip soundClip) {
        if (this.activeClips.contains(soundClip)) {
            return;
        }
        this.activeClips.add(soundClip);
    }

    public final void refreshAllChannelVolumes() {
        setChannelVolume(0, this.channelVolumeLevels[0]);
        setChannelMuted(0, this.channelMutedFlags[0]);
        setChannelVolume(1, this.channelVolumeLevels[1]);
        setChannelMuted(1, this.channelMutedFlags[1]);
    }

    protected final void releaseStreamSlot(int slotIndex) {
        if (this.streamSlots[slotIndex] == null) {
            return;
        }
        try {
            IkarSoundClip soundClip = this.streamSlots[slotIndex];
            this.streamSlots[slotIndex] = null;
            soundClip.stopAndRelease();
        } catch (Exception e) {
        }
    }

    protected final void unregisterActiveClip(IkarSoundClip soundClip) {
        this.activeClips.remove(soundClip);
    }

    public final void resumeAfterKeyguardPause() {
        IApplication app = IApplication.getInstance();
        if (!((KeyguardManager) app.getSystemService("keyguard")).inKeyguardRestrictedInputMode() && app.isActivityStarted() && this.audioPausedForKeyguard) {
            this.audioPausedForKeyguard = false;
            if (this.clipsToResumeOnUnlock != null) {
                for (int clipIndex = 0; clipIndex < this.clipsToResumeOnUnlock.length; clipIndex++) {
                    IkarSoundClip soundClip = this.clipsToResumeOnUnlock[clipIndex];
                    soundClip.playWithVolume(this.channelVolumeLevels[soundClip.channelIndex], this.channelMutedFlags[soundClip.channelIndex]);
                }
                this.clipsToResumeOnUnlock = null;
            }
        }
    }

    public final void playClipIfAllowed(IkarSoundClip soundClip) {
        if (this.audioShutdownFlag) {
            return;
        }
        soundClip.playWithVolume(this.channelVolumeLevels[soundClip.channelIndex], this.channelMutedFlags[soundClip.channelIndex]);
    }

    public final void pauseForKeyguardOrBackground() {
        if (this.audioPausedForKeyguard) {
            return;
        }
        this.audioPausedForKeyguard = true;
        this.clipsToResumeOnUnlock = new IkarSoundClip[0];
        if (this.activeClips != null) {
            this.clipsToResumeOnUnlock = new IkarSoundClip[this.activeClips.size];
            for (int clipIndex = 0; clipIndex < this.clipsToResumeOnUnlock.length; clipIndex++) {
                this.clipsToResumeOnUnlock[clipIndex] = (IkarSoundClip) this.activeClips.items[clipIndex];
            }
        }
        for (int clipIndex = 0; clipIndex < IkarSoundClip.allRegisteredClips.size; clipIndex++) {
            try {
                ((IkarSoundClip) IkarSoundClip.allRegisteredClips.items[clipIndex]).stopAndRelease();
            } catch (Exception e) {
            }
        }
    }

    protected final void releaseClipFromAllSlots(IkarSoundClip soundClip) {
        for (int slotIndex = 0; slotIndex < this.streamSlots.length; slotIndex++) {
            if (this.streamSlots[slotIndex] == soundClip) {
                releaseStreamSlot(slotIndex);
            }
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
    }
}
