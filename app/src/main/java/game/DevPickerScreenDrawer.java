package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarCanvas;
import uilayer.WidgetHitStyle;

/** Menu screen renderer (SCREEN_DEV_PICKER). */
final class DevPickerScreenDrawer {

    @FunctionalInterface
    interface TitleBarDraw {
        void draw(IkarCanvas canvas, int barWidth, int barHeight, int yOffset, String titleText);
    }

    @FunctionalInterface
    interface PanelDraw {
        void draw(IkarCanvas canvas, int panelLeft, int panelTop, int panelRight, int panelBottom);
    }

    @FunctionalInterface
    interface PageNavRegister {
        void register(IkarCanvas canvas, int barWidth, int barHeight, int yOffset);
    }

    @FunctionalInterface
    interface OfficeSubmenuDraw {
        void draw(IkarCanvas canvas);
    }

    private DevPickerScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel, PageNavRegister pageNav, OfficeSubmenuDraw officeSubmenu) {
        titleBar.draw(canvas, 218, 170, 11, GameSimulation.zzData.str(ZzDataStringId.DEV_PICKER_TITLE) + (GameSimulation.menuNav.pageIndex + 1) + "/3");
        pageNav.register(canvas, 218, 170, 11);
        panel.draw(canvas, 18, 85, 219, 195);
        int[] hofSortedRankIndices = new int[10];
        for (int hofRankIndex = 0; hofRankIndex < GameSimulation.hallOfFame.entryCount; hofRankIndex++) {
            hofSortedRankIndices[hofRankIndex] = hofRankIndex;
        }
        for (int hofInsertIndex = 0; hofInsertIndex < GameSimulation.hallOfFame.entryCount; hofInsertIndex++) {
            for (int hofBubbleIndex = hofInsertIndex; hofBubbleIndex > 0 && GameSimulation.hallOfFame.rankEntries[hofSortedRankIndices[hofBubbleIndex]].salesUnits > GameSimulation.hallOfFame.rankEntries[hofSortedRankIndices[hofBubbleIndex - 1]].salesUnits; hofBubbleIndex--) {
                int hofSwapTemp = hofSortedRankIndices[hofBubbleIndex - 1];
                hofSortedRankIndices[hofBubbleIndex - 1] = hofSortedRankIndices[hofBubbleIndex];
                hofSortedRankIndices[hofBubbleIndex] = hofSwapTemp;
            }
        }
        if (GameSimulation.menuNav.pageIndex == 0) {
            int unlockedThemeCount = 0;
            for (int themeScanIndex = 0; themeScanIndex < GameSimulation.catalog.internalThemeCount; themeScanIndex++) {
                if (GameSimulation.catalog.themeDefinitions[themeScanIndex].unlockState >= 2) {
                    unlockedThemeCount++;
                }
            }
            int unlockedConsoleCount = 0;
            for (int consoleScanIndex = 0; consoleScanIndex < GameSimulation.catalog.internalConsoleCount; consoleScanIndex++) {
                if (GameSimulation.catalog.consoleDefinitions[consoleScanIndex].unlockState >= 2) {
                    unlockedConsoleCount++;
                }
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1148], GameSimulation.economy.activeCompanyName), 120, 82, -1);
            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_PICKER_GAMES_COUNT), 30, 108);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_PICKER_HALL_OF_FAME), 30, 127);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_PICKER_FANS), 30, 146);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_PICKER_GENRE), 130, 108);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.LABEL_TYPE), 148, 127);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.LABEL_SALES), 148, 146);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_PICKER_CURRENT_PROFIT), 30, 165);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_PICKER_NET_INCOME), 30, 184);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 130, 115, 70, 69, 14, 14);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 130, 134, 84, 69, 14, 14);
            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1149], 32, 210);
            } else {
                GameUiDrawUtil.drawSmallUiText(canvas, GameSimulation.zzData.strings[1149], 22, 210);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1052], GameSimulation.formatNumberWithCommas(GameSimulation.booth.peakVisitorCount)), 208, 210, 1);
            } else {
                GameUiDrawUtil.drawSmallUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1052], GameSimulation.formatNumberWithCommas(GameSimulation.booth.peakVisitorCount)), 218, 210, 1);
            }
            GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.economy.fanCount), 208, 108, 1);
            GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.economy.themePopularity), 120, 108, 1);
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1190], String.valueOf(GameSimulation.gameCatalog.gamesReleasedCount)), 120, 127, 1);
                GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1190], String.valueOf(GameSimulation.economy.masterpieceGameCount)), 120, 146, 1);
            } else {
                GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.gameCatalog.gamesReleasedCount), 120, 127, 1);
                GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.economy.masterpieceGameCount), 120, 146, 1);
            }
            GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1070], String.valueOf(unlockedThemeCount)), 208, 127, 1);
            GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1070], String.valueOf(unlockedConsoleCount)), 208, 146, 1);
            int ledgerNetIncomeMan = 0;
            for (int ledgerCategoryIndex = 0; ledgerCategoryIndex < MoneyLedger.CATEGORY_COUNT; ledgerCategoryIndex++) {
                ledgerNetIncomeMan = (ledgerNetIncomeMan + GameSimulation.economy.moneyLedger.income(ledgerCategoryIndex, MoneyLedger.PERIOD_YEAR))
                        - GameSimulation.economy.moneyLedger.expense(ledgerCategoryIndex, MoneyLedger.PERIOD_YEAR);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(180, 200, 255));
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.fillUiRect(canvas, 104, ((((GameSimulation.menuNav.listRowIndex + 3) * 19) + 108) - 12) - 1, 106, 14);
            } else {
                GameUiDrawUtil.fillUiRect(canvas, 119, ((((GameSimulation.menuNav.listRowIndex + 3) * 19) + 108) - 12) - 1, 91, 14);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatUnitCountDisplay(GameSimulation.hallOfFame.rankEntries[hofSortedRankIndices[0]].salesUnits), 208, 165, 1);
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            if (ledgerNetIncomeMan < 0) {
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 0, 0));
            }
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatCostManDisplay(ledgerNetIncomeMan), 208, 184, 1);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 210 - ((GameSimulation.clock.animTick / 2) % 3), ((((GameSimulation.menuNav.listRowIndex + 3) * 19) + 108) - 12) + 2, 66, 0, 16, 10);
            GameDataArchive.createWidgetWithCell(canvas, 3, 104, 147, 106, 24, 917504);
            GameDataArchive.createWidgetWithCell(canvas, 3, 104, 166, 106, 24, 917505);
        } else if (GameSimulation.menuNav.pageIndex == 1) {
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            String companyFanCountSpec = GameSimulation.economy.activeCompanyName + "\t" + GameSimulation.formatNumberWithCommas(GameSimulation.economy.fanCount);
            GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2060], companyFanCountSpec), 120, 82, -1);
            officeSubmenu.draw(canvas);
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[2022], 30, 210);
            } else {
                GameUiDrawUtil.drawSmallUiText(canvas, GameSimulation.zzData.strings[2022], 30, 210);
            }
            int fanCountDeltaPercent = GameSimulation.yearEndStats.devPointsSum > 0 ? ((GameSimulation.economy.fanCount * 100) / GameSimulation.yearEndStats.devPointsSum) - 100 : 0;
            if (fanCountDeltaPercent > 0 && GameSimulation.yearEndStats.devPointsSum > 0) {
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 255));
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, "+ " + (((GameSimulation.economy.fanCount * 100) / GameSimulation.yearEndStats.devPointsSum) - 100) + "%", 204, 210, 1);
                } else {
                    GameUiDrawUtil.drawSmallUiTextAligned(canvas, "+ " + (((GameSimulation.economy.fanCount * 100) / GameSimulation.yearEndStats.devPointsSum) - 100) + "%", 204, 210, 1);
                }
            } else if (fanCountDeltaPercent < 0 && GameSimulation.yearEndStats.devPointsSum > 0) {
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, "- " + (-(((GameSimulation.economy.fanCount * 100) / GameSimulation.yearEndStats.devPointsSum) - 100)) + "%", 204, 210, 1);
                } else {
                    GameUiDrawUtil.drawSmallUiTextAligned(canvas, "- " + (-(((GameSimulation.economy.fanCount * 100) / GameSimulation.yearEndStats.devPointsSum) - 100)) + "%", 204, 210, 1);
                }
            } else if (fanCountDeltaPercent == 0) {
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                if (GameSimulation.yearEndStats.devPointsSum == 0) {
                    if (UiStringTable.isJapaneseLocale()) {
                        GameUiDrawUtil.drawUiTextAligned(canvas, "+ " + GameSimulation.economy.fanCount, 210, 210, 1);
                    } else {
                        GameUiDrawUtil.drawSmallUiTextAligned(canvas, "+ " + GameSimulation.economy.fanCount, 210, 210, 1);
                    }
                } else if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1150], 210, 210, 1);
                } else {
                    GameUiDrawUtil.drawSmallUiTextAligned(canvas, GameSimulation.zzData.strings[1150], 210, 210, 1);
                }
            }
            int yearStatCellIndex = 0;
            while (true) {
                int yearStatCellSlot = yearStatCellIndex;
                if (yearStatCellSlot >= 10) {
                    break;
                }
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.yearEndStats.grid[yearStatCellSlot % 5][yearStatCellSlot / 5].points), ((((yearStatCellSlot / 5) * 11) + 11) * 6) + 32, ((yearStatCellSlot % 5) * 17) + 106 + 6 + 7, 1);
                int yearStatPoints = GameSimulation.yearEndStats.grid[yearStatCellSlot % 5][yearStatCellSlot / 5].points;
                int yearStatBarWidthPx = yearStatPoints < 300 ? (yearStatPoints * 24) / 300 : yearStatPoints < 500 ? (((yearStatPoints - 300) * 6) / 200) + 24 : (((yearStatPoints - 500) * 8) / 499) + 30;
                if (yearStatBarWidthPx == 0 && yearStatPoints > 0) {
                    yearStatBarWidthPx = 1;
                }
                if (yearStatBarWidthPx > 0) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((((yearStatCellSlot / 5) * 11) + 11) * 6) + 35, ((yearStatCellSlot % 5) * 17) + 110, 134, 148, yearStatBarWidthPx, 8);
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((((yearStatCellSlot / 5) * 11) + 11) * 6) + 35, ((yearStatCellSlot % 5) * 17) + 110, 134, 156, yearStatBarWidthPx, 8);
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((((yearStatCellSlot / 5) * 11) + 11) * 6) + 35 + yearStatBarWidthPx, ((yearStatCellSlot % 5) * 17) + 110, 185, 148, 1, 8);
                }
                yearStatCellIndex = yearStatCellSlot + 1;
            }
        } else if (GameSimulation.menuNav.pageIndex == 2) {
            GameDataArchive.createWidgetWithStyle(canvas, 12, 219, 86, 3, 108, 1048576, WidgetHitStyle.withCustomStyleParams(new int[]{GameSimulation.devProject.pickerSlotCount, 6}));
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2057], 120, 82, -1);
            int releasedProjectSalesTotal = 0;
            int maxReleasedProjectSales = 0;
            for (int projectSlotScanIndex = 0; projectSlotScanIndex < GameSimulation.devProject.pickerSlotCount; projectSlotScanIndex++) {
                int projectSlot = GameSimulation.devProject.pickerSlotOrder[projectSlotScanIndex];
                releasedProjectSalesTotal += GameSimulation.devProject.slots[projectSlot].cumulativeSales;
                if (maxReleasedProjectSales < GameSimulation.devProject.slots[projectSlot].cumulativeSales) {
                    maxReleasedProjectSales = GameSimulation.devProject.slots[projectSlot].cumulativeSales;
                }
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(180, 200, 255));
            GameUiDrawUtil.fillUiRect(canvas, 25, ((GameSimulation.menuNav.listRowIndex * 16) + 106) - 13, 187, 14);
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            int devPickerListRowIndex = 0;
            while (true) {
                int devPickerRowSlot = devPickerListRowIndex;
                if (devPickerRowSlot >= 6) {
                    break;
                }
                if (GameSimulation.menuNav.scrollOffset + devPickerRowSlot < GameSimulation.devProject.pickerSlotCount) {
                    int devPickerProjectSlot = GameSimulation.devProject.pickerSlotOrder[GameSimulation.menuNav.scrollOffset + devPickerRowSlot];
                    canvas.setDrawColor(IkarCanvas.rgbColor(70, 50, 90));
                    canvas.setClipFromViewportAndDraw(1.0f, 0.0f, 95.0f, 240.0f);
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.devProject.slots[devPickerProjectSlot].title, 26, (devPickerRowSlot * 16) + 106);
                    canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatManAsThousands(GameSimulation.devProject.slots[devPickerProjectSlot].cumulativeSales / 10000, false), 143, (devPickerRowSlot * 16) + 106, 1);
                    canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                    GameUiDrawUtil.drawUiTextAligned(canvas, ((GameSimulation.devProject.slots[devPickerProjectSlot].cumulativeSales * 100) / releasedProjectSalesTotal) + "%", 210, (devPickerRowSlot * 16) + 106, 1);
                    int salesBarWidthPx = ((int) (GameSimulation.devProject.slots[devPickerProjectSlot].cumulativeSales * 38)) / maxReleasedProjectSales;
                    if (salesBarWidthPx < 3) {
                        salesBarWidthPx = 3;
                    }
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 143, (devPickerRowSlot * 16) + 96, 134, 148, salesBarWidthPx, 8);
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 143, (devPickerRowSlot * 16) + 96, 134, 156, salesBarWidthPx, 8);
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, salesBarWidthPx + 143, (devPickerRowSlot * 16) + 96, 185, 148, 1, 8);
                }
                GameDataArchive.createWidgetWithStyle(canvas, 9, 25, ((devPickerRowSlot * 16) + 106) - 13, 187, 14, 917504 | devPickerRowSlot, GameSimulation.menuNav.scrollOffset + devPickerRowSlot < GameSimulation.devProject.pickerSlotCount ? WidgetHitStyle.withStyleFlags(16).withHitRectInsets(25, 0, 3, 2) : null);
                devPickerListRowIndex = devPickerRowSlot + 1;
            }
            if (GameSimulation.menuNav.scrollOffset + GameSimulation.menuNav.listRowIndex < GameSimulation.devProject.pickerSlotCount) {
                GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1129], String.valueOf(GameSimulation.devProject.slots[GameSimulation.menuNav.scrollOffset + GameSimulation.menuNav.listRowIndex].genreLevel)), 210, 210, 1);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1128], 132, 210);
        }
    }
}
