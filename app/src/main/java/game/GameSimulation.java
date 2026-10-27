package game;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.util.Calendar;
import java.util.Date;
import java.util.Random;
import java.util.Vector;
import ikar.android.content.SaveDataStore;
import ikar.android.scene.IkarScene;
import uilayer.TouchEvent;
import uilayer.WidgetHitStyle;
import kui.IkarFontContext;
import kui.IkarCanvas;
import kui.IkarBitmap;
import kui.IApplication;
import kui.SoundPlayer;
import kui.IkarSurfaceView;
import ikar.android.util.JarInflater;
import ikar.android.util.UiStringTable;
import ikar.android.util.BinaryStreamUtil;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.RdgsLog;
import ikar.android.util.SaveSlotBundle;
import ikar.android.boot.IkarBootConfig;
import runtime.ScratchBuffers;
import runtime.GameRuntime;
import textinput.ValidatedTextInputDialog;
import gameui.SystemUiBar;
import gameui.GameDataArchive;
import gameui.UiLayerCoordinator;

/**
 * Game simulation monolith — economy, screens, office, save, zz_data parser.
 */
public final class GameSimulation extends IkarGameScene {

    public static final DialogUiState dialog = new DialogUiState();

    public static final MessageDialogState message = dialog.message;

    public static final DevPipelineState pipeline = new DevPipelineState();

    public static final DevProjectState devProject = pipeline.devProject;

    public static final TrainingPointsState trainingPoints = pipeline.trainingPoints;

    public static final ReleaseCutsceneState releaseCutscene = new ReleaseCutsceneState();

    public static final ConfirmDialogState confirm = dialog.confirm;

    public static final StaffGalleryState staffGallery = new StaffGalleryState();

    public static final HallOfFameState hallOfFame = new HallOfFameState();

    public static final HallOfFameEditState hallOfFameEdit = new HallOfFameEditState();

    public static final DeskSwapState deskSwap = new DeskSwapState();

    public static final MenuUiState menu = new MenuUiState();

    public static final MenuNavigationState menuNav = menu.menuNav;

    public static final DebugSimState debug = new DebugSimState();

    public static final GameInputState input = new GameInputState();

    public static final ExpoRecruitmentState expo = new ExpoRecruitmentState();

    public static final BoothState booth = expo.booth;

    public static final JobFairState jobFair = expo.jobFair;

    public static final ItemCommerceState items = new ItemCommerceState();

    public static final ItemShopState itemShop = items.itemShop;

    public static final ItemInventoryState itemInventory = items.itemInventory;

    public static final BannerUiState banners = new BannerUiState();

    public static final ProjectBannerState projectBanner = banners.projectBanner;

    public static final ScrollingBannerState scrollingBanner = banners.scrollingBanner;

    public static final OfficeWalkMotionLut walkMotionLut = new OfficeWalkMotionLut();

    public static final MonthlyBudgetState monthlyBudget = new MonthlyBudgetState();

    public static final CutsceneOverlayState cutsceneOverlay = new CutsceneOverlayState();

    public static final SalesAnalyticsState sales = new SalesAnalyticsState();

    public static final GameCatalogState gameCatalog = sales.gameCatalog;

    public static final GameMarketState gameMarket = sales.market;

    public static final MarketListState marketList = sales.market.list;

    public static final SequelSalesState sequelSales = sales.sequelSales;

    public static final YearEndStatsState yearEndStats = new YearEndStatsState();

    public static final SimClockState clock = new SimClockState();

    public static final ScreenNavigationState screenNav = menu.screenNav;

    public static final CompanyEconomyState economy = new CompanyEconomyState();

    public static final OfficeRuntimeState office = new OfficeRuntimeState();

    public static final OfficeSpriteState sprites = new OfficeSpriteState();

    public static final DeferredGameEventState events = new DeferredGameEventState();

    public static final PerkProgressState perks = new PerkProgressState();

    public static final AudioState audio = new AudioState();

    public static final BootLoadState boot = new BootLoadState();

    public static final DataCatalogState catalog = new DataCatalogState();

    public static final DevContractState devContracts = new DevContractState();

    public static final SpeechBubbleState speechBubbles = new SpeechBubbleState();

    public static final StaffDevStatsState staffDevStats = pipeline.staffDevStats;

    public static final TrainingStaffRosterState trainingStaffRoster = pipeline.trainingStaffRoster;

    public static final AssetTextureState textures = new AssetTextureState();

    public static final RenderViewportState viewport = new RenderViewportState();

    public static final SoftkeyBarState softkeyBar = menu.softkeyBar;

    public static final TutorialMilestoneState tutorialMilestones = new TutorialMilestoneState();

    public static final SimulationPerfState simPerf = new SimulationPerfState();

    public static final OfficeHudSnapshotState officeHud = new OfficeHudSnapshotState();

    public static final ZzDataStringTable zzData = new ZzDataStringTable();


    public static boolean isGameSessionActive() {
        return boot.isGameSessionActive();
    }

    public static boolean isOfficeSpeedFast() {
        return simPerf.isOfficeSpeedFast();
    }

    public static boolean isOfficeSpeedNormal() {
        return simPerf.isOfficeSpeedNormal();
    }

    public static void prepareNewDevProjectSelections() {
        int prevThemeId = devProject.selectedThemeId;
        int prevConsoleId = devProject.selectedConsoleId;
        if (catalog.themeDefinitions[devProject.selectedThemeId].unlockState <= 1) {
            for (int themeIndex = 0; themeIndex < catalog.internalThemeCount; themeIndex++) {
                if (catalog.themeDefinitions[themeIndex].unlockState >= 2) {
                    devProject.selectedThemeId = themeIndex;
                    break;
                }
            }
        }
        ConsoleDefinition selectedConsole = catalog.consoleDefinitions[devProject.selectedConsoleId];
        if (selectedConsole.unlockState <= 0) {
            for (int consoleIndex = 0; consoleIndex < catalog.internalConsoleCount; consoleIndex++) {
                if (catalog.consoleDefinitions[consoleIndex].unlockState >= 2) {
                    devProject.selectedConsoleId = consoleIndex;
                    break;
                }
            }
        }
        if (devProject.slots[devProject.selectedGenreId].slotState != 2) {
            if (!marketList.isHardwarePlatformSelectable(devProject.slots[devProject.selectedGenreId])) {
                for (int genreSlotIndex = 0; genreSlotIndex < devProject.slotCountMax; genreSlotIndex++) {
                    if (marketList.isHardwarePlatformSelectable(devProject.slots[genreSlotIndex])) {
                        devProject.selectedGenreId = genreSlotIndex;
                        break;
                    }
                }
            }
        }
    }

    public static int computeProjectStartDevCostMan() {
        DevProjectSlot genreSlot = devProject.slots[devProject.selectedGenreId];
        ThemeDefinition theme = catalog.themeDefinitions[devProject.selectedThemeId];
        ConsoleDefinition console = catalog.consoleDefinitions[devProject.selectedConsoleId];
        DirectorDefinition director = catalog.directorDefinitions[catalog.selectedDirectorIndex];
        int genreWeight = genreSlot.genreSalesWeightPercent / 100;
        return ((((genreSlot.devCostMan + 0) + (theme.devCostPoints * genreWeight))
                + ((console.devCostPoints + (console.statPoints * 5)) * genreWeight))
                * (director.costMultiplierPercent + 100)) / 100;
    }

    boolean isDevBurnoutEventDelayActive() {
        return perks.isDevBurnoutEventDelayActive();
    }

    public static final int FORM_FIELD_OFFICE_SPEED = 7 << 16;
    public static final int FORM_FIELD_CONFIRM_DIALOG = 12 << 16;
    public static final int FORM_FIELD_MENU_PICKER = 13 << 16;
    public static final int FORM_FIELD_MENU_LIST_ROW = 14 << 16;
    public static final int FORM_FIELD_MENU_PICKER_AND_ROW = 15 << 16;
    public static final int FORM_FIELD_DEV_STAFF_ASSIGN_SCROLL = 16 << 16;
    public static final int FORM_FIELD_MESSAGE_PORTRAIT = 17 << 16;
    public static final int FORM_FIELD_SCREEN_ID = 18 << 16;
    public static final int FORM_FIELD_PAUSE_MENU_CURSOR = 19 << 16;
    public static final int FORM_FIELD_PROJECT_BANNER_READY = 20 << 16;
    public static final int FORM_FIELD_SOUND_VOLUME_BGM = 21 << 16;
    public static final int FORM_FIELD_SOUND_VOLUME_SE = 22 << 16;

    public int gameFormInstanceId;

    GameScreenLayer overlayGameScreenLayer;

    public GameDataArchive dataArchive;

    public static final String[] dataFileNames = {"z_text0.txt", "zz_data.txt", "zz_target0.txt", "zz_target1.txt", "zz_target2.txt"};

    static Random gameRandom = new Random();

    private static int[] scratchCoordPair2 = new int[2];

    public GameSimulation() {
        super(2);
        this.runtime = GameRuntime.getRuntime();
        this.surfaceHolder = IkarSurfaceView.getInstance();
        this.tickLoop = GameTickLoop.getInstance();
    }

    void tickSimulationFrame() {
        RdgsPerf.markSimStart();
        audio.tickBgmMuteRestore();
        simPerf.updateTickBudgetPercent();
        IkarSurfaceView.onPostInputHook();
        if (input.dispatchEnabled == 1) {
            if (isOfficeDirectInputFrame()) {
                input.tickHoldRepeat(this);
            }
            if (isActiveOfficeSimulationFrame()) {
                tickActiveOfficeSimulationFrame();
            } else {
            }
        }
        RdgsPerf.markSimEnd();
    }

    private static boolean isActiveOfficeSimulationFrame() {
        return boot.simulationRunning == 1
                && screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE
                && screenNav.isPauseOverlayClosed()
                && input.textInputMode == 0;
    }

    private static boolean isOfficeDirectInputFrame() {
        return screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE && screenNav.isPauseOverlayClosed() && input.textInputMode == 0;
    }

    private void tickActiveOfficeSimulationFrame() {
        int[] boothSocialVisitTargetEntityIndexOut = new int[1];
        tickActiveOfficeSimulationPrelude();
        if (screenNav.isTutorialIdle()) {
            tickTutorialIdleOfficeFrame(boothSocialVisitTargetEntityIndexOut);
        } else if (screenNav.isTutorialParade()) {
            releaseCutscene.tickTutorialParade(this);
        }
        tickActiveOfficeSimulationEpilogue();
    }

    private static void tickActiveOfficeSimulationPrelude() {
        if (economy.moneyYenMan >= 999999999) {
            economy.moneyYenMan = 999999999;
        }
        gameCatalog.refreshSortRanks(clock.weekIndex);
    }

    private void tickTutorialIdleOfficeFrame(int[] boothSocialVisitTargetEntityIndexOut) {
        if (events.tutorialEventPendingCount == 0) {
            tickTutorialIdleWeekSimulation();
        }
        items.tickOfficeVisit();
        ScratchBuffers.clearIntArray(devProject.trainingChairStatActive);
        int officeEntityIndex = 0;
        while (officeEntityIndex < office.officeEntityHighWater) {
            OfficeEntity entity = office.officeEntities[officeEntityIndex];
            if (entity.active > 0) {
                OfficeSpriteSlot bodySprite = sprites.officeSpriteLayer.sprites[entity.bodySpriteSlot];
                OfficeSpriteSlot visitTargetBodySprite = OfficeWalkCoordHelper.resolveVisitTargetBodySprite(entity);
                OfficeSpriteSlot deskBodySprite = OfficeWalkCoordHelper.resolveDeskNodeBodySprite(entity);
                if (entity.actionCooldownTick > 0) {
                    entity.actionCooldownTick = entity.actionCooldownTick - 1;
                }
                OfficeEntityPreWalkTick.tick(officeEntityIndex, entity, visitTargetBodySprite);
                OfficeEntityWalkMotionTick.tickWalkingStaff(
                        officeEntityIndex, entity, bodySprite, visitTargetBodySprite);
                OfficeEntityAtDeskTick.tick(officeEntityIndex, entity, bodySprite, deskBodySprite);
                OfficeEntityIdleAnimTick.tick(officeEntityIndex, entity, bodySprite,
                        visitTargetBodySprite, boothSocialVisitTargetEntityIndexOut);
            }
            officeEntityIndex++;
        }
        OfficeDeskSpriteSync.syncWalkingFaceVisibility();
        OfficeDeskSpriteSync.syncSocialVisitIncomingCounts();
        int activeStaffActionAnimCount = 0;
        for (int actionAnimDeskSlotIndex = 1; actionAnimDeskSlotIndex < office.staffSlotCount; actionAnimDeskSlotIndex++) {
            int actionAnimRosterId = office.officeDeskAssignments[actionAnimDeskSlotIndex].staffRosterId;
            if (actionAnimRosterId >= 0) {
                StaffMember actionAnimStaff = office.staffMembers[actionAnimRosterId];
                if (office.officeEntities[actionAnimStaff.officeEntityIndex].actionAnimFrame > 0) {
                    activeStaffActionAnimCount++;
                }
            }
        }
        if (devProject.milestoneTimer > 0 && activeStaffActionAnimCount == 0) {
            if (isDevMilestonePauseTimerActive()) {
                devProject.milestoneTimer++;
            } else {
                devProject.milestoneTimer = 0;
            }
        }
        if (devProject.isGame() && devProject.progress > 0) {
            if (devProject.statGainStreakCount > 0) {
                int devStreakProgressBonus = devProject.statGainStreakCount <= 2 ? 10 : devProject.statGainStreakCount <= 4 ? 15 : devProject.statGainStreakCount <= 6 ? 20 : 25;
                if (devProject.milestoneTimer == 0) {
                    int devProgressBeforeStreak = devProject.progress;
                    devProject.progress = ((devStreakProgressBonus * 100) / 100) + devProject.progress;
                }
            }
            if ((devProject.progress * 100) / devProject.progressTarget >= 40
                    && booth.staffAssignGrid[0][1] == 0
                    && perks.playerPerkFlags.salesAward40 == 0) {
                if (devProject.milestoneTimer == 0) {
                    devProject.milestoneTimer = 1;
                }
                if (devProject.milestoneTimer >= 30) {
                    devProject.milestoneTimer = 0;
                    events.enqueueGameEvent(DeferredGameEventKind.SALES_AWARD_BANNER, 0, 0);
                }
            }
            if ((devProject.progress * 100) / devProject.progressTarget >= 80
                    && booth.staffAssignGrid[0][2] == 0
                    && perks.playerPerkFlags.themeAward80 == 0) {
                if (devProject.milestoneTimer == 0) {
                    devProject.milestoneTimer = 1;
                }
                if (devProject.milestoneTimer >= 30) {
                    devProject.milestoneTimer = 0;
                    events.enqueueGameEvent(DeferredGameEventKind.THEME_AWARD_BANNER, 0, 0);
                }
            }
            if (devProject.progress >= devProject.progressTarget) {
                devProject.progress = devProject.progressTarget;
                if (devProject.milestoneTimer == 0) {
                    devProject.milestoneTimer = 1;
                }
                if (devProject.milestoneTimer >= 30) {
                    devProject.milestoneTimer = 0;
                    events.enqueueGameEvent(DeferredGameEventKind.DEV_COMPLETE, 0, 0);
                }
            }
        } else if (devProject.isSequel()) {
            if (staffDevStats.stats.creativity <= 0) {
                events.enqueueGameEvent(DeferredGameEventKind.DEV_COMPLETE, 0, 0);
            }
        } else if (devProject.isEngineUpgrade()) {
            if (devContracts.contractSlots[devContracts.activeContractSlotIndex].upgradeStatTargets[0] <= staffDevStats.stats.prog && devContracts.contractSlots[devContracts.activeContractSlotIndex].upgradeStatTargets[1] <= staffDevStats.stats.scenario && devContracts.contractSlots[devContracts.activeContractSlotIndex].upgradeStatTargets[2] <= staffDevStats.stats.graph && devContracts.contractSlots[devContracts.activeContractSlotIndex].upgradeStatTargets[3] <= staffDevStats.stats.sound) {
                events.enqueueGameEvent(DeferredGameEventKind.DEV_COMPLETE, 0, 0);
            }
        } else if ((devProject.isTraining()) && devProject.statTargets[0] <= staffDevStats.stats.prog && devProject.statTargets[1] <= staffDevStats.stats.scenario && devProject.statTargets[2] <= staffDevStats.stats.graph && devProject.statTargets[3] <= staffDevStats.stats.sound) {
            events.enqueueGameEvent(DeferredGameEventKind.DEV_COMPLETE, 0, 0);
        }
    }

    private void tickTutorialIdleWeekSimulation() {
        WeeklySimulationTick.tickTutorialIdleWeekSimulation(this);
    }

    private void tickActiveOfficeSimulationEpilogue() {
        processDeferredGameEventQueue();
        banners.refreshProjectBannerPages();
        if (economy.themePopularity < 0) {
            economy.themePopularity = 0;
        }
        if (economy.themePopularity > 100) {
            economy.themePopularity = 100;
        }
        updateSoftkeyBar();
    }

    public static int calcItemUseDevPointCost(int catalogIndex) {
        return items.calcUseDevPointCost(catalogIndex);
    }

    public static int hireOrFireStaff(int fireFlag, int rosterId, int roleType) {
        office.selectedStaffRosterId = rosterId;
        StaffMember staffMember = office.staffMembers[office.selectedStaffRosterId];
        if (fireFlag != 0) {
            office.currentOfficeEntityIndex = staffMember.officeEntityIndex;
            OfficeEntity officeEntity = office.officeEntities[office.currentOfficeEntityIndex];
            office.deskSlots[staffMember.assignedDeskSlot].staffRosterId = -1;
            OfficeSpriteSlot firedBodySprite = sprites.officeSpriteLayer.sprites[officeEntity.bodySpriteSlot];
            firedBodySprite.inUse = 0;
            officeEntity.active = 0;
            officeEntity.actionTimer = 0;
            officeEntity.actionAnimFrame = 0;
            staffMember.deskPresenceFlag = 0;
            staffMember.deskSlotIndex = -1;
            office.officeDeskAssignments[officeEntity.deskSlotIndex].staffRosterId = -1;
            staffMember.employmentStatus = 1;
            sprites.spritePoolDirty = 1;
            return 0;
        }
        office.currentOfficeEntityIndex = -1;
        int freeEntitySlotIndex = 0;
        while (true) {
            if (freeEntitySlotIndex >= office.officeEntities.length) {
                break;
            }
            if (office.officeEntities[freeEntitySlotIndex].active == 0) {
                office.currentOfficeEntityIndex = freeEntitySlotIndex;
                break;
            }
            freeEntitySlotIndex++;
        }
        sprites.lastAllocatedSpriteSlot = sprites.allocateSpriteSlot(-1, 0, 0, 0, 0, 0, 0, 0);
        if (office.currentOfficeEntityIndex < 0 || sprites.lastAllocatedSpriteSlot < 0) {
            return -1;
        }
        if (roleType == 0) {
            office.pendingDeskAssignSlot = -1;
            int freeDeskSlotIndex = 0;
            while (true) {
                if (freeDeskSlotIndex >= office.staffSlotCount) {
                    break;
                }
                if (office.officeDeskAssignments[freeDeskSlotIndex].staffRosterId == -1) {
                    office.pendingDeskAssignSlot = freeDeskSlotIndex;
                    break;
                }
                freeDeskSlotIndex++;
            }
        }
        if ((roleType != 0 || office.pendingDeskAssignSlot < 0) && roleType != 1 && roleType != 2) {
            return -1;
        }
        OfficeEntity officeEntity = office.officeEntities[office.currentOfficeEntityIndex];
        staffMember.employmentStatus = 2;
        staffMember.officeEntityIndex = office.currentOfficeEntityIndex;
        if (roleType == 0) {
            staffMember.deskSlotIndex = office.pendingDeskAssignSlot;
            office.officeDeskAssignments[office.pendingDeskAssignSlot].staffRosterId = office.selectedStaffRosterId;
            office.officeDeskAssignments[office.pendingDeskAssignSlot].statBoostUsedFlag = 0;
            officeEntity.deskSlotIndex = office.pendingDeskAssignSlot;
        }
        officeEntity.rosterId = office.selectedStaffRosterId;
        officeEntity.roleType = roleType;
        sprites.allocateSpriteSlot(1, -999, 0, 0, 64, 16, 32, 30);
        OfficeSpriteSlot hiredBodySprite = sprites.officeSpriteLayer.sprites[sprites.lastAllocatedSpriteSlot];
        hiredBodySprite.staffIndex = office.currentOfficeEntityIndex;
        officeEntity.bodySpriteSlot = sprites.lastAllocatedSpriteSlot;
        officeEntity.active = 1;
        officeEntity.bodySpriteId = staffMember.bodySpriteId;
        officeEntity.faceSpriteId = staffMember.faceSpriteId;
        officeEntity.atDeskFlag = roleType == 0 ? 1 : 0;
        office.setStaffIdle(office.currentOfficeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE);
        officeEntity.walkStepCount = 0;
        officeEntity.idleAnimTick = 0;
        officeEntity.walkStridePhase = 0;
        office.setDeskArrival(office.currentOfficeEntityIndex, OfficeRuntimeState.StaffDeskArrivalPhase.NONE);
        officeEntity.staminaCurrent = staffMember.staminaMax;
        officeEntity.exhaustedFlag = 0;
        officeEntity.workAnimTimer = 0;
        officeEntity.arrivalDeskIndex = OfficeSpriteState.OFFICE_WALK_NODE_DESK_0;
        officeEntity.socialBoostPendingFlag = 0;
        officeEntity.actionCooldownTick = 0;
        office.setEntityBehavior(office.currentOfficeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.IDLE);
        officeEntity.socialVisitIncomingCount = 0;
        officeEntity.socialVisitTargetRosterId = 0;
        for (int walkTrailResetIndex = 0; walkTrailResetIndex < officeEntity.walkHistoryScreen.length; walkTrailResetIndex++) {
            officeEntity.walkHistoryScreen[walkTrailResetIndex] = new Vec2(0, 0);
        }
        officeEntity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN;
        officeEntity.walkTargetDesk = OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN;
        OfficeWalkCoordHelper.assignStaffTargetCoords(officeEntity.deskSlot, office.currentOfficeEntityIndex, 0);
        if (office.currentOfficeEntityIndex + 1 > office.officeEntityHighWater) {
            office.officeEntityHighWater = office.currentOfficeEntityIndex + 1;
        }
        if (sprites.lastAllocatedSpriteSlot + 1 > sprites.spritePoolHighWater) {
            sprites.spritePoolHighWater = sprites.lastAllocatedSpriteSlot + 1;
        }
        return 0;
    }

    public static int calcStaffStatPoints(int rosterId, int statCategoryIndex, int jobId, int bonusStatPoints) {
        int jobScaledBaseStat = (office.staffMembers[rosterId].stats.axes[statCategoryIndex].basePoints * catalog.jobDefinitions[jobId].trainingFanGainByLevel[statCategoryIndex]) / 100;
        int[] jobUnlockStatBonusByCategory = new int[4];
        if (office.staffMembers[rosterId].jobUnlockTier == catalog.jobDefinitions[jobId].unlockOfficeTier) {
            if (office.staffMembers[rosterId].jobUnlockTier == 1) {
                jobUnlockStatBonusByCategory[0] = (office.staffMembers[rosterId].stats.axes[0].basePoints * 20) / 100;
            }
            if (office.staffMembers[rosterId].jobUnlockTier == 2) {
                jobUnlockStatBonusByCategory[1] = (office.staffMembers[rosterId].stats.axes[1].basePoints * 20) / 100;
            }
            if (office.staffMembers[rosterId].jobUnlockTier == 3) {
                jobUnlockStatBonusByCategory[2] = (office.staffMembers[rosterId].stats.axes[2].basePoints * 20) / 100;
            }
            if (office.staffMembers[rosterId].jobUnlockTier == 4) {
                jobUnlockStatBonusByCategory[3] = (office.staffMembers[rosterId].stats.axes[3].basePoints * 20) / 100;
            }
            if (office.staffMembers[rosterId].jobUnlockTier == 5) {
                jobUnlockStatBonusByCategory[2] = (office.staffMembers[rosterId].stats.axes[3].basePoints * 30) / 100;
            }
            if (office.staffMembers[rosterId].jobUnlockTier == 6) {
                jobUnlockStatBonusByCategory[0] = (office.staffMembers[rosterId].stats.axes[0].basePoints * 20) / 100;
                jobUnlockStatBonusByCategory[1] = (office.staffMembers[rosterId].stats.axes[1].basePoints * 20) / 100;
            }
            if (office.staffMembers[rosterId].jobUnlockTier == 7) {
                jobUnlockStatBonusByCategory[0] = (office.staffMembers[rosterId].stats.axes[0].basePoints * 10) / 100;
                jobUnlockStatBonusByCategory[1] = (office.staffMembers[rosterId].stats.axes[1].basePoints * 10) / 100;
                jobUnlockStatBonusByCategory[2] = (office.staffMembers[rosterId].stats.axes[2].basePoints * 10) / 100;
                jobUnlockStatBonusByCategory[3] = (office.staffMembers[rosterId].stats.axes[3].basePoints * 10) / 100;
            }
            if (office.staffMembers[rosterId].jobUnlockTier == 8) {
                jobUnlockStatBonusByCategory[0] = (office.staffMembers[rosterId].stats.axes[0].basePoints * 30) / 100;
            }
            if (office.staffMembers[rosterId].jobUnlockTier == 9) {
                jobUnlockStatBonusByCategory[0] = (office.staffMembers[rosterId].stats.axes[0].basePoints * 50) / 100;
            }
        }
        int rawStatTotal = jobScaledBaseStat + jobUnlockStatBonusByCategory[statCategoryIndex] + office.staffMembers[rosterId].stats.axes[statCategoryIndex].trainedPoints + bonusStatPoints;
        int clampedStatTotal = rawStatTotal > 0 ? rawStatTotal : 1;
        if (clampedStatTotal > 999) {
            return 999;
        }
        return clampedStatTotal;
    }

    static int registerReleasedGameProject(int releaseIndex, int slotState, String title, int leadStaffRosterId, int hardSpriteIndex, int salesStartYear, int salesStartMonth, int salesEndYear, int salesEndMonth, int themeStatPoints, int genrePoints, int cumulativeSales, int baseCost, int devCostMan, int salesWeightPercent, int registerField15, int registerField16, int devBudgetMan) {
        devProject.activeSlot = -1;
        int freeProjectSlotIndex = 0;
        while (true) {
            if (freeProjectSlotIndex >= devProject.slots.length) {
                break;
            }
            if (devProject.slots[freeProjectSlotIndex].slotState == 0) {
                devProject.activeSlot = freeProjectSlotIndex;
                break;
            }
            freeProjectSlotIndex++;
        }
        if (devProject.activeSlot >= 0) {
            devProject.slotByReleaseIndex[releaseIndex] = devProject.activeSlot;
            devProject.slots[devProject.activeSlot].genreId = releaseIndex;
            devProject.slots[devProject.activeSlot].title = title;
            devProject.slots[devProject.activeSlot].leadStaffRosterId = leadStaffRosterId;
            devProject.slots[devProject.activeSlot].slotState = slotState;
            devProject.slots[devProject.activeSlot].salesStartWeek = ((salesStartYear - 1) * 48) + ((salesStartMonth - 1) * 4) + 0;
            if (salesEndYear == -1) {
                devProject.slots[devProject.activeSlot].salesEndWeek = -1;
            } else {
                devProject.slots[devProject.activeSlot].salesEndWeek = ((salesEndYear - 1) * 48) + ((salesEndMonth - 1) * 4) + 0;
            }
            devProject.slots[devProject.activeSlot].themeStatPoints = themeStatPoints;
            devProject.slots[devProject.activeSlot].genrePoints = genrePoints;
            devProject.slots[devProject.activeSlot].baseCost = baseCost;
            devProject.slots[devProject.activeSlot].hardSpriteIndex = hardSpriteIndex;
            devProject.slots[devProject.activeSlot].cumulativeSales = cumulativeSales;
            devProject.slots[devProject.activeSlot].devCostMan = devCostMan;
            devProject.slots[devProject.activeSlot].genreSalesWeightPercent = salesWeightPercent;
            devProject.slots[devProject.activeSlot].registerField15 = registerField15;
            devProject.slots[devProject.activeSlot].registerField16 = registerField16;
            devProject.slots[devProject.activeSlot].devBudgetMan = devBudgetMan;
            if (devProject.activeSlot + 1 > devProject.slotCountMax) {
                devProject.slotCountMax = devProject.activeSlot + 1;
            }
            DevProjectSlot registeredSlot = devProject.slots[devProject.activeSlot];
            RdgsLog.d("PlatformMarket: catalog AddHard releaseIndex=" + releaseIndex
                    + " slot=" + devProject.activeSlot
                    + " state=" + competitorSlotStateLabel(slotState)
                    + " company=" + resolveCompanyDisplayName(leadStaffRosterId)
                    + " title=\"" + title + "\""
                    + " startWeek=" + registeredSlot.salesStartWeek
                    + (registeredSlot.salesEndWeek >= 0 ? " endWeek=" + registeredSlot.salesEndWeek : ""));
        }
        return devProject.activeSlot;
    }

    private static String competitorSlotStateLabel(int slotState) {
        switch (slotState) {
            case 1:
                return "scheduled";
            case 2:
                return "on_sale";
            case 3:
                return "delisted";
            default:
                return "state" + slotState;
        }
    }

