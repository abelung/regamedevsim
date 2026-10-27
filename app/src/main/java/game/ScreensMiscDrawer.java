package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarBitmap;
import kui.IkarCanvas;
import kui.IkarSurfaceView;
import uilayer.WidgetHitStyle;

/** Misc screen renderer (budget confirm, convention, endings, debug, etc.). */
final class ScreensMiscDrawer {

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
    interface StaffPortraitDraw {
        void draw(IkarCanvas canvas, int x, int y, int bodySpriteId, int faceSpriteId, int frameIndex, int galleryOverlayFlag);
    }

    @FunctionalInterface
    interface HardSpriteLoader {
        void ensureLoaded(IkarBitmap sprite, int spriteIndex);
    }

    @FunctionalInterface
    interface AudioPlayer {
        void play(int trackGroup, int trackIndex);
    }

    @FunctionalInterface
    interface OfficeSubmenuDraw {
        void draw(IkarCanvas canvas);
    }

    static final class DrawContext {
        final TitleBarDraw titleBar;
        final PanelDraw panel;
        final PageNavRegister pageNav;
        final StaffPortraitDraw staffPortrait;
        final HardSpriteLoader hardSpriteLoader;
        final AudioPlayer audioPlayer;
        final GameDataArchive uiBridge;
        final OfficeSubmenuDraw officeSubmenu;

        DrawContext(
                TitleBarDraw titleBar,
                PanelDraw panel,
                PageNavRegister pageNav,
                StaffPortraitDraw staffPortrait,
                HardSpriteLoader hardSpriteLoader,
                AudioPlayer audioPlayer,
                GameDataArchive uiBridge,
                OfficeSubmenuDraw officeSubmenu) {
            this.titleBar = titleBar;
            this.panel = panel;
            this.pageNav = pageNav;
            this.staffPortrait = staffPortrait;
            this.hardSpriteLoader = hardSpriteLoader;
            this.audioPlayer = audioPlayer;
            this.uiBridge = uiBridge;
            this.officeSubmenu = officeSubmenu;
        }
    }

    private ScreensMiscDrawer() {
    }

