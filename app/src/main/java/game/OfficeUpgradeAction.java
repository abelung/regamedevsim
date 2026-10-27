package game;

import ikar.android.util.IkarStringUtil;
import ikar.android.util.RdgsLog;

/**
 * Office relocation offer: weekly eligibility, deferred dialog, and upgrade apply.
 * Retail dex weekly tick + {@code GAME_EXPO_DIALOG} / message action 17 chain.
 */
final class OfficeUpgradeAction {

    static final int[] upgradeCostMan = {6000, 25000, 0};

    static final int[] staffSlotCountByOfficeTier = {5, 7, 9};

    private static final int INTRO_DIALOG_STRING_ID = 1847;
    private static final int ANNOUNCE_STRING_ID = 1513;
    private static final int SUCCESS_DIALOG_STRING_ID = 1511;
    private static final int ANNOUNCE_CUTSCENE_OFFICE_BG_INDEX = 2;
    private static final int MIN_GAME_YEAR = 4;
    private static final int WEEK_TICK_PROMPT_PERCENT = 40;
    private static final int WEEK_OF_MONTH_PROMPT = 3;
    private static final int MONEY_THRESHOLD_NUMERATOR = 120;
    private static final int MONEY_THRESHOLD_DENOMINATOR = 100;
    private static final int MIN_OWNED_ENGINES_FOR_TIER_TWO_UPGRADE = 2;
    private static final int MONEY_REASON_OFFICE_UPGRADE = 6;

    private OfficeUpgradeAction() {
    }

    static void tickWeeklyPrompt() {
        if (!isWeeklyPromptWindow()) {
            return;
        }
        tickCooldown();
        if (!isEligibleForPrompt()) {
            return;
        }
        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.OFFICE_UPGRADE_PROMPT_COOLDOWN.index] =
                PerkCounterSlot.OFFICE_UPGRADE_PROMPT_WEEKS;
        GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.GAME_EXPO_DIALOG, 0, 0);
        RdgsLog.event("office", "upgrade prompt enqueued tier=" + GameSimulation.sprites.officeSizeTier
                + " week=" + SimClockState.formatCalendarWeekForLog(GameSimulation.clock.weekIndex));
    }

    static void dispatchUpgradePrompt(GameSimulation sim) {
        sim.showMessageDialog(GameSimulation.zzData.strings[INTRO_DIALOG_STRING_ID], 0);
        GameSimulation.message.pendingMessageActionId = MessageActionId.OFFICE_UPGRADE_ANNOUNCE.id;
    }

    static void beginAnnounceCutscene(GameSimulation sim) {
        int tier = GameSimulation.sprites.officeSizeTier;
        sim.showAnnouncement(
                IkarStringUtil.formatIndexedPlaceholders(
                        GameSimulation.zzData.strings[ANNOUNCE_STRING_ID],
                        GameSimulation.formatMoneyDisplay(upgradeCostMan[tier])),
                14,
                3);
        GameSimulation.message.messagePortraitPickIndex = 0;
        GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex = ANNOUNCE_CUTSCENE_OFFICE_BG_INDEX;
        GameSimulation.releaseCutscene.releaseCutscenePhase = ReleaseCutscenePhase.OFFICE_UPGRADE.id;
        sim.loadOfficeBackgroundTexture(4, GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex);
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
    }

    static void applyUpgrade(GameSimulation sim) {
        int tier = GameSimulation.sprites.officeSizeTier;
        GameSimulation.economy.addMoney(-upgradeCostMan[tier], MONEY_REASON_OFFICE_UPGRADE);
        int nextOfficeSizeTier = (tier + 1) % 3;
        GameSimulation.sprites.officeSizeTier = nextOfficeSizeTier;
        sim.loadOfficeBackgroundTexture(0, nextOfficeSizeTier);
        GameSimulation.rebuildOfficeSpritePool(nextOfficeSizeTier, 1);
        sim.showMessageDialog(GameSimulation.zzData.strings[SUCCESS_DIALOG_STRING_ID], 0);
        GameSimulation.message.pendingMessageActionId = MessageActionId.GENERIC_RELEASE_ANNOUNCE.id;
        RdgsLog.event("office", "upgraded tier=" + nextOfficeSizeTier);
    }

    private static boolean isWeeklyPromptWindow() {
        int gameYear = (GameSimulation.clock.weekIndex / 48) + 1;
        int weekOfMonth = (GameSimulation.clock.weekIndex % 4) + 1;
        return gameYear >= MIN_GAME_YEAR
                && GameSimulation.clock.weekTick
                == (GameSimulation.clock.ticksPerWeek * WEEK_TICK_PROMPT_PERCENT) / 100
                && GameSimulation.sprites.officeSizeTier < 2
                && GameSimulation.gameCatalog.gamesReleasedCount > 0
                && weekOfMonth == WEEK_OF_MONTH_PROMPT;
    }

    private static void tickCooldown() {
        int cooldownSlot = PerkCounterSlot.OFFICE_UPGRADE_PROMPT_COOLDOWN.index;
        if (GameSimulation.perks.perkCounterFlags[cooldownSlot] > 0) {
            GameSimulation.perks.perkCounterFlags[cooldownSlot]--;
        }
    }

    private static boolean isEligibleForPrompt() {
        int tier = GameSimulation.sprites.officeSizeTier;
        int ownedEngineSlotCount = countOwnedEngineSlots();
        if (tier == 1 && ownedEngineSlotCount < MIN_OWNED_ENGINES_FOR_TIER_TWO_UPGRADE) {
            return false;
        }
        if (tier != 0 && tier != 1) {
            return false;
        }
        int moneyThresholdMan = (upgradeCostMan[tier] * MONEY_THRESHOLD_NUMERATOR) / MONEY_THRESHOLD_DENOMINATOR;
        if (moneyThresholdMan > GameSimulation.economy.moneyYenMan) {
            return false;
        }
        return GameSimulation.perks.perkCounterFlags[PerkCounterSlot.OFFICE_UPGRADE_PROMPT_COOLDOWN.index] == 0;
    }

    private static int countOwnedEngineSlots() {
        int ownedEngineSlotCount = 0;
        for (int ownedEngineLevelIndex = 0; ownedEngineLevelIndex < 3; ownedEngineLevelIndex++) {
            if (GameSimulation.devContracts.ownedEngineLevelBySlot[ownedEngineLevelIndex] > 0) {
                ownedEngineSlotCount++;
            }
        }
        return ownedEngineSlotCount;
    }
}
