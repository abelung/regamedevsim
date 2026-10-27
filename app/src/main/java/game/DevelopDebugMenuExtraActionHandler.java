package game;

import java.util.function.Supplier;

/** Triggers for extended develop debug menu rows ({@link DevelopDebugMenuExtraAction}). */
final class DevelopDebugMenuExtraActionHandler {

    private static final int CAREER_CHANGE_BOOK_TYPE_ID = 7;

    private DevelopDebugMenuExtraActionHandler() {
    }

    static boolean trigger(DevelopDebugMenuExtraAction selectedAction, Supplier<GameSimulation> gameSim) {
        if (selectedAction == DevelopDebugMenuExtraAction.POWER_OUTAGE_BURNOUT) {
            GameSimulation.perks.perkCounterFlags[PerkCounterSlot.DEV_BURNOUT_EVENT_DELAY.index] = 1;
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.JOB_FAIR_CANDIDATES) {
            if (GameSimulation.fillDebugJobFairHireCandidates(GameSimulation.randomInt(2) + 4) <= 0) {
                gameSim.get().showMessageDialog(noJobFairCandidatesMessage(), 0);
                return false;
            }
            GameSimulation.menuNav.pickerIndex = 0;
            GameSimulation.menuNav.listRowIndex = 0;
            GameSimulation.booth.subScreenPhase = 2;
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.JOB_FAIR_RECRUIT_FLOW) {
            gameSim.get().debugTriggerJobFairRecruitFlow();
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.SALARY_LOTTERY) {
            gameSim.get().debugTriggerSalaryLottery();
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.RELEASE_CUTSCENE) {
            if (!gameSim.get().debugTriggerReleaseCutscene()) {
                gameSim.get().showMessageDialog(noReleaseCutsceneProjectMessage(), 0);
                return false;
            }
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.SALES_CHART_NUMBER_ONE) {
            if (!gameSim.get().debugTriggerSalesChartNumberOne()) {
                gameSim.get().showMessageDialog(noSalesChartGameMessage(), 0);
                return false;
            }
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.SALES_MILESTONE_10M
                || selectedAction == DevelopDebugMenuExtraAction.SALES_MILESTONE_20M) {
            if (!gameSim.get().debugTriggerGameSalesMilestone(selectedAction.eventArg)) {
                gameSim.get().showMessageDialog(noSalesMilestoneGameMessage(), 0);
                return false;
            }
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.THEME_SALES_MILESTONE) {
            if (!gameSim.get().debugTriggerThemeSalesMilestone()) {
                gameSim.get().showMessageDialog(noThemeSalesMilestoneMessage(), 0);
                return false;
            }
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.CONSOLE_SALES_MILESTONE) {
            if (!gameSim.get().debugTriggerConsoleSalesMilestone()) {
                gameSim.get().showMessageDialog(noConsoleSalesMilestoneMessage(), 0);
                return false;
            }
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.SALES_AWARD_BANNER) {
            gameSim.get().debugTriggerSalesAwardBanner();
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.DEV_PERK_BONUS_MONEY) {
            gameSim.get().debugTriggerDevPerkBonusMoney();
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.HIGH_STAT_PERK_UNLOCK) {
            gameSim.get().debugTriggerHighStatPerkUnlock();
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.CONSOLE_DEV_BURNOUT) {
            gameSim.get().debugTriggerConsoleDevBurnout();
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.CONSOLE_DEV_CUTSCENE) {
            gameSim.get().debugTriggerConsoleDevCutscene();
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.YEAR_END_AWARDS_BASIC) {
            gameSim.get().debugTriggerYearEndAwardsBasic();
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.YEAR_END_AWARDS_TIERS) {
            gameSim.get().debugTriggerYearEndAwardsTier();
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.YEAR_END_STAT_BOOST) {
            gameSim.get().debugTriggerYearEndStatBoost();
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.MARKET_SLUMP) {
            gameSim.get().debugTriggerMarketSlump();
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.SEQUEL_FAN_MISMATCH) {
            gameSim.get().debugTriggerSequelFanMismatch();
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.COMPETITOR_CALENDAR) {
            if (!gameSim.get().debugTriggerCompetitorCalendar()) {
                gameSim.get().showMessageDialog(noCompetitorCalendarSlotMessage(), 0);
                return false;
            }
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.RANDOM_MARKET_GAME) {
            if (gameSim.get().debugAddRandomMarketGame() < 0) {
                gameSim.get().showMessageDialog(noRandomMarketSlotMessage(), 0);
                return false;
            }
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.SECOND_GAME_MILESTONE) {
            gameSim.get().debugTriggerSecondGameMilestone();
            return true;
        }
        if (selectedAction == DevelopDebugMenuExtraAction.ADD_CAREER_CHANGE_BOOK) {
            if (!addCareerChangeBook()) {
                gameSim.get().showMessageDialog(noCareerChangeBookMessage(), 0);
                return false;
            }
            return true;
        }
        GameSimulation.events.enqueueGameEvent(
                selectedAction.eventKind, selectedAction.pendingSlotIndex, selectedAction.eventArg);
        return true;
    }

    private static String noJobFairCandidatesMessage() {
        return "No job fair candidates available";
    }

    private static String noReleaseCutsceneProjectMessage() {
        return "No dev project or release for cutscene";
    }

    private static String noSalesChartGameMessage() {
        return "No released game for sales chart";
    }

    private static String noSalesMilestoneGameMessage() {
        return "No released game for sales milestone";
    }

    private static String noThemeSalesMilestoneMessage() {
        return "No unlocked theme for sales milestone";
    }

    private static String noConsoleSalesMilestoneMessage() {
        return "No unlocked console for sales milestone";
    }

    private static String noCompetitorCalendarSlotMessage() {
        return "No competitor AddHard slot for calendar release";
    }

    private static String noRandomMarketSlotMessage() {
        return "No free market slot";
    }

    private static String noCareerChangeBookMessage() {
        return "Career change book not in catalog";
    }

    private static boolean addCareerChangeBook() {
        int catalogIndex = GameSimulation.itemInventory.typeToCatalogIndex[CAREER_CHANGE_BOOK_TYPE_ID];
        if (catalogIndex < 0 || catalogIndex >= GameSimulation.catalog.itemCatalogCount) {
            return false;
        }
        ItemCatalogEntry item = GameSimulation.catalog.itemCatalogEntries[catalogIndex];
        if (item.ownedCount >= 99) {
            return false;
        }
        item.ownedCount++;
        return true;
    }

    static void openRetailDebugWindow() {
        GameSimulation.debug.compatEditReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        GameSimulation.debug.windowTabIndex = DebugSimState.DEBUG_WINDOW_TAB_CHEATS;
        GameSimulation.staffGallery.cursorRow = 0;
    }
}
