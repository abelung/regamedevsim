package game;

import gameui.GameDataArchive;
import gameui.SystemUiBar;
import kui.IkarSurfaceView;

/** Per-frame input routing while office sim is active. */
final class SimulationFrameInputProcessor {
    private SimulationFrameInputProcessor() {}
    static boolean process(GameSimulation sim) {
        IkarSurfaceView surfaceView = IkarSurfaceView.getInstance();
        GameSimulation.clock.animTick = (GameSimulation.clock.animTick + 1) % 100000;
        IkarSurfaceView surfaceView2 = IkarSurfaceView.getInstance();
        int heldKeyBitmask = 0;
        for (int keyBitIndex = 0; keyBitIndex < 32; keyBitIndex++) {
            if (surfaceView2.isKeyHeld(1 << keyBitIndex)) {
                heldKeyBitmask |= 1 << keyBitIndex;
            }
        }
        for (int keyBitIndex = 0; keyBitIndex < 32; keyBitIndex++) {
            char keyEdgeKind = 65535;
            int keyBit = -1;
            if (((1 << keyBitIndex) & heldKeyBitmask) != (GameSimulation.input.previousKeyBitmask & (1 << keyBitIndex))) {
                if (((1 << keyBitIndex) & heldKeyBitmask) != 0) {
                    keyBit = 1 << keyBitIndex;
                    keyEdgeKind = 3;
                } else {
                    keyBit = 1 << keyBitIndex;
                    keyEdgeKind = 2;
                }
            }
            if (keyEdgeKind != 65535) {
                GameDataArchive.clearFocusedWidget();
                if (GameSimulation.input.dispatchEnabled != 1 || GameSimulation.boot.simulationRunning != 1) {
                } else if (GameSimulation.input.dispatchEnabled == 1 && GameSimulation.boot.simulationRunning == 1) {
                    if (keyEdgeKind == 1) {
                        GameSimulation.input.keyDownFlag = 0;
                    }
                    if (keyEdgeKind == 2) {
                        GameSimulation.input.keyDownFlag = 0;
                        if (keyBit == 1048576 || keyBit == 32) {
                            if (GameSimulation.input.backKeyHandledFlag == 0 && GameSimulation.input.textInputMode == 0) {
                                GameSimulation.input.actionCode = GameInputState.INPUT_MENU;
                                try {
                                    sim.dispatchInputAction();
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
                        if (GameSimulation.screenNav.isTutorialPostBoot() && GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE) {
                            if (keyBit != 1024) {
                                if (keyBit == 4194304) {
                                    IkarSurfaceView surfaceView3 = IkarSurfaceView.getInstance();
                                    if (SystemUiBar.getInstance().getSoftkeyBarLayoutMode() == 0) {
                                        SystemUiBar.getInstance().setSoftkeyBarLayoutMode(1);
                                    } else {
                                        SystemUiBar.getInstance().setSoftkeyBarLayoutMode(0);
                                    }
                                    try {
                                        sim.saveCompanyProfileToSlot();
                                    } catch (Exception e2) {
                                    }
                                    sim.updateSoftkeyBar();
                                    surfaceView3.commitSoftkeyLabels();
                                } else if (keyBit >= 0) {
                                    GameSimulation.debug.softkeyTapCount = 0;
                                }
                            }
                            sim.updateSoftkeyBar();
                        }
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
                        if (GameSimulation.simPerf.isDeviceCompatInputLayout()) {
                            if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_DEBUG && GameSimulation.debug.windowTabIndex == DebugSimState.DEBUG_WINDOW_TAB_COMPAT_MATRIX) {
                                if (keyBit == 1) {
                                    GameSimulation.catalog.themeConsoleCompatGrid[GameSimulation.debug.compatMatrixThemeIndex][GameSimulation.debug.compatMatrixConsoleColBase + GameSimulation.debug.compatMatrixConsoleColOffset].compatRating = 0;
                                }
                                if (keyBit == 2) {
                                    GameSimulation.catalog.themeConsoleCompatGrid[GameSimulation.debug.compatMatrixThemeIndex][GameSimulation.debug.compatMatrixConsoleColBase + GameSimulation.debug.compatMatrixConsoleColOffset].compatRating = 1;
                                }
                                if (keyBit == 4) {
                                    GameSimulation.catalog.themeConsoleCompatGrid[GameSimulation.debug.compatMatrixThemeIndex][GameSimulation.debug.compatMatrixConsoleColBase + GameSimulation.debug.compatMatrixConsoleColOffset].compatRating = 2;
                                }
                                if (keyBit == 8) {
                                    GameSimulation.catalog.themeConsoleCompatGrid[GameSimulation.debug.compatMatrixThemeIndex][GameSimulation.debug.compatMatrixConsoleColBase + GameSimulation.debug.compatMatrixConsoleColOffset].compatRating = 3;
                                }
                                if (keyBit == 16) {
                                    GameSimulation.catalog.themeConsoleCompatGrid[GameSimulation.debug.compatMatrixThemeIndex][GameSimulation.debug.compatMatrixConsoleColBase + GameSimulation.debug.compatMatrixConsoleColOffset].compatRating = 4;
                                }
                                if (keyBit == 32) {
                                    GameSimulation.catalog.themeConsoleCompatGrid[GameSimulation.debug.compatMatrixThemeIndex][GameSimulation.debug.compatMatrixConsoleColBase + GameSimulation.debug.compatMatrixConsoleColOffset].compatRating = 5;
                                }
                            } else if (keyBit == 1) {
                                if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_DEBUG) {
                                    GameSimulation.screenNav.screenId = GameSimulation.debug.compatEditReturnScreenId;
                                } else {
                                    GameSimulation.debug.compatEditReturnScreenId = GameSimulation.screenNav.screenId;
                                    GameSimulation.debug.windowTabIndex = DebugSimState.DEBUG_WINDOW_TAB_CHEATS;
                                    GameSimulation.staffGallery.cursorRow = 0;
                                    GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEBUG;
                                }
                            }
                        }
                    }
                }
            }
        }
        GameSimulation.input.previousKeyBitmask = heldKeyBitmask;
        try {
            GameSimulation.viewport.renderSubPassIndex = 0;
            surfaceView.commitSoftkeyLabels();
            sim.tickSimulationFrame();
        } catch (Exception e4) {
            e4.printStackTrace();
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE && GameSimulation.screenNav.isPauseOverlayClosed()) {
            return true;
        }
        return sim.replaceWithScene(new GameScreenLayer(3));
    }
}
