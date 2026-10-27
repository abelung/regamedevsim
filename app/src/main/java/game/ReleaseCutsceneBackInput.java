package game;

import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;

/** Back-button step handler during release award cutscene. */
final class ReleaseCutsceneBackInput {

    private ReleaseCutsceneBackInput() {
    }

    static boolean advance(GameSimulation sim) {
        if (!GameSimulation.screenNav.isTutorialReleaseCutscene()
                || GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_OFFICE
                || !GameSimulation.screenNav.isPauseOverlayClosed()
                || GameSimulation.input.actionCode != GameInputState.INPUT_BACK
                || GameSimulation.cutsceneOverlay.animTick < 7) {
            return false;
        }
        GameSimulation.cutsceneOverlay.animTick = 0;
        GameSimulation.releaseCutscene.releaseCutsceneDialogStep++;
        if (GameSimulation.booth.consoleTierIndex == 0) {
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_FIRST) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogText = GameSimulation.zzData.str(ZzDataStringId.RELEASE_BOOTH_OPENING);
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_BOOTH_PROJECT_TITLE) {
                GameSimulation.releaseCutscene.releaseIntroCountdownTick = 1;
                GameSimulation.releaseCutscene.releaseCutsceneDialogText = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.RELEASE_BOOTH_PROJECT_TITLE), GameSimulation.devProject.slots[GameSimulation.devProject.activeSlot].title);
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_BOOTH_TITLE_HIDE) {
                GameSimulation.releaseCutscene.releaseCutsceneTitleVisibleFlag = 0;
                GameSimulation.releaseCutscene.releaseCutsceneDialogText = GameSimulation.zzData.str(ZzDataStringId.RELEASE_BOOTH_CONSOLE_INTRO);
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_BOOTH_LINE) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogText = GameSimulation.zzData.str(ZzDataStringId.RELEASE_BOOTH_VISION);
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_BOOTH_SALES) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogText = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.RELEASE_CUTSCENE_BOOTH_SALES), sim.formatSalesUnitsDisplay(GameSimulation.devProject.slots[GameSimulation.devProject.activeSlot].cumulativeSales / 10000));
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_BOOTH_FINISH) {
                GameSimulation.cutsceneOverlay.animTick = 999;
                String genreUnlockFlavorText = GameSimulation.zzData.str(ZzDataStringId.RELEASE_BOOTH_GENRE_UNLOCK);
                if (GameSimulation.devProject.slots[GameSimulation.devProject.activeSlot].genreId <= 24) {
                    genreUnlockFlavorText = GameSimulation.zzData.strOffset(ZzDataStringId.GENRE_FLAVOR_BASE, GameSimulation.devProject.slots[GameSimulation.devProject.activeSlot].genreId);
                }
                sim.showMessageDialog(genreUnlockFlavorText, 0);
                GameSimulation.message.pendingMessageActionId = 7;
            }
        } else {
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_FIRST) {
                GameSimulation.releaseCutscene.releaseCutscenePlatformIndex = ReleaseCutsceneState.RELEASE_CUTSCENE_PLATFORM_SLOT_BEST_GRAPHICS;
                GameSimulation.releaseCutscene.releaseCutsceneDialogPhase = ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_PHASE_PLATFORM_NAME;
                GameSimulation.releaseCutscene.releaseCutsceneDialogText = GameSimulation.zzData.str(ZzDataStringId.GOTY_BEST_GRAPHICS);
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_PLATFORM0_QUOTE) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogPhase = ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_PHASE_MAGAZINE_QUOTE;
                GameSimulation.releaseCutscene.releaseCutsceneDialogText = GameSimulation.zzData.str(ZzDataStringId.GOTY_BEST_MUSIC);
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_PLATFORM0_TITLE) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogPhase = ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_PHASE_TITLE_FADE;
                GameSimulation.releaseCutscene.releaseCutsceneTitleVisibleFlag = 1;
                GameSimulation.releaseCutscene.releaseCutsceneTitleFadeTick = 0;
                if (GameSimulation.releaseCutscene.releasedGameIndexByPlatformSlot[GameSimulation.releaseCutscene.releaseCutscenePlatformIndex] >= 0) {
                    GameSimulation.releaseCutscene.releaseCutsceneDialogText = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.RELEASE_CUTSCENE_TITLE_BOTTOM), GameSimulation.gameCatalog.games[GameSimulation.releaseCutscene.releasedGameIndexByPlatformSlot[GameSimulation.releaseCutscene.releaseCutscenePlatformIndex]].gameTitle);
                } else {
                    GameSimulation.releaseCutscene.releaseCutsceneDialogText = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.RELEASE_CUTSCENE_TITLE_BOTTOM), GameSimulation.releaseCutscene.magazineQuotes[(-GameSimulation.releaseCutscene.releasedGameIndexByPlatformSlot[GameSimulation.releaseCutscene.releaseCutscenePlatformIndex]) - 1].primaryLine);
                }
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_PLATFORM1_INTRO) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogPhase = ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_PHASE_MAGAZINE_QUOTE;
                GameSimulation.releaseCutscene.releaseCutscenePlatformIndex = ReleaseCutsceneState.RELEASE_CUTSCENE_PLATFORM_SLOT_INNOVATION;
                GameSimulation.releaseCutscene.releaseCutsceneTitleVisibleFlag = 0;
                GameSimulation.releaseCutscene.releaseCutsceneDialogText = GameSimulation.zzData.str(ZzDataStringId.GOTY_INNOVATION);
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_PLATFORM1_TITLE) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogPhase = ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_PHASE_TITLE_FADE;
                GameSimulation.releaseCutscene.releaseCutsceneTitleVisibleFlag = 1;
                GameSimulation.releaseCutscene.releaseCutsceneTitleFadeTick = 0;
                if (GameSimulation.releaseCutscene.releasedGameIndexByPlatformSlot[GameSimulation.releaseCutscene.releaseCutscenePlatformIndex] >= 0) {
                    GameSimulation.releaseCutscene.releaseCutsceneDialogText = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.RELEASE_CUTSCENE_TITLE_BOTTOM), GameSimulation.gameCatalog.games[GameSimulation.releaseCutscene.releasedGameIndexByPlatformSlot[GameSimulation.releaseCutscene.releaseCutscenePlatformIndex]].gameTitle);
                } else {
                    GameSimulation.releaseCutscene.releaseCutsceneDialogText = GameSimulation.releaseCutscene.magazineQuotes[(-GameSimulation.releaseCutscene.releasedGameIndexByPlatformSlot[GameSimulation.releaseCutscene.releaseCutscenePlatformIndex]) - 1].primaryLine + GameSimulation.zzData.str(ZzDataStringId.RELEASE_CUTSCENE_TITLE_BOTTOM);
                    GameSimulation.releaseCutscene.releaseCutsceneDialogText = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.RELEASE_CUTSCENE_TITLE_BOTTOM), GameSimulation.releaseCutscene.magazineQuotes[(-GameSimulation.releaseCutscene.releasedGameIndexByPlatformSlot[GameSimulation.releaseCutscene.releaseCutscenePlatformIndex]) - 1].primaryLine);
                }
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_PLATFORM3_INTRO) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogPhase = ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_PHASE_MAGAZINE_QUOTE;
                GameSimulation.releaseCutscene.releaseCutscenePlatformIndex = ReleaseCutsceneState.RELEASE_CUTSCENE_PLATFORM_SLOT_PRE_GRAND_PRIZE;
                GameSimulation.releaseCutscene.releaseCutsceneTitleVisibleFlag = 0;
                GameSimulation.releaseCutscene.releaseCutsceneDialogText = GameSimulation.zzData.str(ZzDataStringId.GOTY_BEFORE_GRAND_PRIZE);
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_PLATFORM3_TITLE) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogPhase = ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_PHASE_TITLE_FADE;
                GameSimulation.releaseCutscene.releaseCutsceneTitleVisibleFlag = 1;
                GameSimulation.releaseCutscene.releaseCutsceneTitleFadeTick = 0;
                if (GameSimulation.releaseCutscene.releasedGameIndexByPlatformSlot[GameSimulation.releaseCutscene.releaseCutscenePlatformIndex] >= 0) {
                    GameSimulation.releaseCutscene.releaseCutsceneDialogText = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.RELEASE_CUTSCENE_TITLE_BOTTOM), GameSimulation.gameCatalog.games[GameSimulation.releaseCutscene.releasedGameIndexByPlatformSlot[GameSimulation.releaseCutscene.releaseCutscenePlatformIndex]].gameTitle);
                } else {
                    GameSimulation.releaseCutscene.releaseCutsceneDialogText = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.RELEASE_CUTSCENE_TITLE_BOTTOM), GameSimulation.releaseCutscene.magazineQuotes[(-GameSimulation.releaseCutscene.releasedGameIndexByPlatformSlot[GameSimulation.releaseCutscene.releaseCutscenePlatformIndex]) - 1].primaryLine);
                }
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_PRE_PC_BRIDGE) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogPhase = ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_PHASE_IDLE;
                GameSimulation.releaseCutscene.releaseCutsceneTitleVisibleFlag = 0;
                GameSimulation.releaseCutscene.releaseCutsceneDialogText = GameSimulation.zzData.str(ZzDataStringId.GOTY_WORST_GAME);
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_PC_PLATFORM_INTRO) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogPhase = ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_PHASE_MAGAZINE_QUOTE;
                GameSimulation.releaseCutscene.releaseCutscenePlatformIndex = ReleaseCutsceneState.RELEASE_CUTSCENE_PLATFORM_SLOT_WORST_GAME;
                GameSimulation.releaseCutscene.releaseCutsceneDialogText = GameSimulation.zzData.str(ZzDataStringId.GOTY_WORST_GAME_ADVICE);
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_PC_PLATFORM_TITLE) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogPhase = ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_PHASE_TITLE_FADE;
                GameSimulation.releaseCutscene.releaseCutsceneTitleVisibleFlag = 1;
                GameSimulation.releaseCutscene.releaseCutsceneTitleFadeTick = 0;
                if (GameSimulation.releaseCutscene.releasedGameIndexByPlatformSlot[GameSimulation.releaseCutscene.releaseCutscenePlatformIndex] >= 0) {
                    GameSimulation.releaseCutscene.releaseCutsceneDialogText = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.RELEASE_CUTSCENE_TITLE_BOTTOM), GameSimulation.gameCatalog.games[GameSimulation.releaseCutscene.releasedGameIndexByPlatformSlot[GameSimulation.releaseCutscene.releaseCutscenePlatformIndex]].gameTitle);
                } else {
                    GameSimulation.releaseCutscene.releaseCutsceneDialogText = GameSimulation.releaseCutscene.magazineQuotes[(-GameSimulation.releaseCutscene.releasedGameIndexByPlatformSlot[GameSimulation.releaseCutscene.releaseCutscenePlatformIndex]) - 1].primaryLine + GameSimulation.zzData.str(ZzDataStringId.RELEASE_CUTSCENE_TITLE_BOTTOM);
                    GameSimulation.releaseCutscene.releaseCutsceneDialogText = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.RELEASE_CUTSCENE_TITLE_BOTTOM), GameSimulation.releaseCutscene.magazineQuotes[(-GameSimulation.releaseCutscene.releasedGameIndexByPlatformSlot[GameSimulation.releaseCutscene.releaseCutscenePlatformIndex]) - 1].primaryLine);
                }
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_POST_PC_BRIDGE) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogPhase = ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_PHASE_IDLE;
                GameSimulation.releaseCutscene.releaseCutsceneTitleVisibleFlag = 0;
                GameSimulation.releaseCutscene.releaseCutsceneDialogText = GameSimulation.zzData.str(ZzDataStringId.GOTY_GRAND_PRIZE_TIME);
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_ONLINE_STORE_INTRO) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogPhase = ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_PHASE_PLATFORM_NAME;
                GameSimulation.releaseCutscene.releaseCutscenePlatformIndex = ReleaseCutsceneState.RELEASE_CUTSCENE_PLATFORM_SLOT_GRAND_PRIZE;
                GameSimulation.releaseCutscene.releaseCutsceneTitleVisibleFlag = 0;
                GameSimulation.releaseCutscene.releaseCutsceneDialogText = GameSimulation.zzData.str(ZzDataStringId.GOTY_GRAND_PRIZE_WINNER);
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_ONLINE_STORE_QUOTE) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogPhase = ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_PHASE_MAGAZINE_QUOTE;
                GameSimulation.releaseCutscene.releaseCutsceneDialogText = GameSimulation.zzData.str(ZzDataStringId.GOTY_GRAND_PRIZE_MILLION);
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_ONLINE_STORE_TITLE_PRELUDE) {
                GameSimulation.releaseCutscene.releaseCutsceneTitleVisibleFlag = 1;
                GameSimulation.releaseCutscene.releaseCutsceneDialogText = GameSimulation.zzData.str(ZzDataStringId.RELEASE_ATTENTION);
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_ONLINE_STORE_TITLE) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogPhase = ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_PHASE_TITLE_FADE;
                GameSimulation.releaseCutscene.releaseCutsceneTitleFadeTick = 0;
                if (GameSimulation.releaseCutscene.releasedGameIndexByPlatformSlot[GameSimulation.releaseCutscene.releaseCutscenePlatformIndex] >= 0) {
                    GameSimulation.releaseCutscene.releaseCutsceneDialogText = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.RELEASE_CUTSCENE_TITLE_BOTTOM), GameSimulation.gameCatalog.games[GameSimulation.releaseCutscene.releasedGameIndexByPlatformSlot[GameSimulation.releaseCutscene.releaseCutscenePlatformIndex]].gameTitle);
                } else {
                    GameSimulation.releaseCutscene.releaseCutsceneDialogText = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.RELEASE_CUTSCENE_TITLE_BOTTOM), GameSimulation.releaseCutscene.magazineQuotes[(-GameSimulation.releaseCutscene.releasedGameIndexByPlatformSlot[GameSimulation.releaseCutscene.releaseCutscenePlatformIndex]) - 1].primaryLine);
                }
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_POST_ONLINE_STORE_BRIDGE) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogPhase = ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_PHASE_IDLE;
                GameSimulation.releaseCutscene.releaseCutsceneTitleVisibleFlag = 0;
                GameSimulation.releaseCutscene.releaseCutsceneDialogText = GameSimulation.zzData.str(ZzDataStringId.GOTY_CLOSING_REFLECTION);
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_CLOSING_LINE_1) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogText = GameSimulation.zzData.str(ZzDataStringId.GOTY_CLOSING_SEE_NEXT_YEAR);
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_CLOSING_LINE_2) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogText = GameSimulation.zzData.str(ZzDataStringId.GOTY_CLOSING_GOOD_LUCK);
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_CLOSING_LINE_3) {
                GameSimulation.releaseCutscene.releaseCutsceneDialogText = GameSimulation.zzData.str(ZzDataStringId.GOTY_CLOSING_FINAL);
            }
            if (GameSimulation.releaseCutscene.releaseCutsceneDialogStep == ReleaseCutsceneState.RELEASE_CUTSCENE_DIALOG_STEP_FINISH) {
                GameSimulation.cutsceneOverlay.animTick = 999;
                String gotyResultDialogText;
                int grandPrizeAwardCount = 0;
                int minorTrophyAwardCount = 0;
                int worstGameAwardCount = 0;
                for (int gotyPlatformSlotIndex = 0; gotyPlatformSlotIndex < ReleaseCutsceneState.RELEASE_CUTSCENE_PLATFORM_SLOT_COUNT; gotyPlatformSlotIndex++) {
                    if (GameSimulation.releaseCutscene.releasedGameIndexByPlatformSlot[gotyPlatformSlotIndex] >= 0) {
                        if (gotyPlatformSlotIndex == ReleaseCutsceneState.RELEASE_CUTSCENE_PLATFORM_SLOT_GRAND_PRIZE) {
                            grandPrizeAwardCount++;
                            if (GameSimulation.perks.perkShortFlags[10] == 0) {
                                GameSimulation.perks.perkShortFlags[10] = 1;
                            }
                        } else if (gotyPlatformSlotIndex == ReleaseCutsceneState.RELEASE_CUTSCENE_PLATFORM_SLOT_WORST_GAME) {
                            worstGameAwardCount++;
                        } else {
                            if (GameSimulation.perks.perkShortFlags[9] == 0) {
                                GameSimulation.perks.perkShortFlags[9] = (short) (gotyPlatformSlotIndex + 1);
                            }
                            minorTrophyAwardCount++;
                        }
                    }
                }
                if (grandPrizeAwardCount > 0) {
                    gotyResultDialogText = GameSimulation.zzData.str(ZzDataStringId.GOTY_RESULT_WORST_GAME);
                    GameSimulation.economy.themePopularity += 20;
                } else if (worstGameAwardCount > 0) {
                    gotyResultDialogText = GameSimulation.zzData.str(ZzDataStringId.GOTY_RESULT_MULTI_TROPHY);
                    GameSimulation.economy.themePopularity -= 10;
                } else if (minorTrophyAwardCount > 0) {
                    gotyResultDialogText = (UiStringTable.isJapaneseLocale() || minorTrophyAwardCount != 1) ? IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.GOTY_RESULT_NO_AWARDS), String.valueOf(minorTrophyAwardCount)) : IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.str(ZzDataStringId.GOTY_RESULT_SINGLE_TROPHY), String.valueOf(minorTrophyAwardCount));
                    GameSimulation.economy.themePopularity = (minorTrophyAwardCount * 4) + GameSimulation.economy.themePopularity;
                } else {
                    gotyResultDialogText = GameSimulation.zzData.str(ZzDataStringId.GOTY_RESULT_SINGLE_AWARD);
                }
                sim.showMessageDialog(gotyResultDialogText, 0);
                GameSimulation.message.pendingMessageActionId = MessageActionId.TUTORIAL_IDLE_BGM_OFF.id;
            }
        }
        return true;
    }
}
