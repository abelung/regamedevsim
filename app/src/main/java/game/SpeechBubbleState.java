package game;

import kui.IkarBitmap;

/** Speech-bubble glyph presets, sprite sheet, and bug-stat bubble texture. */
public final class SpeechBubbleState {

    public int presetWriteIndex;

    public int presetCount;

    public IkarBitmap spriteSheet;

    public IkarBitmap bugBubbleTexture;

    public final SpeechBubblePreset[] presets = new SpeechBubblePreset[64];

    public SpeechBubbleState() {
        for (int presetIndex = 0; presetIndex < presets.length; presetIndex++) {
            presets[presetIndex] = new SpeechBubblePreset();
        }
    }
}
