package game;

import runtime.ScratchBuffers;

/** Release/sales phase init actions (phase action 9). */
final class ReleaseSalesInitPhaseAction {

    private ReleaseSalesInitPhaseAction() {
    }

    static void run(GameSimulation sim) {
        Game currentGame = GameSimulation.gameCatalog.games[GameSimulation.gameCatalog.currentGameIndex];
        DevProjectSlot selectedGenreSlot = GameSimulation.devProject.slots[GameSimulation.devProject.selectedGenreId];
        ThemeDefinition selectedTheme = GameSimulation.catalog.themeDefinitions[GameSimulation.devProject.selectedThemeId];
        ConsoleDefinition selectedConsole = GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId];
        int releaseCompatFlatSalesBonus = 0;
        int releaseCompatPercentSalesDelta = 0;
        int saleChartWeekClearIndex;
        int saleSlotFlagClearIndex;
        int reviewSalesBoostPoints;
        for (int releasedDevPointCopyIndex = 0; releasedDevPointCopyIndex < 5; releasedDevPointCopyIndex++) {
            currentGame.devPoints[releasedDevPointCopyIndex] = GameSimulation.staffDevStats.stats.get(releasedDevPointCopyIndex);
        }
        for (int saleSlotStaleScanIndex = 0; saleSlotStaleScanIndex < GameSimulation.gameCatalog.saleSlots.length; saleSlotStaleScanIndex++) {
            if (GameSimulation.gameCatalog.saleSlots[saleSlotStaleScanIndex].gameIndex == 999 && GameSimulation.sequelSales.chartSlotIndex != saleSlotStaleScanIndex) {
                GameSimulation.gameCatalog.saleSlots[saleSlotStaleScanIndex].gameIndex = -1;
            }
        }
        int freeSaleSlotIndex = 0;
        while (true) {
            if (freeSaleSlotIndex >= GameSimulation.gameCatalog.saleSlots.length) {
                freeSaleSlotIndex = -1;
                break;
            } else if (GameSimulation.gameCatalog.saleSlots[freeSaleSlotIndex].gameIndex == -1) {
                break;
            } else {
                freeSaleSlotIndex++;
            }
        }
        SaleSlot freeSaleSlot = GameSimulation.gameCatalog.saleSlots[freeSaleSlotIndex];
        GameSimulation.devProject.progress = 0;
        GameSimulation.devProject.setTypeGame();
        if (GameSimulation.sequelSales.sourceGameIndex == -1) {
            currentGame.platformDevPointsSpent = 0;
            currentGame.dexTitle = currentGame.gameTitle;
            currentGame.platformGamesReleasedCount = GameSimulation.gameCatalog.currentGameIndex;
            currentGame.sequelUsedFlag = 0;
        } else {
            Game sequelSourceGame = GameSimulation.gameCatalog.games[GameSimulation.sequelSales.sourceGameIndex];
            currentGame.platformDevPointsSpent = sequelSourceGame.platformDevPointsSpent + 1;
            currentGame.dexTitle = sequelSourceGame.dexTitle;
            currentGame.platformGamesReleasedCount = GameSimulation.sequelSales.sourceGameIndex;
            sequelSourceGame.sequelUsedFlag = 1;
            currentGame.sequelUsedFlag = 0;
        }
        currentGame.releaseStatus = 1;
        currentGame.releaseWeek = GameSimulation.clock.weekIndex + 1;
        currentGame.cumulativeUnitsSold = 0;
        currentGame.revenueYen = 0;
        currentGame.devCost = GameSimulation.devProject.currentBudgetMan;
        currentGame.salesChartPeakWeek = 0;
        currentGame.genreId = GameSimulation.devProject.selectedGenreId;
        currentGame.snapshotTitle = selectedGenreSlot.title;
        currentGame.hardSpriteIndex = selectedGenreSlot.hardSpriteIndex;
        currentGame.themeId = GameSimulation.devProject.selectedThemeId;
        currentGame.consoleId = GameSimulation.devProject.selectedConsoleId;
        currentGame.catalogSlotId = GameSimulation.devProject.teamSize;
        ScratchBuffers.clearIntArray(GameSimulation.devProject.consoleMilestoneFlag);
        int themeInternalIndex = GameSimulation.catalog.themeInternalIndexById[currentGame.themeId];
        int consoleInternalIndex = GameSimulation.catalog.consoleInternalIndexById[currentGame.consoleId];
        byte releaseCompatTier = GameSimulation.catalog.themeConsoleCompatGrid[themeInternalIndex][consoleInternalIndex].compatRating;
        currentGame.salesUnits = 0;
        int releaseThemeConsoleSalesBase = ((selectedTheme.statPoints * 50) / 50) + 0 + ((selectedConsole.statPoints * 50) / 50) + ((selectedTheme.salesPoints * 30) / 50) + ((selectedConsole.salesPoints * 30) / 50);
        currentGame.salesUnits = releaseThemeConsoleSalesBase + currentGame.salesUnits;
        int themePopularitySalesBonus = GameSimulation.economy.themePopularity + 0;
        currentGame.salesUnits = themePopularitySalesBonus + currentGame.salesUnits;
        int progStat = StaffDevStatsState.StaffCoreStat.PROG.get();
        int scenarioStat = StaffDevStatsState.StaffCoreStat.SCENARIO.get();
        int graphStat = StaffDevStatsState.StaffCoreStat.GRAPH.get();
        int soundStat = StaffDevStatsState.StaffCoreStat.SOUND.get();
        int releaseSalesStatWeightSum = progStat < 100 ? ((progStat * 45) / 100) + 0 : progStat < 200 ? ((progStat - 100) / 4) + 45 + 0 : progStat < 500 ? ((progStat - 200) / 15) + 70 + 0 : ((progStat - 500) / 50) + 90 + 0;
        releaseSalesStatWeightSum = scenarioStat < 100 ? releaseSalesStatWeightSum + ((scenarioStat * 45) / 100) : scenarioStat < 200 ? releaseSalesStatWeightSum + ((scenarioStat - 100) / 4) + 45 : scenarioStat < 500 ? releaseSalesStatWeightSum + ((scenarioStat - 200) / 15) + 70 : releaseSalesStatWeightSum + ((scenarioStat - 500) / 50) + 90;
        releaseSalesStatWeightSum = graphStat < 100 ? releaseSalesStatWeightSum + ((graphStat * 25) / 100) : graphStat < 200 ? releaseSalesStatWeightSum + ((graphStat - 100) / 10) + 25 : graphStat < 500 ? releaseSalesStatWeightSum + ((graphStat - 200) / 30) + 35 : releaseSalesStatWeightSum + ((graphStat - 500) / 100) + 45;
        releaseSalesStatWeightSum = soundStat < 100 ? releaseSalesStatWeightSum + ((soundStat * 25) / 100) : soundStat < 200 ? releaseSalesStatWeightSum + ((soundStat - 100) / 10) + 25 : soundStat < 500 ? releaseSalesStatWeightSum + ((soundStat - 200) / 30) + 35 : releaseSalesStatWeightSum + ((soundStat - 500) / 100) + 45;
        currentGame.salesUnits = releaseSalesStatWeightSum + currentGame.salesUnits;
        if (progStat > 50) {
            currentGame.salesUnits = (currentGame.salesUnits * 120) / 100;
        }
        if (progStat > 100) {
            currentGame.salesUnits = (currentGame.salesUnits * 108) / 100;
        }
        if (scenarioStat > 60 && progStat < (scenarioStat * 75) / 100) {
            currentGame.salesUnits = (currentGame.salesUnits * 65) / 100;
        }
        if (releaseCompatTier != 0) {
            if (releaseCompatTier == 1) {
                releaseCompatFlatSalesBonus = 15;
                releaseCompatPercentSalesDelta = 25;
            } else if (releaseCompatTier == 2) {
                releaseCompatFlatSalesBonus = 20;
                releaseCompatPercentSalesDelta = 50;
            } else if (releaseCompatTier == 3) {
                if (GameSimulation.randomInt(4) <= 2) {
                    releaseCompatPercentSalesDelta = -20;
                    releaseCompatFlatSalesBonus = 0;
                }
            } else if (releaseCompatTier == 4) {
                if (GameSimulation.randomInt(4) == 0) {
                    releaseCompatPercentSalesDelta = -60;
                    releaseCompatFlatSalesBonus = 0;
                } else {
                    releaseCompatPercentSalesDelta = -40;
                    releaseCompatFlatSalesBonus = 0;
                }
            } else if (releaseCompatTier == 5) {
                if (currentGame.devPoints[1] < 30) {
                    releaseCompatFlatSalesBonus = 10;
                    releaseCompatPercentSalesDelta = GameSimulation.randomInt(3) == 0 ? 25 : -10;
                } else if (currentGame.devPoints[1] >= 80) {
                    int compatTier5SalesRoll = GameSimulation.randomInt(3);
                    if (compatTier5SalesRoll == 0) {
                        releaseCompatPercentSalesDelta = 35;
                        releaseCompatFlatSalesBonus = 0;
                    } else if (compatTier5SalesRoll == 1) {
                        releaseCompatPercentSalesDelta = 10;
                        releaseCompatFlatSalesBonus = 0;
                    } else {
                        releaseCompatPercentSalesDelta = -15;
                        releaseCompatFlatSalesBonus = 0;
                    }
                } else if (GameSimulation.randomInt(3) == 0) {
                    releaseCompatPercentSalesDelta = 30;
                    releaseCompatFlatSalesBonus = 0;
                } else {
                    releaseCompatPercentSalesDelta = -15;
                    releaseCompatFlatSalesBonus = 0;
                }
            }
            currentGame.salesUnits = releaseCompatFlatSalesBonus + currentGame.salesUnits;
            currentGame.salesUnits = ((releaseCompatPercentSalesDelta * 100) / 100) + currentGame.salesUnits;
            if (GameSimulation.perks.playerPerkFlags.devCutsceneA == 1) {
                currentGame.salesUnits = (currentGame.salesUnits * 50) / 100;
            }
            if (GameSimulation.perks.playerPerkFlags.devCutsceneB != 1) {
                currentGame.salesUnits = (currentGame.salesUnits * 130) / 100;
            } else if (GameSimulation.perks.playerPerkFlags.devCutsceneB == 2) {
                currentGame.salesUnits = (currentGame.salesUnits * 118) / 100;
            }
            if (GameSimulation.catalog.selectedDirectorIndex == 1) {
                if (GameSimulation.randomInt(3) == 0) {
                    currentGame.salesUnits = (currentGame.salesUnits * 70) / 100;
                } else {
                    currentGame.salesUnits = (currentGame.salesUnits * 50) / 100;
                }
            }
            if (currentGame.salesUnits <= 0) {
                currentGame.salesUnits = 1;
            }
            sim.runGamePhaseAction(10, 0);
            selectedGenreSlot.genreStatPoints = selectedGenreSlot.genreStatPoints + (currentGame.reviewTotal / 6);
            if (selectedGenreSlot.genreStatPoints > 50) {
                selectedGenreSlot.genreStatPoints = 50;
            }
            selectedTheme.statPoints = selectedTheme.statPoints + (currentGame.reviewTotal / 15);
            if (selectedTheme.statPoints > 80) {
                selectedTheme.statPoints = 80;
            }
            selectedConsole.statPoints = selectedConsole.statPoints + (currentGame.reviewTotal / 15);
            if (selectedConsole.statPoints > 80) {
                selectedConsole.statPoints = 80;
            }
            int releaseReviewTotalPoints = currentGame.reviewTotal;
            reviewSalesBoostPoints = releaseReviewTotalPoints < 36 ? releaseReviewTotalPoints * 4 : releaseReviewTotalPoints >= 32 ? releaseReviewTotalPoints * 3 : releaseReviewTotalPoints * 2;
            currentGame.salesUnits = reviewSalesBoostPoints + currentGame.salesUnits;
            if (GameSimulation.gameCatalog.gamesReleasedCount != 0) {
                currentGame.salesUnits = (currentGame.salesUnits * 70) / 100;
            } else if (GameSimulation.gameCatalog.gamesReleasedCount == 1) {
                currentGame.salesUnits = (currentGame.salesUnits * 90) / 100;
            } else if (GameSimulation.gameCatalog.gamesReleasedCount == 2) {
                currentGame.salesUnits = (currentGame.salesUnits * 110) / 100;
            }
            if (GameSimulation.gameCatalog.gamesReleasedCount < 5) {
                currentGame.salesUnits = currentGame.salesUnits + (GameSimulation.gameCatalog.gamesReleasedCount * 5);
            }
            if (currentGame.salesUnits < 300 && GameSimulation.randomInt(4) == 0) {
                currentGame.salesUnits = (currentGame.salesUnits * 133) / 100;
            }
            currentGame.saleSlotIndex = freeSaleSlotIndex;
            freeSaleSlot.gameIndex = GameSimulation.gameCatalog.currentGameIndex;
            freeSaleSlot.endCooldownWeeks = 0;
            for (saleChartWeekClearIndex = 0; saleChartWeekClearIndex < freeSaleSlot.weeklyUnits.length; saleChartWeekClearIndex++) {
                freeSaleSlot.weeklyUnits[saleChartWeekClearIndex] = 0;
                freeSaleSlot.chartWeeks[saleChartWeekClearIndex] = 0;
            }
            for (saleSlotFlagClearIndex = 0; saleSlotFlagClearIndex < freeSaleSlot.flags.length; saleSlotFlagClearIndex++) {
                freeSaleSlot.flags[saleSlotFlagClearIndex] = 0;
            }
            int releaseHypeFlagRoll = GameSimulation.randomInt(100);
            freeSaleSlot.flags[1] = -1;
            if (currentGame.devPoints[4] > 3 && GameSimulation.gameCatalog.gamesReleasedCount > 1) {
                if (currentGame.devPoints[4] > 10) {
                    if (releaseHypeFlagRoll <= 2) {
                        freeSaleSlot.flags[1] = 1;
                    } else if (releaseHypeFlagRoll <= 12) {
                        freeSaleSlot.flags[1] = 0;
                    }
                } else if (currentGame.devPoints[4] <= 20) {
                    if (releaseHypeFlagRoll <= 7) {
                        freeSaleSlot.flags[1] = 1;
                    } else if (releaseHypeFlagRoll <= 22) {
                        freeSaleSlot.flags[1] = 0;
                    }
                } else if (releaseHypeFlagRoll <= 30) {
                    freeSaleSlot.flags[1] = 1;
                } else if (releaseHypeFlagRoll <= 50) {
                    freeSaleSlot.flags[1] = 0;
                }
            }
            GameSimulation.perks.perkCounterFlags[PerkCounterSlot.RELEASE_HYPE_FLAG.index] = 0;
            if (currentGame.reviewTotal > 4) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 60) / 10;
            } else if (currentGame.reviewTotal <= 8) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 60) / 10;
            } else if (currentGame.reviewTotal <= 12) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 65) / 10;
            } else if (currentGame.reviewTotal <= 16) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 70) / 10;
            } else if (currentGame.reviewTotal <= 20) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 75) / 10;
            } else if (currentGame.reviewTotal <= 24) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 80) / 10;
            } else if (currentGame.reviewTotal <= 28) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 85) / 10;
            } else if (currentGame.reviewTotal <= 30) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 90) / 10;
            } else if (currentGame.reviewTotal <= 32) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 100) / 10;
            } else if (currentGame.reviewTotal <= 34) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 105) / 10;
            } else if (currentGame.reviewTotal <= 36) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 110) / 10;
            } else if (currentGame.reviewTotal <= 37) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 115) / 10;
            } else if (currentGame.reviewTotal <= 40) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 120) / 10;
            }
            freeSaleSlot.hypePrice = (freeSaleSlot.listPrice * 7) / 10;
            freeSaleSlot.salePrice = freeSaleSlot.listPrice - 30;
            if (freeSaleSlot.salePrice < 0) {
                freeSaleSlot.salePrice = 0;
            }
            GameSimulation.randomInt(100);
            int reviewQuoteBaseStringId = releaseHypeFlagRoll;
            for (int reviewQuoteCategoryIndex = 0; reviewQuoteCategoryIndex < 4; reviewQuoteCategoryIndex++) {
                if (GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].score <= 1) {
                    reviewQuoteBaseStringId = 1200;
                } else if (GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].score <= 3) {
                    reviewQuoteBaseStringId = 1210;
                } else if (GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].score <= 4) {
                    reviewQuoteBaseStringId = 1220;
                } else if (GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].score <= 5) {
                    reviewQuoteBaseStringId = 1230;
                } else if (GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].score <= 6) {
                    reviewQuoteBaseStringId = 1240;
                } else if (GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].score <= 7) {
                    reviewQuoteBaseStringId = 1250;
                } else if (GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].score <= 8) {
                    reviewQuoteBaseStringId = 1260;
                } else if (GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].score <= 9) {
                    reviewQuoteBaseStringId = 1270;
                } else if (GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].score == 10) {
                    reviewQuoteBaseStringId = 1280;
                }
                GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].quoteLine = GameSimulation.zzData.strings[GameSimulation.randomInt(9) + reviewQuoteBaseStringId];
            }
        } else {
            if (GameSimulation.perks.playerPerkFlags.devCutsceneA == 1) {
                currentGame.salesUnits = (currentGame.salesUnits * 50) / 100;
            }
            if (GameSimulation.perks.playerPerkFlags.devCutsceneB != 1) {
                currentGame.salesUnits = (currentGame.salesUnits * 130) / 100;
            } else if (GameSimulation.perks.playerPerkFlags.devCutsceneB == 2) {
                currentGame.salesUnits = (currentGame.salesUnits * 118) / 100;
            }
            if (GameSimulation.catalog.selectedDirectorIndex == 1) {
                if (GameSimulation.randomInt(3) == 0) {
                    currentGame.salesUnits = (currentGame.salesUnits * 70) / 100;
                } else {
                    currentGame.salesUnits = (currentGame.salesUnits * 50) / 100;
                }
            }
            if (currentGame.salesUnits <= 0) {
                currentGame.salesUnits = 1;
            }
            sim.runGamePhaseAction(10, 0);
            selectedGenreSlot.genreStatPoints = selectedGenreSlot.genreStatPoints + (currentGame.reviewTotal / 6);
            if (selectedGenreSlot.genreStatPoints > 50) {
                selectedGenreSlot.genreStatPoints = 50;
            }
            selectedTheme.statPoints = selectedTheme.statPoints + (currentGame.reviewTotal / 15);
            if (selectedTheme.statPoints > 80) {
                selectedTheme.statPoints = 80;
            }
            selectedConsole.statPoints = selectedConsole.statPoints + (currentGame.reviewTotal / 15);
            if (selectedConsole.statPoints > 80) {
                selectedConsole.statPoints = 80;
            }
            int releaseReviewTotalPoints = currentGame.reviewTotal;
            reviewSalesBoostPoints = releaseReviewTotalPoints < 36 ? releaseReviewTotalPoints * 4 : releaseReviewTotalPoints >= 32 ? releaseReviewTotalPoints * 3 : releaseReviewTotalPoints * 2;
            currentGame.salesUnits = reviewSalesBoostPoints + currentGame.salesUnits;
            if (GameSimulation.gameCatalog.gamesReleasedCount != 0) {
                currentGame.salesUnits = (currentGame.salesUnits * 70) / 100;
            } else if (GameSimulation.gameCatalog.gamesReleasedCount == 1) {
                currentGame.salesUnits = (currentGame.salesUnits * 90) / 100;
            } else if (GameSimulation.gameCatalog.gamesReleasedCount == 2) {
                currentGame.salesUnits = (currentGame.salesUnits * 110) / 100;
            }
            if (GameSimulation.gameCatalog.gamesReleasedCount < 5) {
                currentGame.salesUnits = currentGame.salesUnits + (GameSimulation.gameCatalog.gamesReleasedCount * 5);
            }
            if (currentGame.salesUnits < 300 && GameSimulation.randomInt(4) == 0) {
                currentGame.salesUnits = (currentGame.salesUnits * 133) / 100;
            }
            currentGame.saleSlotIndex = freeSaleSlotIndex;
            freeSaleSlot.gameIndex = GameSimulation.gameCatalog.currentGameIndex;
            freeSaleSlot.endCooldownWeeks = 0;
            for (saleChartWeekClearIndex = 0; saleChartWeekClearIndex < freeSaleSlot.weeklyUnits.length; saleChartWeekClearIndex++) {
                freeSaleSlot.weeklyUnits[saleChartWeekClearIndex] = 0;
                freeSaleSlot.chartWeeks[saleChartWeekClearIndex] = 0;
            }
            for (saleSlotFlagClearIndex = 0; saleSlotFlagClearIndex < freeSaleSlot.flags.length; saleSlotFlagClearIndex++) {
                freeSaleSlot.flags[saleSlotFlagClearIndex] = 0;
            }
            int releaseHypeFlagRoll = GameSimulation.randomInt(100);
            freeSaleSlot.flags[1] = -1;
            if (currentGame.devPoints[4] > 3 && GameSimulation.gameCatalog.gamesReleasedCount > 1) {
                if (currentGame.devPoints[4] > 10) {
                    if (releaseHypeFlagRoll <= 2) {
                        freeSaleSlot.flags[1] = 1;
                    } else if (releaseHypeFlagRoll <= 12) {
                        freeSaleSlot.flags[1] = 0;
                    }
                } else if (currentGame.devPoints[4] <= 20) {
                    if (releaseHypeFlagRoll <= 7) {
                        freeSaleSlot.flags[1] = 1;
                    } else if (releaseHypeFlagRoll <= 22) {
                        freeSaleSlot.flags[1] = 0;
                    }
                } else if (releaseHypeFlagRoll <= 30) {
                    freeSaleSlot.flags[1] = 1;
                } else if (releaseHypeFlagRoll <= 50) {
                    freeSaleSlot.flags[1] = 0;
                }
            }
            GameSimulation.perks.perkCounterFlags[PerkCounterSlot.RELEASE_HYPE_FLAG.index] = 0;
            if (currentGame.reviewTotal > 4) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 60) / 10;
            } else if (currentGame.reviewTotal <= 8) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 60) / 10;
            } else if (currentGame.reviewTotal <= 12) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 65) / 10;
            } else if (currentGame.reviewTotal <= 16) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 70) / 10;
            } else if (currentGame.reviewTotal <= 20) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 75) / 10;
            } else if (currentGame.reviewTotal <= 24) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 80) / 10;
            } else if (currentGame.reviewTotal <= 28) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 85) / 10;
            } else if (currentGame.reviewTotal <= 30) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 90) / 10;
            } else if (currentGame.reviewTotal <= 32) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 100) / 10;
            } else if (currentGame.reviewTotal <= 34) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 105) / 10;
            } else if (currentGame.reviewTotal <= 36) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 110) / 10;
            } else if (currentGame.reviewTotal <= 37) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 115) / 10;
            } else if (currentGame.reviewTotal <= 40) {
                freeSaleSlot.listPrice = (GameSimulation.clock.salesPeriodWeeks * 120) / 10;
            }
            freeSaleSlot.hypePrice = (freeSaleSlot.listPrice * 7) / 10;
            freeSaleSlot.salePrice = freeSaleSlot.listPrice - 30;
            if (freeSaleSlot.salePrice < 0) {
                freeSaleSlot.salePrice = 0;
            }
            GameSimulation.randomInt(100);
            int reviewQuoteBaseStringId = releaseHypeFlagRoll;
            for (int reviewQuoteCategoryIndex = 0; reviewQuoteCategoryIndex < 4; reviewQuoteCategoryIndex++) {
                if (GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].score <= 1) {
                    reviewQuoteBaseStringId = 1200;
                } else if (GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].score <= 3) {
                    reviewQuoteBaseStringId = 1210;
                } else if (GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].score <= 4) {
                    reviewQuoteBaseStringId = 1220;
                } else if (GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].score <= 5) {
                    reviewQuoteBaseStringId = 1230;
                } else if (GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].score <= 6) {
                    reviewQuoteBaseStringId = 1240;
                } else if (GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].score <= 7) {
                    reviewQuoteBaseStringId = 1250;
                } else if (GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].score <= 8) {
                    reviewQuoteBaseStringId = 1260;
                } else if (GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].score <= 9) {
                    reviewQuoteBaseStringId = 1270;
                } else if (GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].score == 10) {
                    reviewQuoteBaseStringId = 1280;
                }
                GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex].quoteLine = GameSimulation.zzData.strings[GameSimulation.randomInt(9) + reviewQuoteBaseStringId];
            }
        }
    }
}
