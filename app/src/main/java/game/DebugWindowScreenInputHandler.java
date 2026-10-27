package game;

import java.util.function.Supplier;

import kui.SoundPlayer;

/** Input handling for the debug cheat window ({@link GameSimulation#SCREEN_DEBUG}). */
final class DebugWindowScreenInputHandler {

    private final Supplier<GameSimulation> gameSim;

    DebugWindowScreenInputHandler(Supplier<GameSimulation> gameSim) {
        this.gameSim = gameSim;
    }

    void handleInput() {
        if (GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_DEBUG) {
            return;
        }
        if (GameSimulation.debug.windowTabIndex != DebugSimState.DEBUG_WINDOW_TAB_COMPAT_MATRIX) {
            if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
                int prevDebugCursorRow = GameSimulation.staffGallery.cursorRow - 1;
                GameSimulation.staffGallery.cursorRow = prevDebugCursorRow;
                if (prevDebugCursorRow < 0) {
                    GameSimulation.staffGallery.cursorRow = 10;
                    int prevDebugTabIndex = GameSimulation.debug.windowTabIndex - 1;
                    GameSimulation.debug.windowTabIndex = prevDebugTabIndex;
                    if (prevDebugTabIndex < DebugSimState.DEBUG_WINDOW_TAB_CHEATS) {
                        GameSimulation.staffGallery.cursorRow = 10;
                        GameSimulation.debug.windowTabIndex = DebugSimState.DEBUG_WINDOW_TAB_CHEATS;
                    }
                }
            }
            if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
                int nextDebugCursorRow = GameSimulation.staffGallery.cursorRow + 1;
                GameSimulation.staffGallery.cursorRow = nextDebugCursorRow;
                if (nextDebugCursorRow > 10) {
                    GameSimulation.staffGallery.cursorRow = 0;
                    int nextDebugTabIndex = GameSimulation.debug.windowTabIndex + 1;
                    GameSimulation.debug.windowTabIndex = nextDebugTabIndex;
                    if (nextDebugTabIndex > DebugSimState.DEBUG_WINDOW_TAB_STAFF_TOOLS) {
                        GameSimulation.debug.windowTabIndex = DebugSimState.DEBUG_WINDOW_TAB_STAFF_TOOLS;
                    }
                }
            }
            if (GameSimulation.debug.windowTabIndex == DebugSimState.DEBUG_WINDOW_TAB_CHEATS) {
                if (GameSimulation.staffGallery.cursorRow > 0 && GameSimulation.staffGallery.cursorRow <= 2 && (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN || GameSimulation.input.actionCode == GameInputState.INPUT_LEFT)) {
                    int[] debugFeatureToggleFlags = GameSimulation.debug.featureToggleFlags;
                    int debugToggleIndex = GameSimulation.staffGallery.cursorRow - 1;
                    debugFeatureToggleFlags[debugToggleIndex] = debugFeatureToggleFlags[debugToggleIndex] + 1;
                    if (GameSimulation.debug.featureToggleFlags[GameSimulation.staffGallery.cursorRow - 1] > 1) {
                        GameSimulation.debug.featureToggleFlags[GameSimulation.staffGallery.cursorRow - 1] = 0;
                    }
                }
                if (GameSimulation.staffGallery.cursorRow == 3) {
                    if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN) {
                        int[] debugFeatureToggleFlags = GameSimulation.debug.featureToggleFlags;
                        debugFeatureToggleFlags[GameSimulation.staffGallery.cursorRow] = debugFeatureToggleFlags[GameSimulation.staffGallery.cursorRow] + 1;
                        if (GameSimulation.debug.featureToggleFlags[GameSimulation.staffGallery.cursorRow] > 7) {
                            GameSimulation.debug.featureToggleFlags[GameSimulation.staffGallery.cursorRow] = 0;
                        }
                    }
                    if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
                        int[] debugFeatureToggleFlags = GameSimulation.debug.featureToggleFlags;
                        debugFeatureToggleFlags[GameSimulation.staffGallery.cursorRow] = debugFeatureToggleFlags[GameSimulation.staffGallery.cursorRow] - 1;
                        if (GameSimulation.debug.featureToggleFlags[GameSimulation.staffGallery.cursorRow] < 0) {
                            GameSimulation.debug.featureToggleFlags[GameSimulation.staffGallery.cursorRow] = 7;
                        }
                    }
                }
                if (GameSimulation.staffGallery.cursorRow == 4) {
                    if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN) {
                        int[] debugFeatureToggleFlags = GameSimulation.debug.featureToggleFlags;
                        debugFeatureToggleFlags[GameSimulation.staffGallery.cursorRow] = debugFeatureToggleFlags[GameSimulation.staffGallery.cursorRow] + 1;
                        if (GameSimulation.debug.featureToggleFlags[GameSimulation.staffGallery.cursorRow] > 11) {
                            GameSimulation.debug.featureToggleFlags[GameSimulation.staffGallery.cursorRow] = 0;
                        }
                    }
                    if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
                        int[] debugFeatureToggleFlags = GameSimulation.debug.featureToggleFlags;
                        debugFeatureToggleFlags[GameSimulation.staffGallery.cursorRow] = debugFeatureToggleFlags[GameSimulation.staffGallery.cursorRow] - 1;
                        if (GameSimulation.debug.featureToggleFlags[GameSimulation.staffGallery.cursorRow] < 0) {
                            GameSimulation.debug.featureToggleFlags[GameSimulation.staffGallery.cursorRow] = 11;
                        }
                    }
                }
                if (GameSimulation.staffGallery.cursorRow == 7) {
                    if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN) {
                        int nextCheatActionIndex = GameSimulation.debug.cheatActionIndex + 1;
                        GameSimulation.debug.cheatActionIndex = nextCheatActionIndex;
                        if (nextCheatActionIndex > 7) {
                            GameSimulation.debug.cheatActionIndex = 0;
                        }
                    }
                    if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
                        int prevCheatActionIndex = GameSimulation.debug.cheatActionIndex - 1;
                        GameSimulation.debug.cheatActionIndex = prevCheatActionIndex;
                        if (prevCheatActionIndex < 0) {
                            GameSimulation.debug.cheatActionIndex = 7;
                        }
                    }
                }
                if (GameSimulation.staffGallery.cursorRow == 9) {
                    if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN) {
                        int nextEventTriggerIndex = GameSimulation.debug.eventTriggerIndex + 1;
                        GameSimulation.debug.eventTriggerIndex = nextEventTriggerIndex;
                        if (nextEventTriggerIndex > DebugSimState.DEBUG_EVENT_TRIGGER_ENDING) {
                            GameSimulation.debug.eventTriggerIndex = DebugSimState.DEBUG_EVENT_TRIGGER_JOY;
                        }
                    }
                    if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
                        int prevEventTriggerIndex = GameSimulation.debug.eventTriggerIndex - 1;
                        GameSimulation.debug.eventTriggerIndex = prevEventTriggerIndex;
                        if (prevEventTriggerIndex < 0) {
                            GameSimulation.debug.eventTriggerIndex = DebugSimState.DEBUG_EVENT_TRIGGER_ENDING;
                        }
                    }
                }
                if (GameSimulation.staffGallery.cursorRow == 10) {
                    if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN) {
                        int nextOfficeMoveIndex = GameSimulation.debug.officeMoveIndex + 1;
                        GameSimulation.debug.officeMoveIndex = nextOfficeMoveIndex;
                        if (nextOfficeMoveIndex > 2) {
                            GameSimulation.debug.officeMoveIndex = 0;
                        }
                    }
                    if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
                        int prevOfficeMoveIndex = GameSimulation.debug.officeMoveIndex - 1;
                        GameSimulation.debug.officeMoveIndex = prevOfficeMoveIndex;
                        if (prevOfficeMoveIndex < 0) {
                            GameSimulation.debug.officeMoveIndex = 2;
                        }
                    }
                }
                if (isDebugConfirmInput()) {
                    SoundPlayer soundPlayer = SoundPlayer.getInstance();
                    if (GameSimulation.staffGallery.cursorRow == 0) {
                        GameSimulation.boot.bootLoadProgressTicks = 0;
                        gameSim.get().commitCompanySavePhase(0);
                        GameSimulation.boot.simulationRunning = 0;
                        GameSimulation.boot.bootSceneTransitionFlag = 1;
                    }
                    if (GameSimulation.staffGallery.cursorRow == 3) {
                        if (GameSimulation.audio.soundVolumeLevels[0] == 0) {
                            GameSimulation.audio.soundVolumeLevels[0] = 3;
                        }
                        if (GameSimulation.debug.featureToggleFlags[GameSimulation.staffGallery.cursorRow] == 0) {
                            GameSimulation.audio.soundVolumeLevels[0] = 0;
                        }
                        soundPlayer.setChannelVolume(0, GameSimulation.audio.soundVolumeLevels[0] * 51);
                        soundPlayer.setChannelMuted(0, GameSimulation.audio.soundVolumeLevels[0] == 0);
                        GameSimulation.audio.savedBgmTrackIndex = GameSimulation.debug.featureToggleFlags[GameSimulation.staffGallery.cursorRow] - 1;
                        gameSim.get().playAudioTrack(0, GameSimulation.debug.featureToggleFlags[GameSimulation.staffGallery.cursorRow] - 1);
                    }
                    if (GameSimulation.staffGallery.cursorRow == 4) {
                        if (GameSimulation.audio.soundVolumeLevels[1] == 0) {
                            GameSimulation.audio.soundVolumeLevels[1] = 4;
                        }
                        if (GameSimulation.debug.featureToggleFlags[4] == 0) {
                            GameSimulation.audio.soundVolumeLevels[1] = 0;
                        }
                        soundPlayer.setChannelVolume(1, GameSimulation.audio.soundVolumeLevels[1] * 51);
                        soundPlayer.setChannelMuted(1, GameSimulation.audio.soundVolumeLevels[1] == 0);
                        gameSim.get().playAudioTrack(1, GameSimulation.debug.featureToggleFlags[4] - 1);
                    }
                    if (GameSimulation.staffGallery.cursorRow == 5) {
                        GameSimulation.debug.windowTabIndex = DebugSimState.DEBUG_WINDOW_TAB_COMPAT_MATRIX;
                    }
                    if (GameSimulation.staffGallery.cursorRow == 6) {
                        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_STAFF_GALLERY_EDITOR;
                    }
                    if (GameSimulation.staffGallery.cursorRow == 7) {
                        if (GameSimulation.debug.cheatActionIndex == 0) {
                            GameSimulation.economy.moneyYenMan += 100000;
                        } else if (GameSimulation.debug.cheatActionIndex == 1) {
                            GameSimulation.economy.totalDevPoints = 999;
                        } else if (GameSimulation.debug.cheatActionIndex == 2) {
                            for (int itemCatalogIndex = 0; itemCatalogIndex < GameSimulation.catalog.itemCatalogCount; itemCatalogIndex++) {
                                ItemCatalogEntry catalogItem = GameSimulation.catalog.itemCatalogEntries[itemCatalogIndex];
                                catalogItem.ownedCount = 99;
                            }
                        } else if (GameSimulation.debug.cheatActionIndex == 3) {
                            GameSimulation.debug.forcePerfectReviewFlag = 1;
                        } else if (GameSimulation.debug.cheatActionIndex == 4) {
                            GameSimulation.economy.moneyYenMan -= 10000;
                        } else if (GameSimulation.debug.cheatActionIndex == 5) {
                            for (int themeUnlockIndex = 0; themeUnlockIndex < GameSimulation.catalog.internalThemeCount; themeUnlockIndex++) {
                                GameSimulation.catalog.themeDefinitions[themeUnlockIndex].unlockState = 2;
                            }
                            for (int consoleUnlockIndex = 0; consoleUnlockIndex < GameSimulation.catalog.internalConsoleCount; consoleUnlockIndex++) {
                                GameSimulation.catalog.consoleDefinitions[consoleUnlockIndex].unlockState = 2;
                            }
                        } else if (GameSimulation.debug.cheatActionIndex == 6) {
                            for (int projectSlotIndex = 0; projectSlotIndex < GameSimulation.devProject.slotCountMax; projectSlotIndex++) {
                                DevProjectSlot projectSlot = GameSimulation.devProject.slots[projectSlotIndex];
                                if ((projectSlot.slotState == 1 || projectSlot.slotState == 3) && projectSlot.genreId != 15) {
                                    projectSlot.slotState = 2;
                                }
                            }
                        } else if (GameSimulation.debug.cheatActionIndex == 7) {
                            if (gameSim.get().debugAddRandomMarketGame() < 0) {
                                gameSim.get().showMessageDialog("No free market slot", 0);
                            }
                        }
                    }
                    if (GameSimulation.staffGallery.cursorRow == 8) {
                        GameSimulation.fillDebugJobFairHireCandidates(GameSimulation.randomInt(2) + 4);
                        GameSimulation.menuNav.pickerIndex = 0;
                        GameSimulation.menuNav.listRowIndex = 0;
                        GameSimulation.booth.subScreenPhase = 2;
                        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_STAFF_MENU;
                    }
                    if (GameSimulation.staffGallery.cursorRow == 9) {
                        int firstReleasedGameIndex = 0;
                        while (true) {
                            if (firstReleasedGameIndex >= GameSimulation.gameCatalog.games.length) {
                                firstReleasedGameIndex = 0;
                                break;
                            } else if (GameSimulation.gameCatalog.games[firstReleasedGameIndex].releaseStatus == 2) {
                                break;
                            } else {
                                firstReleasedGameIndex++;
                            }
                        }
                        if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_JOY)) {
                            gameSim.get().playAudioTrack(1, 1);
                            gameSim.get().showAnnouncement("Joy event display test!!/Page 2", 14, 3);
                            GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex = 0;
                            gameSim.get().loadOfficeBackgroundTexture(4, GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex);
                            GameSimulation.releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
                            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
                        } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_SAD)) {
                            gameSim.get().playAudioTrack(1, 2);
                            gameSim.get().showAnnouncement("Sad event display testâ€¦/Page 2", 14, 3);
                            GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex = 1;
                            gameSim.get().loadOfficeBackgroundTexture(4, GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex);
                            GameSimulation.releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
                            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
                        } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_HARDWARE_ANNOUNCE)) {
                            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.RELEASE_OR_GOTY, 3, 0);
                            GameSimulation.screenNav.screenId = GameSimulation.debug.compatEditReturnScreenId;
                        } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_FUN_RATING)) {
                            int debugStaffOfficeEntityIndex = -1;
                            for (int deskSlotScanIndex = 1; deskSlotScanIndex < GameSimulation.office.staffSlotCount; deskSlotScanIndex++) {
                                if (GameSimulation.office.officeDeskAssignments[deskSlotScanIndex].staffRosterId > 0) {
                                    debugStaffOfficeEntityIndex = GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotScanIndex].staffRosterId].officeEntityIndex;
                                    break;
                                }
                            }
                            if (debugStaffOfficeEntityIndex >= 0) {
                                GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.BOOTH_MID_FLOOR_TRAINING, debugStaffOfficeEntityIndex, 0);
                            }
                            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                        } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_MOVE_COORDS)) {
                            int nextAnimFrameToggle = GameSimulation.debug.animFrameToggle + 1;
                            GameSimulation.debug.animFrameToggle = nextAnimFrameToggle;
                            GameSimulation.debug.animFrameToggle = nextAnimFrameToggle % 2;
                            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                        } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_BUY_ITEM)) {
                            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.ITEM_SHOP_INTRO, 0, 0);
                            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                        } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_GAMEDEX)) {
                            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.GAME_EXPO_BOOTH_INTRO, 0, 0);
                            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                        } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_MOVE_EVENT)) {
                            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.GAME_EXPO_DIALOG, 0, 0);
                            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                        } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_POWER_OUTAGE)) {
                            GameSimulation.perks.perkCounterFlags[PerkCounterSlot.DEV_BURNOUT_EVENT_DELAY.index] = 1;
                            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                        } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_BUG_FIX_SMALL)
                                || GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_BUG_FIX_LARGE)) {
                            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.BUG_RECALL, GameSimulation.debug.eventTriggerIndex - DebugSimState.DEBUG_EVENT_TRIGGER_BUG_FIX_SMALL, firstReleasedGameIndex);
                            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                        } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_MAGAZINE)) {
                            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.MEDIA_PRAISE, 3, firstReleasedGameIndex);
                            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                        } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_JP_AWARDS)) {
                            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.RELEASE_OR_GOTY, 0, 1);
                            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                        } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_NEW_YEAR_LOTTERY)) {
                            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.STAFF_SALARY_REWARD, 0, 0);
                            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                        } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_FAN_SHIFT)) {
                            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.YEAR_END_FORECAST, 0, 0);
                            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                        } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_QUEUE_FORMS)) {
                            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.RELEASE_FAN_PARADE, 10, 0);
                            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                        } else if (GameSimulation.debug.isEventTrigger(DebugSimState.DEBUG_EVENT_TRIGGER_ENDING)) {
                            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.HALL_OF_FAME_YEAR_END, 0, 0);
                            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                        }
                    }
                    if (GameSimulation.staffGallery.cursorRow == 10) {
                        GameSimulation.sprites.officeSizeTier = GameSimulation.debug.officeMoveIndex;
                        gameSim.get().loadOfficeBackgroundTexture(0, GameSimulation.sprites.officeSizeTier);
                        GameSimulation.rebuildOfficeSpritePool(GameSimulation.sprites.officeSizeTier, 1);
                        gameSim.get().showMessageDialog(GameSimulation.zzData.strings[1511], 0);
                        GameSimulation.message.pendingMessageActionId = 25;
                    }
                    if (GameSimulation.staffGallery.cursorRow != 3 && GameSimulation.staffGallery.cursorRow != 4 && GameSimulation.staffGallery.cursorRow != 5 && GameSimulation.staffGallery.cursorRow != 6 && GameSimulation.staffGallery.cursorRow != 8 && GameSimulation.staffGallery.cursorRow != 9 && GameSimulation.staffGallery.cursorRow != 10 && GameSimulation.staffGallery.cursorRow != 99) {
                        GameSimulation.screenNav.screenId = GameSimulation.debug.compatEditReturnScreenId;
                        GameSimulation.input.holdTickCount = -999;
                    }
                }
            } else if (GameSimulation.debug.windowTabIndex == DebugSimState.DEBUG_WINDOW_TAB_STAFF_TOOLS && isDebugConfirmInput()) {
                if (GameSimulation.staffGallery.cursorRow == 0) {
                    GameSimulation.gameCatalog.currentGameIndex = -1;
                    int emptyGameSlotScanIndex = 0;
                    while (true) {
                        if (emptyGameSlotScanIndex >= 32) {
                            break;
                        }
                        if (GameSimulation.gameCatalog.games[emptyGameSlotScanIndex].releaseStatus == 0) {
                            GameSimulation.gameCatalog.currentGameIndex = emptyGameSlotScanIndex;
                            break;
                        }
                        emptyGameSlotScanIndex++;
                    }
                    if (GameSimulation.gameCatalog.currentGameIndex == -1) {
                        GameSimulation.menuNav.listItemCount = 0;
                        for (int gameIndex = 0; gameIndex < 32; gameIndex++) {
                            int[] menuListItemIds = GameSimulation.menuNav.listItemIds;
                            int menuListWriteIndex = GameSimulation.menuNav.listItemCount;
                            GameSimulation.menuNav.listItemCount = menuListWriteIndex + 1;
                            menuListItemIds[menuListWriteIndex] = gameIndex;
                        }
                        for (int sortOuterIndex = 0; sortOuterIndex < GameSimulation.menuNav.listItemCount; sortOuterIndex++) {
                            for (int sortInnerIndex = sortOuterIndex; sortInnerIndex > 0 && GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[sortInnerIndex]].releaseWeek < GameSimulation.gameCatalog.games[GameSimulation.menuNav.listItemIds[sortInnerIndex - 1]].releaseWeek; sortInnerIndex--) {
                                int swapGameIndex = GameSimulation.menuNav.listItemIds[sortInnerIndex - 1];
                                GameSimulation.menuNav.listItemIds[sortInnerIndex - 1] = GameSimulation.menuNav.listItemIds[sortInnerIndex];
                                GameSimulation.menuNav.listItemIds[sortInnerIndex] = swapGameIndex;
                            }
                        }
                        GameSimulation.gameCatalog.currentGameIndex = GameSimulation.menuNav.listItemIds[0];
                        GameSimulation.gameCatalog.games[GameSimulation.gameCatalog.currentGameIndex].releaseStatus = 0;
                    }
                    GameSimulation.devProject.selectedThemeId = 3;
                    GameSimulation.devProject.selectedConsoleId = 5;
                    GameSimulation.devProject.selectedGenreId = GameSimulation.devProject.slotByReleaseIndex[GameSimulation.sequelSales.slotLookupGenreId];
                    GameSimulation.devProject.teamSize = GameSimulation.gameCatalog.gamesReleasedCount;
                    GameSimulation.staffDevStats.stats.prog = GameSimulation.randomInt(50) + 610 + GameSimulation.gameCatalog.gamesReleasedCount;
                    GameSimulation.staffDevStats.stats.scenario = GameSimulation.randomInt(50) + 611 + GameSimulation.gameCatalog.gamesReleasedCount;
                    GameSimulation.staffDevStats.stats.graph = GameSimulation.randomInt(50) + 610 + GameSimulation.gameCatalog.gamesReleasedCount;
                    GameSimulation.staffDevStats.stats.sound = GameSimulation.randomInt(50) + 611 + GameSimulation.gameCatalog.gamesReleasedCount;
                    GameSimulation.gameCatalog.games[GameSimulation.gameCatalog.currentGameIndex].gameTitle = "Ã£ÂÂ¦Ã£Ââ„¢Ã£ÂÂ¨Ã£Ââ€ " + (GameSimulation.gameCatalog.gamesReleasedCount + 1);
                    GameSimulation.gameCatalog.games[GameSimulation.gameCatalog.currentGameIndex].dexTitle = "tt";
                    gameSim.get().triggerGamePhase(9);
                    GameSimulation.gameCatalog.gamesReleasedCount++;
                    if (32 == GameSimulation.gameCatalog.gamesReleasedCount && GameSimulation.tutorialMilestones.fullCatalogReleased == 0) {
                        GameSimulation.tutorialMilestones.fullCatalogReleased = 1;
                    }
                }
                if (GameSimulation.staffGallery.cursorRow == 1) {
                    for (int deskSlotIndex = 0; deskSlotIndex < GameSimulation.office.staffSlotCount; deskSlotIndex++) {
                        if (GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId >= 0) {
                            GameSimulation.office.officeEntities[GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].officeEntityIndex].atDeskFlag = 0;
                            GameSimulation.office.officeEntities[GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].officeEntityIndex].walkTargetDesk = 100;
                            GameSimulation.office.setEntityBehaviorForRosterDeskSlot(deskSlotIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_SPAWN);
                            GameSimulation.office.officeEntities[GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].officeEntityIndex].walkStepCount = 0;
                            GameSimulation.office.officeEntities[GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].officeEntityIndex].idleAnimTick = 0;
                        }
                    }
                }
                if (GameSimulation.staffGallery.cursorRow == 2) {
                    for (int deskSlotIndex = 0; deskSlotIndex < GameSimulation.office.staffSlotCount; deskSlotIndex++) {
                        if (GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId >= 0) {
                            GameSimulation.office.officeEntities[GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].officeEntityIndex].atDeskFlag = 0;
                            GameSimulation.office.officeEntities[GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].officeEntityIndex].walkTargetDesk = GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].assignedDeskSlot;
                            GameSimulation.office.setEntityBehaviorForRosterDeskSlot(deskSlotIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_ASSIGNED);
                            GameSimulation.office.officeEntities[GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].officeEntityIndex].walkStepCount = 0;
                            GameSimulation.office.officeEntities[GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].officeEntityIndex].idleAnimTick = 0;
                        }
                    }
                }
                GameSimulation.screenNav.screenId = GameSimulation.debug.compatEditReturnScreenId;
                GameSimulation.input.holdTickCount = -999;
            }
            if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                GameSimulation.input.actionCode = GameInputState.INPUT_NONE;
                GameSimulation.input.holdTickCount = -999;
                return;
            }
            return;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            if (GameSimulation.debug.compatMatrixConsoleColOffset > 0) {
                GameSimulation.debug.compatMatrixConsoleColOffset--;
            } else {
                int prevConsoleColBase = GameSimulation.debug.compatMatrixConsoleColBase - 1;
                GameSimulation.debug.compatMatrixConsoleColBase = prevConsoleColBase;
                if (prevConsoleColBase < 0) {
                    GameSimulation.debug.compatMatrixConsoleColBase = 0;
                }
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            int nextConsoleColBase = GameSimulation.debug.compatMatrixConsoleColBase + 1;
            GameSimulation.debug.compatMatrixConsoleColBase = nextConsoleColBase;
            if (nextConsoleColBase > 47) {
                GameSimulation.debug.compatMatrixConsoleColBase = 47;
                GameSimulation.debug.compatMatrixConsoleColOffset++;
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN) {
            int nextThemeIndex = GameSimulation.debug.compatMatrixThemeIndex + 1;
            GameSimulation.debug.compatMatrixThemeIndex = nextThemeIndex;
            if (nextThemeIndex > GameSimulation.catalog.internalThemeCount - 1) {
                GameSimulation.debug.compatMatrixThemeIndex = GameSimulation.catalog.internalThemeCount - 1;
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            int prevThemeIndex = GameSimulation.debug.compatMatrixThemeIndex - 1;
            GameSimulation.debug.compatMatrixThemeIndex = prevThemeIndex;
            if (prevThemeIndex < 0) {
                GameSimulation.debug.compatMatrixThemeIndex = 0;
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            GameSimulation.debug.windowTabIndex = DebugSimState.DEBUG_WINDOW_TAB_CHEATS;
            return;
        }
        if (GameSimulation.input.actionCode != GameInputState.INPUT_OK) {
            return;
        }
        String compatMatrixDump = "";
        int consoleIndex = 0;
        while (true) {
            if (consoleIndex >= GameSimulation.catalog.internalConsoleCount) {
                return;
            }
            for (int themeIndex = 0; themeIndex < GameSimulation.catalog.internalThemeCount; themeIndex++) {
                compatMatrixDump = compatMatrixDump + ((int) GameSimulation.catalog.themeConsoleCompatGrid[themeIndex][consoleIndex].compatRating);
            }
            consoleIndex++;
        }
    }

    private static boolean isDebugConfirmInput() {
        return GameSimulation.input.actionCode == GameInputState.INPUT_BACK
                || GameSimulation.input.actionCode == GameInputState.INPUT_OK;
    }
}
