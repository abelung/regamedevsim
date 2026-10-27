package game;

import kui.IkarBitmap;
import kui.IkarCanvas;

/** Shared UI blit, fill, and text helpers bound to {@link GameSimulation#viewport}. */
public final class GameUiDrawUtil {

    private GameUiDrawUtil() {
    }

    public static void fillUiRect(IkarCanvas canvas, int x, int y, int width, int height) {
        if (width < 0 || height < 0) {
            return;
        }
        canvas.fillRect(x, y, width, height);
    }

    public static void drawUiText(IkarCanvas canvas, String text, int x, int y) {
        drawUiTextAligned(canvas, text, x, y, 0);
    }

    public static void drawUiTextAligned(IkarCanvas canvas, String text, int x, int y, int alignMode) {
        if (alignMode == -1) {
            canvas.drawTextCenter(text, x - (GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(text) / 2), y - 12);
        } else if (alignMode == 0) {
            canvas.drawTextCenter(text, x, y - 12);
        } else if (alignMode == 1) {
            canvas.drawTextCenter(text, x - GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(text), y - 12);
        }
    }

    public static void blitSprite(IkarCanvas canvas, IkarBitmap texture, int destX, int destY, int srcX, int srcY, int width, int height) {
        if (texture == null) {
            return;
        }
        canvas.drawBitmap(texture, destX, destY, srcX, srcY, width, height);
    }

    public static void blitSpriteStretch(IkarCanvas canvas, IkarBitmap texture, int destX, int destY, int destWidth, int destHeight, int srcX, int srcY, int srcWidth, int srcHeight) {
        if (texture == null) {
            return;
        }
        canvas.drawBitmapScaled(texture, destX, destY, destWidth, destHeight, srcX, srcY, srcWidth, srcHeight);
    }

    public static void drawSmallUiText(IkarCanvas canvas, String text, int x, int y) {
        drawSmallUiTextAligned(canvas, text, x, y, 0);
    }

    public static void drawSmallUiTextAligned(IkarCanvas canvas, String text, int x, int y, int alignMode) {
        int previousFontTier = GameSimulation.viewport.uiFontRenderer.getFontSizeTierIndex();
        GameSimulation.viewport.uiFontRenderer.setFontSizeTier(10);
        canvas.setFontContext(GameSimulation.viewport.uiFontRenderer);
        if (alignMode == -1) {
            canvas.drawTextCenter(text, x - (GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(text) / 2), y - 12);
        } else if (alignMode == 0) {
            canvas.drawTextCenter(text, x, y - 12);
        } else if (alignMode == 1) {
            canvas.drawTextCenter(text, x - GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(text), y - 12);
        }
        GameSimulation.viewport.uiFontRenderer.setFontSizeTier(previousFontTier);
        canvas.setFontContext(GameSimulation.viewport.uiFontRenderer);
    }
}
