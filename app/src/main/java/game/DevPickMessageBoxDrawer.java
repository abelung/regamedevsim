package game;

import gameui.GameDataArchive;
import ikar.android.util.UiStringTable;
import kui.IkarCanvas;

/** Message box renderer for the dev-pick flow ({@link GameSimulation#SCREEN_MESSAGE}). */
final class DevPickMessageBoxDrawer {

    @FunctionalInterface
    interface TitleBarDraw {
        void draw(IkarCanvas canvas, int barWidth, int barHeight, int yOffset, String titleText);
    }

    @FunctionalInterface
    interface PanelDraw {
        void draw(IkarCanvas canvas, int panelLeft, int panelTop, int panelRight, int panelBottom);
    }

    private DevPickMessageBoxDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel, GameSimulation gameSim) {
        int messagePageBaseIndex = GameSimulation.message.messageScrollPageIndex * 4;
        String[] pageLines = new String[4];
        int messagePageTextLength = 0;
        for (int lineIndex = 0; lineIndex < 4; lineIndex++) {
            pageLines[lineIndex] = GameSimulation.message.messageLineBuffer[messagePageBaseIndex + lineIndex];
            messagePageTextLength += pageLines[lineIndex].length();
        }
        if (GameSimulation.message.messageWrapWidthChars < messagePageTextLength) {
            GameSimulation.message.messageWrapWidthChars += 3;
        }
        if (GameSimulation.message.messageWrapWidthChars > messagePageTextLength) {
            GameSimulation.message.messageWrapWidthChars = messagePageTextLength;
        }
        titleBar.draw(canvas, 204, 132, 0, GameSimulation.zzData.str(ZzDataStringId.MESSAGE_BOX_TITLE));
        panel.draw(canvas, 25, 81, 214, 158);
        GameDataArchive.createWidget(canvas, 2, 0, 0, 240, 240);
        if (GameSimulation.message.messagePortraitBodyId >= 0 || GameSimulation.message.messagePortraitFaceId >= 0) {
            gameSim.drawStaffPortraitSprite(
                    canvas,
                    182,
                    150,
                    GameSimulation.message.messagePortraitBodyId,
                    GameSimulation.message.messagePortraitFaceId,
                    ((GameSimulation.clock.animTick / 6) % 2) + 8);
        } else if (GameSimulation.message.messagePortraitBodyId == -2) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 182, 161, 189, 0, 27, 21);
        }
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 170, 155, 115, 0, 7, 6);
        int[] revealCharsPerLine = revealCharsPerLine(GameSimulation.message.messageWrapWidthChars, pageLines);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 70, 170));
        for (int messageLineIndex = 0; messageLineIndex < 4; messageLineIndex++) {
            String revealedLine = pageLines[messageLineIndex].substring(0, revealCharsPerLine[messageLineIndex]);
            int lineY = (messageLineIndex * 16) + 102;
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiText(canvas, revealedLine, 36, lineY);
            } else {
                GameUiDrawUtil.drawSmallUiText(canvas, revealedLine, 36, lineY);
            }
        }
        if (messagePageTextLength <= GameSimulation.message.messageWrapWidthChars) {
            GameUiDrawUtil.blitSprite(
                    canvas,
                    GameSimulation.textures.mainUiSpriteSheet,
                    197,
                    149,
                    60,
                    0,
                    6,
                    ((GameSimulation.clock.animTick / 8) % 2) * 3);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.message.messageOkButtonLabel, 104, 178, -1);
    }

    private static int[] revealCharsPerLine(int wrapWidth, String[] pageLines) {
        int[] revealCharsPerLine = new int[4];
        int remaining = wrapWidth;
        for (int lineIndex = 0; lineIndex < 4 && remaining > 0; lineIndex++) {
            int lineLength = pageLines[lineIndex].length();
            revealCharsPerLine[lineIndex] = remaining <= lineLength ? remaining : lineLength;
            remaining -= revealCharsPerLine[lineIndex];
        }
        return revealCharsPerLine;
    }
}
