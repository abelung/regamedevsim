package game;

import ikar.android.util.IkarStringUtil;
import runtime.ScratchBuffers;

/** Handles {@code DeferredGameEventKind#DEV_COMPLETE} in the event queue. */
final class DeferredEventDevCompleteHandler {
    private DeferredEventDevCompleteHandler() {}
    static void handle(GameSimulation sim, int eventQueueSlotIndex) {
        String devCompleteMessageText;
        String devCompleteDialogText;
        int devCompleteDialogKind;
        for (int officeEntityFlushIndex = 0; officeEntityFlushIndex < GameSimulation.office.officeEntityHighWater; officeEntityFlushIndex++) {
            if (GameSimulation.office.officeEntities[officeEntityFlushIndex].active > 0) {
                sim.flushStaffDevBubble(officeEntityFlushIndex, 2);
            }
        }
        if (GameSimulation.devProject.isEngineUpgrade()) {
            sim.showMessageDialog(IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2148], GameSimulation.catalog.devContractBlueprints[GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].blueprintId].name), 0);
            GameSimulation.message.pendingMessageActionId = 3;
        } else if (GameSimulation.devProject.isStaffTraining()) {
            sim.showMessageDialog(GameSimulation.zzData.strings[2292], 0);
            GameSimulation.message.pendingMessageActionId = 30;
        } else if (GameSimulation.devProject.isAdvancedTraining()) {
            sim.showMessageDialog(GameSimulation.zzData.strings[2293], 0);
            GameSimulation.message.pendingMessageActionId = 27;
        } else {
            GameSimulation.gameCatalog.currentGameIndex = -1;
            int freeGameSlotScanIndex = 0;
            while (true) {
                if (freeGameSlotScanIndex >= GameSimulation.gameCatalog.games.length) {
                    break;
                }
                if (GameSimulation.gameCatalog.games[freeGameSlotScanIndex].releaseStatus == 0) {
                    GameSimulation.gameCatalog.currentGameIndex = freeGameSlotScanIndex;
                    break;
                }
                freeGameSlotScanIndex++;
            }
            if (GameSimulation.gameCatalog.currentGameIndex == -1) {
                GameSimulation.menuNav.listItemCount = 0;
                for (int releasedGameScanIndex = 0; releasedGameScanIndex < GameSimulation.gameCatalog.games.length; releasedGameScanIndex++) {
                    int menuListWriteIndex = GameSimulation.menuNav.listItemCount;
                    GameSimulation.menuNav.listItemCount = menuListWriteIndex + 1;
                    GameSimulation.menuNav.listItemIds[menuListWriteIndex] = releasedGameScanIndex;
                }
                for (int menuSortRowIndex = 0; menuSortRowIndex < GameSimulation.menuNav.listItemCount; menuSortRowIndex++) {
                    for (int menuSortInnerIndex = menuSortRowIndex; menuSortInnerIndex > 0 && GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[menuSortInnerIndex]].releaseWeek < GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[menuSortInnerIndex - 1]].releaseWeek; menuSortInnerIndex--) {
                        int menuSortSwapTemp = GameSimulation.menuNav.listItemIds[menuSortInnerIndex - 1];
                        GameSimulation.menuNav.listItemIds[menuSortInnerIndex - 1] = GameSimulation.menuNav.listItemIds[menuSortInnerIndex];
                        GameSimulation.menuNav.listItemIds[menuSortInnerIndex] = menuSortSwapTemp;
                    }
                }
                GameSimulation.gameCatalog.currentGameIndex = GameSimulation.menuNav.listItemIds[0];
                GameSimulation.gameCatalog.games[GameSimulation.gameCatalog.currentGameIndex].releaseStatus = 0;
            }
            if (GameSimulation.sequelSales.sourceGameIndex == -1) {
                GameSimulation.gameCatalog.games[GameSimulation.gameCatalog.currentGameIndex].gameTitle = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[85], String.valueOf(GameSimulation.devProject.teamSize + 1));
            } else {
                String sequelTitleDraft = GameSimulation.gameCatalog.games[GameSimulation.sequelSales.sourceGameIndex].dexTitle;
                int sequelTitleSuffixCode = GameSimulation.gameCatalog.games[GameSimulation.sequelSales.sourceGameIndex].platformDevPointsSpent + 2;
                if (sequelTitleDraft == null) {
                    sequelTitleDraft = GameSimulation.zzData.strings[87];
                    if (GameSimulation.gameCatalog.games[GameSimulation.sequelSales.sourceGameIndex].snapshotTitle == null) {
                        GameSimulation.gameCatalog.games[GameSimulation.sequelSales.sourceGameIndex].snapshotTitle = GameSimulation.zzData.strings[88];
                    }
                    if (GameSimulation.gameCatalog.games[GameSimulation.sequelSales.sourceGameIndex].dexTitle == null) {
                        GameSimulation.gameCatalog.games[GameSimulation.sequelSales.sourceGameIndex].dexTitle = GameSimulation.zzData.strings[89];
                    }
                }
                int sequelTitleTrimOffset = 0;
                while (true) {
                    if (sequelTitleTrimOffset >= sequelTitleDraft.length()) {
                        break;
                    }
                    if (GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(sequelTitleDraft.substring(0, sequelTitleDraft.length() - sequelTitleTrimOffset) + sequelTitleSuffixCode) <= 84) {
                        sequelTitleDraft = sequelTitleDraft.substring(0, sequelTitleDraft.length() - sequelTitleTrimOffset) + sequelTitleSuffixCode;
                        break;
                    }
                    sequelTitleTrimOffset++;
                }
                GameSimulation.gameCatalog.games[GameSimulation.gameCatalog.currentGameIndex].gameTitle = sequelTitleDraft;
            }
            GameSimulation.menuNav.pickerIndex = 1;
            if (GameSimulation.staffDevStats.stats.creativity == 0 && GameSimulation.devProject.isGame()) {
                GameSimulation.devProject.type = DevProjectState.DevProjectType.SEQUEL.id;
                GameSimulation.devProject.milestoneTimer = 0;
            }
            if (GameSimulation.devProject.isGame()) {
                devCompleteMessageText = GameSimulation.sequelSales.sourceGameIndex == -1 ? GameSimulation.zzData.strings[2147] : IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2146], GameSimulation.gameCatalog.games[GameSimulation.sequelSales.sourceGameIndex].gameTitle);
                if (GameSimulation.staffDevStats.stats.creativity > 0) {
                    GameSimulation.devProject.type = DevProjectState.DevProjectType.SEQUEL.id;
                    GameSimulation.devProject.milestoneTimer = 0;
                    if (GameSimulation.tutorialMilestones.devCompleteSequelHint == 0) {
                        GameSimulation.tutorialMilestones.devCompleteSequelHint = 1;
                        devCompleteDialogText = devCompleteMessageText + GameSimulation.zzData.strings[1335];
                        devCompleteDialogKind = 0;
                    } else {
                        devCompleteDialogText = devCompleteMessageText + GameSimulation.zzData.strings[2145];
                        devCompleteDialogKind = 0;
                    }
                    sim.showMessageDialog(devCompleteDialogText, devCompleteDialogKind);
                }
            } else {
                String devCompleteIntroText = GameSimulation.sequelSales.sourceGameIndex == -1 ? GameSimulation.gameCatalog.gamesReleasedCount == 0 ? GameSimulation.zzData.strings[2144] : IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2143], String.valueOf(GameSimulation.gameCatalog.gamesReleasedCount + 1)) : IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2141], GameSimulation.gameCatalog.games[GameSimulation.sequelSales.sourceGameIndex].gameTitle);
                ScratchBuffers.clearIntArray(GameSimulation.devProject.consoleMilestoneFlag);
                for (int devPhaseDurationIndex = 0; devPhaseDurationIndex < GameSimulation.devProject.trainingChairPhaseDurations.length; devPhaseDurationIndex++) {
                    if (GameSimulation.devProject.trainingChairPhaseDurations[devPhaseDurationIndex] < GameSimulation.staffDevStats.stats.get(devPhaseDurationIndex)) {
                        GameSimulation.devProject.trainingChairPhaseDurations[devPhaseDurationIndex] = GameSimulation.staffDevStats.stats.get(devPhaseDurationIndex);
                        if (GameSimulation.gameCatalog.gamesReleasedCount > 0) {
                            GameSimulation.devProject.consoleMilestoneFlag[devPhaseDurationIndex] = 1;
                        }
                    }
                }
                for (int seatedStaffDeskSlotIndex = 1; seatedStaffDeskSlotIndex < GameSimulation.office.staffSlotCount; seatedStaffDeskSlotIndex++) {
                    if (GameSimulation.office.officeDeskAssignments[seatedStaffDeskSlotIndex].staffRosterId >= 0) {
                        GameSimulation.office.officeEntities[GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[seatedStaffDeskSlotIndex].staffRosterId].officeEntityIndex].actionCooldownTick = 40;
                    }
                }
                int topReviewStatCategoryIndex = 0;
                for (int topReviewStatCompareIndex = 0; topReviewStatCompareIndex < 4; topReviewStatCompareIndex++) {
                    if (GameSimulation.staffDevStats.stats.get(topReviewStatCompareIndex) > GameSimulation.staffDevStats.stats.get(topReviewStatCategoryIndex)) {
                        topReviewStatCategoryIndex = topReviewStatCompareIndex;
                    }
                }
                devCompleteMessageText = GameSimulation.staffDevStats.stats.get(topReviewStatCategoryIndex) <= 30 ? devCompleteIntroText + IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1900], GameSimulation.trainingPoints.reviewStatCategoryNames[topReviewStatCategoryIndex]) : GameSimulation.staffDevStats.stats.get(topReviewStatCategoryIndex) <= 60 ? devCompleteIntroText + IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1901], GameSimulation.trainingPoints.reviewStatCategoryNames[topReviewStatCategoryIndex]) : GameSimulation.staffDevStats.stats.get(topReviewStatCategoryIndex) <= 100 ? devCompleteIntroText + IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1902], GameSimulation.trainingPoints.reviewStatCategoryNames[topReviewStatCategoryIndex]) : devCompleteIntroText + IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1903], GameSimulation.trainingPoints.reviewStatCategoryNames[topReviewStatCategoryIndex]);
                byte devCompleteCompatTier = GameSimulation.catalog.themeConsoleCompatGrid[GameSimulation.catalog.themeInternalIndexById[GameSimulation.devProject.selectedThemeId]][GameSimulation.catalog.consoleInternalIndexById[GameSimulation.devProject.selectedConsoleId]].compatRating;
                if (devCompleteCompatTier != 1) {
                    if (devCompleteCompatTier == 2) {
                        devCompleteMessageText = devCompleteMessageText + GameSimulation.zzData.strings[1904];
                    } else if (devCompleteCompatTier != 3) {
                        if (devCompleteCompatTier == 4) {
                            devCompleteMessageText = devCompleteMessageText + GameSimulation.zzData.strings[1905];
                        } else if (devCompleteCompatTier == 5) {
                            devCompleteMessageText = devCompleteMessageText + GameSimulation.zzData.strings[1906];
                        }
                    }
                }
                GameSimulation.devProject.type = DevProjectState.DevProjectType.CONSOLE.id;
                devCompleteDialogText = devCompleteMessageText;
                devCompleteDialogKind = 17;
                sim.showMessageDialog(devCompleteDialogText, devCompleteDialogKind);
            }
        }
    }
}
