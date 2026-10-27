package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarCanvas;

/** Menu screen renderer (SCREEN_ITEM_USE). */
final class ItemUseScreenDrawer {

    @FunctionalInterface
    interface TitleBarDraw {
        void draw(IkarCanvas canvas, int barWidth, int barHeight, int yOffset, String titleText);
    }

    @FunctionalInterface
    interface PanelDraw {
        void draw(IkarCanvas canvas, int panelLeft, int panelTop, int panelRight, int panelBottom);
    }

    @FunctionalInterface
    interface AnnouncementShow {
        void show(String text, int wrapColumnCount, int linesPerPage);
    }

    private ItemUseScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel, AnnouncementShow announcement) {
        titleBar.draw(canvas, 218, 170, 11, GameSimulation.zzData.strings[2053]);
        panel.draw(canvas, 18, 85, 220, 179);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1577], 31, 82);
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1098], 198, 82, 1);
        canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
        GameUiDrawUtil.fillUiRect(canvas, 27, (GameSimulation.menuNav.listRowIndex * 16) + 93, 184, 14);
        for (int directorListRowIndex = 0; directorListRowIndex < 5; directorListRowIndex++) {
            GameDataArchive.createWidgetWithStyle(canvas, 7, 27, (directorListRowIndex * 16) + 93, 184, 14, 917504 | directorListRowIndex, null);
            if ((GameSimulation.menuNav.pageIndex * 5) + directorListRowIndex < GameSimulation.menuNav.listItemCount) {
                int directorPickerIndex = GameSimulation.menuNav.listItemIds[(GameSimulation.menuNav.pageIndex * 5) + directorListRowIndex];
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.directorDefinitions[directorPickerIndex].name, 31, (directorListRowIndex * 16) + 106);
                GameUiDrawUtil.drawUiTextAligned(canvas, "+" + GameSimulation.catalog.directorDefinitions[directorPickerIndex].costMultiplierPercent + "%", 210, (directorListRowIndex * 16) + 106, 1);
            }
        }
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 190, 188, 189, 0, 27, 21);
        int selectedDirectorIndex = GameSimulation.menuNav.listItemIds[(GameSimulation.menuNav.pageIndex * 5) + GameSimulation.menuNav.listRowIndex];
        announcement.show(GameSimulation.catalog.directorDefinitions[selectedDirectorIndex].description, 15, 2);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.message.messageLineBuffer[0], 102, 194, -1);
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.message.messageLineBuffer[1], 102, 210, -1);
    }
}
