package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarCanvas;

/** Menu screen renderer (SCREEN_RELEASE_CUTSCENE). */
final class ReleaseCutsceneScreenDrawer {

    @FunctionalInterface
    interface TitleBarDraw {
        void draw(IkarCanvas canvas, int barWidth, int barHeight, int yOffset, String titleText);
    }

    @FunctionalInterface
    interface PanelDraw {
        void draw(IkarCanvas canvas, int panelLeft, int panelTop, int panelRight, int panelBottom);
    }

    @FunctionalInterface
    interface StaffPortraitDraw {
        void draw(IkarCanvas canvas, int x, int y, int bodySpriteId, int faceSpriteId, int frameIndex);
    }

    private ReleaseCutsceneScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel, StaffPortraitDraw staffPortrait) {
        titleBar.draw(canvas, 218, 170, 11, GameSimulation.zzData.strings[1139]);
        panel.draw(canvas, 18, 70, 220, 209);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 20, 72, 0, 0, 198, 82);
        canvas.setClipFromViewportAndDraw(20.0f, 72.0f, 198.0f, 82.0f);
        for (int paradeFanIndex = 0; paradeFanIndex < GameSimulation.releaseCutscene.releaseParadeFanCount; paradeFanIndex++) {
            GameSimulation.releaseCutscene.paradeEntities[paradeFanIndex].animTick++;
            staffPortrait.draw(canvas, (paradeFanIndex * 18) + 10, 120, GameSimulation.releaseCutscene.paradeEntities[paradeFanIndex].bodySpriteId, GameSimulation.releaseCutscene.paradeEntities[paradeFanIndex].faceSpriteId, ((GameSimulation.releaseCutscene.paradeEntities[paradeFanIndex].animTick / 3) % 2) + 8);
        }
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, ((GameSimulation.releaseCutscene.releaseParadeFanCount * 18) + 16) - 28, 105, 198, 0, 35, 47);
        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 58, 141, 0, 82, 160, 13);
        int nextMessageAdvanceBlinkTick = GameSimulation.message.messageAdvanceBlinkTick + 1;
        GameSimulation.message.messageAdvanceBlinkTick = nextMessageAdvanceBlinkTick;
        int messageRevealClipHeight = nextMessageAdvanceBlinkTick * 3;
        if (messageRevealClipHeight >= 49) {
            messageRevealClipHeight = 49;
            GameSimulation.cutsceneOverlay.ready = 1;
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(231, 248, 255));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.message.messageLineBuffer[0], 120, 90, -1);
        canvas.setClipFromViewportAndDraw(28.0f, 154.0f, 182.0f, messageRevealClipHeight);
        int messageTextBaseY = GameSimulation.message.messageLineBuffer[(GameSimulation.message.messageScrollPageIndex * 3) + 2].equals("") ? 177 : 169;
        for (int messageLineRowIndex = 0; messageLineRowIndex < 3; messageLineRowIndex++) {
            canvas.setDrawColor(IkarCanvas.rgbColor(220, 240, 255));
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.message.messageLineBuffer[(GameSimulation.message.messageScrollPageIndex * 3) + messageLineRowIndex], 120, (messageLineRowIndex * 16) + messageTextBaseY + 1, -1);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 70, 170));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.message.messageLineBuffer[(GameSimulation.message.messageScrollPageIndex * 3) + messageLineRowIndex], 120, (messageLineRowIndex * 16) + messageTextBaseY, -1);
            } else {
                GameUiDrawUtil.drawSmallUiTextAligned(canvas, GameSimulation.message.messageLineBuffer[(GameSimulation.message.messageScrollPageIndex * 3) + messageLineRowIndex], 120, (messageLineRowIndex * 16) + messageTextBaseY + 1, -1);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 70, 170));
                GameUiDrawUtil.drawSmallUiTextAligned(canvas, GameSimulation.message.messageLineBuffer[(GameSimulation.message.messageScrollPageIndex * 3) + messageLineRowIndex], 120, (messageLineRowIndex * 16) + messageTextBaseY, -1);
            }
        }
        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
        if (GameSimulation.cutsceneOverlay.ready == 1 && (GameSimulation.clock.animTick / 3) % 2 == 0) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 202, 197, 60, 0, 6, 3);
        }
        GameDataArchive.createWidget(canvas, 4, 0, 0, 240, 240);
    }
}
