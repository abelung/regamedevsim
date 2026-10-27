package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarCanvas;

/** Menu screen renderer (SCREEN_ENGINE_CONTRACT_CONFIRM). */
final class EngineContractConfirmScreenDrawer {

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
    interface AnnouncementShow {
        void show(String text, int wrapColumnCount, int linesPerPage);
    }

    private EngineContractConfirmScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel, StaffPortraitDraw staffPortrait, AnnouncementShow announcement) {
        int selectedContractCatalogIndex = GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.pickerIndex];
        int engineBlueprintIndex = GameSimulation.devContracts.contractSlots[selectedContractCatalogIndex].blueprintId;
        titleBar.draw(canvas, 218, 170, 11, GameSimulation.zzData.strings[1943] + (GameSimulation.menuNav.pickerIndex + 1) + "/" + GameSimulation.menuNav.listItemCount);
        panel.draw(canvas, 18, 88, 220, 152);
        GameDataArchive.createWidgetWithCell(canvas, 1, 30 - ((GameSimulation.clock.animTick / 2) % 3), 50, 4, 8, 16);
        GameDataArchive.createWidgetWithCell(canvas, 1, ((GameSimulation.clock.animTick / 2) % 3) + 206, 50, 4, 8, 18);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.catalog.devContractBlueprints[engineBlueprintIndex].name, 120, 83, -1);
        if (UiStringTable.isJapaneseLocale()) {
            announcement.show(GameSimulation.catalog.devContractBlueprints[engineBlueprintIndex].description, 15, 3);
        } else {
            announcement.show(GameSimulation.catalog.devContractBlueprints[engineBlueprintIndex].description, 13, 3);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 70, 170));
        for (int contractMessageLineIndex = 0; contractMessageLineIndex < 3; contractMessageLineIndex++) {
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.message.messageLineBuffer[(GameSimulation.message.messageScrollPageIndex * 4) + contractMessageLineIndex], 29, (contractMessageLineIndex * 16) + 110);
        }
        canvas.setClipFromViewportAndDraw(0.0f, 66.0f, 240.0f, 22.0f);
        staffPortrait.draw(canvas, 190, 66, GameSimulation.catalog.devContractBlueprints[engineBlueprintIndex].cutscenePortraitBodyId, GameSimulation.catalog.devContractBlueprints[engineBlueprintIndex].cutscenePortraitFaceId, 8);
        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1077], 29, 172);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1147], 29, 189);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1055], String.valueOf(GameSimulation.devContracts.contractSlots[selectedContractCatalogIndex].upgradeWeeksRemaining)), 101, 172, 1);
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatCostManDisplay(GameSimulation.devContracts.contractSlots[selectedContractCatalogIndex].contractPayMan), 101, 189, 1);
        int engineUpgradeStatDisplayRow = 0;
        for (int engineUpgradeStatCategoryIndex = 0; engineUpgradeStatCategoryIndex < 4; engineUpgradeStatCategoryIndex++) {
            int engineUpgradeStatTarget = GameSimulation.devContracts.contractSlots[selectedContractCatalogIndex].upgradeStatTargets[engineUpgradeStatCategoryIndex];
            if (engineUpgradeStatTarget > 0) {
                int statTargetIconY = ((engineUpgradeStatDisplayRow * 17) + 179) - 16 - 6;
                int statTargetLabelY = ((engineUpgradeStatDisplayRow * 17) + 182) - 16 - 6 + 1;
                int statTargetDigitY = ((engineUpgradeStatDisplayRow * 17) + 183) - 16 - 6;
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 110, statTargetIconY, (engineUpgradeStatCategoryIndex * 18) + 132, 111, 18, 18);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 132, statTargetLabelY, 120, (engineUpgradeStatCategoryIndex * 11) + 50, 48, 11);
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 200, statTargetDigitY, (engineUpgradeStatTarget % 10) * 10, 139, 10, 11);
                if (engineUpgradeStatTarget >= 10) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 191, statTargetDigitY, ((engineUpgradeStatTarget / 10) % 10) * 10, 139, 10, 11);
                }
                if (engineUpgradeStatTarget >= 100) {
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 182, statTargetDigitY, ((engineUpgradeStatTarget / 100) % 10) * 10, 139, 10, 11);
                }
                engineUpgradeStatDisplayRow++;
            }
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
        GameUiDrawUtil.fillUiRect(canvas, 88, 196, 64, 14);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1578], 120, 209, -1);
        GameDataArchive.createWidget(canvas, 2, 88, 196, 64, 14);
    }
}
