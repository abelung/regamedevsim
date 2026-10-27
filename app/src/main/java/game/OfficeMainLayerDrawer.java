package game;

import java.lang.reflect.Array;

import gameui.GameDataArchive;
import ikar.android.boot.IkarBootConfig;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarCanvas;
import runtime.ScratchBuffers;
import uilayer.WidgetHitStyle;

/** Main office viewport render pass (tutorial cutscenes, HUD, sprites). */
final class OfficeMainLayerDrawer {

    private OfficeMainLayerDrawer() {
    }

    static void draw(IkarCanvas canvas, GameSimulation sim) {
        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
        if (GameSimulation.screenNav.isTutorialReleaseCutscene()) {
            drawReleaseCutscene(canvas, sim);
        } else if (GameSimulation.screenNav.isTutorialParade()) {
            drawParade(canvas, sim);
        } else if (GameSimulation.screenNav.isTutorialIdle()) {
            drawOfficeIdle(canvas, sim);
        }
        GameSimulation.screenNav.previousScreenId = GameSimulation.screenNav.screenId;
        GameSimulation.screenNav.titleTutorialPhaseSnapshot = GameSimulation.screenNav.tutorialPhase;
        GameSimulation.viewport.clearMainUiDrawPending();
        drawDebugFpsHud(canvas, sim);
        if (GameSimulation.debug.featureToggleFlags[1] == 1) {
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
            canvas.fillRect(7.0f, 39.0f, 18.0f, 62.0f);
            canvas.setDrawColor(IkarCanvas.rgbColor(0, 0, 0));
            canvas.drawTextAligned(new StringBuilder().append(GameSimulation.debug.profileTiming0).toString(), 22.0f, 40.0f, 4);
            canvas.drawTextAligned(new StringBuilder().append(GameSimulation.debug.profileTiming1).toString(), 22.0f, 52.0f, 4);
            canvas.drawTextAligned(new StringBuilder().append(GameSimulation.debug.profileTiming2).toString(), 22.0f, 64.0f, 4);
            canvas.drawTextAligned(new StringBuilder().append(GameSimulation.debug.profileTiming3).toString(), 22.0f, 76.0f, 4);
        }
    }

