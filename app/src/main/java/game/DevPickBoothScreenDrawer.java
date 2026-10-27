package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarCanvas;

/** Booth picker renderer for the dev-pick flow ({@link GameSimulation#SCREEN_BOOTH}). */
final class DevPickBoothScreenDrawer {

    private static final int ROWS_PER_PAGE = 6;
    private static final int BOOTH_TITLE_STRING_BASE = 1750;

    @FunctionalInterface
    interface TitleBarDraw {
        void draw(IkarCanvas canvas, int barWidth, int barHeight, int yOffset, String titleText);
    }

    @FunctionalInterface
    interface PanelDraw {
        void draw(IkarCanvas canvas, int panelLeft, int panelTop, int panelRight, int panelBottom);
    }

    private DevPickBoothScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel) {
        int boothSubScreenPhase = GameSimulation.booth.subScreenPhase;
        String boothTitleText = boothTitleForPhase(boothSubScreenPhase);
        if (phaseHasPaginatedTitle(boothSubScreenPhase)) {
            boothTitleText = boothTitleText
                    + (GameSimulation.menuNav.pageIndex + 1)
                    + "/"
                    + (((GameSimulation.menuNav.listItemCount - 1) / ROWS_PER_PAGE) + 1);
        }
        titleBar.draw(canvas, 218, 170, 11, boothTitleText);
        panel.draw(canvas, 18, 85, 220, 195);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        drawPhaseHeader(canvas, boothSubScreenPhase);
        canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
        GameUiDrawUtil.fillUiRect(
                canvas,
                27,
                ((GameSimulation.menuNav.listRowIndex * 16) + 106) - 13,
                186,
                14);
        int boothListLabelXOffset = UiStringTable.isJapaneseLocale() ? 0 : 6;
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        for (int menuRowIndex = 0; menuRowIndex < ROWS_PER_PAGE; menuRowIndex++) {
            int menuListFlatIndex = (GameSimulation.menuNav.pageIndex * ROWS_PER_PAGE) + menuRowIndex;
            GameDataArchive.createWidgetWithStyle(
                    canvas,
                    7,
                    27,
                    ((menuRowIndex * 16) + 106) - 13,
                    184,
                    14,
                    917504 | menuRowIndex,
                    null);
            if (menuListFlatIndex < GameSimulation.menuNav.listItemCount) {
                drawListRow(
                        canvas,
                        boothSubScreenPhase,
                        GameSimulation.menuNav.listItemIds[menuListFlatIndex],
                        (menuRowIndex * 16) + 106,
                        boothListLabelXOffset);
            }
        }
    }

    private static boolean phaseHasPaginatedTitle(int boothSubScreenPhase) {
        return (boothSubScreenPhase >= BoothSubScreenPhase.GENRE_PICK.id
                && boothSubScreenPhase <= BoothSubScreenPhase.SEQUEL_PICK.id)
                || boothSubScreenPhase == BoothSubScreenPhase.MARKETING.id
                || boothSubScreenPhase == BoothSubScreenPhase.MARKET_RELEASES.id;
    }

    private static String boothTitleForPhase(int boothSubScreenPhase) {
        if (boothSubScreenPhase == BoothSubScreenPhase.MARKET_RELEASES.id) {
            return GameSimulation.zzData.str(ZzDataStringId.INFO_MENU_MARKET_RELEASES);
        }
        return GameSimulation.zzData.strings[boothSubScreenPhase + BOOTH_TITLE_STRING_BASE];
    }

    private static void drawScrollArrows(IkarCanvas canvas, int rightArrowBaseX) {
        GameDataArchive.createWidgetWithCell(canvas, 1, 30 - ((GameSimulation.clock.animTick / 2) % 3), 50, 4, 8, 16);
        GameDataArchive.createWidgetWithCell(canvas, 1, ((GameSimulation.clock.animTick / 2) % 3) + rightArrowBaseX, 50, 4, 8, 18);
    }

    private static void drawGenreThemeColumnHeaders(IkarCanvas canvas, int iconSrcX, int rightArrowBaseX) {
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 29, 70, iconSrcX, 69, 14, 14);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1096], 106, 82);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1097], UiStringTable.isJapaneseLocale() ? 142 : 139, 82);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1098], 178, 82);
        drawScrollArrows(canvas, rightArrowBaseX);
    }

    private static int statTierStringId(int statPoints) {
        if (statPoints <= 20) {
            return 1108;
        }
        if (statPoints <= 35) {
            return 1109;
        }
        return 1110;
    }

    private static void drawStatTierLabel(IkarCanvas canvas, int statPoints, int rowY) {
        int statTierX = UiStringTable.isJapaneseLocale() ? 154 : 149;
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[statTierStringId(statPoints)], statTierX, rowY, -1);
    }

    private static int costColumnX() {
        return UiStringTable.isJapaneseLocale() ? 210 : 215;
    }

    private static void drawSalesMeter(IkarCanvas canvas, int salesPoints, int rowY) {
        canvas.setDrawColor(IkarCanvas.rgbColor(70, 50, 90));
        if (salesPoints < 10) {
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 55, 55));
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1107], 112, rowY);
            } else {
                GameUiDrawUtil.drawSmallUiTextAligned(canvas, GameSimulation.zzData.strings[1107], 119, rowY, -1);
            }
            return;
        }
        int salesTier = salesPoints / 10;
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 104, rowY - 10, 73, 84, 16, 10);
        GameUiDrawUtil.blitSprite(
                canvas,
                GameSimulation.textures.mainUiSpriteSheet,
                122,
                rowY - 11,
                (salesTier * 10),
                139 - ((salesTier / 5) * 11),
                10,
                11);
    }

    private static void drawThemeConsoleCompatFooter(
            IkarCanvas canvas,
            String subjectLabel,
            int themeInternalIndex,
            int consoleInternalIndex) {
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        GameUiDrawUtil.drawUiText(
                canvas,
                IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1099], subjectLabel),
                24,
                210);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        if (GameSimulation.catalog.themeConsoleCompatGrid[themeInternalIndex][consoleInternalIndex].unlocked == 0) {
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1100], 210, 210, 1);
        } else {
            GameUiDrawUtil.drawUiTextAligned(
                    canvas,
                    GameSimulation.zzData.strings[compatRatingStringId(themeInternalIndex, consoleInternalIndex)],
                    210,
                    210,
                    1);
        }
    }

    private static int selectedMenuFlatIndex() {
        return (GameSimulation.menuNav.pageIndex * ROWS_PER_PAGE) + GameSimulation.menuNav.listRowIndex;
    }

    private static boolean isSelectedMenuRowInRange() {
        int flatIndex = selectedMenuFlatIndex();
        return flatIndex >= 0 && flatIndex < GameSimulation.menuNav.listItemCount;
    }

    private static int compatRatingStringId(int themeInternalIndex, int consoleInternalIndex) {
        return GameSimulation.catalog.themeConsoleCompatGrid[themeInternalIndex][consoleInternalIndex].compatRating + 1360;
    }

    private static void drawPhaseHeader(IkarCanvas canvas, int boothSubScreenPhase) {
        if (boothSubScreenPhase == 4) {
            drawDevProgressHeader(canvas);
            return;
        }
        switch (BoothSubScreenPhase.fromId(boothSubScreenPhase)) {
            case GENRE_PICK:
                drawGenrePickHeader(canvas);
                break;
            case THEME_PICK:
                drawThemePickHeader(canvas);
                break;
            case CONSOLE_PICK:
                drawConsolePickHeader(canvas);
                break;
            case SEQUEL_PICK:
                drawSequelPickHeader(canvas);
                break;
            case MARKET_RELEASES:
                drawMarketReleasesHeader(canvas);
                break;
            case JOB_FAIR:
                drawJobFairHeader(canvas);
                break;
            case MARKETING:
                drawMarketingHeader(canvas);
                break;
            case CONSOLE_RELEASE_GENRE:
            case CONSOLE_RELEASE_THEME:
            case CONSOLE_RELEASE_CONSOLE:
                drawConsoleReleaseHeader(canvas);
                break;
            default:
                break;
        }
    }

    private static void drawDevProgressHeader(IkarCanvas canvas) {
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1101], 164, 82);
    }

    private static void drawGenrePickHeader(IkarCanvas canvas) {
        drawGenreThemeColumnHeaders(canvas, 70, 206);
    }

    private static void drawThemePickHeader(IkarCanvas canvas) {
        drawGenreThemeColumnHeaders(canvas, 70, 206);
        if (!isSelectedMenuRowInRange()) {
            return;
        }
        int themeInternalIndex =
                GameSimulation.catalog.themeInternalIndexById[GameSimulation.menuNav.listItemIds[selectedMenuFlatIndex()]];
        int consoleInternalIndex =
                GameSimulation.catalog.consoleInternalIndexById[GameSimulation.devProject.selectedConsoleId];
        if (GameSimulation.simPerf.isDeviceCompatInputLayout()) {
            drawDeviceCompatBadge(canvas, themeInternalIndex, consoleInternalIndex);
        }
        drawThemeConsoleCompatFooter(
                canvas,
                GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId].displayName,
                themeInternalIndex,
                consoleInternalIndex);
    }

    private static void drawDeviceCompatBadge(IkarCanvas canvas, int themeInternalIndex, int consoleInternalIndex) {
        canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
        GameUiDrawUtil.fillUiRect(canvas, 8, 0, 60, 14);
        canvas.setDrawColor(IkarCanvas.rgbColor(255, 0, 0));
        GameUiDrawUtil.drawUiText(
                canvas,
                GameSimulation.zzData.strings[compatRatingStringId(themeInternalIndex, consoleInternalIndex)],
                8,
                14);
    }

    private static void drawConsolePickHeader(IkarCanvas canvas) {
        drawGenreThemeColumnHeaders(canvas, 84, 210);
        if (!isSelectedMenuRowInRange()) {
            return;
        }
        int themeInternalIndex = GameSimulation.catalog.themeInternalIndexById[GameSimulation.devProject.selectedThemeId];
        int consoleInternalIndex =
                GameSimulation.catalog.consoleInternalIndexById[GameSimulation.menuNav.listItemIds[selectedMenuFlatIndex()]];
        drawThemeConsoleCompatFooter(
                canvas,
                GameSimulation.catalog.themeDefinitions[GameSimulation.devProject.selectedThemeId].name,
                themeInternalIndex,
                consoleInternalIndex);
    }

    private static void drawSequelPickHeader(IkarCanvas canvas) {
        drawScrollArrows(canvas, 206);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1102], 32, 82);
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1103], 208, 82, 1);
        GameUiDrawUtil.drawUiTextAligned(
                canvas,
                IkarStringUtil.formatIndexedPlaceholders(
                        GameSimulation.zzData.strings[2003],
                        String.valueOf(GameSimulation.gameCatalog.games.length)),
                120,
                210,
                -1);
    }

    private static void drawMarketReleasesHeader(IkarCanvas canvas) {
        drawScrollArrows(canvas, 206);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1102], 32, 82);
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1103], 208, 82, 1);
        if (!isSelectedMenuRowInRange()) {
            return;
        }
        int listItemId = GameSimulation.menuNav.listItemIds[selectedMenuFlatIndex()];
        String companyLabel;
        if (GameSimulation.marketList.isCatalogListItemId(listItemId)) {
            companyLabel = GameSimulation.economy.activeCompanyName;
        } else {
            companyLabel =
                    GameSimulation.resolveCompanyDisplayName(
                            GameSimulation.devProject.slots[listItemId].leadStaffRosterId);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        GameUiDrawUtil.drawUiText(canvas, companyLabel, 24, 210);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        int chartRankLabelOffsetX = UiStringTable.isJapaneseLocale() ? 0 : 6;
        GameUiDrawUtil.drawUiTextAligned(
                canvas,
                GameSimulation.marketList.chartRankLabelForListItemId(listItemId),
                chartRankLabelOffsetX + 208,
                210,
                1);
    }

    private static void drawJobFairHeader(IkarCanvas canvas) {
        GameUiDrawUtil.blitSprite(
                canvas,
                GameSimulation.textures.pcSpriteSheet,
                27,
                65,
                (((GameSimulation.clock.animTick / 8) % 2) * 17) + 196,
                0,
                17,
                19);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1104], 56, 82);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1098], 184, 82);
        if (GameSimulation.menuNav.listItemCount > selectedMenuFlatIndex()) {
            GameUiDrawUtil.drawUiTextAligned(
                    canvas,
                    GameSimulation.jobFair.entries[GameSimulation.menuNav.listItemIds[selectedMenuFlatIndex()]].icon,
                    120,
                    210,
                    -1);
        }
    }

    private static void drawMarketingHeader(IkarCanvas canvas) {
        drawScrollArrows(canvas, 206);
        int marketingIconX = UiStringTable.isJapaneseLocale() ? 85 : 101;
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, marketingIconX, 68, 0, 84, 30, 14);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1105], 32, 82);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1098], 184, 82);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2002], 120, 210, -1);
    }

    private static void drawConsoleReleaseHeader(IkarCanvas canvas) {
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1098], 184, 82);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1106], 120, 210, -1);
    }

    private static void drawListRow(
            IkarCanvas canvas,
            int boothSubScreenPhase,
            int menuListItemId,
            int rowY,
            int costColumnXOffset) {
        switch (BoothSubScreenPhase.fromId(boothSubScreenPhase)) {
            case GENRE_PICK:
                drawSalesMeter(canvas, GameSimulation.devProject.slots[menuListItemId].genreSalesWeightPercent, rowY);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.devProject.slots[menuListItemId].title, 31, rowY);
                drawStatTierLabel(canvas, GameSimulation.devProject.slots[menuListItemId].genreStatPoints, rowY);
                GameUiDrawUtil.drawUiTextAligned(
                        canvas,
                        GameSimulation.formatPointsMan(GameSimulation.devProject.slots[menuListItemId].devCostMan),
                        costColumnX(),
                        rowY,
                        1);
                break;
            case THEME_PICK:
                drawSalesMeter(canvas, GameSimulation.catalog.themeDefinitions[menuListItemId].salesPoints, rowY);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.themeDefinitions[menuListItemId].name, 31, rowY);
                drawStatTierLabel(canvas, GameSimulation.catalog.themeDefinitions[menuListItemId].statPoints, rowY);
                int themeCost = GameSimulation.catalog.themeDefinitions[menuListItemId].devCostPoints
                        * (GameSimulation.devProject.slots[GameSimulation.devProject.selectedGenreId].genreSalesWeightPercent
                                / 100);
                GameUiDrawUtil.drawUiTextAligned(
                        canvas,
                        GameSimulation.formatPointsMan(themeCost),
                        costColumnX(),
                        rowY,
                        1);
                break;
            case CONSOLE_PICK:
                GameUiDrawUtil.drawUiText(
                        canvas,
                        GameSimulation.catalog.consoleDefinitions[menuListItemId].displayName,
                        31,
                        rowY);
                drawSalesMeter(canvas, GameSimulation.catalog.consoleDefinitions[menuListItemId].salesPoints, rowY);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                drawStatTierLabel(canvas, GameSimulation.catalog.consoleDefinitions[menuListItemId].statPoints, rowY);
                int consoleCost = (GameSimulation.catalog.consoleDefinitions[menuListItemId].devCostPoints
                        + (GameSimulation.catalog.consoleDefinitions[menuListItemId].statPoints * 5))
                        * (GameSimulation.devProject.slots[GameSimulation.devProject.selectedGenreId].genreSalesWeightPercent
                                / 100);
                GameUiDrawUtil.drawUiTextAligned(
                        canvas,
                        GameSimulation.formatPointsMan(consoleCost),
                        costColumnX(),
                        rowY,
                        1);
                break;
            case DEV_BUDGET_PLACEHOLDER:
            case UNKNOWN:
                if (boothSubScreenPhase == 4) {
                    GameUiDrawUtil.drawUiTextAligned(
                            canvas,
                            ((GameSimulation.devProject.progress * 100) / GameSimulation.devProject.progressTarget) + "%",
                            210,
                            rowY,
                            1);
                }
                break;
            case SEQUEL_PICK:
                canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 132.0f, 240.0f);
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.gameCatalog.games[menuListItemId].gameTitle, 32, rowY);
                canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiTextAligned(
                            canvas,
                            GameSimulation.formatUnitCountDisplay(
                                    GameSimulation.gameCatalog.games[menuListItemId].cumulativeUnitsSold),
                            208,
                            rowY,
                            1);
                } else {
                    GameUiDrawUtil.drawUiTextAligned(
                            canvas,
                            GameSimulation.formatNumberWithCommas(
                                    GameSimulation.gameCatalog.games[menuListItemId].cumulativeUnitsSold),
                            208,
                            rowY,
                            1);
                }
                break;
            case MARKET_RELEASES:
                canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 132.0f, 240.0f);
                if (GameSimulation.marketList.isCatalogListItemId(menuListItemId)) {
                    Game game =
                            GameSimulation.gameCatalog.games[
                                    GameSimulation.marketList.catalogGameIndexFromListItemId(menuListItemId)];
                    GameUiDrawUtil.drawUiText(canvas, game.gameTitle, 32, rowY);
                } else {
                    GameUiDrawUtil.drawUiText(
                            canvas, GameSimulation.devProject.slots[menuListItemId].title, 32, rowY);
                }
                canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
                int salesCount = GameSimulation.marketList.salesCountForListItemId(menuListItemId);
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiTextAligned(
                            canvas,
                            GameSimulation.formatUnitCountDisplay(salesCount),
                            208,
                            rowY,
                            1);
                } else {
                    GameUiDrawUtil.drawUiTextAligned(
                            canvas,
                            GameSimulation.formatNumberWithCommas(salesCount),
                            208,
                            rowY,
                            1);
                }
                break;
            case JOB_FAIR:
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.jobFair.entries[menuListItemId].name, 32, rowY);
                GameUiDrawUtil.drawUiTextAligned(
                        canvas,
                        GameSimulation.formatCostManDisplay(GameSimulation.jobFair.entries[menuListItemId].costMan),
                        208,
                        rowY,
                        1);
                break;
            case MARKETING:
                GameUiDrawUtil.drawUiText(
                        canvas,
                        GameSimulation.catalog.marketingCampaignDefinitions[menuListItemId].name,
                        32,
                        rowY);
                GameUiDrawUtil.drawUiTextAligned(
                        canvas,
                        GameSimulation.formatCostManDisplay(
                                GameSimulation.catalog.marketingCampaignDefinitions[menuListItemId].costMan),
                        costColumnXOffset + 208,
                        rowY,
                        1);
                break;
            case CONSOLE_RELEASE_GENRE:
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.genrePickerOptions[menuListItemId].name, 32, rowY);
                GameUiDrawUtil.drawUiTextAligned(
                        canvas,
                        GameSimulation.formatCostManDisplay(GameSimulation.catalog.genrePickerOptions[menuListItemId].costMan),
                        208,
                        rowY,
                        1);
                break;
            case CONSOLE_RELEASE_THEME:
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.themePickerOptions[menuListItemId].name, 32, rowY);
                GameUiDrawUtil.drawUiTextAligned(
                        canvas,
                        GameSimulation.formatCostManDisplay(GameSimulation.catalog.themePickerOptions[menuListItemId].costMan),
                        208,
                        rowY,
                        1);
                break;
            case CONSOLE_RELEASE_CONSOLE:
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.consolePickerOptions[menuListItemId].name, 32, rowY);
                GameUiDrawUtil.drawUiTextAligned(
                        canvas,
                        GameSimulation.formatCostManDisplay(
                                GameSimulation.catalog.consolePickerOptions[menuListItemId].costMan),
                        208,
                        rowY,
                        1);
                break;
            default:
                break;
        }
    }
}
