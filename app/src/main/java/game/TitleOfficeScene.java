package game;

import java.util.Vector;
import kui.IkarFontContext;
import kui.IkarCanvas;
import kui.AssetPackLoader;
import kui.IApplication;
import kui.IkarSurfaceView;
import ikar.android.boot.IkarBootConfig;
import ikar.android.content.SaveDataStore;
import ikar.android.util.RdgsLog;
import ikar.android.util.UiStringTable;
import runtime.GameRuntime;
import gameui.GameDataArchive;

/**
 * Title / main-hub scene (office entry, intro taps, house ads).
 *
 * <p>Registered as {@link GameRuntime#officeScreen}. Scene kind {@code 1} in Ikar stack.
 * Delegates gameplay state to {@link GameSimulation} while drawing the 240×240 menu layer.
 */
public final class TitleOfficeScene extends IkarGameScene {

    private static final int[][] DEFAULT_SOFTKEY_BINDINGS = {new int[]{9, 2}};

    private static final int FORM_FIELD_SCRIPT_SLOT_2 = 2 << 16;
    private static final int FORM_FIELD_SCRIPT_SLOT_3 = 3 << 16;
    private static final int FORM_FIELD_MENU_LIST_ROW = 14 << 16;
    private static final int FORM_FIELD_LAUNCH_HOUSE_AD = 24 << 16;

    private int frameCounter;
    private int previousKeyMask;

    public Vector eventQueue;
    int menuPhase;

    private AssetPackLoader cachedImagePack;
    private int formStep;
    private int scriptSlot2;
    private GameScreenLayer pendingConfirmDialog;
    private int scriptSlot3;

    private final String[] titleMenuLabels;
    private boolean launchHouseAd;
    private int houseAdAnimFrame;
    private boolean houseAdAdvancePending;
    private boolean showHouseAdBanner;

    public TitleOfficeScene() {
        super(1);
        this.eventQueue = new Vector();
        this.titleMenuLabels = new String[]{"Start", "High Score"};
        this.launchHouseAd = false;
        this.houseAdAdvancePending = false;
        this.showHouseAdBanner = false;
        this.menuPhase = 0;
    }

    private static boolean hasNonEmptyBackupSaveSlot(int slotIndex) {
        try {
            byte[] slotBytes = SaveDataStore.readBytes(0, slotIndex);
            return slotBytes != null && slotBytes.length > 8;
        } catch (RuntimeException e) {
            RdgsLog.w("TitleOfficeScene: backup slot " + slotIndex + " unreadable", e);
            return false;
        }
    }

    public final void activateContinueFromTitleMenu() {
        synchronized (this) {
            GameSimulation.menuNav.listRowIndex = 1;
            GameSimulation.input.actionCode = GameInputState.INPUT_BACK;
            advanceIntroSequence();
            GameSimulation.input.actionCode = GameInputState.INPUT_NONE;
            GameSimulation.input.holdTickCount = -999;
            GameSimulation.input.keyDownFlag = 0;
        }
    }