    static void draw(IkarCanvas canvas, DrawContext ctx) {
        switch (GameSimulation.screenNav.screenId) {
            case ScreenNavigationState.SCREEN_DEV_BUDGET_CONFIRM:
                drawDevBudgetConfirm(canvas, ctx);
                break;
            case ScreenNavigationState.SCREEN_CONVENTION:
                drawConvention(canvas, ctx);
                break;
            case ScreenNavigationState.SCREEN_YEAR_STATS:
                drawYearStats(canvas, ctx);
                break;
            case ScreenNavigationState.SCREEN_EDUCATION_PICKER:
                drawEducationPicker(canvas, ctx);
                break;
            case ScreenNavigationState.SCREEN_EDUCATION_SHOP:
                drawEducationShop(canvas, ctx);
                break;
            case ScreenNavigationState.SCREEN_EDUCATION_RESULT:
                drawEducationResult(canvas, ctx);
                break;
            case ScreenNavigationState.SCREEN_HALL_OF_FAME:
                drawHallOfFame(canvas, ctx);
                break;
            case ScreenNavigationState.SCREEN_CONSOLE_RELEASE:
                drawConsoleRelease(canvas, ctx);
                break;
            case ScreenNavigationState.SCREEN_GAME_OVER:
                drawGameOver(canvas, ctx);
                break;
            case ScreenNavigationState.SCREEN_ENDING:
                drawEnding(canvas, ctx);
                break;
            case ScreenNavigationState.SCREEN_GOTY:
                drawGoty(canvas, ctx);
                break;
            case ScreenNavigationState.SCREEN_DEBUG:
                drawDebug(canvas, ctx);
                break;
            default:
                if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_HOF_EDIT
                        && GameSimulation.debug.overlaySubMode == 0) {
                    drawHofEdit(canvas, ctx);
                }
                break;
        }
    }

    private static void drawDevBudgetConfirm(IkarCanvas canvas, DrawContext ctx) {
        ctx.titleBar.draw(canvas, 218, 170, 11, GameSimulation.zzData.strings[2042]);
        int projectStartDevCostMan = ((((GameSimulation.devProject.slots[GameSimulation.devProject.selectedGenreId].devCostMan + 0) + (GameSimulation.catalog.themeDefinitions[GameSimulation.devProject.selectedThemeId].devCostPoints * (GameSimulation.devProject.slots[GameSimulation.devProject.selectedGenreId].genreSalesWeightPercent / 100))) + ((GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId].devCostPoints + (GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId].statPoints * 5)) * (GameSimulation.devProject.slots[GameSimulation.devProject.selectedGenreId].genreSalesWeightPercent / 100))) * (GameSimulation.catalog.directorDefinitions[GameSimulation.catalog.selectedDirectorIndex].costMultiplierPercent + 100)) / 100;
        canvas.setDrawColor(IkarCanvas.rgbColor(255, 248, 248));
        GameUiDrawUtil.fillUiRect(canvas, 20, 86, 200, 50);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 19, 86, 0, 0, 201, 109);
        canvas.setClipFromViewportAndDraw(20.0f, 87.0f, 199.0f, 107.0f);
        ctx.staffPortrait.draw(canvas, 34, 172, 10, 15, 4, 0);
        ctx.staffPortrait.draw(canvas, 52, 172, GameSimulation.office.staffMembers[0].bodySpriteId, GameSimulation.office.staffMembers[0].faceSpriteId, 4, 0);
        int assignedDeskPortraitCount = 0;
        for (int deskSlotIndex = 1; deskSlotIndex < GameSimulation.office.staffSlotCount; deskSlotIndex++) {
            if (GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId >= 0) {
                ctx.staffPortrait.draw(canvas, 191 - (assignedDeskPortraitCount * 16), 172, GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].bodySpriteId, GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].faceSpriteId, 8, 0);
                assignedDeskPortraitCount++;
            }
        }
        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
        if (GameSimulation.economy.moneyYenMan > projectStartDevCostMan) {
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        } else {
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
        }
        if (GameSimulation.sequelSales.sourceGameIndex == -1) {
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1589], 208, 82, 1);
        } else {
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatCostManDisplay(projectStartDevCostMan), 208, 82, 1);
        }
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 40, 94, 0, 109, 165, 18);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 40, 117, 0, 109, 165, 18);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 40, 140, 0, 109, 165, 18);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        int devBudgetTitleOffsetX = UiStringTable.isJapaneseLocale() ? 0 : -14;
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1090], devBudgetTitleOffsetX + 114, 82);
        canvas.setDrawColor(IkarCanvas.rgbColor(228, 237, 252));
        int devBudgetRowLabelOffsetX = UiStringTable.isJapaneseLocale() ? 0 : -12;
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1091], devBudgetRowLabelOffsetX + 56, 108);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1590], devBudgetRowLabelOffsetX + 56, 131);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1092], devBudgetRowLabelOffsetX + 56, 154);
        GameDataArchive.createWidgetWithCell(canvas, 2, 88, 197, 64, 14, 917507);
        GameDataArchive.createWidgetWithCell(canvas, 3, 30, 86, 185, 38, 917504);
        GameDataArchive.createWidgetWithCell(canvas, 3, 30, 105, 185, 38, 917505);
        GameDataArchive.createWidgetWithCell(canvas, 3, 30, 124, 185, 38, 917506);
        canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
        if (GameSimulation.menuNav.listRowIndex < 3) {
            GameUiDrawUtil.fillUiRect(canvas, 106, ((GameSimulation.menuNav.listRowIndex * 23) + 108) - 12, 88, 14);
        } else if (GameSimulation.menuNav.listRowIndex == 3) {
            GameUiDrawUtil.fillUiRect(canvas, 88, 197, 64, 14);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 192.0f, 240.0f);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.devProject.slots[GameSimulation.devProject.selectedGenreId].title, 114, 108);
        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
        if (GameSimulation.sequelSales.sourceGameIndex >= 0) {
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.gameCatalog.games[GameSimulation.sequelSales.sourceGameIndex].gameTitle, 114, 131);
        } else {
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1], 114, 131);
        }
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.directorDefinitions[GameSimulation.catalog.selectedDirectorIndex].name, 114, 154);
        if (GameSimulation.menuNav.listRowIndex < 3) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((GameSimulation.clock.animTick / 3) % 2) + 192, (((GameSimulation.menuNav.listRowIndex * 23) + 108) - 12) + 2, 66, 0, 16, 10);
        } else {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((GameSimulation.clock.animTick / 3) % 2) + 152, 200, 66, 0, 16, 10);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1093], 120, 210, -1);
    }

    private static void drawConvention(IkarCanvas canvas, DrawContext ctx) {
        if (GameSimulation.booth.subScreenPhase == 0) {
            ctx.titleBar.draw(canvas, 220, 170, 11, GameSimulation.zzData.strings[1591] + (GameSimulation.menuNav.pageIndex + 1) + "/" + (((GameSimulation.menuNav.listItemCount - 1) / 6) + 1));
            GameDataArchive.createWidgetWithCell(canvas, 1, 30 - ((GameSimulation.clock.animTick / 2) % 3), 50, 4, 8, 16);
            GameDataArchive.createWidgetWithCell(canvas, 1, ((GameSimulation.clock.animTick / 2) % 3) + 206, 50, 4, 8, 18);
        } else if (GameSimulation.booth.subScreenPhase == 1) {
            ctx.titleBar.draw(canvas, 220, 170, 11, GameSimulation.zzData.strings[1592]);
            if (GameSimulation.cutsceneOverlay.animTick == 1) {
                ctx.audioPlayer.play(1, 8);
            }
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1069], GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].defaultName), 120, 82, -1);
        if (GameSimulation.booth.subScreenPhase == 0) {
            ctx.panel.draw(canvas, 17, 85, 140, 195);
            ctx.panel.draw(canvas, 145, 85, 223, 162);
            for (int statIconRowIndex = 0; statIconRowIndex < 4; statIconRowIndex++) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 155, (((statIconRowIndex + 1) * 16) + 90) - 14, (statIconRowIndex * 15) + 54, 95, 14, 14);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            if ((GameSimulation.menuNav.pageIndex * 6) + GameSimulation.menuNav.listRowIndex < GameSimulation.menuNav.listItemCount) {
                int selectedEducationCourseCatalogIndex = GameSimulation.menuNav.listItemIds[(GameSimulation.menuNav.pageIndex * 6) + GameSimulation.menuNav.listRowIndex];
                for (int statCategoryIndex = 0; statCategoryIndex < 4; statCategoryIndex++) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.getStaffStatPoints(GameSimulation.office.selectedStaffRosterId, statCategoryIndex)), 196, ((statCategoryIndex + 1) * 16) + 90, 1);
                    if (GameSimulation.catalog.educationCourseDefinitions[selectedEducationCourseCatalogIndex].statEffects[statCategoryIndex].delta > 0) {
                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 198, (((statCategoryIndex + 1) * 16) + 90) - 9, 89, 87, 7, 7);
                        if (GameSimulation.catalog.educationCourseDefinitions[selectedEducationCourseCatalogIndex].statEffects[statCategoryIndex].delta >= 6) {
                            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 204, (((statCategoryIndex + 1) * 16) + 90) - 9, 89, 87, 7, 7);
                            if (GameSimulation.catalog.educationCourseDefinitions[selectedEducationCourseCatalogIndex].statEffects[statCategoryIndex].delta >= 9) {
                                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 210, (((statCategoryIndex + 1) * 16) + 90) - 9, 89, 87, 7, 7);
                            }
                        }
                    }
                    if (GameSimulation.catalog.educationCourseDefinitions[selectedEducationCourseCatalogIndex].statEffects[statCategoryIndex].delta < 0) {
                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 198, (((statCategoryIndex + 1) * 16) + 90) - 9, 110, 87, 7, 7);
                        if (GameSimulation.catalog.educationCourseDefinitions[selectedEducationCourseCatalogIndex].statEffects[statCategoryIndex].delta <= -3) {
                            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 204, (((statCategoryIndex + 1) * 16) + 90) - 9, 110, 87, 7, 7);
                            if (GameSimulation.catalog.educationCourseDefinitions[selectedEducationCourseCatalogIndex].statEffects[statCategoryIndex].delta <= -8) {
                                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 210, (((statCategoryIndex + 1) * 16) + 90) - 9, 110, 87, 7, 7);
                            }
                        }
                    }
                }
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 198, 174, 110, 87, 7, 7);
                int educationCourseLevelDelta = GameSimulation.catalog.educationCourseDefinitions[selectedEducationCourseCatalogIndex].statEffects[4].delta;
                int statDigitOffsetX = (GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(String.valueOf(educationCourseLevelDelta / 10)) / 6) * 7;
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, statDigitOffsetX + 199, 173, (((educationCourseLevelDelta / 10) % 10) * 7) + 168, 101, 7, 10);
                if (educationCourseLevelDelta / 10 >= 10) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, statDigitOffsetX + 192, 173, ((((educationCourseLevelDelta / 10) / 10) % 10) * 7) + 168, 101, 7, 10);
                }
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
            GameUiDrawUtil.fillUiRect(canvas, 22, ((GameSimulation.menuNav.listRowIndex * 16) + 106) - 13, 113, 14);
            for (int courseListRowIndex = 0; courseListRowIndex < 6; courseListRowIndex++) {
                if ((GameSimulation.menuNav.pageIndex * 6) + courseListRowIndex < GameSimulation.menuNav.listItemCount) {
                    int educationCourseCatalogIndex = GameSimulation.menuNav.listItemIds[(GameSimulation.menuNav.pageIndex * 6) + courseListRowIndex];
                    canvas.setDrawColor(IkarCanvas.rgbColor(70, 50, 90));
                    if (UiStringTable.isJapaneseLocale()) {
                        GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.educationCourseDefinitions[educationCourseCatalogIndex].name, 27, (courseListRowIndex * 16) + 106);
                        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatCostManDisplay(GameSimulation.catalog.educationCourseDefinitions[educationCourseCatalogIndex].costMan), 131, (courseListRowIndex * 16) + 106, 1);
                    } else {
                        GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.educationCourseDefinitions[educationCourseCatalogIndex].name, 23, (courseListRowIndex * 16) + 106);
                        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatCostManDisplay(GameSimulation.catalog.educationCourseDefinitions[educationCourseCatalogIndex].costMan), 136, (courseListRowIndex * 16) + 106, 1);
                    }
                }
                GameDataArchive.createWidgetWithStyle(canvas, 8, 22, ((courseListRowIndex * 16) + 106) - 13, 113, 14, 917504 | courseListRowIndex, GameSimulation.menuNav.scrollOffset + courseListRowIndex < GameSimulation.menuNav.listItemCount ? WidgetHitStyle.withStyleFlags(16) : null);
            }
            ctx.staffPortrait.draw(canvas, 154, 164, GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].bodySpriteId, GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].faceSpriteId, ((GameSimulation.clock.animTick / 3) % 2) + 4, 0);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 171, 175, 0, 109, 24, 5);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 171, 182, 0, 115, ((GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].staminaMax / 10) * 2) + 1, 5);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].staminaMax / 10) * 2) + 171, 182, 65, 115, 1, 5);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 171, 182, 0, 120, ((GameSimulation.office.officeEntities[GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].officeEntityIndex].staminaCurrent / 10) * 2) + 1, 5);
            if (GameSimulation.office.officeEntities[GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].officeEntityIndex].staminaCurrent <= 20) {
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2041], 120, 210, -1);
            } else {
                canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
                GameUiDrawUtil.fillUiRect(canvas, 70, 203, 100, 14);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 145 - ((GameSimulation.clock.animTick / 6) % 2), 206, 66, 0, 16, 10);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2046], 120, 216, -1);
                GameDataArchive.createWidget(canvas, 2, 76, 203, 88, 14);
            }
        } else if (GameSimulation.booth.subScreenPhase == 1) {
            int educationCutsceneSpeechBubbleIndex = -1;
            ctx.panel.draw(canvas, 17, 85, 219, 195);
            GameSimulation.cutsceneOverlay.animTick++;
            GameSimulation.cutsceneOverlay.step++;
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.pcSpriteSheet, 28, 98, (GameSimulation.catalog.educationCourseDefinitions[GameSimulation.catalog.selectedEducationCourseIndex].iconIndex * 64) + 0, 32, 64, 64);
            if (GameSimulation.cutsceneOverlay.ready == 0 && GameSimulation.cutsceneOverlay.animTick < 55) {
                int educationProgressBarFillPx = (GameSimulation.cutsceneOverlay.step * 100) / 40;
                int educationProgressBarWidthPx = educationProgressBarFillPx > 100 ? 100 : educationProgressBarFillPx;
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 34, 104, 134, 148, 52, 8);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 35, 104, 135, 156, (educationProgressBarWidthPx * 50) / 100, 8);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(241, 248, 240));
            GameUiDrawUtil.fillUiRect(canvas, 98, 98, 112, 64);
            for (int statRowIndex = 0; statRowIndex < 4; statRowIndex++) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 100, (((statRowIndex + 1) * 16) + 98) - 14, (statRowIndex * 15) + 54, 95, 14, 14);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 117, ((((statRowIndex + 1) * 16) + 98) - 14) + 3, 168, (statRowIndex * 10) + 50, 46, 10);
            }
            if (GameSimulation.cutsceneOverlay.animTick == 64) {
                ctx.audioPlayer.play(1, 9);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            for (int statCategoryIndex = 0; statCategoryIndex < 4; statCategoryIndex++) {
                if (GameSimulation.cutsceneOverlay.animTick > 76) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.calcStaffStatPoints(GameSimulation.office.selectedStaffRosterId, statCategoryIndex, GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].jobId, GameSimulation.trainingStaffRoster.lastStatDeltas[statCategoryIndex])), 184, ((statCategoryIndex + 1) * 16) + 97, 1);
                } else {
                    GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.getStaffStatPoints(GameSimulation.office.selectedStaffRosterId, statCategoryIndex)), 184, ((statCategoryIndex + 1) * 16) + 97, 1);
                }
            }
            for (int statDeltaRowIndex = 0; statDeltaRowIndex < 4; statDeltaRowIndex++) {
                if (GameSimulation.cutsceneOverlay.animTick > 64) {
                    String statDeltaText = String.valueOf(GameSimulation.trainingStaffRoster.lastStatDeltas[statDeltaRowIndex]);
                    if (GameSimulation.trainingStaffRoster.lastStatDeltas[statDeltaRowIndex] < 0) {
                        canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                    } else if (GameSimulation.trainingStaffRoster.lastStatDeltas[statDeltaRowIndex] > 0) {
                        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 255));
                        statDeltaText = "+" + GameSimulation.trainingStaffRoster.lastStatDeltas[statDeltaRowIndex];
                    } else {
                        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                    }
                    int statDeltaRevealOffsetY = ((GameSimulation.cutsceneOverlay.animTick - 64) - 1) * 2;
                    if (statDeltaRevealOffsetY > 12) {
                        statDeltaRevealOffsetY = 12;
                    }
                    canvas.setClipFromViewportAndDraw(20.0f, ((((statDeltaRowIndex + 1) * 16) + 97) - 12) - 2, 200.0f, 15.0f);
                    GameUiDrawUtil.drawUiText(canvas, statDeltaText, 190, statDeltaRevealOffsetY + ((((statDeltaRowIndex + 1) * 16) + 97) - 12));
                    canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
                }
            }
            if (GameSimulation.cutsceneOverlay.animTick > 55 && GameSimulation.cutsceneOverlay.animTick < 86 && GameSimulation.trainingPoints.trainingResultAnimPhase == 1) {
                canvas.setDrawColor(IkarCanvas.rgbColor(0, 0, 255));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2039], 120, 186, -1);
            }
            if (GameSimulation.cutsceneOverlay.animTick > 86) {
                if (GameSimulation.cutsceneOverlay.animTick == 87) {
                    ctx.audioPlayer.play(1, 10);
                }
                int educationBannerRevealOffsetY = ((GameSimulation.cutsceneOverlay.animTick - 86) - 1) * 2;
                if (educationBannerRevealOffsetY > 12) {
                    educationBannerRevealOffsetY = 12;
                }
                boolean hasAnyStatDelta = false;
                for (int statCategoryScanIndex = 0; statCategoryScanIndex < 4; statCategoryScanIndex++) {
                    if (GameSimulation.trainingStaffRoster.lastStatDeltas[statCategoryScanIndex] != 0) {
                        hasAnyStatDelta = true;
                    }
                }
                if (GameSimulation.cutsceneOverlay.animTick > 108) {
                    canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
                    GameUiDrawUtil.fillUiRect(canvas, 88, 197, 64, 14);
                    canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1916], 120, 210, -1);
                    GameSimulation.cutsceneOverlay.ready = 1;
                    GameDataArchive.createWidget(canvas, 2, 0, 0, 240, 240);
                }
                educationCutsceneSpeechBubbleIndex = GameSimulation.cutsceneOverlay.animTick > 98 ? GameSimulation.scrollingBanner.educationConsoleUnlockBannerText.equals("") ? hasAnyStatDelta ? GameSimulation.trainingPoints.trainingResultAnimPhase == 1 ? '\"' : (char) 21 : (char) 23 : '\t' : (char) 65535;
                canvas.setClipFromViewportAndDraw(20.0f, 172.0f, 200.0f, 18.0f);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                if (!GameSimulation.scrollingBanner.educationConsoleUnlockBannerText.equals("")) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (132 - (GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(GameSimulation.scrollingBanner.educationConsoleUnlockBannerText) / 2)) - 20, (educationBannerRevealOffsetY + 174) - 13, 84, 69, 14, 14);
                    canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 255));
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.scrollingBanner.educationConsoleUnlockBannerText, 132, educationBannerRevealOffsetY + 174, -1);
                } else if (!hasAnyStatDelta) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2038], 120, educationBannerRevealOffsetY + 174, -1);
                } else if (GameSimulation.trainingPoints.trainingResultAnimPhase == 1) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2037], 120, educationBannerRevealOffsetY + 174, -1);
                } else {
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2036], 120, educationBannerRevealOffsetY + 174, -1);
                }
                canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
            }
            if (educationCutsceneSpeechBubbleIndex == '\t' || educationCutsceneSpeechBubbleIndex == '\"') {
                ctx.staffPortrait.draw(canvas, 52, 128, GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].bodySpriteId, GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].faceSpriteId, 17, 0);
            } else if (educationCutsceneSpeechBubbleIndex == 23) {
                ctx.staffPortrait.draw(canvas, 52, 128, GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].bodySpriteId, GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].faceSpriteId, 18, 0);
            } else {
                ctx.staffPortrait.draw(canvas, 52, 128, GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].bodySpriteId, GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId].faceSpriteId, ((GameSimulation.clock.animTick / 6) % 2) + 8, 0);
            }
            if (GameSimulation.cutsceneOverlay.animTick < 48) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.pcSpriteSheet, 48, 128, (((GameSimulation.cutsceneOverlay.animTick / 4) % 4) * 24) + 0, 0, 24, 32);
            }
            if (GameSimulation.cutsceneOverlay.animTick < 55 && GameSimulation.cutsceneOverlay.animTick != 0 && GameSimulation.cutsceneOverlay.animTick > 1) {
                canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1593], GameSimulation.catalog.educationCourseDefinitions[GameSimulation.catalog.selectedEducationCourseIndex].name), 120, 186, -1);
            }
            if (GameSimulation.cutsceneOverlay.animTick > 108 && educationCutsceneSpeechBubbleIndex >= 0) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 60 - ((GameSimulation.speechBubbles.presets[educationCutsceneSpeechBubbleIndex].srcWidth + 24) / 2), 103, 0, 195, ((GameSimulation.speechBubbles.presets[educationCutsceneSpeechBubbleIndex].srcWidth + 24) / 2) + 1, 18);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((60 - ((GameSimulation.speechBubbles.presets[educationCutsceneSpeechBubbleIndex].srcWidth + 24) / 2)) + (GameSimulation.speechBubbles.presets[educationCutsceneSpeechBubbleIndex].srcWidth + 24)) - ((GameSimulation.speechBubbles.presets[educationCutsceneSpeechBubbleIndex].srcWidth + 24) / 2), 103, 72 - ((GameSimulation.speechBubbles.presets[educationCutsceneSpeechBubbleIndex].srcWidth + 24) / 2), 195, (GameSimulation.speechBubbles.presets[educationCutsceneSpeechBubbleIndex].srcWidth + 24) / 2, 18);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.speechBubbles.spriteSheet, (60 - ((GameSimulation.speechBubbles.presets[educationCutsceneSpeechBubbleIndex].srcWidth + 24) / 2)) + 12, 107, GameSimulation.speechBubbles.presets[educationCutsceneSpeechBubbleIndex].srcX, GameSimulation.speechBubbles.presets[educationCutsceneSpeechBubbleIndex].srcY, GameSimulation.speechBubbles.presets[educationCutsceneSpeechBubbleIndex].srcWidth, 10);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 58, 119, 95, 0, 5, 4);
            }
        }
    }

    private static void drawYearStats(IkarCanvas canvas, DrawContext ctx) {
        if (GameSimulation.menuNav.pageIndex == 0) {
            ctx.titleBar.draw(canvas, 218, 170, 11, GameSimulation.zzData.strings[2034]);
            GameSimulation.cutsceneOverlay.animTick++;
        } else if (GameSimulation.menuNav.pageIndex == 1) {
            ctx.titleBar.draw(canvas, 218, 170, 11, GameSimulation.zzData.strings[2035]);
        }
        if (GameSimulation.cutsceneOverlay.animTick == 1) {
            ctx.audioPlayer.play(1, 0);
            for (int yearStatCellIndex = 0; yearStatCellIndex < 10; yearStatCellIndex++) {
                if (GameSimulation.yearEndStats.grid[yearStatCellIndex % 5][yearStatCellIndex / 5].delta + GameSimulation.yearEndStats.grid[yearStatCellIndex % 5][yearStatCellIndex / 5].points > 999) {
                    GameSimulation.yearEndStats.grid[yearStatCellIndex % 5][yearStatCellIndex / 5].delta = 999 - GameSimulation.yearEndStats.grid[yearStatCellIndex % 5][yearStatCellIndex / 5].points;
                }
                if (GameSimulation.yearEndStats.grid[yearStatCellIndex % 5][yearStatCellIndex / 5].delta + GameSimulation.yearEndStats.grid[yearStatCellIndex % 5][yearStatCellIndex / 5].points < 0) {
                    GameSimulation.yearEndStats.grid[yearStatCellIndex % 5][yearStatCellIndex / 5].delta = -GameSimulation.yearEndStats.grid[yearStatCellIndex % 5][yearStatCellIndex / 5].points;
                }
            }
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        int yearStatPointsTotal = 0;
        for (int yearStatCellIndex = 0; yearStatCellIndex < 10; yearStatCellIndex++) {
            yearStatPointsTotal += GameSimulation.cutsceneOverlay.ready == 0 ? GameSimulation.yearEndStats.grid[yearStatCellIndex % 5][yearStatCellIndex / 5].points : GameSimulation.yearEndStats.grid[yearStatCellIndex % 5][yearStatCellIndex / 5].points + GameSimulation.yearEndStats.grid[yearStatCellIndex % 5][yearStatCellIndex / 5].delta;
        }
        String yearStatsTitleSpec = GameSimulation.economy.activeCompanyName + "\t" + GameSimulation.formatNumberWithCommas(yearStatPointsTotal);
        GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2060], yearStatsTitleSpec), 120, 82, -1);
        ctx.officeSubmenu.draw(canvas);
        if (UiStringTable.isJapaneseLocale()) {
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[2022], 30, 210);
        } else {
            GameUiDrawUtil.drawSmallUiText(canvas, GameSimulation.zzData.strings[2022], 30, 210);
        }
        int yearDevPointsDeltaPercent = GameSimulation.yearEndStats.devPointsSum > 0 ? ((yearStatPointsTotal * 100) / GameSimulation.yearEndStats.devPointsSum) - 100 : 0;
        if (yearDevPointsDeltaPercent > 0 && GameSimulation.yearEndStats.devPointsSum > 0) {
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 255));
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiTextAligned(canvas, "+ " + (((yearStatPointsTotal * 100) / GameSimulation.yearEndStats.devPointsSum) - 100) + "%", 204, 210, 1);
            } else {
                GameUiDrawUtil.drawSmallUiTextAligned(canvas, "+ " + (((yearStatPointsTotal * 100) / GameSimulation.yearEndStats.devPointsSum) - 100) + "%", 204, 210, 1);
            }
        } else if (yearDevPointsDeltaPercent < 0 && GameSimulation.yearEndStats.devPointsSum > 0) {
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiTextAligned(canvas, "- " + (-(((yearStatPointsTotal * 100) / GameSimulation.yearEndStats.devPointsSum) - 100)) + "%", 204, 210, 1);
            } else {
                GameUiDrawUtil.drawSmallUiTextAligned(canvas, "- " + (-(((yearStatPointsTotal * 100) / GameSimulation.yearEndStats.devPointsSum) - 100)) + "%", 204, 210, 1);
            }
        } else if (yearDevPointsDeltaPercent == 0) {
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            if (GameSimulation.yearEndStats.devPointsSum == 0) {
                String yearStatPointsDisplaySpec = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1052], String.valueOf(yearStatPointsTotal));
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, "+ " + yearStatPointsDisplaySpec, 210, 210, 1);
                } else {
                    GameUiDrawUtil.drawSmallUiTextAligned(canvas, "+ " + yearStatPointsDisplaySpec, 210, 210, 1);
                }
            } else if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1150], 204, 210, 1);
            } else {
                GameUiDrawUtil.drawSmallUiTextAligned(canvas, GameSimulation.zzData.strings[1150], 204, 210, 1);
            }
        }
        boolean hasYearStatChange = false;
        for (int yearStatRowIndex = 0; yearStatRowIndex < 5; yearStatRowIndex++) {
            for (int yearStatColumnIndex = 0; yearStatColumnIndex < 2; yearStatColumnIndex++) {
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                if (GameSimulation.cutsceneOverlay.animTick <= 43) {
                    if (GameSimulation.yearEndStats.grid[yearStatRowIndex][yearStatColumnIndex].delta != 0) {
                        hasYearStatChange = true;
                        if ((GameSimulation.cutsceneOverlay.animTick >= 6 && GameSimulation.cutsceneOverlay.animTick <= 15) || (GameSimulation.cutsceneOverlay.animTick >= 23 && GameSimulation.cutsceneOverlay.animTick <= 43)) {
                            if (GameSimulation.yearEndStats.grid[yearStatRowIndex][yearStatColumnIndex].delta > 0) {
                                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 255));
                                GameUiDrawUtil.drawUiTextAligned(canvas, "+" + GameSimulation.yearEndStats.grid[yearStatRowIndex][yearStatColumnIndex].delta, (((yearStatColumnIndex * 11) + 11) * 6) + 32, (yearStatRowIndex * 17) + 106 + 6 + 7, 1);
                            } else if (GameSimulation.yearEndStats.grid[yearStatRowIndex][yearStatColumnIndex].delta < 0) {
                                canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                                GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.yearEndStats.grid[yearStatRowIndex][yearStatColumnIndex].delta), (((yearStatColumnIndex * 11) + 11) * 6) + 32, (yearStatRowIndex * 17) + 106 + 6 + 7, 1);
                            }
                        }
                    }
                } else {
                    int yearStatRevealOffsetY = 0;
                    canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                    if (GameSimulation.yearEndStats.grid[yearStatRowIndex][yearStatColumnIndex].delta > 0) {
                        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 255));
                        yearStatRevealOffsetY = 18 - (GameSimulation.cutsceneOverlay.animTick - 43);
                        if (yearStatRevealOffsetY < 0) {
                            yearStatRevealOffsetY = 0;
                        }
                    } else if (GameSimulation.yearEndStats.grid[yearStatRowIndex][yearStatColumnIndex].delta < 0) {
                        canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                        yearStatRevealOffsetY = (GameSimulation.cutsceneOverlay.animTick - 43) - 18;
                        if (yearStatRevealOffsetY > 0) {
                            yearStatRevealOffsetY = 0;
                        }
                    }
                    canvas.setClipFromViewportAndDraw(0.0f, (((((yearStatRowIndex * 17) + 106) + 6) + 7) - 12) - 2, 240.0f, 16.0f);
                    GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.yearEndStats.grid[yearStatRowIndex][yearStatColumnIndex].points + GameSimulation.yearEndStats.grid[yearStatRowIndex][yearStatColumnIndex].delta), (((yearStatColumnIndex * 11) + 11) * 6) + 32, yearStatRevealOffsetY + (yearStatRowIndex * 17) + 106 + 6 + 7, 1);
                    canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
                    hasYearStatChange = true;
                }
                int yearStatDisplayValue = GameSimulation.cutsceneOverlay.ready == 0 ? GameSimulation.yearEndStats.grid[yearStatRowIndex][yearStatColumnIndex].points : GameSimulation.yearEndStats.grid[yearStatRowIndex][yearStatColumnIndex].points + GameSimulation.yearEndStats.grid[yearStatRowIndex][yearStatColumnIndex].delta;
                int yearStatBarWidthPx = yearStatDisplayValue < 300 ? (yearStatDisplayValue * 24) / 300 : yearStatDisplayValue < 500 ? (((yearStatDisplayValue - 300) * 6) / 200) + 24 : (((yearStatDisplayValue - 500) * 8) / 499) + 30;
                if (yearStatBarWidthPx == 0 && yearStatDisplayValue > 0) {
                    yearStatBarWidthPx = 1;
                }
                if (yearStatBarWidthPx > 0) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (((yearStatColumnIndex * 11) + 11) * 6) + 35, (yearStatRowIndex * 17) + 110, 134, 148, yearStatBarWidthPx, 8);
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (((yearStatColumnIndex * 11) + 11) * 6) + 35, (yearStatRowIndex * 17) + 110, 134, 156, yearStatBarWidthPx, 8);
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (((yearStatColumnIndex * 11) + 11) * 6) + 35 + yearStatBarWidthPx, (yearStatRowIndex * 17) + 110, 185, 148, 1, 8);
                }
            }
        }
        if (!hasYearStatChange) {
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2032], 146, 143, -1);
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2033], 146, 160, -1);
        }
        if (18 - (GameSimulation.cutsceneOverlay.animTick - 43) < 0) {
            GameSimulation.cutsceneOverlay.ready = 1;
        }
        if (18 - (GameSimulation.cutsceneOverlay.animTick - 43) < -5) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 212, 206, 60, 0, 6, ((GameSimulation.cutsceneOverlay.animTick / 8) % 2) * 3);
        }
        GameDataArchive.createWidget(canvas, 4, 0, 0, 240, 240);
    }

    private static void drawEducationPicker(IkarCanvas canvas, DrawContext ctx) {
        ctx.titleBar.draw(canvas, 218, 170, 11, GameSimulation.zzData.strings[2031] + (GameSimulation.menuNav.pickerIndex + 1) + "/5");
        ctx.pageNav.register(canvas, 218, 170, 11);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        if (UiStringTable.isJapaneseLocale()) {
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[2030], 38, 82);
        } else {
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[2030], 22, 82);
        }
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[GameSimulation.menuNav.pickerIndex + 1350], 152, 82);
        ctx.panel.draw(canvas, 18, 85, 220, 195);
        for (int platformHistoryRowIndex = 0;
                platformHistoryRowIndex < PlatformReleaseHistoryState.RECENT_RELEASE_COUNT;
                platformHistoryRowIndex++) {
            if (GameSimulation.devContracts.ownedEngineLevelBySlot[GameSimulation.menuNav.pickerIndex] > platformHistoryRowIndex) {
                if (GameSimulation.menuNav.pickerIndex == 0 || GameSimulation.menuNav.pickerIndex == 1 || GameSimulation.menuNav.pickerIndex == 3) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.pcSpriteSheet, 30, (((platformHistoryRowIndex * 18) + 112) - 12) - 4, 16, 176, 16, 17);
                } else if (GameSimulation.menuNav.pickerIndex == 2) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.pcSpriteSheet, 30, (((platformHistoryRowIndex * 18) + 112) - 12) - 4, 32, 176, 16, 17);
                } else if (GameSimulation.menuNav.pickerIndex == 4) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.pcSpriteSheet, 30, (((platformHistoryRowIndex * 18) + 112) - 12) - 4, 0, 176, 16, 17);
                }
                PlatformReleaseHistoryEntry platformHistoryEntry =
                        GameSimulation.catalog.platformReleaseHistory.entry(
                                GameSimulation.menuNav.pickerIndex, platformHistoryRowIndex);
                canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1594], String.valueOf(platformHistoryEntry.releaseYear)), 90, (platformHistoryRowIndex * 18) + 112, 1);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 212.0f, 240.0f);
                GameUiDrawUtil.drawUiText(canvas, platformHistoryEntry.title, 96, (platformHistoryRowIndex * 18) + 112);
                canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
            }
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        if (GameSimulation.devContracts.ownedEngineLevelBySlot[GameSimulation.menuNav.pickerIndex] == 0) {
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2029], 120, 210, -1);
            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[(GameSimulation.menuNav.pickerIndex * 2) + 1800], 120, 138, -1);
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[(GameSimulation.menuNav.pickerIndex * 2) + 1800 + 1], 120, 154, -1);
        } else {
            GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1595], String.valueOf(GameSimulation.devContracts.ownedEngineLevelBySlot[GameSimulation.menuNav.pickerIndex])), 120, 210, -1);
        }
    }

    private static void drawEducationShop(IkarCanvas canvas, DrawContext ctx) {
        ctx.titleBar.draw(canvas, 220, 214, 11, GameSimulation.zzData.strings[1596]);
        ctx.panel.draw(canvas, 16, 64, 224, 198);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        for (int budgetCategoryIndex = 0; budgetCategoryIndex < 8; budgetCategoryIndex++) {
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.monthlyBudget.categoryNames[budgetCategoryIndex], ((budgetCategoryIndex / 4) * 112) + 24, ((budgetCategoryIndex % 4) * 32) + 82);
            GameUiDrawUtil.blitSpriteStretch(canvas, GameSimulation.textures.pcSpriteSheet, ((budgetCategoryIndex / 4) * 112) + 36, (((budgetCategoryIndex % 4) * 32) + 94) - 9, 60, 11, 114, 234, 60, 15);
            GameUiDrawUtil.blitSpriteStretch(canvas, GameSimulation.textures.pcSpriteSheet, ((budgetCategoryIndex / 4) * 112) + 36, (((budgetCategoryIndex % 4) * 32) + 94) - 9, GameSimulation.monthlyBudget.byCategory[budgetCategoryIndex] * 6, 11, 114, 219, GameSimulation.monthlyBudget.byCategory[budgetCategoryIndex] * 6, 15);
            if (!ctx.uiBridge.isComponentKindActive(10) || ctx.uiBridge.isComponentActive(10, 917504 | budgetCategoryIndex)) {
                GameDataArchive.createWidgetWithStyle(canvas, 10, ((budgetCategoryIndex / 4) * 112) + 36, (((budgetCategoryIndex % 4) * 32) + 94) - 9, 60, 11, 917504 | budgetCategoryIndex, WidgetHitStyle.defaultMenuGridStyle());
            }
        }
        if (GameSimulation.menuNav.listRowIndex <= 7) {
            int[][] budgetSliderHitRects = GameSimulation.menuNav.listRowIndex / 4 == 0 ? new int[][]{new int[]{30, 8, 12, 12}, new int[]{10, 16, 12, 12}} : new int[][]{new int[]{12, 10, 12, 12}, new int[]{10, 30, 12, 12}};
            WidgetHitStyle budgetDecreaseHitStyle = WidgetHitStyle.withStyleFlags(1);
            if (!ctx.uiBridge.isComponentKindActive(10)) {
                budgetDecreaseHitStyle = WidgetHitStyle.acquireHitStyle();
            }
            budgetDecreaseHitStyle.hitRectBounds = new int[]{budgetSliderHitRects[0][0], budgetSliderHitRects[0][1], budgetSliderHitRects[0][2], budgetSliderHitRects[0][3]};
            WidgetHitStyle budgetIncreaseHitStyle = !ctx.uiBridge.isComponentKindActive(10) ? WidgetHitStyle.acquireHitStyle() : WidgetHitStyle.withStyleFlags(1);
            budgetIncreaseHitStyle.hitRectBounds = new int[]{budgetSliderHitRects[1][0], budgetSliderHitRects[1][1], budgetSliderHitRects[1][2], budgetSliderHitRects[1][3]};
            GameDataArchive.createWidgetWithStyle(canvas, 19, ((((GameSimulation.menuNav.listRowIndex / 4) * 112) + 35) - 9) - ((GameSimulation.clock.animTick / 2) % 2), ((GameSimulation.menuNav.listRowIndex % 4) * 32) + 86, 10, 13, 16, budgetDecreaseHitStyle);
            GameDataArchive.createWidgetWithStyle(canvas, 19, ((GameSimulation.clock.animTick / 2) % 2) + ((GameSimulation.menuNav.listRowIndex / 4) * 112) + 35 + 68, ((GameSimulation.menuNav.listRowIndex % 4) * 32) + 86, 10, 13, 18, budgetIncreaseHitStyle);
        } else {
            canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
            GameUiDrawUtil.fillUiRect(canvas, 158, 214, 52, 14);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((GameSimulation.clock.animTick / 3) % 2) + 206, 217, 66, 0, 16, 10);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 22, 205, 70, 69, 14, 14);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 22, 221, 84, 69, 14, 14);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.themeDefinitions[GameSimulation.devProject.selectedThemeId].name, 40, 217);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId].displayName, 40, 233);
        if (GameSimulation.catalog.themeDefinitions[GameSimulation.devProject.selectedThemeId].salesPoints < 10) {
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 55, 55));
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1107], 122, 217);
        } else {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 115, 208, 73, 84, 16, 10);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 133, 207, ((GameSimulation.catalog.themeDefinitions[GameSimulation.devProject.selectedThemeId].salesPoints / 10) * 10) + 0, 139, 10, 11);
        }
        if (GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId].salesPoints < 10) {
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 55, 55));
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1107], 122, 233);
        } else {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 115, 224, 73, 84, 16, 10);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 133, 223, ((GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId].salesPoints / 10) * 10) + 0, 139, 10, 11);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        if (UiStringTable.isJapaneseLocale()) {
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[2028], 48, 58);
        } else {
            GameUiDrawUtil.drawSmallUiText(canvas, GameSimulation.zzData.strings[2028], 38, 58);
        }
        if (GameSimulation.monthlyBudget.remaining != 0) {
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 180, 47, (GameSimulation.monthlyBudget.remaining % 10) * 10, 139, 10, 11);
            } else {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 192, 47, (GameSimulation.monthlyBudget.remaining % 10) * 10, 139, 10, 11);
            }
            if (GameSimulation.monthlyBudget.remaining >= 10) {
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 163, 47, ((GameSimulation.monthlyBudget.remaining / 10) % 10) * 10, 139, 10, 11);
                } else {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 183, 47, ((GameSimulation.monthlyBudget.remaining / 10) % 10) * 10, 139, 10, 11);
                }
            }
        } else if (UiStringTable.isJapaneseLocale()) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 180, 47, (GameSimulation.monthlyBudget.remaining % 10) * 10, 150, 10, 11);
        } else {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 192, 47, (GameSimulation.monthlyBudget.remaining % 10) * 10, 150, 10, 11);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1093], 184, 227, -1);
        if (!ctx.uiBridge.isComponentKindActive(10)) {
            GameDataArchive.createWidgetWithCell(canvas, 2, 158, 214, 52, 14, 917512);
        }
    }

    private static void drawEducationResult(IkarCanvas canvas, DrawContext ctx) {
        int devContractBlueprintIndex = GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].blueprintId;
        ctx.titleBar.draw(canvas, 218, 150, 11, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1597], GameSimulation.catalog.devContractBlueprints[devContractBlueprintIndex].name));
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 20, 82, 0, 30, 201, 79);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 20, 82, 0, 0, 201, 1);
        canvas.setClipFromViewportAndDraw(20.0f, 83.0f, 199.0f, 77.0f);
        ctx.staffPortrait.draw(canvas, 58, 138, 10, 15, ((GameSimulation.clock.animTick / 3) % 2) + 4, 0);
        ctx.staffPortrait.draw(canvas, 82, 138, GameSimulation.office.staffMembers[0].bodySpriteId, GameSimulation.office.staffMembers[0].faceSpriteId, 5 - ((GameSimulation.clock.animTick / 3) % 2), 0);
        ctx.staffPortrait.draw(canvas, 143, 138, GameSimulation.catalog.devContractBlueprints[devContractBlueprintIndex].cutscenePortraitBodyId, GameSimulation.catalog.devContractBlueprints[devContractBlueprintIndex].cutscenePortraitFaceId, ((GameSimulation.clock.animTick / 3) % 2) + 8, 0);
        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
        canvas.setDrawColor(IkarCanvas.rgbColor(0, 0, 128));
        GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2026], String.valueOf(GameSimulation.cutsceneOverlay.animTick)), 120, 178, -1);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 40, 92, 0, 109, 165, 18);
        GameUiDrawUtil.drawUiTextAligned(canvas, "+" + GameSimulation.formatMoneyDisplay(GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].contractPayMan), 192, 107, 1);
        canvas.setDrawColor(IkarCanvas.rgbColor(228, 237, 252));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1147], 69, 107, -1);
        canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
        GameUiDrawUtil.fillUiRect(canvas, 88, 186, 64, 14);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1598], 120, 199, -1);
        GameDataArchive.createWidget(canvas, 2, 88, 186, 64, 14);
    }

    private static void drawHallOfFame(IkarCanvas canvas, DrawContext ctx) {
        GameSimulation.cutsceneOverlay.animTick++;
        ctx.titleBar.draw(canvas, 218, 170, 11, GameSimulation.zzData.strings[2025]);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        int hofYearStatPointsTotal = 0;
        for (int hofYearStatCellIndex = 0; hofYearStatCellIndex < 10; hofYearStatCellIndex++) {
            hofYearStatPointsTotal += GameSimulation.yearEndStats.grid[hofYearStatCellIndex % 5][hofYearStatCellIndex / 5].points;
        }
        ctx.officeSubmenu.draw(canvas);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        if (GameSimulation.cutsceneOverlay.animTick < 32) {
            GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2024], GameSimulation.economy.activeCompanyName), 120, 82, -1);
        } else {
            String hofYearStatsTitleSpec = GameSimulation.economy.activeCompanyName + "\t" + GameSimulation.formatNumberWithCommas(hofYearStatPointsTotal);
            GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2060], hofYearStatsTitleSpec), 120, 82, -1);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        if ((GameSimulation.cutsceneOverlay.animTick >= 0 && GameSimulation.cutsceneOverlay.animTick < 4) || ((GameSimulation.cutsceneOverlay.animTick >= 8 && GameSimulation.cutsceneOverlay.animTick < 12) || ((GameSimulation.cutsceneOverlay.animTick >= 16 && GameSimulation.cutsceneOverlay.animTick < 20) || (GameSimulation.cutsceneOverlay.animTick >= 24 && GameSimulation.cutsceneOverlay.animTick < 28)))) {
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2023], 120, 210, -1);
        } else if (GameSimulation.cutsceneOverlay.animTick >= 32) {
            GameSimulation.cutsceneOverlay.ready = 1;
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[2022], 30, 210);
            } else {
                GameUiDrawUtil.drawSmallUiText(canvas, GameSimulation.zzData.strings[2022], 30, 210);
            }
            int hofYearDevPointsDeltaPercent = GameSimulation.yearEndStats.devPointsSum > 0 ? ((hofYearStatPointsTotal * 100) / GameSimulation.yearEndStats.devPointsSum) - 100 : 0;
            if (hofYearDevPointsDeltaPercent > 0 && GameSimulation.yearEndStats.devPointsSum > 0) {
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 255));
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, "+ " + (((hofYearStatPointsTotal * 100) / GameSimulation.yearEndStats.devPointsSum) - 100) + "%", 204, 210, 1);
                } else {
                    GameUiDrawUtil.drawSmallUiTextAligned(canvas, "+ " + (((hofYearStatPointsTotal * 100) / GameSimulation.yearEndStats.devPointsSum) - 100) + "%", 204, 210, 1);
                }
            } else if (hofYearDevPointsDeltaPercent < 0 && GameSimulation.yearEndStats.devPointsSum > 0) {
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, "- " + (-(((hofYearStatPointsTotal * 100) / GameSimulation.yearEndStats.devPointsSum) - 100)) + "%", 204, 210, 1);
                } else {
                    GameUiDrawUtil.drawSmallUiTextAligned(canvas, "- " + (-(((hofYearStatPointsTotal * 100) / GameSimulation.yearEndStats.devPointsSum) - 100)) + "%", 204, 210, 1);
                }
            } else if (hofYearDevPointsDeltaPercent == 0) {
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                if (GameSimulation.yearEndStats.devPointsSum == 0) {
                    if (UiStringTable.isJapaneseLocale()) {
                        GameUiDrawUtil.drawUiTextAligned(canvas, "+ " + hofYearStatPointsTotal, 210, 210, 1);
                    } else {
                        GameUiDrawUtil.drawSmallUiTextAligned(canvas, "+ " + hofYearStatPointsTotal, 210, 210, 1);
                    }
                } else if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1150], 210, 210, 1);
                } else {
                    GameUiDrawUtil.drawSmallUiTextAligned(canvas, GameSimulation.zzData.strings[1150], 210, 210, 1);
                }
            }
        }
        int hofGridScrollOffsetY;
        if (GameSimulation.cutsceneOverlay.animTick < 10) {
            hofGridScrollOffsetY = -17;
        } else {
            int hofGridScrollRevealPx = (GameSimulation.cutsceneOverlay.animTick - 10) - 17;
            hofGridScrollOffsetY = hofGridScrollRevealPx > 0 ? 0 : hofGridScrollRevealPx;
        }
        canvas.setClipFromViewportAndDraw(0.0f, 106.0f, 240.0f, 84.0f);
        for (int hofGridCellIndex = 0; hofGridCellIndex < 12; hofGridCellIndex++) {
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.yearEndStats.grid[hofGridCellIndex % 6][hofGridCellIndex / 6].points), ((((hofGridCellIndex / 6) * 11) + 11) * 6) + 32, ((hofGridCellIndex % 6) * 17) + 106 + 6 + 7 + hofGridScrollOffsetY, 1);
            int hofGridStatValue = GameSimulation.yearEndStats.grid[hofGridCellIndex % 6][hofGridCellIndex / 6].points;
            int hofStatBarWidthPx = hofGridStatValue < 300 ? (hofGridStatValue * 24) / 300 : hofGridStatValue < 500 ? (((hofGridStatValue - 300) * 6) / 200) + 24 : (((hofGridStatValue - 500) * 8) / 499) + 30;
            if (hofStatBarWidthPx == 0 && hofGridStatValue > 0) {
                hofStatBarWidthPx = 1;
            }
            if (hofStatBarWidthPx > 0) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((((hofGridCellIndex / 6) * 11) + 11) * 6) + 35, ((hofGridCellIndex % 6) * 17) + 110 + hofGridScrollOffsetY, 134, 148, hofStatBarWidthPx, 8);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((((hofGridCellIndex / 6) * 11) + 11) * 6) + 35, ((hofGridCellIndex % 6) * 17) + 110 + hofGridScrollOffsetY, 134, 156, hofStatBarWidthPx, 8);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((((hofGridCellIndex / 6) * 11) + 11) * 6) + 35 + hofStatBarWidthPx, ((hofGridCellIndex % 6) * 17) + 110 + hofGridScrollOffsetY, 185, 148, 1, 8);
            }
        }
        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
        GameDataArchive.createWidget(canvas, 4, 0, 0, 240, 240);
    }

    private static void drawConsoleRelease(IkarCanvas canvas, DrawContext ctx) {
        ctx.titleBar.draw(canvas, 218, 170, 11, GameSimulation.zzData.strings[1599]);
        int consoleReleaseDevCostMan = GameSimulation.catalog.genrePickerOptions[GameSimulation.devProject.genreId].costMan + GameSimulation.catalog.themePickerOptions[GameSimulation.devProject.themeId].costMan + GameSimulation.catalog.consolePickerOptions[GameSimulation.devProject.consoleId].costMan;
        GameSimulation.devProject.currentBudgetMan = consoleReleaseDevCostMan;
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 19, 86, 0, 0, 201, 109);
        canvas.setClipFromViewportAndDraw(20.0f, 87.0f, 199.0f, 107.0f);
        ctx.staffPortrait.draw(canvas, 34, 172, 10, 15, 4, 0);
        ctx.staffPortrait.draw(canvas, 52, 172, GameSimulation.office.staffMembers[0].bodySpriteId, GameSimulation.office.staffMembers[0].faceSpriteId, 4, 0);
        int assignedDeskPortraitCount = 0;
        for (int deskSlotIndex = 1; deskSlotIndex < GameSimulation.office.staffSlotCount; deskSlotIndex++) {
            if (GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId >= 0) {
                ctx.staffPortrait.draw(canvas, 191 - (assignedDeskPortraitCount * 16), 172, GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].bodySpriteId, GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].faceSpriteId, 8, 0);
                assignedDeskPortraitCount++;
            }
        }
        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
        if (GameSimulation.economy.moneyYenMan > consoleReleaseDevCostMan) {
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        } else {
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
        }
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatCostManDisplay(consoleReleaseDevCostMan), 214, 82, 1);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 40, 94, 0, 109, 165, 18);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 40, 117, 0, 109, 165, 18);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 40, 140, 0, 109, 165, 18);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        int consoleReleaseTitleOffsetX = UiStringTable.isJapaneseLocale() ? 0 : -14;
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1090], consoleReleaseTitleOffsetX + 108, 82);
        canvas.setDrawColor(IkarCanvas.rgbColor(228, 237, 252));
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1765], 56, 108);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1766], 56, 131);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1767], 56, 154);
        GameDataArchive.createWidgetWithCell(canvas, 3, 30, 88, 185, 28, 917504);
        GameDataArchive.createWidgetWithCell(canvas, 3, 30, 111, 185, 28, 917505);
        GameDataArchive.createWidgetWithCell(canvas, 3, 30, 134, 185, 28, 917506);
        GameDataArchive.createWidgetWithCell(canvas, 2, 88, 197, 64, 14, 917507);
        canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
        if (GameSimulation.menuNav.listRowIndex == 0) {
            GameUiDrawUtil.fillUiRect(canvas, 112, ((GameSimulation.menuNav.listRowIndex * 23) + 108) - 12, GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(GameSimulation.catalog.genrePickerOptions[GameSimulation.devProject.genreId].name) + 4, 14);
        } else if (GameSimulation.menuNav.listRowIndex == 1) {
            GameUiDrawUtil.fillUiRect(canvas, 112, ((GameSimulation.menuNav.listRowIndex * 23) + 108) - 12, GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(GameSimulation.catalog.themePickerOptions[GameSimulation.devProject.themeId].name) + 4, 14);
        } else if (GameSimulation.menuNav.listRowIndex == 2) {
            GameUiDrawUtil.fillUiRect(canvas, 112, ((GameSimulation.menuNav.listRowIndex * 23) + 108) - 12, GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(GameSimulation.catalog.consolePickerOptions[GameSimulation.devProject.consoleId].name) + 4, 14);
        } else if (GameSimulation.menuNav.listRowIndex == 3) {
            GameUiDrawUtil.fillUiRect(canvas, 88, 197, 64, 14);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.genrePickerOptions[GameSimulation.devProject.genreId].name, 114, 108);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.themePickerOptions[GameSimulation.devProject.themeId].name, 114, 131);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.consolePickerOptions[GameSimulation.devProject.consoleId].name, 114, 154);
        if (GameSimulation.menuNav.listRowIndex == 0) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((GameSimulation.clock.animTick / 3) % 2) + 192, 98, 66, 0, 16, 10);
        } else if (GameSimulation.menuNav.listRowIndex == 1) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((GameSimulation.clock.animTick / 3) % 2) + 192, 121, 66, 0, 16, 10);
        } else if (GameSimulation.menuNav.listRowIndex == 2) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((GameSimulation.clock.animTick / 3) % 2) + 192, 144, 66, 0, 16, 10);
        } else {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((GameSimulation.clock.animTick / 3) % 2) + 152, 200, 66, 0, 16, 10);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1093], 120, 210, -1);
    }

    private static void drawGameOver(IkarCanvas canvas, DrawContext ctx) {
        int gameOverSpeechBubbleIndex = 44;
        ctx.titleBar.draw(canvas, 220, 170, 11, GameSimulation.zzData.strings[2021]);
        ctx.panel.draw(canvas, 17, 85, 222, 193);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2018], 120, 82, -1);
        ctx.staffPortrait.draw(canvas, 47, 140, 40, 23, ((GameSimulation.clock.animTick / 3) % 2) + 4, 0);
        ctx.staffPortrait.draw(canvas, 79, 140, 33, 24, 5 - ((GameSimulation.clock.animTick / 3) % 2), 0);
        ctx.staffPortrait.draw(canvas, 111, 140, 32, 20, ((GameSimulation.clock.animTick / 3) % 2) + 4, 0);
        ctx.staffPortrait.draw(canvas, 143, 140, 33, 24, 9 - ((GameSimulation.clock.animTick / 3) % 2), 0);
        ctx.staffPortrait.draw(canvas, 175, 140, 40, 23, ((GameSimulation.clock.animTick / 3) % 2) + 8, 0);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 120 - ((GameSimulation.speechBubbles.presets[gameOverSpeechBubbleIndex].srcWidth + 24) / 2), 108, 0, 195, ((GameSimulation.speechBubbles.presets[gameOverSpeechBubbleIndex].srcWidth + 24) / 2) + 1, 18);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((120 - ((GameSimulation.speechBubbles.presets[gameOverSpeechBubbleIndex].srcWidth + 24) / 2)) + (GameSimulation.speechBubbles.presets[gameOverSpeechBubbleIndex].srcWidth + 24)) - ((GameSimulation.speechBubbles.presets[gameOverSpeechBubbleIndex].srcWidth + 24) / 2), 108, 72 - ((GameSimulation.speechBubbles.presets[gameOverSpeechBubbleIndex].srcWidth + 24) / 2), 195, (GameSimulation.speechBubbles.presets[gameOverSpeechBubbleIndex].srcWidth + 24) / 2, 18);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.speechBubbles.spriteSheet, (120 - ((GameSimulation.speechBubbles.presets[gameOverSpeechBubbleIndex].srcWidth + 24) / 2)) + 12, 112, GameSimulation.speechBubbles.presets[gameOverSpeechBubbleIndex].srcX, GameSimulation.speechBubbles.presets[gameOverSpeechBubbleIndex].srcY, GameSimulation.speechBubbles.presets[gameOverSpeechBubbleIndex].srcWidth, 10);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 118, 124, 95, 0, 5, 4);
        canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
        GameUiDrawUtil.fillUiRect(canvas, 94, 197, 52, 14);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1916], 120, 210, -1);
        GameDataArchive.createWidget(canvas, 2, 0, 0, 240, 240);
    }

    private static void drawEnding(IkarCanvas canvas, DrawContext ctx) {
        ctx.titleBar.draw(canvas, 220, 170, 11, GameSimulation.zzData.strings[1600]);
        ctx.panel.draw(canvas, 17, 85, 223, 195);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.devProject.slots[GameSimulation.devProject.activeSlot].title, 120, 82, -1);
        int endingProjectHardSpriteIndex = GameSimulation.devProject.slots[GameSimulation.devProject.activeSlot].hardSpriteIndex;
        IkarBitmap endingProjectHardSprite = GameSimulation.sprites.hardSpriteTextures[endingProjectHardSpriteIndex];
        ctx.hardSpriteLoader.ensureLoaded(endingProjectHardSprite, endingProjectHardSpriteIndex);
        GameUiDrawUtil.blitSprite(canvas, endingProjectHardSprite, 32, 102, 0, 0, 80, 64);
        canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
        int endingConfirmHighlightOffsetX;
        if (UiStringTable.isJapaneseLocale()) {
            GameUiDrawUtil.fillUiRect(canvas, ((GameSimulation.menuNav.pickerIndex * 72) + 60) - 2, 197, 52, 14);
            endingConfirmHighlightOffsetX = 0;
        } else if (GameSimulation.menuNav.pickerIndex == 0) {
            GameUiDrawUtil.fillUiRect(canvas, (((GameSimulation.menuNav.pickerIndex * 72) + 60) - 2) - 16, 197, 82, 14);
            endingConfirmHighlightOffsetX = 15;
        } else {
            GameUiDrawUtil.fillUiRect(canvas, ((GameSimulation.menuNav.pickerIndex * 72) + 60) - 2, 197, 52, 14);
            endingConfirmHighlightOffsetX = 0;
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1768], 84, 210, -1);
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1893], 156, 210, -1);
        GameDataArchive.createWidgetWithCell(canvas, 2, 58, 197, 52, 14, 851968);
        GameDataArchive.createWidgetWithCell(canvas, 2, 130, 197, 52, 14, 851969);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1765], 128, 106);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1766], 128, 138);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1767], 128, 170);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.catalog.genrePickerOptions[GameSimulation.devProject.genreId].name, 174, 122, -1);
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.catalog.themePickerOptions[GameSimulation.devProject.themeId].name, 174, 154, -1);
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.catalog.consolePickerOptions[GameSimulation.devProject.consoleId].name, 174, 186, -1);
        GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1769], String.valueOf(GameSimulation.sequelSales.projectCount)), 72, 186, -1);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((((GameSimulation.menuNav.pickerIndex * 72) + 108) + 0) - ((GameSimulation.clock.animTick / 3) % 2)) + endingConfirmHighlightOffsetX, 200, 66, 0, 16, 10);
    }

    private static void drawHofEdit(IkarCanvas canvas, DrawContext ctx) {
        ctx.titleBar.draw(canvas, 180, 140, 0, GameSimulation.zzData.strings[1941] + " " + (GameSimulation.menuNav.pickerIndex + 1) + "/2");
        GameDataArchive.createWidgetWithCell(canvas, 1, 42 - ((GameSimulation.clock.animTick / 2) % 3), 55, 4, 8, 16);
        GameDataArchive.createWidgetWithCell(canvas, 1, ((GameSimulation.clock.animTick / 2) % 3) + 192, 55, 4, 8, 18);
        ctx.staffPortrait.draw(canvas, 45, 72, 32, 20, 4, 0);
        ctx.staffPortrait.draw(canvas, 179, 69, 33, 24, 8, 0);
        ctx.panel.draw(canvas, 39, 93, 201, 182);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 110, 102, 208, 148, 21, 15);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[GameSimulation.menuNav.pickerIndex + 1784], 120, 87, -1);
        canvas.setDrawColor(IkarCanvas.rgbColor(0, 0, 60));
        if (GameSimulation.hallOfFame.records[GameSimulation.menuNav.pickerIndex].value == 0) {
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1192], 120, 138, -1);
            } else {
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1192], 120, 134, -1);
            }
        } else if (UiStringTable.isJapaneseLocale()) {
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.hallOfFame.records[GameSimulation.menuNav.pickerIndex].title, 120, 138, -1);
        } else {
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.hallOfFame.records[GameSimulation.menuNav.pickerIndex].title, 120, 134, -1);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(200, 100, 60));
        if (GameSimulation.menuNav.pickerIndex == 0) {
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatUnitCountDisplay(GameSimulation.hallOfFame.records[GameSimulation.menuNav.pickerIndex].value), 180, 164, 1);
            } else {
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatUnitCountDisplay(GameSimulation.hallOfFame.records[GameSimulation.menuNav.pickerIndex].value), 180, 170, 1);
            }
        } else if (UiStringTable.isJapaneseLocale()) {
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatMoneyDisplay(GameSimulation.hallOfFame.records[GameSimulation.menuNav.pickerIndex].value), 180, 164, 1);
        } else {
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatMoneyDisplay(GameSimulation.hallOfFame.records[GameSimulation.menuNav.pickerIndex].value), 180, 170, 1);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        if (UiStringTable.isJapaneseLocale()) {
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1715], 60, 164);
        } else {
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1715], 60, 152);
        }
    }

    private static void drawGoty(IkarCanvas canvas, DrawContext ctx) {
        ctx.titleBar.draw(canvas, 200, 145, 11, GameSimulation.zzData.strings[1552]);
        ctx.staffPortrait.draw(canvas, 34, 83, 2, 0, 4, 0);
        ctx.staffPortrait.draw(canvas, 190, 83, 10, 15, 8, 0);
        ctx.panel.draw(canvas, 27, 102, 213, 146);
        ctx.panel.draw(canvas, 27, 152, 213, 196);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[GameSimulation.menuNav.pickerIndex + 1550], 120, 99, -1);
        canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
        GameUiDrawUtil.fillUiRect(canvas, 80, (GameSimulation.menuNav.pickerIndex * 50) + 100 + 10, 96, 14);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((GameSimulation.clock.animTick / 3) % 2) + 174, (GameSimulation.menuNav.pickerIndex * 50) + 100 + 12, 66, 0, 16, 10);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 34, 107, 216, 0, 27, 22);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 38, 159, 132, 129, 18, 18);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        for (int gotyCompanyRowIndex = 0; gotyCompanyRowIndex < 2; gotyCompanyRowIndex++) {
            int gotyCompanyRowTextY = (gotyCompanyRowIndex * 50) + 100 + 23;
            String gotyCompanyName = gotyCompanyRowIndex == 0 ? GameSimulation.economy.secondaryCompanyName : GameSimulation.economy.companyName;
            long gotyCompanyStartWeek = gotyCompanyRowIndex == 0 ? GameSimulation.economy.secondaryStartWeek : GameSimulation.economy.companyStartWeek;
            long gotyCompanyRecordMoneyMan = gotyCompanyRowIndex == 0 ? GameSimulation.economy.secondaryRecordMoneyMan : GameSimulation.economy.companyRecordMoneyMan;
            GameDataArchive.createWidgetWithStyle(canvas, 8, 80, (gotyCompanyRowIndex * 50) + 100 + 10, 96, 14, 851968 | gotyCompanyRowIndex, WidgetHitStyle.acquireHitStyle().withHitRectInsets(240, 240, 10, 35));
            GameUiDrawUtil.drawUiTextAligned(canvas, gotyCompanyName, 128, gotyCompanyRowTextY, -1);
            int gotyCompanyStartWeekIndex = (int) gotyCompanyStartWeek;
            if (gotyCompanyRowIndex == 0) {
                gotyCompanyStartWeekIndex++;
            }
            String gotyCompanyStartDateSpec = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1053], ((gotyCompanyStartWeekIndex / 48) + 1) + "\t" + (((gotyCompanyStartWeekIndex / 4) - ((gotyCompanyStartWeekIndex / 48) * 12)) + 1) + "\t" + ((gotyCompanyStartWeekIndex % 4) + 1));
            GameUiDrawUtil.drawUiTextAligned(canvas, gotyCompanyStartDateSpec, 34, gotyCompanyRowTextY + 16 + 2, 0);
            String gotyCompanyRecordMoneyLine = GameSimulation.formatMoneyDisplay(gotyCompanyRecordMoneyMan);
            GameUiDrawUtil.drawUiTextAligned(canvas, gotyCompanyRecordMoneyLine, 206, gotyCompanyRowTextY + 16 + 2, 1);
        }
    }

    private static void drawDebug(IkarCanvas canvas, DrawContext ctx) {
        IkarSurfaceView.getInstance().getWidth();
        IkarSurfaceView.getInstance().getHeight();
        GameSimulation.refreshWalkingStaffSprites();
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.fillUiRect(canvas, 0, 0, 216, 216);
        canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
        GameUiDrawUtil.drawUiText(canvas, "Debug Window " + (GameSimulation.debug.windowTabIndex + 1), 69, 24);
        if (GameSimulation.debug.windowTabIndex != DebugSimState.DEBUG_WINDOW_TAB_COMPAT_MATRIX) {
            canvas.setDrawColor(IkarCanvas.rgbColor(65, 65, 145));
            GameUiDrawUtil.fillUiRect(canvas, 10, (GameSimulation.staffGallery.cursorRow * 15) + 35, 196, 15);
        }
        if (GameSimulation.debug.windowTabIndex == DebugSimState.DEBUG_WINDOW_TAB_CHEATS) {
            for (int debugToggleRowIndex = 0; debugToggleRowIndex < 2; debugToggleRowIndex++) {
                canvas.setDrawColor(IkarCanvas.rgbColor(145, 65, 65));
                GameUiDrawUtil.fillUiRect(canvas, ((1 - GameSimulation.debug.featureToggleFlags[debugToggleRowIndex]) * 36) + 139, (debugToggleRowIndex * 15) + 50, 24, 15);
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
                GameUiDrawUtil.drawUiText(canvas, "ON    OFF", 142, (debugToggleRowIndex * 15) + 65);
            }
            if (GameSimulation.debug.featureToggleFlags[3] == 0) {
                GameUiDrawUtil.drawUiText(canvas, "< clear >", 70, 95);
            } else {
                GameUiDrawUtil.drawUiText(canvas, "< bgm" + (GameSimulation.debug.featureToggleFlags[3] - 1) + " >", 70, 95);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
            if (GameSimulation.debug.featureToggleFlags[4] == 0) {
                GameUiDrawUtil.drawUiText(canvas, "< clear >", 70, 110);
            } else {
                GameUiDrawUtil.drawUiText(canvas, "< se" + (GameSimulation.debug.featureToggleFlags[4] - 1) + " >", 70, 110);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
            GameUiDrawUtil.drawUiText(canvas, "v Refresh sprites", 20, 50);
            GameUiDrawUtil.drawUiText(canvas, "Misc processing", 20, 65);
            GameUiDrawUtil.drawUiText(canvas, "Draw benchmark", 20, 80);
            GameUiDrawUtil.drawUiText(canvas, "BGM", 20, 95);
            GameUiDrawUtil.drawUiText(canvas, "SFX", 20, 110);
            GameUiDrawUtil.drawUiText(canvas, "Edit combo PCM", 20, 125);
            GameUiDrawUtil.drawUiText(canvas, "WK face/body check", 20, 140);
            GameUiDrawUtil.drawUiText(canvas, "<<                      >>", 20, 155);
            if (GameSimulation.debug.cheatActionIndex == 0) {
                GameUiDrawUtil.drawUiText(canvas, "Add funds", 38, 155);
            } else if (GameSimulation.debug.cheatActionIndex == 1) {
                GameUiDrawUtil.drawUiText(canvas, "Max research data", 38, 155);
            } else if (GameSimulation.debug.cheatActionIndex == 2) {
                GameUiDrawUtil.drawUiText(canvas, "All items owned", 38, 155);
            } else if (GameSimulation.debug.cheatActionIndex == 3) {
                GameUiDrawUtil.drawUiText(canvas, "Hall of fame next game", 38, 155);
            } else if (GameSimulation.debug.cheatActionIndex == 4) {
                GameUiDrawUtil.drawUiText(canvas, "Negative funds", 38, 155);
            } else if (GameSimulation.debug.cheatActionIndex == 5) {
                GameUiDrawUtil.drawUiText(canvas, "Show all PCM/content", 38, 155);
            } else if (GameSimulation.debug.cheatActionIndex == 6) {
                GameUiDrawUtil.drawUiText(canvas, "Release all hardware", 38, 155);
            } else if (GameSimulation.debug.cheatActionIndex == 7) {
                GameUiDrawUtil.drawUiText(canvas, "Random market game", 38, 155);
            }
            GameUiDrawUtil.drawUiText(canvas, "Spawn all recruiting", 20, 170);
            GameUiDrawUtil.drawUiText(canvas, "<<                      >>", 20, 185);
            if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_JOY)) {
                GameUiDrawUtil.drawUiText(canvas, "Show joy event", 38, 185);
            } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_SAD)) {
                GameUiDrawUtil.drawUiText(canvas, "Show sad event", 38, 185);
            } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_HARDWARE_ANNOUNCE)) {
                GameUiDrawUtil.drawUiText(canvas, "Hardware announce", 38, 185);
            } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_FUN_RATING)) {
                GameUiDrawUtil.drawUiText(canvas, "Fun rating challenge", 38, 185);
            } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_MOVE_COORDS)) {
                GameUiDrawUtil.drawUiText(canvas, "Show move coords", 38, 185);
            } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_BUY_ITEM)) {
                GameUiDrawUtil.drawUiText(canvas, "Buy item", 38, 185);
            } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_GAMEDEX)) {
                GameUiDrawUtil.drawUiText(canvas, "GameDex", 38, 185);
            } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_MOVE_EVENT)) {
                GameUiDrawUtil.drawUiText(canvas, "Move event", 38, 185);
            } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_POWER_OUTAGE)) {
                GameUiDrawUtil.drawUiText(canvas, "Power outage", 38, 185);
            } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_BUG_FIX_SMALL)) {
                GameUiDrawUtil.drawUiText(canvas, "Bug fix small", 38, 185);
            } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_BUG_FIX_LARGE)) {
                GameUiDrawUtil.drawUiText(canvas, "Bug fix large", 38, 185);
            } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_MAGAZINE)) {
                GameUiDrawUtil.drawUiText(canvas, "Magazine feature", 38, 185);
            } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_JP_AWARDS)) {
                GameUiDrawUtil.drawUiText(canvas, "JP Game Awards", 38, 185);
            } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_NEW_YEAR_LOTTERY)) {
                GameUiDrawUtil.drawUiText(canvas, "New Year lottery", 38, 185);
            } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_FAN_SHIFT)) {
                GameUiDrawUtil.drawUiText(canvas, "Fan generation shift", 38, 185);
            } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_QUEUE_FORMS)) {
                GameUiDrawUtil.drawUiText(canvas, "Queue forms", 38, 185);
            } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_ENDING)) {
                GameUiDrawUtil.drawUiText(canvas, "Enter ending", 38, 185);
            }
            GameUiDrawUtil.drawUiText(canvas, "<<                      >>", 20, 200);
            if (GameSimulation.debug.officeMoveIndex == 0) {
                GameUiDrawUtil.drawUiText(canvas, "Move small office", 38, 200);
            } else if (GameSimulation.debug.officeMoveIndex == 1) {
                GameUiDrawUtil.drawUiText(canvas, "Move medium office", 38, 200);
            } else if (GameSimulation.debug.officeMoveIndex == 2) {
                GameUiDrawUtil.drawUiText(canvas, "Move large office", 38, 200);
            }
        } else if (GameSimulation.debug.windowTabIndex == DebugSimState.DEBUG_WINDOW_TAB_STAFF_TOOLS) {
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
            GameUiDrawUtil.drawUiText(canvas, "Add fake game product?", 20, 50);
            GameUiDrawUtil.drawUiText(canvas, "Send all staff home?", 20, 65);
            GameUiDrawUtil.drawUiText(canvas, "Return all to desks?", 20, 80);
            GameUiDrawUtil.drawUiText(canvas, "Log game products?", 20, 95);
        } else if (GameSimulation.debug.windowTabIndex == DebugSimState.DEBUG_WINDOW_TAB_COMPAT_MATRIX) {
            IkarSurfaceView.getInstance().getWidth();
            IkarSurfaceView.getInstance().getHeight();
            GameSimulation.refreshWalkingStaffSprites();
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            GameUiDrawUtil.fillUiRect(canvas, 0, 0, 240, 240);
            for (int compatMatrixConsoleRowIndex = 0; compatMatrixConsoleRowIndex < 48; compatMatrixConsoleRowIndex++) {
                for (int compatMatrixThemeIndex = 0; compatMatrixThemeIndex < GameSimulation.catalog.internalThemeCount; compatMatrixThemeIndex++) {
                    if (compatMatrixThemeIndex < GameSimulation.catalog.internalThemeCount && GameSimulation.debug.compatMatrixConsoleColOffset + compatMatrixConsoleRowIndex < GameSimulation.catalog.internalConsoleCount) {
                        int compatRating = GameSimulation.catalog.themeConsoleCompatGrid[compatMatrixThemeIndex][GameSimulation.debug.compatMatrixConsoleColOffset + compatMatrixConsoleRowIndex].compatRating;
                        if (compatRating == 0) {
                            canvas.setDrawColor(IkarCanvas.rgbColor(0, 0, 0));
                        } else if (compatRating == 1) {
                            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 160));
                        } else if (compatRating == 2) {
                            canvas.setDrawColor(IkarCanvas.rgbColor(0, 0, 255));
                        } else if (compatRating == 3) {
                            canvas.setDrawColor(IkarCanvas.rgbColor(160, 30, 30));
                        } else if (compatRating == 4) {
                            canvas.setDrawColor(IkarCanvas.rgbColor(255, 0, 0));
                        } else if (compatRating == 5) {
                            canvas.setDrawColor(IkarCanvas.rgbColor(0, 255, 0));
                        }
                        GameUiDrawUtil.fillUiRect(canvas, compatMatrixThemeIndex * 5, compatMatrixConsoleRowIndex * 5, 5, 5);
                    }
                }
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
            canvas.drawRectOutline(GameSimulation.debug.compatMatrixThemeIndex * 5, GameSimulation.debug.compatMatrixConsoleColBase * 5, 5.0f, 5.0f);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.debug.compatMatrixThemeIndex + " " + GameSimulation.catalog.themeDefinitions[GameSimulation.debug.compatMatrixThemeIndex].name, 120, 14);
            GameUiDrawUtil.drawUiText(canvas, (GameSimulation.debug.compatMatrixConsoleColBase + GameSimulation.debug.compatMatrixConsoleColOffset) + " " + GameSimulation.catalog.consoleDefinitions[GameSimulation.debug.compatMatrixConsoleColBase + GameSimulation.debug.compatMatrixConsoleColOffset].displayName, 120, 29);
            GameUiDrawUtil.drawUiText(canvas, ((int) GameSimulation.catalog.themeConsoleCompatGrid[GameSimulation.debug.compatMatrixThemeIndex][GameSimulation.debug.compatMatrixConsoleColBase + GameSimulation.debug.compatMatrixConsoleColOffset].compatRating) + " " + GameSimulation.zzData.strings[GameSimulation.catalog.themeConsoleCompatGrid[GameSimulation.debug.compatMatrixThemeIndex][GameSimulation.debug.compatMatrixConsoleColBase + GameSimulation.debug.compatMatrixConsoleColOffset].compatRating + 1360], 120, 44);
        }
        IkarSurfaceView.getInstance().getWidth();
        IkarSurfaceView.getInstance().getHeight();
        GameSimulation.refreshWalkingStaffSprites();
    }

}
