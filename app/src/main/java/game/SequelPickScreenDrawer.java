package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarBitmap;
import kui.IkarCanvas;

/** Dev-progress screen renderer (SCREEN_SEQUEL_PICK = 23). */
final class SequelPickScreenDrawer {

    @FunctionalInterface
    interface TitleBarDraw {
        void draw(IkarCanvas canvas, int barWidth, int barHeight, int yOffset, String titleText);
    }

    @FunctionalInterface
    interface PanelDraw {
        void draw(IkarCanvas canvas, int panelLeft, int panelTop, int panelRight, int panelBottom);
    }

    @FunctionalInterface
    interface HardSpriteLoader {
        void ensureLoaded(IkarBitmap sprite, int spriteIndex);
    }

    private SequelPickScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel, HardSpriteLoader hardSpriteLoader) {
        GameSimulation.gameCatalog.currentGameIndex = GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.pickerIndex];
        int currentGameIndex = GameSimulation.gameCatalog.currentGameIndex;
        Game currentGame = GameSimulation.gameCatalog.games[currentGameIndex];
        int boothSubScreenPhase = GameSimulation.booth.subScreenPhase;
        if (boothSubScreenPhase == 0) {
            titleBar.draw(canvas, 218, 170, 11, GameSimulation.zzData.strings[1133] + (GameSimulation.menuNav.pickerIndex + 1) + "/" + GameSimulation.menuNav.listItemCount);
        } else {
            titleBar.draw(canvas, 218, 170, 11, GameSimulation.zzData.strings[2062] + (GameSimulation.menuNav.pickerIndex + 1) + "/" + GameSimulation.menuNav.listItemCount);
        }
        panel.draw(canvas, 18, 85, 220, 195);
        GameDataArchive.createWidgetWithCell(canvas, 1, 30 - ((GameSimulation.clock.animTick / 2) % 3), 49, 4, 8, 16);
        GameDataArchive.createWidgetWithCell(canvas, 1, ((GameSimulation.clock.animTick / 2) % 3) + 206, 49, 4, 8, 18);
        GameDataArchive.createWidget(canvas, 4, 0, 85, 240, 110);
        if (GameSimulation.menuNav.scrollOffset == 0) {
            IkarBitmap releasedGameHardSprite = GameSimulation.sprites.hardSpriteTextures[currentGame.hardSpriteIndex];
            hardSpriteLoader.ensureLoaded(releasedGameHardSprite, currentGame.hardSpriteIndex);
            GameUiDrawUtil.blitSprite(canvas, releasedGameHardSprite, 28, 106, 0, 0, releasedGameHardSprite.getLogicWidth(), releasedGameHardSprite.getLogicHeight());
            if (currentGame.reviewTotal >= 32) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 41, 96, 67, 161, 54, 14);
                if (currentGame.reviewTotal >= 36) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 57, 80, 208, 148, 21, 15);
                } else {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 57, 80, 187, 148, 21, 15);
                }
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            if (UiStringTable.isJapaneseLocale()) {
                canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 136.0f, 240.0f);
                GameUiDrawUtil.drawUiText(canvas, currentGame.gameTitle, 30, 82);
                canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatUnitCountDisplay(currentGame.cumulativeUnitsSold), 210, 82, 1);
            } else {
                canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 120.0f, 240.0f);
                GameUiDrawUtil.drawUiText(canvas, currentGame.gameTitle, 20, 82);
                canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatUnitCountDisplay(currentGame.cumulativeUnitsSold), 222, 82, 1);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1134], 120, 145);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1135], 120, 164);
            if (currentGame.revenueYen >= 1000000) {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1136], 120, 183);
            } else {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1137], 120, 183);
            }
            String gameReleaseDateSpec = ((currentGame.releaseWeek / 48) + 1) + "\t" + (((currentGame.releaseWeek / 4) - ((currentGame.releaseWeek / 48) * 12)) + 1) + "\t" + ((currentGame.releaseWeek % 4) + 1);
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiText(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1066], gameReleaseDateSpec), 30, 210);
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1138], 174, 210, 1);
            } else {
                GameUiDrawUtil.drawUiText(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1066], gameReleaseDateSpec), 24, 210);
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1138], 192, 210, 1);
            }
            String salesPeakWeekLabel = currentGame.salesChartPeakWeek == 0 ? GameSimulation.zzData.strings[1067] : currentGame.salesChartPeakWeek == 31 ? GameSimulation.zzData.strings[1068] : IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1062], String.valueOf(currentGame.salesChartPeakWeek));
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            int salesPeakLabelOffsetX = UiStringTable.isJapaneseLocale() ? 0 : 6;
            GameUiDrawUtil.drawUiTextAligned(canvas, salesPeakWeekLabel, salesPeakLabelOffsetX + 210, 210, 1);
            GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1065], String.valueOf(currentGame.reviewTotal)), 210, 145, 1);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 120, 95, 70, 69, 14, 14);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 120, 114, 84, 69, 14, 14);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.themeDefinitions[currentGame.themeId].name, 140, 107);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.consoleDefinitions[currentGame.consoleId].displayName, 140, 126);
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatCostManDisplay(currentGame.devCost), 210, 164, 1);
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatCostManDisplay(currentGame.revenueYen), 210, 183, 1);
            GameUiDrawUtil.drawUiTextAligned(canvas, currentGame.snapshotTitle, 68, 186, -1);
        }
    }
}
