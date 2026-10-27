package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import kui.IkarCanvas;

/** Dev-progress screen renderer (SCREEN_TRAINING_RESULT = 27). */
final class TrainingResultScreenDrawer {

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

    private TrainingResultScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel, StaffPortraitDraw staffPortrait, AudioPlayer audioPlayer) {
        int selectedStaffRosterId = GameSimulation.office.selectedStaffRosterId;
        StaffMember selectedStaff = GameSimulation.office.staffMembers[selectedStaffRosterId];
        int staffJobId = selectedStaff.jobId;
        CutsceneOverlayState overlay = GameSimulation.cutsceneOverlay;
        if (overlay.animTick > 0) {
            overlay.animTick++;
        }
        if (overlay.step > 0) {
            overlay.step++;
        }
        titleBar.draw(canvas, 220, 170, 11, GameSimulation.zzData.strings[1541]);
        panel.draw(canvas, 17, 85, 219, 195);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1069], selectedStaff.defaultName), 120, 82, -1);
        if (overlay.ready == 1) {
            overlay.step++;
            staffPortrait.draw(canvas, 64, 124, selectedStaff.bodySpriteId, selectedStaff.faceSpriteId, (((overlay.step / 20) % 2) * 2) + 17);
        } else {
            staffPortrait.draw(canvas, 64, 124, selectedStaff.bodySpriteId, selectedStaff.faceSpriteId, ((GameSimulation.clock.animTick / 6) % 2) + 8);
        }
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.main00SpriteSheet, 44, 124, (staffJobId % 4) * 42, (staffJobId / 4) * 30, 42, 30);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        int speechBubbleIndex = -1;
        if (overlay.animTick != 0) {
            speechBubbleIndex = drawStatReveal(canvas, selectedStaffRosterId, staffJobId, overlay, audioPlayer);
        }
        drawSalaryAndPromotion(canvas, selectedStaff, staffJobId, overlay);
        if (speechBubbleIndex >= 0) {
            drawSpeechBubbleAt(canvas, speechBubbleIndex, 62);
        }
    }

    private static int drawStatReveal(IkarCanvas canvas, int selectedStaffRosterId, int staffJobId,
            CutsceneOverlayState overlay, AudioPlayer audioPlayer) {
        int speechBubbleIndex = -1;
        int jobBadgeRevealHeight = (overlay.animTick - 1) * 2;
        if (jobBadgeRevealHeight > 12) {
            jobBadgeRevealHeight = 12;
        }
        if (overlay.ready == 1) {
            speechBubbleIndex = 21;
        } else {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 36, 112 - (jobBadgeRevealHeight / 2), 15, 161, 52, jobBadgeRevealHeight);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(241, 248, 240));
        GameUiDrawUtil.fillUiRect(canvas, 98, 98, 112, 64);
        for (int statIconIndex = 0; statIconIndex < 4; statIconIndex++) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 100, (((statIconIndex + 1) * 16) + 98) - 14, (statIconIndex * 15) + 54, 95, 14, 14);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 117, ((((statIconIndex + 1) * 16) + 98) - 14) + 3, 168, (statIconIndex * 10) + 50, 46, 10);
        }
        if (overlay.animTick == 2) {
            audioPlayer.play(1, 0);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        for (int trainingStatIndex = 0; trainingStatIndex < 4; trainingStatIndex++) {
            int statValueRowY = ((trainingStatIndex + 1) * 16) + 97;
            if (overlay.animTick > (trainingStatIndex * 20) + 30) {
                GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.calcStaffStatPoints(selectedStaffRosterId, trainingStatIndex, staffJobId, GameSimulation.trainingStaffRoster.lastStatDeltas[trainingStatIndex])), 184, statValueRowY, 1);
            } else {
                GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.getStaffStatPoints(selectedStaffRosterId, trainingStatIndex)), 184, statValueRowY, 1);
            }
        }
        for (int trainingStatIndex = 0; trainingStatIndex < 4; trainingStatIndex++) {
            if (overlay.animTick > (trainingStatIndex * 20) + 20) {
                drawStatDeltaReveal(canvas, trainingStatIndex, overlay, audioPlayer);
            }
        }
        if (overlay.animTick < 48) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.pcSpriteSheet, 60, 123, (((overlay.animTick / 4) % 4) * 24) + 0, 0, 24, 32);
        }
        return speechBubbleIndex;
    }

    private static void drawStatDeltaReveal(IkarCanvas canvas, int trainingStatIndex,
            CutsceneOverlayState overlay, AudioPlayer audioPlayer) {
        int trainingStatDelta = GameSimulation.trainingStaffRoster.lastStatDeltas[trainingStatIndex];
        String trainingStatDeltaText = String.valueOf(trainingStatDelta);
        if (trainingStatDelta < 0) {
            if (overlay.animTick == (trainingStatIndex * 20) + 20 + 1) {
                audioPlayer.play(1, 4);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
        } else if (trainingStatDelta > 0) {
            if (overlay.animTick == (trainingStatIndex * 20) + 20 + 1) {
                audioPlayer.play(1, 3);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 255));
            trainingStatDeltaText = "+" + trainingStatDelta;
        } else {
            if (overlay.animTick == (trainingStatIndex * 20) + 20 + 1) {
                audioPlayer.play(1, 4);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        }
        int statDeltaRevealOffsetY = ((overlay.animTick - ((trainingStatIndex * 20) + 20)) - 1) * 2;
        if (statDeltaRevealOffsetY > 12) {
            statDeltaRevealOffsetY = 12;
        }
        int statDeltaRowY = ((trainingStatIndex + 1) * 16) + 97;
        canvas.setClipFromViewportAndDraw(20.0f, (statDeltaRowY - 12) - 2, 200.0f, 15.0f);
        GameUiDrawUtil.drawUiText(canvas, trainingStatDeltaText, 190, statDeltaRevealOffsetY + (statDeltaRowY - 12));
        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
    }

    private static void drawSalaryAndPromotion(IkarCanvas canvas, StaffMember selectedStaff, int staffJobId,
            CutsceneOverlayState overlay) {
        if (overlay.animTick > 100) {
            int salaryRevealOffsetY = ((overlay.animTick - 100) - 1) * 2;
            if (salaryRevealOffsetY > 12) {
                salaryRevealOffsetY = 12;
            }
            if (overlay.animTick > 118) {
                canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
                GameUiDrawUtil.fillUiRect(canvas, 88, 197, 64, 14);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1916], 120, 210, -1);
                overlay.ready = 1;
                GameDataArchive.createWidget(canvas, 2, 0, 0, 240, 240);
            }
            canvas.setClipFromViewportAndDraw(20.0f, 172.0f, 200.0f, 15.0f);
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            String staffSalaryRangeSpec = GameSimulation.formatCostManDisplay((selectedStaff.jobTitleIndex * 100) / 100) + "\t" + GameSimulation.formatCostManDisplay((selectedStaff.jobTitleIndex * 120) / 100);
            GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1145], staffSalaryRangeSpec), 120, salaryRevealOffsetY + 174, -1);
            canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
        } else if (overlay.animTick > 1) {
            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
            String promotedJobTitleLevelSpec = GameSimulation.catalog.jobDefinitions[staffJobId].title + "\t" + (selectedStaff.jobLevelByJobId[staffJobId] + 1);
            GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1142], promotedJobTitleLevelSpec), 120, 186, -1);
        }
    }

    private static void drawSpeechBubbleAt(IkarCanvas canvas, int bubbleIndex, int centerX) {
        SpeechBubblePreset preset = GameSimulation.speechBubbles.presets[bubbleIndex];
        int halfWidth = (preset.srcWidth + 24) / 2;
        int fullWidth = preset.srcWidth + 24;
        int anchorX = centerX - halfWidth;
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, anchorX, 103, 0, 195, halfWidth + 1, 18);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (anchorX + fullWidth) - halfWidth, 103, 72 - halfWidth, 195, halfWidth, 18);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.speechBubbles.spriteSheet, anchorX + 12, 107, preset.srcX, preset.srcY, preset.srcWidth, 10);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, centerX - 2, 119, 95, 0, 5, 4);
    }
}