    private static void logPlatformMarketSnapshot(String phase) {
        int scheduledCount = 0;
        int onSaleCount = 0;
        int delistedCount = 0;
        StringBuilder onSaleTitles = new StringBuilder();
        StringBuilder nextReleaseTitles = new StringBuilder();
        for (int slotIndex = 0; slotIndex < devProject.slotCountMax; slotIndex++) {
            DevProjectSlot slot = devProject.slots[slotIndex];
            if (slot.slotState == 1) {
                scheduledCount++;
                if (nextReleaseTitles.length() > 0) {
                    nextReleaseTitles.append("; ");
                }
                nextReleaseTitles.append(resolveCompanyDisplayName(slot.leadStaffRosterId))
                        .append(": \"").append(slot.title).append("\"@w").append(slot.salesStartWeek);
            } else if (slot.slotState == 2) {
                onSaleCount++;
                if (onSaleTitles.length() > 0) {
                    onSaleTitles.append("; ");
                }
                onSaleTitles.append(resolveCompanyDisplayName(slot.leadStaffRosterId))
                        .append(": \"").append(slot.title).append("\"");
            } else if (slot.slotState == 3) {
                delistedCount++;
            }
        }
        RdgsLog.i("PlatformMarket: " + phase + " weekIndex=" + clock.weekIndex
                + " scheduled=" + scheduledCount + " on_sale=" + onSaleCount + " delisted=" + delistedCount);
        if (onSaleCount > 0) {
            RdgsLog.i("PlatformMarket: on_sale now: " + onSaleTitles);
        }
        if (scheduledCount > 0) {
            RdgsLog.i("PlatformMarket: upcoming: " + nextReleaseTitles);
        }
    }

    static int registerStaffDefinition(int specialStaffSlotIndex, int hireRoleCategory, String defaultName, String displayName, int bodySpriteId, int faceSpriteId, int ageYears, int jobTitleIndex, int hireFeeMan, int weeklyStatGain, int staminaMaxUnits, int baseStat0, int baseStat1, int baseStat2, int baseStat3, int trainingStaminaRemaining, int jobId, int jobUnlockTier, int jobLevel0, int jobLevel1, int jobLevel2, int jobLevel3, int jobLevel4, int jobLevel5, int jobLevel6, int jobLevel7, String bioLine) {
        office.selectedStaffRosterId = -1;
        int freeRosterSlotIndex = 0;
        while (true) {
            if (freeRosterSlotIndex >= office.staffMembers.length) {
                break;
            }
            if (office.staffMembers[freeRosterSlotIndex].employmentStatus == -1) {
                office.selectedStaffRosterId = freeRosterSlotIndex;
                break;
            }
            freeRosterSlotIndex++;
        }
        if (office.selectedStaffRosterId >= 0) {
            StaffMember staffMember = office.staffMembers[office.selectedStaffRosterId];
            office.specialStaffRosterIdBySlot[specialStaffSlotIndex] = office.selectedStaffRosterId;
            staffMember.specialStaffSlot = specialStaffSlotIndex;
            staffMember.hireRoleCategory = hireRoleCategory;
            staffMember.defaultName = defaultName;
            staffMember.displayName = displayName;
            staffMember.employmentStatus = 1;
            staffMember.bodySpriteId = (byte) bodySpriteId;
            staffMember.faceSpriteId = (byte) faceSpriteId;
            staffMember.ageYears = ageYears;
            staffMember.trainingStaminaRemaining = trainingStaminaRemaining;
            staffMember.jobTitleIndex = jobTitleIndex;
            staffMember.hireFeeMan = hireFeeMan;
            staffMember.weeklyStatGain = weeklyStatGain;
            staffMember.staminaMax = staminaMaxUnits * 10;
            staffMember.stats.axes[0].basePoints = baseStat0;
            staffMember.stats.axes[1].basePoints = baseStat1;
            staffMember.stats.axes[2].basePoints = baseStat2;
            staffMember.stats.axes[3].basePoints = baseStat3;
            staffMember.stats.axes[4].basePoints = 50;
            staffMember.jobId = jobId;
            staffMember.jobUnlockTier = jobUnlockTier;
            staffMember.jobLevelByJobId[0] = jobLevel0;
            staffMember.jobLevelByJobId[1] = jobLevel1;
            staffMember.jobLevelByJobId[2] = jobLevel2;
            staffMember.jobLevelByJobId[3] = jobLevel3;
            staffMember.jobLevelByJobId[4] = jobLevel4;
            staffMember.jobLevelByJobId[5] = jobLevel5;
            staffMember.jobLevelByJobId[6] = jobLevel6;
            staffMember.jobLevelByJobId[7] = jobLevel7;
            staffMember.bioLine = bioLine;
            if (staffMember.jobLevelByJobId[staffMember.jobId] == 0) {
                staffMember.jobLevelByJobId[staffMember.jobId] = 1;
            }
            if (office.selectedStaffRosterId + 1 > office.staffRosterSize) {
                office.staffRosterSize = office.selectedStaffRosterId + 1;
            }
        }
        return office.selectedStaffRosterId;
    }

    public static String formatManAsThousands(int valueMan, boolean prefixDollar) {
        if (UiStringTable.isJapaneseLocale()) {
            return new StringBuffer(String.valueOf(valueMan)).toString() + "万";
        }
        int scaledValue = !prefixDollar ? valueMan * 10 : valueMan;
        int absoluteValue = scaledValue >= 0 ? scaledValue : scaledValue * (-1);
        StringBuffer stringBuffer = new StringBuffer(String.valueOf(absoluteValue));
        if (prefixDollar) {
            if (absoluteValue < 10) {
                stringBuffer.insert(0, "0.");
            } else {
                stringBuffer.insert(stringBuffer.length() - 1, ".");
            }
            if (scaledValue < 0) {
                stringBuffer.insert(0, "-");
            }
            stringBuffer.insert(0, "$");
        } else if (scaledValue < 0) {
            stringBuffer.insert(0, "-");
        }
        return stringBuffer.toString() + "K";
    }

    public static String formatNumberWithCommas(long value) {
        int commaInsertIndex = 0;
        if (value >= 0) {
            StringBuffer stringBuffer = new StringBuffer(String.valueOf(value));
            while (commaInsertIndex < stringBuffer.length() / 4) {
                stringBuffer.insert((stringBuffer.length() - ((commaInsertIndex + 1) * 3)) - commaInsertIndex, ",");
                commaInsertIndex++;
            }
            return stringBuffer.toString();
        }
        StringBuffer absoluteValueBuffer = new StringBuffer(String.valueOf(-value));
        while (commaInsertIndex < absoluteValueBuffer.length() / 4) {
            absoluteValueBuffer.insert((absoluteValueBuffer.length() - ((commaInsertIndex + 1) * 3)) - commaInsertIndex, ",");
            commaInsertIndex++;
        }
        return "-" + absoluteValueBuffer.toString();
    }

    public static String formatMoneyMan(long valueMan, boolean prefixDollar) {
        if (UiStringTable.isJapaneseLocale()) {
            return formatNumberWithCommas(valueMan) + "万";
        }
        String formattedThousands = formatDecimalThousandsString(valueMan);
        if (prefixDollar) {
            formattedThousands = "$" + formattedThousands;
        }
        return formattedThousands + "K";
    }

    public static void rebuildOfficeSpritePool(int officeSizeTier, int relocateStaffFlag) {
        sprites.officeSizeTier = officeSizeTier;
        for (int propIndex = 0; propIndex < sprites.officePropSpriteCount; propIndex++) {
            sprites.officeSpriteLayer.sprites[sprites.officePropSpriteSlotIds[propIndex]].inUse = 0;
        }
        sprites.officePropSpriteCount = 0;
        OfficeWalkNode[] walkNodes = sprites.officeSpriteLayer.walkNodes;
        for (int walkNodeIndex = 0; walkNodeIndex < walkNodes.length; walkNodeIndex++) {
            walkNodes[walkNodeIndex].virtualX = 0;
            walkNodes[walkNodeIndex].virtualY = 0;
        }
        loadAndParseDataFile(officeSizeTier);
        OfficeWalkNode staffSpawnNode = walkNodes[OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN];
        OfficeWalkNode boothStaffSpawnNode = walkNodes[OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN];
        if (boothStaffSpawnNode.virtualX == 0 && boothStaffSpawnNode.virtualY == 0
                && (staffSpawnNode.virtualX != 0 || staffSpawnNode.virtualY != 0)) {
            boothStaffSpawnNode.virtualX = staffSpawnNode.virtualX;
            boothStaffSpawnNode.virtualY = staffSpawnNode.virtualY;
        }
        int bodyTextureId = sprites.seatedBodyCropPresets[officeSizeTier].bodyImageId();
        if (officeSizeTier == 0) {
            sprites.officePropSpriteSlotIds[sprites.officePropSpriteCount++] = sprites.allocateSpriteSlot(bodyTextureId, 46, 61, 100, 0, 33, 46, 32);
            sprites.officePropSpriteSlotIds[sprites.officePropSpriteCount++] = sprites.allocateSpriteSlot(bodyTextureId, 79, 61, 133, 0, 17, 46, 22);
        } else if (officeSizeTier == 1) {
            sprites.officePropSpriteSlotIds[sprites.officePropSpriteCount++] = sprites.allocateSpriteSlot(bodyTextureId, 82, 36, 96, 46, 30, 48, 39);
            sprites.officePropSpriteSlotIds[sprites.officePropSpriteCount++] = sprites.allocateSpriteSlot(bodyTextureId, 112, 36, 126, 46, 18, 48, 24);
            sprites.officePropSpriteSlotIds[sprites.officePropSpriteCount++] = sprites.allocateSpriteSlot(0, 38, 145, 0, 0, 46, 46, 30);
            sprites.officePropSpriteSlotIds[sprites.officePropSpriteCount++] = sprites.allocateSpriteSlot(0, 109, 162, 147, 0, 49, 34, 34);
        } else if (officeSizeTier == 2) {
            sprites.officePropSpriteSlotIds[sprites.officePropSpriteCount++] = sprites.allocateSpriteSlot(bodyTextureId, 113, 27, 100, 94, 20, 49, 15);
            sprites.officePropSpriteSlotIds[sprites.officePropSpriteCount++] = sprites.allocateSpriteSlot(bodyTextureId, 133, 27, 120, 94, 30, 49, 30);
            sprites.officePropSpriteSlotIds[sprites.officePropSpriteCount++] = sprites.allocateSpriteSlot(0, 41, 147, 46, 0, 78, 55, 36);
        }
        office.staffSlotCount = OfficeUpgradeAction.staffSlotCountByOfficeTier[officeSizeTier];
        if (officeSizeTier == 0) {
            sprites.furnitureCropRow = 0;
            sprites.seatedBodyCropRow = 0;
            sprites.walkingBodyCropRow = 0;
            jobFair.applyOfficeTierUnlocks(officeSizeTier);
        } else if (officeSizeTier == 1) {
            sprites.furnitureCropRow = 1;
            sprites.seatedBodyCropRow = 1;
            sprites.walkingBodyCropRow = 1;
            jobFair.applyOfficeTierUnlocks(officeSizeTier);
        } else if (officeSizeTier == 2) {
            sprites.furnitureCropRow = 1;
            sprites.seatedBodyCropRow = 2;
            sprites.walkingBodyCropRow = 2;
            jobFair.applyOfficeTierUnlocks(officeSizeTier);
        }
        if (relocateStaffFlag == OfficeSpriteState.REBUILD_OFFICE_RELOCATE_STAFF) {
            int assignedDeskCount = 0;
            for (int deskSlotIndex = 0; deskSlotIndex < 9; deskSlotIndex++) {
                if (office.officeDeskAssignments[deskSlotIndex].staffRosterId >= 0 && (assignedDeskCount = assignedDeskCount + 1) > office.staffSlotCount) {
                    hireOrFireStaff(1, office.officeDeskAssignments[deskSlotIndex].staffRosterId, 0);
                }
            }
            for (int deskSlotIndex = 0; deskSlotIndex < 9; deskSlotIndex++) {
                if (office.officeDeskAssignments[deskSlotIndex].staffRosterId >= 0 && office.staffMembers[office.officeDeskAssignments[deskSlotIndex].staffRosterId].assignedDeskSlot >= office.staffSlotCount) {
                    for (int openDeskSlotIndex = 0; openDeskSlotIndex < office.staffSlotCount; openDeskSlotIndex++) {
                        if (office.deskSlots[openDeskSlotIndex].staffRosterId == -1) {
                            office.deskSlots[openDeskSlotIndex].staffRosterId = office.officeDeskAssignments[deskSlotIndex].staffRosterId;
                            office.staffMembers[office.officeDeskAssignments[deskSlotIndex].staffRosterId].assignedDeskSlot = openDeskSlotIndex;
                            break;
                        }
                    }
                }
            }
            for (int officeEntityIndex = 0; officeEntityIndex < office.officeEntityHighWater; officeEntityIndex++) {
                OfficeEntity entity = office.officeEntities[officeEntityIndex];
                if (entity.active > 0) {
                    if (entity.roleType == 2) {
                        entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN;
                        entity.walkTargetDesk = OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN;
                    } else {
                        entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN;
                    }
                    entity.socialBoostPendingFlag = 0;
                    entity.arrivalDeskIndex = OfficeSpriteState.OFFICE_WALK_NODE_DESK_0;
                    entity.socialVisitIncomingCount = 0;
                    entity.socialVisitTargetRosterId = 0;
                    office.setEntityBehavior(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.IDLE);
                    entity.atDeskFlag = entity.roleType == 0 ? 1 : 0;
                    entity.actionTimer = 0;
                    entity.actionAnimFrame = 0;
                    entity.arrivalDeskIndex = -1;
                    OfficeWalkCoordHelper.assignStaffTargetCoords(entity.deskSlot, officeEntityIndex, 0);
                }
            }
            sprites.layoutFurnitureSprites(officeSizeTier, sprites.furnitureCropRow);
            sprites.layoutSeatedStaffSprites(officeSizeTier, sprites.seatedBodyCropRow);
            sprites.layoutWalkingStaffSprites(officeSizeTier, sprites.walkingBodyCropRow);
        }
    }

    public static void startOfficeEntityAction(int entityIndex, int actionKind, int durationTicks, int concurrentThreshold, int forceFlag) {
        int activeActionCount = 0;
        for (int slotIndex = 0; slotIndex < office.officeEntityHighWater; slotIndex++) {
            if (office.officeEntities[slotIndex].active > 0 && office.officeEntities[slotIndex].actionTimer > 0) {
                activeActionCount++;
            }
        }
        OfficeEntity entity = office.officeEntities[entityIndex];
        if (((concurrentThreshold == 0 || concurrentThreshold > activeActionCount) && entity.actionTimer == 0) || forceFlag == 1) {
            entity.actionTimer = durationTicks;
            entity.actionKind = actionKind;
        }
    }

    public static void enqueueScrollingBanner(String bannerText) {
        banners.enqueueScrolling(bannerText);
    }

    public static int calcItemCatalogPriceMan(int catalogIndex) {
        return items.calcCatalogPriceMan(catalogIndex);
    }

    static int calcWalkAngleDeg(int fromX, int fromY, int toX, int toY) {
        return walkMotionLut.calcWalkAngleDeg(fromX, fromY, toX, toY);
    }

    public static String formatUnitCountDisplay(long unitCount) {
        return UiStringTable.isJapaneseLocale() ? formatNumberWithCommas(unitCount) + "\u672c" : formatNumberWithCommas(unitCount) + " units";
    }

    private static boolean isDevMilestonePauseTimerActive() {
        if (!devProject.isGame() || devProject.progress <= 0) {
            return false;
        }
        int progressPercent = (devProject.progress * 100) / devProject.progressTarget;
        if (progressPercent >= 40 && booth.staffAssignGrid[0][1] == 0 && perks.playerPerkFlags.salesAward40 == 0) {
            return true;
        }
        if (progressPercent >= 80 && booth.staffAssignGrid[0][2] == 0 && perks.playerPerkFlags.themeAward80 == 0) {
            return true;
        }
        return devProject.progress >= devProject.progressTarget;
    }

    public static int getPendingDevAssignGamePhaseId() {
        if (!devProject.isGame() || devProject.progress <= 0) {
            return -1;
        }
        int progressPercent = (devProject.progress * 100) / devProject.progressTarget;
        if (progressPercent >= 80 && booth.staffAssignGrid[0][2] == 0) {
            return 8;
        }
        if (progressPercent >= 40 && booth.staffAssignGrid[0][1] == 0) {
            return 7;
        }
        return -1;
    }

    private void prioritizePendingDevAssignMilestones() {
        int pendingAssignPhaseId = getPendingDevAssignGamePhaseId();
        if (pendingAssignPhaseId < 0) {
            return;
        }
        for (int gameEventQueueSlotIndex = 0; gameEventQueueSlotIndex < events.queue.length; gameEventQueueSlotIndex++) {
            if (events.queue[gameEventQueueSlotIndex].isKind(DeferredGameEventKind.BOOTH_MID_FLOOR_TRAINING)) {
                events.queue[gameEventQueueSlotIndex].clear();
            }
        }
        if (screenNav.screenId != ScreenNavigationState.SCREEN_OFFICE || !screenNav.isTutorialIdle()) {
            return;
        }
        if (pendingAssignPhaseId == 8) {
            if (perks.playerPerkFlags.themeAward80 != 0 || events.isQueued(DeferredGameEventKind.THEME_AWARD_BANNER)) {
                return;
            }
            events.enqueueGameEvent(DeferredGameEventKind.THEME_AWARD_BANNER, 0, 0);
            return;
        }
        if (perks.playerPerkFlags.salesAward40 != 0 || events.isQueued(DeferredGameEventKind.SALES_AWARD_BANNER)) {
            return;
        }
        events.enqueueGameEvent(DeferredGameEventKind.SALES_AWARD_BANNER, 0, 0);
    }

    private boolean dispatchQueuedDevAssignMilestoneIfAny() {
        int pendingAssignPhaseId = getPendingDevAssignGamePhaseId();
        if (pendingAssignPhaseId < 0) {
            return false;
        }
        DeferredGameEventKind assignMilestoneKind = pendingAssignPhaseId == 8
                ? DeferredGameEventKind.THEME_AWARD_BANNER
                : DeferredGameEventKind.SALES_AWARD_BANNER;
        for (int gameEventQueueSlotIndex = 0; gameEventQueueSlotIndex < events.queue.length; gameEventQueueSlotIndex++) {
            GameEventQueueEntry queueEntry = events.queue[gameEventQueueSlotIndex];
            if (queueEntry.isKind(assignMilestoneKind)) {
                events.pendingEventSlotIndex = queueEntry.arg1;
                events.deferredGameEventArg = queueEntry.arg2;
                dispatchDeferredOfficeEvent(queueEntry, gameEventQueueSlotIndex);
                queueEntry.clear();
                return true;
            }
        }
        return false;
    }

    public static int calcStaffStatPointsSimple(int rosterId, int statCategoryIndex, int jobId) {
        return calcStaffStatPoints(rosterId, statCategoryIndex, jobId, 0);
    }

    static int manhattanDistance(int fromX, int fromY, int toX, int toY) {
        int deltaX = (-fromX) + toX;
        int deltaY = -((-fromY) + toY);
        if (deltaX == 0 && deltaY == 0) {
            return 0;
        }
        int absDeltaX = deltaX < 0 ? -deltaX : deltaX;
        if (deltaY < 0) {
            deltaY = -deltaY;
        }
        return deltaY + absDeltaX;
    }

    public static String formatPointsMan(int pointsMan) {
        return formatManAsThousands(pointsMan, true);
    }

    public static String formatCostManDisplay(long costMan) {
        return formatMoneyMan(costMan, true);
    }

    static void appendMagazineQuote(String primaryLine, String secondaryLine) {
        releaseCutscene.appendMagazineQuote(primaryLine, secondaryLine);
    }

    private void drawDepthSortedOfficeSprites(IkarCanvas canvas) {
        OfficeWalkCoordHelper.syncWalkingPortraitSpritePositions();
        OfficeDepthSpriteDrawer.draw(canvas, this);
    }

    static int walkVirtualToScreenX(int virtualX, int virtualY) {
        return OfficeWalkCoordHelper.walkVirtualToScreenX(virtualX, virtualY);
    }

    static int walkVirtualToScreenY(int virtualX, int virtualY) {
        return OfficeWalkCoordHelper.walkVirtualToScreenY(virtualX, virtualY);
    }

    public static int randomInt(int exclusiveUpperBound) {
        return Math.abs(gameRandom.nextInt() % exclusiveUpperBound);
    }

    public static String formatMoneyDisplay(long moneyYenMan) {
        return formatMoneyMan(moneyYenMan, true);
    }

    static void assignStaffTargetCoords(int pathNodeId, int entityIndex, int syncCurrentPosFlag) {
        OfficeWalkCoordHelper.assignStaffTargetCoords(pathNodeId, entityIndex, syncCurrentPosFlag);
    }

    static OfficeSpriteSlot resolveVisitTargetBodySprite(OfficeEntity entity) {
        return OfficeWalkCoordHelper.resolveVisitTargetBodySprite(entity);
    }

    static OfficeSpriteSlot resolveDeskNodeBodySprite(OfficeEntity entity) {
        return OfficeWalkCoordHelper.resolveDeskNodeBodySprite(entity);
    }

    public static String formatSalesUnitsDisplay(long unitsTenThousand) {
        if (!UiStringTable.isJapaneseLocale()) {
            unitsTenThousand *= 10;
        }
        if (UiStringTable.isJapaneseLocale()) {
            return formatNumberWithCommas(unitsTenThousand) + "万台";
        }
        long absoluteUnits = unitsTenThousand >= 0 ? unitsTenThousand : (-1) * unitsTenThousand;
        StringBuffer stringBuffer = new StringBuffer(String.valueOf(absoluteUnits));
        if (absoluteUnits < 10) {
            stringBuffer.insert(0, "0.");
        } else {
            for (int commaIndex = 0; commaIndex < (stringBuffer.length() - 1) / 4; commaIndex++) {
                stringBuffer.insert(((stringBuffer.length() - 1) - ((commaIndex + 1) * 3)) - commaIndex, ",");
            }
        }
        if (unitsTenThousand < 0) {
            stringBuffer.insert(0, "-");
        }
        return stringBuffer.toString() + "K";
    }

    private static String formatDecimalThousandsString(long valueMan) {
        long absoluteValue = valueMan >= 0 ? valueMan : (-1) * valueMan;
        StringBuffer stringBuffer = new StringBuffer(String.valueOf(absoluteValue));
        if (absoluteValue < 10) {
            stringBuffer.insert(0, "0.");
        } else {
            for (int commaIndex = 0; commaIndex < (stringBuffer.length() - 1) / 4; commaIndex++) {
                stringBuffer.insert(((stringBuffer.length() - 1) - ((commaIndex + 1) * 3)) - commaIndex, ",");
            }
            stringBuffer.insert(stringBuffer.length() - 1, ".");
        }
        if (valueMan < 0) {
            stringBuffer.insert(0, "-");
        }
        return stringBuffer.toString();
    }

    public static int getStaffStatPoints(int rosterId, int statCategoryIndex) {
        return calcStaffStatPoints(rosterId, statCategoryIndex, office.staffMembers[rosterId].jobId, 0);
    }

    public static String resolveCompanyDisplayName(int profileIndex) {
        return profileIndex == -1 ? economy.activeCompanyName : catalog.companyProfileNameByIndex[profileIndex];
    }

    public static void flushStaffDevBubble(int officeEntityIndex, int flushMode) {
        staffDevStats.flushStaffDevBubble(officeEntityIndex, flushMode);
    }

    private static void loadAndParseDataFile(int officeSizeTierParam) {
        DataFileLoader.loadAndParseDataFile(officeSizeTierParam);
    }

    static void reloadThemeAndConsoleUnlockFromZzData() {
        DataFileLoader.reloadThemeAndConsoleUnlockFromZzData();
    }

    private void serializeGameStateBlob(int activeSaveSlot) {
        GameStateSerializer.serializeGameStateBlob(this, activeSaveSlot);
    }

    static void onStaffArrivedAtTarget(int entityIndex) {
        StaffArrivalRouting.onStaffArrivedAtTarget(entityIndex);
    }

    /** No-op hook for seated staff sprite refresh after layout changes. */
    public static void refreshSeatedStaffSprites() {
    }

    /** No-op hook for walking staff sprite refresh after layout changes. */
    public static void refreshWalkingStaffSprites() {
    }

    static int calcStaffWorkingStatWeight(int rosterId, int workingStatIndex) {
        if (workingStatIndex == 0) {
            return ((getStaffStatPoints(rosterId, 0) * 80) / 200) + 0 + ((getStaffStatPoints(rosterId, 1) * 20) / 200);
        }
        if (workingStatIndex == 1) {
            return ((getStaffStatPoints(rosterId, 0) * 20) / 200) + 0 + ((getStaffStatPoints(rosterId, 1) * 80) / 200);
        }
        if (workingStatIndex == 2) {
            return ((getStaffStatPoints(rosterId, 0) * 20) / 200) + 0 + ((getStaffStatPoints(rosterId, 2) * 80) / 200);
        }
        if (workingStatIndex == 3) {
            return ((getStaffStatPoints(rosterId, 0) * 20) / 200) + 0 + ((getStaffStatPoints(rosterId, 3) * 80) / 200);
        }
        return 0;
    }

    public static void announceNextConsoleUnlock() {
        int unlockCount = 1;
        int[] unlockedConsoleIds = new int[catalog.internalConsoleCount];
        int consoleIndex = 0;
        while (true) {
            if (consoleIndex >= catalog.internalConsoleCount) {
                unlockCount = 0;
                break;
            } else {
                if (catalog.consoleDefinitions[consoleIndex].unlockState == 1) {
                    unlockedConsoleIds[0] = consoleIndex;
                    catalog.consoleDefinitions[consoleIndex].unlockState = 2;
                    break;
                }
                consoleIndex++;
            }
        }
        if (unlockCount > 0) {
            for (int bannerIndex = 0; bannerIndex < unlockCount; bannerIndex++) {
                scrollingBanner.enqueue(IkarStringUtil.formatIndexedPlaceholders(zzData.str(ZzDataStringId.CONSOLE_TYPE_UNLOCK_BANNER), catalog.consoleDefinitions[unlockedConsoleIds[bannerIndex]].displayName), 2);
            }
            scrollingBanner.educationConsoleUnlockBannerText = IkarStringUtil.formatIndexedPlaceholders(zzData.str(ZzDataStringId.CONSOLE_TYPE_UNLOCK_EDUCATION), catalog.consoleDefinitions[unlockedConsoleIds[0]].displayName);
        }
    }

    public static void openLiteVersionStoreListing() {
    }

    private boolean processFrameInputAndSim() {
        return SimulationFrameInputProcessor.process(this);
    }

    synchronized void autosaveAtWeekEnd() {
        long autosaveStartMs = System.currentTimeMillis();
        boot.gameSessionActive = 1;
        economy.companySaveActive = 1;
        economy.snapshotSecondaryProfile(clock.weekIndex);
        updateHallOfFameRecords();
        saveCompanyProfileToSlot();
        serializeGameStateBlob(2);
        long autosaveMs = System.currentTimeMillis() - autosaveStartMs;
        if (autosaveMs > 100L) {
            RdgsLog.w("GameSim: autosaveAtWeekEnd took " + autosaveMs + "ms clock.weekIndex=" + clock.weekIndex);
        }
    }

