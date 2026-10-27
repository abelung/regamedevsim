package game;

import ikar.android.scene.IkarScene;
import uilayer.TouchEvent;
import kui.IkarCanvas;
import kui.IApplication;
import kui.SoundPlayer;
import kui.IkarSurfaceView;
import ikar.android.util.UiStringTable;
import ikar.android.util.IkarStringUtil;
import runtime.GameRuntime;
import gameui.SystemUiBar;
import gameui.GameDataArchive;
import gameui.UiLayerCoordinator;
import gameui.UiEffectRuntime;

public class IkarGameScene extends IkarScene {

    protected static final int FORM_FIELD_SOFTKEY_TAP = 1 << 16;

    protected static final int FORM_FIELD_SAVE_SLOT_BGM_VOLUME = 8 << 16;

    protected static final int FORM_FIELD_SAVE_SLOT_SE_VOLUME = 9 << 16;

    protected static final int FORM_FIELD_DOLLAR_CURRENCY_FLAG = 10 << 16;

    protected static final int FORM_FIELD_ORIENTATION_LOCK = 11 << 16;

    private int[] dialogHitRectScratch;

    protected IApplication IkarApp;

    protected GameRuntime runtime;

    protected IkarSurfaceView surfaceHolder;

    protected GameTickLoop tickLoop;

    protected GameDataArchive uiBridge;

    protected SystemUiBar touchHandler;

    protected int sceneTickCounter;

    protected int drawFrameCounter;

    protected GameScreenLayer modalLayer;

    protected int pendingScriptPhase;

    protected int dialogAnimFrame;

    protected IkarGameScene(int sceneKindId) {
        super(sceneKindId);
    }

    private static String formatNumberWithCommas(long value) {
        boolean isNegative = value < 0;
        String valueDigits = String.valueOf(Math.abs(value));
        int digitIndex = valueDigits.length() - 1;
        String formatted = "";
        int digitCountFromRight = 0;
        while (digitIndex >= 0) {
            if (digitCountFromRight > 0 && digitCountFromRight % 3 == 0) {
                formatted = "," + formatted;
            }
            formatted = valueDigits.charAt(digitIndex) + formatted;
            digitCountFromRight++;
            digitIndex--;
        }
        return isNegative ? "-" + formatted : formatted;
    }

    public static String formatLocaleMoney(String currencySuffix, long amount) {
        boolean useDollarCurrency = GameRuntime.getRuntime().activeSaveSlot.saveSlotIntFields[12] == 1;
        if (currencySuffix.equals("万¥") || currencySuffix.equals("万")) {
            if (useDollarCurrency) {
                return "$" + ((Object) formatNumberWithCommas(amount / 10)) + "." + (amount % 10) + "k";
            }
            if (!UiStringTable.isJapaneseLocale()) {
                return "¥" + ((Object) formatNumberWithCommas(amount * 10)) + "k";
            }
        } else if (currencySuffix.equals("円")) {
            if (useDollarCurrency) {
                return "$" + ((Object) formatNumberWithCommas(amount / 100));
            }
            if (!UiStringTable.isJapaneseLocale()) {
                return "¥" + ((Object) formatNumberWithCommas(amount));
            }
        } else if (currencySuffix.equals("\\")) {
            return useDollarCurrency ? "$" + ((Object) formatNumberWithCommas(amount / 100)) : !UiStringTable.isJapaneseLocale() ? "¥" + ((Object) formatNumberWithCommas(amount)) : "\\" + ((Object) formatNumberWithCommas(amount));
        }
        return useDollarCurrency ? ((Object) formatNumberWithCommas(amount / 100)) + currencySuffix : ((Object) formatNumberWithCommas(amount)) + currencySuffix;
    }

    public static String formatUiTemplate(String templateKey, String placeholderValues) {
        return IkarStringUtil.formatIndexedPlaceholders(UiStringTable.formatUiString(templateKey), placeholderValues);
    }

    @Override
    public void renderScene(IkarCanvas canvas) {
        this.drawFrameCounter = (this.drawFrameCounter + 1) % Integer.MAX_VALUE;
    }

    @Override
    public boolean initScene() {
        this.IkarApp = IApplication.getInstance();
        this.runtime = GameRuntime.getRuntime();
        this.surfaceHolder = IkarSurfaceView.getInstance();
        this.tickLoop = GameTickLoop.getInstance();
        this.uiBridge = UiLayerCoordinator.gameDataArchive;
        this.touchHandler = UiLayerCoordinator.systemUiBar;
        this.pendingScriptPhase = -1;
        this.surfaceHolder.advanceInputFrame();
        UiEffectRuntime.getInstance().clearEffectsForLayer(this.uiBridge);
        return true;
    }

    protected final boolean showConfirmDialog(String messageText, String buttonLabelsText) {
        this.modalLayer = GameScreenLayer.createConfirmDialog(messageText, buttonLabelsText);
        return replaceWithScene(this.modalLayer);
    }

    public boolean allowTouchWidgetDispatch(TouchEvent touchEvent) {
        return true;
    }

