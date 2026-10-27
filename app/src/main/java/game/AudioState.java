package game;

import kui.SoundPlayer;

/** BGM track selection, channel volumes, and timed mute/restore flags. */
public final class AudioState {

    public int savedBgmTrackIndex;

    public int savedBgmTrackForRestore;

    public final int[] soundVolumeLevels = new int[2];

    public int audioCommandKind;

    public int audioCommandArg;

    public int bgmMuteOverrideFlag;

    public long bgmMuteStartTimeMs;

    public int bgmRestorePendingFlag;

    public long bgmRestoreStartTimeMs;

    public void tickBgmMuteRestore() {
        SoundPlayer soundPlayer = SoundPlayer.getInstance();
        if (bgmMuteOverrideFlag == 1 && System.currentTimeMillis() - bgmMuteStartTimeMs > 8560) {
            bgmMuteOverrideFlag = 0;
            soundPlayer.setChannelVolume(0, soundVolumeLevels[0] * 51);
            soundPlayer.setChannelMuted(0, soundVolumeLevels[0] == 0);
        }
        if (bgmRestorePendingFlag != 1 || System.currentTimeMillis() - bgmRestoreStartTimeMs <= 6060) {
            return;
        }
        bgmRestoreStartTimeMs = 0L;
        soundPlayer.setChannelVolume(0, soundVolumeLevels[0] * 51);
        soundPlayer.setChannelMuted(0, soundVolumeLevels[0] == 0);
    }
}
