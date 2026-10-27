package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarCanvas;
import uilayer.WidgetHitStyle;

/** Main game UI renderer (pause overlay, hub menus, screen dispatch). */
final class GameScreenLayerMainUiDrawer {

    @FunctionalInterface
    interface TitleBarDraw {
        void draw(IkarCanvas canvas, int barWidth, int barHeight, int yOffset, String titleText);
    }

    @FunctionalInterface
    interface PanelDraw {
        void draw(IkarCanvas canvas, int panelLeft, int panelTop, int panelRight, int panelBottom);
    }

    @FunctionalInterface
    interface SoftkeyMenuDraw {
        void draw(IkarCanvas canvas, String[] labels, int menuTop, int selectedRow, int rowHeight);
    }

    @FunctionalInterface
    interface StaffPortraitDraw {
        void draw(IkarCanvas canvas, int x, int y, int bodySpriteId, int faceSpriteId, int poseFrameIndex);
    }

    interface SubScreensDraw {
        void drawDevPick(IkarCanvas canvas);

        void drawDevProgress(IkarCanvas canvas);

        void drawMenus(IkarCanvas canvas);

        void drawMisc(IkarCanvas canvas);
    }

    static final class DrawContext {
        final TitleBarDraw titleBar;
        final PanelDraw panel;
        final SoftkeyMenuDraw softkeyMenu;
        final StaffPortraitDraw staffPortrait;
        final int dialogClosePhase;
        final int volumeKeyPassthrough;
        final SubScreensDraw subScreens;

        DrawContext(
                TitleBarDraw titleBar,
                PanelDraw panel,
                SoftkeyMenuDraw softkeyMenu,
                StaffPortraitDraw staffPortrait,
                int dialogClosePhase,
                int volumeKeyPassthrough,
                SubScreensDraw subScreens) {
            this.titleBar = titleBar;
            this.panel = panel;
            this.softkeyMenu = softkeyMenu;
            this.staffPortrait = staffPortrait;
            this.dialogClosePhase = dialogClosePhase;
            this.volumeKeyPassthrough = volumeKeyPassthrough;
            this.subScreens = subScreens;
        }
    }

    private GameScreenLayerMainUiDrawer() {
    }