    static void assignWeeklyDevContracts() {
        devContracts.activeContractSlotCount = 0;
        for (int contractSlotIndex = 0; contractSlotIndex < devContracts.contractSlots.length; contractSlotIndex++) {
            DevContractSlot contractSlot = devContracts.contractSlots[contractSlotIndex];
            if (contractSlot.slotState == 1 && contractSlot.contractOfferCountdownWeeks > 0) {
                contractSlot.contractOfferCountdownWeeks = contractSlot.contractOfferCountdownWeeks - 1;
                contractSlot.slotState = 0;
            }
        }
        devContracts.activeContractSlotCount = 0;
        for (int activeSlotScanIndex = 0; activeSlotScanIndex < devContracts.contractSlots.length; activeSlotScanIndex++) {
            if (devContracts.contractSlots[activeSlotScanIndex].slotState != 0) {
                devContracts.activeContractSlotCount++;
            }
        }
        int weeklyNewContractOfferCount = devContracts.activeContractSlotCount < 2 ? 3 : devContracts.activeContractSlotCount < 4 ? randomInt(2) + 1 : devContracts.activeContractSlotCount < 6 ? randomInt(2) : 0;
        int[] devContractOfferBlockCount = new int[catalog.devContractBlueprintCount];
        for (int occupiedSlotScanIndex = 0; occupiedSlotScanIndex < devContracts.contractSlots.length; occupiedSlotScanIndex++) {
            if (devContracts.contractSlots[occupiedSlotScanIndex].slotState > 0) {
                int occupiedBlueprintId = devContracts.contractSlots[occupiedSlotScanIndex].blueprintId;
                devContractOfferBlockCount[occupiedBlueprintId] = devContractOfferBlockCount[occupiedBlueprintId] + 1;
            }
        }
        for (int blueprintTierGateIndex = 0; blueprintTierGateIndex < catalog.devContractBlueprintCount; blueprintTierGateIndex++) {
            if (catalog.devContractBlueprints[blueprintTierGateIndex].minOfficeTier > sprites.officeSizeTier) {
                devContractOfferBlockCount[blueprintTierGateIndex] = devContractOfferBlockCount[blueprintTierGateIndex] + 1;
            }
        }
        for (int contractOfferAttemptIndex = 0; contractOfferAttemptIndex < weeklyNewContractOfferCount; contractOfferAttemptIndex++) {
            int freeContractSlotIndex = 0;
            while (true) {
                if (freeContractSlotIndex >= devContracts.contractSlots.length) {
                    freeContractSlotIndex = -1;
                    break;
                } else if (devContracts.contractSlots[freeContractSlotIndex].slotState == 0) {
                    break;
                } else {
                    freeContractSlotIndex++;
                }
            }
            int[] eligibleBlueprintIds = new int[catalog.devContractBlueprintCount];
            int eligibleBlueprintCount = 0;
            for (int eligibleBlueprintScanIndex = 0; eligibleBlueprintScanIndex < catalog.devContractBlueprintCount; eligibleBlueprintScanIndex++) {
                if (devContractOfferBlockCount[eligibleBlueprintScanIndex] == 0) {
                    eligibleBlueprintIds[eligibleBlueprintCount] = eligibleBlueprintScanIndex;
                    eligibleBlueprintCount++;
                }
            }
            int selectedBlueprintIndex = eligibleBlueprintCount > 0 ? eligibleBlueprintIds[randomInt(eligibleBlueprintCount)] : -1;
            if (freeContractSlotIndex >= 0 && selectedBlueprintIndex >= 0) {
                devContractOfferBlockCount[selectedBlueprintIndex] = devContractOfferBlockCount[selectedBlueprintIndex] + 1;
                devContracts.contractSlots[freeContractSlotIndex].slotState = 1;
                devContracts.contractSlots[freeContractSlotIndex].blueprintId = selectedBlueprintIndex;
                devContracts.contractSlots[freeContractSlotIndex].contractPayMan = catalog.devContractBlueprints[devContracts.contractSlots[freeContractSlotIndex].blueprintId].contractBasePayMan + (randomInt(3) * 100);
                if (randomInt(10) == 0) {
                    devContracts.contractSlots[freeContractSlotIndex].contractPayMan = (catalog.devContractBlueprints[devContracts.contractSlots[freeContractSlotIndex].blueprintId].contractBasePayMan * 200) / 100;
                } else if (randomInt(5) == 0) {
                    devContracts.contractSlots[freeContractSlotIndex].contractPayMan = (catalog.devContractBlueprints[devContracts.contractSlots[freeContractSlotIndex].blueprintId].contractBasePayMan * 160) / 100;
                } else if (randomInt(5) == 0) {
                    devContracts.contractSlots[freeContractSlotIndex].contractPayMan = (catalog.devContractBlueprints[devContracts.contractSlots[freeContractSlotIndex].blueprintId].contractBasePayMan * 130) / 100;
                }
                devContracts.contractSlots[freeContractSlotIndex].upgradeWeeksRemaining = catalog.devContractBlueprints[devContracts.contractSlots[freeContractSlotIndex].blueprintId].devWeeks;
                devContracts.contractSlots[freeContractSlotIndex].contractOfferCountdownWeeks = catalog.devContractBlueprints[devContracts.contractSlots[freeContractSlotIndex].blueprintId].offerExpiryWeeks;
                devContracts.contractSlots[freeContractSlotIndex].upgradeStatTargets[0] = catalog.devContractBlueprints[devContracts.contractSlots[freeContractSlotIndex].blueprintId].statTargets[0];
                devContracts.contractSlots[freeContractSlotIndex].upgradeStatTargets[1] = catalog.devContractBlueprints[devContracts.contractSlots[freeContractSlotIndex].blueprintId].statTargets[1];
                devContracts.contractSlots[freeContractSlotIndex].upgradeStatTargets[2] = catalog.devContractBlueprints[devContracts.contractSlots[freeContractSlotIndex].blueprintId].statTargets[2];
                devContracts.contractSlots[freeContractSlotIndex].upgradeStatTargets[3] = catalog.devContractBlueprints[devContracts.contractSlots[freeContractSlotIndex].blueprintId].statTargets[3];
            }
        }
    }

    public static int getEngineUpgradeStaffStatSum() {
        return staffDevStats.getEngineUpgradeStaffStatSum();
    }

    public static int getEngineUpgradeProgressPercent() {
        return staffDevStats.getEngineUpgradeProgressPercent();
    }

