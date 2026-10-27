package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarBitmap;
import kui.IkarCanvas;

/** Dev-progress screen renderer (SCREEN_STAFF_ASSIGN = 20). */
final class StaffAssignScreenDrawer {

    @FunctionalInterface
    interface TitleBarDraw {
        void draw(IkarCanvas canvas, int barWidth, int barHeight, int yOffset, String titleText);
    }

    @FunctionalInterface
    interface PanelDraw {
        void draw(IkarCanvas canvas, int panelLeft, int panelTop, int panelRight, int panelBottom);
    }

    private StaffAssignScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel) {
        if (GameSimulation.menuNav.pickerIndex == 0) {
            String staffAssignTitleText = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2067], GameSimulation.economy.activeCompanyName);
            if (UiStringTable.isJapaneseLocale()) {
                titleBar.draw(canvas, 218, 200, 0, staffAssignTitleText);
            } else {
                titleBar.draw(canvas, 218, 210, 5, staffAssignTitleText);
            }
        } else if (GameSimulation.menuNav.pickerIndex == 1) {
            titleBar.draw(canvas, 218, 180, 11, GameSimulation.zzData.strings[2066] + (GameSimulation.menuNav.scrollOffset + 1) + "/3");
        }
        int[] hofSortedRankIndices = new int[10];
        for (int hofRankIndex = 0; hofRankIndex < GameSimulation.hallOfFame.entryCount; hofRankIndex++) {
            hofSortedRankIndices[hofRankIndex] = hofRankIndex;
        }
        for (int hofSortOuterIndex = 0; hofSortOuterIndex < GameSimulation.hallOfFame.entryCount; hofSortOuterIndex++) {
            for (int hofBubbleIndex = hofSortOuterIndex; hofBubbleIndex > 0 && GameSimulation.hallOfFame.rankEntries[hofSortedRankIndices[hofBubbleIndex]].salesUnits > GameSimulation.hallOfFame.rankEntries[hofSortedRankIndices[hofBubbleIndex - 1]].salesUnits; hofBubbleIndex--) {
                int hofSwapTemp = hofSortedRankIndices[hofBubbleIndex - 1];
                hofSortedRankIndices[hofBubbleIndex - 1] = hofSortedRankIndices[hofBubbleIndex];
                hofSortedRankIndices[hofBubbleIndex] = hofSwapTemp;
            }
        }
        if (GameSimulation.menuNav.pickerIndex == 0) {
            final int hofListRowYOffset;
            if (UiStringTable.isJapaneseLocale()) {
                panel.draw(canvas, 18, 46, 222, 211);
                hofListRowYOffset = 0;
            } else {
                panel.draw(canvas, 18, 56, 222, 221);
                canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1102], 56, 54);
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1103], 216, 54, 1);
                hofListRowYOffset = 10;
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            if (GameSimulation.hallOfFame.entryCount == 0) {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1], 28, hofListRowYOffset + 68);
            }
            for (int hofListRowIndex = 0; hofListRowIndex < 10; hofListRowIndex++) {
                if (hofListRowIndex < GameSimulation.hallOfFame.entryCount) {
                    canvas.setDrawColor(IkarCanvas.rgbColor(220, 220, 255));
                    GameUiDrawUtil.fillUiRect(canvas, 24, (hofListRowIndex * 15) + 64 + 4 + hofListRowYOffset, 192, 1);
                    canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                    GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1062], String.valueOf(hofListRowIndex + 1)), 45, (hofListRowIndex * 15) + 64 + 4 + hofListRowYOffset, 1);
                    canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                    if (UiStringTable.isJapaneseLocale()) {
                        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 136.0f, 240.0f);
                    } else {
                        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 144.0f, 240.0f);
                    }
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.hallOfFame.rankEntries[hofSortedRankIndices[hofListRowIndex]].title, 48, (hofListRowIndex * 15) + 64 + 4 + hofListRowYOffset);
                    canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
                    if (GameSimulation.hallOfFame.rankEntries[hofSortedRankIndices[hofListRowIndex]].salesUnits > 0) {
                        if (UiStringTable.isJapaneseLocale()) {
                            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatUnitCountDisplay(GameSimulation.hallOfFame.rankEntries[hofSortedRankIndices[hofListRowIndex]].salesUnits), 216, (hofListRowIndex * 15) + 64 + 4 + hofListRowYOffset, 1);
                        } else {
                            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatNumberWithCommas(GameSimulation.hallOfFame.rankEntries[hofSortedRankIndices[hofListRowIndex]].salesUnits), 216, (hofListRowIndex * 15) + 64 + 4 + hofListRowYOffset, 1);
                        }
                    }
                }
            }
        } else if (GameSimulation.menuNav.pickerIndex == 1) {
            GameDataArchive.createWidgetWithCell(canvas, 1, 30 - ((GameSimulation.clock.animTick / 2) % 3), 44, 4, 8, 16);
            GameDataArchive.createWidgetWithCell(canvas, 1, ((GameSimulation.clock.animTick / 2) % 3) + 206, 44, 4, 8, 18);
            panel.draw(canvas, 18, 79, 222, 201);
            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[GameSimulation.menuNav.scrollOffset + 1180], ((GameSimulation.menuNav.scrollOffset + 2) * 6) + 28, 75);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1121], 118, 75);
            final int ledgerExpenseColumnX;
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1122], 175, 75);
                ledgerExpenseColumnX = 211;
            } else {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1122], 170, 75);
                ledgerExpenseColumnX = 216;
            }
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1086], 52, 215);
            for (int ledgerCategoryIndex = 0; ledgerCategoryIndex < 7; ledgerCategoryIndex++) {
                canvas.setDrawColor(IkarCanvas.rgbColor(240, 240, 255));
                GameUiDrawUtil.fillUiRect(canvas, 26, (ledgerCategoryIndex * 15) + 90 + 0 + 11, 185, 1);
                canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[ledgerCategoryIndex + 1770], 28, (ledgerCategoryIndex * 15) + 101);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 230));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatMoneyMan(GameSimulation.economy.moneyLedger.income(ledgerCategoryIndex, 2 - GameSimulation.menuNav.scrollOffset), false), 154, (ledgerCategoryIndex * 15) + 101, 1);
                canvas.setDrawColor(IkarCanvas.rgbColor(230, 30, 30));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatMoneyMan(GameSimulation.economy.moneyLedger.expense(ledgerCategoryIndex, 2 - GameSimulation.menuNav.scrollOffset), false), ledgerExpenseColumnX, (ledgerCategoryIndex * 15) + 101, 1);
            }
            int ledgerIncomeTotalMan = 0;
            for (int ledgerCategoryIndex = 0; ledgerCategoryIndex < MoneyLedger.CATEGORY_COUNT; ledgerCategoryIndex++) {
                ledgerIncomeTotalMan += GameSimulation.economy.moneyLedger.income(ledgerCategoryIndex, 2 - GameSimulation.menuNav.scrollOffset);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 230));
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatMoneyMan(ledgerIncomeTotalMan, false), 154, 215, 1);
            int ledgerExpenseTotalMan = 0;
            for (int ledgerCategoryIndex = 0; ledgerCategoryIndex < MoneyLedger.CATEGORY_COUNT; ledgerCategoryIndex++) {
                ledgerExpenseTotalMan += GameSimulation.economy.moneyLedger.expense(ledgerCategoryIndex, 2 - GameSimulation.menuNav.scrollOffset);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(230, 30, 30));
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatMoneyMan(ledgerExpenseTotalMan, false), ledgerExpenseColumnX, 215, 1);
        }
    }
}
