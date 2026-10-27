package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarBitmap;
import kui.IkarCanvas;

/** Dev-progress screen renderer (SCREEN_DEV_SLOT_PICK = 21). */
final class DevSlotPickScreenDrawer {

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

    private DevSlotPickScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel, HardSpriteLoader hardSpriteLoader) {
        GameSimulation.devProject.activeSlot = GameSimulation.devProject.pickerSlotOrder[GameSimulation.menuNav.pickerIndex];
        int activeDevProjectSlot = GameSimulation.devProject.activeSlot;
        int boothSubScreenPhase = GameSimulation.booth.subScreenPhase;
        if (boothSubScreenPhase == 0 || boothSubScreenPhase == 2) {
            titleBar.draw(canvas, 218, 170, 11, GameSimulation.zzData.str(ZzDataStringId.DEV_SLOT_PICK_TITLE) + (GameSimulation.menuNav.pickerIndex + 1) + "/" + GameSimulation.devProject.pickerSlotCount);
        } else {
            titleBar.draw(canvas, 218, 170, 11, GameSimulation.zzData.str(ZzDataStringId.DEV_SLOT_CONSOLE_PICK_TITLE) + (GameSimulation.menuNav.pickerIndex + 1) + "/" + GameSimulation.devProject.pickerSlotCount);
        }
        panel.draw(canvas, 18, 85, 220, 195);
        GameDataArchive.createWidgetWithCell(canvas, 1, 30 - ((GameSimulation.clock.animTick / 2) % 3), 50, 4, 8, 16);
        GameDataArchive.createWidgetWithCell(canvas, 1, ((GameSimulation.clock.animTick / 2) % 3) + 206, 50, 4, 8, 18);
        IkarBitmap projectHardSprite = GameSimulation.sprites.hardSpriteTextures[GameSimulation.devProject.slots[activeDevProjectSlot].hardSpriteIndex];
        hardSpriteLoader.ensureLoaded(projectHardSprite, GameSimulation.devProject.slots[activeDevProjectSlot].hardSpriteIndex);
        GameUiDrawUtil.blitSprite(canvas, projectHardSprite, 32, 102, 0, 0, projectHardSprite.getLogicWidth(), projectHardSprite.getLogicHeight());
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.devProject.slots[activeDevProjectSlot].title, 120, 82, -1);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1123], 128, 106);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1124], 128, 122);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        if (GameSimulation.devProject.slots[activeDevProjectSlot].leadStaffRosterId == -1) {
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1119], 210, 106, 1);
        } else {
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.resolveCompanyDisplayName(GameSimulation.devProject.slots[activeDevProjectSlot].leadStaffRosterId), 210, 106, 1);
        }
        if (GameSimulation.devProject.slots[activeDevProjectSlot].cumulativeSales == -1) {
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1063], 210, 122, 1);
        } else {
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatSalesUnitsDisplay(GameSimulation.devProject.slots[activeDevProjectSlot].cumulativeSales / 10000), 210, 122, 1);
        }
        int releasedProjectSalesTotal = 0;
        for (int projectSlotScanIndex = 0; projectSlotScanIndex < GameSimulation.devProject.slotCountMax; projectSlotScanIndex++) {
            if (GameSimulation.devProject.slots[projectSlotScanIndex].slotState == 2) {
                releasedProjectSalesTotal += GameSimulation.devProject.slots[projectSlotScanIndex].cumulativeSales;
            }
        }
        if (boothSubScreenPhase == 0 || boothSubScreenPhase == 2) {
            canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
            GameUiDrawUtil.fillUiRect(canvas, 76, 197, 88, 14);
            if (UiStringTable.isJapaneseLocale() || GameSimulation.devProject.slots[activeDevProjectSlot].sequelFlag != 0) {
                GameUiDrawUtil.fillUiRect(canvas, 70, 197, 100, 14);
            } else {
                GameUiDrawUtil.fillUiRect(canvas, 60, 197, 120, 14);
            }
            if (GameSimulation.devProject.slots[activeDevProjectSlot].sequelFlag == 0) {
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2065], 120, 210, -1);
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatCostManDisplay(GameSimulation.devProject.slots[activeDevProjectSlot].baseCost), 120, 186, 1);
                } else {
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatCostManDisplay(GameSimulation.devProject.slots[activeDevProjectSlot].baseCost), 120, 192, 1);
                }
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1125], 30, 186);
                } else {
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1125], 30, 180);
                }
            } else {
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1093], 120, 210, -1);
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatCostManDisplay(GameSimulation.devProject.slots[activeDevProjectSlot].devCostMan), 120, 186, 1);
                } else {
                    GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatCostManDisplay(GameSimulation.devProject.slots[activeDevProjectSlot].devCostMan), 120, 192, 1);
                }
                canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                if (UiStringTable.isJapaneseLocale()) {
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1090], 30, 186);
                } else {
                    GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1090], 30, 180);
                }
                canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1128], 128, 186);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1129], String.valueOf(GameSimulation.devProject.slots[activeDevProjectSlot].genreLevel)), 210, 186, 1);
            }
            GameDataArchive.createWidget(canvas, 2, 76, 197, 88, 14);
        } else {
            if (GameSimulation.devProject.slots[activeDevProjectSlot].sequelFlag == 0) {
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1126], 45, 186);
            } else {
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 255));
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1127], 45, 186);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1128], 128, 186);
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1129], String.valueOf(GameSimulation.devProject.slots[activeDevProjectSlot].genreLevel)), 210, 186, 1);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1130], 128, 138);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1131], 128, 154);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, ((GameSimulation.devProject.slots[activeDevProjectSlot].cumulativeSales * 100) / releasedProjectSalesTotal) + "%", 210, 138, 1);
        String projectStartDateSpec = ((GameSimulation.devProject.slots[activeDevProjectSlot].startWeek / 48) + 1) + "\t" + (((GameSimulation.devProject.slots[activeDevProjectSlot].startWeek / 4) - ((GameSimulation.devProject.slots[activeDevProjectSlot].startWeek / 48) * 12)) + 1) + "\t" + ((GameSimulation.devProject.slots[activeDevProjectSlot].startWeek % 4) + 1);
        GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1053], projectStartDateSpec), 210, 170, 1);
    }
}
