package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import kui.IkarSurfaceView;
import runtime.GameRuntime;

/** Per-frame tick for {@link GameScreenLayer} (input, anim, softkey). */
final class GameScreenLayerTickHandler {

    private GameScreenLayerTickHandler() {
    }

    static boolean tick(GameScreenLayer layer) {
        int keyBit;
        int keyEdgeKind;
        int dialogFocusPhaseSkip = 0;
        layer.tickSceneSuper();
        GameTickLoop tickLoop = GameTickLoop.getInstance();
        layer.skipRenderThisFrame = false;
        if (layer.inputDelayTicks > 0) {
            layer.tickLoop.requestFullLayerRender();
            layer.inputDelayTicks--;
            if (layer.inputDelayTicks > 0) {
                return true;
            }
        }
        int heldDirectionKeyCount = layer.surfaceHolder.isKeyHeld(131072) ? 1 : 0;
        if (layer.surfaceHolder.isKeyHeld(524288)) {
            heldDirectionKeyCount++;
        }
        if (layer.surfaceHolder.isKeyHeld(65536)) {
            heldDirectionKeyCount++;
        }
        if (layer.surfaceHolder.isKeyHeld(262144)) {
            heldDirectionKeyCount++;
        }
        if (heldDirectionKeyCount > 1) {
            layer.surfaceHolder.clearInputState();
        }
        layer.dialogClosePhase = (layer.dialogClosePhase + 1) % Integer.MAX_VALUE;
        if (layer.dialogScrollOffset != -1) {
        }
        layer.dialogScrollOffset = -1;
        if (!GameSimulation.screenNav.isPauseOverlayOpen()) {
            if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_MESSAGE || GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_RELEASE_MESSAGE || GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_TRAINING_RESULT || GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_TRAINING_POINTS || ((GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_CONVENTION && GameSimulation.booth.subScreenPhase == 1) || GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_YEAR_STATS)) {
                int nextAnimTick = GameSimulation.clock.animTick + 1;
                GameSimulation.clock.animTick = nextAnimTick % 100000;
            } else if (GameSimulation.screenNav.screenId > ScreenNavigationState.SCREEN_OFFICE) {
                if (layer.dialogClosePhase % 2 != 0) {
                    int nextAnimTick = GameSimulation.clock.animTick + 1;
                    GameSimulation.clock.animTick = nextAnimTick % 100000;
                }
            } else if (layer.dialogClosePhase % 2 == 0) {
                int nextAnimTick = GameSimulation.clock.animTick + 1;
                GameSimulation.clock.animTick = nextAnimTick % 100000;
            }
        } else if (!(GameSimulation.screenNav.screenId > ScreenNavigationState.SCREEN_OFFICE && layer.dialogClosePhase % 2 == 0)) {
            int nextAnimTick = GameSimulation.clock.animTick + 1;
            GameSimulation.clock.animTick = nextAnimTick % 100000;
        }
        if (layer.uiLayerMode == 0 || layer.uiLayerMode == 2) {
                if (layer.surfaceHolder.wasKeyDoubleTapped(GameInputState.SOFTKEY_BIT_RIGHT)
                        || layer.surfaceHolder.wasKeyDoubleTapped(GameInputState.SOFTKEY_BIT_DOWN)) {
                    layer.selectedButtonIndex = (layer.selectedButtonIndex + 1) % layer.buttonLabels.length;
                    return true;
                }
                if (layer.surfaceHolder.wasKeyDoubleTapped(GameInputState.SOFTKEY_BIT_LEFT)
                        || layer.surfaceHolder.wasKeyDoubleTapped(GameInputState.SOFTKEY_BIT_UP)) {
                    layer.selectedButtonIndex = ((layer.selectedButtonIndex - 1) + layer.buttonLabels.length) % layer.buttonLabels.length;
                    return true;
                }
                if (!layer.surfaceHolder.consumeKeyReleased(1048576)) {
                    if (!GameRuntime.isSoftkeyAction(3)) {
                        return true;
                    }
                    GameTickLoop.getInstance().popTopScene();
                    return true;
                }
                layer.confirmedButtonIndex = layer.selectedButtonIndex;
                tickLoop.popTopScene();
                if (layer.uiLayerMode != 2 || layer.confirmedButtonIndex != 0) {
                    return true;
                }
                // Store / FAQ links are disabled in offline builds.
                return true;
        }
        if (layer.uiLayerMode == 1) {
                layer.dialogResultAction--;
                if (layer.dialogResultAction <= 0) {
                    return layer.popSelfFromStack();
                }
                return true;
        }
        if (layer.uiLayerMode != 3) {
            return true;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE
                && GameSimulation.screenNav.isPauseOverlayClosed()) {
            layer.popSelfFromStack();
            layer.tickLoop.requestFullLayerRender();
            return true;
        }
        if (layer.resetKeyStateNextFrame) {
                layer.resetKeyStateNextFrame = false;
                layer.previousKeyMask = 0;
            } else {
                IkarSurfaceView surfaceView = IkarSurfaceView.getInstance();
                int heldKeyBitmask = 0;
                for (int keyBitIndex = 0; keyBitIndex < 32; keyBitIndex++) {
                    if (surfaceView.isKeyHeld(1 << keyBitIndex)) {
                        heldKeyBitmask |= 1 << keyBitIndex;
                    }
                }
                for (int keyBitIndex = 0; keyBitIndex < 32; keyBitIndex++) {
                    if (((1 << keyBitIndex) & heldKeyBitmask) == (layer.previousKeyMask & (1 << keyBitIndex))) {
                        keyBit = -1;
                        keyEdgeKind = 65535;
                    } else if (((1 << keyBitIndex) & heldKeyBitmask) != 0) {
                        keyBit = 1 << keyBitIndex;
                        keyEdgeKind = 3;
                    } else {
                        keyBit = 1 << keyBitIndex;
                        keyEdgeKind = 2;
                    }
                    if (keyEdgeKind != 65535) {
                        GameDataArchive.clearFocusedWidget();
                        if (keyEdgeKind == 1) {
                            GameSimulation.input.keyDownFlag = 0;
                        }
                        if (keyEdgeKind == 2) {
                            GameSimulation.input.keyDownFlag = 0;
                            if (keyBit == 1048576 || keyBit == 32) {
                                if (GameSimulation.input.backKeyHandledFlag == 0 && GameSimulation.input.textInputMode == 0) {
                                    GameSimulation.input.actionCode = GameInputState.INPUT_MENU;
                                    if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_ENGINE_CONTRACT_LIST
                                            || GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_ENGINE_CONTRACT_CONFIRM) {
                                    }
                                    try {
                                        layer.handleScreenInput();
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                                GameSimulation.input.backKeyHandledFlag = 0;
                            }
                        }
                        if (keyEdgeKind == 3) {
                            GameSimulation.input.actionCode = GameInputState.INPUT_NONE;
                            GameSimulation.input.holdTickCount = 0;
                            GameSimulation.input.keyDownFlag = 1;
                            GameSimulation.input.repeatEventsPending = 0;
                            if (keyBit == 131072) {
                                GameSimulation.input.actionCode = GameInputState.INPUT_UP;
                            }
                            if (keyBit == 262144) {
                                GameSimulation.input.actionCode = GameInputState.INPUT_DOWN;
                            }
                            if (keyBit == 524288) {
                                GameSimulation.input.actionCode = GameInputState.INPUT_RIGHT;
                            }
                            if (keyBit == 65536) {
                                GameSimulation.input.actionCode = GameInputState.INPUT_LEFT;
                            }
                            if (GameSimulation.simPerf.isPortraitInputLayout()) {
                                if (keyBit == 4) {
                                    GameSimulation.input.actionCode = GameInputState.INPUT_UP;
                                }
                                if (keyBit == 64) {
                                    GameSimulation.input.actionCode = GameInputState.INPUT_DOWN;
                                }
                                if (keyBit == 256) {
                                    GameSimulation.input.actionCode = GameInputState.INPUT_RIGHT;
                                }
                                if (keyBit == 16) {
                                    GameSimulation.input.actionCode = GameInputState.INPUT_LEFT;
                                }
                                if (keyBit == 32) {
                                    GameSimulation.input.actionCode = GameInputState.INPUT_BACK;
                                }
                            }
                            if (keyBit == 2097152) {
                                GameSimulation.input.actionCode = GameInputState.INPUT_OK;
                            }
                            if (keyBit == 4194304) {
                                GameSimulation.input.actionCode = GameInputState.INPUT_CANCEL;
                            }
                            if (keyBit == 1048576) {
                                GameSimulation.input.actionCode = GameInputState.INPUT_BACK;
                            }
                        }
                    }
                }
                layer.previousKeyMask = heldKeyBitmask;
            }
        dialogFocusPhaseSkip = 0;
        while (dialogFocusPhaseSkip <= 0) {
            if (GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_MESSAGE && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_RELEASE_MESSAGE && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_TRAINING_RESULT && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_TRAINING_POINTS && ((GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_CONVENTION || GameSimulation.booth.subScreenPhase != 1) && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_YEAR_STATS && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_STAFF_GALLERY_BROWSE && (GameSimulation.screenNav.screenId > ScreenNavigationState.SCREEN_OFFICE || GameSimulation.screenNav.isPauseOverlayOpen()))) {
                if (!layer.touchHandler.isComponentKindActive(3) && !layer.touchHandler.isComponentKindActive(4) && !layer.touchHandler.isComponentKindActive(6) && !layer.touchHandler.isComponentKindActive(5)) {
                    layer.dialogListFocus = -1;
                } else if (GameSimulation.input.actionCode == GameInputState.INPUT_UP || GameSimulation.input.actionCode == GameInputState.INPUT_DOWN || GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT || GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
                    boolean titleBarPageNavInput = GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_DEBUG
                            || (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT
                            || GameSimulation.input.actionCode == GameInputState.INPUT_DOWN)
                            && (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_DEV_PICKER
                            || GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_EDUCATION_PICKER
                            || GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_BOOTH
                            || GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_DEVELOP_DEBUG_MENU
                            || (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_CONVENTION
                            && GameSimulation.booth.subScreenPhase == 0));
                    if (!titleBarPageNavInput) {
                        if (layer.dialogListFocus == -1) {
                            layer.dialogListFocus = layer.dialogClosePhase;
                        }
                        if (layer.dialogClosePhase % 2 != layer.dialogListFocus % 2) {
                            if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_ENGINE_CONTRACT_LIST
                                    || GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_ENGINE_CONTRACT_CONFIRM) {
                            }
                            dialogFocusPhaseSkip++;
                            break;
                        }
                    }
                } else {
                    layer.dialogListFocus = -1;
                }
            }
                if (GameSimulation.input.actionCode > GameInputState.INPUT_NONE && GameSimulation.input.actionCode != GameInputState.INPUT_MENU && GameSimulation.input.textInputMode == 0) {
                    if (GameSimulation.input.holdTickCount < 0) {
                        GameSimulation.input.holdTickCount = 0;
                    }
                    GameSimulation.input.holdTickCount++;
                    if (GameSimulation.input.holdTickCount == 1 || !(GameSimulation.input.holdTickCount < 10 || GameSimulation.input.actionCode == GameInputState.INPUT_OK || GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL || GameSimulation.input.actionCode == GameInputState.INPUT_BACK)) {
                        GameSimulation.input.repeatEventsPending++;
                        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_ENGINE_CONTRACT_LIST
                                || GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_ENGINE_CONTRACT_CONFIRM) {
                        }
                        layer.handleScreenInput();
                    }
                    if (GameSimulation.input.keyDownFlag <= 0 && GameSimulation.input.repeatEventsPending > 0) {
                        GameSimulation.input.actionCode = GameInputState.INPUT_NONE;
                        GameSimulation.input.holdTickCount = 0;
                    }
                }
                layer.runtime.gameSim.processDeferredGameEventQueue();
                for (int saleSlotClearIndex = 0; saleSlotClearIndex < GameSimulation.gameCatalog.activeSaleSlotOrder.length; saleSlotClearIndex++) {
                    GameSimulation.gameCatalog.activeSaleSlotOrder[saleSlotClearIndex] = 0;
                }
                int activeSaleSlotCount = 0;
                for (int saleSlotScanIndex = 0; saleSlotScanIndex < GameSimulation.gameCatalog.saleSlots.length; saleSlotScanIndex++) {
                    if (GameSimulation.gameCatalog.saleSlots[saleSlotScanIndex].gameIndex >= 0 && GameSimulation.gameCatalog.saleSlots[saleSlotScanIndex].gameIndex != 999) {
                        GameSimulation.gameCatalog.activeSaleSlotOrder[activeSaleSlotCount] = saleSlotScanIndex;
                        activeSaleSlotCount++;
                    }
                }
                for (int bubbleSortOuterIndex = 0; bubbleSortOuterIndex < activeSaleSlotCount; bubbleSortOuterIndex++) {
                    for (int bubbleSortInnerIndex = bubbleSortOuterIndex; bubbleSortInnerIndex > 0 && GameSimulation.gameCatalog.games[GameSimulation.gameCatalog.saleSlots[GameSimulation.gameCatalog.activeSaleSlotOrder[bubbleSortInnerIndex]].gameIndex].releaseWeek > GameSimulation.gameCatalog.games[GameSimulation.gameCatalog.saleSlots[GameSimulation.gameCatalog.activeSaleSlotOrder[bubbleSortInnerIndex - 1]].gameIndex].releaseWeek; bubbleSortInnerIndex--) {
                        int saleSlotSwapTemp = GameSimulation.gameCatalog.activeSaleSlotOrder[bubbleSortInnerIndex - 1];
                        GameSimulation.gameCatalog.activeSaleSlotOrder[bubbleSortInnerIndex - 1] = GameSimulation.gameCatalog.activeSaleSlotOrder[bubbleSortInnerIndex];
                        GameSimulation.gameCatalog.activeSaleSlotOrder[bubbleSortInnerIndex] = (short) saleSlotSwapTemp;
                    }
                }
                GameSimulation.projectBanner.pageCount = 0;
                GameSimulation.projectBanner.pages[GameSimulation.projectBanner.pageCount].entryKind = 2;
                GameSimulation.projectBanner.pages[GameSimulation.projectBanner.pageCount].saleSlotIndex = 0;
                GameSimulation.projectBanner.pageCount++;
                if (GameSimulation.devProject.progress > 0) {
                    GameSimulation.projectBanner.pages[GameSimulation.projectBanner.pageCount].entryKind = 0;
                    GameSimulation.projectBanner.pages[GameSimulation.projectBanner.pageCount].saleSlotIndex = 0;
                    GameSimulation.projectBanner.pageCount++;
                }
                for (int bannerSaleSlotIndex = 0; bannerSaleSlotIndex < activeSaleSlotCount; bannerSaleSlotIndex++) {
                    GameSimulation.projectBanner.pages[GameSimulation.projectBanner.pageCount].entryKind = 1;
                    GameSimulation.projectBanner.pages[GameSimulation.projectBanner.pageCount].saleSlotIndex = GameSimulation.gameCatalog.activeSaleSlotOrder[bannerSaleSlotIndex];
                    GameSimulation.projectBanner.pageCount++;
                }
                if (GameSimulation.sequelSales.trackingPhase > 0) {
                    GameSimulation.projectBanner.pages[GameSimulation.projectBanner.pageCount].entryKind = 3;
                    GameSimulation.projectBanner.pageCount++;
                }
                if (GameSimulation.economy.themePopularity < 0) {
                    GameSimulation.economy.themePopularity = 0;
                }
                if (GameSimulation.economy.themePopularity > 100) {
                    GameSimulation.economy.themePopularity = 100;
                }
            layer.runtime.gameSim.updateSoftkeyBar();
            dialogFocusPhaseSkip++;
        }
        layer.runtime.gameSim.updateSoftkeyBar();
        layer.tickLoop.requestFullLayerRender();
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE && GameSimulation.screenNav.isPauseOverlayClosed()) {
            return layer.popSelfFromStack();
        }
        return true;
    }
}
