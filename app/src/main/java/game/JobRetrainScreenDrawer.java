package game;

import gameui.GameDataArchive;
import uilayer.WidgetHitStyle;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarBitmap;
import kui.IkarCanvas;

/** Dev-progress screen renderer (SCREEN_JOB_RETRAIN = 26). */
final class JobRetrainScreenDrawer {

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

    private JobRetrainScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel, StaffPortraitDraw staffPortrait) {
        int selectedStaffRosterId = GameSimulation.office.selectedStaffRosterId;
        titleBar.draw(canvas, 220, 170, 11, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1140], GameSimulation.office.staffMembers[selectedStaffRosterId].defaultName));
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        int staffJobId = GameSimulation.office.staffMembers[selectedStaffRosterId].jobId;
        String staffJobTitleLevelSpec = GameSimulation.catalog.jobDefinitions[staffJobId].title + "\t" + GameSimulation.office.staffMembers[selectedStaffRosterId].jobLevelByJobId[staffJobId];
        GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1141], staffJobTitleLevelSpec), 120, 82, -1);
        panel.draw(canvas, 132, 101, 222, 178);
        for (int statIconIndex = 0; statIconIndex < 4; statIconIndex++) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 142, (((statIconIndex + 1) * 16) + 106) - 14, (statIconIndex * 15) + 54, 95, 14, 14);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        int selectedJobPickerIndex = GameSimulation.menuNav.scrollOffset + GameSimulation.menuNav.listRowIndex;
        int candidateJobId = selectedJobPickerIndex < GameSimulation.menuNav.retrainJobCount ? GameSimulation.devProject.assignJobIdOrder[selectedJobPickerIndex] : -1;
        for (int statCategoryIndex = 0; statCategoryIndex < 4; statCategoryIndex++) {
            int statRowY = ((statCategoryIndex + 1) * 16) + 106;
            GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.getStaffStatPoints(selectedStaffRosterId, statCategoryIndex)), 183, statRowY, 1);
            if (candidateJobId >= 0) {
                int currentStaffStat = GameSimulation.getStaffStatPoints(selectedStaffRosterId, statCategoryIndex);
                int candidateJobStat = GameSimulation.calcStaffStatPointsSimple(selectedStaffRosterId, statCategoryIndex, candidateJobId);
                GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(candidateJobStat), 212, statRowY, 1);
                if (currentStaffStat < candidateJobStat) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 186, statRowY - 11, 147, 0, 9, 11);
                } else if (currentStaffStat > candidateJobStat) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 186, statRowY - 11, 156, 0, 9, 11);
                } else {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 186, statRowY - 11, 165, 0, 9, 11);
                }
            }
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        int careerArrowOffsetX;
        if (UiStringTable.isJapaneseLocale()) {
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1143], 154, 100);
            careerArrowOffsetX = 0;
        } else {
            GameUiDrawUtil.drawSmallUiTextAligned(canvas, GameSimulation.zzData.strings[1143], 178, 100, -1);
            careerArrowOffsetX = 3;
        }
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1144], 27, 100);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 95, 89, 73, 84, 13, 10);
        panel.draw(canvas, 17, 101, 123, 211);
        GameDataArchive.createWidgetWithStyle(canvas, 12, 123, 102, 3, 107, 1048576, WidgetHitStyle.withCustomStyleParams(new int[]{GameSimulation.menuNav.retrainJobCount, 6}));
        canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
        GameUiDrawUtil.fillUiRect(canvas, 27, ((GameSimulation.menuNav.listRowIndex * 16) + 122) - 13, 90, 14);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((GameSimulation.clock.animTick / 3) % 2) + 109 + careerArrowOffsetX, (((GameSimulation.menuNav.listRowIndex * 16) + 122) - 13) + 2, 66, 0, 16, 10);
        for (int jobPickerRowIndex = 0; jobPickerRowIndex < 6; jobPickerRowIndex++) {
            int jobPickerListIndex = GameSimulation.menuNav.scrollOffset + jobPickerRowIndex;
            if (jobPickerListIndex < GameSimulation.menuNav.retrainJobCount) {
                int retrainJobId = GameSimulation.devProject.assignJobIdOrder[jobPickerListIndex];
                canvas.setDrawColor(IkarCanvas.rgbColor(70, 50, 90));
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.jobDefinitions[retrainJobId].title, 27, (jobPickerRowIndex * 16) + 122);
                int retrainJobLevel = GameSimulation.office.staffMembers[selectedStaffRosterId].jobLevelByJobId[retrainJobId];
                if (retrainJobLevel > 0) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 96, (((jobPickerRowIndex * 16) + 122) - 12) + 1, retrainJobLevel * 10, 139 - ((retrainJobLevel / 5) * 11), 10, 11);
                } else {
                    canvas.setDrawColor(IkarCanvas.rgbColor(255, 55, 55));
                    if (UiStringTable.isJapaneseLocale()) {
                        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1107], 95, (jobPickerRowIndex * 16) + 122);
                    } else {
                        GameUiDrawUtil.drawSmallUiTextAligned(canvas, GameSimulation.zzData.strings[1107], 103, ((jobPickerRowIndex * 16) + 122) - 1, -1);
                    }
                }
            }
            GameDataArchive.createWidgetWithStyle(canvas, 9, 27, ((jobPickerRowIndex * 16) + 122) - 13, 90, 14, 917504 | jobPickerRowIndex, jobPickerListIndex < GameSimulation.menuNav.retrainJobCount ? WidgetHitStyle.withStyleFlags(16).withHitRectInsets(27, 0, 3, 2) : null);
        }
        staffPortrait.draw(canvas, 202, 180, GameSimulation.office.staffMembers[selectedStaffRosterId].bodySpriteId, GameSimulation.office.staffMembers[selectedStaffRosterId].faceSpriteId, ((GameSimulation.clock.animTick / 3) % 2) + 8);
        int retrainSpeechBubbleIndex = 26;
        SpeechBubblePreset retrainSpeechBubblePreset = GameSimulation.speechBubbles.presets[retrainSpeechBubbleIndex];
        int retrainSpeechBubbleHalfWidth = (retrainSpeechBubblePreset.srcWidth + 24) / 2;
        int retrainSpeechBubbleFullWidth = retrainSpeechBubblePreset.srcWidth + 24;
        int retrainSpeechBubbleAnchorX = 168 - retrainSpeechBubbleHalfWidth;
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, retrainSpeechBubbleAnchorX, 182, 0, 195, retrainSpeechBubbleHalfWidth + 1, 18);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (retrainSpeechBubbleAnchorX + retrainSpeechBubbleFullWidth) - retrainSpeechBubbleHalfWidth, 182, 72 - retrainSpeechBubbleHalfWidth, 195, retrainSpeechBubbleHalfWidth, 18);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.speechBubbles.spriteSheet, retrainSpeechBubbleAnchorX + 12, 186, retrainSpeechBubblePreset.srcX, retrainSpeechBubblePreset.srcY, retrainSpeechBubblePreset.srcWidth, 10);
    }
}
