package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarBitmap;
import kui.IkarCanvas;

/** Dev setup screen renderer for the dev-pick flow ({@link GameSimulation#SCREEN_DEV_SETUP}). */
final class DevPickDevSetupScreenDrawer {

    private static final int STAT_ROW_COUNT = 5;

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

    private DevPickDevSetupScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel, HardSpriteLoader hardSpriteLoader) {
        int selectedGenreId = GameSimulation.devProject.selectedGenreId;
        int projectHardSpriteIndex = GameSimulation.devProject.slots[selectedGenreId].hardSpriteIndex;
        IkarBitmap projectHardSprite = GameSimulation.sprites.hardSpriteTextures[projectHardSpriteIndex];
        drawTitleBar(canvas, titleBar);
        panel.draw(canvas, 17, 85, 223, 195);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        if (GameSimulation.devProject.isConsole()) {
            drawConsoleProjectContent(canvas, hardSpriteLoader, selectedGenreId, projectHardSprite, projectHardSpriteIndex);
        } else if (GameSimulation.devProject.isGameOrSequel()) {
            drawGameOrSequelContent(canvas, hardSpriteLoader, selectedGenreId, projectHardSprite, projectHardSpriteIndex);
        }
        if (GameSimulation.devProject.isEngineUpgrade()) {
            drawEngineUpgradeContent(canvas);
        } else {
            drawDevStatsContent(canvas);
        }
    }

    private static void drawTitleBar(IkarCanvas canvas, TitleBarDraw titleBar) {
        if (GameSimulation.devProject.isConsole()) {
            if (GameSimulation.sequelSales.sourceGameIndex == -1) {
                titleBar.draw(canvas, 220, 170, 11, GameSimulation.zzData.strings[1988]);
            } else {
                titleBar.draw(
                        canvas,
                        220,
                        170,
                        11,
                        IkarStringUtil.formatIndexedPlaceholders(
                                GameSimulation.zzData.strings[1989],
                                GameSimulation.gameCatalog.games[GameSimulation.sequelSales.sourceGameIndex].gameTitle));
            }
            return;
        }
        if (GameSimulation.devProject.isEngineUpgrade()) {
            titleBar.draw(canvas, 220, 170, 11, GameSimulation.zzData.strings[2000]);
            return;
        }
        titleBar.draw(canvas, 220, 170, 11, GameSimulation.zzData.strings[2001]);
    }

    private static void drawConsoleProjectContent(
            IkarCanvas canvas,
            HardSpriteLoader hardSpriteLoader,
            int selectedGenreId,
            IkarBitmap projectHardSprite,
            int projectHardSpriteIndex) {
        hardSpriteLoader.ensureLoaded(projectHardSprite, projectHardSpriteIndex);
        GameUiDrawUtil.blitSprite(
                canvas,
                projectHardSprite,
                26,
                92,
                0,
                0,
                projectHardSprite.getLogicWidth(),
                projectHardSprite.getLogicHeight());
        canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
        int sequelPickerCursorOffsetX = drawSequelPickerHighlight(canvas);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1111], 84, 210, -1);
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1893], 156, 210, -1);
        createSequelPickerWidgets(canvas);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(
                canvas,
                GameSimulation.devProject.slots[selectedGenreId].title
                        + " "
                        + GameSimulation.gameCatalog.games[GameSimulation.gameCatalog.currentGameIndex].gameTitle,
                120,
                82,
                -1);
        GameUiDrawUtil.blitSprite(
                canvas,
                GameSimulation.textures.mainUiSpriteSheet,
                ((((GameSimulation.menuNav.pickerIndex * 72) + 120) - 6) - ((GameSimulation.clock.animTick / 3) % 2))
                        + sequelPickerCursorOffsetX,
                200,
                66,
                0,
                16,
                10);
    }

    private static int drawSequelPickerHighlight(IkarCanvas canvas) {
        if (UiStringTable.isJapaneseLocale()) {
            GameUiDrawUtil.fillUiRect(canvas, (((GameSimulation.menuNav.pickerIndex * 72) + 60) - 2) - 6, 197, 64, 14);
            return 0;
        }
        if (GameSimulation.menuNav.pickerIndex == 0) {
            GameUiDrawUtil.fillUiRect(canvas, ((((GameSimulation.menuNav.pickerIndex * 72) + 60) - 2) - 6) - 6, 197, 74, 14);
            return 5;
        }
        GameUiDrawUtil.fillUiRect(canvas, (((GameSimulation.menuNav.pickerIndex * 72) + 60) - 2) - 6, 197, 64, 14);
        return 0;
    }

    private static void createSequelPickerWidgets(IkarCanvas canvas) {
        GameDataArchive.createWidgetWithCell(canvas, 3, 52, 191, 64, 26, 851968);
        GameDataArchive.createWidgetWithCell(canvas, 3, 124, 191, 64, 26, 851969);
    }

    private static void drawGameOrSequelContent(
            IkarCanvas canvas,
            HardSpriteLoader hardSpriteLoader,
            int selectedGenreId,
            IkarBitmap projectHardSprite,
            int projectHardSpriteIndex) {
        hardSpriteLoader.ensureLoaded(projectHardSprite, projectHardSpriteIndex);
        GameUiDrawUtil.blitSprite(
                canvas,
                projectHardSprite,
                26,
                92,
                0,
                0,
                projectHardSprite.getLogicWidth(),
                projectHardSprite.getLogicHeight());
        canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
        GameUiDrawUtil.fillUiRect(canvas, (((GameSimulation.menuNav.pickerIndex * 72) + 60) - 2) - 6, 197, 64, 14);
        canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1892], 84, 210, -1);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1893], 156, 210, -1);
        createSequelPickerWidgets(canvas);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        if (GameSimulation.sequelSales.sourceGameIndex == -1) {
            GameUiDrawUtil.drawUiTextAligned(
                    canvas,
                    GameSimulation.devProject.slots[selectedGenreId].title + GameSimulation.zzData.strings[1891],
                    120,
                    82,
                    -1);
        } else {
            GameUiDrawUtil.drawUiTextAligned(
                    canvas,
                    GameSimulation.devProject.slots[selectedGenreId].title
                            + IkarStringUtil.formatIndexedPlaceholders(
                                    GameSimulation.zzData.strings[1112],
                                    GameSimulation.gameCatalog.games[GameSimulation.sequelSales.sourceGameIndex].gameTitle),
                    120,
                    82,
                    -1);
        }
        GameUiDrawUtil.blitSprite(
                canvas,
                GameSimulation.textures.mainUiSpriteSheet,
                (((GameSimulation.menuNav.pickerIndex * 72) + 108) + 0) - ((GameSimulation.clock.animTick / 3) % 2),
                200,
                66,
                0,
                16,
                10);
    }

    private static void drawEngineUpgradeContent(IkarCanvas canvas) {
        int activeContractSlotIndex = GameSimulation.devContracts.activeContractSlotIndex;
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        GameUiDrawUtil.drawUiTextAligned(
                canvas,
                GameSimulation.catalog.devContractBlueprints[GameSimulation.devContracts.contractSlots[activeContractSlotIndex].blueprintId].name,
                120,
                82,
                -1);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(
                canvas,
                IkarStringUtil.formatIndexedPlaceholders(
                        GameSimulation.zzData.strings[1890],
                        String.valueOf(GameSimulation.devContracts.contractSlots[activeContractSlotIndex].upgradeWeeksRemaining)),
                120,
                188,
                -1);
        int engineUpgradeRowIndex = 0;
        for (int engineStatCategoryIndex = 0; engineStatCategoryIndex < 4; engineStatCategoryIndex++) {
            int engineUpgradeStatTarget =
                    GameSimulation.devContracts.contractSlots[activeContractSlotIndex].upgradeStatTargets[engineStatCategoryIndex];
            if (engineUpgradeStatTarget <= 0) {
                continue;
            }
            int engineUpgradeRowY = (engineUpgradeRowIndex * 34) + 102;
            drawEngineUpgradeStatRow(canvas, engineStatCategoryIndex, engineUpgradeRowY, engineUpgradeStatTarget);
            engineUpgradeRowIndex++;
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1987], 120, 210, -1);
    }

    private static void drawEngineUpgradeStatRow(
            IkarCanvas canvas,
            int engineStatCategoryIndex,
            int engineUpgradeRowY,
            int engineUpgradeStatTarget) {
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 108, engineUpgradeRowY + 17, 109, 116, 11, 11);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1889], 98, (engineUpgradeRowY + 12) - 1);
        int staffStatValue = GameSimulation.staffDevStats.stats.get(engineStatCategoryIndex);
        blitStatDigits(canvas, 98, engineUpgradeRowY + 17, staffStatValue, 139);
        int targetStatDigitOffsetX = String.valueOf(engineUpgradeStatTarget).length();
        blitStatDigit(canvas, (targetStatDigitOffsetX * 9) + 110, engineUpgradeRowY + 17, engineUpgradeStatTarget % 10, 139);
        if (engineUpgradeStatTarget >= 10) {
            blitStatDigit(
                    canvas,
                    ((targetStatDigitOffsetX * 9) + 110) - 9,
                    engineUpgradeRowY + 17,
                    (engineUpgradeStatTarget / 10) % 10,
                    139);
        }
        if (engineUpgradeStatTarget >= 100) {
            blitStatDigit(
                    canvas,
                    ((targetStatDigitOffsetX * 9) + 110) - 18,
                    engineUpgradeRowY + 17,
                    (engineUpgradeStatTarget / 100) % 10,
                    139);
        }
        GameUiDrawUtil.blitSprite(
                canvas,
                GameSimulation.textures.mainUiSpriteSheet,
                26,
                (engineUpgradeRowY - 5),
                (engineStatCategoryIndex * 18) + 132,
                111,
                18,
                18);
        GameUiDrawUtil.blitSprite(
                canvas,
                GameSimulation.textures.mainUiSpriteSheet,
                48,
                engineUpgradeRowY,
                120,
                (engineStatCategoryIndex * 11) + 50,
                48,
                11);
        int engineUpgradeProgressPercent = (staffStatValue * 100) / engineUpgradeStatTarget;
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 158, engineUpgradeRowY + 18, 134, 148, 52, 8);
        GameUiDrawUtil.blitSprite(
                canvas,
                GameSimulation.textures.mainUiSpriteSheet,
                159,
                engineUpgradeRowY + 18,
                135,
                156,
                (engineUpgradeProgressPercent * 50) / 100,
                8);
    }

    private static void drawDevStatsContent(IkarCanvas canvas) {
        for (int statCategoryIndex = 0; statCategoryIndex < STAT_ROW_COUNT; statCategoryIndex++) {
            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
            GameUiDrawUtil.blitSprite(
                    canvas,
                    GameSimulation.textures.mainUiSpriteSheet,
                    120,
                    (statCategoryIndex * 19) + 95,
                    (statCategoryIndex * 18) + 132,
                    111,
                    18,
                    18);
            GameUiDrawUtil.blitSprite(
                    canvas,
                    GameSimulation.textures.mainUiSpriteSheet,
                    142,
                    (statCategoryIndex * 19) + 100,
                    120,
                    (statCategoryIndex * 11) + 50,
                    48,
                    11);
            int budgetStatDigitSpriteRow = statCategoryIndex == 4 ? 1 : 0;
            if (statCategoryIndex == 4) {
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
            } else {
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            }
            int statDigitSpriteY = (budgetStatDigitSpriteRow * 11) + 139;
            blitStatDigits(canvas, 204, (statCategoryIndex * 19) + 100, GameSimulation.staffDevStats.stats.get(statCategoryIndex), statDigitSpriteY);
            if (GameSimulation.devProject.isConsole()
                    && GameSimulation.devProject.consoleMilestoneFlag[statCategoryIndex] == 1
                    && (GameSimulation.clock.animTick / 10) % 2 == 0) {
                GameUiDrawUtil.blitSprite(
                        canvas,
                        GameSimulation.textures.mainUiSpriteSheet,
                        142,
                        (statCategoryIndex * 19) + 99,
                        0,
                        125,
                        49,
                        12);
            }
        }
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 26, 158, 70, 69, 14, 14);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 26, 174, 84, 69, 14, 14);
        canvas.setDrawColor(IkarCanvas.rgbColor(114, 51, 15));
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.themeDefinitions[GameSimulation.devProject.selectedThemeId].name, 44, 171);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId].displayName, 44, 187);
    }

    private static void blitStatDigits(IkarCanvas canvas, int baseX, int y, int statValue, int spriteRow) {
        blitStatDigit(canvas, baseX, y, statValue % 10, spriteRow);
        if (statValue >= 10) {
            blitStatDigit(canvas, baseX - 9, y, (statValue / 10) % 10, spriteRow);
        }
        if (statValue >= 100) {
            blitStatDigit(canvas, baseX - 18, y, (statValue / 100) % 10, spriteRow);
        }
        if (statValue >= 1000) {
            blitStatDigit(canvas, baseX - 27, y, (statValue / 1000) % 10, spriteRow);
        }
    }

    private static void blitStatDigit(IkarCanvas canvas, int x, int y, int digit, int spriteRow) {
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, x, y, digit * 10, spriteRow, 10, 11);
    }
}
