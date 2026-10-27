package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarCanvas;
import game.ItemCatalogEntry;

/** Menu screen renderer (SCREEN_ITEM_SHOP). */
final class ItemShopScreenDrawer {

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

    private ItemShopScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel, AnnouncementShow announcement) {
        int selectedCatalogIndex = GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.pickerIndex];
        ItemCatalogEntry catalogItem = GameSimulation.catalog.itemCatalogEntries[selectedCatalogIndex];
        int boothSubScreenPhase = GameSimulation.booth.subScreenPhase;
        titleBar.draw(canvas, 208, 138, 11, GameSimulation.zzData.strings[1944] + (GameSimulation.menuNav.pickerIndex + 1) + "/" + GameSimulation.menuNav.listItemCount);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, catalogItem.name, 120, 98, -1);
        panel.draw(canvas, 23, 101, 215, 179);
        GameDataArchive.createWidgetWithCell(canvas, 1, (30 - ((GameSimulation.clock.animTick / 2) % 3)) + 5, 66, 4, 8, 16);
        GameDataArchive.createWidgetWithCell(canvas, 1, (((GameSimulation.clock.animTick / 2) % 3) + 206) - 5, 66, 4, 8, 18);
        canvas.setDrawColor(IkarCanvas.rgbColor(241, 248, 240));
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.pcSpriteSheet, 35, 112, ((selectedCatalogIndex % 5) * 46) + 0, ((selectedCatalogIndex / 5) * 40) + 96, 46, 40);
        if (boothSubScreenPhase == 0) {
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 63, 171));
            int itemUseDevPointCost = GameSimulation.calcItemUseDevPointCost(selectedCatalogIndex);
            if (itemUseDevPointCost > 0) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 96, 155, 132, 129, 18, 18);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1572], 119, 170);
                if (GameSimulation.economy.totalDevPoints < itemUseDevPointCost) {
                    canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                } else {
                    canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                }
                GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(itemUseDevPointCost), 204, 170, 1);
            } else {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[2054], 96, 170);
            }
        } else if (boothSubScreenPhase == 1) {
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1573], 96, 170);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.formatMoneyDisplay(GameSimulation.calcItemCatalogPriceMan(selectedCatalogIndex)), 132, 170);
        }
        boolean showItemStockCount = true;
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        if (catalogItem.ownedCount == 0) {
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1], 83, 170, 1);
            } else {
                GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(0), 83, 170, 1);
            }
        } else if (catalogItem.unlockState == 1) {
            GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1070], String.valueOf(catalogItem.ownedCount)), 83, 170, 1);
        } else {
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1574], 83, 170, 1);
            } else {
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1574], 59, 170, -1);
            }
            showItemStockCount = false;
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        if (UiStringTable.isJapaneseLocale()) {
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1575], 35, 170);
        } else if (showItemStockCount) {
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1575], 33, 170);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        announcement.show(catalogItem.description, 15, 2);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.message.messageLineBuffer[0], 96, 131);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.message.messageLineBuffer[1], 96, 146);
        canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
        GameUiDrawUtil.fillUiRect(canvas, 94, 181, 52, 14);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((GameSimulation.clock.animTick / 3) % 2) + 144, 184, 66, 0, 16, 10);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        if (boothSubScreenPhase == 0) {
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1115], 120, 194, -1);
        } else if (boothSubScreenPhase == 1) {
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1576], 120, 194, -1);
        }
        GameDataArchive.createWidget(canvas, 2, 94, 181, 52, 14);
    }
}