    static void draw(IkarCanvas canvas, DrawContext ctx) {
        if (GameSimulation.viewport.advanceMainUiDrawGate(GameSimulation.screenNav.screenId, () -> {
            GameTickLoop.getInstance().requestFullLayerRender();
            ctx.subScreens.drawDevPick(canvas);
        })) {
            return;
        }
        GameSimulation.viewport.markMainUiDrawPending();
        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
        if (!GameSimulation.screenNav.isPauseOverlayClosed()) {
            GameSimulation.softkeyBar.pauseMenu.incrementPanelScale();
            int pauseLayoutScale = GameSimulation.softkeyBar.pauseMenu.panelScale;
            GameDataArchive.createWidgetWithCell(canvas, 16, 0, 0, 240, 240, 22);
            canvas.setDrawColor(IkarCanvas.rgbColor(72, 76, 79));
            canvas.drawRectOutline(5.0f, 25.0f, (pauseLayoutScale * 78) / 3, (pauseLayoutScale * 128) / 3);
            canvas.setDrawColor(IkarCanvas.rgbColor(135, 147, 156));
            canvas.drawRectOutline(6.0f, 26.0f, (pauseLayoutScale * 76) / 3, (pauseLayoutScale * 126) / 3);
            for (int pauseMenuRowIndex = 0; pauseMenuRowIndex < 5; pauseMenuRowIndex++) {
                GameUiDrawUtil.blitSpriteStretch(canvas, GameSimulation.textures.mainUiSpriteSheet, 6, (pauseMenuRowIndex * 25) + 26, (pauseLayoutScale * 76) / 3, (pauseLayoutScale * 26) / 3, 0, 10, (pauseLayoutScale * 58) / 3, (pauseLayoutScale * 20) / 3);
                GameDataArchive.createWidgetWithCell(canvas, 6, 6, (pauseMenuRowIndex * 25) + 26, (pauseLayoutScale * 76) / 3, (pauseLayoutScale * 26) / 3, pauseMenuRowIndex);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
            GameUiDrawUtil.blitSpriteStretch(canvas, GameSimulation.textures.mainUiSpriteSheet, 6, (GameSimulation.screenNav.pauseMenuCursorIndex * 25) + 26, 76, 26, 0, 30, 58, 20);
            for (int pauseMenuIconRowIndex = 0; pauseMenuIconRowIndex < 5; pauseMenuIconRowIndex++) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 12, (pauseMenuIconRowIndex * 25) + 32, (pauseMenuIconRowIndex * 14) + 0, 69, 14, 14);
                canvas.setDrawColor(IkarCanvas.rgbColor(23, 40, 91));
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[pauseMenuIconRowIndex + 1170], 40, (pauseMenuIconRowIndex * 25) + 45);
                } else {
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[pauseMenuIconRowIndex + 1170], 52, (pauseMenuIconRowIndex * 25) + 45, -1);
                }
            }
            if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((GameSimulation.clock.animTick / 6) % 2) + 77, (GameSimulation.screenNav.pauseMenuCursorIndex * 25) + 32, 66, 0, 16, 10);
            }
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_TITLE_HUB) {
            ctx.softkeyMenu.draw(canvas, new String[]{GameSimulation.zzData.strings[1540], GameSimulation.zzData.strings[1541], GameSimulation.zzData.strings[1542], GameSimulation.zzData.strings[1543]}, (GameSimulation.screenNav.pauseMenuCursorIndex * 25) + 25, GameSimulation.menuNav.listRowIndex, 75);
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OPTIONS_MENU) {
            ctx.softkeyMenu.draw(canvas, new String[]{GameSimulation.zzData.strings[1545], GameSimulation.zzData.strings[1546], GameSimulation.zzData.strings[1547], GameSimulation.zzData.strings[1548], GameSimulation.zzData.strings[1549]}, (GameSimulation.screenNav.pauseMenuCursorIndex * 25) + 14, GameSimulation.menuNav.listRowIndex, 81);
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_STAFF_GALLERY_BROWSE) {
            int staffGalleryTriviaBaseIndex = (GameSimulation.staffGallery.pageIndex * 10) + 751;
            ctx.titleBar.draw(canvas, 180, 180, 0, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1060], String.valueOf(GameSimulation.staffGallery.pageIndex + 1)));
            ctx.panel.draw(canvas, 37, 55, 203, 202);
            GameDataArchive.createWidgetWithCell(canvas, 1, 40 - ((GameSimulation.clock.animTick / 2) % 3), 35, 4, 8, 16);
            GameDataArchive.createWidgetWithCell(canvas, 1, ((GameSimulation.clock.animTick / 2) % 3) + 196, 35, 4, 8, 18);
            canvas.setDrawColor(IkarCanvas.rgbColor(0, 0, 60));
            if (GameSimulation.staffGallery.pageIndex == 28) {
                if (ctx.dialogClosePhase % 2 == 0) {
                    GameSimulation.releaseCutscene.releaseCutsceneDropOffset += GameSimulation.releaseCutscene.releaseCutsceneDropVelocity;
                    GameSimulation.releaseCutscene.releaseCutsceneDropVelocity += 4;
                    if (GameSimulation.releaseCutscene.releaseCutsceneDropOffset >= 0) {
                        GameSimulation.releaseCutscene.releaseCutsceneDropVelocity = -24;
                        GameSimulation.releaseCutscene.releaseCutsceneDropOffset = 0;
                    }
                }
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2017], 120, 79, -1);
                ctx.staffPortrait.draw(canvas, 60, 110, 41, 4, ((GameSimulation.clock.animTick / 3) % 2) + 4);
                ctx.staffPortrait.draw(canvas, 80, 106, 33, 24, ((GameSimulation.clock.animTick / 3) % 2) + 4);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 110, (GameSimulation.releaseCutscene.releaseCutsceneDropOffset / 10) + 90, 132, 111, 18, 18);
                ctx.staffPortrait.draw(canvas, 111, 106, 32, 20, ((GameSimulation.clock.animTick / 3) % 2) + 4);
                ctx.staffPortrait.draw(canvas, 142, 106, 40, 23, ((GameSimulation.clock.animTick / 3) % 2) + 8);
                ctx.staffPortrait.draw(canvas, 162, 110, 10, 15, ((GameSimulation.clock.animTick / 3) % 2) + 8);
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2018], 120, 169, -1);
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2019], 120, 187, -1);
            } else if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[staffGalleryTriviaBaseIndex + 0], 48, 79);
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[staffGalleryTriviaBaseIndex + 1], 48, 97);
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[staffGalleryTriviaBaseIndex + 2], 48, 115);
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[staffGalleryTriviaBaseIndex + 3], 48, 133);
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[staffGalleryTriviaBaseIndex + 4], 48, 151);
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[staffGalleryTriviaBaseIndex + 5], 48, 169);
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[staffGalleryTriviaBaseIndex + 6], 48, 187);
            } else {
                GameUiDrawUtil.drawSmallUiText(canvas, GameSimulation.zzData.strings[staffGalleryTriviaBaseIndex + 0], 48, 79);
                GameUiDrawUtil.drawSmallUiText(canvas, GameSimulation.zzData.strings[staffGalleryTriviaBaseIndex + 1], 48, 97);
                GameUiDrawUtil.drawSmallUiText(canvas, GameSimulation.zzData.strings[staffGalleryTriviaBaseIndex + 2], 48, 115);
                GameUiDrawUtil.drawSmallUiText(canvas, GameSimulation.zzData.strings[staffGalleryTriviaBaseIndex + 3], 48, 133);
                GameUiDrawUtil.drawSmallUiText(canvas, GameSimulation.zzData.strings[staffGalleryTriviaBaseIndex + 4], 48, 151);
                GameUiDrawUtil.drawSmallUiText(canvas, GameSimulation.zzData.strings[staffGalleryTriviaBaseIndex + 5], 48, 169);
                GameUiDrawUtil.drawSmallUiText(canvas, GameSimulation.zzData.strings[staffGalleryTriviaBaseIndex + 6], 48, 187);
            }
            GameDataArchive.createWidget(canvas, 4, 0, 55, 240, 147);
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_MAIN_MENU) {
            String[] mainMenuLabelBuffer = new String[6];
            mainMenuLabelBuffer[0] = GameSimulation.zzData.strings[1555];
            int mainMenuVisibleItemCount = 2;
            mainMenuLabelBuffer[1] = GameSimulation.zzData.strings[1771];
            if (GameSimulation.economy.masterpieceGameCount > 0 || GameSimulation.sprites.officeSizeTier >= 2) {
                mainMenuVisibleItemCount = 3;
                mainMenuLabelBuffer[2] = GameSimulation.zzData.strings[1557];
            }
            if (GameSimulation.sprites.officeSizeTier >= 2) {
                mainMenuLabelBuffer[mainMenuVisibleItemCount] = GameSimulation.zzData.strings[1558];
                mainMenuVisibleItemCount++;
            }
            if (RdgsDiag.isEnabled()) {
                mainMenuLabelBuffer[mainMenuVisibleItemCount] = developDebugMenuEntryLabel();
                mainMenuVisibleItemCount++;
            }
            String[] visibleMainMenuLabels = new String[mainMenuVisibleItemCount];
            for (int mainMenuItemIndex = 0; mainMenuItemIndex < mainMenuVisibleItemCount; mainMenuItemIndex++) {
                visibleMainMenuLabels[mainMenuItemIndex] = mainMenuLabelBuffer[mainMenuItemIndex];
            }
            ctx.softkeyMenu.draw(canvas, visibleMainMenuLabels, (GameSimulation.screenNav.pauseMenuCursorIndex * 25) + 25, GameSimulation.menuNav.listRowIndex, 75);
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_DEVELOP_DEBUG_MENU) {
            DevelopDebugMenuScreenDrawer.draw(
                    canvas,
                    (drawCanvas, barWidth, barHeight, yOffset, titleText) ->
                            ctx.titleBar.draw(drawCanvas, barWidth, barHeight, yOffset, titleText),
                    (drawCanvas, panelLeft, panelTop, panelRight, panelBottom) ->
                            ctx.panel.draw(drawCanvas, panelLeft, panelTop, panelRight, panelBottom));
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_UNLOCK_PICKER) {
            ctx.titleBar.draw(canvas, 200, 194, 2, GameSimulation.zzData.strings[1898]);
            ctx.panel.draw(canvas, 28, 51, 212, 181);
            canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.fillUiRect(canvas, (GameSimulation.simPerf.officeSpeedMode * 36) + 125, 62, 26, 14);
                int unlockPickerRowHighlightWidth = GameSimulation.menuNav.listRowIndex == 0 ? 10 : 0;
                GameUiDrawUtil.fillUiRect(canvas, 36, (((GameSimulation.menuNav.listRowIndex * 32) + 90) - 13) - 15, unlockPickerRowHighlightWidth + 50, 14);
            } else {
                if (GameSimulation.isOfficeSpeedNormal()) {
                    GameUiDrawUtil.fillUiRect(canvas, 118, 62, 43, 14);
                } else {
                    GameUiDrawUtil.fillUiRect(canvas, 164, 62, 27, 14);
                }
                GameUiDrawUtil.fillUiRect(canvas, 36, (((GameSimulation.menuNav.listRowIndex * 32) + 90) - 13) - 15, 50, 14);
            }
            if (ctx.volumeKeyPassthrough == 0) {
                GameUiDrawUtil.fillUiRect(canvas, 155, 158, 52, 14);
            } else {
                GameUiDrawUtil.fillUiRect(canvas, 97, 158, 54, 14);
            }
            for (int volumeSliderRowIndex = 0; volumeSliderRowIndex < 2; volumeSliderRowIndex++) {
                GameDataArchive.createWidgetWithStyle(canvas, 11, 120, (((((volumeSliderRowIndex * 32) + 113) - 6) + 1) + 0) - 15, 60, 17, volumeSliderRowIndex == 0 ? 1376256 : 1441792, WidgetHitStyle.withSliderGridAnchor(canvas.getTranslateX() + 120, canvas.getTranslateY()).markSliderTrackStyle());
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1450], 38, 75);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1451], 38, 107);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1452], 38, 139);
            GameUiDrawUtil.drawUiText(canvas, "Display", 38, 171);
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1448], 127, 75);
            } else {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1448], 117, 75);
            }
            GameUiDrawUtil.drawUiText(canvas, "Quality", 99, 171);
            GameUiDrawUtil.drawUiText(canvas, "Speed", (UiStringTable.isJapaneseLocale() ? 0 : 12) + 157, 171);
            GameDataArchive.createWidgetWithStyle(canvas, 5, 0, 53, 240, 32, 917504, WidgetHitStyle.withStyleFlags(5));
            GameDataArchive.createWidgetWithStyle(canvas, 5, 0, 85, 240, 32, 917505, WidgetHitStyle.withStyleFlags(5));
            GameDataArchive.createWidgetWithStyle(canvas, 5, 0, 117, 240, 42, 917506, WidgetHitStyle.withStyleFlags(5));
            GameDataArchive.createWidgetWithStyle(canvas, 5, 0, 149, 240, 42, 917507, WidgetHitStyle.withStyleFlags(5));
            for (int volumeLevelRowIndex = 0; volumeLevelRowIndex < 2; volumeLevelRowIndex++) {
                GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.audio.soundVolumeLevels[volumeLevelRowIndex]), 82, ((volumeLevelRowIndex * 32) + 122) - 15, -1);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(25, 25, 120));
            canvas.drawBitmap(GameSimulation.textures.mainUiSpriteSheet, (111 - ((GameSimulation.clock.animTick / 2) % 3)) - 2, 64.0f, 20, 0, 4, 8);
            canvas.drawBitmap(GameSimulation.textures.mainUiSpriteSheet, (((GameSimulation.clock.animTick / 2) % 3) + 198) - 2, 64.0f, 16, 0, 4, 8);
            GameDataArchive.createWidgetWithCell(canvas, 3, 91, 51, 80, 38, 458752);
            GameDataArchive.createWidgetWithCell(canvas, 3, 146, 51, 80, 38, 458753);
            GameDataArchive.createWidgetWithStyle(canvas, 21, 104, 94, 16, 16, (((GameSimulation.audio.soundVolumeLevels[0] - 1) + 6) % 6) | 1376256, new WidgetHitStyle().withHitRectInsets(40, 6, 9, 7));
            GameDataArchive.createWidgetWithStyle(canvas, 20, 180, 94, 16, 16, (((GameSimulation.audio.soundVolumeLevels[0] + 1) + 6) % 6) | 1376256, new WidgetHitStyle().withHitRectInsets(6, 50, 9, 7));
            GameDataArchive.createWidgetWithStyle(canvas, 21, 104, 126, 16, 16, (((GameSimulation.audio.soundVolumeLevels[1] - 1) + 6) % 6) | 1441792, new WidgetHitStyle().withHitRectInsets(40, 6, 9, 17));
            GameDataArchive.createWidgetWithStyle(canvas, 20, 180, 126, 16, 16, (((GameSimulation.audio.soundVolumeLevels[1] + 1) + 6) % 6) | 1441792, new WidgetHitStyle().withHitRectInsets(6, 50, 9, 17));
            canvas.drawBitmap(GameSimulation.textures.mainUiSpriteSheet, (94 - ((GameSimulation.clock.animTick / 2) % 3)) - 2, 160.0f, 20, 0, 4, 8);
            canvas.drawBitmap(GameSimulation.textures.mainUiSpriteSheet, (((GameSimulation.clock.animTick / 2) % 3) + 210) - 2, 160.0f, 16, 0, 4, 8);
            GameDataArchive.createWidgetWithCell(canvas, 3, 81, 151, 80, 38, 1507329);
            GameDataArchive.createWidgetWithCell(canvas, 3, 136, 151, 80, 38, 1507328);
            if (GameSimulation.menuNav.listRowIndex == 0) {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1453], 39, 198);
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1454], 39, 213);
            } else if (GameSimulation.menuNav.listRowIndex == 1 || GameSimulation.menuNav.listRowIndex == 2) {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1455], 39, 198);
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1456], 39, 213);
            } else if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiText(canvas, "Speed mode removes some", 39, 198);
                GameUiDrawUtil.drawUiText(canvas, "effects and displays.", 39, 213);
            } else {
                GameUiDrawUtil.drawSmallUiText(canvas, "Speed mode removes some", 39, 198);
                GameUiDrawUtil.drawSmallUiText(canvas, "effects and displays.", 39, 213);
            }
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 182, 191, 189, 0, 27, 21);
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_ENGINE_MENU) {
            int engineMenuLocaleOffsetX;
            int engineMenuLocaleOffsetY;
            ctx.titleBar.draw(canvas, 220, 170, 11, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1061], String.valueOf(GameSimulation.menuNav.pageIndex + 1)));
            GameDataArchive.createWidgetWithCell(canvas, 1, 30 - ((GameSimulation.clock.animTick / 2) % 3), 49, 4, 8, 16);
            GameDataArchive.createWidgetWithCell(canvas, 1, ((GameSimulation.clock.animTick / 2) % 3) + 210, 49, 4, 8, 18);
            ctx.panel.draw(canvas, 17, 85, 219, 195);
            GameDataArchive.createWidgetWithStyle(canvas, 12, 219, 86, 3, 107, 1048576, WidgetHitStyle.withCustomStyleParams(new int[]{GameSimulation.menuNav.listItemCount, 6}));
            canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.fillUiRect(canvas, 27, ((GameSimulation.menuNav.listRowIndex * 16) + 106) - 13, 186, 14);
            } else {
                GameUiDrawUtil.fillUiRect(canvas, 22, ((GameSimulation.menuNav.listRowIndex * 16) + 106) - 13, 191, 14);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1085], 47, 82);
            } else {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1085], 37, 82);
            }
            int[] staffRosterStatTotals = new int[5];
            for (int engineMenuCatalogIndex = 0; engineMenuCatalogIndex < GameSimulation.menuNav.listItemCount; engineMenuCatalogIndex++) {
                int engineMenuRosterId = GameSimulation.office.officeDeskAssignments[GameSimulation.menuNav.listItemIds[engineMenuCatalogIndex]].staffRosterId;
                staffRosterStatTotals[0] += GameSimulation.getStaffStatPoints(engineMenuRosterId, 0);
                staffRosterStatTotals[1] += GameSimulation.getStaffStatPoints(engineMenuRosterId, 1);
                staffRosterStatTotals[2] += GameSimulation.getStaffStatPoints(engineMenuRosterId, 2);
                staffRosterStatTotals[3] += GameSimulation.getStaffStatPoints(engineMenuRosterId, 3);
                staffRosterStatTotals[4] += GameSimulation.office.staffMembers[engineMenuRosterId].jobTitleIndex;
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1086], 27, 210);
            } else {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1086], 21, 210);
            }
            if (GameSimulation.menuNav.pageIndex == 0) {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1087], 83, 82);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 151, 72, 73, 84, 13, 10);
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1088], 189, 82);
                } else {
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1088], 176, 82);
                }
                canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1052], String.valueOf(GameSimulation.menuNav.listItemCount)), 75, 210, 1);
                } else {
                    GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1052], String.valueOf(GameSimulation.menuNav.listItemCount)), 103, 210, 1);
                }
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatCostManDisplay(staffRosterStatTotals[4]), 213, 210, 1);
            } else {
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1089], 189, 82);
                } else {
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1089], 184, 82);
                }
                for (int engineMenuStatColumnIndex = 0; engineMenuStatColumnIndex < 4; engineMenuStatColumnIndex++) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((engineMenuStatColumnIndex * 28) + 83) - 2, 70, (engineMenuStatColumnIndex * 15) + 54, 95, 14, 14);
                    canvas.setDrawColor(IkarCanvas.rgbColor(70, 50, 90));
                    GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(staffRosterStatTotals[engineMenuStatColumnIndex]), (engineMenuStatColumnIndex * 28) + 95, 210, 1);
                }
            }
            if (UiStringTable.isJapaneseLocale()) {
                engineMenuLocaleOffsetX = 0;
                engineMenuLocaleOffsetY = 0;
            } else {
                engineMenuLocaleOffsetX = -8;
                engineMenuLocaleOffsetY = -6;
            }
            for (int engineMenuListRowIndex = 0; engineMenuListRowIndex < 6; engineMenuListRowIndex++) {
                if (GameSimulation.menuNav.scrollOffset + engineMenuListRowIndex < GameSimulation.menuNav.listItemCount) {
                    canvas.setClipFromViewportAndDraw(engineMenuLocaleOffsetY + 27, ((((engineMenuListRowIndex * 16) + 94) - 13) + 12) - 2, 15.0f, 16.0f);
                    ctx.staffPortrait.draw(canvas, engineMenuLocaleOffsetY + 27, ((((engineMenuListRowIndex * 16) + 94) - 13) + 12) - 2, GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.scrollOffset + engineMenuListRowIndex]].staffRosterId].bodySpriteId, GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.scrollOffset + engineMenuListRowIndex]].staffRosterId].faceSpriteId, 8);
                    canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
                    canvas.setDrawColor(IkarCanvas.rgbColor(70, 50, 90));
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.scrollOffset + engineMenuListRowIndex]].staffRosterId].displayName, engineMenuLocaleOffsetX + 47, (engineMenuListRowIndex * 16) + 106);
                    if (GameSimulation.menuNav.pageIndex == 0) {
                        GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.jobDefinitions[GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.scrollOffset + engineMenuListRowIndex]].staffRosterId].jobId].title, 83, (engineMenuListRowIndex * 16) + 106);
                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 152, (((engineMenuListRowIndex * 16) + 106) - 12) + 1, GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.scrollOffset + engineMenuListRowIndex]].staffRosterId].jobLevelByJobId[GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.scrollOffset + engineMenuListRowIndex]].staffRosterId].jobId] * 10, 139 - ((GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.scrollOffset + engineMenuListRowIndex]].staffRosterId].jobLevelByJobId[GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.scrollOffset + engineMenuListRowIndex]].staffRosterId].jobId] / 5) * 11), 10, 11);
                        canvas.setDrawColor(IkarCanvas.rgbColor(70, 50, 90));
                        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatPointsMan(GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.scrollOffset + engineMenuListRowIndex]].staffRosterId].jobTitleIndex), 213, (engineMenuListRowIndex * 16) + 106, 1);
                    } else {
                        int staffStaminaPercent = (GameSimulation.office.officeEntities[GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.scrollOffset + engineMenuListRowIndex]].staffRosterId].officeEntityIndex].staminaCurrent * 100) / GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.scrollOffset + engineMenuListRowIndex]].staffRosterId].staminaMax;
                        if (staffStaminaPercent <= 20) {
                            canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                        } else {
                            canvas.setDrawColor(IkarCanvas.rgbColor(70, 50, 90));
                        }
                        GameUiDrawUtil.drawUiTextAligned(canvas, staffStaminaPercent + "%", 213, (engineMenuListRowIndex * 16) + 106, 1);
                        canvas.setDrawColor(IkarCanvas.rgbColor(70, 50, 90));
                        GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.getStaffStatPoints(GameSimulation.office.officeDeskAssignments[GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.scrollOffset + engineMenuListRowIndex]].staffRosterId, 0)), 95, (engineMenuListRowIndex * 16) + 106, 1);
                        GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.getStaffStatPoints(GameSimulation.office.officeDeskAssignments[GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.scrollOffset + engineMenuListRowIndex]].staffRosterId, 1)), 123, (engineMenuListRowIndex * 16) + 106, 1);
                        GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.getStaffStatPoints(GameSimulation.office.officeDeskAssignments[GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.scrollOffset + engineMenuListRowIndex]].staffRosterId, 2)), 151, (engineMenuListRowIndex * 16) + 106, 1);
                        GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.getStaffStatPoints(GameSimulation.office.officeDeskAssignments[GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.scrollOffset + engineMenuListRowIndex]].staffRosterId, 3)), 179, (engineMenuListRowIndex * 16) + 106, 1);
                    }
                }
                GameDataArchive.createWidgetWithStyle(canvas, 9, 27, ((engineMenuListRowIndex * 16) + 106) - 13, 186, 14, 917504 | engineMenuListRowIndex, GameSimulation.menuNav.scrollOffset + engineMenuListRowIndex < GameSimulation.menuNav.listItemCount ? WidgetHitStyle.withStyleFlags(16).withHitRectInsets(27, 0, 3, 2) : null);
            }
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_DEV_BUDGET) {
            ctx.titleBar.draw(canvas, 218, 170, 11, GameSimulation.zzData.strings[1897]);
            int projectStartDevCostMan = ((((GameSimulation.devProject.slots[GameSimulation.devProject.selectedGenreId].devCostMan + 0) + (GameSimulation.catalog.themeDefinitions[GameSimulation.devProject.selectedThemeId].devCostPoints * (GameSimulation.devProject.slots[GameSimulation.devProject.selectedGenreId].genreSalesWeightPercent / 100))) + ((GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId].devCostPoints + (GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId].statPoints * 5)) * (GameSimulation.devProject.slots[GameSimulation.devProject.selectedGenreId].genreSalesWeightPercent / 100))) * (GameSimulation.catalog.directorDefinitions[GameSimulation.catalog.selectedDirectorIndex].costMultiplierPercent + 100)) / 100;
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 248, 248));
            GameUiDrawUtil.fillUiRect(canvas, 20, 86, 200, 50);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 19, 86, 0, 0, 201, 109);
            canvas.setClipFromViewportAndDraw(20.0f, 87.0f, 199.0f, 107.0f);
            ctx.staffPortrait.draw(canvas, 34, 172, 10, 15, 4);
            ctx.staffPortrait.draw(canvas, 52, 172, GameSimulation.office.staffMembers[0].bodySpriteId, GameSimulation.office.staffMembers[0].faceSpriteId, 4);
            int assignedDeskPortraitCount = 0;
            for (int deskSlotIndex = 1; deskSlotIndex < GameSimulation.office.staffSlotCount; deskSlotIndex++) {
                if (GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId >= 0) {
                    ctx.staffPortrait.draw(canvas, 191 - (assignedDeskPortraitCount * 16), 172, GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].bodySpriteId, GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].faceSpriteId, 8);
                    assignedDeskPortraitCount++;
                }
            }
            canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            if (GameSimulation.economy.moneyYenMan > projectStartDevCostMan) {
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            } else {
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
            }
            int devBudgetTitleOffsetX = UiStringTable.isJapaneseLocale() ? 0 : -20;
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatCostManDisplay(projectStartDevCostMan), devBudgetTitleOffsetX + (UiStringTable.isJapaneseLocale() ? 208 : 214), 82, 1);
            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1090], devBudgetTitleOffsetX + 114, 82);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 40, 91, 0, 109, 165, 18);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 40, 110, 0, 109, 165, 18);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 40, 129, 0, 109, 165, 18);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 40, 148, 0, 109, 165, 18);
            GameDataArchive.createWidgetWithCell(canvas, 3, 30, 81, 185, 38, 917504);
            GameDataArchive.createWidgetWithCell(canvas, 3, 30, 100, 185, 38, 917505);
            GameDataArchive.createWidgetWithCell(canvas, 3, 30, 119, 185, 38, 917506);
            GameDataArchive.createWidgetWithCell(canvas, 3, 30, 138, 185, 38, 917507);
            canvas.setDrawColor(IkarCanvas.rgbColor(228, 237, 252));
            int devBudgetRowLabelOffsetX = UiStringTable.isJapaneseLocale() ? 0 : -12;
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1091], devBudgetRowLabelOffsetX + 56, 105);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.LABEL_TYPE), devBudgetRowLabelOffsetX + 56, 124);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.LABEL_SALES), devBudgetRowLabelOffsetX + 56, 143);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1092], devBudgetRowLabelOffsetX + 56, 162);
            canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
            if (GameSimulation.menuNav.listRowIndex < 4) {
                GameUiDrawUtil.fillUiRect(canvas, 124, ((GameSimulation.menuNav.listRowIndex * 19) + 105) - 12, 70, 14);
            } else if (GameSimulation.menuNav.listRowIndex == 4) {
                GameUiDrawUtil.fillUiRect(canvas, 88, 197, 64, 14);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 193.0f, 240.0f);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.devProject.slots[GameSimulation.devProject.selectedGenreId].title, 126, 105);
            canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.themeDefinitions[GameSimulation.devProject.selectedThemeId].name, 126, 124);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId].displayName, 126, 143);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.directorDefinitions[GameSimulation.catalog.selectedDirectorIndex].name, 126, 162);
            if (GameSimulation.menuNav.listRowIndex <= 3) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((GameSimulation.clock.animTick / 3) % 2) + 192, (((GameSimulation.menuNav.listRowIndex * 19) + 105) - 12) + 2, 66, 0, 16, 10);
            } else {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((GameSimulation.clock.animTick / 3) % 2) + 152, 200, 66, 0, 16, 10);
            }
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 102, 112, 70, 69, 14, 14);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 102, 131, 84, 69, 14, 14);
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1093], 120, 210, -1);
            GameDataArchive.createWidgetWithCell(canvas, 2, 88, 197, 64, 14, 917508);
        }
        ctx.subScreens.drawDevPick(canvas);
        ctx.subScreens.drawDevProgress(canvas);
        ctx.subScreens.drawMenus(canvas);
        ctx.subScreens.drawMisc(canvas);
        GameSimulation.screenNav.previousScreenId = GameSimulation.screenNav.screenId;
        GameSimulation.screenNav.titleTutorialPhaseSnapshot = GameSimulation.screenNav.tutorialPhase;
    }

    private static String developDebugMenuEntryLabel() {
        return "Debug";
    }
}
