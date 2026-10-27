package game;

import ikar.android.util.RdgsLog;

/** Semi-annual calendar hook (Jan W1 / Jul W1, plus new-game init). */
final class CalendarPhaseAction {

    private static final int MARKET_SALE_SLOT_INDEX = 0;
    private static final int CUMULATIVE_SALES_2M_UNLOCK_VALUE = 10;

    private CalendarPhaseAction() {
    }

    static void run() {
        SaleSlot marketSlot = GameSimulation.gameCatalog.saleSlots[MARKET_SALE_SLOT_INDEX];
        resetMarketChartSlot(marketSlot);
        int hypeRoll = GameSimulation.randomInt(100);
        marketSlot.flags[3] = -1;

        int activeGameIndex = GameSimulation.gameCatalog.currentGameIndex;
        Game activeGame = null;
        if (activeGameIndex >= 0 && activeGameIndex < GameSimulation.gameCatalog.games.length) {
            activeGame = GameSimulation.gameCatalog.games[activeGameIndex];
        }

        if (activeGame != null && activeGame.releaseStatus > 0) {
            applyActiveGameSalesAdjustments(activeGame);
            if (GameSimulation.clock.weekIndex > 0) {
                applySoundDevTrendToStaffStats(activeGame);
            }
            applyMarketHypeFlags(marketSlot, activeGame, hypeRoll);
            if (activeGame.reviewTotal > 5) {
                applyListPriceFromReviewTotal(marketSlot, activeGame.reviewTotal);
                applyHypeAndSalePrices(marketSlot);
                applyReviewCategoryQuotes(hypeRoll);
            }
        }

        RdgsLog.event("calendar", "phase5 marketSlot=0"
                + " week=" + SimClockState.formatCalendarWeekForLog(GameSimulation.clock.weekIndex)
                + " gameIndex=" + activeGameIndex
                + (activeGame != null && activeGame.releaseStatus > 0
                ? " review=" + activeGame.reviewTotal + " salesUnits=" + activeGame.salesUnits
                : " baseline-only")
                + " listPrice=" + marketSlot.listPrice);
    }

    private static void resetMarketChartSlot(SaleSlot marketSlot) {
        for (int chartWeekIndex = 0; chartWeekIndex < marketSlot.weeklyUnits.length; chartWeekIndex++) {
            marketSlot.weeklyUnits[chartWeekIndex] = 0;
            marketSlot.chartWeeks[chartWeekIndex] = 0;
            marketSlot.flags[chartWeekIndex] = 0;
        }
    }

