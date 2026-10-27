package game;

import gameui.GameDataArchive;
import uilayer.WidgetHitStyle;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarBitmap;
import kui.IkarCanvas;

/** Dev-progress screen renderer (SCREEN_ENGINE_CONTRACT_LIST = 28). */
final class EngineContractListScreenDrawer {

    @FunctionalInterface
    interface TitleBarDraw {
        void draw(IkarCanvas canvas, int barWidth, int barHeight, int yOffset, String titleText);
    }

    @FunctionalInterface
    interface PanelDraw {
        void draw(IkarCanvas canvas, int panelLeft, int panelTop, int panelRight, int panelBottom);
    }

    private EngineContractListScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel) {
        titleBar.draw(canvas, 218, 170, 11, GameSimulation.zzData.strings[1771]);
        panel.draw(canvas, 18, 85, 220, 179);
        GameDataArchive.createWidgetWithStyle(canvas, 12, 220, 86, 3, 91, 1048576, WidgetHitStyle.withCustomStyleParams(new int[]{GameSimulation.menuNav.listItemCount, 5}));
        canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
        GameUiDrawUtil.fillUiRect(canvas, 27, ((GameSimulation.menuNav.listRowIndex * 16) + 106) - 13, 186, 14);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1146], 31, 82);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1147], 185, 82);
        for (int contractListRowIndex = 0; contractListRowIndex < 5; contractListRowIndex++) {
            int contractListCatalogIndex = GameSimulation.menuNav.scrollOffset + contractListRowIndex;
            if (contractListCatalogIndex < GameSimulation.menuNav.listItemCount) {
                int contractCatalogIndex = GameSimulation.menuNav.listItemIds[contractListCatalogIndex];
                canvas.setDrawColor(IkarCanvas.rgbColor(70, 50, 90));
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.catalog.devContractBlueprints[GameSimulation.devContracts.contractSlots[contractCatalogIndex].blueprintId].name, 31, (contractListRowIndex * 16) + 106);
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatCostManDisplay(GameSimulation.devContracts.contractSlots[contractCatalogIndex].contractPayMan), 209, (contractListRowIndex * 16) + 106, 1);
            }
            GameDataArchive.createWidgetWithStyle(canvas, 7, 27, ((contractListRowIndex * 16) + 106) - 13, 186, 14, 917504 | contractListRowIndex, contractListCatalogIndex < GameSimulation.menuNav.listItemCount ? WidgetHitStyle.withStyleFlags(16).withHitRectInsets(27, 0, 3, 2) : null);
        }
        int selectedContractListIndex = GameSimulation.menuNav.scrollOffset + GameSimulation.menuNav.listRowIndex;
        if (selectedContractListIndex < GameSimulation.menuNav.listItemCount) {
            int selectedContractCatalogIndex = GameSimulation.menuNav.listItemIds[selectedContractListIndex];
            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1077], 29, 194);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1147], 29, 211);
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1055], String.valueOf(GameSimulation.devContracts.contractSlots[selectedContractCatalogIndex].upgradeWeeksRemaining)), 101, 194, 1);
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.formatCostManDisplay(GameSimulation.devContracts.contractSlots[selectedContractCatalogIndex].contractPayMan), 101, 211, 1);
            int engineUpgradeStatDisplayRow = 0;
            for (int engineUpgradeStatCategoryIndex = 0; engineUpgradeStatCategoryIndex < 4; engineUpgradeStatCategoryIndex++) {
                int engineUpgradeStatTarget = GameSimulation.devContracts.contractSlots[selectedContractCatalogIndex].upgradeStatTargets[engineUpgradeStatCategoryIndex];
                if (engineUpgradeStatTarget > 0) {
                    int statTargetRowY = (engineUpgradeStatDisplayRow * 17) + 179;
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 110, statTargetRowY, (engineUpgradeStatCategoryIndex * 18) + 132, 111, 18, 18);
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 132, statTargetRowY + 3, 120, (engineUpgradeStatCategoryIndex * 11) + 50, 48, 11);
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 200, statTargetRowY + 4, (engineUpgradeStatTarget % 10) * 10, 139, 10, 11);
                    if (engineUpgradeStatTarget >= 10) {
                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 191, statTargetRowY + 4, ((engineUpgradeStatTarget / 10) % 10) * 10, 139, 10, 11);
                    }
                    if (engineUpgradeStatTarget >= 100) {
                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 182, statTargetRowY + 4, ((engineUpgradeStatTarget / 100) % 10) * 10, 139, 10, 11);
                    }
                    engineUpgradeStatDisplayRow++;
                }
            }
        }
    }
}
