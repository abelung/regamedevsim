package game;

import ikar.android.util.IkarStringUtil;
import ikar.android.util.RdgsLog;

/** Release / GOTY cutscene and fan-parade state ({@link GameSimulation#SCREEN_RELEASE_CUTSCENE}). */
public final class ReleaseCutsceneState {

    public int releaseCutscenePlatformIndex;
    public int releaseCutsceneDialogPhase;
    public int releaseCutsceneQuoteIndex;
    public int releaseCutsceneTitleFadeTick;
    public int magazineQuoteCount;
    public int savedMagazineQuoteCount;
    public int releaseParadeTick;
    public int releaseParadeDurationTicks;
    public int releaseParadeFanCount;
    public int releaseCutsceneDialogStep;
    public int releaseIntroCountdownTick;
    public int releaseCutsceneTitleVisibleFlag;
    public String releaseCutsceneDialogText;
    public int releaseCutscenePhase;
    public int releaseCutsceneReviewTier;
    public int releaseCutsceneDropVelocity;
    public int releaseCutsceneDropOffset;
    public int releaseCutsceneReturnScreenId;
    public int savedReleaseCutsceneBgIndex;
    public int pendingCutsceneMoneyMan;
    public int pendingCutsceneMoneyReason;
    public int releaseParadeIntroFlag;
    public int releaseCutsceneOfficeBgIndex;
    public final MagazineQuote[] magazineQuotes = new MagazineQuote[64];
    public final ParadeEntity[] paradeEntities = new ParadeEntity[32];
    public final int[] releasedGameIndexByPlatformSlot = new int[5];
    public final int[] paradeStaffSlotActive = new int[4];
    public final int[] releaseCutsceneStaffBouncePhase = new int[4];

    public static final StaffPortraitBounceCurve STAFF_PORTRAIT_BOUNCE = StaffPortraitBounceCurve.RELEASE_PANEL;

    public static final int LEGENDARY_PARADE_TIER = 12;

    public static final int LEGENDARY_PARADE_DRAW_COUNT = 11;

    

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_FIRST = 1;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_BOOTH_PROJECT_TITLE = 2;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_BOOTH_TITLE_HIDE = 3;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_BOOTH_LINE = 4;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_BOOTH_SALES = 5;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_BOOTH_FINISH = 6;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_PLATFORM0_QUOTE = 2;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_PLATFORM0_TITLE = 3;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_PLATFORM1_INTRO = 4;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_PLATFORM1_TITLE = 5;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_PLATFORM3_INTRO = 6;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_PLATFORM3_TITLE = 7;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_PRE_PC_BRIDGE = 8;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_PC_PLATFORM_INTRO = 9;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_PC_PLATFORM_TITLE = 10;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_POST_PC_BRIDGE = 11;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_ONLINE_STORE_INTRO = 12;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_ONLINE_STORE_QUOTE = 13;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_ONLINE_STORE_TITLE_PRELUDE = 14;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_ONLINE_STORE_TITLE = 15;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_POST_ONLINE_STORE_BRIDGE = 16;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_CLOSING_LINE_1 = 17;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_CLOSING_LINE_2 = 18;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_CLOSING_LINE_3 = 19;

    public static final int RELEASE_CUTSCENE_DIALOG_STEP_FINISH = 20;

    public static final int RELEASE_CUTSCENE_DIALOG_PHASE_IDLE = 0;

    public static final int RELEASE_CUTSCENE_DIALOG_PHASE_PLATFORM_NAME = 1;

    public static final int RELEASE_CUTSCENE_DIALOG_PHASE_MAGAZINE_QUOTE = 2;

    public static final int RELEASE_CUTSCENE_DIALOG_PHASE_TITLE_FADE = 3;

    public static final int RELEASE_CUTSCENE_PLATFORM_SLOT_COUNT = 5;

    public static final int RELEASE_CUTSCENE_PLATFORM_SLOT_BEST_GRAPHICS = 0;