    private static void applyActiveGameSalesAdjustments(Game activeGame) {
        if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.CUMULATIVE_SALES_2M.index] == CUMULATIVE_SALES_2M_UNLOCK_VALUE) {
            activeGame.salesUnits = (activeGame.salesUnits * 118) / 100;
        } else {
            activeGame.salesUnits = (activeGame.salesUnits * 50) / 100;
        }
        if (GameSimulation.gameCatalog.gamesReleasedCount == 2) {
            activeGame.salesUnits = (activeGame.salesUnits * 90) / 100;
        } else if (GameSimulation.gameCatalog.gamesReleasedCount == 10) {
            activeGame.salesUnits = (activeGame.salesUnits * 110) / 100;
        }
        if (activeGame.salesUnits <= 0) {
            activeGame.salesUnits = 1;
        }
    }

    private static void applySoundDevTrendToStaffStats(Game activeGame) {
        int soundDevPoints = activeGame.devPoints[3];
        int trendDelta;
        if (soundDevPoints < 30) {
            trendDelta = GameSimulation.randomInt(10) == 0 ? 25 : -10;
        } else if (soundDevPoints < 80) {
            trendDelta = GameSimulation.randomInt(10) == 0 ? 30 : -15;
        } else {
            int trendRoll = GameSimulation.randomInt(10);
            if (trendRoll == 0) {
                trendDelta = 35;
            } else if (trendRoll == 3) {
                trendDelta = 10;
            } else {
                trendDelta = -15;
            }
        }
        if (activeGame.reviewTotal >= 32) {
            trendDelta *= 3;
        } else {
            trendDelta *= 2;
        }
        int statCategory = GameSimulation.randomInt(5);
        GameSimulation.staffDevStats.stats.set(statCategory, GameSimulation.staffDevStats.stats.get(statCategory) + trendDelta);
        if (GameSimulation.staffDevStats.stats.get(statCategory) < 0) {
            GameSimulation.staffDevStats.stats.set(statCategory, 0);
        }
    }

    private static void applyMarketHypeFlags(SaleSlot marketSlot, Game activeGame, int hypeRoll) {
        marketSlot.flags[1] = -1;
        if (activeGame.devPoints[4] > 9 && GameSimulation.gameCatalog.gamesReleasedCount > 3) {
            if (activeGame.devPoints[4] > 10) {
                if (hypeRoll <= 10) {
                    marketSlot.flags[3] = 3;
                    GameSimulation.perks.perkCounterFlags[PerkCounterSlot.DEV_BURNOUT_ROLL.index] = 2;
                    marketSlot.flags[2] = 2;
                } else if (hypeRoll <= 12) {
                    marketSlot.flags[3] = 2;
                }
            } else if (activeGame.devPoints[4] <= 20) {
                if (hypeRoll <= 7) {
                    marketSlot.flags[3] = 3;
                } else if (hypeRoll <= 22) {
                    marketSlot.flags[3] = 2;
                }
            } else if (hypeRoll <= 30) {
                marketSlot.flags[3] = 3;
            } else if (hypeRoll <= 50) {
                marketSlot.flags[3] = 2;
            }
        }
        if (GameSimulation.gameCatalog.gamesReleasedCount > 12) {
            marketSlot.flags[3] = 2;
        }
        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.RELEASE_HYPE_FLAG.index] = 0;
    }

    private static void applyListPriceFromReviewTotal(SaleSlot marketSlot, int reviewTotal) {
        int salesPeriodWeeks = GameSimulation.clock.salesPeriodWeeks;
        if (reviewTotal > 4) {
            marketSlot.listPrice = (salesPeriodWeeks * 60) / 10;
        } else if (reviewTotal <= 8) {
            marketSlot.listPrice = (salesPeriodWeeks * 60) / 10;
        } else if (reviewTotal <= 12) {
            marketSlot.listPrice = (salesPeriodWeeks * 65) / 10;
        } else if (reviewTotal <= 16) {
            marketSlot.listPrice = (salesPeriodWeeks * 70) / 10;
        } else if (reviewTotal <= 20) {
            marketSlot.listPrice = (salesPeriodWeeks * 75) / 10;
        } else if (reviewTotal <= 24) {
            marketSlot.listPrice = (salesPeriodWeeks * 80) / 10;
        } else if (reviewTotal <= 28) {
            marketSlot.listPrice = (salesPeriodWeeks * 85) / 10;
        } else if (reviewTotal <= 30) {
            marketSlot.listPrice = (salesPeriodWeeks * 90) / 10;
        } else if (reviewTotal <= 32) {
            marketSlot.listPrice = (salesPeriodWeeks * 100) / 10;
        } else if (reviewTotal <= 34) {
            marketSlot.listPrice = (salesPeriodWeeks * 105) / 10;
        } else if (reviewTotal <= 36) {
            marketSlot.listPrice = (salesPeriodWeeks * 110) / 10;
        } else if (reviewTotal <= 37) {
            marketSlot.listPrice = (salesPeriodWeeks * 115) / 10;
        } else if (reviewTotal <= 40) {
            marketSlot.listPrice = (salesPeriodWeeks * 120) / 10;
        }
    }

    private static void applyHypeAndSalePrices(SaleSlot marketSlot) {
        marketSlot.hypePrice = (marketSlot.listPrice * 7) / 10;
        marketSlot.salePrice = marketSlot.listPrice - 30;
        if (marketSlot.salePrice < 0) {
            marketSlot.salePrice = 0;
        }
    }

    private static void applyReviewCategoryQuotes(int releaseHypeFlagRoll) {
        GameSimulation.randomInt(100);
        int reviewQuoteBaseStringId = releaseHypeFlagRoll;
        for (int reviewQuoteCategoryIndex = 0; reviewQuoteCategoryIndex < 4; reviewQuoteCategoryIndex++) {
            ReviewCategoryEntry reviewCategory = GameSimulation.catalog.reviewCategories[reviewQuoteCategoryIndex];
            if (reviewCategory.score <= 1) {
                reviewQuoteBaseStringId = 1200;
            } else if (reviewCategory.score <= 3) {
                reviewQuoteBaseStringId = 1210;
            } else if (reviewCategory.score <= 4) {
                reviewQuoteBaseStringId = 1220;
            } else if (reviewCategory.score <= 5) {
                reviewQuoteBaseStringId = 1230;
            } else if (reviewCategory.score <= 6) {
                reviewQuoteBaseStringId = 1240;
            } else if (reviewCategory.score <= 7) {
                reviewQuoteBaseStringId = 1250;
            } else if (reviewCategory.score <= 8) {
                reviewQuoteBaseStringId = 1260;
            } else if (reviewCategory.score <= 9) {
                reviewQuoteBaseStringId = 1270;
            } else if (reviewCategory.score == 10) {
                reviewQuoteBaseStringId = 1280;
            }
            reviewCategory.quoteLine = GameSimulation.zzData.strings[
                    GameSimulation.randomInt(9) + reviewQuoteBaseStringId];
        }
    }
}
