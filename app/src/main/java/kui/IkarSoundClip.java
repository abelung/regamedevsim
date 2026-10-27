package kui;

import ikar.android.util.ObjectList;

public abstract class IkarSoundClip {

    protected static ObjectList allRegisteredClips = new ObjectList();

    protected Object playerHandle;

    protected String clipLabel = "";

    protected int channelIndex = 1;

    protected int loopMode = 0;

    protected int streamPriority = 1;

    public IkarSoundClip(Object playerHandle) {
        this.playerHandle = playerHandle;
        allRegisteredClips.add(this);
    }

    public abstract void stopAndRelease();

    public final void setChannelIndex(int channelIndex) {
        this.channelIndex = channelIndex;
    }

    public abstract void playWithVolume(int volumeLevel, boolean muted);

    public final void setClipLabel(String clipLabel) {
        this.clipLabel = clipLabel;
    }

    public void dispose() {
        this.playerHandle = null;
        this.channelIndex = 0;
        this.channelIndex = 0;
        allRegisteredClips.remove(this);
    }

    public abstract void applyVolume(int volumeLevel, boolean muted);

    public abstract int getPlaybackState();

    public final void enableLoop() {
        this.loopMode = -1;
    }

    public String toString() {
        return "[" + this.clipLabel + "] " + super.toString();
    }
}