    public void beginEngineContractFromOffer(int contractSlotIndex) {
        if (contractSlotIndex < 0 || contractSlotIndex >= devContracts.contractSlots.length) {
            RdgsLog.w("GameSim: beginEngineContractFromOffer invalid slot=" + contractSlotIndex);
            return;
        }
        devContracts.activeContractSlotIndex = contractSlotIndex;
        devContracts.contractSlots[devContracts.activeContractSlotIndex].slotState = 2;
        devProject.progress = 1;
        sales.clearSequelSource();
        devProject.setTypeEngineUpgrade();
        pipeline.resetDevProgressStats();
        devProject.progressTarget = 5000;
        itemInventory.resetUseCounts();
        devProject.startWeek = clock.weekIndex;
        devProject.teamSize = devProject.assignedStaffCount;
        projectBanner.selectedPage = 1;
        showMessageDialog(IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2171],
                catalog.devContractBlueprints[devContracts.contractSlots[devContracts.activeContractSlotIndex].blueprintId].name + "\t"
                        + devContracts.contractSlots[devContracts.activeContractSlotIndex].upgradeWeeksRemaining), 0);
    }

    static void unlockEligibleThemes() {
        int unlockCount;
        int[] unlockedThemeIds = new int[catalog.internalThemeCount];
        int[] maxJobLevelByType = new int[10];
        for (int staffSlotIndex = 1; staffSlotIndex < office.staffSlotCount; staffSlotIndex++) {
            if (office.officeDeskAssignments[staffSlotIndex].staffRosterId >= 0) {
                for (int jobTypeIndex = 0; jobTypeIndex < catalog.jobTypeCount; jobTypeIndex++) {
                    if (office.staffMembers[office.officeDeskAssignments[staffSlotIndex].staffRosterId].jobLevelByJobId[jobTypeIndex] > 0 && maxJobLevelByType[jobTypeIndex] < office.staffMembers[office.officeDeskAssignments[staffSlotIndex].staffRosterId].jobLevelByJobId[jobTypeIndex]) {
                        maxJobLevelByType[jobTypeIndex] = office.staffMembers[office.officeDeskAssignments[staffSlotIndex].staffRosterId].jobLevelByJobId[jobTypeIndex];
                    }
                }
            }
        }
        int themeIndex = 0;
        while (true) {
            if (themeIndex >= catalog.internalThemeCount) {
                unlockCount = 0;
                break;
            }
            char meetsUnlockReq = (catalog.themeDefinitions[themeIndex].unlockRequiredJobIndex == 0 && catalog.themeDefinitions[themeIndex].unlockRequiredJobLevel == 0) ? (char) 1 : maxJobLevelByType[catalog.themeDefinitions[themeIndex].unlockRequiredJobIndex] >= catalog.themeDefinitions[themeIndex].unlockRequiredJobLevel ? (char) 1 : (char) 0;
            if (catalog.themeDefinitions[themeIndex].unlockState <= 1 && meetsUnlockReq > 0) {
                unlockedThemeIds[0] = themeIndex;
                catalog.themeDefinitions[themeIndex].unlockState = 2;
                unlockCount = 1;
                break;
            }
            themeIndex++;
        }
        if (unlockCount > 0) {
            for (int bannerIndex = 0; bannerIndex < unlockCount; bannerIndex++) {
                scrollingBanner.enqueue(IkarStringUtil.formatIndexedPlaceholders(zzData.str(ZzDataStringId.THEME_UNLOCK_BANNER), catalog.themeDefinitions[unlockedThemeIds[bannerIndex]].name), 1);
            }
        }
    }

    synchronized void dispatchInputAction() {
        if (input.actionCode == GameInputState.INPUT_CANCEL && !acceptsDispatchInputOnCurrentScreen()) {
            resetToOfficeFromDispatchCancel();
            return;
        }
        if (screenNav.isTutorialIdle() && screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE) {
            dispatchTutorialIdleOfficeInput();
            return;
        }
        advanceReleaseCutsceneOnBackInput();
    }

    private static boolean acceptsDispatchInputOnCurrentScreen() {
        if (screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE || screenNav.screenId < ScreenNavigationState.SCREEN_OFFICE) {
            return true;
        }
        switch (screenNav.screenId) {
            case ScreenNavigationState.SCREEN_OVERLAY_2:
            case ScreenNavigationState.SCREEN_OVERLAY_4:
            case ScreenNavigationState.SCREEN_TITLE_HUB:
            case ScreenNavigationState.SCREEN_OPTIONS_MENU:
            case ScreenNavigationState.SCREEN_MESSAGE:
            case ScreenNavigationState.SCREEN_CONFIRM:
            case ScreenNavigationState.SCREEN_BOOTH:
            case ScreenNavigationState.SCREEN_DEV_SETUP:
            case ScreenNavigationState.SCREEN_STAFF_MENU:
            case ScreenNavigationState.SCREEN_STAFF_ASSIGN:
            case ScreenNavigationState.SCREEN_DEV_SLOT_PICK:
            case ScreenNavigationState.SCREEN_RELEASE_CONFIRM:
            case ScreenNavigationState.SCREEN_SEQUEL_PICK:
            case ScreenNavigationState.SCREEN_RESERVED_24:
            case ScreenNavigationState.SCREEN_RELEASE_MESSAGE:
            case ScreenNavigationState.SCREEN_JOB_RETRAIN:
            case ScreenNavigationState.SCREEN_TRAINING_RESULT:
            case ScreenNavigationState.SCREEN_RESERVED_31:
            case ScreenNavigationState.SCREEN_DESK_SWAP:
            case ScreenNavigationState.SCREEN_RESERVED_34:
            case ScreenNavigationState.SCREEN_JOB_FAIR_RECRUIT:
            case ScreenNavigationState.SCREEN_RELEASE_CUTSCENE:
            case ScreenNavigationState.SCREEN_SALES_CHART:
            case ScreenNavigationState.SCREEN_ITEM_SHOP:
            case ScreenNavigationState.SCREEN_ITEM_USE:
            case ScreenNavigationState.SCREEN_ENGINE_CONTRACT_LIST:
            case ScreenNavigationState.SCREEN_ENGINE_CONTRACT_CONFIRM:
            case ScreenNavigationState.SCREEN_TRAINING_POINTS:
            case ScreenNavigationState.SCREEN_GAME_EXPO_BOOTH:
            case ScreenNavigationState.SCREEN_DEVELOP_DEBUG_MENU:
            case ScreenNavigationState.SCREEN_CONVENTION:
            case ScreenNavigationState.SCREEN_YEAR_STATS:
            case ScreenNavigationState.SCREEN_EDUCATION_SHOP:
            case ScreenNavigationState.SCREEN_EDUCATION_RESULT:
            case ScreenNavigationState.SCREEN_HALL_OF_FAME:
            case ScreenNavigationState.SCREEN_GAME_OVER:
            case ScreenNavigationState.SCREEN_ENDING:
            case ScreenNavigationState.SCREEN_DEBUG:
            case ScreenNavigationState.SCREEN_HOF_EDIT:
                return true;
            default:
                return false;
        }
    }

    private static void resetToOfficeFromDispatchCancel() {
        screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
        screenNav.pauseOverlayFlag = 0;
        input.suppressHoldRepeat();
    }

    private void commitManualOfficeSave(boolean logAction) {
        economy.companySaveActive = 1;
        boot.gameSessionActive = 1;
        economy.snapshotPrimaryProfile(clock.weekIndex);
        updateHallOfFameRecords();
        commitCompanySavePhase(0);
        commitCompanySavePhase(1);
        if (logAction) {
        }
    }

    private void dispatchTutorialIdleOfficeInput() {
        if (screenNav.isPauseOverlayOpen()) {
            if (input.actionCode == GameInputState.INPUT_OK) {
                confirm.dialogChoiceIndex = 0;
            }
            return;
        }
        if (projectBanner.selectedPage < 0) {
            projectBanner.selectedPage = 0;
        }
        if (input.actionCode == GameInputState.INPUT_CANCEL) {
            openOfficePauseMenu();
            return;
        }
        if (input.actionCode == GameInputState.INPUT_OK) {
            commitManualOfficeSave(true);
            return;
        }
        if (input.actionCode == GameInputState.INPUT_UP) {
            projectBanner.adjustPage(-1);
            return;
        }
        if (input.actionCode == GameInputState.INPUT_RIGHT || input.actionCode == GameInputState.INPUT_DOWN) {
            projectBanner.adjustPage(1);
            return;
        }
        if (input.actionCode == GameInputState.INPUT_BACK) {
            projectBanner.dispatchBackInput(this);
        }
    }

    private boolean advanceReleaseCutsceneOnBackInput() {
        return ReleaseCutsceneBackInput.advance(this);
    }

    public final void showMessageDialog(String messageText, int returnScreenId) {
        message.showDialog(this, messageText, returnScreenId);
    }

    public final void showAnnouncement(String announcementText, int wrapColumnCount, int linesPerPage) {
        message.showAnnouncement(this, announcementText, wrapColumnCount, linesPerPage);
    }

    public final synchronized void openMessageScreen(String messageText, int returnScreenId, int openMessageScreenFlag, int wrapColumnCount, int linesPerPage, String okButtonLabel, int portraitBodyId, int portraitFaceId) {
        message.open(this, messageText, returnScreenId, openMessageScreenFlag, wrapColumnCount, linesPerPage, okButtonLabel, portraitBodyId, portraitFaceId);
    }

    @Override
    public final void renderScene(IkarCanvas canvas) {
        super.renderScene(canvas);
        viewport.renderOfficeSceneCanvas(canvas, this);
    }

    public final void drawStaffPortraitSprite(IkarCanvas canvas, int x, int y, int bodySpriteId, int faceSpriteId, int poseFrameIndex) {
        StaffPortraitSpriteDrawer.draw(this, canvas, x, y, bodySpriteId, faceSpriteId, poseFrameIndex, 1);
    }

    public final void drawStaffPortraitSprite(IkarCanvas canvas, int x, int y, int bodySpriteId, int faceSpriteId, int poseFrameIndex, int galleryOverlayFlag) {
        StaffPortraitSpriteDrawer.draw(this, canvas, x, y, bodySpriteId, faceSpriteId, poseFrameIndex, galleryOverlayFlag);
    }

    public final void ensureHardSpriteTextureLoaded(IkarBitmap existingTexture, int spriteIndex) {
        if (existingTexture == null) {
            textures.ensureHardSpriteTextureLoaded(this.runtime, spriteIndex);
        }
    }

    @Override
    public final boolean initScene() {
        super.initScene();
        viewport.initSceneDefaults();
        recreateOffscreenStatusBarBitmap();
        this.overlayGameScreenLayer = null;
        this.gameFormInstanceId = 0;
        this.dataArchive = GameDataArchive.getInstance();
        return true;
    }

    @Override
    public final boolean allowTouchWidgetDispatch(TouchEvent touchEvent) {
        if (touchEvent.touchHitComponent.componentKindId != 18) {
            return true;
        }
        int touchEventType = touchEvent.touchEventType;
        int componentCellIndex = touchEvent.touchHitComponent.componentCellIndex;
        return false;
    }

    public final synchronized void loadOfficeFloorAndOverlay(int officeSizeTier) {
        synchronized (this) {
            textures.loadOfficeFloorAndOverlay(this.runtime, officeSizeTier);
        }
    }

    public final synchronized void loadOfficeBackgroundTexture(int backgroundTextureKind, int spriteBaseIndex) {
        synchronized (this) {
            if (AssetTextureState.BackgroundTextureKind.EVENT_PANEL.matches(backgroundTextureKind)) {
                message.messageAdvanceBlinkTick = 0;
                releaseCutscene.releaseCutsceneDropOffset = 0;
                releaseCutscene.releaseCutsceneDropVelocity = 0;
                releaseCutscene.releaseCutsceneStaffBouncePhase[0] = 0;
                releaseCutscene.releaseCutsceneStaffBouncePhase[1] = -2;
                releaseCutscene.releaseCutsceneStaffBouncePhase[2] = -4;
                releaseCutscene.releaseCutsceneStaffBouncePhase[3] = -6;
            }
            if (textures.needsBackgroundReload(backgroundTextureKind, spriteBaseIndex)) {
                textures.loadBackgroundTexture(this.runtime, backgroundTextureKind, spriteBaseIndex);
            }
        }
    }

    @Override
    public final boolean tickScene() {
        RdgsPerf.markSceneTickStart();
        super.tickScene();
        if (this.overlayGameScreenLayer == null || this.overlayGameScreenLayer.sceneLoadProgress != 100) {
            viewport.beginSimTickRender();
            boolean fastForwardWasActive = simPerf.fastForwardSimFlag;
            simPerf.fastForwardSimFlag = false;
            int simTickBurstCount = fastForwardWasActive ? 20 : 1;
            for (int simTickBurstIndex = 0; simTickBurstIndex < simTickBurstCount; simTickBurstIndex++) {
                if (simTickBurstIndex == 0 || isActiveForegroundScene()) {
                    processFrameInputAndSim();
                }
            }
            viewport.endSimTickRender();
        } else {
            this.tickLoop.clearSceneStack();
        }
        RdgsPerf.markSceneTickEnd();
        return true;
    }

    public final void loadOrResetGame(int gameLoadMode, int saveSlotIndex) {
        GameLoadResetHelper.loadOrResetGame(this, gameLoadMode, saveSlotIndex);
    }

    @Override
    public final boolean destroyScene() {
        super.destroyScene();
        if (this.runtime.offscreenCanvas != null) {
            this.runtime.offscreenCanvas.releaseCanvas();
        }
        this.runtime.offscreenCanvas = null;
        if (this.runtime.offscreenBitmap != null) {
            this.runtime.offscreenBitmap.dispose();
        }
        this.runtime.offscreenBitmap = null;
        this.IkarApp.restoreSavedOrientation();
        return true;
    }

    public final void resetFrameTimeBudget() {
        simPerf.resetFrameTimeBudget();
    }

    public final void recreateOffscreenStatusBarBitmap() {
        viewport.recreateOffscreenStatusBarBitmap(this.runtime, this.uiBridge.getViewportWidth());
        resetFrameTimeBudget();
    }

    public final synchronized void commitCompanySavePhase(int phase) {
        if (phase == 1) {
            confirm.returnScreenId = ScreenNavigationState.SCREEN_OFFICE;
            screenNav.screenId = ScreenNavigationState.SCREEN_CONFIRM;
            confirm.dialogKind = 50;
        }
        if (phase == 0) {
            saveCompanyProfileToSlot();
        }
        if (phase == 1) {
            serializeGameStateBlob(1);
        }
        if (phase == 1) {
            confirm.dialogKind = 51;
        }
    }

    public final void runGamePhaseAction(int phaseId, int phaseStaffRosterId) {
        switch (phaseId) {
            case 1:
                runPhaseActionHireStaff(phaseStaffRosterId);
                break;
            case 2:
                gameCatalog.buildCompanyReleaseList(menuNav);
                break;
            case 4:
                runPhaseActionOpenDevPicker();
                break;
            case 5:
                runPhaseActionCalendar();
                break;
            case 6:
            case 7:
            case 8:
                runPhaseActionTrainingStaffPick(phaseId);
                break;
            case 9:
                runPhaseActionReleaseSalesInit();
                break;
            case 10:
                runPhaseActionMagazineReview();
                break;
            case 11:
                runPhaseActionTrainingProgressCalc();
                break;
            case 12:
                runPhaseActionStartDevProject();
                break;
            case 13:
                runPhaseActionStartStaffTraining();
                break;
            case 14:
                runPhaseActionStartAdvancedTraining();
                break;
            default:
                break;
        }
    }

    private void runPhaseActionHireStaff(int phaseStaffRosterId) {
        int hireWelcomeReturnScreenId = 0;
        if (hireOrFireStaff(0, phaseStaffRosterId, 0) >= 0) {
            int freeDeskSlotIndex = 0;
            while (true) {
                if (freeDeskSlotIndex >= office.staffSlotCount) {
                    freeDeskSlotIndex = 0;
                    break;
                } else if (office.deskSlots[freeDeskSlotIndex].staffRosterId == -1) {
                    break;
                } else {
                    freeDeskSlotIndex++;
                }
            }
            office.deskSlots[freeDeskSlotIndex].staffRosterId = phaseStaffRosterId;
            office.staffMembers[phaseStaffRosterId].assignedDeskSlot = freeDeskSlotIndex;
            OfficeEntity officeEntity = office.officeEntities[office.currentOfficeEntityIndex];
            officeEntity.walkTargetDesk = office.staffMembers[phaseStaffRosterId].assignedDeskSlot;
            office.setEntityBehavior(office.currentOfficeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_ASSIGNED);
            int hireWelcomeMessageRoll = randomInt(5);
            String hireWelcomeMessageText = hireWelcomeMessageRoll == 1 ? IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1951], economy.activeCompanyName) : hireWelcomeMessageRoll == 4 ? IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1954], economy.activeCompanyName) : zzData.strings[hireWelcomeMessageRoll + 1950];
            int jobFairListBackupCount = trainingStaffRoster.listCount;
            int[] jobFairListBackupIds = new int[trainingStaffRoster.rosterIds.length];
            for (int jobFairBackupCopyIndex = 0; jobFairBackupCopyIndex < jobFairListBackupCount; jobFairBackupCopyIndex++) {
                jobFairListBackupIds[jobFairBackupCopyIndex] = trainingStaffRoster.rosterIds[jobFairBackupCopyIndex];
            }
            trainingStaffRoster.listCount = 0;
            for (int jobFairBackupFilterIndex = 0; jobFairBackupFilterIndex < jobFairListBackupCount; jobFairBackupFilterIndex++) {
                if (jobFairListBackupIds[jobFairBackupFilterIndex] != phaseStaffRosterId) {
                    int trainingStaffSlotIndex = trainingStaffRoster.listCount;
                    trainingStaffRoster.rosterIds[trainingStaffSlotIndex] = jobFairListBackupIds[jobFairBackupFilterIndex];
                    trainingStaffRoster.listCount++;
                }
            }
            if (trainingStaffRoster.listCount > 0) {
                expo.openHireStaffListSubmenu();
                hireWelcomeReturnScreenId = 19;
            }
            openMessageScreen(hireWelcomeMessageText, hireWelcomeReturnScreenId, 1, 14, 4, office.staffMembers[phaseStaffRosterId].defaultName, office.staffMembers[phaseStaffRosterId].bodySpriteId, office.staffMembers[phaseStaffRosterId].faceSpriteId);
            return;
        }
        return;
    }

    private void runPhaseActionCalendar() {
        CalendarPhaseAction.run();
    }

    public void buildInfoMenuMarketReleaseList() {
        marketList.buildInfoMenuReleaseList();
    }

    private void runPhaseActionOpenDevPicker() {
        menuNav.pickerIndex = 0;
        menuNav.listRowIndex = 0;
        menuNav.pageIndex = 0;
        menuNav.scrollOffset = 0;
        devProject.pickerSlotCount = 0;
        for (int devPickerSlotScanIndex = 0; devPickerSlotScanIndex < devProject.slotCountMax; devPickerSlotScanIndex++) {
            if (devProject.slots[devPickerSlotScanIndex].slotState == 2) {
                int devPickerWriteIndex = devProject.pickerSlotCount;
                devProject.pickerSlotCount = devPickerWriteIndex + 1;
                devProject.pickerSlotOrder[devPickerWriteIndex] = devPickerSlotScanIndex;
            }
        }
        for (int devPickerSortOuterIndex = 0; devPickerSortOuterIndex < devProject.pickerSlotCount; devPickerSortOuterIndex++) {
            for (int devPickerSortInnerIndex = devPickerSortOuterIndex; devPickerSortInnerIndex > 0 && devProject.slots[devProject.pickerSlotOrder[devPickerSortInnerIndex]].cumulativeSales > devProject.slots[devProject.pickerSlotOrder[devPickerSortInnerIndex - 1]].cumulativeSales; devPickerSortInnerIndex--) {
                int devPickerSortSwapTemp = devProject.pickerSlotOrder[devPickerSortInnerIndex - 1];
                devProject.pickerSlotOrder[devPickerSortInnerIndex - 1] = devProject.pickerSlotOrder[devPickerSortInnerIndex];
                devProject.pickerSlotOrder[devPickerSortInnerIndex] = devPickerSortSwapTemp;
            }
        }
        hallOfFame.refreshEntryCount();
        screenNav.screenId = ScreenNavigationState.SCREEN_DEV_PICKER;
        return;
    }

    private void runPhaseActionTrainingStaffPick(int phaseId) {
        trainingStaffRoster.listCount = 0;
        for (int deskSlotTrainingScanIndex = 1; deskSlotTrainingScanIndex < office.staffSlotCount; deskSlotTrainingScanIndex++) {
            if (office.officeDeskAssignments[deskSlotTrainingScanIndex].staffRosterId >= 0) {
                boolean staffEligibleForTrainingRole = phaseId == 6 && office.staffMembers[office.officeDeskAssignments[deskSlotTrainingScanIndex].staffRosterId].jobLevelByJobId[1] > 0;
                if (phaseId == 7 && office.staffMembers[office.officeDeskAssignments[deskSlotTrainingScanIndex].staffRosterId].jobLevelByJobId[2] > 0) {
                    staffEligibleForTrainingRole = true;
                }
                if (phaseId == 8 && office.staffMembers[office.officeDeskAssignments[deskSlotTrainingScanIndex].staffRosterId].jobLevelByJobId[3] > 0) {
                    staffEligibleForTrainingRole = true;
                }
                if (staffEligibleForTrainingRole) {
                    int deskTrainingWriteIndex = trainingStaffRoster.listCount;
                    trainingStaffRoster.listCount = deskTrainingWriteIndex + 1;
                    trainingStaffRoster.rosterIds[deskTrainingWriteIndex] = office.officeDeskAssignments[deskSlotTrainingScanIndex].staffRosterId;
                    office.staffMembers[office.officeDeskAssignments[deskSlotTrainingScanIndex].staffRosterId].promotionCostMan = 0;
                }
            }
        }
        for (int outsourceStaffScanIndex = 0; outsourceStaffScanIndex < office.staffRosterSize; outsourceStaffScanIndex++) {
            if (((phaseId == 6 && office.staffMembers[outsourceStaffScanIndex].hireRoleCategory == 3) || ((phaseId == 7 && office.staffMembers[outsourceStaffScanIndex].hireRoleCategory == 4) || (phaseId == 8 && office.staffMembers[outsourceStaffScanIndex].hireRoleCategory == 5))) && sprites.officeSizeTier >= office.staffMembers[outsourceStaffScanIndex].weeklyStatGain) {
                if (!(office.staffMembers[outsourceStaffScanIndex].specialStaffSlot == 74 || office.staffMembers[outsourceStaffScanIndex].specialStaffSlot == 80 || office.staffMembers[outsourceStaffScanIndex].specialStaffSlot == 86) || gameCatalog.gamesReleasedCount >= 2) {
                    int outsourceTrainingWriteIndex = trainingStaffRoster.listCount;
                    trainingStaffRoster.listCount = outsourceTrainingWriteIndex + 1;
                    trainingStaffRoster.rosterIds[outsourceTrainingWriteIndex] = outsourceStaffScanIndex;
                    office.staffMembers[outsourceStaffScanIndex].promotionCostMan = office.staffMembers[office.staffMembers[outsourceStaffScanIndex].jobTitleIndex].outsourceJobCost;
                }
            }
        }
        menuNav.pickerIndex = 0;
        menuNav.listRowIndex = 0;
        menuNav.scrollOffset = 0;
        booth.subScreenPhase = phaseId - 1;
        screenNav.screenId = ScreenNavigationState.SCREEN_STAFF_MENU;
        StringBuilder assignListLog = new StringBuilder();
        assignListLog.append("phaseId=").append(phaseId)
                .append(" boothPhase=").append(booth.subScreenPhase)
                .append(" count=").append(trainingStaffRoster.listCount)
                .append(" moneyMan=").append(economy.moneyYenMan)
                .append(" officeTier=").append(sprites.officeSizeTier);
        for (int listIndex = 0; listIndex < trainingStaffRoster.listCount; listIndex++) {
            int rosterId = trainingStaffRoster.rosterIds[listIndex];
            StaffMember member = office.staffMembers[rosterId];
            assignListLog.append(" [").append(listIndex).append("]=").append(rosterId)
                    .append(" cat=").append(member.hireRoleCategory)
                    .append(" cost=").append(member.promotionCostMan)
                    .append(" tierReq=").append(member.weeklyStatGain);
        }
        DevAssignMilestone milestone = phaseId == DevAssignMilestone.SOUND_80.assignPhaseId
                ? DevAssignMilestone.SOUND_80
                : phaseId == DevAssignMilestone.GRAPHICS_40.assignPhaseId
                        ? DevAssignMilestone.GRAPHICS_40
                        : null;
        if (milestone != null) {
        }
        return;
    }

    private void runPhaseActionMagazineReview() {
        Game currentGame = gameCatalog.games[gameCatalog.currentGameIndex];
        int reviewCategoryWeightedSum;
        for (int reviewCategoryIndex = 0; reviewCategoryIndex < 4; reviewCategoryIndex++) {
            if (reviewCategoryIndex == 0) {
                reviewCategoryWeightedSum = (((((((staffDevStats.stats.prog * 300) / 100) + 0) + ((staffDevStats.stats.scenario * 200) / 100)) + ((staffDevStats.stats.graph * 100) / 100)) + ((staffDevStats.stats.sound * 100) / 100)) * (randomInt(21) + 90)) / 100;
            } else if (reviewCategoryIndex == 1) {
                reviewCategoryWeightedSum = ((staffDevStats.stats.prog * 200) / 100) + 0 + ((staffDevStats.stats.scenario * 300) / 100) + ((staffDevStats.stats.graph * 100) / 100) + ((staffDevStats.stats.sound * 100) / 100);
                if (randomInt(10) <= 6) {
                    reviewCategoryWeightedSum = (reviewCategoryWeightedSum * 112) / 100;
                }
            } else if (reviewCategoryIndex == 2) {
                reviewCategoryWeightedSum = ((staffDevStats.stats.prog * 100) / 100) + 0 + ((staffDevStats.stats.scenario * 100) / 100) + ((staffDevStats.stats.graph * 250) / 100) + ((staffDevStats.stats.sound * 250) / 100);
            } else if (reviewCategoryIndex == 3) {
                int reviewCreativityBaseWeight = ((staffDevStats.stats.prog * 200) / 100) + 0 + ((staffDevStats.stats.scenario * 170) / 100) + ((staffDevStats.stats.graph * 160) / 100);
                int reviewUsabilityWeightedSum = randomInt(10) <= 1 ? reviewCreativityBaseWeight + ((staffDevStats.stats.sound * 170) / 100) : reviewCreativityBaseWeight + ((staffDevStats.stats.sound * 250) / 100);
                reviewCategoryWeightedSum = randomInt(10) <= 1 ? (reviewUsabilityWeightedSum * 130) / 100 : (reviewUsabilityWeightedSum * 90) / 100;
            } else {
                reviewCategoryWeightedSum = 0;
            }
            if (gameCatalog.gamesReleasedCount == 2) {
                reviewCategoryWeightedSum = (reviewCategoryWeightedSum * 110) / 100;
            }
            if (reviewCategoryWeightedSum <= 40) {
                catalog.reviewCategories[reviewCategoryIndex].score = 1;
            } else if (reviewCategoryWeightedSum <= 100) {
                catalog.reviewCategories[reviewCategoryIndex].score = randomInt(2) + 2;
            } else if (reviewCategoryWeightedSum <= 250) {
                catalog.reviewCategories[reviewCategoryIndex].score = randomInt(3) + 3;
            } else if (reviewCategoryWeightedSum <= 300) {
                catalog.reviewCategories[reviewCategoryIndex].score = randomInt(3) + 4;
            } else if (reviewCategoryWeightedSum <= 400) {
                catalog.reviewCategories[reviewCategoryIndex].score = randomInt(2) + 5;
            } else if (reviewCategoryWeightedSum <= 500) {
                catalog.reviewCategories[reviewCategoryIndex].score = randomInt(2) + 6;
            } else if (reviewCategoryWeightedSum <= 650) {
                catalog.reviewCategories[reviewCategoryIndex].score = randomInt(2) + 7;
            } else if (reviewCategoryWeightedSum <= 1100) {
                catalog.reviewCategories[reviewCategoryIndex].score = randomInt(2) + 8;
            } else if (reviewCategoryWeightedSum <= 1300) {
                catalog.reviewCategories[reviewCategoryIndex].score = (randomInt(4) / 3) + 9;
            } else {
                catalog.reviewCategories[reviewCategoryIndex].score = randomInt(2) + 9;
            }
        }
        if (debug.forcePerfectReviewFlag == 1) {
            debug.forcePerfectReviewFlag = 0;
            catalog.reviewCategories[0].score = 9;
            catalog.reviewCategories[1].score = 9;
            catalog.reviewCategories[2].score = 9;
            catalog.reviewCategories[3].score = 9;
        }
        currentGame.reviewTotal = catalog.reviewCategories[0].score + catalog.reviewCategories[1].score + catalog.reviewCategories[2].score + catalog.reviewCategories[3].score;
        return;
    }

    private void runPhaseActionTrainingProgressCalc() {
        StaffMember staffMember = office.staffMembers[office.selectedStaffRosterId];
        int trainingWeightedBaseStat;
        if (trainingPoints.reviewStatCategoryIndex == 0) {
            trainingWeightedBaseStat = ((staffMember.stats.axes[0].basePoints * 66) / 100) + ((staffMember.stats.axes[1].basePoints * 33) / 100);
            if (catalog.jobDefinitions[staffMember.jobId].unlockOfficeTier == 0) {
                trainingWeightedBaseStat += 30;
            }
            if (catalog.jobDefinitions[staffMember.jobId].unlockOfficeTier == 4) {
                trainingWeightedBaseStat += 50;
            }
        } else if (trainingPoints.reviewStatCategoryIndex == 1) {
            trainingWeightedBaseStat = ((staffMember.stats.axes[0].basePoints * 33) / 100) + ((staffMember.stats.axes[1].basePoints * 66) / 100);
            if (catalog.jobDefinitions[staffMember.jobId].unlockOfficeTier == 1) {
                trainingWeightedBaseStat += 30;
            }
            if (catalog.jobDefinitions[staffMember.jobId].unlockOfficeTier == 5) {
                trainingWeightedBaseStat += 50;
            }
        } else if (trainingPoints.reviewStatCategoryIndex == 2) {
            trainingWeightedBaseStat = ((staffMember.stats.axes[2].basePoints * 80) / 100) + ((staffMember.stats.axes[0].basePoints * 20) / 100);
            if (catalog.jobDefinitions[staffMember.jobId].unlockOfficeTier == 2) {
                trainingWeightedBaseStat += 30;
            }
            if (catalog.jobDefinitions[staffMember.jobId].unlockOfficeTier == 7) {
                trainingWeightedBaseStat -= 50;
            }
        } else if (trainingPoints.reviewStatCategoryIndex == 3) {
            trainingWeightedBaseStat = ((staffMember.stats.axes[3].basePoints * 80) / 100) + ((staffMember.stats.axes[1].basePoints * 20) / 100);
            if (catalog.jobDefinitions[staffMember.jobId].unlockOfficeTier == 3) {
                trainingWeightedBaseStat += 30;
            }
            if (catalog.jobDefinitions[staffMember.jobId].unlockOfficeTier == 7) {
                trainingWeightedBaseStat -= 50;
            }
        } else {
            trainingWeightedBaseStat = 0;
        }
        int trainingBaseStatNormalized = trainingWeightedBaseStat > 0 ? trainingWeightedBaseStat : 1;
        int trainingSuccessPercentRaw = trainingBaseStatNormalized < 15 ? (trainingPoints.trainingPointsBudget / 1) + trainingBaseStatNormalized : trainingBaseStatNormalized < 30 ? (((trainingBaseStatNormalized - 15) * 10) / 15) + 10 + (trainingPoints.trainingPointsBudget / 1) : trainingBaseStatNormalized < 60 ? (((trainingBaseStatNormalized - 30) * 15) / 30) + 20 + (trainingPoints.trainingPointsBudget / 1) : trainingBaseStatNormalized < 100 ? (((trainingBaseStatNormalized - 60) * 10) / 40) + 35 + (trainingPoints.trainingPointsBudget * 1) : trainingBaseStatNormalized < 150 ? (((trainingBaseStatNormalized - 100) * 10) / 50) + 45 + (trainingPoints.trainingPointsBudget * 2) : (trainingPoints.trainingPointsBudget * 5) + 50;
        trainingPoints.trainingSuccessPercentDisplay = trainingSuccessPercentRaw;
        if (trainingSuccessPercentRaw >= 80) {
            trainingPoints.trainingSuccessPercentDisplay = 80;
        }
        if (trainingPoints.trainingSuccessPercentDisplay <= 20) {
            trainingPoints.trainingSuccessPercentDisplay = 20;
            return;
        }
        return;
    }

    private void runPhaseActionStartAdvancedTraining() {
        devProject.progress = 1;
        sales.clearSequelSource();
        devProject.type = DevProjectState.DevProjectType.ADVANCED_TRAINING.id;
        pipeline.resetDevProgressStats();
        for (int devTargetResetIndex = 0; devTargetResetIndex < 4; devTargetResetIndex++) {
            devProject.statTargets[devTargetResetIndex] = 0;
        }
        devProject.statTargets[1] = catalog.genrePickerOptions[devProject.genreId].devStatPoints + catalog.themePickerOptions[devProject.themeId].devStatPoints + catalog.consolePickerOptions[devProject.consoleId].devStatPoints;
        devProject.statTargets[3] = catalog.genrePickerOptions[devProject.genreId].devStatPoints + catalog.themePickerOptions[devProject.themeId].devStatPoints + catalog.consolePickerOptions[devProject.consoleId].devStatPoints;
        devProject.progressTarget = 100;
        itemInventory.resetUseCounts();
        projectBanner.selectedPage = 1;
        screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
        return;
    }

    private void runPhaseActionStartStaffTraining() {
        economy.addMoney(-devProject.currentBudgetMan, 2);
        devProject.progress = 1;
        sales.clearSequelSource();
        devProject.type = DevProjectState.DevProjectType.STAFF_TRAINING.id;
        pipeline.resetDevProgressStats();
        for (int devTargetResetIndex = 0; devTargetResetIndex < 4; devTargetResetIndex++) {
            devProject.statTargets[devTargetResetIndex] = 0;
        }
        devProject.statTargets[0] = catalog.genrePickerOptions[devProject.genreId].devStatPoints + catalog.themePickerOptions[devProject.themeId].devStatPoints + catalog.consolePickerOptions[devProject.consoleId].devStatPoints;
        devProject.statTargets[2] = catalog.genrePickerOptions[devProject.genreId].devStatPoints + catalog.themePickerOptions[devProject.themeId].devStatPoints + catalog.consolePickerOptions[devProject.consoleId].devStatPoints;
        devProject.progressTarget = 100;
        itemInventory.resetUseCounts();
        devProject.startWeek = clock.weekIndex;
        devProject.teamSize = devProject.assignedStaffCount;
        projectBanner.selectedPage = 1;
        showMessageDialog(zzData.strings[1995], 0);
        return;
    }

    private void runPhaseActionStartDevProject() {
        int masterpieceCatalogBonusCap;
        int selectedThemeInternalIndex = catalog.themeInternalIndexById[devProject.selectedThemeId];
        byte devStartCompatTier = catalog.themeConsoleCompatGrid[selectedThemeInternalIndex][catalog.consoleInternalIndexById[devProject.selectedConsoleId]].compatRating;
        StaffDevStatsState.StaffProjectStat.FUN.set(0);
        if (economy.masterpieceGameCount > 0) {
            masterpieceCatalogBonusCap = economy.masterpieceGameCount + 10;
            if (masterpieceCatalogBonusCap > 20) {
                masterpieceCatalogBonusCap = 20;
            }
        } else {
            masterpieceCatalogBonusCap = 0;
        }
        StaffDevStatsState.StaffProjectStat.FUN.set(masterpieceCatalogBonusCap + StaffDevStatsState.StaffProjectStat.FUN.get());
        int yearStatPointsTotal = 0;
        for (int yearStatGridIndex = 0; yearStatGridIndex < 10; yearStatGridIndex++) {
            yearStatPointsTotal += yearEndStats.grid[yearStatGridIndex % 5][yearStatGridIndex / 5].points;
        }
        if (yearStatPointsTotal < 100) {
            StaffDevStatsState.StaffProjectStat.FANS.set(yearStatPointsTotal / 10);
        } else if (yearStatPointsTotal < 500) {
            StaffDevStatsState.StaffProjectStat.FANS.set(((yearStatPointsTotal - 100) / 20) + 10);
        } else if (yearStatPointsTotal < 1500) {
            StaffDevStatsState.StaffProjectStat.FANS.set(((yearStatPointsTotal - 1000) / 50) + 30);
        } else if (yearStatPointsTotal < 3000) {
            StaffDevStatsState.StaffProjectStat.FANS.set(((yearStatPointsTotal - 1500) / 150) + 40);
        } else {
            StaffDevStatsState.StaffProjectStat.FANS.set(50);
        }
        StaffDevStatsState.StaffProjectStat.FANS.set(StaffDevStatsState.StaffProjectStat.FANS.get() + randomInt(3));
        if (sequelSales.sourceGameIndex == -1) {
            if (devStartCompatTier == 0) {
                releaseCutscene.releaseCutsceneOfficeBgIndex = 2;
                releaseCutscene.releaseCutsceneReviewTier = 1;
            } else if (devStartCompatTier == 1) {
                StaffDevStatsState.StaffProjectStat.FUN.addClamped(10);
                playAudioTrack(1, 1);
                releaseCutscene.releaseCutsceneOfficeBgIndex = 0;
            } else if (devStartCompatTier == 2) {
                StaffDevStatsState.StaffProjectStat.FUN.addClamped(20);
                playAudioTrack(1, 1);
                releaseCutscene.releaseCutsceneOfficeBgIndex = 0;
            } else if (devStartCompatTier == 3) {
                playAudioTrack(1, 2);
                releaseCutscene.releaseCutsceneOfficeBgIndex = 1;
            } else if (devStartCompatTier == 4) {
                playAudioTrack(1, 2);
                releaseCutscene.releaseCutsceneOfficeBgIndex = 1;
            } else if (devStartCompatTier == 5) {
                StaffDevStatsState.StaffProjectStat.FUN.addClamped(5);
                releaseCutscene.releaseCutsceneOfficeBgIndex = 2;
                releaseCutscene.releaseCutsceneReviewTier = 2;
            }
            showAnnouncement(zzData.strings[devStartCompatTier + 1160], 14, 3);
            loadOfficeBackgroundTexture(4, releaseCutscene.releaseCutsceneOfficeBgIndex);
            releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
            screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
        } else {
            screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
            for (int sequelStatCategoryIndex = 0; sequelStatCategoryIndex < 4; sequelStatCategoryIndex++) {
                int sequelInheritedStatPoints = (gameCatalog.games[sequelSales.sourceGameIndex].devPoints[sequelStatCategoryIndex] * 20) / 100;
                if (sequelInheritedStatPoints >= 50) {
                    sequelInheritedStatPoints = randomInt(10) + 45;
                }
                staffDevStats.stats.set(sequelStatCategoryIndex, sequelInheritedStatPoints + staffDevStats.stats.get(sequelStatCategoryIndex));
            }
            staffDevStats.stats.creativity = staffDevStats.stats.creativity
                    + ((gameCatalog.games[sequelSales.sourceGameIndex].devPoints[4] * 30) / 100);
            StaffDevStatsState.StaffProjectStat.FUN.addClamped((gameCatalog.games[sequelSales.sourceGameIndex].devPoints[5] * 30) / 100);
        }
        if (staffDevStats.stats.creativity > 80) {
            staffDevStats.stats.creativity = 80;
        }
        if (StaffDevStatsState.StaffProjectStat.FUN.get() > 80) {
            StaffDevStatsState.StaffProjectStat.FUN.set(80);
            return;
        }
        return;
    }

    private void runPhaseActionReleaseSalesInit() {
        ReleaseSalesInitPhaseAction.run(this);
    }

    public final void commitTextInputDialog() {
        String textInputPromptTitle = "";
        String textInputDefaultValue = "";
        Game currentGame = null;
        if (input.textInputMode == 1) {
            textInputPromptTitle = zzData.strings[26];
            textInputDefaultValue = economy.activeCompanyName;
        } else if (input.textInputMode == 2) {
            textInputPromptTitle = zzData.strings[27];
            currentGame = gameCatalog.games[gameCatalog.currentGameIndex];
            textInputDefaultValue = currentGame.gameTitle;
        } else if (input.textInputMode == 3) {
            textInputPromptTitle = zzData.strings[28];
            textInputDefaultValue = devProject.slots[devProject.activeSlot].title;
        }
        ValidatedTextInputDialog textInputDialog = new ValidatedTextInputDialog(textInputPromptTitle, textInputDefaultValue);
        if (textInputDialog.runBlockingUntilComplete(IkarSurfaceView.getInstance()) == null) {
            screenNav.previousScreenId = -1;
            input.textInputMode = 0;
        } else if (input.textInputMode == 1) {
            beginNewGameFromTitleMenu(textInputDialog.textInputResult);
        } else if (input.textInputMode == 2) {
            currentGame.gameTitle = textInputDialog.textInputResult;
        } else if (input.textInputMode == 3) {
            devProject.slots[devProject.activeSlot].title = textInputDialog.textInputResult;
        }
        input.textInputMode = 0;
        updateSoftkeyBar();
    }

    private void markIntroSecretaryDismissed() {
        if (screenNav.isTutorialIdle() && tutorialMilestones.introSecretary == 1) {
            tutorialMilestones.introSecretary = 2;
        }
    }

    void popGameScreenOverlayIfActive() {
        IkarScene activeScene = this.tickLoop.getActiveScene();
        if (activeScene != null && activeScene.getSceneKindId() == 4) {
            activeScene.popSelfFromStack();
        }
    }

    public final void prepareDirectorWalkInAfterIntro() {
        if (!screenNav.isTutorialIdle() || tutorialMilestones.introSecretary != 1) {
            return;
        }
        markIntroSecretaryDismissed();
        int entityIndex = office.staffMembers[0].officeEntityIndex;
        if (entityIndex < 0 || entityIndex >= office.officeEntityHighWater
                || office.officeEntities[entityIndex].active <= 0) {
            return;
        }
        OfficeEntity entity = office.officeEntities[entityIndex];
        int rosterId = entity.rosterId;
        if (entity.deskSlot >= OfficeSpriteState.OFFICE_WALK_NODE_DESK_0
                && entity.deskSlot <= OfficeSpriteState.OFFICE_WALK_NODE_DESK_8
                && entity.atDeskFlag == 1) {
            return;
        }
        entity.atDeskFlag = 0;
        entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN;
        entity.walkStepCount = 0;
        office.setStaffIdle(entityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE);
        entity.idleAnimTick = 0;
        office.setDeskArrival(entityIndex, OfficeRuntimeState.StaffDeskArrivalPhase.NONE);
        entity.staminaCurrent = office.staffMembers[rosterId].staminaMax;
        clock.newGameCutsceneTick = 1;
        office.setEntityBehavior(entityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_ASSIGNED);
        entity.walkTargetDesk = office.staffMembers[rosterId].assignedDeskSlot;
        OfficeWalkCoordHelper.assignStaffTargetCoords(OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN, entityIndex, 0);
        int assignedDeskSlot = office.staffMembers[rosterId].assignedDeskSlot;
        if (assignedDeskSlot >= 0 && assignedDeskSlot < office.deskSlots.length) {
            sprites.officeSpriteLayer.sprites[office.deskSlots[assignedDeskSlot].walkingBodySpriteSlot].staffIndex = -1;
        }
        int bodySpriteSlot = entity.bodySpriteSlot;
        if (bodySpriteSlot >= 0) {
            OfficeSpriteSlot bodySprite = sprites.officeSpriteLayer.sprites[bodySpriteSlot];
            int spawnScreenX = OfficeWalkCoordHelper.walkVirtualToScreenX(entity.walkPosX, entity.walkPosY);
            int spawnScreenY = OfficeWalkCoordHelper.walkVirtualToScreenY(entity.walkPosX, entity.walkPosY);
            for (int trailIndex = 0; trailIndex < entity.walkHistoryScreen.length; trailIndex++) {
                entity.walkHistoryScreen[trailIndex] = new Vec2(spawnScreenX, spawnScreenY);
            }
            bodySprite.screenX = spawnScreenX;
            bodySprite.screenY = spawnScreenY;
            bodySprite.faceVisible = 1;
            bodySprite.inUse = 1;
            bodySprite.walkOffsetX = 0;
            bodySprite.walkOffsetY = 0;
        }
        viewport.clearMainUiDrawPending();
        this.tickLoop.requestFullLayerRender();
    }

    static int countOfficeEntitiesWithBehavior(OfficeRuntimeState.OfficeEntityBehaviorState state) {
        int count = 0;
        for (int entityIndex = 0; entityIndex < office.officeEntityHighWater; entityIndex++) {
            if (office.officeEntities[entityIndex].active > 0 && office.entityBehaviorIs(entityIndex, state)) {
                count++;
            }
        }
        return count;
    }

    static int countDeskStaffSeatedAtAssignedDesk() {
        int seatedCount = 0;
        for (int deskSlotIndex = 1; deskSlotIndex < office.staffSlotCount; deskSlotIndex++) {
            int rosterId = office.officeDeskAssignments[deskSlotIndex].staffRosterId;
            if (rosterId < 0) {
                continue;
            }
            int entityIndex = office.staffMembers[rosterId].officeEntityIndex;
            if (entityIndex < 0 || entityIndex >= office.officeEntityHighWater
                    || office.officeEntities[entityIndex].active <= 0) {
                continue;
            }
            OfficeEntity entity = office.officeEntities[entityIndex];
            if (entity.atDeskFlag == 1
                    && entity.deskSlot == office.staffMembers[rosterId].assignedDeskSlot) {
                seatedCount++;
            }
        }
        return seatedCount;
    }

    static int getSocialVisitGuestHostDistanceIfBesideHost() {
        for (int entityIndex = 0; entityIndex < office.officeEntityHighWater; entityIndex++) {
            OfficeEntity entity = office.officeEntities[entityIndex];
            if (entity.active <= 0) {
                continue;
            }
            if (!office.entityBehaviorIs(entityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.SOCIAL_VISIT)
                    && !office.entityBehaviorIs(entityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.SOCIAL_VISIT_INCOMING)) {
                continue;
            }
            boolean besideHost = office.staffIdleIs(entityIndex, OfficeRuntimeState.StaffIdleAnimKind.SOCIAL_VISIT_OUT)
                    || office.staffIdleIs(entityIndex, OfficeRuntimeState.StaffIdleAnimKind.SOCIAL_VISIT_APPROACH);
            int hostRosterId = entity.socialVisitTargetRosterId;
            if (hostRosterId < 0 || hostRosterId >= office.staffMembers.length) {
                continue;
            }
            int hostEntityIndex = office.staffMembers[hostRosterId].officeEntityIndex;
            if (hostEntityIndex < 0 || hostEntityIndex >= office.officeEntityHighWater) {
                continue;
            }
            OfficeEntity hostEntity = office.officeEntities[hostEntityIndex];
            if (hostEntity.active <= 0) {
                continue;
            }
            int guestHostDist = manhattanDistance(
                    entity.walkPosX, entity.walkPosY, hostEntity.walkPosX, hostEntity.walkPosY);
            if (!besideHost) {
                if (entity.deskSlot != entity.walkTargetDesk
                        || guestHostDist <= 40
                        || guestHostDist > 300) {
                    continue;
                }
            } else if (guestHostDist > 300) {
                continue;
            }
            return guestHostDist;
        }
        return -1;
    }

    static int getActiveSocialVisitGuestHostDistance() {
        for (int entityIndex = 0; entityIndex < office.officeEntityHighWater; entityIndex++) {
            OfficeEntity entity = office.officeEntities[entityIndex];
            if (entity.active <= 0) {
                continue;
            }
            if (!office.entityBehaviorIs(entityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.SOCIAL_VISIT)
                    && !office.entityBehaviorIs(entityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.SOCIAL_VISIT_INCOMING)) {
                continue;
            }
            int hostRosterId = entity.socialVisitTargetRosterId;
            if (hostRosterId < 0 || hostRosterId >= office.staffMembers.length) {
                continue;
            }
            int hostEntityIndex = office.staffMembers[hostRosterId].officeEntityIndex;
            if (hostEntityIndex < 0 || hostEntityIndex >= office.officeEntityHighWater) {
                continue;
            }
            OfficeEntity hostEntity = office.officeEntities[hostEntityIndex];
            if (hostEntity.active <= 0) {
                continue;
            }
            return manhattanDistance(
                    entity.walkPosX, entity.walkPosY, hostEntity.walkPosX, hostEntity.walkPosY);
        }
        return -1;
    }

    private void resetNewGameIntroState() {
        for (int eventIndex = 0; eventIndex < events.queue.length; eventIndex++) {
            events.queue[eventIndex].clear();
        }
        events.tutorialEventPendingCount = 0;
        tutorialMilestones.introSecretary = 0;
        clock.newGameCutsceneTick = 0;
        dialog.resetForNewGame();
        int directorEntityIndex = office.staffMembers[0].officeEntityIndex;
        if (directorEntityIndex >= 0 && directorEntityIndex < office.officeEntityHighWater
                && office.officeEntities[directorEntityIndex].active > 0) {
            office.officeEntities[directorEntityIndex].atDeskFlag = 0;
            office.setEntityBehavior(directorEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.IDLE);
            office.officeEntities[directorEntityIndex].deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN;
            office.officeEntities[directorEntityIndex].walkTargetDesk = OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN;
            office.officeEntities[directorEntityIndex].walkStepCount = 0;
            office.setStaffIdle(directorEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE);
            office.officeEntities[directorEntityIndex].idleAnimTick = 0;
            office.setDeskArrival(directorEntityIndex, OfficeRuntimeState.StaffDeskArrivalPhase.NONE);
            office.officeEntities[directorEntityIndex].staminaCurrent = 0;
            OfficeWalkCoordHelper.assignStaffTargetCoords(office.officeEntities[directorEntityIndex].deskSlot, directorEntityIndex, 0);
        }
    }

    public static boolean openOfficePauseMenu() {
        if (screenNav.screenId != ScreenNavigationState.SCREEN_OFFICE || !screenNav.isPauseOverlayClosed()) {
            return false;
        }
        menu.openPauseOverlay();
        return true;
    }

    public final void beginNewGameFromTitleMenu(String companyName) {
        if (economy.companyName == null || economy.companyName.length() == 0) {
            economy.companyName = economy.activeCompanyName;
            if (economy.companyName == null || economy.companyName.length() == 0) {
                economy.companyName = zzData.defaultCompanyName();
            }
        }
        economy.activeCompanyName = economy.companyName;
        officeHud.scheduleFloorTextureReload(10);
        menu.resetToOfficeIdle();
        boot.simulationRunning = 1;
        input.resetForNewGameSession();
        boot.gameSessionActive = 1;
        clock.weekIndex = 0;
        clock.weekTick = 0;
        sales.resetForNewGame();
        reloadThemeAndConsoleUnlockFromZzData();
        prepareNewDevProjectSelections();
        resetNewGameIntroState();
        textures.clearTitleTextures();
        loadOfficeFloorAndOverlay(sprites.officeSizeTier);
        this.tickLoop.resetToScene(this.runtime.gameSim);
        this.tickLoop.requestFullLayerRender();
        try {
            this.runtime.startNewGameWithCompanyName(economy.activeCompanyName);
            saveCompanyProfileToSlot();
        } catch (Exception e) {
            e.printStackTrace();
        }
        logPlatformMarketSnapshot("newgame");
        updateSoftkeyBar();
    }

    private void reloadTitleScreenTextures() {
        textures.reloadTitleScreenTextures(this.runtime);
    }

    public final void returnToTitleFromActiveGame() {
        economy.companySaveActive = 1;
        boot.gameSessionActive = 1;
        economy.snapshotPrimaryProfile(clock.weekIndex);
        economy.snapshotSecondaryProfile(clock.weekIndex);
        updateHallOfFameRecords();
        saveCompanyProfileToSlot();
        serializeGameStateBlob(2);
        serializeGameStateBlob(1);
        boot.simulationRunning = 0;
        dialog.resetConfirm();
        menu.resetForReturnToTitle(economy.companySaveActive == 1 && boot.gameSessionActive == 1);
        viewport.clearMainUiDrawPending();
        overlayGameScreenLayer = null;
        input.resetForNewGameSession();
        reloadTitleScreenTextures();
        audio.savedBgmTrackIndex = 3;
        playAudioTrack(0, audio.savedBgmTrackIndex);
        GameDataArchive.getInstance().invalidateLayerBitmap();
        this.tickLoop.resetToScene(this.runtime.officeScreen);
        this.tickLoop.requestFullLayerRender();
        updateSoftkeyBar();
    }

    public final void queueBackgroundTextureLoad(int loadKind) {
        textures.queueBootLoadStep(loadKind);
    }

    public final void playAudioTrack(int channelKind, int trackIndex) {
        if (channelKind == 0 && trackIndex == -1) {
            trackIndex = sprites.officeSizeTier;
            audio.savedBgmTrackIndex = trackIndex;
        }
        audio.audioCommandKind = channelKind;
        audio.audioCommandArg = trackIndex;
        if (channelKind == 0) {
            this.runtime.playBgmTrack((channelKind * 7) + trackIndex);
        } else if (channelKind == 1) {
            int resolvedTrackId = (channelKind * 7) + trackIndex;
            if (resolvedTrackId == 8 || resolvedTrackId == 9) {
            } else {
                this.runtime.resumeSoundTrack(resolvedTrackId);
            }
        }
    }

    public final void initNewGameWorldState() {
        resetNewGameWorldCollections();
        initNewGameDeskSpriteSlots();
        initNewGameOfficeLayouts();
        initNewGameDataAndDirector();
        itemShop.initBoothStaff();
        initNewGameInitialDeskStaff();
        initNewGameStartingEconomyAndEvents();
    }

    private void resetNewGameWorldCollections() {
        IkarBootConfig.newGameSetupPhase = 1;
        office.officeEntityHighWater = 0;
        office.currentOfficeEntityIndex = -1;
        sprites.officePropSpriteCount = 0;
        for (int entityResetIndex = 0; entityResetIndex < office.officeEntities.length; entityResetIndex++) {
            office.officeEntities[entityResetIndex].active = 0;
        }
        for (int spriteResetIndex = 0; spriteResetIndex < sprites.officeSpriteLayer.sprites.length; spriteResetIndex++) {
            sprites.officeSpriteLayer.sprites[spriteResetIndex].inUse = 0;
        }
        for (int deskSlotResetIndex = 0; deskSlotResetIndex < office.officeDeskAssignments.length; deskSlotResetIndex++) {
            office.officeDeskAssignments[deskSlotResetIndex].staffRosterId = -1;
        }
        for (int staffRosterResetIndex = 0; staffRosterResetIndex < office.staffMembers.length; staffRosterResetIndex++) {
            office.staffMembers[staffRosterResetIndex].employmentStatus = -1;
            office.staffMembers[staffRosterResetIndex].deskSlotIndex = -1;
        }
        for (int deskStaffRosterResetIndex = 0; deskStaffRosterResetIndex < office.deskSlots.length; deskStaffRosterResetIndex++) {
            office.deskSlots[deskStaffRosterResetIndex].staffRosterId = -1;
        }
        sales.resetSaleChartSlots();
        hallOfFame.resetRankEntries();
        catalog.platformReleaseHistory.clearAllTitles();
    }

    private void initNewGameDeskSpriteSlots() {
        IkarBootConfig.newGameSetupPhase = 2;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_0].walkingBodySpriteSlot = sprites.allocateSpriteSlot(4, 204, 49, 29, 0, 15, 27, 23);
        sprites.officeSpriteLayer.sprites[office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_0].walkingBodySpriteSlot].staffIndex = -1;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_1].seatedBodySpriteSlot = sprites.allocateSpriteSlot(2, sprites.deskSlotBaseCoords[sprites.officeSizeTier][OfficeSpriteState.OFFICE_WALK_NODE_DESK_1].x, sprites.deskSlotBaseCoords[sprites.officeSizeTier][OfficeSpriteState.OFFICE_WALK_NODE_DESK_1].y, 120, 0, 50, 40, 25);
        sprites.officeSpriteLayer.sprites[office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_1].seatedBodySpriteSlot].staffIndex = OfficeSpriteState.OFFICE_WALK_NODE_DESK_1;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_2].seatedBodySpriteSlot = sprites.allocateSpriteSlot(2, sprites.deskSlotBaseCoords[sprites.officeSizeTier][OfficeSpriteState.OFFICE_WALK_NODE_DESK_2].x, sprites.deskSlotBaseCoords[sprites.officeSizeTier][OfficeSpriteState.OFFICE_WALK_NODE_DESK_2].y, 120, 0, 50, 40, 25);
        sprites.officeSpriteLayer.sprites[office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_2].seatedBodySpriteSlot].staffIndex = OfficeSpriteState.OFFICE_WALK_NODE_DESK_2;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_3].seatedBodySpriteSlot = sprites.allocateSpriteSlot(2, sprites.deskSlotBaseCoords[sprites.officeSizeTier][OfficeSpriteState.OFFICE_WALK_NODE_DESK_3].x, sprites.deskSlotBaseCoords[sprites.officeSizeTier][OfficeSpriteState.OFFICE_WALK_NODE_DESK_3].y, 120, 0, 50, 40, 25);
        sprites.officeSpriteLayer.sprites[office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_3].seatedBodySpriteSlot].staffIndex = OfficeSpriteState.OFFICE_WALK_NODE_DESK_3;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_4].seatedBodySpriteSlot = sprites.allocateSpriteSlot(2, sprites.deskSlotBaseCoords[sprites.officeSizeTier][OfficeSpriteState.OFFICE_WALK_NODE_DESK_4].x, sprites.deskSlotBaseCoords[sprites.officeSizeTier][OfficeSpriteState.OFFICE_WALK_NODE_DESK_4].y, 120, 0, 50, 40, 25);
        sprites.officeSpriteLayer.sprites[office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_4].seatedBodySpriteSlot].staffIndex = OfficeSpriteState.OFFICE_WALK_NODE_DESK_4;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_1].walkingBodySpriteSlot = sprites.allocateSpriteSlot(4, 57, 52, 14, 0, 15, 27, 25);
        sprites.officeSpriteLayer.sprites[office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_1].walkingBodySpriteSlot].staffIndex = -1;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_2].walkingBodySpriteSlot = sprites.allocateSpriteSlot(4, 20, 70, 14, 0, 15, 27, 25);
        sprites.officeSpriteLayer.sprites[office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_2].walkingBodySpriteSlot].staffIndex = -1;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_3].walkingBodySpriteSlot = sprites.allocateSpriteSlot(4, 98, 81, 0, 0, 14, 27, 25);
        sprites.officeSpriteLayer.sprites[office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_3].walkingBodySpriteSlot].staffIndex = -1;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_3].walkingFaceSpriteSlot = sprites.allocateSpriteSlot(4, 103, 85, 44, 0, 9, 15, 25);
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_4].walkingBodySpriteSlot = sprites.allocateSpriteSlot(4, 62, 99, 0, 0, 14, 27, 25);
        sprites.officeSpriteLayer.sprites[office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_4].walkingBodySpriteSlot].staffIndex = -1;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_4].walkingFaceSpriteSlot = sprites.allocateSpriteSlot(4, 67, 103, 44, 0, 9, 15, 25);
        IkarBootConfig.newGameSetupPhase = 3;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_5].seatedBodySpriteSlot = sprites.allocateSpriteSlot(2, sprites.deskSlotBaseCoords[sprites.officeSizeTier][OfficeSpriteState.OFFICE_WALK_NODE_DESK_5].x, sprites.deskSlotBaseCoords[sprites.officeSizeTier][OfficeSpriteState.OFFICE_WALK_NODE_DESK_5].y, 120, 0, 50, 40, 25);
        sprites.officeSpriteLayer.sprites[office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_5].seatedBodySpriteSlot].staffIndex = OfficeSpriteState.OFFICE_WALK_NODE_DESK_5;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_6].seatedBodySpriteSlot = sprites.allocateSpriteSlot(2, sprites.deskSlotBaseCoords[sprites.officeSizeTier][OfficeSpriteState.OFFICE_WALK_NODE_DESK_6].x, sprites.deskSlotBaseCoords[sprites.officeSizeTier][OfficeSpriteState.OFFICE_WALK_NODE_DESK_6].y, 120, 0, 50, 40, 25);
        sprites.officeSpriteLayer.sprites[office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_6].seatedBodySpriteSlot].staffIndex = OfficeSpriteState.OFFICE_WALK_NODE_DESK_6;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_7].seatedBodySpriteSlot = sprites.allocateSpriteSlot(2, sprites.deskSlotBaseCoords[sprites.officeSizeTier][OfficeSpriteState.OFFICE_WALK_NODE_DESK_7].x, sprites.deskSlotBaseCoords[sprites.officeSizeTier][OfficeSpriteState.OFFICE_WALK_NODE_DESK_7].y, 120, 0, 50, 40, 25);
        sprites.officeSpriteLayer.sprites[office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_7].seatedBodySpriteSlot].staffIndex = OfficeSpriteState.OFFICE_WALK_NODE_DESK_7;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_8].seatedBodySpriteSlot = sprites.allocateSpriteSlot(2, sprites.deskSlotBaseCoords[sprites.officeSizeTier][OfficeSpriteState.OFFICE_WALK_NODE_DESK_8].x, sprites.deskSlotBaseCoords[sprites.officeSizeTier][OfficeSpriteState.OFFICE_WALK_NODE_DESK_8].y, 120, 0, 50, 40, 25);
        sprites.officeSpriteLayer.sprites[office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_8].seatedBodySpriteSlot].staffIndex = OfficeSpriteState.OFFICE_WALK_NODE_DESK_8;
        IkarBootConfig.newGameSetupPhase = 4;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_5].walkingBodySpriteSlot = sprites.allocateSpriteSlot(4, 149, 98, 14, 0, 15, 27, 25);
        sprites.officeSpriteLayer.sprites[office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_5].walkingBodySpriteSlot].staffIndex = -1;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_6].walkingBodySpriteSlot = sprites.allocateSpriteSlot(4, 112, 116, 14, 0, 15, 27, 25);
        sprites.officeSpriteLayer.sprites[office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_6].walkingBodySpriteSlot].staffIndex = -1;
        IkarBootConfig.newGameSetupPhase = 5;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_7].walkingBodySpriteSlot = sprites.allocateSpriteSlot(4, 190, 127, 0, 0, 14, 27, 25);
        sprites.officeSpriteLayer.sprites[office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_7].walkingBodySpriteSlot].staffIndex = -1;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_7].walkingFaceSpriteSlot = sprites.allocateSpriteSlot(4, 195, 131, 44, 0, 9, 15, 25);
        IkarBootConfig.newGameSetupPhase = 6;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_8].walkingBodySpriteSlot = sprites.allocateSpriteSlot(4, 154, 145, 0, 0, 14, 27, 25);
        sprites.officeSpriteLayer.sprites[office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_8].walkingBodySpriteSlot].staffIndex = -1;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_8].walkingFaceSpriteSlot = sprites.allocateSpriteSlot(4, 159, 149, 44, 0, 9, 15, 25);
        IkarBootConfig.newGameSetupPhase = 7;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_1].chairSpriteSlot = sprites.allocateSpriteSlot(3, 62, 58, 0, 70, 27, 23, 34);
        sprites.officeSpriteLayer.sprites[sprites.lastAllocatedSpriteSlot].staffIndex = OfficeSpriteState.OFFICE_WALK_NODE_DESK_1;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_2].chairSpriteSlot = sprites.allocateSpriteSlot(3, 26, 76, 0, 70, 27, 23, 34);
        sprites.officeSpriteLayer.sprites[sprites.lastAllocatedSpriteSlot].staffIndex = OfficeSpriteState.OFFICE_WALK_NODE_DESK_2;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_3].chairSpriteSlot = sprites.allocateSpriteSlot(3, 80, 61, 0, 42, 28, 28, 38);
        sprites.officeSpriteLayer.sprites[sprites.lastAllocatedSpriteSlot].staffIndex = OfficeSpriteState.OFFICE_WALK_NODE_DESK_3;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_4].chairSpriteSlot = sprites.allocateSpriteSlot(3, 44, 79, 0, 42, 28, 28, 38);
        sprites.officeSpriteLayer.sprites[sprites.lastAllocatedSpriteSlot].staffIndex = OfficeSpriteState.OFFICE_WALK_NODE_DESK_4;
        IkarBootConfig.newGameSetupPhase = 8;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_5].chairSpriteSlot = sprites.allocateSpriteSlot(3, 154, 104, 0, 70, 27, 23, 34);
        sprites.officeSpriteLayer.sprites[sprites.lastAllocatedSpriteSlot].staffIndex = OfficeSpriteState.OFFICE_WALK_NODE_DESK_5;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_6].chairSpriteSlot = sprites.allocateSpriteSlot(3, 118, 122, 0, 70, 27, 23, 34);
        sprites.officeSpriteLayer.sprites[sprites.lastAllocatedSpriteSlot].staffIndex = OfficeSpriteState.OFFICE_WALK_NODE_DESK_6;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_7].chairSpriteSlot = sprites.allocateSpriteSlot(3, 172, 107, 0, 42, 28, 28, 38);
        sprites.officeSpriteLayer.sprites[sprites.lastAllocatedSpriteSlot].staffIndex = OfficeSpriteState.OFFICE_WALK_NODE_DESK_7;
        office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_8].chairSpriteSlot = sprites.allocateSpriteSlot(3, 136, 125, 0, 42, 28, 28, 38);
        sprites.officeSpriteLayer.sprites[sprites.lastAllocatedSpriteSlot].staffIndex = OfficeSpriteState.OFFICE_WALK_NODE_DESK_8;
        IkarBootConfig.newGameSetupPhase = 9;
    }

    private void initNewGameOfficeLayouts() {
        rebuildOfficeSpritePool(sprites.officeSizeTier, 1);
        sprites.layoutFurnitureSprites(sprites.officeSizeTier, 0);
        sprites.layoutSeatedStaffSprites(sprites.officeSizeTier, 0);
        sprites.layoutWalkingStaffSprites(sprites.officeSizeTier, 0);
    }

    private void initNewGameDataAndDirector() {
        IkarBootConfig.newGameSetupPhase = 10;
        loadAndParseDataFile(-1);
        IkarBootConfig.newGameSetupPhase = 11;
        zzData.bindNewGameCatalogLabels();
        office.selectedStaffRosterId = 0;
        hireOrFireStaff(0, office.selectedStaffRosterId, 0);
        office.deskSlots[0].staffRosterId = office.selectedStaffRosterId;
        StaffMember staffMember = office.staffMembers[office.selectedStaffRosterId];
        staffMember.assignedDeskSlot = 0;
        IkarBootConfig.newGameSetupPhase = 12;
        OfficeEntity officeEntity = office.officeEntities[office.currentOfficeEntityIndex];
        officeEntity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN;
        office.setEntityBehavior(office.currentOfficeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_ASSIGNED);
        officeEntity.walkTargetDesk = staffMember.assignedDeskSlot;
        OfficeWalkCoordHelper.assignStaffTargetCoords(officeEntity.deskSlot, office.currentOfficeEntityIndex, 0);
    }

    private void initNewGameInitialDeskStaff() {
        int newGameAssignedDeskSlotIndex;
        IkarBootConfig.newGameSetupPhase = 14;
        final int[] deskSlotFillOrder = {0, 1, 3, 2, 4, 5, 7, 6, 8};
        for (int deskStaffHirePass = 0; deskStaffHirePass < 2; deskStaffHirePass++) {
            menuNav.listItemCount = 0;
            for (int deskCandidateScanIndex = 0; deskCandidateScanIndex < office.staffRosterSize; deskCandidateScanIndex++) {
                if (office.staffMembers[deskCandidateScanIndex].employmentStatus == 1 && office.staffMembers[deskCandidateScanIndex].hireRoleCategory == 0 && catalog.jobDefinitions[office.staffMembers[deskCandidateScanIndex].jobId].unlockOfficeTier == deskStaffHirePass % 2 && office.staffMembers[deskCandidateScanIndex].ageYears == 0 && office.staffMembers[deskCandidateScanIndex].hireFeeMan <= 400) {
                    menuNav.listItemIds[menuNav.listItemCount] = deskCandidateScanIndex;
                    menuNav.listItemCount++;
                }
            }
            if (hireOrFireStaff(0, menuNav.listItemIds[randomInt(menuNav.listItemCount)], 0) >= 0) {
                newGameAssignedDeskSlotIndex = 0;
                for (int freeDeskSlotScanIndex = 0; freeDeskSlotScanIndex < office.staffSlotCount; freeDeskSlotScanIndex++) {
                    if (office.deskSlots[deskSlotFillOrder[freeDeskSlotScanIndex]].staffRosterId == -1) {
                        newGameAssignedDeskSlotIndex = deskSlotFillOrder[freeDeskSlotScanIndex];
                        break;
                    }
                }
                office.deskSlots[newGameAssignedDeskSlotIndex].staffRosterId = office.selectedStaffRosterId;
                StaffMember staffMember = office.staffMembers[office.selectedStaffRosterId];
                staffMember.assignedDeskSlot = newGameAssignedDeskSlotIndex;
                OfficeEntity officeEntity = office.officeEntities[office.currentOfficeEntityIndex];
                officeEntity.deskSlot = staffMember.assignedDeskSlot;
                officeEntity.walkTargetDesk = staffMember.assignedDeskSlot;
                office.setEntityBehavior(office.currentOfficeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_ASSIGNED);
                if (officeEntity.walkTargetDesk == staffMember.assignedDeskSlot) {
                    office.setDeskArrival(office.currentOfficeEntityIndex, OfficeRuntimeState.StaffDeskArrivalPhase.SIT_ANIM);
                    office.setEntityBehavior(office.currentOfficeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.IDLE);
                }
                OfficeWalkCoordHelper.assignStaffTargetCoords(officeEntity.deskSlot, office.currentOfficeEntityIndex, 0);
            }
        }
    }

    private void initNewGameStartingEconomyAndEvents() {
        IkarBootConfig.newGameSetupPhase = 15;
        releaseCutscene.savedMagazineQuoteCount = releaseCutscene.magazineQuoteCount;
        zzData.registerItemShopVendorPortrait(message);
        zzData.registerCompanyProfileNames();
        catalog.itemCatalogEntries[itemInventory.typeToCatalogIndex[6]].ownedCount = 1;
        economy.totalDevPoints = 10;
        devProject.slots[devProject.slotByReleaseIndex[0]].sequelFlag = 1;
        devProject.slots[devProject.slotByReleaseIndex[2]].sequelFlag = 0;
        zzData.registerTrainingCoursePickers();
        IkarBootConfig.newGameSetupPhase = 16;
        monthlyBudget.applyNewGameCategoryDefaults();
        yearEndStats.recomputeDevPointsSum();
        runGamePhaseAction(5, 0);
        assignWeeklyDevContracts();
        staffDevStats.devRandomEventCooldowns[0] = clock.ticksPerWeek * 2;
        IkarBootConfig.newGameSetupPhase = 17;
        logPlatformMarketSnapshot("boot");
    }

    public final void triggerGamePhase(int phaseId) {
        runGamePhaseAction(phaseId, 0);
    }

    public final synchronized void updateHallOfFameRecords() {
        hallOfFame.updateRecords(this);
    }

    @Override
    public final int readScriptFormField(int formFieldId, int formSubFieldIndex) {
        int formFieldIdMasked = (-65536) & formFieldId;
        switch (formFieldIdMasked) {
            case FORM_FIELD_OFFICE_SPEED:
                return simPerf.officeSpeedMode;
            case FORM_FIELD_CONFIRM_DIALOG:
                return confirm.dialogChoiceIndex;
            case FORM_FIELD_MENU_PICKER:
                return menuNav.pickerIndex;
            case FORM_FIELD_MENU_LIST_ROW:
                return menuNav.listRowIndex;
            case FORM_FIELD_MENU_PICKER_AND_ROW:
                return formSubFieldIndex == 0 ? menuNav.pickerIndex : menuNav.listRowIndex;
            case FORM_FIELD_DEV_STAFF_ASSIGN_SCROLL:
                return menuNav.scrollOffset;
            case FORM_FIELD_MESSAGE_PORTRAIT:
                return message.messagePortraitPickIndex;
            case FORM_FIELD_SCREEN_ID:
                return screenNav.screenId;
            case FORM_FIELD_PAUSE_MENU_CURSOR:
                return screenNav.pauseMenuCursorIndex;
            case FORM_FIELD_PROJECT_BANNER_READY:
                return !projectBanner.assetReady ? 0 : 1;
            case FORM_FIELD_SOUND_VOLUME_BGM:
                return audio.soundVolumeLevels[0];
            case FORM_FIELD_SOUND_VOLUME_SE:
                return audio.soundVolumeLevels[1];
            default:
                return super.readScriptFormField(formFieldIdMasked, formSubFieldIndex);
        }
    }

    public final void saveCompanyProfileToSlot() {
        try (ByteArrayOutputStream profileByteBuffer = new ByteArrayOutputStream();
             DataOutputStream profileOutputStream = new DataOutputStream(profileByteBuffer)) {
            profileOutputStream.writeInt(speechBubbles.presetWriteIndex);
            profileOutputStream.writeInt(boot.bootLoadProgressTicks);
            profileOutputStream.writeInt(economy.companySaveActive);
            profileOutputStream.writeUTF(economy.companyName == null ? "" : economy.companyName);
            profileOutputStream.writeInt(economy.companyStartWeek);
            profileOutputStream.writeLong(economy.companyRecordMoneyMan);
            profileOutputStream.writeInt(boot.gameSessionActive);
            profileOutputStream.writeUTF(economy.secondaryCompanyName == null ? "" : economy.secondaryCompanyName);
            profileOutputStream.writeInt(economy.secondaryStartWeek);
            profileOutputStream.writeLong(economy.secondaryRecordMoneyMan);
            profileOutputStream.writeInt(economy.secondarySessionFlag);
            profileOutputStream.writeInt(0);
            profileOutputStream.writeInt(audio.soundVolumeLevels[0]);
            profileOutputStream.writeInt(audio.soundVolumeLevels[1]);
            profileOutputStream.writeUTF(hallOfFame.records[0].title);
            profileOutputStream.writeUTF(hallOfFame.records[1].title);
            for (int hofCategoryIndex = 0; hofCategoryIndex < hallOfFame.records.length; hofCategoryIndex++) {
                profileOutputStream.writeInt(hallOfFame.records[hofCategoryIndex].value);
                profileOutputStream.writeInt(hallOfFame.records[hofCategoryIndex].category);
            }
            profileOutputStream.writeInt(monthlyBudget.peakWeeksTotal);
            for (int peakThemeSalesIndex = 0; peakThemeSalesIndex < 24; peakThemeSalesIndex++) {
                profileOutputStream.writeInt(catalog.peakThemeSalesPoints[peakThemeSalesIndex]);
            }
            for (int peakConsoleSalesIndex = 0; peakConsoleSalesIndex < 96; peakConsoleSalesIndex++) {
                profileOutputStream.writeInt(catalog.peakConsoleSalesPoints[peakConsoleSalesIndex]);
            }
            profileOutputStream.flush();
            if (this.runtime.activeSaveSlot.saveBlobChunks == null
                    || this.runtime.activeSaveSlot.saveBlobChunks.length == 0) {
                this.runtime.activeSaveSlot.saveBlobChunks = new byte[1][];
            }
            this.runtime.activeSaveSlot.saveBlobChunks[0] = profileByteBuffer.toByteArray();
            this.runtime.saveGame();
        } catch (java.io.IOException ioError) {
            throw new RuntimeException(ioError);
        }
    }

    public final void wipePrimarySaveSlot() {
        boolean saveStoreEmpty = SaveDataStore.openStore(0).getSlotCount() == 0;
        SaveDataStore.releaseStore();
        if (!saveStoreEmpty) {
            return;
        }
        SaveDataStore.migrateLegacySaves();
        SaveDataStore saveStore = SaveDataStore.openStore(0);
        saveStore.allocateSlot();
        saveStore.allocateSlot();
        saveStore.allocateSlot();
        saveStore.allocateSlot();
        saveStore.allocateSlot();
        saveStore.allocateSlot();
        try (ByteArrayOutputStream emptyProfileByteBuffer = new ByteArrayOutputStream();
             DataOutputStream emptyProfileOutputStream = new DataOutputStream(emptyProfileByteBuffer)) {
            emptyProfileOutputStream.writeInt(0);
            emptyProfileOutputStream.writeInt(0);
            emptyProfileOutputStream.writeInt(0);
            emptyProfileOutputStream.writeUTF("");
            emptyProfileOutputStream.writeInt(0);
            emptyProfileOutputStream.writeLong(0L);
            emptyProfileOutputStream.writeInt(0);
            emptyProfileOutputStream.writeUTF("");
            emptyProfileOutputStream.writeInt(0);
            emptyProfileOutputStream.writeLong(0L);
            emptyProfileOutputStream.writeInt(0);
            emptyProfileOutputStream.writeInt(0);
            emptyProfileOutputStream.writeInt(4);
            emptyProfileOutputStream.writeInt(4);
            emptyProfileOutputStream.writeUTF(hallOfFame.records[0].title);
            emptyProfileOutputStream.writeUTF(hallOfFame.records[1].title);
            for (int hofCategoryIndex = 0; hofCategoryIndex < hallOfFame.records.length; hofCategoryIndex++) {
                emptyProfileOutputStream.writeInt(0);
                emptyProfileOutputStream.writeInt(0);
            }
            emptyProfileOutputStream.writeInt(0);
            for (int peakThemeSalesIndex = 0; peakThemeSalesIndex < 24; peakThemeSalesIndex++) {
                emptyProfileOutputStream.writeInt(0);
            }
            for (int peakConsoleSalesIndex = 0; peakConsoleSalesIndex < 96; peakConsoleSalesIndex++) {
                emptyProfileOutputStream.writeInt(0);
            }
            emptyProfileOutputStream.flush();
            saveStore.getSlotCount();
            SaveDataStore.releaseStore();
            this.runtime.activeSaveSlot.saveBlobChunks[0] = emptyProfileByteBuffer.toByteArray();
            this.runtime.saveGame();
        } catch (java.io.IOException ioError) {
            throw new RuntimeException(ioError);
        }
    }

    @Override
    public final void writeScriptFormField(int formFieldId, int formSubFieldIndex) {
        int formFieldIdMasked = (-65536) & formFieldId;
        SoundPlayer soundPlayer = SoundPlayer.getInstance();
        switch (formFieldIdMasked) {
            case FORM_FIELD_OFFICE_SPEED:
                simPerf.officeSpeedMode = formSubFieldIndex;
                break;
            case FORM_FIELD_CONFIRM_DIALOG:
                confirm.dialogChoiceIndex = formSubFieldIndex;
                break;
            case FORM_FIELD_MENU_PICKER:
                menuNav.pickerIndex = formSubFieldIndex;
                break;
            case FORM_FIELD_MENU_LIST_ROW:
                menuNav.listRowIndex = formSubFieldIndex;
                break;
            case FORM_FIELD_MENU_PICKER_AND_ROW:
                menuNav.pickerIndex = (65280 & formSubFieldIndex) >> 8;
                menuNav.listRowIndex = formSubFieldIndex & 255;
                break;
            case FORM_FIELD_DEV_STAFF_ASSIGN_SCROLL:
                menuNav.scrollOffset = formSubFieldIndex;
                break;
            case FORM_FIELD_MESSAGE_PORTRAIT:
                message.messagePortraitPickIndex = formSubFieldIndex;
                break;
            case FORM_FIELD_SCREEN_ID:
                screenNav.screenId = formSubFieldIndex;
                break;
            case FORM_FIELD_PAUSE_MENU_CURSOR:
                screenNav.applyPauseMenuCursorSelection(formSubFieldIndex);
                break;
            case FORM_FIELD_PROJECT_BANNER_READY:
                projectBanner.assetReady = formSubFieldIndex == 1;
                break;
            case FORM_FIELD_SOUND_VOLUME_BGM:
                if (audio.soundVolumeLevels[0] != formSubFieldIndex) {
                    audio.soundVolumeLevels[0] = formSubFieldIndex;
                    soundPlayer.setChannelVolume(0, audio.soundVolumeLevels[menuNav.listRowIndex - 1] * 51);
                    soundPlayer.setChannelMuted(0, audio.soundVolumeLevels[menuNav.listRowIndex + (-1)] == 0);
                    soundPlayer.refreshAllChannelVolumes();
                    break;
                }
                break;
            case FORM_FIELD_SOUND_VOLUME_SE:
                if (audio.soundVolumeLevels[1] != formSubFieldIndex) {
                    audio.soundVolumeLevels[1] = formSubFieldIndex;
                    soundPlayer.setChannelVolume(1, audio.soundVolumeLevels[menuNav.listRowIndex - 1] * 51);
                    soundPlayer.setChannelMuted(1, audio.soundVolumeLevels[menuNav.listRowIndex + (-1)] == 0);
                    soundPlayer.refreshAllChannelVolumes();
                    playAudioTrack(1, 3);
                    break;
                }
                break;
            default:
                super.writeScriptFormField(formFieldIdMasked, formSubFieldIndex);
                break;
        }
    }

    public final void loadCompanyProfileFromSlot() {
        byte[] profileBlob = this.runtime.activeSaveSlot.saveBlobChunks != null
                ? this.runtime.activeSaveSlot.saveBlobChunks[0]
                : null;
        if (profileBlob == null || profileBlob.length == 0) {
            return;
        }
        try (ByteArrayInputStream profileByteStream = new ByteArrayInputStream(profileBlob);
             DataInputStream profileInputStream = new DataInputStream(profileByteStream)) {
            speechBubbles.presetWriteIndex = profileInputStream.readInt();
            boot.bootLoadProgressTicks = profileInputStream.readInt();
            economy.companySaveActive = profileInputStream.readInt();
            economy.companyName = profileInputStream.readUTF();
            economy.companyStartWeek = profileInputStream.readInt();
            economy.companyRecordMoneyMan = profileInputStream.readLong();
            boot.gameSessionActive = profileInputStream.readInt();
            economy.secondaryCompanyName = profileInputStream.readUTF();
            economy.secondaryStartWeek = profileInputStream.readInt();
            economy.secondaryRecordMoneyMan = profileInputStream.readLong();
            economy.secondarySessionFlag = profileInputStream.readInt();
            profileInputStream.readInt();
            audio.soundVolumeLevels[0] = profileInputStream.readInt();
            audio.soundVolumeLevels[1] = profileInputStream.readInt();
            hallOfFame.records[0].title = profileInputStream.readUTF();
            hallOfFame.records[1].title = profileInputStream.readUTF();
            for (int hofCategoryIndex = 0; hofCategoryIndex < hallOfFame.records.length; hofCategoryIndex++) {
                hallOfFame.records[hofCategoryIndex].value = profileInputStream.readInt();
                hallOfFame.records[hofCategoryIndex].category = profileInputStream.readInt();
            }
            monthlyBudget.peakWeeksTotal = profileInputStream.readInt();
            for (int peakThemeSalesIndex = 0; peakThemeSalesIndex < 24; peakThemeSalesIndex++) {
                catalog.peakThemeSalesPoints[peakThemeSalesIndex] = profileInputStream.readInt();
            }
            for (int peakConsoleSalesIndex = 0; peakConsoleSalesIndex < 96; peakConsoleSalesIndex++) {
                catalog.peakConsoleSalesPoints[peakConsoleSalesIndex] = profileInputStream.readInt();
            }
        } catch (EOFException eof) {
            RdgsLog.w("loadCompanyProfileFromSlot: truncated profile blob, keeping defaults");
        } catch (java.io.IOException ioError) {
            throw new RuntimeException(ioError);
        }
    }

    public final void updateSoftkeyBar() {
        softkeyBar.updateForCurrentScreen(this);
    }

    public final void processDeferredGameEventQueue() {
        prioritizePendingDevAssignMilestones();
        if (screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE && screenNav.isTutorialIdle()) {
            if (dispatchQueuedDevAssignMilestoneIfAny()) {
                events.refreshTutorialPendingCount();
                if (screenNav.screenId == ScreenNavigationState.SCREEN_TRAINING_POINTS) {
                    tickTrainingPointsScreen();
                }
                return;
            }
        }
        for (int eventQueueSlotIndex = 0; eventQueueSlotIndex < events.queue.length; eventQueueSlotIndex++) {
            GameEventQueueEntry queueEntry = events.queue[eventQueueSlotIndex];
            if (!queueEntry.isEmpty() && screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE && screenNav.isTutorialIdle()) {
                if (queueEntry.isKind(DeferredGameEventKind.BOOTH_MID_FLOOR_TRAINING)
                        && getPendingDevAssignGamePhaseId() >= 0) {
                    queueEntry.clear();
                    events.refreshTutorialPendingCount();
                    continue;
                }
                events.pendingEventSlotIndex = queueEntry.arg1;
                events.deferredGameEventArg = queueEntry.arg2;
                dispatchDeferredOfficeEvent(queueEntry, eventQueueSlotIndex);
                queueEntry.clear();
                events.refreshTutorialPendingCount();
            }
        }
        if (screenNav.screenId == ScreenNavigationState.SCREEN_TRAINING_POINTS) {
            tickTrainingPointsScreen();
        }
    }

    private void dispatchDeferredReleaseOrGoty() {
        releaseCutscene.dispatchReleaseOrGoty(this);
    }

    static int maxAffordableHireFeeMan() {
        return economy.moneyYenMan / 2;
    }

    public static int fillDebugJobFairHireCandidates(int recruitAttemptCount) {
        return jobFair.fillDebugHireCandidates(recruitAttemptCount);
    }

    public boolean debugTriggerReleaseCutscene() {
        if (!prepareDebugReleaseCutsceneDevSlot()) {
            return false;
        }
        playAudioTrack(0, 4);
        loadOfficeBackgroundTexture(4, 5);
        releaseCutscene.releaseCutsceneDialogStep = 0;
        releaseCutscene.releaseCutsceneDialogPhase = ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_PHASE_IDLE;
        releaseCutscene.releaseCutsceneTitleVisibleFlag = 0;
        releaseCutscene.releaseIntroCountdownTick = 0;
        releaseCutscene.releaseCutsceneTitleFadeTick = 0;
        releaseCutscene.releaseCutsceneDialogText = zzData.strings[91];
        cutsceneOverlay.animTick = 0;
        cutsceneOverlay.ready = 0;
        booth.consoleTierIndex = 0;
        screenNav.setTutorialReleaseCutscene();
        return true;
    }

    private boolean prepareDebugReleaseCutsceneDevSlot() {
        if (devProject.activeSlot >= 0 && devProject.activeSlot < devProject.slotCountMax) {
            if (ensureDebugReleaseCutsceneSlot(devProject.slots[devProject.activeSlot])) {
                return true;
            }
        }
        for (int slotIndex = 0; slotIndex < devProject.slotCountMax; slotIndex++) {
            if (ensureDebugReleaseCutsceneSlot(devProject.slots[slotIndex])) {
                devProject.activeSlot = slotIndex;
                return true;
            }
        }
        for (int gameIndex = 0; gameIndex < gameCatalog.games.length; gameIndex++) {
            Game game = gameCatalog.games[gameIndex];
            if (game.releaseStatus <= 0 || game.gameTitle == null || game.gameTitle.isEmpty()) {
                continue;
            }
            devProject.activeSlot = 0;
            DevProjectSlot slot = devProject.slots[0];
            slot.title = game.gameTitle;
            slot.cumulativeSales = game.cumulativeUnitsSold > 0 ? game.cumulativeUnitsSold : 500000;
            slot.leadStaffRosterId = 0;
            slot.genreId = game.genreId >= 0 ? game.genreId : 0;
            return true;
        }
        return false;
    }

    private static boolean ensureDebugReleaseCutsceneSlot(DevProjectSlot slot) {
        if (slot.title == null || slot.title.isEmpty()) {
            return false;
        }
        if (slot.cumulativeSales <= 0) {
            slot.cumulativeSales = 500000;
        }
        if (slot.leadStaffRosterId < 0) {
            slot.leadStaffRosterId = 0;
        }
        return true;
    }

    public boolean debugTriggerSalesChartNumberOne() {
        int saleSlotIndex = prepareDebugSalesChartMilestoneSlot(1);
        if (saleSlotIndex < 0) {
            return false;
        }
        events.enqueueGameEvent(DeferredGameEventKind.SALES_CHART_MILESTONE, saleSlotIndex, 0);
        return true;
    }

    public boolean debugTriggerGameSalesMilestone(int milestoneTierArg) {
        int gameIndex = findFirstReleasedGameForDebug();
        if (gameIndex < 0) {
            return false;
        }
        Game game = gameCatalog.games[gameIndex];
        int minimumUnits = minimumCumulativeUnitsForSalesMilestoneTier(milestoneTierArg);
        if (game.cumulativeUnitsSold < minimumUnits) {
            game.cumulativeUnitsSold = minimumUnits;
        }
        if (game.releaseStatus < 2) {
            game.releaseStatus = 2;
        }
        events.enqueueGameEvent(DeferredGameEventKind.GAME_SALES_MILESTONE, gameIndex, milestoneTierArg);
        return true;
    }

    public boolean debugTriggerThemeSalesMilestone() {
        int themeIndex = findFirstUnlockedThemeForDebug();
        if (themeIndex < 0) {
            return false;
        }
        ThemeDefinition theme = catalog.themeDefinitions[themeIndex];
        int salesTenthsBefore = theme.salesPoints / 10;
        if (salesTenthsBefore <= 0 || salesTenthsBefore > 4) {
            theme.salesPoints = 30;
            salesTenthsBefore = 3;
        }
        int threshold = catalog.themeSalesMilestoneThresholds[salesTenthsBefore];
        if (theme.salesMilestonePoints < threshold) {
            theme.salesMilestonePoints = threshold;
        }
        if (theme.unlockState < 2) {
            theme.unlockState = 2;
        }
        theme.salesPoints += 10;
        events.pendingEventSlotIndex = 0;
        events.deferredGameEventArg = themeIndex;
        dispatchDeferredThemeConsoleSalesMilestone();
        return true;
    }

    public boolean debugTriggerConsoleSalesMilestone() {
        int consoleIndex = findFirstUnlockedConsoleForDebug();
        if (consoleIndex < 0) {
            return false;
        }
        ConsoleDefinition console = catalog.consoleDefinitions[consoleIndex];
        int salesTenthsBefore = console.salesPoints / 10;
        if (salesTenthsBefore <= 0 || salesTenthsBefore > 4) {
            console.salesPoints = 30;
            salesTenthsBefore = 3;
        }
        int threshold = catalog.consoleSalesMilestoneThresholds[salesTenthsBefore];
        console.salesMilestonePoints = threshold;
        if (console.unlockState < 2) {
            console.unlockState = 2;
        }
        console.salesPoints += 10;
        events.pendingEventSlotIndex = 1;
        events.deferredGameEventArg = consoleIndex;
        dispatchDeferredThemeConsoleSalesMilestone();
        return true;
    }

    public void debugTriggerSalesAwardBanner() {
        perks.playerPerkFlags.salesAward40 = 0;
        booth.staffAssignGrid[0][1] = 0;
        devProject.milestoneTimer = 0;
        dispatchDeferredSalesAwardBanner();
    }

    public void debugTriggerDevPerkBonusMoney() {
        message.pendingMessageActionId = 0;
        confirm.dialogKind = 0;
        dispatchDeferredDevPerkBonusMoney();
    }

    public void debugTriggerHighStatPerkUnlock() {
        perks.playerPerkFlags.highStatUnlock = 0;
        int highStatCategoryId = 0;
        for (int categoryIndex = 0; categoryIndex < 4; categoryIndex++) {
            if (staffDevStats.stats.get(categoryIndex) >= 50) {
                highStatCategoryId = categoryIndex;
                break;
            }
        }
        events.enqueueGameEvent(DeferredGameEventKind.HIGH_STAT_PERK_UNLOCK, highStatCategoryId, 0);
    }

    public void debugTriggerConsoleDevBurnout() {
        perks.perkCounterFlags[PerkCounterSlot.DEV_BURNOUT_EVENT_DELAY.index] = 0;
        if (perks.isDevBurnoutInactive()) {
            perks.armDevBurnout();
        }
        events.enqueueGameEvent(DeferredGameEventKind.CONSOLE_DEV_ANNOUNCE, 0, 0);
    }

    public void debugTriggerConsoleDevCutscene() {
        perks.playerPerkFlags.devCutsceneB = 1;
        events.enqueueGameEvent(DeferredGameEventKind.CONSOLE_DEV_CUTSCENE, 8, 1);
    }

    private void clearDeferredGameEventQueue() {
        for (int gameEventQueueSlotIndex = 0; gameEventQueueSlotIndex < events.queue.length; gameEventQueueSlotIndex++) {
            events.queue[gameEventQueueSlotIndex].clear();
        }
        events.tutorialEventPendingCount = 0;
    }

    private void prepareYearEndAwardCeremonyDispatch(int awardTierArg) {
        clearDeferredGameEventQueue();
        releaseCutscene.releaseCutscenePhase = 0;
        message.clearPortraitPicker();
        message.clearPendingAction();
        releaseCutscene.releaseCutsceneReviewTier = 0;
        confirm.dialogKind = 0;
        for (int yearStatDeltaResetIndex = 0; yearStatDeltaResetIndex < 10; yearStatDeltaResetIndex++) {
            yearEndStats.grid[yearStatDeltaResetIndex % 5][yearStatDeltaResetIndex / 5].delta = 0;
        }
        events.pendingEventSlotIndex = awardTierArg;
        events.deferredGameEventArg = 0;
        dispatchDeferredYearEndAwardCeremony();
    }

    public void debugTriggerYearEndAwardsBasic() {
        prepareYearEndAwardCeremonyDispatch(15);
    }

    public void debugTriggerYearEndAwardsTier() {
        prepareYearEndAwardCeremonyDispatch(debug.nextYearEndAwardTierArg());
    }

    public void debugTriggerYearEndStatBoost() {
        clearDeferredGameEventQueue();
        message.pendingMessageActionId = 0;
        confirm.dialogKind = 0;
        for (int yearStatDeltaResetIndex = 0; yearStatDeltaResetIndex < 10; yearStatDeltaResetIndex++) {
            yearEndStats.grid[yearStatDeltaResetIndex % 5][yearStatDeltaResetIndex / 5].delta = 0;
        }
        applyYearEndStatBoostRandomDeltas();
        openYearEndStatBoostOverlay();
    }

    public void debugTriggerJobFairRecruitFlow() {
        events.enqueueGameEvent(DeferredGameEventKind.JOB_FAIR_RECRUIT, 0, 0);
    }

    public void debugTriggerSalaryLottery() {
        events.enqueueGameEvent(DeferredGameEventKind.STAFF_SALARY_REWARD, 0, 0);
    }

    public void debugTriggerMarketSlump() {
        prepareSequelFanMatchDispatch(debug.nextMarketSlumpVariant());
    }

    public void debugTriggerSequelFanMismatch() {
        prepareSequelFanMatchDispatch(4);
    }

    private void prepareSequelFanMatchDispatch(int sequelFanMatchVariant) {
        clearDeferredGameEventQueue();
        message.pendingMessageActionId = 0;
        confirm.dialogKind = 0;
        releaseCutscene.releaseCutscenePhase = 0;
        message.clearPortraitPicker();
        releaseCutscene.releaseCutsceneReviewTier = 0;
        events.pendingEventSlotIndex = sequelFanMatchVariant;
        events.deferredGameEventArg = 0;
        dispatchDeferredSequelFanMatch();
    }

    public boolean debugTriggerCompetitorCalendar() {
        int competitorSlotIndex = findDebugCompetitorReleaseSlot();
        if (competitorSlotIndex < 0) {
            return false;
        }
        clearDeferredGameEventQueue();
        message.pendingMessageActionId = 0;
        confirm.dialogKind = 0;
        releaseCutscene.releaseCutscenePhase = 0;
        events.pendingEventSlotIndex = competitorSlotIndex;
        events.deferredGameEventArg = 0;
        dispatchDeferredReleaseOrGoty();
        return true;
    }

    private int findDebugCompetitorReleaseSlot() {
        int[] scheduledSlotIndices = new int[devProject.slotCountMax];
        int scheduledSlotCount = 0;
        for (int slotIndex = 0; slotIndex < devProject.slotCountMax; slotIndex++) {
            DevProjectSlot slot = devProject.slots[slotIndex];
            if (isDebugCompetitorCalendarSlot(slot) && slot.slotState == 1) {
                scheduledSlotIndices[scheduledSlotCount++] = slotIndex;
            }
        }
        if (scheduledSlotCount > 0) {
            return scheduledSlotIndices[debug.nextCompetitorCalendarSlotIndex(scheduledSlotCount)];
        }
        for (int slotIndex = 0; slotIndex < devProject.slotCountMax; slotIndex++) {
            DevProjectSlot slot = devProject.slots[slotIndex];
            if (isDebugCompetitorCalendarSlot(slot)) {
                slot.slotState = 1;
                slot.salesStartWeek = clock.weekIndex;
                return slotIndex;
            }
        }
        return -1;
    }

    private static boolean isDebugCompetitorCalendarSlot(DevProjectSlot slot) {
        return slot.genreId != 15
                && slot.title != null
                && !slot.title.isEmpty();
    }

    public int debugAddRandomMarketGame() {
        int freeSlotIndex = -1;
        for (int slotIndex = 0; slotIndex < devProject.slots.length; slotIndex++) {
            if (devProject.slots[slotIndex].slotState == 0) {
                freeSlotIndex = slotIndex;
                break;
            }
        }
        if (freeSlotIndex < 0) {
            return -1;
        }
        DevProjectSlot slot = devProject.slots[freeSlotIndex];
        int themeIndex = catalog.internalThemeCount > 0 ? randomInt(catalog.internalThemeCount) : 0;
        ThemeDefinition theme = catalog.themeDefinitions[themeIndex];
        String themeName = theme != null && theme.name != null && !theme.name.isEmpty()
                ? theme.name
                : "Game";
        int genrePickerIndex = catalog.genrePickerOptions.length > 0
                ? randomInt(catalog.genrePickerOptions.length)
                : 0;
        String genreName = catalog.genrePickerOptions[genrePickerIndex].name;
        slot.title = themeName + " " + genreName + " " + (randomInt(900) + 100);
        slot.genreId = genrePickerIndex != 15 ? genrePickerIndex : 0;
        slot.leadStaffRosterId = catalog.companyProfileNameCount > 0
                ? randomInt(catalog.companyProfileNameCount)
                : 0;
        slot.hardSpriteIndex = randomInt(12);
        slot.slotState = 2;
        slot.salesStartWeek = clock.weekIndex;
        slot.salesEndWeek = clock.weekIndex + 48 + randomInt(192);
        slot.themeStatPoints = randomInt(80) + 20;
        slot.genreStatPoints = randomInt(80) + 20;
        slot.genrePoints = randomInt(50) + 10;
        slot.cumulativeSales = randomInt(500000) + 10000;
        slot.devCostMan = randomInt(500) + 50;
        slot.genreSalesWeightPercent = (randomInt(8) + 2) * 10;
        slot.baseCost = randomInt(100) + 10;
        slot.devBudgetMan = randomInt(200) + 50;
        slot.registerField15 = 0;
        slot.registerField16 = 0;
        if (freeSlotIndex + 1 > devProject.slotCountMax) {
            devProject.slotCountMax = freeSlotIndex + 1;
        }
        RdgsLog.i("Debug: random market game slot=" + freeSlotIndex
                + " company=" + resolveCompanyDisplayName(slot.leadStaffRosterId)
                + " title=\"" + slot.title + "\"");
        marketList.enqueueCompetitorReleaseBanner(freeSlotIndex);
        return freeSlotIndex;
    }

    public void debugTriggerSecondGameMilestone() {
        clearDeferredGameEventQueue();
        message.pendingMessageActionId = 0;
        confirm.dialogKind = 0;
        showMessageDialog(IkarStringUtil.formatIndexedPlaceholders(
                zzData.strings[1502], String.valueOf(DebugSimState.SECOND_GAME_MILESTONE_RELEASE_COUNT)), 0);
    }

    private int findFirstUnlockedConsoleForDebug() {
        if (devProject.selectedConsoleId >= 0 && devProject.selectedConsoleId < catalog.internalConsoleCount) {
            ConsoleDefinition selectedConsole = catalog.consoleDefinitions[devProject.selectedConsoleId];
            if (selectedConsole.unlockState >= 2
                    && selectedConsole.displayName != null
                    && !selectedConsole.displayName.isEmpty()) {
                return devProject.selectedConsoleId;
            }
        }
        for (int consoleIndex = 0; consoleIndex < catalog.internalConsoleCount; consoleIndex++) {
            ConsoleDefinition console = catalog.consoleDefinitions[consoleIndex];
            if (console.unlockState >= 2
                    && console.displayName != null
                    && !console.displayName.isEmpty()) {
                return consoleIndex;
            }
        }
        return -1;
    }

    private int findFirstUnlockedThemeForDebug() {
        if (devProject.selectedThemeId >= 0 && devProject.selectedThemeId < catalog.internalThemeCount) {
            ThemeDefinition selectedTheme = catalog.themeDefinitions[devProject.selectedThemeId];
            if (selectedTheme.unlockState >= 2
                    && selectedTheme.name != null
                    && !selectedTheme.name.isEmpty()) {
                return devProject.selectedThemeId;
            }
        }
        for (int themeIndex = 0; themeIndex < catalog.internalThemeCount; themeIndex++) {
            ThemeDefinition theme = catalog.themeDefinitions[themeIndex];
            if (theme.unlockState >= 2 && theme.name != null && !theme.name.isEmpty()) {
                return themeIndex;
            }
        }
        return -1;
    }

    private int findFirstReleasedGameForDebug() {
        for (int gameIndex = 0; gameIndex < gameCatalog.games.length; gameIndex++) {
            Game game = gameCatalog.games[gameIndex];
            if (game.releaseStatus > 0 && game.gameTitle != null && !game.gameTitle.isEmpty()) {
                return gameIndex;
            }
        }
        return -1;
    }

    private static int minimumCumulativeUnitsForSalesMilestoneTier(int milestoneTierArg) {
        switch (milestoneTierArg) {
            case 4:
                return 100000;
            case 5:
                return 250000;
            case 6:
                return 500000;
            case 7:
                return 1000000;
            case 8:
                return 2000000;
            case 9:
                return 5000000;
            case 10:
                return 10000000;
            case 11:
                return 20000000;
            default:
                return 100000;
        }
    }

    private int prepareDebugSalesChartMilestoneSlot(int chartRank) {
        for (int gameIndex = 0; gameIndex < gameCatalog.games.length; gameIndex++) {
            Game game = gameCatalog.games[gameIndex];
            if (game.releaseStatus <= 0 || game.gameTitle == null || game.gameTitle.isEmpty()) {
                continue;
            }
            int saleSlotIndex = game.saleSlotIndex;
            if (saleSlotIndex < 0 || saleSlotIndex >= gameCatalog.saleSlots.length) {
                saleSlotIndex = -1;
                for (int freeSlotScanIndex = 0; freeSlotScanIndex < gameCatalog.saleSlots.length; freeSlotScanIndex++) {
                    if (gameCatalog.saleSlots[freeSlotScanIndex].gameIndex < 0) {
                        saleSlotIndex = freeSlotScanIndex;
                        break;
                    }
                }
                if (saleSlotIndex < 0) {
                    continue;
                }
                game.saleSlotIndex = saleSlotIndex;
            }
            SaleSlot saleSlot = gameCatalog.saleSlots[saleSlotIndex];
            saleSlot.gameIndex = gameIndex;
            saleSlot.chartWeeks[0] = chartRank;
            saleSlot.weeklyUnits[0] = 350000;
            game.salesChartPeakWeek = chartRank;
            if (game.releaseStatus < 2) {
                game.releaseStatus = 2;
            }
            return saleSlotIndex;
        }
        return -1;
    }

    public boolean debugTriggerRandomStaffMegaBurn() {
        int eligibleStaffCount = collectSeatedStaffForMegaBurn();
        if (eligibleStaffCount <= 0) {
            return false;
        }
        triggerStaffMegaBurnAtDesk(
                ScratchBuffers.randomDeskStaffPool[randomInt(eligibleStaffCount)]);
        return true;
    }

    public boolean debugTriggerAllStaffMegaBurn() {
        int eligibleStaffCount = collectSeatedStaffForMegaBurn();
        if (eligibleStaffCount <= 0) {
            return false;
        }
        for (int staffIndex = 0; staffIndex < eligibleStaffCount; staffIndex++) {
            triggerStaffMegaBurnAtDesk(ScratchBuffers.randomDeskStaffPool[staffIndex]);
        }
        return true;
    }

    public boolean debugTriggerRandomStaffStatImprovement() {
        int eligibleStaffCount = collectSeatedStaffAtDesk();
        if (eligibleStaffCount <= 0) {
            return false;
        }
        int officeEntityIndex =
                ScratchBuffers.randomDeskStaffPool[randomInt(eligibleStaffCount)];
        events.enqueueGameEvent(DeferredGameEventKind.BOOTH_MID_FLOOR_TRAINING, officeEntityIndex, 0);
        return true;
    }

    public boolean debugAddTenProjectCoreStats() {
        if (devProject.progress <= 0 || devProject.progress >= devProject.progressTarget) {
            return false;
        }
        for (StaffDevStatsState.StaffCoreStat stat : StaffDevStatsState.StaffCoreStat.values()) {
            stat.addClamped(DevelopDebugMenuAction.DEBUG_PROJECT_STAT_GRANT, 0, 999);
        }
        staffDevStats.clampToActiveDevTargets();
        return true;
    }

    private static void clampStaffStatsToActiveDevTargets() {
        staffDevStats.clampToActiveDevTargets();
    }

    private int collectSeatedStaffForMegaBurn() {
        if (ScratchBuffers.randomDeskStaffPool == null
                || ScratchBuffers.randomDeskStaffPool.length < office.staffSlotCount) {
            ScratchBuffers.randomDeskStaffPool = new int[office.staffSlotCount];
        }
        int eligibleStaffCount = 0;
        for (int deskSlotIndex = 0; deskSlotIndex < office.staffSlotCount; deskSlotIndex++) {
            int rosterId = office.officeDeskAssignments[deskSlotIndex].staffRosterId;
            if (rosterId < 0) {
                continue;
            }
            int officeEntityIndex = office.staffMembers[rosterId].officeEntityIndex;
            if (!isSeatedAtDesk(officeEntityIndex)) {
                continue;
            }
            ScratchBuffers.randomDeskStaffPool[eligibleStaffCount] = officeEntityIndex;
            eligibleStaffCount++;
        }
        return eligibleStaffCount;
    }

    private int collectSeatedStaffAtDesk() {
        if (ScratchBuffers.randomDeskStaffPool == null
                || ScratchBuffers.randomDeskStaffPool.length < office.staffSlotCount) {
            ScratchBuffers.randomDeskStaffPool = new int[office.staffSlotCount];
        }
        int eligibleStaffCount = 0;
        for (int deskSlotIndex = 1; deskSlotIndex < office.staffSlotCount; deskSlotIndex++) {
            int rosterId = office.officeDeskAssignments[deskSlotIndex].staffRosterId;
            if (rosterId < 0) {
                continue;
            }
            int officeEntityIndex = office.staffMembers[rosterId].officeEntityIndex;
            if (!isSeatedAtDesk(officeEntityIndex)) {
                continue;
            }
            ScratchBuffers.randomDeskStaffPool[eligibleStaffCount] = officeEntityIndex;
            eligibleStaffCount++;
        }
        return eligibleStaffCount;
    }

    private static boolean isSeatedAtDesk(int officeEntityIndex) {
        OfficeEntity entity = office.officeEntities[officeEntityIndex];
        return entity.active > 0
                && entity.atDeskFlag == 1
                && entity.deskSlot >= OfficeSpriteState.OFFICE_WALK_NODE_DESK_0
                && entity.deskSlot <= OfficeSpriteState.OFFICE_WALK_NODE_DESK_8;
    }

    private static void triggerStaffMegaBurnAtDesk(int officeEntityIndex) {
        OfficeEntity entity = office.officeEntities[officeEntityIndex];
        entity.actionAnimFrame = 1;
        entity.workAnimTimer = 0;
        entity.workingStatIndex = randomInt(StaffDevStatsState.StaffCoreStat.COUNT);
        entity.statBubbleValue = 0;
        office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.MEGA);
        staffDevStats.devRandomEventCooldowns[1] = 0;
        GameRuntime audioRuntime = GameRuntime.getRuntime();
        if (audioRuntime != null && audioRuntime.gameSim != null) {
            audioRuntime.gameSim.playAudioTrack(1, 7);
        }
    }

    private void dispatchDeferredJobFairRecruit() {
        jobFair.dispatchDeferredRecruit(this);
    }

    private void dispatchDeferredEngineContractDone() {
        devContracts.completedContractSlotIndex = events.pendingEventSlotIndex;
        showMessageDialog(IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2139], catalog.devContractBlueprints[devContracts.contractSlots[devContracts.completedContractSlotIndex].blueprintId].name), 0);
        message.pendingMessageActionId = 9;
    }

    private void dispatchDeferredBoothMidFloorTraining() {
        int pendingAssignPhaseId = getPendingDevAssignGamePhaseId();
        if (pendingAssignPhaseId >= 0) {
            if (pendingAssignPhaseId == 8) {
                dispatchDeferredThemeAwardBanner();
            } else {
                dispatchDeferredSalesAwardBanner();
            }
            return;
        }
        int statGapWriteIndex;
        int statGapCount;
        office.selectedStaffRosterId = office.officeEntities[events.pendingEventSlotIndex].rosterId;
        trainingPoints.trainingChairAnimTick = 0;
        if (devProject.isEngineUpgrade()) {
            int engineStatGapWriteIndex = 0;
            int[] engineStatGapCategoryIds = new int[4];
            int engineStatGapScanIndex = 0;
            while (engineStatGapScanIndex < 4) {
                if (devContracts.contractSlots[devContracts.activeContractSlotIndex].upgradeStatTargets[engineStatGapScanIndex] - staffDevStats.stats.get(engineStatGapScanIndex) > 0) {
                    statGapCount = engineStatGapWriteIndex + 1;
                    engineStatGapCategoryIds[engineStatGapWriteIndex] = engineStatGapScanIndex;
                } else {
                    statGapCount = engineStatGapWriteIndex;
                }
                engineStatGapScanIndex++;
                engineStatGapWriteIndex = statGapCount;
            }
            if (engineStatGapWriteIndex > 0) {
                trainingPoints.reviewStatCategoryIndex = engineStatGapCategoryIds[randomInt(engineStatGapWriteIndex)];
            }
        } else if (devProject.isTraining()) {
            int devStatGapWriteIndex = 0;
            int[] devStatGapCategoryIds = new int[4];
            int devStatGapScanIndex = 0;
            while (devStatGapScanIndex < 4) {
                if (devProject.statTargets[devStatGapScanIndex] - staffDevStats.stats.get(devStatGapScanIndex) > 0) {
                    statGapWriteIndex = devStatGapWriteIndex + 1;
                    devStatGapCategoryIds[devStatGapWriteIndex] = devStatGapScanIndex;
                } else {
                    statGapWriteIndex = devStatGapWriteIndex;
                }
                devStatGapScanIndex++;
                devStatGapWriteIndex = statGapWriteIndex;
            }
            trainingPoints.reviewStatCategoryIndex = devStatGapCategoryIds[randomInt(devStatGapWriteIndex)];
        } else {
            trainingPoints.reviewStatCategoryIndex = randomInt(4);
        }
        trainingPoints.trainingPointsBudget = 20;
        int trainingBudgetFromCashMan = ((economy.moneyYenMan / 20) / 10) * 10;
        trainingPoints.trainingPointsAwarded = trainingBudgetFromCashMan;
        if (trainingBudgetFromCashMan < 500) {
            trainingPoints.trainingPointsAwarded = 500;
        }
        if (trainingPoints.trainingPointsAwarded > 8000) {
            trainingPoints.trainingPointsAwarded = 8000;
        }
        StaffMember staffMember = office.staffMembers[office.selectedStaffRosterId];
        openMessageScreen(devProject.isEngineUpgrade() ? IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2136], catalog.devContractBlueprints[devContracts.contractSlots[devContracts.activeContractSlotIndex].blueprintId].name + "\t" + trainingPoints.reviewStatCategoryNames[trainingPoints.reviewStatCategoryIndex]) : (devProject.isTraining()) ? IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2137], trainingPoints.reviewStatCategoryNames[trainingPoints.reviewStatCategoryIndex]) : IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2138], trainingPoints.reviewStatCategoryNames[trainingPoints.reviewStatCategoryIndex]), 0, 1, 14, 4, staffMember.defaultName, staffMember.bodySpriteId, staffMember.faceSpriteId);
        message.pendingMessageActionId = 11;
    }

    private void dispatchDeferredItemShopIntro() {
        itemShop.dispatchIntro(this);
    }

    private void dispatchDeferredGameExpoBoothIntro() {
        String gameExpoInviteMessageText;
        booth.visitorCount = 0;
        menuNav.listRowIndex = 0;
        loadOfficeBackgroundTexture(4, 4);
        if (tutorialMilestones.gameExpoInvite == 0) {
            tutorialMilestones.gameExpoInvite = 1;
            gameExpoInviteMessageText = zzData.strings[1381];
        } else {
            gameExpoInviteMessageText = zzData.strings[1382];
        }
        showMessageDialog(gameExpoInviteMessageText, ScreenNavigationState.SCREEN_GAME_EXPO_BOOTH);
    }

    private void dispatchDeferredReleaseFanParade() {
        releaseCutscene.dispatchReleaseFanParade(this);
    }

    private void dispatchDeferredGameExpoDialog() {
        OfficeUpgradeAction.dispatchUpgradePrompt(this);
    }

    private void dispatchDeferredSalesChartMilestone() {
        SaleSlot pendingSaleSlot = gameCatalog.saleSlots[events.pendingEventSlotIndex];
        gameCatalog.currentGameIndex = pendingSaleSlot.gameIndex;
        Game currentGame = gameCatalog.games[gameCatalog.currentGameIndex];
        String salesChartAnnouncementText = currentGame.gameTitle + zzData.strings[2134] + formatNumberWithCommas(pendingSaleSlot.weeklyUnits[0]) + zzData.strings[2135];
        showMessageDialog(pendingSaleSlot.chartWeeks[0] == 1 ? salesChartAnnouncementText + zzData.strings[1400] : pendingSaleSlot.chartWeeks[0] == 2 ? salesChartAnnouncementText + zzData.strings[1401] : pendingSaleSlot.chartWeeks[0] == 3 ? salesChartAnnouncementText + zzData.strings[1402] : pendingSaleSlot.chartWeeks[0] <= 10 ? salesChartAnnouncementText + IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1403], String.valueOf(pendingSaleSlot.chartWeeks[0])) : pendingSaleSlot.chartWeeks[0] <= 15 ? salesChartAnnouncementText + IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1404], String.valueOf(pendingSaleSlot.chartWeeks[0])) : pendingSaleSlot.chartWeeks[0] <= 20 ? salesChartAnnouncementText + IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1405], String.valueOf(pendingSaleSlot.chartWeeks[0])) : pendingSaleSlot.chartWeeks[0] <= 25 ? salesChartAnnouncementText + IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1406], String.valueOf(pendingSaleSlot.chartWeeks[0])) : pendingSaleSlot.chartWeeks[0] <= 30 ? salesChartAnnouncementText + IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1407], String.valueOf(pendingSaleSlot.chartWeeks[0])) : salesChartAnnouncementText + zzData.strings[1408], 0);
        message.pendingMessageActionId = 18;
    }

    private void dispatchDeferredSalesAwardBanner() {
        DevAssignMilestone milestone = DevAssignMilestone.GRAPHICS_40;
        projectBanner.scrollMode = 1;
        perks.playerPerkFlags.salesAward40 = 1;
        devProject.milestoneTimer = 0;
        String salesAwardIntroText = zzData.strings[1325];
        if (gameCatalog.gamesReleasedCount == 0) {
            salesAwardIntroText = salesAwardIntroText + zzData.strings[1327];
        }
        showMessageDialog(salesAwardIntroText, 0);
        message.pendingMessageActionId = milestone.messageActionId;
    }

    private void dispatchDeferredThemeAwardBanner() {
        DevAssignMilestone milestone = DevAssignMilestone.SOUND_80;
        projectBanner.scrollMode = 1;
        perks.playerPerkFlags.themeAward80 = 1;
        devProject.milestoneTimer = 0;
        String themeAwardIntroText = zzData.strings[1326];
        if (gameCatalog.gamesReleasedCount == 0) {
            themeAwardIntroText = themeAwardIntroText + zzData.strings[1328];
        }
        showMessageDialog(themeAwardIntroText, 0);
        message.pendingMessageActionId = milestone.messageActionId;
    }

    private void dispatchDeferredRandomMilestoneDialog() {
        String randomEventMilestoneText = "";
        if (events.pendingEventSlotIndex == 0) {
            loadOfficeFloorAndOverlay(sprites.officeSizeTier);
            monthlyBudget.restoreWeeksTotalFromPeak();
            for (int themePeakRestoreIndex = 0; themePeakRestoreIndex < catalog.internalThemeCount; themePeakRestoreIndex++) {
                ThemeDefinition themeDefinition = catalog.themeDefinitions[themePeakRestoreIndex];
                int peakThemeSalesPoint = catalog.peakThemeSalesPoints[themePeakRestoreIndex];
                if (themeDefinition.salesPoints < peakThemeSalesPoint) {
                    themeDefinition.salesPoints = peakThemeSalesPoint;
                }
            }
            for (int consolePeakRestoreIndex = 0; consolePeakRestoreIndex < catalog.internalConsoleCount; consolePeakRestoreIndex++) {
                ConsoleDefinition consoleDefinition = catalog.consoleDefinitions[consolePeakRestoreIndex];
                int peakConsoleSalesPoint = catalog.peakConsoleSalesPoints[consolePeakRestoreIndex];
                if (consoleDefinition.salesPoints < peakConsoleSalesPoint) {
                    consoleDefinition.salesPoints = peakConsoleSalesPoint;
                }
            }
            randomEventMilestoneText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1329], economy.activeCompanyName);
        } else if (events.pendingEventSlotIndex == 4) {
            randomEventMilestoneText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1502], String.valueOf(gameCatalog.gamesReleasedCount));
        } else if (events.pendingEventSlotIndex == 9) {
            randomEventMilestoneText = zzData.strings[1480];
        } else if (events.pendingEventSlotIndex == 11) {
            randomEventMilestoneText = zzData.strings[2132];
        } else if (events.pendingEventSlotIndex == 13) {
            randomEventMilestoneText = zzData.strings[2133];
        } else if (events.pendingEventSlotIndex == 15) {
            randomEventMilestoneText = zzData.strings[1500];
        }
        showMessageDialog(randomEventMilestoneText, 0);
    }

    private void dispatchDeferredYearEndAwardCeremony() {
        playAudioTrack(1, 1);
        String yearEndAwardCeremonyText = zzData.strings[events.pendingEventSlotIndex + 1500];
        if (events.pendingEventSlotIndex == 1) {
            yearEndAwardCeremonyText = zzData.strings[1501];
            yearEndStats.grid[0][0].delta = 5;
            yearEndStats.grid[0][1].delta = 5;
            yearEndStats.grid[1][0].delta = 5;
            yearEndStats.grid[1][1].delta = 5;
            yearEndStats.grid[2][0].delta = 5;
            yearEndStats.grid[2][1].delta = 5;
            yearEndStats.grid[3][0].delta = 5;
            yearEndStats.grid[3][1].delta = 5;
            yearEndStats.grid[4][0].delta = 5;
            yearEndStats.grid[4][1].delta = 5;
        } else if (events.pendingEventSlotIndex == 15) {
            yearEndStats.grid[0][0].delta = 10;
            yearEndStats.grid[0][1].delta = 9;
            yearEndStats.grid[1][0].delta = 25;
            yearEndStats.grid[1][1].delta = 23;
            yearEndStats.grid[2][0].delta = 8;
            yearEndStats.grid[2][1].delta = 6;
        } else if (events.pendingEventSlotIndex == 16) {
            yearEndStats.grid[2][0].delta = 8;
            yearEndStats.grid[2][1].delta = 7;
            yearEndStats.grid[3][0].delta = 27;
            yearEndStats.grid[3][1].delta = 21;
            yearEndStats.grid[4][0].delta = 10;
            yearEndStats.grid[4][1].delta = 8;
        } else if (events.pendingEventSlotIndex == 30) {
            yearEndStats.grid[2][0].delta = 8;
            yearEndStats.grid[2][1].delta = 7;
            yearEndStats.grid[3][0].delta = 27;
            yearEndStats.grid[3][1].delta = 21;
            yearEndStats.grid[4][0].delta = 10;
            yearEndStats.grid[4][1].delta = 8;
        } else if (events.pendingEventSlotIndex == 31) {
            yearEndStats.grid[0][0].delta = 5;
            yearEndStats.grid[0][1].delta = 9;
            yearEndStats.grid[1][0].delta = 3;
            yearEndStats.grid[1][1].delta = 15;
            yearEndStats.grid[2][0].delta = 7;
            yearEndStats.grid[2][1].delta = 7;
            yearEndStats.grid[3][0].delta = 0;
            yearEndStats.grid[3][1].delta = 3;
            yearEndStats.grid[4][0].delta = 2;
            yearEndStats.grid[4][1].delta = 0;
        } else if (events.pendingEventSlotIndex == 32) {
            yearEndStats.grid[0][0].delta = 2;
            yearEndStats.grid[0][1].delta = 1;
            yearEndStats.grid[1][0].delta = 6;
            yearEndStats.grid[1][1].delta = 4;
            yearEndStats.grid[2][0].delta = 8;
            yearEndStats.grid[2][1].delta = 8;
            yearEndStats.grid[3][0].delta = 8;
            yearEndStats.grid[3][1].delta = 13;
            yearEndStats.grid[4][0].delta = 3;
            yearEndStats.grid[4][1].delta = 2;
        } else if (events.pendingEventSlotIndex == 33) {
            yearEndStats.grid[0][0].delta = 0;
            yearEndStats.grid[0][1].delta = 0;
            yearEndStats.grid[1][0].delta = 9;
            yearEndStats.grid[1][1].delta = 7;
            yearEndStats.grid[2][0].delta = 12;
            yearEndStats.grid[2][1].delta = 11;
            yearEndStats.grid[3][0].delta = 3;
            yearEndStats.grid[3][1].delta = 2;
            yearEndStats.grid[4][0].delta = 1;
            yearEndStats.grid[4][1].delta = 0;
        } else if (events.pendingEventSlotIndex == 34) {
            yearEndStats.grid[0][0].delta = 0;
            yearEndStats.grid[0][1].delta = 0;
            yearEndStats.grid[1][0].delta = 2;
            yearEndStats.grid[1][1].delta = 3;
            yearEndStats.grid[2][0].delta = 12;
            yearEndStats.grid[2][1].delta = 1;
            yearEndStats.grid[3][0].delta = 20;
            yearEndStats.grid[3][1].delta = 8;
            yearEndStats.grid[4][0].delta = 3;
            yearEndStats.grid[4][1].delta = 0;
        }
        showAnnouncement(yearEndAwardCeremonyText, 14, 3);
        releaseCutscene.releaseCutsceneOfficeBgIndex = 0;
        loadOfficeBackgroundTexture(4, releaseCutscene.releaseCutsceneOfficeBgIndex);
        releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
    }

    private void dispatchDeferredConsoleDevAnnounce() {
        playAudioTrack(1, 2);
        if (events.pendingEventSlotIndex == 0) {
            if (devProject.progress <= 0 || !(devProject.isGameOrSequel())) {
                showAnnouncement(zzData.strings[1384], 14, 3);
            } else {
                for (int devBurnoutStatIndex = 0; devBurnoutStatIndex < 4; devBurnoutStatIndex++) {
                    int devBurnoutStat = staffDevStats.stats.get(devBurnoutStatIndex);
                    staffDevStats.stats.set(devBurnoutStatIndex, (devBurnoutStat * (70 - randomInt(20))) / 100);
                }
                showAnnouncement(zzData.strings[1383], 14, 3);
            }
            releaseCutscene.releaseCutscenePhase = 6;
        }
        releaseCutscene.releaseCutsceneOfficeBgIndex = 1;
        loadOfficeBackgroundTexture(4, releaseCutscene.releaseCutsceneOfficeBgIndex);
        releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
    }

    private void dispatchDeferredGameSalesMilestone() {
        playAudioTrack(1, 1);
        gameCatalog.currentGameIndex = events.pendingEventSlotIndex;
        Game currentGame = gameCatalog.games[gameCatalog.currentGameIndex];
        int salesMilestoneThresholdMan = 0;
        if (events.deferredGameEventArg == 4) {
            salesMilestoneThresholdMan = 10;
        } else if (events.deferredGameEventArg == 5) {
            salesMilestoneThresholdMan = 25;
        } else if (events.deferredGameEventArg == 6) {
            salesMilestoneThresholdMan = 50;
        } else if (events.deferredGameEventArg == 7) {
            salesMilestoneThresholdMan = 100;
        } else if (events.deferredGameEventArg == 8) {
            salesMilestoneThresholdMan = 200;
        } else if (events.deferredGameEventArg == 9) {
            salesMilestoneThresholdMan = 500;
        } else if (events.deferredGameEventArg == 10) {
            salesMilestoneThresholdMan = 1000;
        } else if (events.deferredGameEventArg == 11) {
            salesMilestoneThresholdMan = 2000;
        }
        showAnnouncement(IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2131], currentGame.gameTitle + "\t" + salesMilestoneThresholdMan), 14, 3);
        releaseCutscene.releaseCutsceneOfficeBgIndex = 0;
        loadOfficeBackgroundTexture(4, releaseCutscene.releaseCutsceneOfficeBgIndex);
        releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
    }

    private void dispatchDeferredBugRecall() {
        Game currentGame = gameCatalog.games[events.deferredGameEventArg];
        gameCatalog.currentGameIndex = events.deferredGameEventArg;
        playAudioTrack(1, 2);
        if (events.pendingEventSlotIndex == 0) {
            showAnnouncement(IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2129], currentGame.gameTitle), 14, 3);
            economy.themePopularity -= 5;
            for (int yearStatDeltaGridIndex = 0; yearStatDeltaGridIndex < 10; yearStatDeltaGridIndex++) {
                yearEndStats.grid[yearStatDeltaGridIndex % 5][yearStatDeltaGridIndex / 5].delta = -(randomInt(3) + 12);
            }
        } else {
            showAnnouncement(IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2130], currentGame.gameTitle), 14, 3);
            economy.themePopularity -= 8;
            enqueueScrollingBanner(IkarStringUtil.formatIndexedPlaceholders(zzData.str(ZzDataStringId.GAME_DELISTED_BANNER), currentGame.gameTitle));
            currentGame.releaseStatus = 3;
            releaseCutscene.pendingCutsceneMoneyMan = -((currentGame.cumulativeUnitsSold * 1200) / 10000);
            releaseCutscene.pendingCutsceneMoneyReason = 0;
            for (int yearStatPenaltyGridIndex = 0; yearStatPenaltyGridIndex < 10; yearStatPenaltyGridIndex++) {
                yearEndStats.grid[yearStatPenaltyGridIndex % 5][yearStatPenaltyGridIndex / 5].delta = -(randomInt(5) + 15);
            }
        }
        releaseCutscene.releaseCutsceneOfficeBgIndex = 1;
        loadOfficeBackgroundTexture(4, releaseCutscene.releaseCutsceneOfficeBgIndex);
        releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
    }

    private void dispatchDeferredMediaPraise() {
        Game currentGame = gameCatalog.games[events.deferredGameEventArg];
        gameCatalog.currentGameIndex = events.deferredGameEventArg;
        int praiseStatDeltaBase = 0;
        int praiseSalePriceBump = 0;
        int praiseThemePopularityTarget = 0;
        int praiseThemePopularityGain = 0;
        String mediaPraiseAnnouncementText = "";
        releaseCutscene.releaseCutsceneOfficeBgIndex = 0;
        playAudioTrack(1, 1);
        gameCatalog.addSaleSlotHype(currentGame.saleSlotIndex, 10);
        int praiseYearStatCompareThreshold = 0;
        if (events.pendingEventSlotIndex == 0) {
            mediaPraiseAnnouncementText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2124], currentGame.gameTitle);
            praiseStatDeltaBase = 5;
            praiseSalePriceBump = 3;
            praiseYearStatCompareThreshold = 40;
            praiseThemePopularityTarget = 4;
            praiseThemePopularityGain = 30;
        } else if (events.pendingEventSlotIndex == 1) {
            mediaPraiseAnnouncementText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2125], currentGame.gameTitle);
            praiseStatDeltaBase = 8;
            praiseSalePriceBump = 6;
            praiseYearStatCompareThreshold = 60;
            praiseThemePopularityTarget = 6;
            praiseThemePopularityGain = 30;
        } else if (events.pendingEventSlotIndex == 2) {
            mediaPraiseAnnouncementText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2126], currentGame.gameTitle);
            praiseStatDeltaBase = 10;
            praiseSalePriceBump = 9;
            praiseYearStatCompareThreshold = 90;
            praiseThemePopularityTarget = 6;
            praiseThemePopularityGain = 40;
        } else if (events.pendingEventSlotIndex == 3) {
            mediaPraiseAnnouncementText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2127], currentGame.gameTitle);
            praiseStatDeltaBase = 15;
            praiseSalePriceBump = 15;
            praiseYearStatCompareThreshold = 140;
            praiseThemePopularityTarget = 6;
            praiseThemePopularityGain = 50;
        } else if (events.pendingEventSlotIndex == 4) {
            mediaPraiseAnnouncementText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2128], currentGame.gameTitle);
            praiseStatDeltaBase = 17;
            praiseSalePriceBump = 20;
            praiseYearStatCompareThreshold = 200;
            praiseThemePopularityTarget = 6;
            praiseThemePopularityGain = 60;
        }
        for (int praiseYearStatGridIndex = 0; praiseYearStatGridIndex < 10; praiseYearStatGridIndex++) {
            if (praiseYearStatCompareThreshold > yearEndStats.grid[praiseYearStatGridIndex % 5][praiseYearStatGridIndex / 5].points) {
                yearEndStats.grid[praiseYearStatGridIndex % 5][praiseYearStatGridIndex / 5].delta = randomInt(4) + praiseStatDeltaBase;
            }
        }
        SaleSlot praiseSaleSlot = gameCatalog.saleSlots[currentGame.saleSlotIndex];
        praiseSaleSlot.salePrice = praiseSalePriceBump + praiseSaleSlot.salePrice;
        if (economy.themePopularity < praiseThemePopularityGain) {
            economy.themePopularity += praiseThemePopularityTarget;
        }
        showAnnouncement(mediaPraiseAnnouncementText, 14, 3);
        loadOfficeBackgroundTexture(4, releaseCutscene.releaseCutsceneOfficeBgIndex);
        releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
    }

    private void dispatchDeferredStaffSalaryReward() {
        String devRandomRewardMessageText;
        int seatedStaffJobTitleSum = 0;
        for (int deskSlotIndexForSalary = 1; deskSlotIndexForSalary < office.staffSlotCount; deskSlotIndexForSalary++) {
            OfficeDeskAssignment deskAssignment = office.officeDeskAssignments[deskSlotIndexForSalary];
            if (deskAssignment.staffRosterId >= 0) {
                seatedStaffJobTitleSum += office.staffMembers[deskAssignment.staffRosterId].jobTitleIndex;
            }
        }
        String fiscalYearSalaryPhase;
        if (tutorialMilestones.marchSalaryPhase == 0) {
            tutorialMilestones.marchSalaryPhase = 1;
            devRandomRewardMessageText = zzData.strings[1330];
            fiscalYearSalaryPhase = "firstMarchGovSubsidy";
        } else if (tutorialMilestones.marchSalaryPhase == 2) {
            tutorialMilestones.marchSalaryPhase = 3;
            devRandomRewardMessageText = zzData.strings[1331];
            fiscalYearSalaryPhase = "preMarchWarning";
        } else {
            devRandomRewardMessageText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1907], formatMoneyDisplay(seatedStaffJobTitleSum));
            message.pendingMessageActionId = 24;
            fiscalYearSalaryPhase = "payrollDeduction";
        }
        showMessageDialog(devRandomRewardMessageText, 0);
    }

    private void dispatchDeferredRandomYearEvent() {
        int randomMediaEventKind;
        String gameExpoIntroMessageText;
        int randomMediaIntroVariant;
        int randomMediaReviewScoreDelta;
        String randomMediaReviewMessageText;
        String randomMediaConsoleReviewSuffix;
        boolean randomMediaCompatBonusFlag;
        runGamePhaseAction(2, 0);
        String randomYearEventDialogText = "";
        int randomEventStatCapThreshold = 0;
        if (events.pendingEventSlotIndex == 0) {
            scrollingBanner.randomEventBannerText = zzData.strings[2199];
            randomYearEventDialogText = zzData.strings[1476];
        } else if (events.pendingEventSlotIndex == 1) {
            yearEndStats.grid[0][0].delta = 8;
            yearEndStats.grid[0][1].delta = 2;
            yearEndStats.grid[1][0].delta = 10;
            yearEndStats.grid[1][1].delta = 6;
            yearEndStats.grid[2][0].delta = 15;
            yearEndStats.grid[2][1].delta = 2;
            scrollingBanner.randomEventBannerText = zzData.strings[2200];
            randomYearEventDialogText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2198], economy.activeCompanyName + "\t" + office.staffMembers[events.deferredGameEventArg].defaultName);
        } else if (events.pendingEventSlotIndex == 2) {
            scrollingBanner.randomEventBannerText = zzData.strings[2201];
            randomYearEventDialogText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2202], devProject.slots[events.deferredGameEventArg].title);
        } else if (events.pendingEventSlotIndex == 3 || events.pendingEventSlotIndex == 4 || events.pendingEventSlotIndex == 44) {
            Game randomYearEventGame = gameCatalog.games[events.deferredGameEventArg];
            if (events.pendingEventSlotIndex == 3) {
                yearEndStats.grid[0][0].delta = 5;
                yearEndStats.grid[0][1].delta = 2;
                yearEndStats.grid[1][0].delta = 5;
                yearEndStats.grid[1][1].delta = 3;
                yearEndStats.grid[2][0].delta = 4;
                yearEndStats.grid[2][1].delta = 4;
                scrollingBanner.randomEventBannerText = zzData.strings[2203];
                randomYearEventDialogText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2204], randomYearEventGame.gameTitle + "\t" + catalog.themeDefinitions[randomYearEventGame.themeId].name);
            } else if (events.pendingEventSlotIndex == 4) {
                yearEndStats.grid[0][0].delta = 10;
                yearEndStats.grid[0][1].delta = 7;
                yearEndStats.grid[1][0].delta = 8;
                yearEndStats.grid[1][1].delta = 5;
                yearEndStats.grid[2][0].delta = 7;
                yearEndStats.grid[2][1].delta = 3;
                scrollingBanner.randomEventBannerText = zzData.strings[2207];
                randomYearEventDialogText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2208], randomYearEventGame.gameTitle + "\t" + economy.activeCompanyName + "\t" + catalog.themeDefinitions[randomYearEventGame.themeId].name);
            } else {
                yearEndStats.grid[3][0].delta = 10;
                scrollingBanner.randomEventBannerText = zzData.strings[2252];
                randomYearEventDialogText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2253], catalog.consoleDefinitions[randomYearEventGame.consoleId].displayName);
            }
        } else if (events.pendingEventSlotIndex == 5) {
            scrollingBanner.randomEventBannerText = zzData.strings[2212];
            randomYearEventDialogText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2213], economy.activeCompanyName);
        } else if (events.pendingEventSlotIndex == 6) {
            yearEndStats.grid[0][0].delta = 5;
            yearEndStats.grid[0][1].delta = 5;
            yearEndStats.grid[1][0].delta = 4;
            yearEndStats.grid[1][1].delta = 4;
            yearEndStats.grid[2][0].delta = 3;
            yearEndStats.grid[2][1].delta = 3;
            yearEndStats.grid[3][0].delta = 2;
            yearEndStats.grid[3][1].delta = 2;
            yearEndStats.grid[4][0].delta = 1;
            yearEndStats.grid[4][1].delta = 1;
            scrollingBanner.randomEventBannerText = zzData.strings[2215];
            randomYearEventDialogText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2216], economy.activeCompanyName + "\t" + office.staffMembers[events.deferredGameEventArg].defaultName);
        } else if (events.pendingEventSlotIndex == 7) {
            yearEndStats.grid[0][0].delta = 7;
            yearEndStats.grid[0][1].delta = 7;
            yearEndStats.grid[1][0].delta = 6;
            yearEndStats.grid[1][1].delta = 6;
            yearEndStats.grid[2][0].delta = 5;
            yearEndStats.grid[2][1].delta = 5;
            yearEndStats.grid[3][0].delta = 4;
            yearEndStats.grid[3][1].delta = 4;
            yearEndStats.grid[4][0].delta = 2;
            yearEndStats.grid[4][1].delta = 2;
            scrollingBanner.randomEventBannerText = zzData.strings[2219];
            randomYearEventDialogText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2220], economy.activeCompanyName);
        } else if (events.pendingEventSlotIndex == 8) {
            scrollingBanner.randomEventBannerText = zzData.strings[2222];
            randomYearEventDialogText = zzData.strings[2223];
        } else if (events.pendingEventSlotIndex == 9) {
            yearEndStats.grid[0][0].delta = 8;
            yearEndStats.grid[0][1].delta = 7;
            yearEndStats.grid[1][0].delta = 8;
            yearEndStats.grid[1][1].delta = 7;
            yearEndStats.grid[2][0].delta = 8;
            yearEndStats.grid[2][1].delta = 7;
            yearEndStats.grid[3][0].delta = 8;
            yearEndStats.grid[3][1].delta = 7;
            yearEndStats.grid[4][0].delta = 8;
            yearEndStats.grid[4][1].delta = 7;
            randomEventStatCapThreshold = 250;
            scrollingBanner.randomEventBannerText = zzData.strings[2224];
            randomYearEventDialogText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2225], economy.activeCompanyName + "\t" + zzData.strings[(events.deferredGameEventArg + 1350) - 1]);
        } else if (events.pendingEventSlotIndex == 10) {
            yearEndStats.grid[0][0].delta = 12;
            yearEndStats.grid[0][1].delta = 10;
            yearEndStats.grid[1][0].delta = 12;
            yearEndStats.grid[1][1].delta = 10;
            yearEndStats.grid[2][0].delta = 12;
            yearEndStats.grid[2][1].delta = 10;
            yearEndStats.grid[3][0].delta = 12;
            yearEndStats.grid[3][1].delta = 10;
            yearEndStats.grid[4][0].delta = 12;
            yearEndStats.grid[4][1].delta = 10;
            randomEventStatCapThreshold = 500;
            scrollingBanner.randomEventBannerText = zzData.strings[2228];
            randomYearEventDialogText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2229], economy.activeCompanyName);
        } else if (events.pendingEventSlotIndex == 11) {
            scrollingBanner.randomEventBannerText = zzData.strings[2233];
            randomYearEventDialogText = zzData.strings[2234];
        } else if (events.pendingEventSlotIndex == 12) {
            scrollingBanner.randomEventBannerText = zzData.strings[2235];
            randomYearEventDialogText = zzData.strings[2236];
        } else if (events.pendingEventSlotIndex == 13) {
            scrollingBanner.randomEventBannerText = zzData.strings[2237];
            randomYearEventDialogText = zzData.strings[2238];
        } else if (events.pendingEventSlotIndex == 14) {
            scrollingBanner.randomEventBannerText = zzData.strings[2239];
            randomYearEventDialogText = zzData.strings[2240];
        } else if (events.pendingEventSlotIndex == 15) {
            scrollingBanner.randomEventBannerText = zzData.strings[2241];
            randomYearEventDialogText = zzData.strings[2242];
        } else if (events.pendingEventSlotIndex == 18) {
            scrollingBanner.randomEventBannerText = zzData.strings[1909];
            randomYearEventDialogText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1910], economy.activeCompanyName);
        } else if (events.pendingEventSlotIndex == 19) {
            scrollingBanner.randomEventBannerText = zzData.strings[1497];
            randomYearEventDialogText = zzData.strings[1498];
        } else if (events.pendingEventSlotIndex == 40) {
            yearEndStats.grid[1][0].delta = 10;
            scrollingBanner.randomEventBannerText = zzData.strings[2243];
            randomYearEventDialogText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2244], economy.activeCompanyName + "\t" + gameCatalog.games[menuNav.listItemIds[0]].gameTitle);
        } else if (events.pendingEventSlotIndex == 41) {
            yearEndStats.grid[2][1].delta = 10;
            yearEndStats.grid[4][1].delta = 5;
            scrollingBanner.randomEventBannerText = zzData.strings[2246];
            randomYearEventDialogText = zzData.strings[2247];
        } else if (events.pendingEventSlotIndex == 42) {
            yearEndStats.grid[3][0].delta = 10;
            yearEndStats.grid[3][1].delta = 2;
            scrollingBanner.randomEventBannerText = zzData.strings[2248];
            randomYearEventDialogText = zzData.strings[2249];
        } else if (events.pendingEventSlotIndex == 43) {
            yearEndStats.grid[4][0].delta = 10;
            scrollingBanner.randomEventBannerText = zzData.strings[2250];
            randomYearEventDialogText = zzData.strings[2251];
        } else if (events.pendingEventSlotIndex == 45) {
            boolean randomMediaSpreadSecondaryStats = false;
            int latestReleaseStrongestStatIndex = 0;
            int latestReleaseWeakestStatIndex = 0;
            int latestReleaseGameSlot = gameCatalog.gameSlotAtReleaseWeekSortRank(0, gameCatalog.gamesReleasedCount);
            int topSellerGameSlot = gameCatalog.gameSlotAtCumulativeSalesSortRank(0, gameCatalog.gamesReleasedCount);
            Game latestReleaseGame = gameCatalog.games[latestReleaseGameSlot];
            byte randomMediaCompatTier = catalog.themeConsoleCompatGrid[catalog.themeInternalIndexById[latestReleaseGame.themeId]][catalog.consoleInternalIndexById[latestReleaseGame.consoleId]].compatRating;
            for (int devStatCompareIndex = 0; devStatCompareIndex < 4; devStatCompareIndex++) {
                if (latestReleaseGame.devPoints[latestReleaseStrongestStatIndex] <= latestReleaseGame.devPoints[devStatCompareIndex]) {
                    latestReleaseStrongestStatIndex = devStatCompareIndex;
                }
                if (latestReleaseGame.devPoints[latestReleaseWeakestStatIndex] >= latestReleaseGame.devPoints[devStatCompareIndex]) {
                    latestReleaseWeakestStatIndex = devStatCompareIndex;
                }
            }
            scrollingBanner.randomEventBannerText = "";
            int randomMediaKindRoll = randomInt(100);
            if (randomMediaKindRoll < 25) {
                scrollingBanner.randomEventBannerText = zzData.strings[1492];
                randomMediaEventKind = 0;
            } else if (randomMediaKindRoll < 50) {
                scrollingBanner.randomEventBannerText = zzData.strings[1492];
                randomMediaEventKind = 1;
            } else if (randomMediaKindRoll < 70) {
                scrollingBanner.randomEventBannerText = zzData.strings[1494];
                randomMediaEventKind = 2;
            } else if (randomMediaKindRoll < 90) {
                scrollingBanner.randomEventBannerText = zzData.strings[1495];
                randomMediaEventKind = 3;
            } else {
                scrollingBanner.randomEventBannerText = zzData.strings[1496];
                randomMediaEventKind = 4;
            }
            if (randomInt(2) == 0) {
                gameExpoIntroMessageText = randomMediaEventKind <= 2 ? randomInt(2) == 0 ? IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1490], economy.activeCompanyName) : IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1488], economy.activeCompanyName) : IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1486], economy.activeCompanyName);
                randomMediaIntroVariant = 0;
            } else {
                gameExpoIntroMessageText = randomInt(2) == 0 ? IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1484], economy.activeCompanyName) : IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1482], economy.activeCompanyName);
                randomMediaIntroVariant = 1;
            }
            int randomMediaToneRoll = randomInt(100);
            String randomMediaIntroWithTitleText = randomMediaToneRoll < 43 ? gameExpoIntroMessageText + IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1468], latestReleaseGame.gameTitle) : randomMediaToneRoll < 86 ? gameExpoIntroMessageText + IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1466], latestReleaseGame.gameTitle) : gameExpoIntroMessageText + IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1464], latestReleaseGame.gameTitle);
            if ((randomMediaCompatTier != 3 || randomInt(100) >= 25) && (randomMediaCompatTier != 4 || randomInt(100) >= 40)) {
                if (randomInt(100) >= 25 || randomMediaCompatTier == 2 || latestReleaseGameSlot == topSellerGameSlot) {
                    String randomMediaThemeConsoleParagraph = randomMediaCompatTier == 5 ? randomMediaIntroWithTitleText + IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1868], catalog.themeDefinitions[latestReleaseGame.themeId].name + "\t" + catalog.consoleDefinitions[latestReleaseGame.consoleId].displayName) : randomMediaIntroWithTitleText + IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1866], catalog.themeDefinitions[latestReleaseGame.themeId].name + "\t" + catalog.consoleDefinitions[latestReleaseGame.consoleId].displayName);
                    if (randomInt(3) == 0) {
                        String randomMediaStrongStatParagraph = randomMediaThemeConsoleParagraph + IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1865], trainingPoints.reviewStatCategoryNames[latestReleaseStrongestStatIndex]);
                        randomMediaReviewScoreDelta = 15;
                        randomMediaReviewMessageText = randomMediaStrongStatParagraph;
                        randomEventStatCapThreshold = 999;
                    } else {
                        randomMediaReviewScoreDelta = 10;
                        randomMediaReviewMessageText = randomMediaThemeConsoleParagraph;
                        randomEventStatCapThreshold = 500;
                    }
                    if (randomInt(3) <= 1) {
                        randomYearEventDialogText = randomMediaReviewMessageText + zzData.strings[1864];
                        randomMediaSpreadSecondaryStats = true;
                    } else {
                        randomYearEventDialogText = randomMediaReviewMessageText + zzData.strings[1863];
                    }
                } else {
                    String randomMediaCompatWeakStatParagraph = randomMediaIntroWithTitleText + IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1872], catalog.consoleDefinitions[latestReleaseGame.consoleId].displayName);
                    if (randomInt(3) == 0) {
                        randomMediaConsoleReviewSuffix = randomMediaCompatWeakStatParagraph + zzData.strings[1871];
                        randomMediaCompatBonusFlag = true;
                    } else {
                        randomMediaConsoleReviewSuffix = randomMediaCompatWeakStatParagraph;
                        randomMediaCompatBonusFlag = false;
                    }
                    randomYearEventDialogText = (randomMediaConsoleReviewSuffix + IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1870], trainingPoints.reviewStatCategoryNames[latestReleaseWeakestStatIndex])) + IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1869], gameCatalog.games[topSellerGameSlot].gameTitle);
                    randomMediaSpreadSecondaryStats = randomMediaCompatBonusFlag;
                    randomMediaReviewScoreDelta = -10;
                    randomEventStatCapThreshold = 600;
                }
            } else if (randomInt(100) >= 20 || latestReleaseGameSlot == topSellerGameSlot) {
                String randomMediaThemeMismatchParagraph = randomMediaIntroWithTitleText + IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1879], catalog.themeDefinitions[latestReleaseGame.themeId].name + "\t" + catalog.consoleDefinitions[latestReleaseGame.consoleId].displayName);
                if (randomMediaCompatTier != 4 || randomInt(100) > 30) {
                    if (latestReleaseGame.devPoints[0] >= 50) {
                        String randomMediaLowFunNegativeText = randomMediaThemeMismatchParagraph + zzData.strings[1874];
                        randomMediaReviewScoreDelta = -8;
                        randomYearEventDialogText = randomMediaLowFunNegativeText;
                        randomEventStatCapThreshold = 600;
                    } else {
                        String randomMediaLowFunNeutralText = randomMediaThemeMismatchParagraph + zzData.strings[1873];
                        randomMediaSpreadSecondaryStats = true;
                        randomMediaReviewScoreDelta = randomInt(2) == 0 ? -3 : 0;
                        randomYearEventDialogText = randomMediaLowFunNeutralText;
                        randomEventStatCapThreshold = 600;
                    }
                } else if (randomInt(100) <= 20) {
                    String randomMediaBadCompatHardText = randomMediaThemeMismatchParagraph + zzData.strings[1876];
                    randomMediaReviewScoreDelta = -15;
                    randomYearEventDialogText = randomMediaBadCompatHardText;
                    randomEventStatCapThreshold = 600;
                } else {
                    String randomMediaBadCompatSoftText = randomMediaThemeMismatchParagraph + zzData.strings[1875];
                    randomMediaSpreadSecondaryStats = true;
                    randomMediaReviewScoreDelta = -15;
                    randomYearEventDialogText = randomMediaBadCompatSoftText;
                    randomEventStatCapThreshold = 600;
                }
            } else {
                randomMediaSpreadSecondaryStats = true;
                randomMediaReviewScoreDelta = 15;
                randomYearEventDialogText = (randomMediaIntroWithTitleText + IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1878], catalog.themeDefinitions[latestReleaseGame.themeId].name + "\t" + catalog.consoleDefinitions[latestReleaseGame.consoleId].displayName)) + zzData.strings[1877];
                randomEventStatCapThreshold = 600;
            }
            yearEndStats.grid[randomMediaEventKind][randomMediaIntroVariant].delta = randomMediaReviewScoreDelta;
            if (randomMediaSpreadSecondaryStats) {
                yearEndStats.grid[randomMediaEventKind][(randomMediaIntroVariant + 1) % 2].delta = (randomMediaReviewScoreDelta * 50) / 100;
                yearEndStats.grid[((randomMediaEventKind + 5) - 1) % 5][(randomMediaIntroVariant + 1) % 2].delta = (randomMediaReviewScoreDelta * 30) / 100;
                yearEndStats.grid[((randomMediaEventKind + 5) + 1) % 5][(randomMediaIntroVariant + 1) % 2].delta = (randomMediaReviewScoreDelta * 25) / 100;
                yearEndStats.grid[((randomMediaEventKind + 5) - 1) % 5][randomMediaIntroVariant].delta = (randomMediaReviewScoreDelta * 60) / 100;
                yearEndStats.grid[((randomMediaEventKind + 5) + 1) % 5][randomMediaIntroVariant].delta = (randomMediaReviewScoreDelta * 40) / 100;
            }
        } else if (events.pendingEventSlotIndex == 46) {
            for (int yearStatDecayGridIndex = 0; yearStatDecayGridIndex < 10; yearStatDecayGridIndex++) {
                int yearStatDecayHalfYearIndex = yearStatDecayGridIndex / 5;
                yearEndStats.grid[yearStatDecayGridIndex % 5][yearStatDecayHalfYearIndex].delta = yearEndStats.grid[yearStatDecayGridIndex % 5][yearStatDecayHalfYearIndex].delta - ((yearEndStats.grid[yearStatDecayGridIndex % 5][yearStatDecayGridIndex / 5].points * 30) / 100);
            }
            scrollingBanner.randomEventBannerText = zzData.strings[1912];
            randomYearEventDialogText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[1913], economy.activeCompanyName);
        } else if (events.pendingEventSlotIndex == 60) {
            yearEndStats.grid[1][0].delta = 6;
            yearEndStats.grid[2][0].delta = 10;
            yearEndStats.grid[2][1].delta = 8;
            yearEndStats.grid[3][0].delta = 8;
            scrollingBanner.randomEventBannerText = zzData.strings[2255];
            randomYearEventDialogText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2256], economy.activeCompanyName);
        } else if (events.pendingEventSlotIndex == 61) {
            yearEndStats.grid[2][1].delta = 3;
            yearEndStats.grid[3][1].delta = 10;
            scrollingBanner.randomEventBannerText = zzData.strings[2259];
            randomYearEventDialogText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2260], economy.activeCompanyName);
        }
        showAnnouncement(randomYearEventDialogText, 13, 6);
        yearEndStats.displayMode = 0;
        if (events.pendingEventSlotIndex >= 40) {
            yearEndStats.displayMode = 1;
        }
        for (int yearEndStatAdjustGridIndex = 0; yearEndStatAdjustGridIndex < 10; yearEndStatAdjustGridIndex++) {
            if (yearEndStats.grid[yearEndStatAdjustGridIndex % 5][yearEndStatAdjustGridIndex / 5].delta != 0 && yearEndStats.grid[yearEndStatAdjustGridIndex % 5][yearEndStatAdjustGridIndex / 5].delta > 0) {
                int yearEndStatAdjustHalfYearIndex = yearEndStatAdjustGridIndex / 5;
                yearEndStats.grid[yearEndStatAdjustGridIndex % 5][yearEndStatAdjustHalfYearIndex].delta = yearEndStats.grid[yearEndStatAdjustGridIndex % 5][yearEndStatAdjustHalfYearIndex].delta + (randomInt(4) - 2);
                if (yearEndStats.grid[yearEndStatAdjustGridIndex % 5][yearEndStatAdjustGridIndex / 5].delta <= 0) {
                    yearEndStats.grid[yearEndStatAdjustGridIndex % 5][yearEndStatAdjustGridIndex / 5].delta = 1;
                }
                if (randomEventStatCapThreshold > 0 && randomEventStatCapThreshold < yearEndStats.grid[yearEndStatAdjustGridIndex % 5][yearEndStatAdjustGridIndex / 5].points) {
                    yearEndStats.grid[yearEndStatAdjustGridIndex % 5][yearEndStatAdjustGridIndex / 5].delta = 0;
                }
            }
        }
        confirm.returnScreenId = ScreenNavigationState.SCREEN_JOB_FAIR_RECRUIT;
        screenNav.screenId = ScreenNavigationState.SCREEN_CONFIRM;
        if (events.pendingEventSlotIndex < 40) {
            confirm.dialogKind = 8;
        } else {
            confirm.dialogKind = 61;
        }
    }

    private void dispatchDeferredYearEndForecast() {
        int[] priorYearEndStatPair = {yearEndStats.grid[4][0].points, yearEndStats.grid[4][1].points};
        for (int yearEndStatShiftIndex = 0; yearEndStatShiftIndex < 5; yearEndStatShiftIndex++) {
            int yearEndStatDestRow = (6 - yearEndStatShiftIndex) - 1;
            int yearEndStatSourceRow = (6 - yearEndStatShiftIndex) - 2;
            yearEndStats.grid[yearEndStatDestRow][0].points = yearEndStats.grid[yearEndStatSourceRow][0].points;
            yearEndStats.grid[yearEndStatDestRow][1].points = yearEndStats.grid[yearEndStatSourceRow][1].points;
        }
        int yearEndForecastBlendPercent = 40;
        int yearEndForecastRoll = randomInt(100);
        if (yearEndForecastRoll <= 5) {
            yearEndForecastBlendPercent = 65;
        } else if (yearEndForecastRoll <= 15) {
            yearEndForecastBlendPercent = 50;
        }
        yearEndStats.grid[0][0].points = (((priorYearEndStatPair[0] + yearEndStats.grid[1][0].points) / 2) * yearEndForecastBlendPercent) / 100;
        yearEndStats.grid[0][1].points = ((yearEndForecastBlendPercent - 5) * ((priorYearEndStatPair[1] + yearEndStats.grid[1][1].points) / 2)) / 100;
        int yearEndForecastCombinedPoints = yearEndStats.grid[0][1].points + yearEndStats.grid[0][0].points;
        String yearEndForecastIntroText = zzData.strings[1337];
        if (tutorialMilestones.yearEndForecastHint == 0) {
            tutorialMilestones.yearEndForecastHint = 1;
            yearEndForecastIntroText = yearEndForecastIntroText + zzData.strings[1336];
        }
        String yearEndForecastDialogText = yearEndForecastIntroText + zzData.strings[1470];
        showMessageDialog(yearEndForecastCombinedPoints < 50 ? yearEndForecastDialogText + zzData.strings[1471] : yearEndForecastCombinedPoints < 200 ? yearEndForecastDialogText + zzData.strings[1472] : yearEndForecastCombinedPoints < 350 ? yearEndForecastDialogText + zzData.strings[1473] : yearEndForecastCombinedPoints < 500 ? yearEndForecastDialogText + zzData.strings[1474] : yearEndForecastDialogText + zzData.strings[1475], 0);
        message.pendingMessageActionId = 26;
    }

    private void dispatchDeferredThemeConsoleSalesMilestone() {
        String salesMilestoneAnnouncementText;
        releaseCutscene.releaseCutscenePhase = 0;
        message.clearPortraitPicker();
        releaseCutscene.releaseCutsceneReviewTier = 0;
        playAudioTrack(1, 1);
        if (events.pendingEventSlotIndex == 0) {
            int salesMilestoneThemeInternalIndex = events.deferredGameEventArg;
            ThemeDefinition salesMilestoneTheme = catalog.themeDefinitions[salesMilestoneThemeInternalIndex];
            int salesMilestoneThemeSalesTenths = salesMilestoneTheme.salesPoints / 10;
            salesMilestoneAnnouncementText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2121], salesMilestoneTheme.name + "\t" + salesMilestoneThemeSalesTenths);
            if (monthlyBudget.tryAddWeeksBonusOnThemeSalesMilestone(salesMilestoneThemeSalesTenths)) {
                salesMilestoneAnnouncementText = salesMilestoneAnnouncementText + zzData.strings[2120];
            }
        } else {
            int salesMilestoneConsoleInternalIndex = events.deferredGameEventArg;
            ConsoleDefinition salesMilestoneConsole = catalog.consoleDefinitions[salesMilestoneConsoleInternalIndex];
            int salesMilestoneConsoleSalesTenths = salesMilestoneConsole.salesPoints / 10;
            salesMilestoneAnnouncementText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2118], salesMilestoneConsole.displayName + "\t" + salesMilestoneConsoleSalesTenths);
        }
        showAnnouncement(salesMilestoneAnnouncementText, 14, 3);
        releaseCutscene.releaseCutsceneOfficeBgIndex = 0;
        loadOfficeBackgroundTexture(4, releaseCutscene.releaseCutsceneOfficeBgIndex);
        releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
    }

    private void dispatchDeferredSequelFanMatch() {
        playAudioTrack(1, 2);
        String marketSlumpAnnouncementText = "";
        if (events.pendingEventSlotIndex <= 3) {
            releaseCutscene.releaseCutsceneOfficeBgIndex = 1;
            playAudioTrack(1, 2);
            marketSlumpAnnouncementText = zzData.strings[1420] + zzData.strings[(events.pendingEventSlotIndex + 1421) - 1];
            if (events.pendingEventSlotIndex == 1) {
                for (int marketSlumpGridIndex = 0; marketSlumpGridIndex < 10; marketSlumpGridIndex++) {
                    YearStatCell marketSlumpStatCell = yearEndStats.grid[marketSlumpGridIndex % 5][marketSlumpGridIndex / 5];
                    marketSlumpStatCell.delta = -((marketSlumpStatCell.points * 10) / 100);
                }
            } else if (events.pendingEventSlotIndex == 2) {
                for (int marketSlumpGridIndex = 0; marketSlumpGridIndex < 10; marketSlumpGridIndex++) {
                    YearStatCell marketSlumpStatCell = yearEndStats.grid[marketSlumpGridIndex % 5][marketSlumpGridIndex / 5];
                    marketSlumpStatCell.delta = -((marketSlumpStatCell.points * 5) / 100);
                }
            } else if (events.pendingEventSlotIndex == 3) {
                for (int marketSlumpGridIndex = 0; marketSlumpGridIndex < 10; marketSlumpGridIndex++) {
                    YearStatCell marketSlumpStatCell = yearEndStats.grid[marketSlumpGridIndex % 5][marketSlumpGridIndex / 5];
                    marketSlumpStatCell.delta = -((marketSlumpStatCell.points * 5) / 100);
                }
            }
        } else if (events.pendingEventSlotIndex == 4) {
            releaseCutscene.releaseCutsceneOfficeBgIndex = 1;
            playAudioTrack(1, 2);
            marketSlumpAnnouncementText = zzData.strings[2117];
            for (int marketSlumpGridIndex = 0; marketSlumpGridIndex < 10; marketSlumpGridIndex++) {
                YearStatCell marketSlumpStatCell = yearEndStats.grid[marketSlumpGridIndex % 5][marketSlumpGridIndex / 5];
                marketSlumpStatCell.delta = -((marketSlumpStatCell.points * 6) / 100);
            }
        }
        showAnnouncement(marketSlumpAnnouncementText, 14, 3);
        message.messagePortraitCompactLayout = 1;
        loadOfficeBackgroundTexture(4, releaseCutscene.releaseCutsceneOfficeBgIndex);
        releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
    }

    private void dispatchDeferredHighStatPerkUnlock() {
        perks.playerPerkFlags.focusStat = events.pendingEventSlotIndex;
        playAudioTrack(1, 0);
        showAnnouncement(IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2110], trainingPoints.reviewStatCategoryNames[events.pendingEventSlotIndex]), 14, 3);
        releaseCutscene.releaseCutsceneOfficeBgIndex = 2;
        releaseCutscene.releaseCutsceneReviewTier = 1;
        loadOfficeBackgroundTexture(4, releaseCutscene.releaseCutsceneOfficeBgIndex);
        releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
    }

    private void dispatchDeferredProjectSalesEnd() {
        String projectSalesEndMessageText = IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2115], devProject.slots[events.pendingEventSlotIndex].title);
        if (tutorialMilestones.projectSalesEndHint == 0) {
            tutorialMilestones.projectSalesEndHint = 1;
            projectSalesEndMessageText = projectSalesEndMessageText + zzData.strings[1387];
        }
        showMessageDialog(projectSalesEndMessageText, 0);
    }

    private void dispatchDeferredDevPerkBonusMoney() {
        message.pendingMessageActionId = 0;
        String devPerkBonusDialogText = zzData.strings[1385];
        message.messageMoneyRewardMan = 1500;
        message.messageMoneyReasonCode = 6;
        showMessageDialog(devPerkBonusDialogText, 0);
    }

    private void applyYearEndStatBoostRandomDeltas() {
        for (int perkStatBoostGridIndex = 0; perkStatBoostGridIndex < 10; perkStatBoostGridIndex++) {
            yearEndStats.grid[perkStatBoostGridIndex % 5][perkStatBoostGridIndex / 5].delta = randomInt(5);
        }
        yearEndStats.grid[0][0].delta = yearEndStats.grid[0][0].delta + randomInt(5) + 1;
        yearEndStats.grid[1][0].delta = yearEndStats.grid[1][0].delta + randomInt(5) + 1;
    }

    private void openYearEndStatBoostOverlay() {
        cutsceneOverlay.animTick = 0;
        cutsceneOverlay.ready = 0;
        menuNav.pageIndex = 0;
        cutsceneOverlay.returnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        screenNav.screenId = ScreenNavigationState.SCREEN_YEAR_STATS;
    }

    private void dispatchDeferredYearEndStatBoost() {
        message.pendingMessageActionId = 0;
        applyYearEndStatBoostRandomDeltas();
        showMessageDialog(zzData.strings[2114], 0);
        message.pendingMessageActionId = MessageActionId.YEAR_STATS_OVERLAY.id;
    }

    private void dispatchDeferredHallOfFameYearEnd() {
        hallOfFame.refreshEntryCount();
        int[] hallOfFameSalesSortOrder = new int[10];
        for (int hallOfFameSortInitIndex = 0; hallOfFameSortInitIndex < hallOfFame.entryCount; hallOfFameSortInitIndex++) {
            hallOfFameSalesSortOrder[hallOfFameSortInitIndex] = hallOfFameSortInitIndex;
        }
        for (int hallOfFameSortOuterIndex = 0; hallOfFameSortOuterIndex < hallOfFame.entryCount; hallOfFameSortOuterIndex++) {
            for (int hallOfFameSortInnerIndex = hallOfFameSortOuterIndex; hallOfFameSortInnerIndex > 0 && hallOfFame.rankEntries[hallOfFameSalesSortOrder[hallOfFameSortInnerIndex]].salesUnits > hallOfFame.rankEntries[hallOfFameSalesSortOrder[hallOfFameSortInnerIndex - 1]].salesUnits; hallOfFameSortInnerIndex--) {
                int hallOfFameSortSwapTemp = hallOfFameSalesSortOrder[hallOfFameSortInnerIndex - 1];
                hallOfFameSalesSortOrder[hallOfFameSortInnerIndex - 1] = hallOfFameSalesSortOrder[hallOfFameSortInnerIndex];
                hallOfFameSalesSortOrder[hallOfFameSortInnerIndex] = hallOfFameSortSwapTemp;
            }
        }
        monthlyBudget.syncPeakFromWeeksTotal();
        for (int peakThemeScanIndex = 0; peakThemeScanIndex < 24; peakThemeScanIndex++) {
            int peakThemeSalesPoint = catalog.peakThemeSalesPoints[peakThemeScanIndex];
            ThemeDefinition peakThemeDefinition = catalog.themeDefinitions[peakThemeScanIndex];
            if (peakThemeSalesPoint < peakThemeDefinition.salesPoints) {
                catalog.peakThemeSalesPoints[peakThemeScanIndex] = peakThemeDefinition.salesPoints;
            }
        }
        for (int peakConsoleScanIndex = 0; peakConsoleScanIndex < 96; peakConsoleScanIndex++) {
            if (catalog.peakConsoleSalesPoints[peakConsoleScanIndex] < catalog.consoleDefinitions[peakConsoleScanIndex].salesPoints) {
                catalog.peakConsoleSalesPoints[peakConsoleScanIndex] = catalog.consoleDefinitions[peakConsoleScanIndex].salesPoints;
            }
        }
        updateHallOfFameRecords();
        commitCompanySavePhase(0);
        showMessageDialog(IkarStringUtil.formatIndexedPlaceholders(zzData.strings[2294], clock.companyFoundingYear + "\t" + economy.activeCompanyName + "\t" + gameCatalog.gamesReleasedCount + "\t" + formatNumberWithCommas(sales.totalRevenueMan) + "\t" + hallOfFame.rankEntries[hallOfFameSalesSortOrder[0]].title + "\t" + formatNumberWithCommas(hallOfFame.rankEntries[hallOfFameSalesSortOrder[0]].salesUnits)), 56);
    }

    private void dispatchDeferredConsoleDevCutscene() {
        String consoleDevCutsceneText = "";
        if (events.pendingEventSlotIndex == 7) {
            releaseCutscene.releaseCutsceneOfficeBgIndex = 1;
            if (events.deferredGameEventArg == 1) {
                consoleDevCutsceneText = zzData.strings[2094];
            } else if (events.deferredGameEventArg == 2) {
                consoleDevCutsceneText = zzData.strings[2095];
            }
        } else if (events.pendingEventSlotIndex == 8) {
            releaseCutscene.releaseCutsceneOfficeBgIndex = 0;
            if (events.deferredGameEventArg == 1) {
                consoleDevCutsceneText = zzData.strings[2104];
            } else if (events.deferredGameEventArg == 2) {
                consoleDevCutsceneText = zzData.strings[2105];
            } else if (events.deferredGameEventArg == 3) {
                consoleDevCutsceneText = zzData.strings[2106];
            }
        }
        showAnnouncement(consoleDevCutsceneText, 14, 3);
        if (releaseCutscene.releaseCutsceneOfficeBgIndex == 0) {
            playAudioTrack(1, 1);
        } else if (releaseCutscene.releaseCutsceneOfficeBgIndex == 1) {
            playAudioTrack(1, 2);
        }
        loadOfficeBackgroundTexture(4, releaseCutscene.releaseCutsceneOfficeBgIndex);
        releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
    }

    private void dispatchDeferredOfficeEvent(GameEventQueueEntry queueEntry, int eventQueueSlotIndex) {
        switch (DeferredGameEventKind.fromId(queueEntry.eventType)) {
            case DEV_COMPLETE:
                DeferredEventDevCompleteHandler.handle(this, eventQueueSlotIndex);
                break;
            case RELEASE_OR_GOTY:
                dispatchDeferredReleaseOrGoty();
                break;
            case JOB_FAIR_RECRUIT:
                dispatchDeferredJobFairRecruit();
                break;
            case ENGINE_CONTRACT_DONE:
                dispatchDeferredEngineContractDone();
                break;
            case BOOTH_MID_FLOOR_TRAINING:
                dispatchDeferredBoothMidFloorTraining();
                break;
            case ITEM_SHOP_INTRO:
                dispatchDeferredItemShopIntro();
                break;
            case GAME_EXPO_BOOTH_INTRO:
                dispatchDeferredGameExpoBoothIntro();
                break;
            case RELEASE_FAN_PARADE:
                dispatchDeferredReleaseFanParade();
                break;
            case GAME_EXPO_DIALOG:
                dispatchDeferredGameExpoDialog();
                break;
            case SALES_CHART_MILESTONE:
                dispatchDeferredSalesChartMilestone();
                break;
            case SALES_AWARD_BANNER:
                dispatchDeferredSalesAwardBanner();
                break;
            case THEME_AWARD_BANNER:
                dispatchDeferredThemeAwardBanner();
                break;
            case RANDOM_MILESTONE_DIALOG:
                dispatchDeferredRandomMilestoneDialog();
                break;
            case YEAR_END_AWARD_CEREMONY:
                dispatchDeferredYearEndAwardCeremony();
                break;
            case CONSOLE_DEV_ANNOUNCE:
                dispatchDeferredConsoleDevAnnounce();
                break;
            case GAME_SALES_MILESTONE:
                dispatchDeferredGameSalesMilestone();
                break;
            case BUG_RECALL:
                dispatchDeferredBugRecall();
                break;
            case MEDIA_PRAISE:
                dispatchDeferredMediaPraise();
                break;
            case STAFF_SALARY_REWARD:
                dispatchDeferredStaffSalaryReward();
                break;
            case RANDOM_YEAR_EVENT:
                dispatchDeferredRandomYearEvent();
                break;
            case YEAR_END_FORECAST:
                dispatchDeferredYearEndForecast();
                break;
            case THEME_CONSOLE_SALES_MILESTONE:
                dispatchDeferredThemeConsoleSalesMilestone();
                break;
            case SEQUEL_FAN_MATCH:
                dispatchDeferredSequelFanMatch();
                break;
            case HIGH_STAT_PERK_UNLOCK:
                dispatchDeferredHighStatPerkUnlock();
                break;
            case PROJECT_SALES_END:
                dispatchDeferredProjectSalesEnd();
                break;
            case DEV_PERK_BONUS_MONEY:
                dispatchDeferredDevPerkBonusMoney();
                break;
            case YEAR_END_STAT_BOOST:
                dispatchDeferredYearEndStatBoost();
                break;
            case HALL_OF_FAME_YEAR_END:
                dispatchDeferredHallOfFameYearEnd();
                break;
            case CONSOLE_DEV_CUTSCENE:
                dispatchDeferredConsoleDevCutscene();
                break;
            default:
                break;
        }
    }

    private void tickTrainingPointsScreen() {
        trainingPoints.tickScreen(this);
    }

    public final String toString() {
        return "GameForm:" + this.gameFormInstanceId + "," + viewport.renderPassState + "," + viewport.renderSubPassIndex;
    }
}
