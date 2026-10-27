package game;

import ikar.android.util.IkarStringUtil;

/** Training points screen state ({@link DevPipelineState#trainingPoints}, {@link ScreenNavigationState#SCREEN_TRAINING_POINTS}). */
public final class TrainingPointsState {

    public int trainingResultAnimPhase;
    public int trainingPointsAwarded;
    public int trainingBubbleWaitFlag;
    public int trainingResultRevealFlag;
    public int itemUseCutsceneActive;
    public int trainingComboCounter;
    public String trainingDialogText;
    public int trainingPointsBudget;
    public int reviewStatCategoryIndex;
    public int trainingResultOutcomeKind;
    public int trainingSuccessPercentDisplay;
    public int itemEffectDurationWeeks;
    public int trainingChairAnimTick;
    public int trainingActiveStatIndex;
    public int trainingAnimTick;
    public int trainingDialogSpeedMultiplier;
    public int trainingDialogTickCounter;
    public int trainingMissCount;
    public int trainingDialogStep;
    public int trainingDialogDelayTick;
    public int trainingDialogEmotionKind;
    public int trainingTargetScore;
    public int trainingDifficultyTier;
    public boolean devAssignSuppressConfirmBack;
    public boolean devAssignBubbleGame;

    public final String[] reviewStatCategoryNames =
            {"Fun", "Originality", "Graphics", "Sound", "Bugs"};

    public final TrainingBubbleSlot[] trainingBubbles = new TrainingBubbleSlot[32];

    public TrainingPointsState() {
        for (int i = 0; i < trainingBubbles.length; i++) {
            trainingBubbles[i] = new TrainingBubbleSlot();
        }
    }

    void tickScreen(GameSimulation sim) {
        if (GameSimulation.booth.subScreenPhase == 3) {
            tickActivePhase(sim);
        }
        if (GameSimulation.booth.subScreenPhase == 4) {
            tickOutroPhase(sim);
        }
        if (GameSimulation.cutsceneOverlay.animTick > 0) {
            GameSimulation.cutsceneOverlay.animTick++;
        }
    }

    private void tickActivePhase(GameSimulation sim) {
        if (GameSimulation.cutsceneOverlay.animTick == 0) {
            beginActivePhase(sim);
        }
        if (trainingDialogDelayTick == 10 && trainingBubbleWaitFlag == 0) {
            trainingDialogText = "";
        }
        if (trainingDialogDelayTick != 0) {
            trainingDialogDelayTick--;
        } else if (trainingBubbleWaitFlag != 1) {
            advanceDialogStep(sim);
        }
        int trainingBubbleFreeSlotIndex = findFreeBubbleSlotIndex();
        int trainingBubbleStatIconIndex = 0;
        boolean trainingBubbleSpawnThisTick = tickBubbleSpawnCountdown();
        if (trainingBubbleSpawnThisTick) {
            trainingBubbleStatIconIndex = rollBubbleStatIconIndex(GameSimulation.randomInt(8));
        }
        if (trainingBubbleFreeSlotIndex >= 0 && trainingBubbleSpawnThisTick) {
            TrainingBubbleSlot trainingBubbleFreeSlot = trainingBubbles[trainingBubbleFreeSlotIndex];
            trainingBubbleFreeSlot.hiddenFlag = 0;
            trainingBubbleFreeSlot.iconMode = 1;
            trainingBubbleFreeSlot.statIcon = trainingBubbleStatIconIndex;
        }
        tickBubbleAnimations();
        tickBubbleSettleAwait(sim, true);
    }