    private synchronized void advanceIntroSequence() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            GameSimulation.menuNav.listRowIndex--;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            GameSimulation.menuNav.listRowIndex++;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK) {
            if (GameSimulation.menuNav.listRowIndex == 1) {
                if (GameSimulation.economy.companySaveActive == 0 && GameSimulation.boot.gameSessionActive == 0) {
                    if (hasNonEmptyBackupSaveSlot(1)) {
                        this.runtime.gameSim.loadOrResetGame(1, 1);
                    } else if (hasNonEmptyBackupSaveSlot(2)) {
                        this.runtime.gameSim.loadOrResetGame(1, 2);
                    } else {
                        GameSimulation.confirm.returnScreenId = ScreenNavigationState.SCREEN_OFFICE;
                        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONFIRM;
                        GameSimulation.confirm.dialogKind = 4;
                    }
                } else if (GameSimulation.economy.companySaveActive != 0 && GameSimulation.boot.gameSessionActive != 0) {
                    boolean manualSaveOk = hasNonEmptyBackupSaveSlot(1);
                    boolean autoSaveOk = hasNonEmptyBackupSaveSlot(2);
                    if (manualSaveOk && autoSaveOk) {
                        GameSimulation.menuNav.pickerIndex = 0;
                        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_GOTY;
                    } else if (manualSaveOk) {
                        this.runtime.gameSim.loadOrResetGame(1, 1);
                    } else if (autoSaveOk) {
                        this.runtime.gameSim.loadOrResetGame(1, 2);
                    } else {
                        GameSimulation.confirm.returnScreenId = ScreenNavigationState.SCREEN_OFFICE;
                        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONFIRM;
                        GameSimulation.confirm.dialogKind = 4;
                    }
                } else if (GameSimulation.boot.gameSessionActive != 0) {
                    if (hasNonEmptyBackupSaveSlot(2)) {
                        this.runtime.gameSim.loadOrResetGame(1, 2);
                    } else if (hasNonEmptyBackupSaveSlot(1)) {
                        this.runtime.gameSim.loadOrResetGame(1, 1);
                    } else {
                        GameSimulation.confirm.returnScreenId = ScreenNavigationState.SCREEN_OFFICE;
                        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONFIRM;
                        GameSimulation.confirm.dialogKind = 4;
                    }
                } else {
                    this.runtime.gameSim.loadOrResetGame(1, 1);
                }
                GameSimulation.input.holdTickCount = -999;
            } else if (GameSimulation.menuNav.listRowIndex == 2) {
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_HOF_EDIT;
                GameSimulation.menuNav.pickerIndex = 0;
                GameSimulation.menuNav.listRowIndex = 0;
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_MENU) {
            if (GameSimulation.menuNav.listRowIndex == 0) {
                GameSimulation.input.textInputMode = 1;
                this.runtime.gameSim.commitTextInputDialog();
            } else {
                this.runtime.gameSim.updateSoftkeyBar();
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_OK) {
            GameSimulation.confirm.dialogChoiceIndex = 0;
            IkarSurfaceView.openUrlInBrowser(GameRuntime.storeListingUrl);
        }
        if (GameSimulation.menuNav.listRowIndex < 0) {
            GameSimulation.menuNav.listRowIndex = 2;
        }
        if (GameSimulation.menuNav.listRowIndex > 2) {
            GameSimulation.menuNav.listRowIndex = 0;
        }
        GameSimulation.input.keyDownFlag = 0;
    }

    private void tickIntroAndSyncGame() {
        if (GameSimulation.input.actionCode > GameInputState.INPUT_NONE && GameSimulation.input.actionCode != GameInputState.INPUT_MENU && GameSimulation.input.textInputMode == 0) {
            GameSimulation.input.holdTickCount++;
            if (GameSimulation.input.holdTickCount == 1
                    || !(GameSimulation.input.holdTickCount < 10
                            || GameSimulation.input.actionCode == GameInputState.INPUT_OK
                            || GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL
                            || GameSimulation.input.actionCode == GameInputState.INPUT_BACK)) {
                GameSimulation.input.repeatEventsPending++;
                advanceIntroSequence();
            }
            if (GameSimulation.input.keyDownFlag <= 0 && GameSimulation.input.repeatEventsPending > 0) {
                GameSimulation.input.actionCode = GameInputState.INPUT_NONE;
                GameSimulation.input.holdTickCount = 0;
            }
        }
        this.runtime.gameSim.updateSoftkeyBar();
    }

    @Override
    public final void renderScene(IkarCanvas canvas) {
        super.renderScene(canvas);
        canvas.setDrawColorRgb(0, 0, 0);
        canvas.fillRect(0.0f, 0.0f, this.uiBridge.getViewportWidth(), this.uiBridge.getViewportHeight());
        int stripY = this.uiBridge.getViewportHeight();
        this.runtime.dataArchive.blitArchiveAnimStrip(canvas, stripY);
        int titleFieldY = (this.uiBridge.getViewportHeight() * 100) / this.uiBridge.getLayoutScalePercent();
        titleFieldY = (titleFieldY - 240) / 2;
        if (titleFieldY < 0) {
            titleFieldY = 0;
        }
        canvas.setTranslate((this.uiBridge.getViewportWidth() - 240) / 2, titleFieldY);
        if (GameSimulation.screenNav.titleTutorialPhaseSnapshot != GameSimulation.screenNav.tutorialPhase) {
            GameSimulation.screenNav.previousScreenId = -1;
        }
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.titleBgTexture, 0, 0, 0, 0, 240, 240);
        GameDataArchive.createSpriteWidget(canvas, GameSimulation.textures.titleMascotTexture, 148, 0);
        GameDataArchive.createSpriteWidget(canvas, GameSimulation.textures.titleMascotTexture, 176, 1);
        GameDataArchive.createSpriteWidget(canvas, GameSimulation.textures.titleMascotTexture, 204, 2);
        int[] mascotFrameRow = {0, 0, 0, 1, 1, 2, 2, 2, 2, 1, 1};
        if (UiStringTable.isJapaneseLocale()) {
            int row = mascotFrameRow[(GameSimulation.clock.titleAnimTick / 8) % 11] + 16;
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.titleMascotTexture, 0, row, 0, 22, 240, 120);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.titleMascotTexture, 185, row + 28, 0, 142, 13, 26);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.titleMascotTexture, 210, row + 27, 13, 142, 17, 26);
            int[] blinkFrames = {0, 0, 1, 2, 3, 4, 5, 4, 3, 2, 1};
            GameUiDrawUtil.blitSprite(
                    canvas,
                    GameSimulation.textures.titleMascotTexture,
                    10,
                    row + 89,
                    (blinkFrames[(GameSimulation.clock.titleAnimTick / 4) % blinkFrames.length] * 30) + 51,
                    142,
                    30,
                    23);
        } else {
            int row = mascotFrameRow[(GameSimulation.clock.titleAnimTick / 8) % 11] + 4;
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.titleMascotTexture, 3, row, 3, 26, 234, 149);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.titleMascotTexture, 178, (row + 28) - 8, 0, 222, 13, 26);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.titleMascotTexture, 195, (row + 27) - 7, 13, 222, 17, 26);
            GameUiDrawUtil.blitSprite(
                    canvas,
                    GameSimulation.textures.titleMascotTexture,
                    9,
                    (row + 89) - 12,
                    (new int[] {0, 0, 1, 2, 3, 4, 5, 4, 3, 2, 1}[(GameSimulation.clock.titleAnimTick / 4) % 11] * 30)
                            + 51,
                    222,
                    30,
                    23);
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE) {
            GameUiDrawUtil.blitSprite(
                    canvas,
                    GameSimulation.textures.titleMascotTexture,
                    68,
                    (GameSimulation.menuNav.listRowIndex * 28) + 148,
                    104,
                    0,
                    104,
                    22);
            GameUiDrawUtil.blitSprite(
                    canvas,
                    GameSimulation.textures.mainUiSpriteSheet,
                    ((GameSimulation.clock.titleAnimTick / 6) % 2) + 162,
                    (GameSimulation.menuNav.listRowIndex * 28) + 153,
                    66,
                    0,
                    16,
                    10);
        }
        for (int menuItem = 0; menuItem < 3; menuItem++) {
            canvas.setDrawColor(IkarCanvas.rgbColor(190, 247, 243));
            if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE && GameSimulation.menuNav.listRowIndex == menuItem) {
                canvas.setDrawColor(IkarCanvas.rgbColor(114, 51, 15));
            }
            GameUiDrawUtil.drawUiTextAligned(
                    canvas, GameSimulation.zzData.strings[menuItem + 1457], 120, (menuItem * 28) + 148 + 17, -1);
        }
        if (GameSimulation.simPerf.isDeviceCompatInputLayout()) {
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 0, 0));
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.strings[1460] + 120, 8, 14);
        }
        canvas.setTranslate(0, 0);
    }

    @Override
    public final boolean initScene() {
        super.initScene();
        this.surfaceHolder.setNavBarColorArgb(IkarCanvas.rgbColor(255, 255, 255));
        int[] softkeys = DEFAULT_SOFTKEY_BINDINGS[0];
        if (softkeys != null) {
            String leftLabel = GameRuntime.softkeyLabels[softkeys[0]];
            String rightLabel = GameRuntime.softkeyLabels[softkeys[1]];
            this.pendingSoftkeyLeft = leftLabel;
            this.pendingSoftkeyRight = rightLabel;
            setSoftkeyLabels(leftLabel, rightLabel);
            this.surfaceHolder.commitSoftkeyLabels();
        }
        this.formStep = 0;
        GameSimulation.viewport.initUiFontRenderer();
        try {
            this.runtime.gameSim.loadOrResetGame(0, -1);
        } catch (Exception e) {
            RdgsLog.w("TitleOfficeScene.initScene: loadOrResetGame failed", e);
        }
        GameSimulation.input.dispatchEnabled = 1;
        IApplication app = IApplication.getInstance();
        this.surfaceHolder.setAllowVolumeKeyPassthrough(app.getDisplayWidthPx() <= 480 || app.getDisplayHeightPx() <= 480);
        this.runtime.gameSim.updateSoftkeyBar();
        if (120 != this.runtime.activeSaveSlot.saveSlotIntFields[16]) {
            this.runtime.activeSaveSlot.saveSlotIntFields[16] = 120;
            this.runtime.activeSaveSlot.saveSlotIntFields[15] = 0;
            this.runtime.saveGame();
        }
        return true;
    }

    @Override
    public final boolean tickScene() {
        super.tickScene();
        if (this.pendingConfirmDialog != null) {
            if (this.pendingConfirmDialog.dialogResultAction == 0 && this.pendingConfirmDialog.confirmedButtonIndex == 0) {
                this.pendingConfirmDialog = null;
                return this.tickLoop.clearSceneStack();
            }
            if (this.pendingConfirmDialog.dialogResultAction == 1 && this.pendingConfirmDialog.confirmedButtonIndex == 0) {
                this.pendingConfirmDialog = null;
                IkarSurfaceView.openUrlInBrowser(GameRuntime.storeListingUrl);
            }
            this.pendingConfirmDialog = null;
        }
        this.frameCounter = (this.frameCounter + 1) % Integer.MAX_VALUE;
        int nextAnim = GameSimulation.clock.animTick + 1;
        GameSimulation.clock.animTick = nextAnim;
        GameSimulation.clock.animTick = nextAnim % 100000;
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE) {
            GameSimulation.clock.titleAnimTick++;
        }
        IkarSurfaceView input = IkarSurfaceView.getInstance();
        int keyMask = 0;
        for (int bit = 0; bit < 32; bit++) {
            if (input.isKeyHeld(1 << bit)) {
                keyMask |= 1 << bit;
            }
        }
        for (int bit = 0; bit < 32; bit++) {
            char edge = 65535;
            int keyBit = -1;
            if (((1 << bit) & keyMask) != (this.previousKeyMask & (1 << bit))) {
                if (((1 << bit) & keyMask) != 0) {
                    keyBit = 1 << bit;
                    edge = 3;
                } else {
                    keyBit = 1 << bit;
                    edge = 2;
                }
            }
            if (edge != 65535) {
                GameDataArchive.clearFocusedWidget();
                if (edge == 1) {
                    GameSimulation.input.keyDownFlag = 0;
                }
                if (edge == 2) {
                    GameSimulation.input.keyDownFlag = 0;
                    if (keyBit == 1048576 || keyBit == 32) {
                        if (GameSimulation.input.backKeyHandledFlag == 0 && GameSimulation.input.textInputMode == 0) {
                            GameSimulation.input.actionCode = GameInputState.INPUT_MENU;
                            try {
                                advanceIntroSequence();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                        GameSimulation.input.backKeyHandledFlag = 0;
                    }
                }
                if (edge == 3) {
                    GameSimulation.input.actionCode = GameInputState.INPUT_NONE;
                    GameSimulation.input.holdTickCount = 0;
                    GameSimulation.input.keyDownFlag = 1;
                    GameSimulation.input.repeatEventsPending = 0;
                    if (keyBit == GameInputState.SOFTKEY_BIT_UP) {
                        GameSimulation.input.actionCode = GameInputState.INPUT_UP;
                    }
                    if (keyBit == GameInputState.SOFTKEY_BIT_DOWN) {
                        GameSimulation.input.actionCode = GameInputState.INPUT_DOWN;
                    }
                    if (keyBit == GameInputState.SOFTKEY_BIT_RIGHT) {
                        GameSimulation.input.actionCode = GameInputState.INPUT_RIGHT;
                    }
                    if (keyBit == GameInputState.SOFTKEY_BIT_LEFT) {
                        GameSimulation.input.actionCode = GameInputState.INPUT_LEFT;
                    }
                    if (GameSimulation.simPerf.isPortraitInputLayout()) {
                        if (keyBit == GameInputState.SOFTKEY_BIT_LANDSCAPE_UP) {
                            GameSimulation.input.actionCode = GameInputState.INPUT_UP;
                        }
                        if (keyBit == GameInputState.SOFTKEY_BIT_LANDSCAPE_DOWN) {
                            GameSimulation.input.actionCode = GameInputState.INPUT_DOWN;
                        }
                        if (keyBit == GameInputState.SOFTKEY_BIT_LANDSCAPE_RIGHT) {
                            GameSimulation.input.actionCode = GameInputState.INPUT_RIGHT;
                        }
                        if (keyBit == GameInputState.SOFTKEY_BIT_LANDSCAPE_LEFT) {
                            GameSimulation.input.actionCode = GameInputState.INPUT_LEFT;
                        }
                        if (keyBit == GameInputState.SOFTKEY_BIT_LANDSCAPE_BACK) {
                            GameSimulation.input.actionCode = GameInputState.INPUT_BACK;
                        }
                    }
                    if (keyBit == GameInputState.SOFTKEY_BIT_OK) {
                        GameSimulation.input.actionCode = GameInputState.INPUT_OK;
                    }
                    if (keyBit == GameInputState.SOFTKEY_BIT_CANCEL) {
                        GameSimulation.input.actionCode = GameInputState.INPUT_CANCEL;
                    }
                    if (keyBit == GameInputState.SOFTKEY_BIT_BACK_KEY) {
                        GameSimulation.input.actionCode = GameInputState.INPUT_BACK;
                    }
                }
            }
        }
        this.previousKeyMask = keyMask;
        tickIntroAndSyncGame();
        tickIntroAndSyncGame();
        if (GameRuntime.isSoftkeyAction(2)) {
            this.pendingConfirmDialog = GameScreenLayer.createConfirmDialog("Quit the game?", "Yes\tNo");
            this.pendingConfirmDialog.dialogResultAction = 0;
            this.pendingConfirmDialog.selectedButtonIndex = 1;
            return this.tickLoop.pushScene(this.pendingConfirmDialog);
        }
        if (GameRuntime.isSoftkeyAction(9)) {
            IkarSurfaceView.openUrlInBrowser(IkarBootConfig.storeListingUrl);
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE && GameSimulation.screenNav.isPauseOverlayClosed()) {
            return true;
        }
        return replaceWithScene(new GameScreenLayer(3));
    }

    @Override
    public final boolean destroyScene() {
        super.destroyScene();
        if (this.cachedImagePack != null) {
            this.cachedImagePack.disposeAll();
        }
        this.cachedImagePack = null;
        return true;
    }

    @Override
    public final int readScriptFormField(int formFieldId, int formSubFieldIndex) {
        int formFieldIdMasked = (-65536) & formFieldId;
        switch (formFieldIdMasked) {
            case FORM_FIELD_SCRIPT_SLOT_2:
                return this.scriptSlot2;
            case FORM_FIELD_SCRIPT_SLOT_3:
                return this.scriptSlot3;
            case FORM_FIELD_MENU_LIST_ROW:
                return GameSimulation.menuNav.listRowIndex;
            case FORM_FIELD_LAUNCH_HOUSE_AD:
                return this.launchHouseAd ? 1 : 0;
            default:
                return super.readScriptFormField(formFieldIdMasked, formSubFieldIndex);
        }
    }

    @Override
    public final void writeScriptFormField(int formFieldId, int formSubFieldIndex) {
        int formFieldIdMasked = (-65536) & formFieldId;
        switch (formFieldIdMasked) {
            case FORM_FIELD_SCRIPT_SLOT_2:
                this.scriptSlot2 = formSubFieldIndex;
                break;
            case FORM_FIELD_SCRIPT_SLOT_3:
                this.scriptSlot3 = formSubFieldIndex;
                break;
            case FORM_FIELD_MENU_LIST_ROW:
                GameSimulation.menuNav.listRowIndex = formSubFieldIndex;
                break;
            default:
                super.writeScriptFormField(formFieldIdMasked, formSubFieldIndex);
                break;
        }
    }

    public final String toString() {
        return "TitleForm:" + this.formStep;
    }
}