    private static void drawReleaseCutscene(IkarCanvas canvas, GameSimulation sim) {
        ReleaseCutsceneState release = GameSimulation.releaseCutscene;
        CutsceneOverlayState overlay = GameSimulation.cutsceneOverlay;
            canvas.setDrawColor(IkarCanvas.rgbColor(0, 0, 0));
            GameUiDrawUtil.fillUiRect(canvas, 0, 0, 240, 240);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 0, 35, 0, 0, 240, 170);
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
            if (GameSimulation.booth.consoleTierIndex == 0) {
                GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.RELEASE_GAME_CONTEST_HEADER), sim.resolveCompanyDisplayName(GameSimulation.devProject.slots[GameSimulation.devProject.activeSlot].leadStaffRosterId)), 120, 24, -1);
            } else {
                GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.RELEASE_GAME_EXPO_HEADER), String.valueOf((GameSimulation.clock.weekIndex / 48) + 1)), 120, 24, -1);
            }
            overlay.animTick++;
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
            if (release.releaseCutsceneDialogPhase > ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_PHASE_IDLE) {
                int releaseCutscenePlatformSpriteColumn = release.releaseCutscenePlatformIndex == ReleaseCutsceneState.RELEASE_CUTSCENE_PLATFORM_SLOT_GRAND_PRIZE ? 0 : release.releaseCutscenePlatformIndex == ReleaseCutsceneState.RELEASE_CUTSCENE_PLATFORM_SLOT_WORST_GAME ? 2 : 1;
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.pcSpriteSheet, (120 - (GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(GameSimulation.zzData.strOffset(ZzDataStringId.PLATFORM_NAME_BASE, release.releaseCutscenePlatformIndex)) / 2)) - 22, 58, (releaseCutscenePlatformSpriteColumn * 16) + 0, 176, 16, 17);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.pcSpriteSheet, (GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(GameSimulation.zzData.strOffset(ZzDataStringId.PLATFORM_NAME_BASE, release.releaseCutscenePlatformIndex)) / 2) + 120 + 6, 58, (releaseCutscenePlatformSpriteColumn * 16) + 0, 176, 16, 17);
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strOffset(ZzDataStringId.PLATFORM_NAME_BASE, release.releaseCutscenePlatformIndex), 120, 74, -1);
            }
            if (release.releaseCutsceneDialogPhase == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_PHASE_MAGAZINE_QUOTE) {
                if (overlay.animTick % 4 == 0) {
                    release.releaseCutsceneQuoteIndex = GameSimulation.randomInt(release.magazineQuoteCount);
                }
                GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.MAGAZINE_QUOTE_WRAPPER), release.magazineQuotes[release.releaseCutsceneQuoteIndex].primaryLine), 120, 94, -1);
            }
            if (release.releaseCutsceneDialogPhase >= ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_PHASE_TITLE_FADE) {
                int releaseCutsceneTitleFadeTickNext = release.releaseCutsceneTitleFadeTick + 1;
                release.releaseCutsceneTitleFadeTick = releaseCutsceneTitleFadeTickNext;
                int titleFadeGrayLevel = releaseCutsceneTitleFadeTickNext * 20;
                if (titleFadeGrayLevel > 255) {
                    titleFadeGrayLevel = 255;
                }
                canvas.setDrawColor(IkarCanvas.rgbColor(titleFadeGrayLevel, titleFadeGrayLevel, titleFadeGrayLevel));
                if (release.releasedGameIndexByPlatformSlot[release.releaseCutscenePlatformIndex] >= 0) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.MAGAZINE_QUOTE_WRAPPER), GameSimulation.gameCatalog.games[release.releasedGameIndexByPlatformSlot[release.releaseCutscenePlatformIndex]].gameTitle), 120, 94, -1);
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.economy.activeCompanyName, 120, 114, -1);
                } else {
                    int magazineQuoteFallbackIndex = (-release.releasedGameIndexByPlatformSlot[release.releaseCutscenePlatformIndex]) - 1;
                    GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.MAGAZINE_QUOTE_WRAPPER), release.magazineQuotes[magazineQuoteFallbackIndex].primaryLine), 120, 94, -1);
                    GameUiDrawUtil.drawUiTextAligned(canvas, release.magazineQuotes[magazineQuoteFallbackIndex].secondaryLine, 120, 114, -1);
                }
            }
            int dialogCaptionFadeGrayLevel = overlay.animTick * 26;
            if (dialogCaptionFadeGrayLevel > 255) {
                dialogCaptionFadeGrayLevel = 255;
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(dialogCaptionFadeGrayLevel, dialogCaptionFadeGrayLevel, dialogCaptionFadeGrayLevel));
            String[] releaseCutsceneDialogLines = IkarStringUtil.splitAndTrim(release.releaseCutsceneDialogText, "<br>");
            if (releaseCutsceneDialogLines.length == 1) {
                GameUiDrawUtil.drawUiTextAligned(canvas, release.releaseCutsceneDialogText, 120, 228, -1);
            } else {
                for (int dialogLineIndex = 0; dialogLineIndex < releaseCutsceneDialogLines.length; dialogLineIndex++) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, releaseCutsceneDialogLines[dialogLineIndex], 120, (dialogLineIndex * 15) + 221, -1);
                }
            }
            if (release.releaseIntroCountdownTick > 0) {
                int releaseIntroFadeTickNext = release.releaseIntroCountdownTick + 1;
                release.releaseIntroCountdownTick = releaseIntroFadeTickNext;
                if (releaseIntroFadeTickNext > 14) {
                    releaseIntroFadeTickNext = 14;
                }
                canvas.setDrawColor(IkarCanvas.rgbColor(((releaseIntroFadeTickNext * 225) / 14) + 30, ((releaseIntroFadeTickNext * 216) / 14) + 30, ((releaseIntroFadeTickNext * 211) / 14) + 30));
                GameUiDrawUtil.fillUiRect(canvas, 53, 44, 133, 86);
                if (release.releaseIntroCountdownTick > 11) {
                    sim.ensureHardSpriteTextureLoaded(GameSimulation.sprites.hardSpriteTextures[GameSimulation.devProject.slots[GameSimulation.devProject.activeSlot].hardSpriteIndex], GameSimulation.devProject.slots[GameSimulation.devProject.activeSlot].hardSpriteIndex);
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.sprites.hardSpriteTextures[GameSimulation.devProject.slots[GameSimulation.devProject.activeSlot].hardSpriteIndex], 79, 55, 0, 0, 80, 64);
                }
            }
            if (release.releaseIntroCountdownTick == 6) {
                release.releaseCutsceneTitleVisibleFlag = 1;
            }
            if (release.releaseCutsceneTitleVisibleFlag == 1) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 158, 112, 17, 170, 26, 24);
            } else {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 167, 112, 0, 170, 17, 24);
            }
            if (overlay.animTick >= 7 && ((overlay.animTick - 7) / 8) % 2 == 0) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 224, 230, 60, 4, 6, 3);
            }
            GameDataArchive.createWidget(canvas, 4, 0, 0, 240, 240);
    }

    private static void drawParade(IkarCanvas canvas, GameSimulation sim) {
        ReleaseCutsceneState release = GameSimulation.releaseCutscene;
        BoothState booth = GameSimulation.booth;
            canvas.setDrawColor(IkarCanvas.rgbColor(0, 0, 0));
            GameUiDrawUtil.fillUiRect(canvas, 0, 0, 240, 240);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 0, 35, 0, 0, 240, 170);
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
            GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.GAME_EXPO_HEADER), String.valueOf((GameSimulation.clock.weekIndex / 48) + 1)), 120, 24, -1);
            if (booth.peakVisitorRecordAnimTick <= 0 || booth.peakVisitorRecordAnimTick > 60) {
                GameUiDrawUtil.drawUiText(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.EXPO_BOOTH_LABEL), GameSimulation.economy.activeCompanyName), 16, 228);
            } else {
                int peakVisitorAnimTickNext = booth.peakVisitorRecordAnimTick + 1;
                booth.peakVisitorRecordAnimTick = peakVisitorAnimTickNext;
                if ((peakVisitorAnimTickNext / 10) % 2 == 0) {
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.RECORD_ATTENDANCE_LABEL), 16, 228);
                }
            }
            GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.BOOTH_VISITOR_COUNT), sim.formatNumberWithCommas(booth.visitorCount)), 224, 228, 1);
            if (booth.consoleTierIndex > 0) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 112, 136, 148, 196, 16, 31);
            }
            if (booth.consoleTierIndex == 2) {
                sim.drawStaffPortraitSprite(canvas, 82, 136, 40, 23, ((GameSimulation.clock.animTick / 6) % 2) + 4);
                sim.drawStaffPortraitSprite(canvas, 142, 136, 40, 23, ((GameSimulation.clock.animTick / 6) % 2) + 8);
            }
            if (booth.consoleTierIndex == 3) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 82, 137, 132, 196, 16, 31);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 142, 137, 164, 196, 16, 31);
            }
            if (booth.consoleTierIndex == 4) {
                sim.drawStaffPortraitSprite(canvas, 76, 136, 40, 23, ((GameSimulation.clock.animTick / 6) % 2) + 4);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 94, 137, 132, 196, 16, 31);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 130, 137, 164, 196, 16, 31);
                sim.drawStaffPortraitSprite(canvas, 148, 136, 32, 20, ((GameSimulation.clock.animTick / 6) % 2) + 8);
            }
            drawParadeSideSparkles(canvas, release.releaseParadeTick);
            int[] paradeDrawSortOrderIndices = new int[release.paradeEntities.length];
            for (int paradeFanInitIndex = 0; paradeFanInitIndex < release.releaseParadeFanCount; paradeFanInitIndex++) {
                paradeDrawSortOrderIndices[paradeFanInitIndex] = paradeFanInitIndex;
            }
            for (int paradeSortOuterIndex = 0; paradeSortOuterIndex < release.releaseParadeFanCount; paradeSortOuterIndex++) {
                for (int paradeSortInnerIndex = paradeSortOuterIndex; paradeSortInnerIndex > 0 && release.paradeEntities[paradeDrawSortOrderIndices[paradeSortInnerIndex]].posY < release.paradeEntities[paradeDrawSortOrderIndices[paradeSortInnerIndex - 1]].posY; paradeSortInnerIndex--) {
                    int paradeSortSwapTemp = paradeDrawSortOrderIndices[paradeSortInnerIndex - 1];
                    paradeDrawSortOrderIndices[paradeSortInnerIndex - 1] = paradeDrawSortOrderIndices[paradeSortInnerIndex];
                    paradeDrawSortOrderIndices[paradeSortInnerIndex] = paradeSortSwapTemp;
                }
            }
            for (int paradeDrawIndex = 0; paradeDrawIndex < release.releaseParadeFanCount; paradeDrawIndex++) {
                int paradeFanEntityIndex = paradeDrawSortOrderIndices[paradeDrawIndex];
                ParadeEntity paradeFanEntity = release.paradeEntities[paradeFanEntityIndex];
                int paradePortraitDrawX = (paradeFanEntity.posX / 10) - 8;
                int paradePortraitDrawY = paradeFanEntity.posY / 10;
                sim.drawStaffPortraitSprite(canvas, paradePortraitDrawX, paradePortraitDrawY - 30, paradeFanEntity.bodySpriteId, paradeFanEntity.faceSpriteId, paradeFanEntity.facingFrame);
                int paradeSpeechBubbleTextId = paradeFanEntity.speechBubbleTextIndex;
                if (paradeSpeechBubbleTextId >= 0 && paradeFanEntity.speechBubbleTick > 0) {
                    paradeFanEntity.speechBubbleTick = paradeFanEntity.speechBubbleTick - 1;
                    drawPortraitSpeechBubble(canvas, paradeSpeechBubbleTextId, paradePortraitDrawX, paradePortraitDrawY, paradeFanEntity.staffSlotIndex);
                }
            }
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 0, 189, 0, 196, 68, 16);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 172, 189, 0, 196, 68, 16);
            int releaseParadeBannerDrawX = 210 - (release.releaseParadeTick * 3);
            if (releaseParadeBannerDrawX < 30) {
                releaseParadeBannerDrawX = 30;
            }
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, releaseParadeBannerDrawX, 69, 0, 170, 188, 26);
            GameDataArchive.createWidget(canvas, 4, 0, 0, 240, 240);
    }

    private static void drawOfficeIdle(IkarCanvas canvas, GameSimulation sim) {
            if (GameSimulation.screenNav.titleTutorialPhaseSnapshot != GameSimulation.screenNav.tutorialPhase) {
                GameSimulation.screenNav.previousScreenId = -1;
            }
            if (GameSimulation.screenNav.isTutorialIdle() && GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE && GameSimulation.screenNav.isPauseOverlayClosed() && GameTickLoop.getInstance().getActiveScene() == sim) {
                GameDataArchive.createWidgetWithCell(canvas, 4, 0, 0, 240, 199, 22);
            } else if (GameSimulation.screenNav.isPauseOverlayOpen()) {
                GameDataArchive.createWidgetWithCell(canvas, 4, 0, 0, 240, 240, 22);
            }
            canvas.setClipFromViewportAndDraw(0.0f, 22.0f, 240.0f, 199.0f);
            if (sim.isDevBurnoutEventDelayActive()) {
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                GameUiDrawUtil.fillUiRect(canvas, 0, 22, 240, 199);
            } else {
                if (GameSimulation.textures.titleBgTexture != null) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.titleBgTexture, 0, 22, 0, 0, 240, 177);
                } else {
                    canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                    GameUiDrawUtil.fillUiRect(canvas, 0, 22, 240, 199);
                }
            }
            canvas.setClipFromViewportAndDraw(0.0f, 22.0f, 240.0f, 199.0f);
            OfficeWalkCoordHelper.syncWalkingPortraitSpritePositions();
            OfficeDepthSpriteDrawer.draw(canvas, sim);
            OfficeWalkPathDebug.draw(canvas);
            int devPointsDigitOffsetX = (GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(new StringBuilder().append(GameSimulation.economy.totalDevPoints).toString()) / 6) * 9;
            if (ScratchBuffers.devPhaseDurationByIndex == null) {
                ScratchBuffers.devPhaseDurationByIndex = new int[]{2, 3, 3, 3, 2, 1, 0, 0, 0};
            }
            if (ScratchBuffers.devPhaseStatDeltaTable == null) {
                ScratchBuffers.devPhaseStatDeltaTable = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 7, 2);
            } else {
                ScratchBuffers.clearIntMatrix(ScratchBuffers.devPhaseStatDeltaTable);
            }
            if (ScratchBuffers.devStatBarAnimOffsetY == null) {
                ScratchBuffers.devStatBarAnimOffsetY = new int[7];
            } else {
                ScratchBuffers.clearIntArray(ScratchBuffers.devStatBarAnimOffsetY);
            }
            if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE && GameSimulation.screenNav.isPauseOverlayClosed()) {
                for (int trainingChairStatIndex = 0; trainingChairStatIndex < 7; trainingChairStatIndex++) {
                    int[] trainingChairStatDeltaRow = ScratchBuffers.devPhaseStatDeltaTable[trainingChairStatIndex];
                    int[] trainingChairStatLinkRow = GameSimulation.devProject.trainingChairStatLinks[trainingChairStatIndex];
                    trainingChairStatDeltaRow[0] = 0;
                    trainingChairStatDeltaRow[1] = 0;
                    if (trainingChairStatLinkRow[0] > 0) {
                        trainingChairStatDeltaRow[0] = -ScratchBuffers.devPhaseDurationByIndex[trainingChairStatLinkRow[0] - 1];
                        trainingChairStatLinkRow[0] = trainingChairStatLinkRow[0] + 1;
                        if (trainingChairStatLinkRow[0] == 3) {
                            trainingChairStatLinkRow[1] = 1;
                        }
                        if (trainingChairStatLinkRow[0] > 9) {
                            trainingChairStatLinkRow[0] = 0;
                        }
                    }
                    if (trainingChairStatLinkRow[1] > 0) {
                        trainingChairStatDeltaRow[1] = -ScratchBuffers.devPhaseDurationByIndex[trainingChairStatLinkRow[1] - 1];
                        trainingChairStatLinkRow[1] = trainingChairStatLinkRow[1] + 1;
                        if (trainingChairStatLinkRow[1] > 9) {
                            trainingChairStatLinkRow[1] = 0;
                        }
                    }
                    if (GameSimulation.devProject.trainingChairStatActive[trainingChairStatIndex] == 1) {
                        if (GameSimulation.clock.animTick % 5 == 0) {
                            ScratchBuffers.devStatBarAnimOffsetY[trainingChairStatIndex] = -1;
                        }
                        if (GameSimulation.clock.animTick % 5 == 1) {
                            ScratchBuffers.devStatBarAnimOffsetY[trainingChairStatIndex] = -2;
                        }
                        if (GameSimulation.clock.animTick % 5 == 2) {
                            ScratchBuffers.devStatBarAnimOffsetY[trainingChairStatIndex] = -2;
                        }
                        if (GameSimulation.clock.animTick % 5 == 3) {
                            ScratchBuffers.devStatBarAnimOffsetY[trainingChairStatIndex] = -1;
                        }
                        if (GameSimulation.clock.animTick % 5 == 4) {
                            ScratchBuffers.devStatBarAnimOffsetY[trainingChairStatIndex] = 0;
                        }
                    }
                }
            }
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 2, ScratchBuffers.devStatBarAnimOffsetY[6] + 24, 132, 129, 18, 18);
            GameSimulation.viewport.incrementUiDrawScratchCounter();
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, devPointsDigitOffsetX + 15, ScratchBuffers.devPhaseStatDeltaTable[6][0] + 28, (GameSimulation.economy.totalDevPoints % 10) * 10, 139, 10, 11);
            GameSimulation.viewport.incrementUiDrawScratchCounter();
            if (GameSimulation.economy.totalDevPoints >= 10) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, devPointsDigitOffsetX + 6, ScratchBuffers.devPhaseStatDeltaTable[6][1] + 28, ((GameSimulation.economy.totalDevPoints / 10) % 10) * 10, 139, 10, 11);
                GameSimulation.viewport.incrementUiDrawScratchCounter();
            }
            if (GameSimulation.economy.totalDevPoints >= 100) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, devPointsDigitOffsetX - 3, 28, ((GameSimulation.economy.totalDevPoints / 100) % 10) * 10, 139, 10, 11);
                GameSimulation.viewport.incrementUiDrawScratchCounter();
            }
            canvas.setClipFromViewportAndDraw(0.0f, 26.0f, 240.0f, 214.0f);
            int scrollingBannerBaseY = 38;
            int scrollingBannerSlotIndex = 0;
            while (scrollingBannerSlotIndex < GameSimulation.scrollingBanner.slots.length) {
                ScrollingBannerSlot drawBannerSlot = GameSimulation.scrollingBanner.slots[scrollingBannerSlotIndex];
                if (drawBannerSlot.ticksRemaining <= 0 || drawBannerSlot.startTick - drawBannerSlot.ticksRemaining <= 0) {
                    break;
                }
                int scrollingBannerDrawY = (scrollingBannerSlotIndex != 0 || drawBannerSlot.ticksRemaining >= 16) ? scrollingBannerBaseY : 38 - (16 - drawBannerSlot.ticksRemaining);
                int scrollingBannerIconWidthPx = drawBannerSlot.iconMode >= 0 ? 18 : 0;
                int bannerTextWidthPx = GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(drawBannerSlot.text);
                int bannerBoxWidthPx = bannerTextWidthPx + scrollingBannerIconWidthPx + 8;
                if (GameSimulation.releaseCutscene.releaseParadeIntroFlag == 0) {
                    canvas.setDrawColor(IkarCanvas.rgbColor(241, 238, 230));
                    canvas.setBlendMode(1, 180, 75);
                    canvas.fillRect(236 - bannerBoxWidthPx, ((scrollingBannerSlotIndex * 17) + scrollingBannerDrawY) - 14, bannerBoxWidthPx, 16.0f);
                    canvas.setBlendMode(0, 255, 0);
                } else {
                    canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
                    GameUiDrawUtil.fillUiRect(canvas, 236 - bannerBoxWidthPx, ((scrollingBannerSlotIndex * 17) + scrollingBannerDrawY) - 14, bannerBoxWidthPx, 16);
                }
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                GameUiDrawUtil.drawUiText(canvas, drawBannerSlot.text, (scrollingBannerIconWidthPx + 240) - bannerBoxWidthPx, (scrollingBannerSlotIndex * 17) + scrollingBannerDrawY);
                if (drawBannerSlot.iconMode == 1 || drawBannerSlot.iconMode == 2) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 240 - (scrollingBannerIconWidthPx + bannerTextWidthPx + 8), ((scrollingBannerSlotIndex * 17) + scrollingBannerDrawY) - 12, ((drawBannerSlot.iconMode - 1) * 14) + 70, 69, 14, 14);
                }
                scrollingBannerSlotIndex++;
                scrollingBannerBaseY = scrollingBannerDrawY;
            }
            canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
            if (GameSimulation.screenNav.previousScreenId != GameSimulation.screenNav.screenId) {
                GameSimulation.officeHud.invalidateAll();
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(51, 26, 89));
            String weekDateHudLabel = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.HUD_WEEK_DATE), ((GameSimulation.clock.weekIndex / 48) + 1) + "\t" + (((GameSimulation.clock.weekIndex / 4) - ((GameSimulation.clock.weekIndex / 48) * 12)) + 1) + "\t" + ((GameSimulation.clock.weekIndex % 4) + 1));
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.interfaceBarSpriteSheet, 0, 0, 0, 0, 120, 22);
            GameUiDrawUtil.drawUiText(canvas, weekDateHudLabel, 8, 17);
            GameSimulation.officeHud.weekIndex = GameSimulation.clock.weekIndex;
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.interfaceBarSpriteSheet, GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(weekDateHudLabel) + 12, 0, GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(weekDateHudLabel) + 12, 0, 2, 22);
            GameUiDrawUtil.fillUiRect(canvas, GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(weekDateHudLabel) + 12, (GameSimulation.clock.weekTick / (GameSimulation.clock.ticksPerWeek / 10)) + 6, 2, 2);
            GameSimulation.officeHud.weekTickTenth = GameSimulation.clock.weekTick / (GameSimulation.clock.ticksPerWeek / 10);
            canvas.setDrawColor(IkarCanvas.rgbColor(51, 26, 89));
            GameSimulation.officeHud.moneyYenMan = GameSimulation.economy.moneyYenMan;
            String moneyStr = sim.formatMoneyDisplay(GameSimulation.economy.moneyYenMan);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.interfaceBarSpriteSheet, 120, 0, 120, 0, 120, 22);
            GameUiDrawUtil.drawUiTextAligned(canvas, moneyStr, 232, 17, 1);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.interfaceBarSpriteSheet, 0, 199, 0, 63, 240, 41);
            GameDataArchive.createWidgetWithStyle(canvas, 14, 0, 199, 240, 41, 0, WidgetHitStyle.withGridLayout(0, 10, 4));
            if (GameSimulation.projectBanner.pageCount > 0) {
                int projectBannerAnimPageIndex = GameSimulation.projectBanner.selectedPage;
                int projectBannerAnimTicksSaved = GameSimulation.projectBanner.animTicks;
                int projectBannerAnimTickCount;
                if (GameSimulation.projectBanner.scrollMode != 1) {
                    projectBannerAnimTickCount = GameSimulation.projectBanner.animTicks;
                } else if (GameSimulation.devProject.progress > 0) {
                    projectBannerAnimPageIndex = 1;
                    projectBannerAnimTickCount = 0;
                } else {
                    GameSimulation.projectBanner.scrollMode = 0;
                    projectBannerAnimTickCount = projectBannerAnimTicksSaved;
                }
                int projectBannerSlideOffsetPx = projectBannerAnimTickCount > 0 ? new int[]{0, 1, 3, 8, 18, 24, 32}[projectBannerAnimTickCount] : 0;
                canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.interfaceBarSpriteSheet, 0, 199, 0, 63, 240, 41);
                if (!sim.dataArchive.isComponentKindActive(14) || GameSimulation.projectBanner.assetReady) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.interfaceBarSpriteSheet, 233, 199, 233, 22, 7, 41);
                }
                GameSimulation.projectBanner.drawScrollThumb(canvas, projectBannerAnimPageIndex, GameSimulation.projectBanner.pageCount, sim.dataArchive.isComponentKindActive(14) && GameSimulation.projectBanner.assetReady);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 233, 203, 54, 0, 6, 3);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 233, 234, 60, 0, 6, 3);
                GameSimulation.officeHud.projectBannerSignature = GameSimulation.projectBanner.pageCount + projectBannerAnimPageIndex;
                canvas.setClipFromViewportAndDraw(1.0f, 202.0f, 238.0f, 36.0f);
                for (int projectBannerSlidePanelIndex = 0; projectBannerSlidePanelIndex < 2; projectBannerSlidePanelIndex++) {
                    if (projectBannerSlidePanelIndex == 0 || (projectBannerSlidePanelIndex > 0 && projectBannerAnimTickCount > 0)) {
                        if (projectBannerAnimTickCount > 0) {
                            if (GameSimulation.booth.staffParadeWalkDirection == 1) {
                                projectBannerAnimPageIndex = (((GameSimulation.projectBanner.selectedPage + 1) - projectBannerSlidePanelIndex) + GameSimulation.projectBanner.pageCount) % GameSimulation.projectBanner.pageCount;
                            } else if (GameSimulation.booth.staffParadeWalkDirection == 3) {
                                projectBannerAnimPageIndex = (((GameSimulation.projectBanner.selectedPage - 1) + projectBannerSlidePanelIndex) + GameSimulation.projectBanner.pageCount) % GameSimulation.projectBanner.pageCount;
                            }
                        }
                        int projectBannerEntryIndex;
                        if (projectBannerAnimPageIndex >= GameSimulation.projectBanner.pageCount) {
                            GameSimulation.projectBanner.selectedPage = 0;
                            projectBannerEntryIndex = 0;
                        } else {
                            projectBannerEntryIndex = projectBannerAnimPageIndex;
                        }
                        int projectBannerPanelDrawY = projectBannerAnimTickCount == 0 ? 205 : GameSimulation.booth.staffParadeWalkDirection == 1 ? (241 - (projectBannerSlidePanelIndex * 36)) - projectBannerSlideOffsetPx : GameSimulation.booth.staffParadeWalkDirection == 3 ? (projectBannerSlidePanelIndex * 36) + 169 + projectBannerSlideOffsetPx : 0;
                        if (GameSimulation.projectBanner.pages[projectBannerEntryIndex].entryKind == 2) {
                            int ledgerNetFlowMan = 0;
                            for (int ledgerCategoryIndex = 0; ledgerCategoryIndex < MoneyLedger.CATEGORY_COUNT; ledgerCategoryIndex++) {
                                ledgerNetFlowMan = (ledgerNetFlowMan + GameSimulation.economy.moneyLedger.income(ledgerCategoryIndex, MoneyLedger.PERIOD_YEAR))
                                        - GameSimulation.economy.moneyLedger.expense(ledgerCategoryIndex, MoneyLedger.PERIOD_YEAR);
                            }
                            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.BANNER_SALES_PER_YEAR), 8, projectBannerPanelDrawY + 12 + 0);
                            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.BANNER_INCOME_PER_YEAR), 8, projectBannerPanelDrawY + 12 + 17);
                            if (ledgerNetFlowMan >= 0) {
                                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                            } else {
                                canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                            }
                            GameUiDrawUtil.drawUiTextAligned(canvas, sim.formatCostManDisplay(ledgerNetFlowMan), 134, projectBannerPanelDrawY + 12 + 17, 1);
                            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                            if (UiStringTable.isJapaneseLocale()) {
                                GameUiDrawUtil.drawUiTextAligned(canvas, sim.formatUnitCountDisplay(GameSimulation.gameCatalog.recentGameTitleSlotRing[0]), 134, projectBannerPanelDrawY + 12, 1);
                            } else {
                                GameUiDrawUtil.drawUiTextAligned(canvas, sim.formatNumberWithCommas(GameSimulation.gameCatalog.recentGameTitleSlotRing[0]), 134, projectBannerPanelDrawY + 12, 1);
                            }
                            canvas.setDrawColor(IkarCanvas.rgbColor(191, 203, 218));
                            GameUiDrawUtil.fillUiRect(canvas, 140, projectBannerPanelDrawY, 1, 31);
                            if (GameSimulation.devProject.progress == 0) {
                                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.NO_PROJECT_BANNER_LABEL), 152, projectBannerPanelDrawY + 12 + 0 + 8);
                            }
                            if (GameSimulation.devProject.progress > 0) {
                                if (GameSimulation.devProject.isAtMostConsole()) {
                                    canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                                    if (GameSimulation.sequelSales.sourceGameIndex == -1) {
                                        if (UiStringTable.isJapaneseLocale()) {
                                            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.NEW_GAME_BANNER_LABEL), 146, projectBannerPanelDrawY + 12 + 0);
                                        } else {
                                            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.NEW_GAME_BANNER_LABEL), 141, projectBannerPanelDrawY + 12 + 0);
                                        }
                                    } else if (UiStringTable.isJapaneseLocale()) {
                                        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.SEQUEL_BANNER_LABEL), 146, projectBannerPanelDrawY + 12 + 0);
                                    } else {
                                        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.SEQUEL_BANNER_LABEL), 141, projectBannerPanelDrawY + 12 + 0);
                                    }
                                    if (GameSimulation.devProject.isGame()) {
                                        int devProgressPercent = (GameSimulation.devProject.progress * 100) / GameSimulation.devProject.progressTarget;
                                        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                                        if (UiStringTable.isJapaneseLocale()) {
                                            GameUiDrawUtil.drawUiTextAligned(canvas, devProgressPercent + "%", 230, projectBannerPanelDrawY + 12 + 0, 1);
                                        } else {
                                            GameUiDrawUtil.drawUiTextAligned(canvas, devProgressPercent + "%", 234, projectBannerPanelDrawY + 12 + 0, 1);
                                        }
                                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 149, projectBannerPanelDrawY + 17 + 3, 134, 148, 52, 8);
                                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 150, projectBannerPanelDrawY + 17 + 3, 135, 156, (devProgressPercent * 50) / 100, 8);
                                        projectBannerAnimPageIndex = projectBannerEntryIndex;
                                    } else {
                                        canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                                        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_BANNER_BUGS_LABEL), 173, projectBannerPanelDrawY + 12 + 17);
                                        GameUiDrawUtil.drawUiTextAligned(canvas, new StringBuilder().append(GameSimulation.staffDevStats.stats.creativity).toString(), 227, projectBannerPanelDrawY + 12 + 17, 1);
                                        projectBannerAnimPageIndex = projectBannerEntryIndex;
                                    }
                                } else if (GameSimulation.devProject.isEngineUpgrade()) {
                                    canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                                    if (UiStringTable.isJapaneseLocale()) {
                                        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_BANNER_SUB_LABEL), 146, projectBannerPanelDrawY + 12 + 0);
                                    } else {
                                        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_BANNER_SUB_LABEL), 141, projectBannerPanelDrawY + 12 + 0);
                                    }
                                    canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                                    if (UiStringTable.isJapaneseLocale()) {
                                        GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.ENGINE_UPGRADE_WEEKS_LONG), String.valueOf(GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].upgradeWeeksRemaining)), 230, projectBannerPanelDrawY + 12 + 0, 1);
                                    } else {
                                        GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.ENGINE_UPGRADE_WEEKS_LONG), String.valueOf(GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].upgradeWeeksRemaining)), 233, projectBannerPanelDrawY + 12 + 0, 1);
                                    }
                                    int engineUpgradeStatTargetSum = 0;
                                    int engineUpgradeStaffStatSum = 0;
                                    for (int engineUpgradeSummaryStatIndex = 0; engineUpgradeSummaryStatIndex < 4; engineUpgradeSummaryStatIndex++) {
                                        if (GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].upgradeStatTargets[engineUpgradeSummaryStatIndex] > 0) {
                                            engineUpgradeStatTargetSum += GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].upgradeStatTargets[engineUpgradeSummaryStatIndex];
                                            engineUpgradeStaffStatSum += GameSimulation.staffDevStats.stats.get(engineUpgradeSummaryStatIndex);
                                        }
                                    }
                                    int engineUpgradeSummaryProgressPct = (engineUpgradeStaffStatSum * 100) / engineUpgradeStatTargetSum;
                                    canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                                    GameUiDrawUtil.drawUiTextAligned(canvas, engineUpgradeSummaryProgressPct + "%", 158, projectBannerPanelDrawY + 12 + 17, -1);
                                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 178, projectBannerPanelDrawY + 17 + 2, 134, 148, 52, 8);
                                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 179, projectBannerPanelDrawY + 17 + 2, 135, 156, (engineUpgradeSummaryProgressPct * 50) / 100, 8);
                                    projectBannerAnimPageIndex = projectBannerEntryIndex;
                                } else if (GameSimulation.devProject.isTraining()) {
                                    canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                                    if (GameSimulation.devProject.isStaffTraining()) {
                                        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_PROJECT_BANNER_STAFF_TRAINING), 146, projectBannerPanelDrawY + 12 + 0);
                                    } else {
                                        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_PROJECT_BANNER_TEAM_TRAINING), 146, projectBannerPanelDrawY + 12 + 0);
                                    }
                                    int devStatTargetSum = 0;
                                    int devStaffStatSum = 0;
                                    for (int devSummaryStatIndex = 0; devSummaryStatIndex < 4; devSummaryStatIndex++) {
                                        if (GameSimulation.devProject.statTargets[devSummaryStatIndex] > 0) {
                                            devStatTargetSum += GameSimulation.devProject.statTargets[devSummaryStatIndex];
                                            devStaffStatSum += GameSimulation.staffDevStats.stats.get(devSummaryStatIndex);
                                        }
                                    }
                                    int devSummaryProgressPct = (devStaffStatSum * 100) / devStatTargetSum;
                                    canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                                    GameUiDrawUtil.drawUiTextAligned(canvas, devSummaryProgressPct + "%", 158, projectBannerPanelDrawY + 12 + 17, -1);
                                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 178, projectBannerPanelDrawY + 17 + 2, 134, 148, 52, 8);
                                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 179, projectBannerPanelDrawY + 17 + 2, 135, 156, (devSummaryProgressPct * 50) / 100, 8);
                                }
                            }
                            projectBannerAnimPageIndex = projectBannerEntryIndex;
                        } else if (GameSimulation.projectBanner.pages[projectBannerEntryIndex].entryKind == 0) {
                            if (GameSimulation.devProject.isAtMostConsole()) {
                                if (GameSimulation.devProject.isSequel()) {
                                    canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 4, projectBannerPanelDrawY + 12 + 6, 40, 180, 41, 11);
                                } else {
                                    int devProgressPercentDisplay = (GameSimulation.devProject.progress * 100) / GameSimulation.devProject.progressTarget;
                                    if (devProgressPercentDisplay >= 100) {
                                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 8, projectBannerPanelDrawY + 17 + 1, 112, 139, 20, 11);
                                    } else {
                                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 18, projectBannerPanelDrawY + 17 + 1, ((devProgressPercentDisplay % 10) * 10) + 0, 139, 10, 11);
                                        if (devProgressPercentDisplay >= 10) {
                                            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 8, projectBannerPanelDrawY + 17 + 1, (((devProgressPercentDisplay / 10) % 10) * 10) + 0, 139, 10, 11);
                                        }
                                    }
                                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 28, projectBannerPanelDrawY + 17 + 1, 101, 139, 11, 11);
                                }
                                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                                if (GameSimulation.sequelSales.sourceGameIndex == -1) {
                                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_BANNER_NEW_LABEL), 11, projectBannerPanelDrawY + 12 + 1);
                                } else if (UiStringTable.isJapaneseLocale()) {
                                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_BANNER_SEQUEL_LABEL), 11, projectBannerPanelDrawY + 12 + 1);
                                } else {
                                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_BANNER_SEQUEL_LABEL), 25, projectBannerPanelDrawY + 12 + 1, -1);
                                }
                                canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_BANNER_FUN_LABEL), 52, projectBannerPanelDrawY + 12 + 17);
                                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_BANNER_FAME_LABEL), 118, projectBannerPanelDrawY + 12 + 17);
                                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                                GameUiDrawUtil.drawUiTextAligned(canvas, new StringBuilder().append(StaffDevStatsState.StaffProjectStat.FUN.get()).toString(), 106, projectBannerPanelDrawY + 12 + 17, 1);
                                GameUiDrawUtil.drawUiTextAligned(canvas, new StringBuilder().append(StaffDevStatsState.StaffProjectStat.FANS.get()).toString(), 172, projectBannerPanelDrawY + 12 + 17, 1);
                                for (int devStatIconIndex = 0; devStatIconIndex < 4; devStatIconIndex++) {
                                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (devStatIconIndex * 47) + 48, ScratchBuffers.devStatBarAnimOffsetY[devStatIconIndex] + (projectBannerPanelDrawY - 2), (devStatIconIndex * 18) + 132, 111, 18, 18);
                                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (devStatIconIndex * 46) + 52 + 30, ScratchBuffers.devPhaseStatDeltaTable[devStatIconIndex][0] + projectBannerPanelDrawY + 3, (GameSimulation.staffDevStats.stats.get(devStatIconIndex) % 10) * 10, 139, 10, 11);
                                    if (GameSimulation.staffDevStats.stats.get(devStatIconIndex) >= 10) {
                                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (((devStatIconIndex * 46) + 52) + 30) - 9, ScratchBuffers.devPhaseStatDeltaTable[devStatIconIndex][1] + projectBannerPanelDrawY + 3, ((GameSimulation.staffDevStats.stats.get(devStatIconIndex) / 10) % 10) * 10, 139, 10, 11);
                                    }
                                    if (GameSimulation.staffDevStats.stats.get(devStatIconIndex) >= 100) {
                                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (((devStatIconIndex * 46) + 52) + 30) - 18, projectBannerPanelDrawY + 3, ((GameSimulation.staffDevStats.stats.get(devStatIconIndex) / 100) % 10) * 10, 139, 10, 11);
                                    }
                                }
                                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 190, ScratchBuffers.devStatBarAnimOffsetY[4] + (projectBannerPanelDrawY - 2) + 17, 204, 111, 18, 18);
                                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 220, ScratchBuffers.devPhaseStatDeltaTable[4][0] + (((projectBannerPanelDrawY + 3) + 17) - 1), (GameSimulation.staffDevStats.stats.creativity % 10) * 10, 150, 10, 11);
                                if (GameSimulation.staffDevStats.stats.creativity >= 10) {
                                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 211, ScratchBuffers.devPhaseStatDeltaTable[4][1] + (((projectBannerPanelDrawY + 3) + 17) - 1), ((GameSimulation.staffDevStats.stats.creativity / 10) % 10) * 10, 150, 10, 11);
                                }
                                if (GameSimulation.staffDevStats.stats.creativity >= 100) {
                                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 202, ((projectBannerPanelDrawY + 3) + 17) - 1, ((GameSimulation.staffDevStats.stats.creativity / 100) % 10) * 10, 150, 10, 11);
                                    projectBannerAnimPageIndex = projectBannerEntryIndex;
                                }
                                projectBannerAnimPageIndex = projectBannerEntryIndex;
                            } else if (GameSimulation.devProject.isEngineUpgrade()) {
                                canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.CONTRACT_BANNER_LABEL), 8, projectBannerPanelDrawY + 12);
                                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                                if (UiStringTable.isJapaneseLocale()) {
                                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_BANNER_DEADLINE_LABEL), 8, projectBannerPanelDrawY + 12 + 17);
                                    GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.ENGINE_UPGRADE_WEEKS_SHORT), String.valueOf(GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].upgradeWeeksRemaining)), 56, projectBannerPanelDrawY + 12 + 17, 1);
                                } else {
                                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_BANNER_DEADLINE_LABEL), 4, projectBannerPanelDrawY + 12 + 17);
                                    GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.ENGINE_UPGRADE_WEEKS_SHORT), String.valueOf(GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].upgradeWeeksRemaining)), 68, projectBannerPanelDrawY + 12 + 17, 1);
                                }
                                int engineUpgradeStatRowIndex = 0;
                                for (int engineUpgradeStatSlotIndex = 0; engineUpgradeStatSlotIndex < 4; engineUpgradeStatSlotIndex++) {
                                    if (GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].upgradeStatTargets[engineUpgradeStatSlotIndex] > 0) {
                                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 116, (engineUpgradeStatRowIndex * 17) + projectBannerPanelDrawY + 2, 109, 116, 11, 11);
                                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 106, ScratchBuffers.devPhaseStatDeltaTable[engineUpgradeStatSlotIndex][0] + projectBannerPanelDrawY + 2 + (engineUpgradeStatRowIndex * 17), (GameSimulation.staffDevStats.stats.get(engineUpgradeStatSlotIndex) % 10) * 10, 139, 10, 11);
                                        if (GameSimulation.staffDevStats.stats.get(engineUpgradeStatSlotIndex) >= 10) {
                                            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 97, ScratchBuffers.devPhaseStatDeltaTable[engineUpgradeStatSlotIndex][1] + projectBannerPanelDrawY + 2 + (engineUpgradeStatRowIndex * 17), ((GameSimulation.staffDevStats.stats.get(engineUpgradeStatSlotIndex) / 10) % 10) * 10, 139, 10, 11);
                                        }
                                        if (GameSimulation.staffDevStats.stats.get(engineUpgradeStatSlotIndex) >= 100) {
                                            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 88, (engineUpgradeStatRowIndex * 17) + projectBannerPanelDrawY + 2, ((GameSimulation.staffDevStats.stats.get(engineUpgradeStatSlotIndex) / 100) % 10) * 10, 139, 10, 11);
                                        }
                                        int engineUpgradeTargetDigitCharCount = new StringBuilder().append(GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].upgradeStatTargets[engineUpgradeStatSlotIndex]).toString().length();
                                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (engineUpgradeTargetDigitCharCount * 9) + 118, (engineUpgradeStatRowIndex * 17) + projectBannerPanelDrawY + 2, (GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].upgradeStatTargets[engineUpgradeStatSlotIndex] % 10) * 10, 139, 10, 11);
                                        if (GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].upgradeStatTargets[engineUpgradeStatSlotIndex] >= 10) {
                                            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((engineUpgradeTargetDigitCharCount * 9) + 118) - 9, (engineUpgradeStatRowIndex * 17) + projectBannerPanelDrawY + 2, ((GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].upgradeStatTargets[engineUpgradeStatSlotIndex] / 10) % 10) * 10, 139, 10, 11);
                                        }
                                        if (GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].upgradeStatTargets[engineUpgradeStatSlotIndex] >= 100) {
                                            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((engineUpgradeTargetDigitCharCount * 9) + 118) - 18, (engineUpgradeStatRowIndex * 17) + projectBannerPanelDrawY + 2, ((GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].upgradeStatTargets[engineUpgradeStatSlotIndex] / 100) % 10) * 10, 139, 10, 11);
                                        }
                                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 66, ScratchBuffers.devStatBarAnimOffsetY[engineUpgradeStatSlotIndex] + (projectBannerPanelDrawY - 3) + (engineUpgradeStatRowIndex * 17), (engineUpgradeStatSlotIndex * 18) + 132, 111, 18, 18);
                                        int engineUpgradeStatProgressPct = (GameSimulation.staffDevStats.stats.get(engineUpgradeStatSlotIndex) * 100) / GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].upgradeStatTargets[engineUpgradeStatSlotIndex];
                                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 166, (engineUpgradeStatRowIndex * 17) + projectBannerPanelDrawY + 3, 134, 148, 52, 8);
                                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 167, (engineUpgradeStatRowIndex * 17) + projectBannerPanelDrawY + 3, 135, 156, (engineUpgradeStatProgressPct * 50) / 100, 8);
                                        engineUpgradeStatRowIndex++;
                                    }
                                }
                                projectBannerAnimPageIndex = projectBannerEntryIndex;
                            } else {
                                if (GameSimulation.devProject.isTraining()) {
                                    canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.CONSOLE_BANNER_LABEL), 8, projectBannerPanelDrawY + 12);
                                    if (GameSimulation.devProject.isStaffTraining()) {
                                        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_BANNER_PART1_LABEL), 8, projectBannerPanelDrawY + 12 + 17);
                                    } else {
                                        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.DEV_BANNER_PART2_LABEL), 8, projectBannerPanelDrawY + 12 + 17);
                                    }
                                    int devTargetStatRowIndex = 0;
                                    for (int devTargetStatSlotIndex = 0; devTargetStatSlotIndex < 4; devTargetStatSlotIndex++) {
                                        if (GameSimulation.devProject.statTargets[devTargetStatSlotIndex] > 0) {
                                            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 116, (devTargetStatRowIndex * 17) + projectBannerPanelDrawY + 2, 109, 116, 11, 11);
                                            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 106, ScratchBuffers.devPhaseStatDeltaTable[devTargetStatSlotIndex][0] + projectBannerPanelDrawY + 2 + (devTargetStatRowIndex * 17), (GameSimulation.staffDevStats.stats.get(devTargetStatSlotIndex) % 10) * 10, 139, 10, 11);
                                            if (GameSimulation.staffDevStats.stats.get(devTargetStatSlotIndex) >= 10) {
                                                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 97, ScratchBuffers.devPhaseStatDeltaTable[devTargetStatSlotIndex][1] + projectBannerPanelDrawY + 2 + (devTargetStatRowIndex * 17), ((GameSimulation.staffDevStats.stats.get(devTargetStatSlotIndex) / 10) % 10) * 10, 139, 10, 11);
                                            }
                                            if (GameSimulation.staffDevStats.stats.get(devTargetStatSlotIndex) >= 100) {
                                                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 88, (devTargetStatRowIndex * 17) + projectBannerPanelDrawY + 2, ((GameSimulation.staffDevStats.stats.get(devTargetStatSlotIndex) / 100) % 10) * 10, 139, 10, 11);
                                            }
                                            int devTargetDigitCharCount = new StringBuilder().append(GameSimulation.devProject.statTargets[devTargetStatSlotIndex]).toString().length();
                                            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (devTargetDigitCharCount * 9) + 118, (devTargetStatRowIndex * 17) + projectBannerPanelDrawY + 2, (GameSimulation.devProject.statTargets[devTargetStatSlotIndex] % 10) * 10, 139, 10, 11);
                                            if (GameSimulation.devProject.statTargets[devTargetStatSlotIndex] >= 10) {
                                                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((devTargetDigitCharCount * 9) + 118) - 9, (devTargetStatRowIndex * 17) + projectBannerPanelDrawY + 2, ((GameSimulation.devProject.statTargets[devTargetStatSlotIndex] / 10) % 10) * 10, 139, 10, 11);
                                            }
                                            if (GameSimulation.devProject.statTargets[devTargetStatSlotIndex] >= 100) {
                                                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((devTargetDigitCharCount * 9) + 118) - 18, (devTargetStatRowIndex * 17) + projectBannerPanelDrawY + 2, ((GameSimulation.devProject.statTargets[devTargetStatSlotIndex] / 100) % 10) * 10, 139, 10, 11);
                                            }
                                            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 66, ScratchBuffers.devStatBarAnimOffsetY[devTargetStatSlotIndex] + (projectBannerPanelDrawY - 3) + (devTargetStatRowIndex * 17), (devTargetStatSlotIndex * 18) + 132, 111, 18, 18);
                                            int devTargetStatProgressPct = (GameSimulation.staffDevStats.stats.get(devTargetStatSlotIndex) * 100) / GameSimulation.devProject.statTargets[devTargetStatSlotIndex];
                                            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 166, (devTargetStatRowIndex * 17) + projectBannerPanelDrawY + 3, 134, 148, 52, 8);
                                            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 167, (devTargetStatRowIndex * 17) + projectBannerPanelDrawY + 3, 135, 156, (devTargetStatProgressPct * 50) / 100, 8);
                                            devTargetStatRowIndex++;
                                        }
                                    }
                                    projectBannerAnimPageIndex = projectBannerEntryIndex;
                                }
                                projectBannerAnimPageIndex = projectBannerEntryIndex;
                            }
                        } else if (GameSimulation.projectBanner.pages[projectBannerEntryIndex].entryKind == 1) {
                            int bannerSaleGameIndex = GameSimulation.gameCatalog.saleSlots[GameSimulation.projectBanner.pages[projectBannerEntryIndex].saleSlotIndex].gameIndex;
                            int bannerSaleChartSlotIndex = GameSimulation.gameCatalog.games[bannerSaleGameIndex].saleSlotIndex;
                            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 6, projectBannerPanelDrawY - 1, 0, 69, 14, 14);
                            GameUiDrawUtil.drawUiTextAligned(canvas, sim.formatUnitCountDisplay(GameSimulation.gameCatalog.games[bannerSaleGameIndex].cumulativeUnitsSold), 110, projectBannerPanelDrawY + 12 + 17, 1);
                            canvas.setClipFromViewportAndDraw(1.0f, 202.0f, 114.0f, 36.0f);
                            GameUiDrawUtil.drawUiText(canvas, GameSimulation.gameCatalog.games[bannerSaleGameIndex].gameTitle, 26, projectBannerPanelDrawY + 12);
                            canvas.setClipFromViewportAndDraw(1.0f, 202.0f, 238.0f, 36.0f);
                            canvas.setDrawColor(IkarCanvas.rgbColor(191, 203, 218));
                            GameUiDrawUtil.fillUiRect(canvas, 116, projectBannerPanelDrawY, 1, 31);
                            if (GameSimulation.gameCatalog.games[bannerSaleGameIndex].releaseStatus <= 3) {
                                int saleChartPeakUnits = 0;
                                for (int saleChartWeekScanIndex = 0; saleChartWeekScanIndex < 12; saleChartWeekScanIndex++) {
                                    if (saleChartPeakUnits < GameSimulation.gameCatalog.saleSlots[bannerSaleChartSlotIndex].weeklyUnits[saleChartWeekScanIndex]) {
                                        saleChartPeakUnits = GameSimulation.gameCatalog.saleSlots[bannerSaleChartSlotIndex].weeklyUnits[saleChartWeekScanIndex];
                                    }
                                }
                                int saleChartScaleMaxUnits = saleChartPeakUnits < 1000 ? 1000 : saleChartPeakUnits < 5000 ? 5000 : saleChartPeakUnits < 10000 ? 10000 : saleChartPeakUnits < 50000 ? 50000 : saleChartPeakUnits < 100000 ? 100000 : saleChartPeakUnits < 300000 ? 300000 : saleChartPeakUnits < 500000 ? 500000 : saleChartPeakUnits < 750000 ? 750000 : saleChartPeakUnits < 1000000 ? 1000000 : saleChartPeakUnits;
                                for (int saleChartBarIndex = 0; saleChartBarIndex < 12; saleChartBarIndex++) {
                                    int saleChartBarHeightPx = (GameSimulation.gameCatalog.saleSlots[bannerSaleChartSlotIndex].weeklyUnits[saleChartBarIndex] * 31) / saleChartScaleMaxUnits;
                                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 221 - (saleChartBarIndex * 9), (projectBannerPanelDrawY + 31) - saleChartBarHeightPx, 84, 183, 6, saleChartBarHeightPx);
                                    int saleChartRankMarkerY = 31 - GameSimulation.gameCatalog.saleSlots[bannerSaleChartSlotIndex].chartWeeks[saleChartBarIndex];
                                    if (GameSimulation.gameCatalog.saleSlots[bannerSaleChartSlotIndex].chartWeeks[saleChartBarIndex] > 0 && saleChartBarIndex - 1 >= 0 && GameSimulation.gameCatalog.saleSlots[bannerSaleChartSlotIndex].chartWeeks[saleChartBarIndex - 1] > 0) {
                                        int saleChartPrevRankMarkerY = 31 - GameSimulation.gameCatalog.saleSlots[bannerSaleChartSlotIndex].chartWeeks[saleChartBarIndex - 1];
                                        canvas.setDrawColor(IkarCanvas.rgbColor(5, 255, 5));
                                        canvas.drawLine((((221 - (saleChartBarIndex * 9)) + 2) - 1) + 1 + 1, (((projectBannerPanelDrawY + 30) - saleChartRankMarkerY) - 1) + 1, (((221 - (saleChartBarIndex * 9)) + 2) - 1) + 1 + 9 + 1, (((projectBannerPanelDrawY + 30) - saleChartPrevRankMarkerY) - 1) + 1);
                                    }
                                }
                                for (int saleChartRankDotIndex = 0; saleChartRankDotIndex < 12; saleChartRankDotIndex++) {
                                    int saleChartRankDotY = 31 - GameSimulation.gameCatalog.saleSlots[bannerSaleChartSlotIndex].chartWeeks[saleChartRankDotIndex];
                                    if (GameSimulation.gameCatalog.saleSlots[bannerSaleChartSlotIndex].chartWeeks[saleChartRankDotIndex] > 0) {
                                        canvas.setDrawColor(IkarCanvas.rgbColor(40, 185, 40));
                                        GameUiDrawUtil.fillUiRect(canvas, ((221 - (saleChartRankDotIndex * 9)) + 2) - 1, ((projectBannerPanelDrawY + 30) - saleChartRankDotY) - 1, 4, 3);
                                        canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
                                        GameUiDrawUtil.fillUiRect(canvas, (((221 - (saleChartRankDotIndex * 9)) + 2) - 1) + 1, (((projectBannerPanelDrawY + 30) - saleChartRankDotY) - 1) + 1, 2, 1);
                                    }
                                }
                                if (GameSimulation.gameCatalog.games[bannerSaleGameIndex].releaseStatus <= 2) {
                                    canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                                    if (GameSimulation.gameCatalog.saleSlots[bannerSaleChartSlotIndex].chartWeeks[1] == 0 || (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.RELEASE_HYPE_FLAG.index] == 0 && GameSimulation.clock.weekIndex - GameSimulation.gameCatalog.games[bannerSaleGameIndex].releaseWeek <= 1)) {
                                        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.CHART_RANK_PLACEHOLDER), 122, projectBannerPanelDrawY + 12);
                                        projectBannerAnimPageIndex = projectBannerEntryIndex;
                                    } else if (GameSimulation.gameCatalog.saleSlots[bannerSaleChartSlotIndex].chartWeeks[1] > 30) {
                                        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.CHART_RANK_NONE), 122, projectBannerPanelDrawY + 12);
                                        projectBannerAnimPageIndex = projectBannerEntryIndex;
                                    } else {
                                        GameUiDrawUtil.drawUiText(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.CHART_RANK_NUMBER), String.valueOf(GameSimulation.gameCatalog.saleSlots[bannerSaleChartSlotIndex].chartWeeks[1])), 122, projectBannerPanelDrawY + 12);
                                        projectBannerAnimPageIndex = projectBannerEntryIndex;
                                    }
                                } else {
                                    canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.BANNER_SALES_ENDED), 122, projectBannerPanelDrawY + 12);
                                }
                            }
                            projectBannerAnimPageIndex = projectBannerEntryIndex;
                        } else {
                            if (GameSimulation.projectBanner.pages[projectBannerEntryIndex].entryKind == 3) {
                                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 6, projectBannerPanelDrawY - 1, 98, 69, 14, 14);
                                GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.CUMULATIVE_UNITS), sim.formatNumberWithCommas(GameSimulation.devProject.slots[GameSimulation.devProject.slotByReleaseIndex[GameSimulation.sequelSales.slotLookupGenreId]].cumulativeSales)), 110, projectBannerPanelDrawY + 12 + 17, 1);
                                GameUiDrawUtil.drawUiText(canvas, GameSimulation.devProject.slots[GameSimulation.devProject.slotByReleaseIndex[GameSimulation.sequelSales.slotLookupGenreId]].title, 26, projectBannerPanelDrawY + 12);
                                canvas.setDrawColor(IkarCanvas.rgbColor(191, 203, 218));
                                GameUiDrawUtil.fillUiRect(canvas, 116, projectBannerPanelDrawY, 1, 31);
                                int sequelChartPeakUnits = 0;
                                for (int sequelChartWeekScanIndex = 0; sequelChartWeekScanIndex < 12; sequelChartWeekScanIndex++) {
                                    if (sequelChartPeakUnits < GameSimulation.gameCatalog.saleSlots[GameSimulation.sequelSales.chartSlotIndex].weeklyUnits[sequelChartWeekScanIndex]) {
                                        sequelChartPeakUnits = GameSimulation.gameCatalog.saleSlots[GameSimulation.sequelSales.chartSlotIndex].weeklyUnits[sequelChartWeekScanIndex];
                                    }
                                }
                                int sequelChartScaleMaxUnits = sequelChartPeakUnits < 1000 ? 1000 : sequelChartPeakUnits < 5000 ? 5000 : sequelChartPeakUnits < 10000 ? 10000 : sequelChartPeakUnits < 50000 ? 50000 : sequelChartPeakUnits < 100000 ? 100000 : sequelChartPeakUnits < 300000 ? 300000 : sequelChartPeakUnits < 500000 ? 500000 : sequelChartPeakUnits < 750000 ? 750000 : sequelChartPeakUnits < 1000000 ? 1000000 : sequelChartPeakUnits;
                                for (int sequelChartBarIndex = 0; sequelChartBarIndex < 12; sequelChartBarIndex++) {
                                    int sequelChartBarHeightPx = (GameSimulation.gameCatalog.saleSlots[GameSimulation.sequelSales.chartSlotIndex].weeklyUnits[sequelChartBarIndex] * 31) / sequelChartScaleMaxUnits;
                                    if (GameSimulation.gameCatalog.saleSlots[GameSimulation.sequelSales.chartSlotIndex].weeklyUnits[sequelChartBarIndex] > 0 && sequelChartBarHeightPx == 0) {
                                        sequelChartBarHeightPx = 1;
                                    }
                                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 221 - (sequelChartBarIndex * 9), (projectBannerPanelDrawY + 31) - sequelChartBarHeightPx, 84, 183, 6, sequelChartBarHeightPx);
                                }
                            }
                            projectBannerAnimPageIndex = projectBannerEntryIndex;
                        }
                    }
                }
            }
            canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
    }

    private static void drawPortraitSpeechBubble(IkarCanvas canvas, int bubbleTextId, int portraitDrawX, int portraitDrawY, int staffSlotIndex) {
        SpeechBubblePreset preset = GameSimulation.speechBubbles.presets[bubbleTextId];
        int halfWidth = (preset.srcWidth + 24) / 2;
        int fullWidth = preset.srcWidth + 24;
        int anchorX = (portraitDrawX + 10) - halfWidth;
        int drawY = ((portraitDrawY - 1) - 21) - ((staffSlotIndex % 2) * 15);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, anchorX, drawY, 0, 195, halfWidth + 1, 18);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (anchorX + fullWidth) - halfWidth, drawY, 72 - halfWidth, 195, halfWidth, 18);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.speechBubbles.spriteSheet, anchorX + 12, drawY + 4, preset.srcX, preset.srcY, preset.srcWidth, 10);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (portraitDrawX + 10) - 2, drawY + 16, 95, 0, 5, 4);
    }

    private static void drawParadeSideSparkles(IkarCanvas canvas, int releaseParadeTick) {
        if (releaseParadeTick < 20) {
            return;
        }
        int sparkleSrcX = (((releaseParadeTick / 20) % 3) * 15) + 189;
        for (int sparkleDrawX : new int[] {15, 45, 176, 206, 236}) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, sparkleDrawX, 143, sparkleSrcX, 170, 15, 12);
        }
    }

    private static void drawDebugFpsHud(IkarCanvas canvas, GameSimulation sim) {
        if (!IkarBootConfig.showOfficeFpsHud || GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_OFFICE) {
            return;
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(51, 26, 89));
        GameUiDrawUtil.drawSmallUiTextAligned(
                canvas,
                sim.tickLoop.getMeasuredFps() + " FPS",
                120,
                17,
                -1);
    }
}
