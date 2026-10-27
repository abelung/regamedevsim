package game;

import gameui.GameDataArchive;
import uilayer.WidgetHitStyle;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarBitmap;
import kui.IkarCanvas;

/** Dev-progress screen renderer (SCREEN_STAFF_MENU = 19). */
final class StaffMenuScreenDrawer {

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

    private StaffMenuScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel, StaffPortraitDraw staffPortrait) {
        int boothSubScreenPhase = GameSimulation.booth.subScreenPhase;
        if (boothSubScreenPhase <= 1 || boothSubScreenPhase == 8) {
            GameSimulation.office.selectedStaffRosterId = GameSimulation.office.officeDeskAssignments[GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.pickerIndex]].staffRosterId;
        } else {
            GameSimulation.office.selectedStaffRosterId = GameSimulation.trainingStaffRoster.rosterIds[GameSimulation.menuNav.pickerIndex];
        }
        int selectedStaffRosterId = GameSimulation.office.selectedStaffRosterId;
        drawTitleBar(canvas, titleBar, boothSubScreenPhase);
        GameDataArchive.createWidgetWithStyle(canvas, 12, 219, 86, 3, 107, 1048576, WidgetHitStyle.withCustomStyleParams(new int[]{2, 1}));
        panel.draw(canvas, 17, 85, 219, 195);
        GameDataArchive.createWidgetWithCell(canvas, 1, 30 - ((GameSimulation.clock.animTick / 2) % 3), 49, 4, 8, 16);
        GameDataArchive.createWidgetWithCell(canvas, 1, ((GameSimulation.clock.animTick / 2) % 3) + 206, 49, 4, 8, 18);
        if (GameSimulation.menuNav.scrollOffset == 0) {
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.office.staffMembers[selectedStaffRosterId].defaultName, 70, 82, -1);
            if (boothSubScreenPhase < 5 || boothSubScreenPhase > 7) {
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatPointsMan(GameSimulation.office.staffMembers[selectedStaffRosterId].jobTitleIndex), 216, 82, 1);
                } else {
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatPointsMan(GameSimulation.office.staffMembers[selectedStaffRosterId].jobTitleIndex), 224, 82, 1);
                }
                canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1088], 136, 82);
                } else {
                    GameUiDrawUtil.drawSmallUiText(canvas, GameSimulation.zzData.strings[1088], 142, 82);
                }
            } else {
                if (GameSimulation.office.staffMembers[selectedStaffRosterId].hireRoleCategory == 0) {
                    canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1986], 120, 210, -1);
                } else {
                    canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.office.staffMembers[GameSimulation.office.staffMembers[selectedStaffRosterId].jobTitleIndex].outsourceJobDesc, 120, 210, -1);
                }
                canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1098], 32, 186);
                } else {
                    GameUiDrawUtil.drawSmallUiText(canvas, GameSimulation.zzData.strings[1098], 32, 178);
                }
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                if (GameSimulation.office.staffMembers[selectedStaffRosterId].promotionCostMan != 0) {
                    if (GameSimulation.office.staffMembers[selectedStaffRosterId].promotionCostMan > GameSimulation.economy.moneyYenMan) {
                        canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                    }
                    if (UiStringTable.isJapaneseLocale()) {
                        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatCostManDisplay(GameSimulation.office.staffMembers[selectedStaffRosterId].promotionCostMan), 104, 186, 1);
                    } else {
                        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatCostManDisplay(GameSimulation.office.staffMembers[selectedStaffRosterId].promotionCostMan), 104, 190, 1);
                    }
                } else if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1113], 104, 186, 1);
                } else {
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1113], 104, 190, 1);
                }
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(241, 248, 240));
            GameUiDrawUtil.fillUiRect(canvas, 122, 98, 88, 64);
            int statIconIndex = 0;
            while (true) {
                int statIconSlot = statIconIndex;
                if (statIconSlot >= 4) {
                    break;
                }
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 124, (((statIconSlot + 1) * 16) + 98) - 14, (statIconSlot * 15) + 54, 95, 14, 14);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 141, ((((statIconSlot + 1) * 16) + 98) - 14) + 3, 168, (statIconSlot * 10) + 50, 46, 10);
                statIconIndex = statIconSlot + 1;
            }
            if (boothSubScreenPhase < 5 || boothSubScreenPhase > 7 || GameSimulation.office.staffMembers[selectedStaffRosterId].hireRoleCategory == 0) {
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 245, 255));
                GameUiDrawUtil.fillUiRect(canvas, 26, 98, 92, 15);
                canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.jobDefinitions[GameSimulation.office.staffMembers[selectedStaffRosterId].jobId].title, 28, 112);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 92, 102, 73, 84, 13, 10);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 106, 101, GameSimulation.office.staffMembers[selectedStaffRosterId].jobLevelByJobId[GameSimulation.office.staffMembers[selectedStaffRosterId].jobId] * 10, 139 - ((GameSimulation.office.staffMembers[selectedStaffRosterId].jobLevelByJobId[GameSimulation.office.staffMembers[selectedStaffRosterId].jobId] / 5) * 11), 10, 11);
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 245, 255));
                GameUiDrawUtil.fillUiRect(canvas, 26, 156, 92, 6);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 27, 157, 0, 109, 24, 5);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 52, 157, 0, 115, ((GameSimulation.office.staffMembers[selectedStaffRosterId].staminaMax / 10) * 2) + 1, 5);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((GameSimulation.office.staffMembers[selectedStaffRosterId].staminaMax / 10) * 2) + 52, 157, 65, 115, 1, 5);
                if (boothSubScreenPhase == 2) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 52, 157, 0, 120, ((GameSimulation.office.staffMembers[selectedStaffRosterId].staminaMax / 10) * 2) + 1, 5);
                } else {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 52, 157, 0, 120, ((GameSimulation.office.officeEntities[GameSimulation.office.staffMembers[selectedStaffRosterId].officeEntityIndex].staminaCurrent / 10) * 2) + 1, 5);
                }
            } else {
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 245, 255));
                GameUiDrawUtil.fillUiRect(canvas, 26, 98, 92, 15);
                canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.office.staffMembers[GameSimulation.office.staffMembers[selectedStaffRosterId].jobTitleIndex].outsourceJobName, 70, 112, -1);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            for (int statCategoryIndex = 0; statCategoryIndex < 4; statCategoryIndex++) {
                GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.getStaffStatPoints(selectedStaffRosterId, statCategoryIndex)), 208, ((statCategoryIndex + 1) * 16) + 98, 1);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 245, 255));
            GameUiDrawUtil.fillUiRect(canvas, 26, 114, 92, 41);
            staffPortrait.draw(canvas, 74, 122, GameSimulation.office.staffMembers[selectedStaffRosterId].bodySpriteId, GameSimulation.office.staffMembers[selectedStaffRosterId].faceSpriteId, ((GameSimulation.clock.animTick / 3) % 2) + 8);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.main00SpriteSheet, 54, 122, (GameSimulation.office.staffMembers[selectedStaffRosterId].jobId % 4) * 42, (GameSimulation.office.staffMembers[selectedStaffRosterId].jobId / 4) * 30, 42, 30);
            if (boothSubScreenPhase == 0) {
                if (GameSimulation.office.staffMembers[selectedStaffRosterId].jobLevelByJobId[GameSimulation.office.staffMembers[selectedStaffRosterId].jobId] <= 4) {
                    canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
                    GameUiDrawUtil.fillUiRect(canvas, 88, 197, 64, 14);
                    canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1541], 120, 210, -1);
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 145 - ((GameSimulation.clock.animTick / 2) % 3), 200, 66, 0, 16, 10);
                    GameDataArchive.createWidget(canvas, 2, 94, 197, 52, 14);
                } else {
                    canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1984], 120, 186, -1);
                }
                if (GameSimulation.office.staffMembers[selectedStaffRosterId].jobLevelByJobId[GameSimulation.office.staffMembers[selectedStaffRosterId].jobId] <= 4) {
                    canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                    if (UiStringTable.isJapaneseLocale()) {
                        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1985], 120, 186, -1);
                    } else {
                        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1985], 46, 186, 0);
                    }
                    if (GameSimulation.catalog.jobDefinitions[GameSimulation.office.staffMembers[selectedStaffRosterId].jobId].trainingCostByLevel[GameSimulation.office.staffMembers[selectedStaffRosterId].jobLevelByJobId[GameSimulation.office.staffMembers[selectedStaffRosterId].jobId]] <= GameSimulation.economy.totalDevPoints) {
                        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                    } else {
                        canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                    }
                    if (UiStringTable.isJapaneseLocale()) {
                        GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.catalog.jobDefinitions[GameSimulation.office.staffMembers[selectedStaffRosterId].jobId].trainingCostByLevel[GameSimulation.office.staffMembers[selectedStaffRosterId].jobLevelByJobId[GameSimulation.office.staffMembers[selectedStaffRosterId].jobId]]), 159, 186, 1);
                    } else {
                        GameUiDrawUtil.drawUiTextAligned(canvas, String.valueOf(GameSimulation.catalog.jobDefinitions[GameSimulation.office.staffMembers[selectedStaffRosterId].jobId].trainingCostByLevel[GameSimulation.office.staffMembers[selectedStaffRosterId].jobLevelByJobId[GameSimulation.office.staffMembers[selectedStaffRosterId].jobId]]), 44, 186, 1);
                    }
                }
            } else if (boothSubScreenPhase == 1) {
                canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[(selectedStaffRosterId % 6) + 1390], 120, 186, -1);
                canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
                GameUiDrawUtil.fillUiRect(canvas, 88, 197, 64, 14);
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1543], 120, 210, -1);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 145 - ((GameSimulation.clock.animTick / 2) % 3), 200, 66, 0, 16, 10);
                GameDataArchive.createWidget(canvas, 2, 94, 197, 52, 14);
            } else if (boothSubScreenPhase == 2) {
                canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.office.staffMembers[selectedStaffRosterId].bioLine, 120, 210, -1);
                int hireButtonY = 174;
                canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
                GameUiDrawUtil.fillUiRect(canvas, 130, hireButtonY, 76, 14);
                canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1114], 32, 186);
                } else {
                    GameUiDrawUtil.drawSmallUiText(canvas, GameSimulation.zzData.strings[1114], 32, 178);
                }
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatPointsMan(GameSimulation.office.staffMembers[selectedStaffRosterId].hireFeeMan), 98, 186, -1);
                } else {
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatPointsMan(GameSimulation.office.staffMembers[selectedStaffRosterId].hireFeeMan), 116, 190, 1);
                }
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1542], 142, 186);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 200, 176, 66, 0, 16, 10);
                GameDataArchive.createWidget(canvas, 2, 130, hireButtonY, 76, 14);
            } else if (boothSubScreenPhase == 3) {
                ItemCatalogEntry selectedCatalogItem = GameSimulation.catalog.itemCatalogEntries[GameSimulation.catalog.selectedItemCatalogIndex];
                canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                if (selectedCatalogItem.typeId <= 5) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1982], 120, 186, -1);
                } else {
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1983], 120, 186, -1);
                }
                canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
                GameUiDrawUtil.fillUiRect(canvas, 94, 197, 52, 14);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1115], 120, 210, -1);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 145 - ((GameSimulation.clock.animTick / 2) % 3), 200, 66, 0, 16, 10);
                GameDataArchive.createWidget(canvas, 2, 94, 197, 52, 14);
            } else if (boothSubScreenPhase == 4) {
                if (GameSimulation.office.officeEntities[GameSimulation.office.staffMembers[selectedStaffRosterId].officeEntityIndex].staminaCurrent <= 20) {
                    canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2071], 120, 186, -1);
                } else {
                    canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2070], 120, 186, -1);
                }
                canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
                GameUiDrawUtil.fillUiRect(canvas, 88, 197, 64, 14);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1540], 120, 210, -1);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 145 - ((GameSimulation.clock.animTick / 2) % 3), 200, 66, 0, 16, 10);
                GameDataArchive.createWidget(canvas, 2, 94, 197, 52, 14);
            } else if (boothSubScreenPhase >= 5 && boothSubScreenPhase <= 7) {
                canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
                GameUiDrawUtil.fillUiRect(canvas, 130, (((GameSimulation.menuNav.listRowIndex + 6) * 16) + 90) - 12, 76, 14);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1116], 142, 186);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 200, 176, 66, 0, 16, 10);
                GameDataArchive.createWidget(canvas, 2, 130, (((GameSimulation.menuNav.listRowIndex + 6) * 16) + 90) - 12, 76, 14);
            } else if (boothSubScreenPhase == 8) {
                canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2069], 120, 186, -1);
            }
        } else if (GameSimulation.menuNav.scrollOffset == 1) {
            canvas.setClipFromViewportAndDraw(0.0f, 66.0f, 240.0f, 18.0f);
            staffPortrait.draw(canvas, 34, 66, GameSimulation.office.staffMembers[selectedStaffRosterId].bodySpriteId, GameSimulation.office.staffMembers[selectedStaffRosterId].faceSpriteId, 4);
            canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            if (UiStringTable.isJapaneseLocale()) {
                GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1117], GameSimulation.office.staffMembers[selectedStaffRosterId].defaultName), 120, 82, -1);
            } else {
                GameUiDrawUtil.drawSmallUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1117], GameSimulation.office.staffMembers[selectedStaffRosterId].defaultName), 54, 82, 0);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            int jobTypeIndex = 0;
            while (true) {
                int jobTypeSlot = jobTypeIndex;
                if (jobTypeSlot >= GameSimulation.catalog.jobTypeCount) {
                    break;
                }
                if (GameSimulation.office.staffMembers[selectedStaffRosterId].jobId == jobTypeSlot) {
                    canvas.setDrawColor(IkarCanvas.rgbColor(168, 255, 168));
                    GameUiDrawUtil.fillUiRect(canvas, ((((jobTypeSlot % 2) * 96) + 26) - 2) - 1, (((((((jobTypeSlot / 2) + 1) * 23) + 90) + 0) - 12) - 2) - 1, 94, 18);
                }
                if (GameSimulation.office.staffMembers[selectedStaffRosterId].jobLevelByJobId[jobTypeSlot] != 0) {
                    canvas.setDrawColor(IkarCanvas.rgbColor(255, 245, 255));
                    GameUiDrawUtil.fillUiRect(canvas, (((jobTypeSlot % 2) * 96) + 26) - 2, ((((((jobTypeSlot / 2) + 1) * 23) + 90) + 0) - 12) - 2, 92, 16);
                    canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.jobDefinitions[jobTypeSlot].title, ((jobTypeSlot % 2) * 96) + 26, (((jobTypeSlot / 2) + 1) * 23) + 90 + 0);
                } else if (GameSimulation.catalog.jobDefinitions[jobTypeSlot].unlockOfficeTier <= 3) {
                    canvas.setDrawColor(IkarCanvas.rgbColor(255, 245, 255));
                    GameUiDrawUtil.fillUiRect(canvas, (((jobTypeSlot % 2) * 96) + 26) - 2, ((((((jobTypeSlot / 2) + 1) * 23) + 90) + 0) - 12) - 2, 92, 16);
                    canvas.setDrawColor(IkarCanvas.rgbColor(200, 200, 200));
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.jobDefinitions[jobTypeSlot].title, ((jobTypeSlot % 2) * 96) + 26, (((jobTypeSlot / 2) + 1) * 23) + 90 + 0);
                }
                if (GameSimulation.office.staffMembers[selectedStaffRosterId].jobLevelByJobId[jobTypeSlot] > 0) {
                    canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((((jobTypeSlot % 2) * 96) + 104) - 16) + 2, ((((((jobTypeSlot / 2) + 1) * 23) + 90) + 0) - 12) + 2, 73, 84, 13, 10);
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((((jobTypeSlot % 2) * 96) + 104) + 2) - 2, ((((((jobTypeSlot / 2) + 1) * 23) + 90) + 0) - 12) + 1, GameSimulation.office.staffMembers[selectedStaffRosterId].jobLevelByJobId[jobTypeSlot] * 10, 139 - ((GameSimulation.office.staffMembers[selectedStaffRosterId].jobLevelByJobId[jobTypeSlot] / 5) * 11), 10, 11);
                }
                jobTypeIndex = jobTypeSlot + 1;
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2068], 120, 210, -1);
        }
        if (boothSubScreenPhase >= 5 && boothSubScreenPhase <= 7) {
            if (GameSimulation.booth.staffAssignGrid[1][boothSubScreenPhase - 5] == selectedStaffRosterId) {
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
                GameUiDrawUtil.fillUiRect(canvas, 150, 69, 32, 14);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 255));
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1118], 154, 82);
            }
            if (GameSimulation.office.staffMembers[selectedStaffRosterId].hireRoleCategory == 0) {
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
                GameUiDrawUtil.fillUiRect(canvas, 186, 69, 32, 14);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 255));
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1119], 190, 82);
            } else {
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                GameUiDrawUtil.fillUiRect(canvas, 186, 69, 32, 14);
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1120], 190, 82);
            }
        }
    }

    private static void drawTitleBar(IkarCanvas canvas, TitleBarDraw titleBar, int boothSubScreenPhase) {
        int titleStringIndex = 1880 + boothSubScreenPhase;
        int listCount = (boothSubScreenPhase <= StaffMenuPhase.FIRE_STAFF.id
                || boothSubScreenPhase == StaffMenuPhase.ENGINE_CONTRACT_PICK.id)
                ? GameSimulation.menuNav.listItemCount
                : GameSimulation.trainingStaffRoster.listCount;
        titleBar.draw(
                canvas,
                220,
                170,
                11,
                GameSimulation.zzData.strings[titleStringIndex]
                        + (GameSimulation.menuNav.pickerIndex + 1)
                        + "/"
                        + listCount);
    }
}