    public static final int RELEASE_CUTSCENE_PLATFORM_SLOT_INNOVATION = 1;

    public static final int RELEASE_CUTSCENE_PLATFORM_SLOT_WORST_GAME = 2;

    public static final int RELEASE_CUTSCENE_PLATFORM_SLOT_PRE_GRAND_PRIZE = 3;

    public static final int RELEASE_CUTSCENE_PLATFORM_SLOT_GRAND_PRIZE = 4;

    private static SpecialStaffSlot[] releaseParadeFixedStaffTable() {
        SpecialStaffSlot[] fixedStaffByFanIndex = new SpecialStaffSlot[32];
        fixedStaffByFanIndex[9] = SpecialStaffSlot.HOF_SALES_10M;
        fixedStaffByFanIndex[10] = SpecialStaffSlot.HOF_SALES_20M;
        return fixedStaffByFanIndex;
    }

    private static final SpecialStaffSlot[] RELEASE_PARADE_FIXED_STAFF_BY_FAN_INDEX =
            releaseParadeFixedStaffTable();

    public ReleaseCutsceneState() {
        for (int magazineQuoteIndex = 0; magazineQuoteIndex < magazineQuotes.length; magazineQuoteIndex++) {
            magazineQuotes[magazineQuoteIndex] = new MagazineQuote();
        }
        for (int paradeEntityIndex = 0; paradeEntityIndex < paradeEntities.length; paradeEntityIndex++) {
            paradeEntities[paradeEntityIndex] = new ParadeEntity();
        }
    }

    public int staffBounceOffsetY(int phase) {
        return STAFF_PORTRAIT_BOUNCE.offsetAtPhase(phase);
    }

    public void appendMagazineQuote(String primaryLine, String secondaryLine) {
        magazineQuotes[magazineQuoteCount].primaryLine = primaryLine;
        magazineQuotes[magazineQuoteCount].secondaryLine = secondaryLine;
        magazineQuoteCount++;
    }

