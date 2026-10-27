package game;

/**
 * Shared overlay cutscene timer reused across training, desk swap, release confirm,
 * year stats, education, and hall-of-fame screens ({@link #animTick}, {@link #step}, {@link #ready}).
 */
public final class CutsceneOverlayState {

    public int animTick;

    public int step;

    public int ready;

    public int returnScreenId;

    public void reset() {
        animTick = 0;
        step = 0;
        ready = 0;
        returnScreenId = 0;
    }
}
