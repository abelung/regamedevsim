package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarBitmap;
import kui.IkarCanvas;

/** Dev-progress screen renderer (SCREEN_RELEASE_CONFIRM = 22). */
final class ReleaseConfirmScreenDrawer {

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

    @FunctionalInterface
    interface AudioPlayer {
        void play(int trackGroup, int trackIndex);
    }

    interface DialogAnimState {
        int getDialogClosePhase();

        int[] getOrCreateDialogFrameAnimState();
    }

    private ReleaseConfirmScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel, StaffPortraitDraw staffPortrait, AudioPlayer audioPlayer, DialogAnimState dialogAnim) {
        titleBar.draw(canvas, 220, 170, 11, GameSimulation.zzData.strings[2064]);
        panel.draw(canvas, 12, 65, 227, 196);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 16, 70, 0, 0, 207, 122);
        canvas.setDrawColor(IkarCanvas.rgbColor(250, 250, 250));
        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 160.0f, 240.0f);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.gameCatalog.games[GameSimulation.gameCatalog.currentGameIndex].gameTitle, 52, 88);
        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
        int dialogClosePhase = dialogAnim.getDialogClosePhase();
        if (dialogClosePhase % 2 == 0) {
            GameSimulation.cutsceneOverlay.animTick++;
        }
        int[] dialogFrameAnimState = dialogAnim.getOrCreateDialogFrameAnimState();
        int reviewCategoryIndex = 0;
        while (true) {
            int reviewCategorySlot = reviewCategoryIndex;
            if (reviewCategorySlot >= 4) {
                break;
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(72, 72, 72));
            int reviewDisplayScore;
            if (GameSimulation.cutsceneOverlay.animTick > (reviewCategorySlot * 18) + 16) {
                if (GameSimulation.cutsceneOverlay.animTick == (reviewCategorySlot * 18) + 16 + 1) {
                    if (GameSimulation.catalog.reviewCategories[reviewCategorySlot].score >= 8) {
                        audioPlayer.play(1, 0);
                    } else {
                        audioPlayer.play(1, 3);
                    }
                }
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.reviewCategories[reviewCategorySlot].quoteLine, 52, (reviewCategorySlot * 24) + 114);
                reviewDisplayScore = GameSimulation.catalog.reviewCategories[reviewCategorySlot].score;
            } else {
                if (GameSimulation.cutsceneOverlay.animTick > ((reviewCategorySlot * 18) + 16) - 10) {
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1132], 52, (reviewCategorySlot * 24) + 114);
                }
                int reviewRevealScore;
                if (dialogClosePhase % 2 == 0) {
                    reviewRevealScore = GameSimulation.randomInt(10) + 1;
                } else {
                    reviewRevealScore = dialogFrameAnimState[reviewCategorySlot];
                }
                dialogFrameAnimState[reviewCategorySlot] = reviewRevealScore;
                reviewDisplayScore = reviewRevealScore;
            }
            canvas.setClipFromViewportAndDraw(24.0f, (((reviewCategorySlot * 24) + 113) - 12) - 6, 16.0f, 20.0f);
            if (reviewCategorySlot == 0) {
                staffPortrait.draw(canvas, 24, (((reviewCategorySlot * 24) + 113) - 12) - 6, 4, 0, 4);
            } else if (reviewCategorySlot == 1) {
                staffPortrait.draw(canvas, 24, (((reviewCategorySlot * 24) + 113) - 12) - 6, 7, 8, 4);
            } else if (reviewCategorySlot == 2) {
                staffPortrait.draw(canvas, 24, (((reviewCategorySlot * 24) + 113) - 12) - 6, 29, 2, 4);
            } else if (reviewCategorySlot == 3) {
                staffPortrait.draw(canvas, 24, (((reviewCategorySlot * 24) + 113) - 12) - 6, 22, 7, 4);
            }
            canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
            if (reviewDisplayScore >= 10) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 197, (((reviewCategorySlot * 24) + 114) - 12) + 1, 141, 30, 10, 11);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 206, (((reviewCategorySlot * 24) + 114) - 12) + 1, 131, 30, 10, 11);
            } else {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 202, (((reviewCategorySlot * 24) + 114) - 12) + 1, (reviewDisplayScore * 10) + 131, 30, 10, 11);
            }
            reviewCategoryIndex = reviewCategorySlot + 1;
        }
        if (GameSimulation.cutsceneOverlay.animTick > 80) {
            if (GameSimulation.cutsceneOverlay.animTick == 81) {
                audioPlayer.play(1, 0);
            }
            int nextReleaseCutsceneStep = GameSimulation.cutsceneOverlay.step + 1;
            GameSimulation.cutsceneOverlay.step = nextReleaseCutsceneStep;
            if (nextReleaseCutsceneStep > 6) {
                GameSimulation.cutsceneOverlay.step = 6;
            }
            int releaseScoreDigitOffsetY = (GameSimulation.cutsceneOverlay.step * 12) / 6;
            canvas.setClipFromViewportAndDraw(97.0f, 199.0f, 20.0f, 11.0f);
            if (GameSimulation.gameCatalog.games[GameSimulation.gameCatalog.currentGameIndex].reviewTotal / 10 > 0) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 97, releaseScoreDigitOffsetY + 187, ((GameSimulation.gameCatalog.games[GameSimulation.gameCatalog.currentGameIndex].reviewTotal / 10) * 10) + 131, 30, 10, 11);
            }
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 107, releaseScoreDigitOffsetY + 187, ((GameSimulation.gameCatalog.games[GameSimulation.gameCatalog.currentGameIndex].reviewTotal % 10) * 10) + 131, 30, 10, 11);
            canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2063], 120, 210, -1);
            } else {
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2063], 113, 210, -1);
            }
            if (GameSimulation.gameCatalog.games[GameSimulation.gameCatalog.currentGameIndex].reviewTotal >= 32) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 162, 75, 67, 161, 54, 14);
                if (GameSimulation.gameCatalog.games[GameSimulation.gameCatalog.currentGameIndex].reviewTotal >= 36) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 178, 59, 208, 148, 21, 15);
                } else {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 178, 59, 187, 148, 21, 15);
                }
            }
            GameDataArchive.createWidget(canvas, 4, 0, 0, 240, 240);
        }
        if (GameSimulation.cutsceneOverlay.animTick > 86 && (GameSimulation.cutsceneOverlay.animTick / 2) % 2 == 0) {
            GameSimulation.cutsceneOverlay.ready = 1;
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 196, 205, 82, 0, 8, 4);
        }
    }
}
