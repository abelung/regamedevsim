package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarBitmap;
import kui.IkarCanvas;

/** Dev-progress screen renderer (SCREEN_RELEASE_MESSAGE = 25). */
final class ReleaseMessageScreenDrawer {

    @FunctionalInterface
    interface TitleBarDraw {
        void draw(IkarCanvas canvas, int barWidth, int barHeight, int yOffset, String titleText);
    }

    @FunctionalInterface
    interface PanelDraw {
        void draw(IkarCanvas canvas, int panelLeft, int panelTop, int panelRight, int panelBottom);
    }

    @FunctionalInterface
    interface GameOverSequenceDraw {
        void draw(IkarCanvas canvas, int releaseCutsceneOfficeBgIndex);
    }

    private ReleaseMessageScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, GameOverSequenceDraw gameOverSequence) {
        titleBar.draw(canvas, 218, 170, 11, GameSimulation.zzData.strings[1139]);
        gameOverSequence.draw(canvas, GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex);
        if ((GameSimulation.message.messageLineCount - 1) / 3 <= 1 && GameSimulation.message.messagePortraitPickIndex >= 0) {
            GameSimulation.message.messageAdvanceBlinkTick += 49;
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
        GameUiDrawUtil.fillUiRect(canvas, 20, 158, 200, 49);
        int nextMessageAdvanceBlinkTick = GameSimulation.message.messageAdvanceBlinkTick + 1;
        GameSimulation.message.messageAdvanceBlinkTick = nextMessageAdvanceBlinkTick;
        int messageRevealClipHeight = nextMessageAdvanceBlinkTick * 2;
        if (messageRevealClipHeight >= 49) {
            messageRevealClipHeight = 49;
        }
        canvas.setClipFromViewportAndDraw(20.0f, 158.0f, 200.0f, messageRevealClipHeight);
        int savedFontSizeTier = GameSimulation.viewport.uiFontRenderer.getFontSizeTierIndex();
        if (!UiStringTable.isJapaneseLocale()) {
            GameSimulation.viewport.uiFontRenderer.setFontSizeTier(10);
            canvas.setFontContext(GameSimulation.viewport.uiFontRenderer);
        }
        int messageTextOffsetX;
        if (GameSimulation.message.messagePortraitCompactLayout == 0) {
            int messageLineWidthPx = 0;
            for (int messageLineIndex = 0; messageLineIndex < 3; messageLineIndex++) {
                if (messageLineWidthPx < GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(GameSimulation.message.messageLineBuffer[(GameSimulation.message.messageScrollPageIndex * 3) + messageLineIndex])) {
                    messageLineWidthPx = GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(GameSimulation.message.messageLineBuffer[(GameSimulation.message.messageScrollPageIndex * 3) + messageLineIndex]);
                }
            }
            messageTextOffsetX = 120 - (messageLineWidthPx / 2);
            if (messageTextOffsetX < 22) {
                messageTextOffsetX = 22;
            }
            for (int messageLineRowIndex = 0; messageLineRowIndex < 3; messageLineRowIndex++) {
                canvas.setDrawColor(IkarCanvas.rgbColor(220, 240, 255));
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.message.messageLineBuffer[(GameSimulation.message.messageScrollPageIndex * 3) + messageLineRowIndex], 120 - (messageLineWidthPx / 2), ((messageLineRowIndex + 4) * 16) + 108 + 1);
                    canvas.setDrawColor(IkarCanvas.rgbColor(30, 70, 170));
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.message.messageLineBuffer[(GameSimulation.message.messageScrollPageIndex * 3) + messageLineRowIndex], 120 - (messageLineWidthPx / 2), ((messageLineRowIndex + 4) * 16) + 108);
                } else {
                    GameUiDrawUtil.drawSmallUiText(canvas, GameSimulation.message.messageLineBuffer[(GameSimulation.message.messageScrollPageIndex * 3) + messageLineRowIndex], messageTextOffsetX, ((messageLineRowIndex + 4) * 16) + 108 + 1);
                    canvas.setDrawColor(IkarCanvas.rgbColor(30, 70, 170));
                    GameUiDrawUtil.drawSmallUiText(canvas, GameSimulation.message.messageLineBuffer[(GameSimulation.message.messageScrollPageIndex * 3) + messageLineRowIndex], messageTextOffsetX, ((messageLineRowIndex + 4) * 16) + 108);
                }
            }
        } else {
            messageTextOffsetX = 120;
            for (int messageLineRowIndex = 0; messageLineRowIndex < 3; messageLineRowIndex++) {
                canvas.setDrawColor(IkarCanvas.rgbColor(220, 240, 255));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.message.messageLineBuffer[(GameSimulation.message.messageScrollPageIndex * 3) + messageLineRowIndex], 120, ((messageLineRowIndex + 4) * 16) + 108 + 1, -1);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 70, 170));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.message.messageLineBuffer[(GameSimulation.message.messageScrollPageIndex * 3) + messageLineRowIndex], 120, ((messageLineRowIndex + 4) * 16) + 108, -1);
            }
        }
        if (GameSimulation.message.messageScrollPageIndex >= (GameSimulation.message.messageLineCount - 1) / 3 && GameSimulation.message.messagePortraitPickIndex >= 0) {
            canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
            GameUiDrawUtil.fillUiRect(canvas, ((GameSimulation.message.messagePortraitPickIndex * 64) + 88) - 25, 191, 50, 14);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((GameSimulation.clock.animTick / 6) % 2) + (((GameSimulation.message.messagePortraitPickIndex * 60) + 108) - 1), 194, 66, 0, 16, 10);
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1917], 88, 204, -1);
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1918], 152, 204, -1);
            GameDataArchive.createWidgetWithCell(canvas, 3, 56, 183, 64, 32, 1114112);
            GameDataArchive.createWidgetWithCell(canvas, 3, 120, 183, 64, 32, 1114113);
        } else if (GameSimulation.message.messageAdvanceBlinkTick >= 17 && (GameSimulation.clock.animTick / 3) % 2 == 0) {
            if (messageTextOffsetX > 22 || GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(GameSimulation.message.messageLineBuffer[(GameSimulation.message.messageScrollPageIndex * 3) + 2]) + messageTextOffsetX < 208) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 208, 200, 60, 0, 6, 3);
            } else {
                canvas.setClipFromViewportAndDraw(208.0f, 209.0f, 214.0f, 212.0f);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 208, 209, 60, 0, 6, 3);
            }
        }
        if (!UiStringTable.isJapaneseLocale()) {
            GameSimulation.viewport.uiFontRenderer.setFontSizeTier(savedFontSizeTier);
            canvas.setFontContext(GameSimulation.viewport.uiFontRenderer);
        }
        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
        GameDataArchive.createWidget(canvas, 4, 0, 0, 240, 240);
    }
}
