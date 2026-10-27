package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarCanvas;
import uilayer.WidgetHitStyle;

/** Menu screen renderer (SCREEN_TRAINING_POINTS). */
final class TrainingPointsScreenDrawer {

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

    @FunctionalInterface
    interface AudioPlayer {
        void play(int trackGroup, int trackIndex);
    }

    private TrainingPointsScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel, StaffPortraitDraw staffPortrait, AudioPlayer audioPlayer) {
        TrainingPointsState training = GameSimulation.trainingPoints;
        CutsceneOverlayState overlay = GameSimulation.cutsceneOverlay;
        int subScreenPhase = GameSimulation.booth.subScreenPhase;
        int selectedStaffRosterId = GameSimulation.office.selectedStaffRosterId;
        StaffMember selectedStaff = GameSimulation.office.staffMembers[selectedStaffRosterId];
        OfficeSpriteState sprites = GameSimulation.sprites;
        int trainingSpeechBubbleIndex = -1;
        int trainingSpeechBubbleAnchorY = 118;
        int trainingSpeechBubbleAnchorX = 42;
        titleBar.draw(canvas, 220, 151, 1, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1069], selectedStaff.defaultName));
        panel.draw(canvas, 17, 85, 222, 172);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        if (subScreenPhase <= 2 || subScreenPhase == 4) {
            if (training.itemUseCutsceneActive != 0) {
                ItemCatalogEntry selectedCatalogItem = GameSimulation.catalog.itemCatalogEntries[GameSimulation.catalog.selectedItemCatalogIndex];
                String itemUseTrainingLabel = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1580], selectedCatalogItem.name);
                if (training.reviewStatCategoryIndex >= 0 && training.reviewStatCategoryIndex <= 3) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((120 - (GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(itemUseTrainingLabel) / 2)) - 22) + 6, 67, (training.reviewStatCategoryIndex * 18) + 132, 111, 18, 18);
                }
                GameUiDrawUtil.drawUiTextAligned(canvas, itemUseTrainingLabel, 126, 82, -1);
            } else if (training.reviewStatCategoryIndex >= 0 && training.reviewStatCategoryIndex <= 3) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((120 - (GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(training.reviewStatCategoryNames[training.reviewStatCategoryIndex] + GameSimulation.zzData.strings[1942]) / 2)) - 22) + 6, 67, (training.reviewStatCategoryIndex * 18) + 132, 111, 18, 18);
                GameUiDrawUtil.drawUiTextAligned(canvas, training.reviewStatCategoryNames[training.reviewStatCategoryIndex] + GameSimulation.zzData.strings[1942], 126, 82, -1);
            }
        } else if (subScreenPhase == 3) {
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[TrainingPointsFocus.fromId(GameSimulation.menuNav.pageIndex).id + 2050], 120, 82, -1);
            GameDataArchive.createWidget(canvas, 4, 0, 0, 240, 240);
        }
        int seatedStaffBodyOffsetY = calcSeatedStaffBodyOffsetY(sprites.officeSizeTier);
        if (overlay.animTick > 0) {
            SeatedBodyCropPreset seatedCrop = sprites.seatedBodyCropPresets[sprites.seatedBodyCropRow];
            GameUiDrawUtil.blitSprite(canvas, sprites.officeSpriteSheets[2], 42, 118 - seatedStaffBodyOffsetY, seatedCrop.widthFacing1, seatedCrop.srcY, seatedCrop.widthFacing0, seatedCrop.height);
        }
        drawChairAnim(canvas, training);
        if (subScreenPhase <= 2) {
            if (overlay.animTick > 0 && overlay.animTick <= 26) {
                trainingSpeechBubbleIndex = 22;
            }
            if (overlay.animTick > 0 && overlay.animTick <= 52) {
                if (overlay.animTick == 2) {
                    audioPlayer.play(1, 7);
                }
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 60, 91, (((overlay.animTick / 2) % 4) * 33) + 108, 175, 33, 65);
            }
        }
        if (overlay.animTick > 0) {
            WalkingBodyCropPreset walkingCrop = sprites.walkingBodyCropPresets[sprites.walkingBodyCropRow];
            GameUiDrawUtil.blitSprite(canvas, sprites.officeSpriteSheets[1], walkingCrop.offsetXFacing0 + 42, walkingCrop.offsetYFacing0 + 118, 0, walkingCrop.srcY, walkingCrop.bodyWidthFacing0, walkingCrop.bodyHeight);
            staffPortrait.draw(canvas, 66, 120, selectedStaff.bodySpriteId, selectedStaff.faceSpriteId, (((subScreenPhase > 2 || overlay.animTick > 52) && (subScreenPhase != 3 || training.trainingAnimTick <= 0)) ? 0 : (overlay.animTick / 2) % 2) + 25);
            GameUiDrawUtil.blitSprite(canvas, sprites.officeSpriteSheets[1], walkingCrop.faceOffsetX + walkingCrop.offsetXFacing0 + 42, walkingCrop.faceOffsetY + walkingCrop.offsetYFacing0 + 118, walkingCrop.faceSrcX(), walkingCrop.srcY, walkingCrop.faceWidth, walkingCrop.faceHeight);
        }
        if (subScreenPhase <= 1 && overlay.animTick == 0) {
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 245, 255));
            GameUiDrawUtil.fillUiRect(canvas, 26, 98, 92, 15);
            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1581], 28, 112);
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatPointsMan(training.trainingPointsAwarded), 116, 112, 1);
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 245, 255));
            GameUiDrawUtil.fillUiRect(canvas, 26, 156, 92, 6);
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 245, 255));
            GameUiDrawUtil.fillUiRect(canvas, 26, 114, 92, 41);
            staffPortrait.draw(canvas, 74, 122, selectedStaff.bodySpriteId, selectedStaff.faceSpriteId, ((GameSimulation.clock.animTick / 6) % 2) + 8);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.main00SpriteSheet, 54, 122, (selectedStaff.jobId % 4) * 42, (selectedStaff.jobId / 4) * 30, 42, 30);
        }
        if (subScreenPhase == 3) {
            canvas.setClipFromViewportAndDraw(0.0f, 87.0f, 240.0f, 83.0f);
            for (int trainingBubbleIndex = 0; trainingBubbleIndex < training.trainingBubbles.length; trainingBubbleIndex++) {
                if (training.trainingBubbles[trainingBubbleIndex].iconMode == 1) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 56, training.trainingBubbles[trainingBubbleIndex].posY + 116, (training.trainingBubbles[trainingBubbleIndex].statIcon * 18) + 132, 111, 18, 18);
                } else if (training.trainingBubbles[trainingBubbleIndex].iconMode == 2) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (training.trainingBubbles[trainingBubbleIndex].statIcon * 26) + 110, training.trainingBubbles[trainingBubbleIndex].posY + 116, (training.trainingBubbles[trainingBubbleIndex].statIcon * 18) + 132, 111, 18, 18);
                }
            }
            int[] trainingBubbleBounceOffsets = {0, 1, 2, 3, 3, 2, 1, 0};
            for (int trainingStatBubbleIndex = 0; trainingStatBubbleIndex < 4; trainingStatBubbleIndex++) {
                int trainingBubbleBounceOffsetY = 0;
                if (training.trainingBubbles[trainingStatBubbleIndex].animPhase > 0) {
                    trainingBubbleBounceOffsetY = trainingBubbleBounceOffsets[training.trainingBubbles[trainingStatBubbleIndex].animPhase - 1];
                    training.trainingBubbles[trainingStatBubbleIndex].animPhase++;
                    if (training.trainingBubbles[trainingStatBubbleIndex].animPhase == 4) {
                        training.trainingBubbles[trainingStatBubbleIndex].statValue++;
                    }
                    if (training.trainingBubbles[trainingStatBubbleIndex].animPhase > trainingBubbleBounceOffsets.length) {
                        training.trainingBubbles[trainingStatBubbleIndex].animPhase = 0;
                    }
                }
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (trainingStatBubbleIndex * 26) + 110, trainingBubbleBounceOffsetY + 124, (trainingStatBubbleIndex * 18) + 132, 111, 18, 18);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (trainingStatBubbleIndex * 26) + 119, 144, (training.trainingBubbles[trainingStatBubbleIndex].statValue % 10) * 10, 139, 10, 11);
                if (training.trainingBubbles[trainingStatBubbleIndex].statValue >= 10) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((trainingStatBubbleIndex * 26) + 119) - 9, 144, ((training.trainingBubbles[trainingStatBubbleIndex].statValue / 10) % 10) * 10, 139, 10, 11);
                }
            }
            canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            GameUiDrawUtil.drawUiTextAligned(canvas, training.trainingDialogText, 120, 189, -1);
            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
            if (overlay.ready == 1) {
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1582], 160, 116, -1);
            } else if (training.trainingDialogStep >= 2) {
                GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1583], String.valueOf(training.trainingDialogStep)), 160, 116, -1);
            }
        }
        if (subScreenPhase == 4) {
            int trainingComboCounter = training.trainingComboCounter;
            canvas.setClipFromViewportAndDraw(0.0f, 87.0f, 240.0f, 83.0f);
            int trainingResultDigitSheetRow = training.trainingActiveStatIndex == 4 ? 1 : 0;
            for (int trainingBubbleIndex = 0; trainingBubbleIndex < training.trainingBubbles.length; trainingBubbleIndex++) {
                if (training.trainingBubbles[trainingBubbleIndex].iconMode == 1) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 96, training.trainingBubbles[trainingBubbleIndex].posY + 116, (training.trainingBubbles[trainingBubbleIndex].statIcon * 18) + 132, 111, 18, 18);
                } else if (training.trainingBubbles[trainingBubbleIndex].iconMode == 2) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 150, training.trainingBubbles[trainingBubbleIndex].posY + 116, (training.trainingBubbles[trainingBubbleIndex].statIcon * 18) + 132, 111, 18, 18);
                }
            }
            int[] trainingBubbleBounceOffsets = {0, 1, 2, 3, 3, 2, 1, 0};
            int trainingBubbleBounceOffsetY = 0;
            int trainingActiveStatIndex = training.trainingActiveStatIndex;
            TrainingBubbleSlot trainingActiveBubble = training.trainingBubbles[trainingActiveStatIndex];
            if (trainingActiveBubble.animPhase > 0) {
                trainingBubbleBounceOffsetY = trainingBubbleBounceOffsets[trainingActiveBubble.animPhase - 1];
                trainingActiveBubble.animPhase++;
                if (trainingActiveBubble.animPhase == 4) {
                    trainingActiveBubble.statValue++;
                }
                if (trainingActiveBubble.animPhase > trainingBubbleBounceOffsets.length) {
                    trainingActiveBubble.animPhase = 0;
                }
            }
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 150, trainingBubbleBounceOffsetY + 124, (trainingActiveStatIndex * 18) + 132, 111, 18, 18);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 159, 144, (trainingActiveBubble.statValue % 10) * 10, (trainingResultDigitSheetRow * 11) + 139, 10, 11);
            if (trainingActiveBubble.statValue >= 10) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 150, 144, ((trainingActiveBubble.statValue / 10) % 10) * 10, (trainingResultDigitSheetRow * 11) + 139, 10, 11);
            }
            canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
            if (training.trainingResultRevealFlag == 1) {
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
            } else {
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            }
            if (overlay.ready == 1) {
                GameUiDrawUtil.drawUiTextAligned(canvas, training.trainingDialogText, 120, 189, -1);
            }
            trainingSpeechBubbleIndex = trainingComboCounter;
        }
        if (subScreenPhase == 0) {
            canvas.setDrawColor(IkarCanvas.rgbColor(241, 248, 240));
            GameUiDrawUtil.fillUiRect(canvas, 122, 98, 88, 64);
            for (int trainingStatIconRowIndex = 0; trainingStatIconRowIndex < 4; trainingStatIconRowIndex++) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 124, (((trainingStatIconRowIndex + 1) * 16) + 98) - 14, (trainingStatIconRowIndex * 15) + 54, 95, 14, 14);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 141, ((((trainingStatIconRowIndex + 1) * 16) + 98) - 14) + 3, 168, (trainingStatIconRowIndex * 10) + 50, 46, 10);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            for (int statCategoryIndex = 0; statCategoryIndex < 4; statCategoryIndex++) {
                GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.getStaffStatPoints(selectedStaffRosterId, statCategoryIndex)), 208, ((statCategoryIndex + 1) * 16) + 98, 1);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
            GameUiDrawUtil.fillUiRect(canvas, ((GameSimulation.menuNav.pickerIndex * 64) + 88) - 25, 177, 50, 14);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((GameSimulation.clock.animTick / 6) % 2) + (((GameSimulation.menuNav.pickerIndex * 60) + 108) - 1), 180, 66, 0, 16, 10);
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1917], 88, 190, -1);
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1918], 152, 190, -1);
            GameDataArchive.createWidgetWithCell(canvas, 3, 56, 163, 64, 32, 851968);
            GameDataArchive.createWidgetWithCell(canvas, 3, 120, 163, 64, 32, 851969);
            trainingSpeechBubbleAnchorY = 118;
            trainingSpeechBubbleAnchorX = 42;
        } else if (subScreenPhase == 1 && overlay.animTick == 0) {
            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[2048], 130, 160);
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1584], 130, 112);
            } else {
                GameUiDrawUtil.drawSmallUiText(canvas, GameSimulation.zzData.strings[2048], 114, 160);
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1584], 130, 112);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            if (training.trainingSuccessPercentDisplay <= 20) {
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
            } else if (training.trainingSuccessPercentDisplay >= 80) {
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 255));
            }
            GameUiDrawUtil.drawUiTextAligned(canvas, training.trainingSuccessPercentDisplay + "%", 208, 112, 1);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 145, 121, 132, 129, 18, 18);
            canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
            canvas.drawRectOutline(138.0f, 120.0f, 60.0f, 20.0f);
            trainingSpeechBubbleAnchorX = 166;
            trainingSpeechBubbleAnchorY = 136;
            GameDataArchive.createWidgetWithStyle(canvas, 23, 128 - ((GameSimulation.clock.animTick / 6) % 2), 126, 10, 13, 16, new WidgetHitStyle().withHitRectInsets(50, 15, 50, 25));
            GameDataArchive.createWidgetWithStyle(canvas, 23, ((GameSimulation.clock.animTick / 6) % 2) + 204, 126, 10, 13, 18, new WidgetHitStyle().withHitRectInsets(15, 50, 50, 25));
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            if ((training.trainingPointsBudget / 100) % 100 > 0) {
                GameUiDrawUtil.drawUiText(canvas, String.valueOf((training.trainingPointsBudget / 100) % 10), 166, 136);
            }
            if ((training.trainingPointsBudget / 10) % 100 > 0) {
                GameUiDrawUtil.drawUiText(canvas, String.valueOf((training.trainingPointsBudget / 10) % 10), 174, 136);
            }
            GameUiDrawUtil.drawUiText(canvas, String.valueOf((training.trainingPointsBudget / 1) % 10), 182, 136);
            canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
            GameUiDrawUtil.fillUiRect(canvas, 70, 177, 100, 14);
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2046], 120, 190, -1);
            GameDataArchive.createWidget(canvas, 2, 76, 177, 88, 14);
        } else {
            int trainingProgressBarFillPx = (overlay.animTick - 1) * 2;
            if (trainingProgressBarFillPx < 0) {
                trainingProgressBarFillPx = 0;
            }
            int trainingProgressBarWidthPx = trainingProgressBarFillPx > 100 ? 100 : trainingProgressBarFillPx;
            if (subScreenPhase <= 2) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 138, 114, 134, 148, 52, 8);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 139, 114, 135, 156, (trainingProgressBarWidthPx * 50) / 100, 8);
            }
            if (subScreenPhase <= 1) {
                if (overlay.animTick - 51 < 21) {
                    canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1587], 120, 190, -1);
                } else if (training.trainingResultOutcomeKind == 0) {
                    if (overlay.animTick - 51 == 21) {
                        audioPlayer.play(1, 6);
                        training.trainingChairAnimTick = 1;
                    }
                    canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1585], 164, 140, -1);
                } else {
                    if (overlay.animTick - 51 == 21) {
                        audioPlayer.play(1, 0);
                    }
                    canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 255));
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1586], 164, 140, -1);
                }
                if (overlay.animTick - 51 >= 31) {
                    if (training.trainingResultOutcomeKind == 1) {
                        trainingSpeechBubbleIndex = 21;
                    }
                    overlay.ready = 1;
                }
            } else if (subScreenPhase == 2) {
                if (overlay.animTick - 51 >= 21) {
                    canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 255));
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1588], 164, 144, -1);
                }
                if (overlay.animTick - 51 >= 31) {
                    overlay.ready = 1;
                }
            }
            if (overlay.ready == 1 && (GameSimulation.clock.animTick / 6) % 2 == 0) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 210, 190, 60, 0, 6, 3);
            }
            GameDataArchive.createWidget(canvas, 4, 0, 0, 240, 240);
            trainingSpeechBubbleAnchorY = 118;
            trainingSpeechBubbleAnchorX = 42;
        }
        if (trainingSpeechBubbleIndex >= 0) {
            drawSpeechBubble(canvas, trainingSpeechBubbleIndex, trainingSpeechBubbleAnchorX, trainingSpeechBubbleAnchorY);
        }
    }

    private static int calcSeatedStaffBodyOffsetY(int officeSizeTier) {
        if (officeSizeTier == 0) {
            return 7;
        }
        if (officeSizeTier <= 2) {
            return 9;
        }
        return 0;
    }

    private static void drawChairAnim(IkarCanvas canvas, TrainingPointsState training) {
        if (training.trainingChairAnimTick <= 0) {
            return;
        }
        int chairFrame = training.trainingChairAnimTick / 3;
        if (chairFrame <= 2) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 40, 96, chairFrame * 50, 0, 50, 50);
        }
        training.trainingChairAnimTick++;
    }

    private static void drawSpeechBubble(IkarCanvas canvas, int bubbleIndex, int anchorX, int anchorY) {
        SpeechBubblePreset preset = GameSimulation.speechBubbles.presets[bubbleIndex];
        int halfWidth = (preset.srcWidth + 24) / 2;
        int fullWidth = preset.srcWidth + 24;
        int drawY = (anchorY - 1) - 21;
        int drawX = ((anchorX + 24) + 10) - halfWidth;
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, drawX, drawY, 0, 195, halfWidth + 1, 18);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (drawX + fullWidth) - halfWidth, drawY, 72 - halfWidth, 195, halfWidth, 18);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.speechBubbles.spriteSheet, drawX + 12, drawY + 4, preset.srcX, preset.srcY, preset.srcWidth, 10);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((anchorX + 24) + 10) - 2, drawY + 16, 95, 0, 5, 4);
    }
}