    private void tickOutroPhase(GameSimulation sim) {
        if (GameSimulation.cutsceneOverlay.animTick == 0) {
            beginOutroPhase(sim);
        }
        int trainingOutroBubbleFreeSlot = findFreeBubbleSlotIndex();
        boolean trainingOutroBubbleSpawnTick = tickBubbleSpawnCountdown();
        if (trainingOutroBubbleFreeSlot >= 0 && trainingOutroBubbleSpawnTick) {
            TrainingBubbleSlot trainingOutroBubbleSlot = trainingBubbles[trainingOutroBubbleFreeSlot];
            trainingOutroBubbleSlot.hiddenFlag = 15;
            trainingOutroBubbleSlot.iconMode = 2;
            trainingOutroBubbleSlot.statIcon = trainingActiveStatIndex;
        }
        tickBubbleAnimations();
        tickBubbleSettleAwait(sim, false);
    }

    private void beginActivePhase(GameSimulation sim) {
        GameSimulation.cutsceneOverlay.animTick = 1;
        trainingChairAnimTick = 0;
        trainingDialogStep = 0;
        trainingMissCount = 0;
        trainingBubbleWaitFlag = 0;
        computeTargetScoreWithDifficulty(sim);
        resetBubbles();
        GameSimulation.audio.savedBgmTrackIndex = 6;
        sim.playAudioTrack(0, GameSimulation.audio.savedBgmTrackIndex);
    }

    private void beginOutroPhase(GameSimulation sim) {
        trainingChairAnimTick = 0;
        GameSimulation.cutsceneOverlay.animTick = 1;
        trainingDialogStep = 0;
        trainingMissCount = 0;
        trainingBubbleWaitFlag = 1;
        resetBubbles();
        GameSimulation.audio.savedBgmTrackIndex = 6;
        sim.playAudioTrack(0, GameSimulation.audio.savedBgmTrackIndex);
    }

    private void computeTargetScoreWithDifficulty(GameSimulation sim) {
        switch (TrainingPointsFocus.fromId(GameSimulation.menuNav.pageIndex)) {
            case PROGRAMMER:
                trainingTargetScore = ((GameSimulation.getStaffStatPoints(GameSimulation.office.selectedStaffRosterId, 0) * 30) / 100) + ((GameSimulation.getStaffStatPoints(GameSimulation.office.selectedStaffRosterId, 1) * 70) / 100);
                break;
            case BUDGET:
                trainingTargetScore = ((GameSimulation.getStaffStatPoints(GameSimulation.office.selectedStaffRosterId, 2) * 80) / 100) + ((GameSimulation.getStaffStatPoints(GameSimulation.office.selectedStaffRosterId, 1) * 20) / 100);
                break;
            case WRITER:
                trainingTargetScore = ((GameSimulation.getStaffStatPoints(GameSimulation.office.selectedStaffRosterId, 3) * 80) / 100) + ((GameSimulation.getStaffStatPoints(GameSimulation.office.selectedStaffRosterId, 0) * 20) / 100);
                break;
            default:
                break;
        }
        switch (TrainingDifficultyTier.fromId(trainingDifficultyTier)) {
            case ALSO_BUDGET:
                if (GameSimulation.randomInt(2) == 0) {
                    trainingTargetScore = (trainingTargetScore * 120) / 100;
                } else if (GameSimulation.randomInt(6) == 0) {
                    trainingTargetScore = (trainingTargetScore * 50) / 100;
                } else {
                    trainingTargetScore = (trainingTargetScore * 80) / 100;
                }
                break;
            case ALSO_BUDGET_AND_WRITER:
                if (GameSimulation.randomInt(2) == 0) {
                    trainingTargetScore = (trainingTargetScore * 70) / 100;
                } else if (GameSimulation.randomInt(6) == 0) {
                    trainingTargetScore = (trainingTargetScore * 100) / 100;
                } else {
                    trainingTargetScore = (trainingTargetScore * 50) / 100;
                }
                break;
            case ALSO_WRITER:
                if (GameSimulation.randomInt(2) == 0) {
                    trainingTargetScore = (trainingTargetScore * 120) / 100;
                } else if (GameSimulation.randomInt(6) == 0) {
                    trainingTargetScore = (trainingTargetScore * 150) / 100;
                } else {
                    trainingTargetScore = (trainingTargetScore * 130) / 100;
                }
                break;
            default:
                break;
        }
    }