    void dispatchReleaseOrGoty(GameSimulation sim) {
        String gameExpoAwardMessageText;
        GameSimulation.cutsceneOverlay.animTick = 0;
        releaseCutsceneDialogStep = 0;
        releaseIntroCountdownTick = 0;
        releaseCutsceneTitleVisibleFlag = 0;
        releaseCutsceneDialogPhase = RELEASE_CUTSCENE_DIALOG_PHASE_IDLE;
        releaseCutsceneTitleFadeTick = 0;
        releaseCutsceneDialogText = GameSimulation.zzData.strings[91];
        if (GameSimulation.events.deferredGameEventArg == 0) {
            GameSimulation.booth.consoleTierIndex = 0;
            GameSimulation.devProject.activeSlot = GameSimulation.events.pendingEventSlotIndex;
            DevProjectSlot releasedSlot = GameSimulation.devProject.slots[GameSimulation.devProject.activeSlot];
            releasedSlot.slotState = 2;
            releasedSlot.startWeek = GameSimulation.clock.weekIndex;
            RdgsLog.event("platform", "released weekIndex=" + GameSimulation.clock.weekIndex
                    + " slot=" + GameSimulation.devProject.activeSlot
                    + " company=" + sim.resolveCompanyDisplayName(releasedSlot.leadStaffRosterId)
                    + " title=\"" + releasedSlot.title + "\""
                    + " genreId=" + releasedSlot.genreId);
            GameSimulation.marketList.enqueueCompetitorReleaseBanner(GameSimulation.devProject.activeSlot);
            sim.showMessageDialog(IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2140], sim.resolveCompanyDisplayName(releasedSlot.leadStaffRosterId)), 0);
            GameSimulation.message.pendingMessageActionId = 6;
        } else if (GameSimulation.events.deferredGameEventArg == 1) {
            GameSimulation.booth.consoleTierIndex = 1;
            if (savedMagazineQuoteCount <= 0 && magazineQuoteCount > 0) {
                savedMagazineQuoteCount = magazineQuoteCount;
            }
            for (int platformSlotIndex = 0; platformSlotIndex < 5; platformSlotIndex++) {
                releasedGameIndexByPlatformSlot[platformSlotIndex] = savedMagazineQuoteCount > 0
                        ? -(GameSimulation.randomInt(savedMagazineQuoteCount) + 1)
                        : -1;
            }
            GameSimulation.menuNav.listItemCount = 0;
            for (int sameYearReleaseScanIndex = 0; sameYearReleaseScanIndex < GameSimulation.gameCatalog.games.length; sameYearReleaseScanIndex++) {
                if (GameSimulation.gameCatalog.games[sameYearReleaseScanIndex].releaseStatus > 0 && (GameSimulation.clock.weekIndex / 48) + 1 == (GameSimulation.gameCatalog.games[sameYearReleaseScanIndex].releaseWeek / 48) + 1) {
                    int sameYearReleaseWriteIndex = GameSimulation.menuNav.listItemCount;
                    GameSimulation.menuNav.listItemCount = sameYearReleaseWriteIndex + 1;
                    GameSimulation.menuNav.listItemIds[sameYearReleaseWriteIndex] = sameYearReleaseScanIndex;
                }
            }
            int[] gotyAlreadyAwardedFlags = new int[32];
            magazineQuoteCount = savedMagazineQuoteCount;
            for (int magazineQuoteMenuIndex = 0; magazineQuoteMenuIndex < GameSimulation.menuNav.listItemCount; magazineQuoteMenuIndex++) {
                appendMagazineQuote(GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[magazineQuoteMenuIndex]].gameTitle, GameSimulation.economy.activeCompanyName);
            }
            for (int gotyAwardTierIndex = 4; gotyAwardTierIndex >= 0; gotyAwardTierIndex--) {
                int gotyCandidateCount = 0;
                int[] gotyCandidateMenuIndices = new int[32];
                int[] gotyCandidateScoreByGameIndex = new int[32];
                for (int gotyCandidateMenuIndex = 0; gotyCandidateMenuIndex < GameSimulation.menuNav.listItemCount; gotyCandidateMenuIndex++) {
                    if (gotyAlreadyAwardedFlags[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]] == 0) {
                        byte gotyCandidateCompatTier = GameSimulation.catalog.themeConsoleCompatGrid[GameSimulation.catalog.themeInternalIndexById[GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].themeId]][GameSimulation.catalog.consoleInternalIndexById[GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].consoleId]].compatRating;
                        if (gotyAwardTierIndex == 4 && GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[0] >= 160 && GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[1] >= 160 && GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[2] >= 150 && GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[3] >= 150 && (gotyCandidateCompatTier == 1 || gotyCandidateCompatTier == 2 || gotyCandidateCompatTier == 5)) {
                            gotyCandidateScoreByGameIndex[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]] = GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[0] + GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[1];
                            gotyCandidateMenuIndices[gotyCandidateCount] = gotyCandidateMenuIndex;
                            gotyCandidateCount++;
                        }
                        if (gotyAwardTierIndex == 3 && GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[0] >= 100 && (GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[1] >= 90 || GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[2] >= 90 || GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[3] >= 90)) {
                            gotyCandidateScoreByGameIndex[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]] = GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[0] + GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[1];
                            gotyCandidateMenuIndices[gotyCandidateCount] = gotyCandidateMenuIndex;
                            gotyCandidateCount++;
                        }
                        if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.GOTY_AWARD_COUNTER.index] > 0 && gotyAwardTierIndex == 2 && ((gotyCandidateCompatTier == 3 && (GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[0] <= 25 || GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[1] <= 25)) || (gotyCandidateCompatTier == 4 && (GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[0] <= 40 || GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[1] <= 40 || GameSimulation.randomInt(10) == 0)))) {
                            gotyCandidateScoreByGameIndex[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]] = -(GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[0] + GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[1]);
                            gotyCandidateMenuIndices[gotyCandidateCount] = gotyCandidateMenuIndex;
                            gotyCandidateCount++;
                        }
                        if (gotyAwardTierIndex == 1 && GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[1] >= 30 && GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[3] >= 50) {
                            gotyCandidateScoreByGameIndex[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]] = GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[1] + GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[3];
                            gotyCandidateMenuIndices[gotyCandidateCount] = gotyCandidateMenuIndex;
                            gotyCandidateCount++;
                        }
                        if (gotyAwardTierIndex == 0 && GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[0] >= 30 && GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[2] >= 50) {
                            gotyCandidateScoreByGameIndex[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]] = GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[0] + GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndex]].devPoints[2];
                            gotyCandidateMenuIndices[gotyCandidateCount] = gotyCandidateMenuIndex;
                            gotyCandidateCount++;
                        }
                    }
                }
                if (gotyCandidateCount > 0) {
                    for (int gotySortRowIndex = 0; gotySortRowIndex < gotyCandidateCount; gotySortRowIndex++) {
                        for (int gotySortInnerIndex = gotySortRowIndex; gotySortInnerIndex > 0 && gotyCandidateScoreByGameIndex[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndices[gotySortInnerIndex]]] > gotyCandidateScoreByGameIndex[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndices[gotySortInnerIndex - 1]]]; gotySortInnerIndex--) {
                            int gotySortSwapTemp = gotyCandidateMenuIndices[gotySortInnerIndex - 1];
                            gotyCandidateMenuIndices[gotySortInnerIndex - 1] = gotyCandidateMenuIndices[gotySortInnerIndex];
                            gotyCandidateMenuIndices[gotySortInnerIndex] = gotySortSwapTemp;
                        }
                    }
                    gotyAlreadyAwardedFlags[GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndices[0]]] = 1;
                    releasedGameIndexByPlatformSlot[gotyAwardTierIndex] = GameSimulation.menuNav.listItemIds[gotyCandidateMenuIndices[0]];
                }
            }
            int platformHistoryWriteIndex = 0;
            while (true) {
                int platformHistorySlotIndex = platformHistoryWriteIndex;
                if (platformHistorySlotIndex >= 5) {
                    break;
                }
                if (releasedGameIndexByPlatformSlot[platformHistorySlotIndex] >= 0) {
                    GameSimulation.message.messageMoneyRewardMan += CompanyEconomyState.randomEventMoneyRewardMan[platformHistorySlotIndex];
                    GameSimulation.message.messageMoneyReasonCode = 0;
                    GameSimulation.catalog.platformReleaseHistory.prependRelease(
                            platformHistorySlotIndex,
                            GameSimulation.gameCatalog.games[releasedGameIndexByPlatformSlot[platformHistorySlotIndex]].gameTitle,
                            (GameSimulation.clock.weekIndex / 48) + 1);
                    GameSimulation.devContracts.ownedEngineLevelBySlot[platformHistorySlotIndex] = GameSimulation.devContracts.ownedEngineLevelBySlot[platformHistorySlotIndex] + 1;
                }
                platformHistoryWriteIndex = platformHistorySlotIndex + 1;
            }
            GameSimulation.perks.perkCounterFlags[PerkCounterSlot.GOTY_AWARD_COUNTER.index] = GameSimulation.perks.perkCounterFlags[PerkCounterSlot.GOTY_AWARD_COUNTER.index] + 1;
            String gameExpoHeaderText = GameSimulation.zzData.strings[1830];
            if (GameSimulation.menuNav.listItemCount == 0) {
                gameExpoAwardMessageText = gameExpoHeaderText + GameSimulation.zzData.strings[1831];
            } else {
                gameExpoAwardMessageText = gameExpoHeaderText + IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1832], GameSimulation.economy.activeCompanyName + "\t" + GameSimulation.menuNav.listItemCount);
                GameSimulation.message.pendingMessageActionId = 6;
            }
            sim.showMessageDialog(gameExpoAwardMessageText, 0);
        }
    }

    private static void applyParadePortrait(ParadeEntity paradeEntity, StaffMember staff) {
        paradeEntity.bodySpriteId = staff.bodySpriteId;
        paradeEntity.faceSpriteId = staff.faceSpriteId;
    }

    private static StaffMember randomReleaseParadeCameoStaff() {
        return GameSimulation.office.staffMembers[GameSimulation.office.specialStaffRosterIdBySlot[GameSimulation.randomInt(50) + 1]];
    }

    private static void initReleaseParadeFanPortrait(ParadeEntity paradeEntity, int paradeFanIndex) {
        paradeEntity.animTick = GameSimulation.randomInt(12);
        SpecialStaffSlot fixedStaffSlot = paradeFanIndex < RELEASE_PARADE_FIXED_STAFF_BY_FAN_INDEX.length
                ? RELEASE_PARADE_FIXED_STAFF_BY_FAN_INDEX[paradeFanIndex]
                : null;
        if (fixedStaffSlot != null) {
            applyParadePortrait(paradeEntity, GameSimulation.office.specialStaffMember(fixedStaffSlot));
        } else {
            applyParadePortrait(paradeEntity, randomReleaseParadeCameoStaff());
        }
    }

    private void fillUniformReleaseParade(SpecialStaffSlot staffSlot, int fanCount) {
        StaffMember uniformStaff = GameSimulation.office.specialStaffMember(staffSlot);
        for (int paradeFanIndex = 0; paradeFanIndex < fanCount; paradeFanIndex++) {
            ParadeEntity paradeEntity = paradeEntities[paradeFanIndex];
            paradeEntity.animTick = GameSimulation.randomInt(12);
            applyParadePortrait(paradeEntity, uniformStaff);
        }
    }

    void dispatchReleaseFanParade(GameSimulation sim) {
        releaseParadeFanCount = GameSimulation.events.pendingEventSlotIndex;
        if (releaseParadeFanCount >= LEGENDARY_PARADE_TIER) {
            fillUniformReleaseParade(SpecialStaffSlot.HOF_SALES_20M, releaseParadeFanCount);
            releaseParadeFanCount = LEGENDARY_PARADE_DRAW_COUNT;
        } else {
            for (int paradeFanIndex = 0; paradeFanIndex < releaseParadeFanCount; paradeFanIndex++) {
                initReleaseParadeFanPortrait(paradeEntities[paradeFanIndex], paradeFanIndex);
            }
        }
        sim.showAnnouncement(IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1504], GameSimulation.trainingPoints.reviewStatCategoryNames[GameSimulation.events.deferredGameEventArg]), 15, 3);
        sim.playAudioTrack(1, 1);
        sim.loadOfficeBackgroundTexture(4, 3);
        GameSimulation.message.messageScrollPageIndex = 1;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_CUTSCENE;
    }

    void tickTutorialParade(GameSimulation sim) {
                    releaseParadeTick++;
                    if (GameSimulation.booth.visitorCount <= 3000) {
                        releaseParadeFanCount = 4;
                    } else if (GameSimulation.booth.visitorCount <= 20000) {
                        releaseParadeFanCount = (((GameSimulation.booth.visitorCount - 3000) * 12) / 17000) + 8;
                    } else if (GameSimulation.booth.visitorCount <= 50000) {
                        releaseParadeFanCount = (((GameSimulation.booth.visitorCount - 20000) * 11) / 30000) + 20;
                    } else {
                        releaseParadeFanCount = 31;
                    }
                    for (int paradeFanIndex = 0; paradeFanIndex < releaseParadeFanCount; paradeFanIndex++) {
                        ParadeEntity paradeEntity = paradeEntities[paradeFanIndex];
                        if (paradeEntity.state == 0) {
                            paradeEntity.state = 1;
                            int paradePortraitSlotIndex = -1;
                            if (paradeEntity.staffSlotIndex >= 0) {
                                paradeStaffSlotActive[paradeEntity.staffSlotIndex] = 0;
                            } else {
                                int paradePortraitSlotScanIndex = 0;
                                while (true) {
                                    if (paradePortraitSlotScanIndex >= 4) {
                                        break;
                                    }
                                    if (paradeStaffSlotActive[paradePortraitSlotScanIndex] == 0) {
                                        paradeStaffSlotActive[paradePortraitSlotScanIndex] = 1;
                                        paradePortraitSlotIndex = paradePortraitSlotScanIndex;
                                        break;
                                    }
                                    paradePortraitSlotScanIndex++;
                                }
                            }
                            if (paradePortraitSlotIndex == 0) {
                                paradeEntity.targetX = 220;
                                paradeEntity.targetY = 1760;
                                paradeEntity.staffSlotIndex = paradePortraitSlotIndex;
                            } else if (paradePortraitSlotIndex == 1) {
                                paradeEntity.targetX = 520;
                                paradeEntity.targetY = 1760;
                                paradeEntity.staffSlotIndex = paradePortraitSlotIndex;
                            } else if (paradePortraitSlotIndex == 2) {
                                paradeEntity.targetX = 1830;
                                paradeEntity.targetY = 1760;
                                paradeEntity.staffSlotIndex = paradePortraitSlotIndex;
                            } else if (paradePortraitSlotIndex == 3) {
                                paradeEntity.targetX = 2130;
                                paradeEntity.targetY = 1760;
                                paradeEntity.staffSlotIndex = paradePortraitSlotIndex;
                            } else {
                                paradeEntity.targetX = (GameSimulation.randomInt(240) * 10) + 0;
                                paradeEntity.targetY = (GameSimulation.randomInt(23) + 180) * 10;
                                paradeEntity.staffSlotIndex = -1;
                            }
                        }
                        if (paradeEntity.state == 2 && releaseParadeTick < releaseParadeDurationTicks) {
                            paradeEntity.animTick = paradeEntity.animTick + 1;
                            if (paradeEntity.staffSlotIndex >= 0) {
                                if (paradeEntity.animTick == 1) {
                                    paradeEntity.speechBubbleTextIndex = GameSimulation.randomInt(8) + 27;
                                    paradeEntity.speechBubbleTick = 30;
                                }
                                if (paradeEntity.animTick >= 30) {
                                    paradeEntity.animTick = 0;
                                    paradeEntity.state = 0;
                                }
                            } else if (paradeEntity.animTick >= 20) {
                                paradeEntity.animTick = 0;
                                paradeEntity.state = 0;
                            }
                        }
                        if (GameSimulation.manhattanDistance(paradeEntity.posX, paradeEntity.posY, paradeEntity.targetX, paradeEntity.targetY) > 40) {
                            int paradeWalkAngleDeg = GameSimulation.calcWalkAngleDeg(paradeEntity.posX, paradeEntity.posY, paradeEntity.targetX, paradeEntity.targetY);
                            paradeEntity.headingDeg = paradeWalkAngleDeg;
                            paradeEntity.headingDeg = (paradeEntity.headingDeg + 360) % 360;
                            paradeEntity.animPhase = paradeEntity.animPhase + 1;
                            if (paradeEntity.animPhase >= 16) {
                                paradeEntity.animPhase = 0;
                            }
                            paradeEntity.facingFrame = GameSimulation.sprites.walkStrideFrameLut[paradeEntity.animPhase / 4] + (((((360 - paradeEntity.headingDeg) + 90) % 360) / 90) * 4);
                            paradeEntity.posX = paradeEntity.posX + GameSimulation.walkMotionLut.deltaXForHeading(paradeEntity.headingDeg, 8);
                            paradeEntity.posY = paradeEntity.posY + GameSimulation.walkMotionLut.deltaYForHeading(paradeEntity.headingDeg, 8);
                        } else if (paradeEntity.state == 1) {
                            paradeEntity.posX = paradeEntity.targetX;
                            paradeEntity.posY = paradeEntity.targetY;
                            paradeEntity.state = 2;
                            paradeEntity.facingFrame = ((((360 - paradeEntity.headingDeg) + 90) % 360) / 90) * 4;
                            if (paradeEntity.staffSlotIndex >= 0) {
                                if (paradeEntity.facingFrame == 4) {
                                    paradeEntity.facingFrame = 0;
                                }
                                if (paradeEntity.facingFrame == 8) {
                                    paradeEntity.facingFrame = 12;
                                }
                            }
                        }
                    }
                    if (releaseParadeTick % 8 == 0 && releaseParadeTick < releaseParadeDurationTicks) {
                        GameSimulation.booth.visitorCount = ((((((GameSimulation.booth.visitorGainFromGame * 3) + (GameSimulation.booth.visitorGainFromFans * 2)) + GameSimulation.randomInt((((GameSimulation.booth.visitorGainFromGame * 2) + GameSimulation.booth.visitorGainFromFans) / 5) + 1)) + GameSimulation.randomInt(4)) * ((GameSimulation.booth.paradeVisitorBonusTier * 10) + 100)) / 100) + GameSimulation.booth.visitorCount;
                    }
                    if (GameSimulation.booth.peakVisitorCount < GameSimulation.booth.visitorCount && GameSimulation.booth.peakVisitorCount > 0 && GameSimulation.booth.peakVisitorRecordAnimTick == 0) {
                        GameSimulation.booth.peakVisitorRecordAnimTick = 1;
                    }
                    if (releaseParadeTick > releaseParadeDurationTicks) {
                        for (int paradeEntityResetIndex = 0; paradeEntityResetIndex < paradeEntities.length; paradeEntityResetIndex++) {
                            if (paradeEntities[paradeEntityResetIndex].targetX >= -200 && paradeEntities[paradeEntityResetIndex].targetX < 2600 && (GameSimulation.randomInt(14) == 0 || releaseParadeTick > releaseParadeDurationTicks + 80)) {
                                paradeEntities[paradeEntityResetIndex].state = 1;
                                paradeEntities[paradeEntityResetIndex].animTick = 0;
                                paradeEntities[paradeEntityResetIndex].targetX = ((GameSimulation.randomInt(2) * 300) - 30) * 10;
                                paradeEntities[paradeEntityResetIndex].targetY = (GameSimulation.randomInt(23) + 180) * 10;
                            }
                        }
                    }
                    if (releaseParadeTick > releaseParadeDurationTicks) {
                        int paradeEntityOnScreenCount = 0;
                        for (int paradeEntityScanIndex = 0; paradeEntityScanIndex < paradeEntities.length; paradeEntityScanIndex++) {
                            if (paradeEntities[paradeEntityScanIndex].posX > -100 && paradeEntities[paradeEntityScanIndex].posX < 2500) {
                                paradeEntityOnScreenCount++;
                            }
                        }
                        if (paradeEntityOnScreenCount == 0) {
                            String boothVisitorDialogPrefix = GameSimulation.zzData.str(ZzDataStringId.EXPO_FINISHED_PREFIX);
                            String boothVisitorCountLine = GameSimulation.economy.activeCompanyName + "\t" + GameSimulation.formatNumberWithCommas(GameSimulation.booth.visitorCount);
                            String boothVisitorDialogText = (GameSimulation.booth.peakVisitorCount >= GameSimulation.booth.visitorCount || GameSimulation.booth.peakVisitorCount == 0) ? boothVisitorDialogPrefix + IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.EXPO_BOOTH_VISITOR_COUNT), boothVisitorCountLine) : boothVisitorDialogPrefix + IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.EXPO_RECORD_VISITOR_COUNT), boothVisitorCountLine);
                            if (GameSimulation.booth.peakVisitorCount < GameSimulation.booth.visitorCount) {
                                GameSimulation.booth.peakVisitorCount = GameSimulation.booth.visitorCount;
                            }
                            sim.showMessageDialog(boothVisitorDialogText + GameSimulation.zzData.str(ZzDataStringId.EXPO_SECRETARY_FOLLOWUP), 0);
                            GameSimulation.message.pendingMessageActionId = 16;
                        }
                    }
    }

}