    protected final int[] drawCenteredDialogHitRect(IkarCanvas canvas, int dialogContentHeight, String titleText) {
        if (this.dialogHitRectScratch == null) {
            this.dialogHitRectScratch = new int[12];
        }
        int dialogBodyBottomY = canvas.getTranslateY() + dialogContentHeight + 16 + 6;
        int dialogClampOffsetY = dialogBodyBottomY > this.uiBridge.getViewportHeight() ? this.uiBridge.getViewportHeight() - dialogBodyBottomY : 0;
        GameRuntime.drawCenteredDialog(canvas, dialogContentHeight, dialogClampOffsetY, titleText);
        if (GameRuntime.isForegroundScene(this)) {
            this.dialogAnimFrame = (this.dialogAnimFrame + 1) % Integer.MAX_VALUE;
        }
        this.dialogHitRectScratch[0] = dialogClampOffsetY + (120 - (dialogContentHeight / 2)) + 16;
        this.dialogHitRectScratch[3] = 10;
        this.dialogHitRectScratch[1] = this.dialogHitRectScratch[3] + 220;
        this.dialogHitRectScratch[2] = (this.dialogHitRectScratch[0] + dialogContentHeight) - 16;
        this.dialogHitRectScratch[4] = (this.dialogHitRectScratch[1] - this.dialogHitRectScratch[3]) + 1;
        this.dialogHitRectScratch[5] = (this.dialogHitRectScratch[2] - this.dialogHitRectScratch[0]) + 1;
        this.dialogHitRectScratch[9] = this.dialogHitRectScratch[3] + 6;
        this.dialogHitRectScratch[7] = this.dialogHitRectScratch[1] - 6;
        this.dialogHitRectScratch[6] = this.dialogHitRectScratch[0] + 6;
        this.dialogHitRectScratch[8] = this.dialogHitRectScratch[2] - 21;
        this.dialogHitRectScratch[10] = (this.dialogHitRectScratch[7] - this.dialogHitRectScratch[9]) + 1;
        this.dialogHitRectScratch[11] = (this.dialogHitRectScratch[8] - this.dialogHitRectScratch[6]) + 1;
        GameRuntime.drawPanelBorder(canvas, this.dialogHitRectScratch[9], this.dialogHitRectScratch[6], this.dialogHitRectScratch[7], this.dialogHitRectScratch[8]);
        return this.dialogHitRectScratch;
    }

    @Override
    public boolean tickScene() {
        this.sceneTickCounter = (this.sceneTickCounter + 1) % Integer.MAX_VALUE;
        return true;
    }

    @Override
    public boolean destroyScene() {
        UiEffectRuntime.getInstance().clearEffectsForLayer(this.uiBridge);
        return true;
    }

    @Override
    public int readScriptFormField(int formFieldId, int formSubFieldIndex) {
        int formFieldIdMasked = (-65536) & formFieldId;
        switch (formFieldIdMasked) {
            case FORM_FIELD_SAVE_SLOT_BGM_VOLUME:
                return this.runtime.activeSaveSlot.saveSlotIntFields[3];
            case FORM_FIELD_SAVE_SLOT_SE_VOLUME:
                return this.runtime.activeSaveSlot.saveSlotIntFields[4];
            case FORM_FIELD_DOLLAR_CURRENCY_FLAG:
                return this.runtime.activeSaveSlot.saveSlotIntFields[12];
            case FORM_FIELD_ORIENTATION_LOCK:
                return this.runtime.activeSaveSlot.saveSlotIntFields[11];
            case FORM_FIELD_SOFTKEY_TAP:
            default:
                return 0;
        }
    }

    @Override
    public void writeScriptFormField(int formFieldId, int formSubFieldIndex) {
        int formFieldIdMasked = (-65536) & formFieldId;
        SoundPlayer soundPlayer = SoundPlayer.getInstance();
        switch (formFieldIdMasked) {
            case FORM_FIELD_SOFTKEY_TAP:
                this.surfaceHolder.keyTap(1 << formSubFieldIndex);
                break;
            case FORM_FIELD_SAVE_SLOT_BGM_VOLUME:
                if (this.runtime.activeSaveSlot.saveSlotIntFields[3] != formSubFieldIndex) {
                    this.runtime.activeSaveSlot.saveSlotIntFields[3] = formSubFieldIndex;
                    soundPlayer.setChannelVolume(0, this.runtime.activeSaveSlot.saveSlotIntFields[3] * 51);
                    soundPlayer.setChannelMuted(0, this.runtime.activeSaveSlot.saveSlotIntFields[3] == 0);
                    soundPlayer.refreshAllChannelVolumes();
                    break;
                }
                break;
            case FORM_FIELD_SAVE_SLOT_SE_VOLUME:
                if (this.runtime.activeSaveSlot.saveSlotIntFields[4] != formSubFieldIndex) {
                    this.runtime.activeSaveSlot.saveSlotIntFields[4] = formSubFieldIndex;
                    soundPlayer.setChannelVolume(1, this.runtime.activeSaveSlot.saveSlotIntFields[4] * 51);
                    soundPlayer.setChannelMuted(1, this.runtime.activeSaveSlot.saveSlotIntFields[4] == 0);
                    soundPlayer.refreshAllChannelVolumes();
                    break;
                }
                break;
            case FORM_FIELD_ORIENTATION_LOCK:
                this.runtime.activeSaveSlot.saveSlotIntFields[11] = formSubFieldIndex;
                if (formSubFieldIndex == -1) {
                    this.IkarApp.setRequestedOrientationForCurrentSize(-1);
                } else {
                    this.IkarApp.setRequestedOrientationForCurrentSize(this.IkarApp.getDisplayOrientation());
                }
                this.runtime.gameSim.resetFrameTimeBudget();
                this.tickLoop.requestFullLayerRender();
                if (this.surfaceHolder.getUiLayerCoordinator() != null) {
                    this.surfaceHolder.getUiLayerCoordinator().handleOrientationChange(true);
                    break;
                }
                break;
        }
    }

    protected final boolean isActiveForegroundScene() {
        return this == GameTickLoop.getInstance().getActiveScene() && this.IkarApp.isInputAllowed();
    }
}
