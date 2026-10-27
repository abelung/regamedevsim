package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import kui.IkarCanvas;
import uilayer.WidgetHitStyle;

/** Menu screen renderer ({@link ScreenNavigationState#SCREEN_GAME_EXPO_BOOTH}). */
final class GameExpoBoothScreenDrawer {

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

    private GameExpoBoothScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel, StaffPortraitDraw staffPortrait) {
        titleBar.draw(canvas, 218, 170, 11, GameSimulation.zzData.strings[2045]);
        panel.draw(canvas, 18, 85, 220, 179);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[2044], 31, 82);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1098], 178, 82);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[2043], 24, 194);
        GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1052], GameSimulation.formatNumberWithCommas(GameSimulation.booth.peakVisitorCount)), 132, 210, 1);
        canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
        GameUiDrawUtil.fillUiRect(canvas, 27, ((GameSimulation.menuNav.listRowIndex * 16) + 106) - 13, 184, 14);
        for (int boothTierRowIndex = 0; boothTierRowIndex < 5; boothTierRowIndex++) {
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[boothTierRowIndex + 1340], 31, (boothTierRowIndex * 16) + 106);
            if (boothTierRowIndex > 0) {
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatCostManDisplay(CompanyEconomyState.themeSalesPointThresholds[boothTierRowIndex]), 210, (boothTierRowIndex * 16) + 106, 1);
            }
            GameDataArchive.createWidgetWithStyle(canvas, 8, 27, ((boothTierRowIndex * 16) + 106) - 13, 184, 14, 917504 | boothTierRowIndex, GameSimulation.menuNav.scrollOffset * boothTierRowIndex < 5 ? WidgetHitStyle.withStyleFlags(16) : null);
        }
        if (GameSimulation.menuNav.listRowIndex > 0) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 170, 181, 148, 196, 16, 31);
        }
        if (GameSimulation.menuNav.listRowIndex == 2) {
            staffPortrait.draw(canvas, 150, 181, 40, 23, 4);
            staffPortrait.draw(canvas, 190, 181, 40, 23, 8);
        }
        if (GameSimulation.menuNav.listRowIndex == 3) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 150, 182, 132, 196, 16, 31);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 190, 182, 164, 196, 16, 31);
        }
        if (GameSimulation.menuNav.listRowIndex == 4) {
            staffPortrait.draw(canvas, 138, 181, 40, 23, 4);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 154, 182, 132, 196, 16, 31);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 186, 182, 164, 196, 16, 31);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 202, 182, 180, 196, 16, 31);
        }
    }
}