    private void advanceDialogStep(GameSimulation sim) {
        int selectedThemeInternalIndex = GameSimulation.catalog.themeInternalIndexById[GameSimulation.devProject.selectedThemeId];
        ConsoleDefinition selectedConsole = GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId];
        byte trainingDialogCompatTier = GameSimulation.catalog.themeConsoleCompatGrid[selectedThemeInternalIndex][GameSimulation.catalog.consoleInternalIndexById[GameSimulation.devProject.selectedConsoleId]].compatRating;
        int trainingDialogNextStep = trainingDialogStep + 1;
        trainingDialogStep = trainingDialogNextStep;
        if (trainingDialogNextStep >= 2) {
            sim.playAudioTrack(1, 0);
        }
        if (trainingDialogStep == 1) {
            trainingDialogText = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2098], GameSimulation.catalog.themeDefinitions[GameSimulation.devProject.selectedThemeId].name);
            trainingDialogEmotionKind = 1;
        }
        if (trainingDialogStep == 2) {
            if (trainingTargetScore <= 16 && GameSimulation.randomInt(2) <= 0) {
                if (GameSimulation.randomInt(2) == 0) {
                    trainingDialogText = GameSimulation.zzData.strings[2082];
                    trainingDialogEmotionKind = 1;
                } else {
                    trainingDialogText = GameSimulation.zzData.strings[2083];
                    trainingDialogEmotionKind = 2;
                }
                trainingBubbleWaitFlag = 1;
            } else if (GameSimulation.randomInt(2) == 0) {
                trainingDialogText = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2099], selectedConsole.displayName);
                trainingDialogEmotionKind = 1;
            } else if (trainingDialogCompatTier == 1 || trainingDialogCompatTier == 2) {
                trainingDialogText = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2100], selectedConsole.displayName);
                trainingDialogEmotionKind = 3;
            } else if (trainingDialogCompatTier == 3 || trainingDialogCompatTier == 4) {
                trainingDialogText = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2101], selectedConsole.displayName);
                trainingDialogEmotionKind = 2;
                trainingBubbleWaitFlag = 1;
            } else {
                trainingDialogText = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2100], selectedConsole.displayName);
                trainingDialogEmotionKind = 2;
            }
        }
        if (trainingDialogStep >= 3) {
            if (trainingDialogStep == 3) {
                if ((trainingTargetScore > 50 || GameSimulation.randomInt(3) > 1) && GameSimulation.randomInt(9) != 0) {
                    if (GameSimulation.randomInt(2) == 0) {
                        trainingDialogText = GameSimulation.zzData.strings[2086];
                        trainingDialogEmotionKind = 2;
                    } else {
                        trainingDialogText = GameSimulation.zzData.strings[2087];
                        trainingDialogEmotionKind = 3;
                    }
                } else if (GameSimulation.randomInt(2) == 0) {
                    trainingDialogText = GameSimulation.zzData.strings[2084];
                    trainingBubbleWaitFlag = 1;
                    trainingDialogEmotionKind = 1;
                } else {
                    trainingDialogText = GameSimulation.zzData.strings[2085];
                    trainingBubbleWaitFlag = 1;
                    trainingDialogEmotionKind = 2;
                }
            } else if (trainingDialogStep == 4) {
                if (trainingTargetScore <= 120 || GameSimulation.randomInt(12) == 0) {
                    trainingDialogText = GameSimulation.zzData.strings[2088];
                    trainingBubbleWaitFlag = 1;
                    trainingDialogEmotionKind = 2;
                } else if (GameSimulation.randomInt(2) == 0) {
                    trainingDialogText = GameSimulation.zzData.strings[2089];
                    trainingDialogEmotionKind = 2;
                } else {
                    trainingDialogText = GameSimulation.zzData.strings[2090];
                    trainingDialogEmotionKind = 3;
                }
            } else if (trainingDialogStep == 5) {
                if (GameSimulation.randomInt(2) == 0) {
                    trainingDialogText = GameSimulation.zzData.strings[2091];
                    trainingDialogEmotionKind = 2;
                    trainingBubbleWaitFlag = 1;
                } else {
                    trainingDialogText = GameSimulation.zzData.strings[2092];
                    trainingDialogEmotionKind = 3;
                    trainingBubbleWaitFlag = 1;
                }
            }
        }
        applyDialogEmotionTiming();
        trainingDialogDelayTick = (trainingAnimTick * trainingDialogSpeedMultiplier) + 20 + (trainingDialogStep * 5);
    }

    private void applyDialogEmotionTiming() {
        if (trainingDialogEmotionKind == 1) {
            if (trainingTargetScore <= 30 || GameSimulation.randomInt(3) <= 1) {
                trainingDialogSpeedMultiplier = 6;
                trainingAnimTick = GameSimulation.randomInt(2) + 3;
            } else {
                trainingDialogSpeedMultiplier = 5;
                trainingAnimTick = GameSimulation.randomInt(2) + 4;
            }
            trainingActiveStatIndex = 0;
        }
        if (trainingDialogEmotionKind == 2) {
            if (trainingTargetScore <= 60 || GameSimulation.randomInt(3) <= 1) {
                trainingDialogSpeedMultiplier = 4;
                trainingAnimTick = GameSimulation.randomInt(3) + 5;
            } else if (trainingTargetScore > 100) {
                trainingDialogSpeedMultiplier = 4;
                trainingAnimTick = GameSimulation.randomInt(4) + 6;
            } else {
                trainingDialogSpeedMultiplier = 3;
                trainingAnimTick = GameSimulation.randomInt(8) + 8;
            }
            trainingActiveStatIndex = 0;
        }
        if (trainingDialogEmotionKind == 3) {
            if (trainingTargetScore < 100) {
                trainingDialogSpeedMultiplier = 3;
                trainingAnimTick = GameSimulation.randomInt(6) + 9;
            } else {
                trainingDialogSpeedMultiplier = 3;
                if (trainingTargetScore < 230) {
                    trainingAnimTick = GameSimulation.randomInt(6) + 10 + (trainingTargetScore / 25);
                } else {
                    trainingAnimTick = GameSimulation.randomInt(6) + 22 + (((trainingTargetScore - 230) * 25) / 600);
                }
            }
            trainingActiveStatIndex = 0;
        }
    }

    private int rollBubbleStatIconIndex(int trainingBubbleStatRoll) {
        switch (TrainingPointsFocus.fromId(GameSimulation.menuNav.pageIndex)) {
            case PROGRAMMER:
                return trainingBubbleStatRoll <= 5 ? 0 : 1;
            case BUDGET:
                if (trainingBubbleStatRoll <= 5) {
                    return 2;
                }
                if (trainingBubbleStatRoll == 6) {
                    return 0;
                }
                if (trainingBubbleStatRoll == 7) {
                    return 1;
                }
                return 0;
            case WRITER:
                if (trainingBubbleStatRoll <= 5) {
                    return 3;
                }
                if (trainingBubbleStatRoll == 6) {
                    return 0;
                }
                if (trainingBubbleStatRoll == 7) {
                    return 1;
                }
                return 0;
            default:
                return 0;
        }
    }

    private void resetBubbles() {
        for (int trainingBubbleResetIndex = 0; trainingBubbleResetIndex < trainingBubbles.length; trainingBubbleResetIndex++) {
            TrainingBubbleSlot trainingBubbleReset = trainingBubbles[trainingBubbleResetIndex];
            trainingBubbleReset.hiddenFlag = 0;
            trainingBubbleReset.iconMode = 0;
        }
    }

    private int findFreeBubbleSlotIndex() {
        for (int trainingBubbleFreeSlotIndex = 0; trainingBubbleFreeSlotIndex < trainingBubbles.length; trainingBubbleFreeSlotIndex++) {
            TrainingBubbleSlot trainingBubbleFreeSlot = trainingBubbles[trainingBubbleFreeSlotIndex];
            if (trainingBubbleFreeSlot.iconMode == 0) {
                return trainingBubbleFreeSlotIndex;
            }
        }
        return -1;
    }

    private boolean tickBubbleSpawnCountdown() {
        if (trainingAnimTick <= 0) {
            return false;
        }
        if (trainingDialogTickCounter == 0) {
            int trainingAnimRemainingTicks = trainingAnimTick - 1;
            trainingAnimTick = trainingAnimRemainingTicks;
            if (trainingAnimRemainingTicks > 0) {
                trainingDialogTickCounter = trainingDialogSpeedMultiplier;
            }
            return true;
        }
        trainingDialogTickCounter--;
        return false;
    }

    private void tickBubbleAnimations() {
        for (int trainingBubbleAnimIndex = 0; trainingBubbleAnimIndex < trainingBubbles.length; trainingBubbleAnimIndex++) {
            TrainingBubbleSlot trainingBubbleAnim = trainingBubbles[trainingBubbleAnimIndex];
            if (trainingBubbleAnim.iconMode != 0) {
                if (trainingBubbleAnim.iconMode == 1) {
                    trainingBubbleAnim.hiddenFlag = trainingBubbleAnim.hiddenFlag + 1;
                } else {
                    trainingBubbleAnim.hiddenFlag = trainingBubbleAnim.hiddenFlag - 1;
                }
                trainingBubbleAnim.posY = (-trainingBubbleAnim.hiddenFlag) * 3;
                if (trainingBubbleAnim.iconMode == 1 && trainingBubbleAnim.posY < -50) {
                    trainingBubbleAnim.iconMode = 2;
                }
                if (trainingBubbleAnim.iconMode == 2 && trainingBubbleAnim.posY > 0) {
                    trainingBubbleAnim.iconMode = 0;
                    TrainingBubbleSlot trainingBubbleStatSlot = trainingBubbles[trainingBubbleAnim.statIcon];
                    if (trainingBubbleStatSlot.animPhase > 0 && trainingBubbleStatSlot.animPhase <= 3) {
                        trainingBubbleStatSlot.statValue = trainingBubbleStatSlot.statValue + 1;
                    }
                    trainingBubbleStatSlot.animPhase = 1;
                }
            }
        }
    }

    private void tickBubbleSettleAwait(GameSimulation sim, boolean pickCompletionDialog) {
        if (trainingBubbleWaitFlag != 1) {
            return;
        }
        if (countActiveBubbles() != 0 || GameSimulation.cutsceneOverlay.ready != 0) {
            return;
        }
        sim.playAudioTrack(0, -1);
        GameSimulation.cutsceneOverlay.ready = 1;
        if (!pickCompletionDialog) {
            return;
        }
        if (trainingDialogStep <= 2) {
            trainingDialogText = GameSimulation.zzData.strings[GameSimulation.randomInt(2) + 2074];
        } else if (trainingDialogStep == 3) {
            trainingDialogText = GameSimulation.zzData.strings[GameSimulation.randomInt(2) + 2077];
        } else if (trainingDialogStep >= 4) {
            trainingDialogText = GameSimulation.zzData.strings[2080];
        }
    }

    private int countActiveBubbles() {
        int trainingActiveBubbleCount = 0;
        for (int trainingBubbleSettleScanIndex = 0; trainingBubbleSettleScanIndex < trainingBubbles.length; trainingBubbleSettleScanIndex++) {
            TrainingBubbleSlot trainingBubbleSettleSlot = trainingBubbles[trainingBubbleSettleScanIndex];
            if (trainingBubbleSettleSlot.iconMode != 0 || trainingBubbleSettleSlot.animPhase > 0) {
                trainingActiveBubbleCount++;
            }
        }
        return trainingActiveBubbleCount;
    }

}
