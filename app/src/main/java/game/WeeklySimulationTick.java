package game;

import java.lang.reflect.Array;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.RdgsLog;
import runtime.ScratchBuffers;

/** Week tick, sales, calendar hooks while tutorial queue is empty. */
final class WeeklySimulationTick {

    private WeeklySimulationTick() {
    }

    static void tickTutorialIdleWeekSimulation(GameSimulation sim) {
        int highStatCategoryWriteIndex;
        int devFanParadeStatIndex;
        boolean randomPerkEventQueuedFlag;
        boolean yearEndAwardEventQueuedFlag;
        int perkShortFlagScanIndex;
        if (GameSimulation.clock.weekTick + 1 >= GameSimulation.clock.ticksPerWeek && GameSimulation.gameCatalog.gamesReleasedCount > 0) {
            sim.autosaveAtWeekEnd();
        }
        GameSimulation.officeHud.tickFloorTextureReload(sim);
        GameSimulation.banners.tickProjectBannerAnim();
        GameSimulation.items.clearWeekVisitPending();
        if (GameSimulation.tutorialMilestones.introSecretary == 0) {
            GameSimulation.tutorialMilestones.introSecretary = 1;
            sim.playAudioTrack(0, -1);
            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.RANDOM_MILESTONE_DIALOG, 0, 0);
            sim.processDeferredGameEventQueue();
        }
        if (GameSimulation.tutorialMilestones.devPoints40Dialog == 0 && GameSimulation.economy.totalDevPoints >= 40) {
            GameSimulation.tutorialMilestones.devPoints40Dialog = 1;
            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.RANDOM_MILESTONE_DIALOG, 9, 0);
        }
        if (GameSimulation.tutorialMilestones.money12000Dialog == 0 && GameSimulation.economy.moneyYenMan >= 12000) {
            GameSimulation.tutorialMilestones.money12000Dialog = 1;
            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.RANDOM_MILESTONE_DIALOG, 15, 0);
        }
        if (GameSimulation.economy.moneyYenMan > 5000 && GameSimulation.gameCatalog.gamesReleasedCount >= 2 && GameSimulation.tutorialMilestones.releaseOrWealthDialog == 0) {
            GameSimulation.tutorialMilestones.releaseOrWealthDialog = 1;
            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.RANDOM_MILESTONE_DIALOG, 13, 0);
        }
        GameSimulation.economy.fanCount = 0;
        for (int yearStatFanGridIndex = 0; yearStatFanGridIndex < 10; yearStatFanGridIndex++) {
            GameSimulation.economy.fanCount += GameSimulation.yearEndStats.grid[yearStatFanGridIndex % 5][yearStatFanGridIndex / 5].points;
        }
        if (GameSimulation.clock.newGameCutsceneTick > 0) {
            int cutsceneTickNext = GameSimulation.clock.newGameCutsceneTick + 1;
            GameSimulation.clock.newGameCutsceneTick = cutsceneTickNext;
            if (cutsceneTickNext >= 10) {
                GameSimulation.clock.newGameCutsceneTick = 0;
            }
        }
        for (int officeEntityTimerIndex = 0; officeEntityTimerIndex < GameSimulation.office.officeEntityHighWater; officeEntityTimerIndex++) {
            OfficeEntity officeEntity = GameSimulation.office.officeEntities[officeEntityTimerIndex];
            if (officeEntity.active > 0 && officeEntity.actionTimer > 0) {
                officeEntity.actionTimer = officeEntity.actionTimer - 1;
            }
        }
        GameSimulation.banners.tickScrollingOffice(sim);
        GameSimulation.textures.releaseTransientWeekTextures();
        int nextWeekTick = GameSimulation.clock.weekTick + 1;
        GameSimulation.clock.weekTick = nextWeekTick;
        if (nextWeekTick >= GameSimulation.clock.ticksPerWeek) {
            GameSimulation.clock.weekTick = 0;
            GameSimulation.clock.weekIndex++;
            for (int saleSlotChartShiftIndex = 0; saleSlotChartShiftIndex < GameSimulation.gameCatalog.saleSlots.length; saleSlotChartShiftIndex++) {
                if (GameSimulation.gameCatalog.saleSlots[saleSlotChartShiftIndex].gameIndex >= 0) {
                    for (int weeklyChartShiftOffset = 0; weeklyChartShiftOffset < GameSimulation.gameCatalog.saleSlots[0].weeklyUnits.length - 1; weeklyChartShiftOffset++) {
                        GameSimulation.gameCatalog.saleSlots[saleSlotChartShiftIndex].weeklyUnits[(GameSimulation.gameCatalog.saleSlots[saleSlotChartShiftIndex].weeklyUnits.length - weeklyChartShiftOffset) - 1] = GameSimulation.gameCatalog.saleSlots[saleSlotChartShiftIndex].weeklyUnits[(GameSimulation.gameCatalog.saleSlots[saleSlotChartShiftIndex].weeklyUnits.length - weeklyChartShiftOffset) - 2];
                        GameSimulation.gameCatalog.saleSlots[saleSlotChartShiftIndex].chartWeeks[(GameSimulation.gameCatalog.saleSlots[saleSlotChartShiftIndex].weeklyUnits.length - weeklyChartShiftOffset) - 1] = GameSimulation.gameCatalog.saleSlots[saleSlotChartShiftIndex].chartWeeks[(GameSimulation.gameCatalog.saleSlots[saleSlotChartShiftIndex].weeklyUnits.length - weeklyChartShiftOffset) - 2];
                    }
                    GameSimulation.gameCatalog.saleSlots[saleSlotChartShiftIndex].weeklyUnits[0] = 0;
                    GameSimulation.gameCatalog.saleSlots[saleSlotChartShiftIndex].chartWeeks[0] = 0;
                }
            }
            GameSimulation.economy.moneyLedger.resetPeriodForAllCategories(MoneyLedger.PERIOD_WEEK);
            GameSimulation.gameCatalog.recentGameTitleSlotRing[2] = 0;
            if ((GameSimulation.clock.weekIndex % 4) + 1 == 1) {
                GameSimulation.economy.moneyLedger.resetPeriodForAllCategories(MoneyLedger.PERIOD_MONTH);
                GameSimulation.gameCatalog.recentGameTitleSlotRing[1] = 0;
                if (GameSimulation.economy.themePopularity > 30 && GameSimulation.randomInt(3) == 0) {
                    GameSimulation.economy.themePopularity--;
                }
            }
            if ((GameSimulation.clock.weekIndex % 48) + 1 == 1) {
                GameSimulation.economy.moneyLedger.resetPeriodForAllCategories(MoneyLedger.PERIOD_YEAR);
                GameSimulation.gameCatalog.recentGameTitleSlotRing[0] = 0;
                GameSimulation.yearEndStats.recomputeDevPointsSum();
            }
            if (((GameSimulation.clock.weekIndex / 4) - ((GameSimulation.clock.weekIndex / 48) * 12)) + 1 == 7 && (GameSimulation.clock.weekIndex % 4) + 1 == 1 && GameSimulation.sprites.officeSizeTier > 0) {
                GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.GAME_EXPO_BOOTH_INTRO, 0, 0);
            }
            if (((GameSimulation.clock.weekIndex / 4) - ((GameSimulation.clock.weekIndex / 48) * 12)) + 1 == 12 && (GameSimulation.clock.weekIndex % 4) + 1 == 3 && GameSimulation.sprites.officeSizeTier > 0) {
                GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.RELEASE_OR_GOTY, 0, 1);
            }
            if ((((GameSimulation.clock.weekIndex / 4) - ((GameSimulation.clock.weekIndex / 48) * 12)) + 1 == 1 || ((GameSimulation.clock.weekIndex / 4) - ((GameSimulation.clock.weekIndex / 48) * 12)) + 1 == 7) && (GameSimulation.clock.weekIndex % 4) + 1 == 1) {
                sim.triggerGamePhase(5);
            }
            if (((GameSimulation.clock.weekIndex / 4) - ((GameSimulation.clock.weekIndex / 48) * 12)) + 1 == 1 && (GameSimulation.clock.weekIndex % 4) + 1 == 2 && GameSimulation.tutorialMilestones.marchSalaryPhase == 1) {
                GameSimulation.tutorialMilestones.marchSalaryPhase = 2;
                GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.STAFF_SALARY_REWARD, 1, 0);
            }
            for (int releaseStatusScanIndex = 0; releaseStatusScanIndex < GameSimulation.gameCatalog.games.length; releaseStatusScanIndex++) {
                Game releaseStatusGame = GameSimulation.gameCatalog.games[releaseStatusScanIndex];
                if (releaseStatusGame.releaseStatus == 1 && releaseStatusGame.releaseWeek == GameSimulation.clock.weekIndex) {
                    if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.RELEASE_WEEK_YEAR_STATS.index] == PerkCounterSlot.ReleaseWeekYearStatsState.IDLE.value) {
                        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.RELEASE_WEEK_YEAR_STATS.index] = PerkCounterSlot.ReleaseWeekYearStatsState.ARMED.value;
                    }
                    releaseStatusGame.releaseStatus = 2;
                    GameSimulation.enqueueScrollingBanner(IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.GAME_ON_SALE_BANNER), releaseStatusGame.gameTitle));
                    if (GameSimulation.sequelSales.trackingPhase == 2) {
                        if (GameSimulation.sequelSales.reviewBoost < 30) {
                            GameSimulation.sequelSales.reviewBoost = releaseStatusGame.reviewTotal;
                        }
                        if (GameSimulation.sequelSales.hypeDecay < 50) {
                            GameSimulation.sequelSales.hypeDecay = releaseStatusGame.reviewTotal * 3;
                        }
                    }
                }
            }
            if (GameSimulation.sequelSales.trackingPhase == 1) {
                GameSimulation.sequelSales.trackingPhase = 2;
                GameSimulation.enqueueScrollingBanner(IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.GAME_ON_SALE_BANNER), GameSimulation.devProject.slots[GameSimulation.devProject.slotByReleaseIndex[GameSimulation.sequelSales.slotLookupGenreId]].title));
            }
            int projectSalesOfficeTierMultiplier = 0;
            if (GameSimulation.sprites.officeSizeTier == 0) {
                projectSalesOfficeTierMultiplier = 4000;
            } else if (GameSimulation.sprites.officeSizeTier == 1) {
                projectSalesOfficeTierMultiplier = 8000;
            } else if (GameSimulation.sprites.officeSizeTier == 2) {
                projectSalesOfficeTierMultiplier = 1200;
            }
            int projectSalesWeightRunningSum = 0;
            int activeProjectSalesCount = 0;
            if (ScratchBuffers.salesProjectSlotSortOrder == null || ScratchBuffers.salesProjectSlotSortOrder.length != GameSimulation.devProject.slotCountMax) {
                ScratchBuffers.salesProjectSlotSortOrder = new int[GameSimulation.devProject.slotCountMax];
            } else {
                ScratchBuffers.clearIntArray(ScratchBuffers.salesProjectSlotSortOrder);
            }
            if (ScratchBuffers.salesProjectSlotWeight == null || ScratchBuffers.salesProjectSlotWeight.length != GameSimulation.devProject.slotCountMax) {
                ScratchBuffers.salesProjectSlotWeight = new int[GameSimulation.devProject.slotCountMax];
            } else {
                ScratchBuffers.clearIntArray(ScratchBuffers.salesProjectSlotWeight);
            }
            for (int projectSlotSalesScanIndex = 0; projectSlotSalesScanIndex < GameSimulation.devProject.slotCountMax; projectSlotSalesScanIndex++) {
                DevProjectSlot projectSlot = GameSimulation.devProject.slots[projectSlotSalesScanIndex];
                if (projectSlot.slotState == 2) {
                    int projectSlotCombinedStatPoints = projectSlot.themeStatPoints + projectSlot.genreStatPoints + projectSalesWeightRunningSum;
                    ScratchBuffers.salesProjectSlotWeight[projectSlotSalesScanIndex] = projectSlot.themeStatPoints + projectSlot.genreStatPoints;
                    ScratchBuffers.salesProjectSlotSortOrder[activeProjectSalesCount] = projectSlotSalesScanIndex;
                    activeProjectSalesCount++;
                    projectSalesWeightRunningSum = projectSlotCombinedStatPoints;
                }
            }
            for (int projectSalesSortOuterIndex = 0; projectSalesSortOuterIndex < activeProjectSalesCount; projectSalesSortOuterIndex++) {
                for (int projectSalesSortInnerIndex = projectSalesSortOuterIndex; projectSalesSortInnerIndex > 0 && GameSimulation.devProject.slots[ScratchBuffers.salesProjectSlotSortOrder[projectSalesSortInnerIndex]].themeStatPoints + GameSimulation.devProject.slots[ScratchBuffers.salesProjectSlotSortOrder[projectSalesSortInnerIndex]].genreStatPoints > GameSimulation.devProject.slots[ScratchBuffers.salesProjectSlotSortOrder[projectSalesSortInnerIndex - 1]].themeStatPoints + GameSimulation.devProject.slots[ScratchBuffers.salesProjectSlotSortOrder[projectSalesSortInnerIndex - 1]].genreStatPoints; projectSalesSortInnerIndex--) {
                    int projectSalesSortSwapTemp = ScratchBuffers.salesProjectSlotSortOrder[projectSalesSortInnerIndex - 1];
                    ScratchBuffers.salesProjectSlotSortOrder[projectSalesSortInnerIndex - 1] = ScratchBuffers.salesProjectSlotSortOrder[projectSalesSortInnerIndex];
                    ScratchBuffers.salesProjectSlotSortOrder[projectSalesSortInnerIndex] = projectSalesSortSwapTemp;
                }
            }
            ScratchBuffers.salesProjectSlotWeight[ScratchBuffers.salesProjectSlotSortOrder[0]] = (ScratchBuffers.salesProjectSlotWeight[ScratchBuffers.salesProjectSlotSortOrder[0]] * 120) / 100;
            if (activeProjectSalesCount - 1 >= 0) {
                ScratchBuffers.salesProjectSlotWeight[ScratchBuffers.salesProjectSlotSortOrder[activeProjectSalesCount - 1]] = (ScratchBuffers.salesProjectSlotWeight[ScratchBuffers.salesProjectSlotSortOrder[activeProjectSalesCount - 1]] * 50) / 100;
            }
            if (activeProjectSalesCount - 2 >= 0) {
                ScratchBuffers.salesProjectSlotWeight[ScratchBuffers.salesProjectSlotSortOrder[activeProjectSalesCount - 2]] = (ScratchBuffers.salesProjectSlotWeight[ScratchBuffers.salesProjectSlotSortOrder[activeProjectSalesCount - 2]] * 70) / 100;
            }
            if (activeProjectSalesCount - 3 >= 0) {
                ScratchBuffers.salesProjectSlotWeight[ScratchBuffers.salesProjectSlotSortOrder[activeProjectSalesCount - 3]] = (ScratchBuffers.salesProjectSlotWeight[ScratchBuffers.salesProjectSlotSortOrder[activeProjectSalesCount - 3]] * 85) / 100;
            }
            for (int projectSalesApplySlotIndex = 0; projectSalesApplySlotIndex < GameSimulation.devProject.slotCountMax; projectSalesApplySlotIndex++) {
                DevProjectSlot projectSlot = GameSimulation.devProject.slots[projectSalesApplySlotIndex];
                if (projectSlot.slotState == 2 && projectSlot.genreId != GameSimulation.sequelSales.slotLookupGenreId) {
                    int projectWeeklySalesDelta = (((((ScratchBuffers.salesProjectSlotWeight[projectSalesApplySlotIndex] * projectSalesOfficeTierMultiplier) / projectSalesWeightRunningSum) * ((projectSlot.genreStatPoints * 2) + 100)) / 100) * CompanyEconomyState.monthSalesMultiplier[((GameSimulation.clock.weekIndex / 4) - ((GameSimulation.clock.weekIndex / 48) * 12)) + 0]) / 100;
                    projectSlot.cumulativeSales = projectWeeklySalesDelta + projectSlot.cumulativeSales;
                    if (projectSlot.cumulativeSales > 500000000) {
                        projectSlot.cumulativeSales = 500000000;
                    }
                }
            }
            for (int projectReleaseEventScanIndex = 0; projectReleaseEventScanIndex < GameSimulation.devProject.slotCountMax; projectReleaseEventScanIndex++) {
                DevProjectSlot projectSlot = GameSimulation.devProject.slots[projectReleaseEventScanIndex];
                if (projectSlot.slotState == 1 && projectSlot.salesStartWeek <= GameSimulation.clock.weekIndex) {
                    RdgsLog.i("PlatformMarket: release due weekIndex=" + GameSimulation.clock.weekIndex
                            + " slot=" + projectReleaseEventScanIndex
                            + " company=" + GameSimulation.resolveCompanyDisplayName(projectSlot.leadStaffRosterId)
                            + " title=\"" + projectSlot.title + "\""
                            + " startWeek=" + projectSlot.salesStartWeek);
                    GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.RELEASE_OR_GOTY, projectReleaseEventScanIndex, 0);
                }
            }
            for (int contractSlotIndex = 0; contractSlotIndex < GameSimulation.devContracts.contractSlots.length; contractSlotIndex++) {
                DevContractSlot contractSlot = GameSimulation.devContracts.contractSlots[contractSlotIndex];
                if (contractSlot.slotState == 2) {
                    contractSlot.upgradeWeeksRemaining = contractSlot.upgradeWeeksRemaining - 1;
                    if (contractSlot.upgradeWeeksRemaining <= 0) {
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.ENGINE_CONTRACT_DONE, contractSlotIndex, 0);
                    }
                }
            }
            GameSimulation.assignWeeklyDevContracts();
            if (GameSimulation.clock.companyFoundingYear < (GameSimulation.clock.weekIndex / 48) + 1 && GameSimulation.perks.perkCounterFlags[PerkCounterSlot.NEW_YEAR_EVENT.index] == 0) {
                GameSimulation.perks.perkCounterFlags[PerkCounterSlot.NEW_YEAR_EVENT.index] = 1;
                GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.HALL_OF_FAME_YEAR_END, 0, 0);
            }
        }
        if (GameSimulation.clock.weekTick == (GameSimulation.clock.ticksPerWeek * 50) / 100) {
            for (int projectSalesEndScanIndex = 0; projectSalesEndScanIndex < GameSimulation.devProject.slotCountMax; projectSalesEndScanIndex++) {
                DevProjectSlot projectSlot = GameSimulation.devProject.slots[projectSalesEndScanIndex];
                if (projectSlot.slotState == 2 && projectSlot.salesEndWeek > 0) {
                    if (projectSlot.salesEndWeek - 12 == GameSimulation.clock.weekIndex) {
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.PROJECT_SALES_END, projectSalesEndScanIndex, 0);
                    }
                    if (projectSlot.salesEndWeek == GameSimulation.clock.weekIndex) {
                        GameSimulation.enqueueScrollingBanner(IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.PROJECT_REMOVED_FROM_SALE_BANNER), projectSlot.title));
                        projectSlot.slotState = 3;
                    }
                }
            }
        }
        if (GameSimulation.clock.weekTick == (GameSimulation.clock.ticksPerWeek * 70) / 100) {
            GameSimulation.jobFair.tickVisitorCountdown();
            if (GameSimulation.tutorialMilestones.fullCatalogReleased == 1) {
                GameSimulation.tutorialMilestones.fullCatalogReleased = 2;
                GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.RANDOM_MILESTONE_DIALOG, 4, 0);
            }
            if ((GameSimulation.devProject.isGameOrSequel()) && GameSimulation.devProject.progress > 0 && (GameSimulation.devProject.progress * 100) / GameSimulation.devProject.progressTarget >= 60 && GameSimulation.perks.playerPerkFlags.sequelFanMatch60 == 0) {
                GameSimulation.perks.playerPerkFlags.sequelFanMatch60 = 1;
                int sequelMatchEventKind = 0;
                if (SequelReleaseMatchKind.BOTH_RELEASES.matches(GameSimulation.sequelSales.themeMatchKind)
                        && SequelReleaseMatchKind.BOTH_RELEASES.matches(GameSimulation.sequelSales.consoleMatchKind)) {
                    sequelMatchEventKind = 1;
                } else if (SequelReleaseMatchKind.BOTH_RELEASES.matches(GameSimulation.sequelSales.themeMatchKind)) {
                    sequelMatchEventKind = 2;
                } else if (SequelReleaseMatchKind.BOTH_RELEASES.matches(GameSimulation.sequelSales.consoleMatchKind)) {
                    sequelMatchEventKind = 3;
                }
                if (sequelMatchEventKind > 0) {
                    GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.SEQUEL_FAN_MATCH, sequelMatchEventKind, 0);
                }
            }
        }
        if ((GameSimulation.devProject.isGameOrSequel()) && GameSimulation.devProject.progress > 0) {
            if ((GameSimulation.devProject.progress * 100) / GameSimulation.devProject.progressTarget >= 20 && (GameSimulation.devProject.progress * 100) / GameSimulation.devProject.progressTarget <= 22) {
                for (int themeMilestoneScanIndex = 0; themeMilestoneScanIndex < GameSimulation.catalog.internalThemeCount; themeMilestoneScanIndex++) {
                    if (GameSimulation.catalog.themeDefinitions[themeMilestoneScanIndex].unlockState >= 2 && GameSimulation.catalog.themeDefinitions[themeMilestoneScanIndex].salesPoints / 10 > 0 && GameSimulation.catalog.themeDefinitions[themeMilestoneScanIndex].salesPoints / 10 <= 4 && GameSimulation.catalog.themeSalesMilestoneThresholds[GameSimulation.catalog.themeDefinitions[themeMilestoneScanIndex].salesPoints / 10] <= GameSimulation.catalog.themeDefinitions[themeMilestoneScanIndex].salesMilestonePoints) {
                        GameSimulation.catalog.themeDefinitions[themeMilestoneScanIndex].salesPoints = GameSimulation.catalog.themeDefinitions[themeMilestoneScanIndex].salesPoints + 10;
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.THEME_CONSOLE_SALES_MILESTONE, 0, themeMilestoneScanIndex);
                    }
                }
            }
            if ((GameSimulation.devProject.progress * 100) / GameSimulation.devProject.progressTarget >= 30 && (GameSimulation.devProject.progress * 100) / GameSimulation.devProject.progressTarget <= 32) {
                for (int consoleMilestoneScanIndex = 0; consoleMilestoneScanIndex < GameSimulation.catalog.internalConsoleCount; consoleMilestoneScanIndex++) {
                    if (GameSimulation.catalog.consoleDefinitions[consoleMilestoneScanIndex].unlockState >= 2 && GameSimulation.catalog.consoleDefinitions[consoleMilestoneScanIndex].salesPoints / 10 > 0 && GameSimulation.catalog.consoleDefinitions[consoleMilestoneScanIndex].salesPoints / 10 <= 4 && GameSimulation.catalog.consoleSalesMilestoneThresholds[GameSimulation.catalog.consoleDefinitions[consoleMilestoneScanIndex].salesPoints / 10] <= GameSimulation.catalog.consoleDefinitions[consoleMilestoneScanIndex].salesMilestonePoints) {
                        GameSimulation.catalog.consoleDefinitions[consoleMilestoneScanIndex].salesMilestonePoints = GameSimulation.catalog.consoleSalesMilestoneThresholds[GameSimulation.catalog.consoleDefinitions[consoleMilestoneScanIndex].salesPoints / 10];
                        GameSimulation.catalog.consoleDefinitions[consoleMilestoneScanIndex].salesPoints = GameSimulation.catalog.consoleDefinitions[consoleMilestoneScanIndex].salesPoints + 10;
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.THEME_CONSOLE_SALES_MILESTONE, 1, consoleMilestoneScanIndex);
                    }
                }
            }
        }
        if (GameSimulation.clock.weekTick == (GameSimulation.clock.ticksPerWeek * 30) / 100) {
            int releaseRecallScanIndex = 0;
            while (true) {
                if (releaseRecallScanIndex >= GameSimulation.gameCatalog.games.length) {
                    break;
                }
                Game recallGame = GameSimulation.gameCatalog.games[releaseRecallScanIndex];
                if (recallGame.releaseStatus == 2) {
                    SaleSlot recallSale = GameSimulation.gameCatalog.saleSlots[recallGame.saleSlotIndex];
                    if (GameSimulation.clock.weekIndex - recallGame.releaseWeek >= 5 && GameSimulation.randomInt(2) == 0 && recallSale.flags[1] >= 0) {
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.BUG_RECALL, recallSale.flags[1], releaseRecallScanIndex);
                        recallSale.flags[1] = -1;
                        break;
                    }
                    if (recallSale.flags[4] == 0 && recallGame.reviewTotal >= 18) {
                        int mediaPraiseEventTierIndex = -1;
                        if (GameSimulation.randomInt(4) == 0) {
                            if (recallGame.reviewTotal <= 18) {
                                mediaPraiseEventTierIndex = 0;
                            } else if (recallGame.reviewTotal <= 20) {
                                mediaPraiseEventTierIndex = (GameSimulation.randomInt(4) / 2) + 0;
                            } else if (recallGame.reviewTotal <= 25) {
                                mediaPraiseEventTierIndex = (GameSimulation.randomInt(5) / 2) + 1;
                            } else if (recallGame.reviewTotal <= 30) {
                                mediaPraiseEventTierIndex = (GameSimulation.randomInt(5) / 2) + 2;
                            } else if (recallGame.reviewTotal <= 35) {
                                mediaPraiseEventTierIndex = (GameSimulation.randomInt(4) / 2) + 3;
                            } else if (recallGame.reviewTotal <= 40) {
                                mediaPraiseEventTierIndex = 4;
                            }
                            if (mediaPraiseEventTierIndex >= 0 && GameSimulation.randomInt(100) <= 55) {
                                recallSale.flags[4] = mediaPraiseEventTierIndex + 1;
                                GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.MEDIA_PRAISE, mediaPraiseEventTierIndex, releaseRecallScanIndex);
                            }
                        }
                    }
                }
                releaseRecallScanIndex++;
            }
        }
        if (GameSimulation.clock.weekTick == (GameSimulation.clock.ticksPerWeek * 15) / 100 && GameSimulation.perks.perkCounterFlags[PerkCounterSlot.RELEASE_WEEK_YEAR_STATS.index] == PerkCounterSlot.ReleaseWeekYearStatsState.ARMED.value) {
            GameSimulation.perks.perkCounterFlags[PerkCounterSlot.RELEASE_WEEK_YEAR_STATS.index] = PerkCounterSlot.ReleaseWeekYearStatsState.QUEUED.value;
            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.YEAR_END_STAT_BOOST, 0, 0);
        }
        if (GameSimulation.clock.weekTick == (GameSimulation.clock.ticksPerWeek * 60) / 100) {
            if (ScratchBuffers.scratchPerkFlagsA == null) {
                ScratchBuffers.scratchPerkFlagsA = new int[80];
            } else {
                ScratchBuffers.clearIntArray(ScratchBuffers.scratchPerkFlagsA);
            }
            if (ScratchBuffers.scratchPerkFlagsB == null) {
                ScratchBuffers.scratchPerkFlagsB = new int[80];
            } else {
                ScratchBuffers.clearIntArray(ScratchBuffers.scratchPerkFlagsB);
            }
            int peakHofSalesUnits = 0;
            for (int hofSalesRankScanIndex = 0; hofSalesRankScanIndex < 10; hofSalesRankScanIndex++) {
                if (peakHofSalesUnits < GameSimulation.hallOfFame.rankEntries[hofSalesRankScanIndex].salesUnits) {
                    peakHofSalesUnits = GameSimulation.hallOfFame.rankEntries[hofSalesRankScanIndex].salesUnits;
                }
            }
            if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.HOF_SALES_300K.index] == PerkCounterSlot.UnlockState.LOCKED.value && peakHofSalesUnits >= 300000) {
                GameSimulation.perks.perkCounterFlags[PerkCounterSlot.HOF_SALES_300K.index] = PerkCounterSlot.UnlockState.UNLOCKED.value;
            }
            if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.HOF_SALES_1M.index] == PerkCounterSlot.UnlockState.LOCKED.value && peakHofSalesUnits >= 1000000) {
                GameSimulation.perks.perkCounterFlags[PerkCounterSlot.HOF_SALES_1M.index] = PerkCounterSlot.UnlockState.UNLOCKED.value;
            }
            if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.HOF_SALES_5M.index] == PerkCounterSlot.UnlockState.LOCKED.value && peakHofSalesUnits >= 5000000 && GameSimulation.devContracts.ownedEngineLevelBySlot[4] > 0) {
                GameSimulation.perks.perkCounterFlags[PerkCounterSlot.HOF_SALES_5M.index] = PerkCounterSlot.UnlockState.UNLOCKED.value;
            }
            if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.HOF_SALES_10M.index] == PerkCounterSlot.UnlockState.LOCKED.value && peakHofSalesUnits >= 10000000 && GameSimulation.devContracts.ownedEngineLevelBySlot[4] >= 3) {
                GameSimulation.perks.perkCounterFlags[PerkCounterSlot.HOF_SALES_10M.index] = PerkCounterSlot.UnlockState.UNLOCKED.value;
            }
            if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.HOF_SALES_20M.index] == PerkCounterSlot.UnlockState.LOCKED.value && peakHofSalesUnits >= 20000000 && (GameSimulation.clock.weekIndex / 48) + 1 >= 14 && GameSimulation.devContracts.ownedEngineLevelBySlot[4] >= 5 && GameSimulation.booth.peakVisitorCount >= 50000) {
                GameSimulation.perks.perkCounterFlags[PerkCounterSlot.HOF_SALES_20M.index] = PerkCounterSlot.UnlockState.UNLOCKED.value;
            }
            if (peakHofSalesUnits >= 16000000 && GameSimulation.devContracts.ownedEngineLevelBySlot[4] >= 2 && GameSimulation.devProject.slots[GameSimulation.devProject.slotByReleaseIndex[24]].slotState == 3) {
                GameSimulation.devProject.slots[GameSimulation.devProject.slotByReleaseIndex[24]].slotState = 1;
            }
            if (peakHofSalesUnits >= 20000000 && GameSimulation.devContracts.ownedEngineLevelBySlot[4] >= 5 && GameSimulation.booth.peakVisitorCount >= 50000 && GameSimulation.devProject.slots[GameSimulation.devProject.slotByReleaseIndex[23]].slotState == 3) {
                GameSimulation.devProject.slots[GameSimulation.devProject.slotByReleaseIndex[23]].slotState = 1;
            }
            int onSaleProjectCount = 0;
            for (int onSaleProjectSlotScanIndex = 0; onSaleProjectSlotScanIndex < GameSimulation.devProject.slotCountMax; onSaleProjectSlotScanIndex++) {
                if (GameSimulation.devProject.slots[onSaleProjectSlotScanIndex].slotState == 2) {
                    onSaleProjectCount++;
                }
            }
            if (onSaleProjectCount >= 4) {
                ScratchBuffers.scratchPerkFlagsA[0] = 1;
            }
            if (GameSimulation.clock.weekIndex >= 16) {
                ScratchBuffers.scratchPerkFlagsA[5] = 1;
            }
            if (GameSimulation.clock.weekIndex >= 65) {
                ScratchBuffers.scratchPerkFlagsA[8] = 1;
            }
            if (GameSimulation.clock.weekIndex >= 262) {
                ScratchBuffers.scratchPerkFlagsA[19] = 1;
            }
            if (ScratchBuffers.scratchHallOfFame10 == null) {
                ScratchBuffers.scratchHallOfFame10 = new int[10];
            } else {
                ScratchBuffers.clearIntArray(ScratchBuffers.scratchHallOfFame10);
            }
            if (ScratchBuffers.scratchTheme24 == null) {
                ScratchBuffers.scratchTheme24 = new int[24];
            } else {
                ScratchBuffers.clearIntArray(ScratchBuffers.scratchTheme24);
            }
            if (ScratchBuffers.scratchConsole96 == null) {
                ScratchBuffers.scratchConsole96 = new int[96];
            } else {
                ScratchBuffers.clearIntArray(ScratchBuffers.scratchConsole96);
            }
            if (ScratchBuffers.scratchThemeConsoleGrid == null) {
                ScratchBuffers.scratchThemeConsoleGrid = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 24, 64);
            } else {
                ScratchBuffers.clearIntMatrix(ScratchBuffers.scratchThemeConsoleGrid);
            }
            if (ScratchBuffers.scratchConsoleThemeGrid == null) {
                ScratchBuffers.scratchConsoleThemeGrid = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 96, 64);
            } else {
                ScratchBuffers.clearIntMatrix(ScratchBuffers.scratchConsoleThemeGrid);
            }
            int seatedStaffListCount = 0;
            for (int deskSlotPerkScanIndex = 1; deskSlotPerkScanIndex < GameSimulation.office.staffSlotCount; deskSlotPerkScanIndex++) {
                if (GameSimulation.office.officeDeskAssignments[deskSlotPerkScanIndex].staffRosterId >= 0) {
                    int seatedStaffListWriteIndex = seatedStaffListCount + 1;
                    ScratchBuffers.scratchHallOfFame10[seatedStaffListCount] = deskSlotPerkScanIndex;
                    int masterJobLevelCount = 0;
                    for (int masterJobLevelScanIndex = 0; masterJobLevelScanIndex < 8; masterJobLevelScanIndex++) {
                        if (GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotPerkScanIndex].staffRosterId].jobLevelByJobId[masterJobLevelScanIndex] >= 5) {
                            masterJobLevelCount++;
                        }
                    }
                    if (masterJobLevelCount >= 3 && ScratchBuffers.scratchPerkFlagsA[1] == 0) {
                        ScratchBuffers.scratchPerkFlagsA[1] = 1;
                        ScratchBuffers.scratchPerkFlagsB[1] = GameSimulation.office.officeDeskAssignments[deskSlotPerkScanIndex].staffRosterId;
                    }
                    seatedStaffListCount = seatedStaffListWriteIndex;
                }
            }
            for (int millionSellerProjectScanIndex = 0; millionSellerProjectScanIndex < GameSimulation.devProject.slotCountMax; millionSellerProjectScanIndex++) {
                DevProjectSlot projectSlot = GameSimulation.devProject.slots[millionSellerProjectScanIndex];
                if (projectSlot.slotState == 2 && projectSlot.cumulativeSales >= 1000000) {
                    ScratchBuffers.scratchPerkFlagsA[2] = 1;
                    ScratchBuffers.scratchPerkFlagsB[2] = millionSellerProjectScanIndex;
                }
            }
            for (int releasedGamePerkScanIndex = 0; releasedGamePerkScanIndex < GameSimulation.gameCatalog.games.length; releasedGamePerkScanIndex++) {
                Game releasedGame = GameSimulation.gameCatalog.games[releasedGamePerkScanIndex];
                if (releasedGame.releaseStatus == 2) {
                    int themeInternalIndex = GameSimulation.catalog.themeInternalIndexById[releasedGame.themeId];
                    int[] scratchThemeConsoleGridRow = ScratchBuffers.scratchThemeConsoleGrid[themeInternalIndex];
                    int themeHistoryWriteIndex = ScratchBuffers.scratchTheme24[themeInternalIndex];
                    ScratchBuffers.scratchTheme24[themeInternalIndex] = themeHistoryWriteIndex + 1;
                    scratchThemeConsoleGridRow[themeHistoryWriteIndex] = releasedGamePerkScanIndex;
                    int consoleInternalIndex = GameSimulation.catalog.consoleInternalIndexById[releasedGame.consoleId];
                    int[] scratchConsoleThemeGridRow = ScratchBuffers.scratchConsoleThemeGrid[consoleInternalIndex];
                    int consoleHistoryWriteIndex = ScratchBuffers.scratchConsole96[consoleInternalIndex];
                    ScratchBuffers.scratchConsole96[consoleInternalIndex] = consoleHistoryWriteIndex + 1;
                    scratchConsoleThemeGridRow[consoleHistoryWriteIndex] = releasedGamePerkScanIndex;
                    if (releasedGame.cumulativeUnitsSold >= 1000000) {
                        ScratchBuffers.scratchPerkFlagsA[3] = 1;
                        ScratchBuffers.scratchPerkFlagsB[3] = releasedGamePerkScanIndex;
                    }
                    if (releasedGame.cumulativeUnitsSold >= 2000000) {
                        ScratchBuffers.scratchPerkFlagsA[4] = 1;
                        ScratchBuffers.scratchPerkFlagsB[4] = releasedGamePerkScanIndex;
                    }
                }
            }
            if (GameSimulation.devProject.isStaffTraining()) {
                ScratchBuffers.scratchPerkFlagsA[18] = 1;
            }
            for (int perkSlotActivateIndex = 0; perkSlotActivateIndex < 5; perkSlotActivateIndex++) {
                if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.hofSalesIndex(perkSlotActivateIndex)] > 0) {
                    GameSimulation.perks.perkCounterFlags[PerkCounterSlot.hofSalesIndex(perkSlotActivateIndex)] = PerkCounterSlot.UnlockState.ACTIVATED.value;
                    ScratchBuffers.scratchPerkFlagsA[perkSlotActivateIndex + 11] = 1;
                }
            }
            if (GameSimulation.sprites.officeSizeTier > 0) {
                ScratchBuffers.scratchPerkFlagsA[6] = 1;
                ScratchBuffers.scratchPerkFlagsB[6] = GameSimulation.office.officeDeskAssignments[ScratchBuffers.scratchHallOfFame10[GameSimulation.randomInt(seatedStaffListCount)]].staffRosterId;
            }
            if (GameSimulation.sprites.officeSizeTier >= 2) {
                ScratchBuffers.scratchPerkFlagsA[7] = 1;
                ScratchBuffers.scratchPerkFlagsB[7] = GameSimulation.office.officeDeskAssignments[ScratchBuffers.scratchHallOfFame10[GameSimulation.randomInt(seatedStaffListCount)]].staffRosterId;
            }
            if (GameSimulation.randomInt(4) == 0 && GameSimulation.gameCatalog.gamesReleasedCount >= 3) {
                ScratchBuffers.scratchPerkFlagsA[40] = 1;
                if (ScratchBuffers.scratchConsole96[11] > 0) {
                    ScratchBuffers.scratchPerkFlagsA[41] = 1;
                }
                if (ScratchBuffers.scratchTheme24[7] > 0) {
                    ScratchBuffers.scratchPerkFlagsA[42] = 1;
                }
                if (ScratchBuffers.scratchTheme24[5] > 0) {
                    ScratchBuffers.scratchPerkFlagsA[43] = 1;
                    ScratchBuffers.scratchPerkFlagsB[43] = ScratchBuffers.scratchThemeConsoleGrid[5][GameSimulation.randomInt(ScratchBuffers.scratchTheme24[5])];
                }
                if (ScratchBuffers.scratchTheme24[10] > 0) {
                    ScratchBuffers.scratchPerkFlagsA[44] = 1;
                    ScratchBuffers.scratchPerkFlagsB[44] = ScratchBuffers.scratchThemeConsoleGrid[10][GameSimulation.randomInt(ScratchBuffers.scratchTheme24[10])];
                }
                if (GameSimulation.perks.perkShortFlags[60] == 1) {
                    GameSimulation.perks.perkShortFlags[60] = 2;
                    GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.RANDOM_YEAR_EVENT, 60, 0);
                    randomPerkEventQueuedFlag = true;
                    if (GameSimulation.perks.perkShortFlags[46] == 1) {
                        GameSimulation.perks.perkShortFlags[46] = 2;
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.RANDOM_YEAR_EVENT, 46, 0);
                        randomPerkEventQueuedFlag = true;
                    }
                    if (GameSimulation.perks.perkShortFlags[9] > 0 && GameSimulation.perks.perkShortFlags[9] < 10) {
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.RANDOM_YEAR_EVENT, 9, GameSimulation.perks.perkShortFlags[9]);
                        GameSimulation.perks.perkShortFlags[9] = 10;
                        randomPerkEventQueuedFlag = true;
                    }
                    if (GameSimulation.perks.perkShortFlags[10] == 1) {
                        GameSimulation.perks.perkShortFlags[10] = 2;
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.RANDOM_YEAR_EVENT, 10, 0);
                        randomPerkEventQueuedFlag = true;
                    }
                    if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.FAN_SLUMP_STAGE.index] == 0 && GameSimulation.gameCatalog.gamesReleasedCount > 0 && GameSimulation.clock.weekIndex - GameSimulation.perks.perkCounterFlags[PerkCounterSlot.LAST_RELEASE_WEEK.index] > 32) {
                        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.FAN_SLUMP_STAGE.index] = GameSimulation.perks.perkCounterFlags[PerkCounterSlot.FAN_SLUMP_STAGE.index] + 1;
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.SEQUEL_FAN_MATCH, 4, 0);
                    }
                    if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.FAN_SLUMP_STAGE.index] == 1 && GameSimulation.gameCatalog.gamesReleasedCount > 0 && GameSimulation.clock.weekIndex - GameSimulation.perks.perkCounterFlags[PerkCounterSlot.LAST_RELEASE_WEEK.index] > 44) {
                        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.FAN_SLUMP_STAGE.index] = GameSimulation.perks.perkCounterFlags[PerkCounterSlot.FAN_SLUMP_STAGE.index] + 1;
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.SEQUEL_FAN_MATCH, 4, 0);
                    }
                    GameSimulation.perks.perkCounterFlags[PerkCounterSlot.WEEKLY_EVENT_TICK.index] = GameSimulation.perks.perkCounterFlags[PerkCounterSlot.WEEKLY_EVENT_TICK.index] + 1;
                    if (GameSimulation.gameCatalog.gamesReleasedCount > 4 && GameSimulation.clock.weekIndex - GameSimulation.perks.perkCounterFlags[PerkCounterSlot.LAST_RELEASE_WEEK.index] < 8 && GameSimulation.perks.perkCounterFlags[PerkCounterSlot.WEEKLY_EVENT_TICK.index] >= PerkCounterSlot.WEEKLY_EVENT_TICK_THRESHOLD) {
                        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.WEEKLY_EVENT_TICK.index] = -GameSimulation.randomInt(10);
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.RANDOM_YEAR_EVENT, 45, 0);
                    }
                    if (!randomPerkEventQueuedFlag && GameSimulation.perks.perkCounterFlags[PerkCounterSlot.MARKETING_CHAIN_STAGE.index] > 0 && GameSimulation.perks.perkCounterFlags[PerkCounterSlot.MARKETING_CHAIN_STAGE.index] <= 3) {
                        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.MARKETING_CHAIN_STAGE.index] = GameSimulation.perks.perkCounterFlags[PerkCounterSlot.MARKETING_CHAIN_STAGE.index] + 1;
                        if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.MARKETING_CHAIN_STAGE.index] == PerkCounterSlot.MARKETING_CHAIN_COMPLETE) {
                            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.YEAR_END_AWARD_CEREMONY, 1, 0);
                            yearEndAwardEventQueuedFlag = true;
                            if (!yearEndAwardEventQueuedFlag && GameSimulation.perks.perkCounterFlags[PerkCounterSlot.YEAR_END_AWARD_PROG.index] == 0 && (GameSimulation.yearEndStats.grid[1][0].points >= 100 || GameSimulation.yearEndStats.grid[1][1].points >= 100)) {
                                GameSimulation.perks.perkCounterFlags[PerkCounterSlot.YEAR_END_AWARD_PROG.index] = 1;
                                GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.YEAR_END_AWARD_CEREMONY, 15, 0);
                            }
                            if (!yearEndAwardEventQueuedFlag && GameSimulation.perks.perkCounterFlags[PerkCounterSlot.YEAR_END_AWARD_SCENARIO.index] == 0 && (GameSimulation.yearEndStats.grid[3][0].points >= 100 || GameSimulation.yearEndStats.grid[3][1].points >= 100)) {
                                GameSimulation.perks.perkCounterFlags[PerkCounterSlot.YEAR_END_AWARD_SCENARIO.index] = 1;
                                GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.YEAR_END_AWARD_CEREMONY, 16, 0);
                            }
                            if (GameSimulation.randomInt(3) == 0 && !yearEndAwardEventQueuedFlag) {
                                if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.GENRE_TREND_ACTION.index] != 0 && GameSimulation.gameMarket.genrePopularityPoints[5] >= 120) {
                                    GameSimulation.perks.perkCounterFlags[PerkCounterSlot.GENRE_TREND_ACTION.index] = 1;
                                    GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.YEAR_END_AWARD_CEREMONY, 30, 0);
                                } else if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.GENRE_TREND_SIMULATION.index] != 0 && GameSimulation.gameMarket.genrePopularityPoints[0] >= 100) {
                                    GameSimulation.perks.perkCounterFlags[PerkCounterSlot.GENRE_TREND_SIMULATION.index] = 1;
                                    GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.YEAR_END_AWARD_CEREMONY, 31, 0);
                                } else if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.GENRE_TREND_RPG.index] != 0 && GameSimulation.gameMarket.genrePopularityPoints[2] >= 50) {
                                    GameSimulation.perks.perkCounterFlags[PerkCounterSlot.GENRE_TREND_RPG.index] = 1;
                                    GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.YEAR_END_AWARD_CEREMONY, 32, 0);
                                } else if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.GENRE_TREND_STRATEGY.index] != 0 && GameSimulation.gameMarket.genrePopularityPoints[3] >= 80) {
                                    GameSimulation.perks.perkCounterFlags[PerkCounterSlot.GENRE_TREND_STRATEGY.index] = 1;
                                    GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.YEAR_END_AWARD_CEREMONY, 33, 0);
                                } else if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.GENRE_TREND_SPORTS.index] == 0 && GameSimulation.gameMarket.genrePopularityPoints[7] >= 100) {
                                    GameSimulation.perks.perkCounterFlags[PerkCounterSlot.GENRE_TREND_SPORTS.index] = 1;
                                    GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.YEAR_END_AWARD_CEREMONY, 34, 0);
                                }
                            }
                            if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.LOW_MONEY_EVENT.index] == 0 && GameSimulation.economy.moneyYenMan <= 500) {
                                GameSimulation.perks.perkCounterFlags[PerkCounterSlot.LOW_MONEY_EVENT.index] = 1;
                                GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.DEV_PERK_BONUS_MONEY, 0, 0);
                            }
                            perkShortFlagScanIndex = 0;
                            while (true) {
                                if (perkShortFlagScanIndex >= 64) {
                                    break;
                                }
                                if (!yearEndAwardEventQueuedFlag && ScratchBuffers.scratchPerkFlagsA[perkShortFlagScanIndex] == 1 && GameSimulation.perks.perkShortFlags[perkShortFlagScanIndex] == 0) {
                                    GameSimulation.perks.perkShortFlags[perkShortFlagScanIndex] = 1;
                                    GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.RANDOM_YEAR_EVENT, perkShortFlagScanIndex, ScratchBuffers.scratchPerkFlagsB[perkShortFlagScanIndex]);
                                    break;
                                }
                                perkShortFlagScanIndex++;
                            }
                        }
                    }
                    yearEndAwardEventQueuedFlag = randomPerkEventQueuedFlag;
                    if (!yearEndAwardEventQueuedFlag) {
                        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.YEAR_END_AWARD_PROG.index] = 1;
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.YEAR_END_AWARD_CEREMONY, 15, 0);
                    }
                    if (!yearEndAwardEventQueuedFlag) {
                        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.YEAR_END_AWARD_SCENARIO.index] = 1;
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.YEAR_END_AWARD_CEREMONY, 16, 0);
                    }
                    if (GameSimulation.randomInt(3) == 0) {
                        if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.GENRE_TREND_ACTION.index] != 0) {
                        }
                        if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.GENRE_TREND_SIMULATION.index] != 0) {
                        }
                        if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.GENRE_TREND_RPG.index] != 0) {
                        }
                        if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.GENRE_TREND_STRATEGY.index] != 0) {
                        }
                        if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.GENRE_TREND_SPORTS.index] == 0) {
                            GameSimulation.perks.perkCounterFlags[PerkCounterSlot.GENRE_TREND_SPORTS.index] = 1;
                            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.YEAR_END_AWARD_CEREMONY, 34, 0);
                        }
                    }
                    if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.LOW_MONEY_EVENT.index] == 0) {
                        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.LOW_MONEY_EVENT.index] = 1;
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.DEV_PERK_BONUS_MONEY, 0, 0);
                    }
                    perkShortFlagScanIndex = 0;
                    while (true) {
                        if (perkShortFlagScanIndex >= 64) {
                            break;
                        }
                        perkShortFlagScanIndex++;
                    }
                }
            }
        }
        if (GameSimulation.clock.weekTick == (GameSimulation.clock.ticksPerWeek * 70) / 100 && ((GameSimulation.clock.weekIndex / 48) + 1) % 4 == 0 && ((GameSimulation.clock.weekIndex / 4) - ((GameSimulation.clock.weekIndex / 48) * 12)) + 1 == 4 && (GameSimulation.clock.weekIndex % 4) + 1 == 3) {
            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.YEAR_END_FORECAST, 0, 0);
        }
        if (GameSimulation.clock.weekTick == (GameSimulation.clock.ticksPerWeek * 80) / 100 && ((GameSimulation.devProject.isGameOrSequel()) && GameSimulation.devProject.progress > 0 && GameSimulation.perks.playerPerkFlags.fanParade == 0)) {
            int selectedThemeInternalIndex = GameSimulation.catalog.themeInternalIndexById[GameSimulation.devProject.selectedThemeId];
            byte devCompatTierForFanParade = GameSimulation.catalog.themeConsoleCompatGrid[selectedThemeInternalIndex][GameSimulation.catalog.consoleInternalIndexById[GameSimulation.devProject.selectedConsoleId]].compatRating;
            int compatFanParadeStatDelta = 0;
            if (devCompatTierForFanParade == 1) {
                compatFanParadeStatDelta = 10;
            } else if (devCompatTierForFanParade == 2) {
                compatFanParadeStatDelta = 30;
            } else if (devCompatTierForFanParade == 3) {
                compatFanParadeStatDelta = -40;
            } else if (devCompatTierForFanParade == 4) {
                compatFanParadeStatDelta = -100;
            } else if (devCompatTierForFanParade == 5) {
                compatFanParadeStatDelta = GameSimulation.staffDevStats.stats.scenario >= 100 ? 20 : -30;
            }
            if ((GameSimulation.devProject.progress * 100) / GameSimulation.devProject.progressTarget >= 90) {
                devFanParadeStatIndex = 0;
                while (devFanParadeStatIndex < 4) {
                    if (GameSimulation.staffDevStats.stats.get(devFanParadeStatIndex) + compatFanParadeStatDelta >= 120) {
                        break;
                    } else {
                        devFanParadeStatIndex++;
                    }
                }
                devFanParadeStatIndex = -1;
                if (devFanParadeStatIndex >= 0) {
                    int fanParadeTierLevel = (GameSimulation.staffDevStats.stats.get(devFanParadeStatIndex) - 80) / 10;
                    if (fanParadeTierLevel < 5) {
                        fanParadeTierLevel = 5;
                    }
                    if (fanParadeTierLevel >= 11) {
                        fanParadeTierLevel = 11;
                        if (GameSimulation.office.specialStaffMember(SpecialStaffSlot.HOF_SALES_20M).employmentStatus == 2 && GameSimulation.randomInt(3) == 0) {
                            fanParadeTierLevel = ReleaseCutsceneState.LEGENDARY_PARADE_TIER;
                        }
                    }
                    GameSimulation.perks.playerPerkFlags.fanParade = fanParadeTierLevel;
                    GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.RELEASE_FAN_PARADE, GameSimulation.perks.playerPerkFlags.fanParade, devFanParadeStatIndex);
                }
            } else {
                if (GameSimulation.devProject.isSequel()) {
                    devFanParadeStatIndex = -1;
                    for (int fanParadeStatScanIndex = 0; fanParadeStatScanIndex < 4; fanParadeStatScanIndex++) {
                        if (GameSimulation.staffDevStats.stats.get(fanParadeStatScanIndex) + compatFanParadeStatDelta >= 80 && GameSimulation.randomInt(40) == 0) {
                            devFanParadeStatIndex = fanParadeStatScanIndex;
                        }
                    }
                    if (devFanParadeStatIndex >= 0) {
                    }
                }
                devFanParadeStatIndex = -1;
                if (devFanParadeStatIndex >= 0) {
                }
            }
        }
        GameSimulation.items.tickAnnualVisitSchedule(
                GameSimulation.clock.weekIndex, GameSimulation.clock.weekTick, GameSimulation.clock.ticksPerWeek);
        OfficeUpgradeAction.tickWeeklyPrompt();
        if (GameSimulation.clock.weekTick % 50 == 0 || GameSimulation.devProject.progressForceTickFlag == 1) {
            GameSimulation.devProject.progressForceTickFlag = 0;
            GameSimulation.unlockEligibleThemes();
            GameSimulation.announceNextConsoleUnlock();
        }
        if (((GameSimulation.clock.weekIndex / 4) - ((GameSimulation.clock.weekIndex / 48) * 12)) + 1 == 3 && (GameSimulation.clock.weekIndex % 4) + 1 == 4 && GameSimulation.clock.weekTick == GameSimulation.clock.ticksPerWeek - 1) {
            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.STAFF_SALARY_REWARD, 0, 0);
        }
        if (GameSimulation.clock.weekTick == GameSimulation.clock.ticksPerWeek - 1) {
            for (int saleSlotChartScanIndex = 0; saleSlotChartScanIndex < GameSimulation.gameCatalog.saleSlots.length; saleSlotChartScanIndex++) {
                SaleSlot chartSale = GameSimulation.gameCatalog.saleSlots[saleSlotChartScanIndex];
                if (chartSale.gameIndex >= 0 && chartSale.gameIndex != 999) {
                    int weeklyUnitsSoldThisWeek = chartSale.weeklyUnits[0];
                    int chartRankFromWeeklyUnits = weeklyUnitsSoldThisWeek < 15000 ? 31 : weeklyUnitsSoldThisWeek < 40000 ? (((40000 - weeklyUnitsSoldThisWeek) * 20) / 25000) + 10 + GameSimulation.randomInt(3) : weeklyUnitsSoldThisWeek < 55000 ? GameSimulation.randomInt(4) + 9 : weeklyUnitsSoldThisWeek < 75000 ? GameSimulation.randomInt(3) + 8 : weeklyUnitsSoldThisWeek < 90000 ? GameSimulation.randomInt(2) + 6 : weeklyUnitsSoldThisWeek < 120000 ? GameSimulation.randomInt(2) + 5 : weeklyUnitsSoldThisWeek < 160000 ? GameSimulation.randomInt(3) + 3 : weeklyUnitsSoldThisWeek < 230000 ? GameSimulation.randomInt(2) + 3 : weeklyUnitsSoldThisWeek < 310000 ? GameSimulation.randomInt(2) + 2 : 1;
                    if (chartRankFromWeeklyUnits > 31) {
                        chartRankFromWeeklyUnits = 31;
                    }
                    Game chartGame = GameSimulation.gameCatalog.games[chartSale.gameIndex];
                    if (GameSimulation.clock.weekIndex - chartGame.releaseWeek >= 0) {
                        chartSale.chartWeeks[0] = chartRankFromWeeklyUnits;
                    }
                    if (chartGame.salesChartPeakWeek == 0 || chartGame.salesChartPeakWeek > chartSale.chartWeeks[0]) {
                        chartGame.salesChartPeakWeek = chartSale.chartWeeks[0];
                    }
                    if (GameSimulation.clock.weekIndex - chartGame.releaseWeek == 0) {
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.SALES_CHART_MILESTONE, saleSlotChartScanIndex, 0);
                    }
                }
            }
        }
        if (GameSimulation.clock.weekTick % (GameSimulation.clock.ticksPerWeek / GameSimulation.clock.salesPeriodWeeks) == 0) {
            for (int releasedGameSalesScanIndex = 0; releasedGameSalesScanIndex < GameSimulation.gameCatalog.games.length; releasedGameSalesScanIndex++) {
                Game releasedGame = GameSimulation.gameCatalog.games[releasedGameSalesScanIndex];
                if (releasedGame.releaseStatus == 2) {
                    SaleSlot releasedSale = GameSimulation.gameCatalog.saleSlots[releasedGame.saleSlotIndex];
                    int salePriceForFormula = releasedSale.salePrice;
                    if (salePriceForFormula <= 0) {
                        salePriceForFormula = 1;
                    }
                    int weeklySalesBaseUnits = (((((((salePriceForFormula * salePriceForFormula) / 10) + (((releasedSale.hypePrice * 2) + salePriceForFormula) * 10)) + (releasedGame.salesUnits / 10)) * releasedGame.salesUnits) / 200) * ((GameSimulation.devProject.slots[releasedGame.genreId].cumulativeSales / 10000) + 150)) / 100;
                    int fanCountSalesMultiplierBase = (((GameSimulation.clock.weekIndex / 4) - ((GameSimulation.clock.weekIndex / 48) * 12)) + 1 < 7 || ((GameSimulation.clock.weekIndex / 4) - ((GameSimulation.clock.weekIndex / 48) * 12)) + 1 > 12) ? GameSimulation.economy.fanCount : (GameSimulation.booth.visitorCount <= 10000 ? (GameSimulation.booth.visitorCount * 100) / 10000 : GameSimulation.booth.visitorCount <= 50000 ? (((GameSimulation.booth.visitorCount - 10000) * 50) / 40000) + 100 : (((GameSimulation.booth.visitorCount - 50000) * 50) / 50000) + 150) + GameSimulation.economy.fanCount;
                    int weeklySalesAfterPricePenalty = ((fanCountSalesMultiplierBase < 300 ? (((fanCountSalesMultiplierBase + 0) * 20) / 300) + 100 : fanCountSalesMultiplierBase < 1000 ? (((fanCountSalesMultiplierBase - 300) * 40) / 700) + 120 : fanCountSalesMultiplierBase < 2000 ? (((fanCountSalesMultiplierBase - 1000) * 40) / 1000) + 140 : fanCountSalesMultiplierBase < 3000 ? (((fanCountSalesMultiplierBase - 2000) * 50) / 1000) + 180 : fanCountSalesMultiplierBase < 5000 ? (((fanCountSalesMultiplierBase - 3000) * 40) / 2000) + 230 : (((fanCountSalesMultiplierBase - 5000) * 40) / 5000) + 270) * weeklySalesBaseUnits) / 100;
                    if (releasedSale.listPrice < 25) {
                        weeklySalesAfterPricePenalty /= 25 - releasedSale.listPrice;
                    }
                    int weeklyUnitsSoldDelta = (weeklySalesAfterPricePenalty * CompanyEconomyState.monthSalesMultiplier[((GameSimulation.clock.weekIndex / 4) - ((GameSimulation.clock.weekIndex / 48) * 12)) + 0]) / 100;
                    if (weeklyUnitsSoldDelta <= 0) {
                        weeklyUnitsSoldDelta = 1;
                    }
                    releasedGame.cumulativeUnitsSold = releasedGame.cumulativeUnitsSold + weeklyUnitsSoldDelta;
                    if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.CUMULATIVE_SALES_100K.index] == 0 && releasedGame.cumulativeUnitsSold >= 100000) {
                        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.CUMULATIVE_SALES_100K.index] = 1;
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.GAME_SALES_MILESTONE, releasedGameSalesScanIndex, 4);
                    }
                    if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.CUMULATIVE_SALES_250K.index] == 0 && releasedGame.cumulativeUnitsSold >= 250000) {
                        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.CUMULATIVE_SALES_250K.index] = 1;
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.GAME_SALES_MILESTONE, releasedGameSalesScanIndex, 5);
                    }
                    if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.CUMULATIVE_SALES_500K.index] == 0 && releasedGame.cumulativeUnitsSold >= 500000) {
                        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.CUMULATIVE_SALES_500K.index] = 1;
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.GAME_SALES_MILESTONE, releasedGameSalesScanIndex, 6);
                    }
                    if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.CUMULATIVE_SALES_1M.index] == 0 && releasedGame.cumulativeUnitsSold >= 1000000) {
                        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.CUMULATIVE_SALES_1M.index] = 1;
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.GAME_SALES_MILESTONE, releasedGameSalesScanIndex, 7);
                    }
                    if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.CUMULATIVE_SALES_2M.index] == 0 && releasedGame.cumulativeUnitsSold >= 2000000) {
                        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.CUMULATIVE_SALES_2M.index] = 1;
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.GAME_SALES_MILESTONE, releasedGameSalesScanIndex, 8);
                    }
                    if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.CUMULATIVE_SALES_5M.index] == 0 && releasedGame.cumulativeUnitsSold >= 5000000) {
                        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.CUMULATIVE_SALES_5M.index] = 1;
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.GAME_SALES_MILESTONE, releasedGameSalesScanIndex, 9);
                    }
                    if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.CUMULATIVE_SALES_10M.index] == 0 && releasedGame.cumulativeUnitsSold >= 10000000) {
                        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.CUMULATIVE_SALES_10M.index] = 1;
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.GAME_SALES_MILESTONE, releasedGameSalesScanIndex, 10);
                    }
                    if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.CUMULATIVE_SALES_20M.index] == 0 && releasedGame.cumulativeUnitsSold >= 20000000) {
                        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.CUMULATIVE_SALES_20M.index] = 1;
                        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.GAME_SALES_MILESTONE, releasedGameSalesScanIndex, 11);
                    }
                    int hofEntryCount = 0;
                    if (ScratchBuffers.hallOfFameRankSortOrder == null) {
                        ScratchBuffers.hallOfFameRankSortOrder = new int[10];
                    } else {
                        ScratchBuffers.clearIntArray(ScratchBuffers.hallOfFameRankSortOrder);
                    }
                    int hofRankScanIndex = 0;
                    while (hofRankScanIndex < 10 && GameSimulation.hallOfFame.rankEntries[hofRankScanIndex].gameSlotId != -1) {
                        ScratchBuffers.hallOfFameRankSortOrder[hofEntryCount] = hofRankScanIndex;
                        hofRankScanIndex++;
                        hofEntryCount++;
                    }
                    for (int hofSortOuterIndex = 0; hofSortOuterIndex < hofEntryCount; hofSortOuterIndex++) {
                        for (int hofSortInnerIndex = hofSortOuterIndex; hofSortInnerIndex > 0 && GameSimulation.hallOfFame.rankEntries[ScratchBuffers.hallOfFameRankSortOrder[hofSortInnerIndex]].salesUnits > GameSimulation.hallOfFame.rankEntries[ScratchBuffers.hallOfFameRankSortOrder[hofSortInnerIndex - 1]].salesUnits; hofSortInnerIndex--) {
                            int hofSortSwapTemp = ScratchBuffers.hallOfFameRankSortOrder[hofSortInnerIndex - 1];
                            ScratchBuffers.hallOfFameRankSortOrder[hofSortInnerIndex - 1] = ScratchBuffers.hallOfFameRankSortOrder[hofSortInnerIndex];
                            ScratchBuffers.hallOfFameRankSortOrder[hofSortInnerIndex] = hofSortSwapTemp;
                        }
                    }
                    if (hofEntryCount == 0) {
                        GameSimulation.hallOfFame.rankEntries[0].title = releasedGame.gameTitle;
                        GameSimulation.hallOfFame.rankEntries[0].salesUnits = releasedGame.cumulativeUnitsSold;
                        GameSimulation.hallOfFame.rankEntries[0].gameSlotId = releasedGame.catalogSlotId;
                    } else {
                        int hofWriteRankIndex = -1;
                        for (int hofCatalogMatchRankIndex = 0; hofCatalogMatchRankIndex < hofEntryCount; hofCatalogMatchRankIndex++) {
                            if (GameSimulation.hallOfFame.rankEntries[ScratchBuffers.hallOfFameRankSortOrder[hofCatalogMatchRankIndex]].gameSlotId == releasedGame.catalogSlotId) {
                                hofWriteRankIndex = ScratchBuffers.hallOfFameRankSortOrder[hofCatalogMatchRankIndex];
                            }
                        }
                        if (hofWriteRankIndex == -1) {
                            hofWriteRankIndex = hofEntryCount >= 10 ? ScratchBuffers.hallOfFameRankSortOrder[9] : hofEntryCount;
                        }
                        GameSimulation.hallOfFame.rankEntries[hofWriteRankIndex].title = releasedGame.gameTitle;
                        GameSimulation.hallOfFame.rankEntries[hofWriteRankIndex].salesUnits = releasedGame.cumulativeUnitsSold;
                        GameSimulation.hallOfFame.rankEntries[hofWriteRankIndex].gameSlotId = releasedGame.catalogSlotId;
                    }
                    GameSimulation.sales.totalRevenueMan += weeklyUnitsSoldDelta;
                    if (GameSimulation.sales.saveBestSellerUnits < releasedGame.cumulativeUnitsSold) {
                        GameSimulation.gameCatalog.defaultNoReleaseGamesLabel = releasedGame.gameTitle;
                        GameSimulation.sales.saveBestSellerUnits = releasedGame.cumulativeUnitsSold;
                        if (GameSimulation.gameCatalog.gamesReleasedCount > 1 && releasedSale.flags[0] == 0) {
                            releasedSale.flags[0] = 1;
                            GameSimulation.enqueueScrollingBanner(GameSimulation.zzData.str(ZzDataStringId.RECORD_SALES_BANNER));
                        }
                    }
                    GameSimulation.gameCatalog.recentGameTitleSlotRing[0] = GameSimulation.gameCatalog.recentGameTitleSlotRing[0] + weeklyUnitsSoldDelta;
                    GameSimulation.gameCatalog.recentGameTitleSlotRing[1] = GameSimulation.gameCatalog.recentGameTitleSlotRing[1] + weeklyUnitsSoldDelta;
                    GameSimulation.gameCatalog.recentGameTitleSlotRing[2] = GameSimulation.gameCatalog.recentGameTitleSlotRing[2] + weeklyUnitsSoldDelta;
                    releasedSale.weeklyUnits[0] = weeklyUnitsSoldDelta + releasedSale.weeklyUnits[0];
                    DevProjectSlot releasedGenreSlot = GameSimulation.devProject.slots[releasedGame.genreId];
                    long weeklySalesRevenueMan = (releasedGame.cumulativeUnitsSold * (releasedGenreSlot.cumulativeSales <= 5000000 ? 700 : releasedGenreSlot.cumulativeSales <= 8500000 ? 500 : 300)) / 10000;
                    GameSimulation.economy.addMoney(weeklySalesRevenueMan - releasedGame.revenueYen, 0);
                    releasedGame.revenueYen = (int) weeklySalesRevenueMan;
                    if (releasedSale.hypePrice > 0) {
                        releasedSale.hypePrice = releasedSale.hypePrice - 1;
                    }
                    if (releasedSale.salePrice > 0 && GameSimulation.randomInt(42) != 0) {
                        releasedSale.salePrice = releasedSale.salePrice - 1;
                    }
                    if (releasedSale.salePrice < 10) {
                        releasedSale.salePrice = 10;
                    }
                    if (releasedSale.listPrice > 0) {
                        releasedSale.listPrice = releasedSale.listPrice - 1;
                        if (releasedSale.listPrice <= 0) {
                            GameSimulation.enqueueScrollingBanner(IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.GAME_DELISTED_BANNER), releasedGame.gameTitle));
                            GameSimulation.enqueueScrollingBanner(IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.TOTAL_UNITS_SOLD_BANNER), GameSimulation.formatNumberWithCommas(releasedGame.cumulativeUnitsSold)));
                            releasedSale.endCooldownWeeks = 0;
                            releasedGame.releaseStatus = 3;
                        }
                    }
                } else if (releasedGame.releaseStatus == 3) {
                    SaleSlot saleEndSlot = GameSimulation.gameCatalog.saleSlots[releasedGame.saleSlotIndex];
                    saleEndSlot.endCooldownWeeks = saleEndSlot.endCooldownWeeks + 1;
                    if (saleEndSlot.endCooldownWeeks > 10) {
                        saleEndSlot.endCooldownWeeks = 0;
                        if (GameSimulation.projectBanner.pages[GameSimulation.projectBanner.selectedPage].entryKind == 1 && GameSimulation.gameCatalog.saleSlots[GameSimulation.projectBanner.pages[GameSimulation.projectBanner.selectedPage].saleSlotIndex].gameIndex == releasedGameSalesScanIndex) {
                            GameSimulation.projectBanner.selectedPage = 0;
                        }
                        saleEndSlot.gameIndex = -1;
                        releasedGame.saleSlotIndex = -1;
                        releasedGame.releaseStatus = 4;
                    }
                }
            }
            if (GameSimulation.sequelSales.trackingPhase == 2) {
                int sequelSalesFormulaBase = ((((((GameSimulation.sequelSales.hypeDecay * GameSimulation.sequelSales.baselineUnits) / 10) + (((GameSimulation.sequelSales.reviewBoost * 2) + GameSimulation.sequelSales.hypeDecay) * 10)) + GameSimulation.sequelSales.baselineUnits) * GameSimulation.sequelSales.baselineUnits) / 200) + 100;
                if (GameSimulation.sequelSales.cooldownWeeks < 25) {
                    sequelSalesFormulaBase /= 25 - GameSimulation.sequelSales.cooldownWeeks;
                }
                int sequelWeeklySalesUnits = (sequelSalesFormulaBase * (GameSimulation.economy.fanCount < 300 ? (((GameSimulation.economy.fanCount + 0) * 20) / 300) + 100 : GameSimulation.economy.fanCount < 1000 ? (((GameSimulation.economy.fanCount - 300) * 40) / 700) + 120 : GameSimulation.economy.fanCount < 2000 ? (((GameSimulation.economy.fanCount - 1000) * 100) / 1000) + 140 : GameSimulation.economy.fanCount < 3000 ? (((GameSimulation.economy.fanCount - 2000) * 150) / 1000) + 200 : GameSimulation.economy.fanCount < 5000 ? (((GameSimulation.economy.fanCount - 3000) * 200) / 2000) + 250 : (((GameSimulation.economy.fanCount - 5000) * 250) / 5000) + 300)) / 100;
                if ((GameSimulation.sequelSales.targetUnits * 110) / 100 < GameSimulation.devProject.slots[GameSimulation.devProject.slotByReleaseIndex[GameSimulation.sequelSales.slotLookupGenreId]].cumulativeSales) {
                    sequelWeeklySalesUnits = 0;
                } else if (GameSimulation.sequelSales.targetUnits < GameSimulation.devProject.slots[GameSimulation.devProject.slotByReleaseIndex[GameSimulation.sequelSales.slotLookupGenreId]].cumulativeSales) {
                    sequelWeeklySalesUnits = GameSimulation.randomInt(30) + ((GameSimulation.sequelSales.reviewBoost + GameSimulation.sequelSales.hypeDecay) * 2);
                } else if (GameSimulation.sequelSales.targetUnits * 80 < GameSimulation.devProject.slots[GameSimulation.devProject.slotByReleaseIndex[GameSimulation.sequelSales.slotLookupGenreId]].cumulativeSales) {
                    sequelWeeklySalesUnits = (sequelWeeklySalesUnits * 50) / 100;
                }
                int sequelWeeklyUnitsDelta = (sequelWeeklySalesUnits * CompanyEconomyState.monthSalesMultiplier[((GameSimulation.clock.weekIndex / 4) - ((GameSimulation.clock.weekIndex / 48) * 12)) + 0]) / 100;
                if (sequelWeeklyUnitsDelta <= 0) {
                    sequelWeeklyUnitsDelta = 1;
                }
                int sequelProjectSlotIndex = GameSimulation.devProject.slotByReleaseIndex[GameSimulation.sequelSales.slotLookupGenreId];
                GameSimulation.devProject.slots[sequelProjectSlotIndex].cumulativeSales = GameSimulation.devProject.slots[sequelProjectSlotIndex].cumulativeSales + sequelWeeklyUnitsDelta;
                GameSimulation.gameCatalog.saleSlots[GameSimulation.sequelSales.chartSlotIndex].weeklyUnits[0] = sequelWeeklyUnitsDelta + GameSimulation.gameCatalog.saleSlots[GameSimulation.sequelSales.chartSlotIndex].weeklyUnits[0];
                long sequelSalesRevenueMan = (GameSimulation.devProject.slots[GameSimulation.devProject.slotByReleaseIndex[GameSimulation.sequelSales.slotLookupGenreId]].cumulativeSales * 120) / 10000;
                GameSimulation.economy.addMoney(sequelSalesRevenueMan - GameSimulation.sequelSales.revenuePaidMan, 0);
                GameSimulation.sequelSales.revenuePaidMan = (int) sequelSalesRevenueMan;
                if (GameSimulation.sequelSales.reviewBoost > 0) {
                    GameSimulation.sequelSales.reviewBoost--;
                }
                if (GameSimulation.sequelSales.hypeDecay > 20 && GameSimulation.randomInt(42) != 0) {
                    GameSimulation.sequelSales.hypeDecay--;
                }
                if (GameSimulation.sequelSales.hypeDecay < 20) {
                    GameSimulation.sequelSales.hypeDecay = 20;
                }
                if (GameSimulation.sequelSales.cooldownWeeks > 10) {
                    GameSimulation.sequelSales.cooldownWeeks--;
                }
            }
        }
        GameSimulation.devProject.statGainStreakCount = 0;
        if (GameSimulation.devProject.progress > 0) {
            if (GameSimulation.perks.playerPerkFlags.highStatUnlock == 0 && GameSimulation.devProject.isGame()) {
                int highStatCategoryCount = 0;
                int[] highStatCategoryIds = new int[4];
                int highStatCategoryScanIndex = 0;
                while (highStatCategoryScanIndex < 4) {
                    if (GameSimulation.staffDevStats.stats.get(highStatCategoryScanIndex) >= 50) {
                        highStatCategoryWriteIndex = highStatCategoryCount + 1;
                        highStatCategoryIds[highStatCategoryCount] = highStatCategoryScanIndex;
                    } else {
                        highStatCategoryWriteIndex = highStatCategoryCount;
                    }
                    highStatCategoryScanIndex++;
                    highStatCategoryCount = highStatCategoryWriteIndex;
                }
                if (highStatCategoryCount > 0) {
                    GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.HIGH_STAT_PERK_UNLOCK, highStatCategoryIds[GameSimulation.randomInt(highStatCategoryCount)], 0);
                    GameSimulation.perks.playerPerkFlags.highStatUnlock = 1;
                }
            }
            GameSimulation.staffDevStats.devRandomEventCooldowns[0] = GameSimulation.staffDevStats.devRandomEventCooldowns[0] + 1;
            if (GameSimulation.staffDevStats.devRandomEventCooldowns[0] > GameSimulation.clock.ticksPerWeek * 48) {
                GameSimulation.staffDevStats.devRandomEventCooldowns[0] = GameSimulation.clock.ticksPerWeek * 48;
            }
            GameSimulation.staffDevStats.devRandomEventCooldowns[1] = GameSimulation.staffDevStats.devRandomEventCooldowns[1] + 1;
            GameSimulation.staffDevStats.devRandomEventCooldowns[2] = GameSimulation.staffDevStats.devRandomEventCooldowns[2] + 1;
            GameSimulation.staffDevStats.devRandomEventCooldowns[3] = GameSimulation.staffDevStats.devRandomEventCooldowns[3] + 1;
            if (GameSimulation.staffDevStats.devRandomEventCooldowns[3] >= GameSimulation.clock.ticksPerWeek * 7) {
                GameSimulation.staffDevStats.devRandomEventCooldowns[3] = -GameSimulation.randomInt(5);
                if ((GameSimulation.devProject.progress * 100) / GameSimulation.devProject.progressTarget >= 20) {
                    int devRandomPerkRoll = GameSimulation.randomInt(100);
                    if (GameSimulation.randomInt(2) == 0) {
                        if (GameSimulation.perks.playerPerkFlags.devCutsceneA == 0) {
                            if (devRandomPerkRoll <= 15) {
                                if (GameSimulation.devProject.isAtMostConsole() && GameSimulation.gameCatalog.gamesReleasedCount >= 5) {
                                    GameSimulation.perks.playerPerkFlags.devCutsceneA = 1;
                                    StaffDevStatsState.StaffProjectStat.FUN.addClamped(-10, 0, 100);
                                }
                            } else if (devRandomPerkRoll <= 25 && GameSimulation.gameCatalog.gamesReleasedCount >= 10) {
                                GameSimulation.perks.playerPerkFlags.devCutsceneA = 2;
                                for (int coreStatDrainIndex = 0; coreStatDrainIndex < 4; coreStatDrainIndex++) {
                                    GameSimulation.staffDevStats.stats.set(coreStatDrainIndex, (GameSimulation.staffDevStats.stats.get(coreStatDrainIndex) * (70 - GameSimulation.randomInt(10))) / 100);
                                }
                            }
                            if (GameSimulation.perks.playerPerkFlags.devCutsceneA > 0) {
                                GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.CONSOLE_DEV_CUTSCENE, 7, GameSimulation.perks.playerPerkFlags.devCutsceneA);
                            }
                        }
                    } else if (GameSimulation.perks.playerPerkFlags.devCutsceneB == 0) {
                        if (devRandomPerkRoll <= 15) {
                            if (GameSimulation.staffDevStats.stats.prog > 80 && GameSimulation.gameCatalog.gamesReleasedCount >= 5) {
                                if (GameSimulation.devProject.slots[GameSimulation.devProject.selectedGenreId].genreLevel >= 3 && GameSimulation.devProject.slots[GameSimulation.devProject.selectedGenreId].genreLevel <= 6 && GameSimulation.randomInt(100) <= 90) {
                                    GameSimulation.perks.playerPerkFlags.devCutsceneB = 1;
                                } else if (GameSimulation.devProject.slots[GameSimulation.devProject.selectedGenreId].genreLevel >= 7 && GameSimulation.randomInt(100) <= 90) {
                                    GameSimulation.perks.playerPerkFlags.devCutsceneB = 1;
                                }
                            }
                        } else if (devRandomPerkRoll <= 25) {
                            if (GameSimulation.gameCatalog.gamesReleasedCount >= 8 && GameSimulation.staffDevStats.stats.prog > 50) {
                                GameSimulation.perks.playerPerkFlags.devCutsceneB = 2;
                                StaffDevStatsState.StaffProjectStat.FUN.addClamped(20);
                                StaffDevStatsState.StaffProjectStat.FANS.addClamped(10);
                            }
                        } else if (devRandomPerkRoll <= 33 && GameSimulation.staffDevStats.stats.prog > 30 && GameSimulation.devProject.isGameOrInactive() && GameSimulation.gameCatalog.gamesReleasedCount >= 5) {
                            GameSimulation.perks.playerPerkFlags.devCutsceneB = 3;
                            for (int lowStatBoostIndex = 0; lowStatBoostIndex < 4; lowStatBoostIndex++) {
                                if (GameSimulation.staffDevStats.stats.get(lowStatBoostIndex) < 30) {
                                    GameSimulation.staffDevStats.stats.set(lowStatBoostIndex, GameSimulation.staffDevStats.stats.get(lowStatBoostIndex) + GameSimulation.randomInt(5) + 10);
                                } else {
                                    GameSimulation.staffDevStats.stats.set(lowStatBoostIndex, (GameSimulation.staffDevStats.stats.get(lowStatBoostIndex) * (GameSimulation.randomInt(30) + 115)) / 100);
                                }
                            }
                        }
                        if (GameSimulation.perks.playerPerkFlags.devCutsceneB > 0) {
                            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.CONSOLE_DEV_CUTSCENE, 8, GameSimulation.perks.playerPerkFlags.devCutsceneB);
                        }
                    }
                }
            }
        }
        if (GameSimulation.gameCatalog.gamesReleasedCount >= 3 && GameSimulation.devProject.progress > 0 && (GameSimulation.devProject.progress * 100) / GameSimulation.devProject.progressTarget >= 20 && (GameSimulation.devProject.progress * 100) / GameSimulation.devProject.progressTarget < 90) {
            GameSimulation.perks.perkCounterFlags[PerkCounterSlot.DEV_BURNOUT_ROLL.index] = GameSimulation.perks.perkCounterFlags[PerkCounterSlot.DEV_BURNOUT_ROLL.index] + 1;
            if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.DEV_BURNOUT_ROLL.index] > GameSimulation.clock.ticksPerWeek * PerkCounterSlot.DEV_BURNOUT_ROLL_WEEK_FACTOR && GameSimulation.randomInt(3) == 0) {
                GameSimulation.perks.perkCounterFlags[PerkCounterSlot.DEV_BURNOUT_ROLL.index] = 0;
                if (GameSimulation.perks.isDevBurnoutInactive()) {
                    GameSimulation.perks.armDevBurnout();
                }
                GameSimulation.perks.perkCounterFlags[PerkCounterSlot.DEV_BURNOUT_EVENT_DELAY.index] = 1;
            }
        }
        if (GameSimulation.perks.isDevBurnoutEventDelayActive()) {
            GameSimulation.perks.perkCounterFlags[PerkCounterSlot.DEV_BURNOUT_EVENT_DELAY.index] = GameSimulation.perks.perkCounterFlags[PerkCounterSlot.DEV_BURNOUT_EVENT_DELAY.index] + 1;
            if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.DEV_BURNOUT_EVENT_DELAY.index] > PerkCounterSlot.DEV_BURNOUT_EVENT_DELAY_TICKS) {
                GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.CONSOLE_DEV_ANNOUNCE, 0, 0);
            }
        }
    }
}
