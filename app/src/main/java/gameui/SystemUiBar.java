package gameui;

import android.os.Build;
import android.provider.Settings;
import android.view.MotionEvent;
import java.util.Calendar;
import ikar.android.boot.IkarBootConfig;
import ikar.android.scene.IkarScene;
import ikar.android.geom.GeomUtil;
import uilayer.UiLayer;
import uilayer.UiSpriteLut;
import uilayer.UiWidget;
import uilayer.TouchEvent;
import uilayer.WidgetHitStyle;
import kui.IkarFontContext;
import kui.IkarCanvas;
import kui.IkarBitmap;
import kui.IApplication;
import kui.IkarSurfaceView;
import ikar.android.util.JarInflater;
import ikar.android.util.UiStringTable;
import game.GameTickLoop;
import game.GameSimulation;
import game.ScreenNavigationState;
import game.GameInputState;
import game.GameScreenLayer;
import game.RdgsPerf;
import runtime.GameRuntime;

/**
 * Android system UI bar — softkeys, clock, battery, debug toggles.
 * Loaded from {@code system.dat}; singleton via {@link #getInstance()}.
 * Paired with {@link GameDataArchive} in {@link UiLayerCoordinator#initUiLayers()}
 */
public final class SystemUiBar extends UiLayer {

    protected static SystemUiBar instance;

    protected static IkarBitmap[] softkeyBitmapSheets;

    protected static final String[] SOFTKEY_ASSET_FILES = {"keypad01.png", "keypad02.png", "battery.png"};

    private enum SoftkeyBarSlot {
        DPAD_UP(3),
        DPAD_RIGHT(4),
        DPAD_LEFT(5),
        DPAD_DOWN(6);

        final int id;

        SoftkeyBarSlot(int id) {
            this.id = id;
        }

        static SoftkeyBarSlot fromId(int id) {
            for (SoftkeyBarSlot slot : values()) {
                if (slot.id == id) {
                    return slot;
                }
            }
            return null;
        }
    }

    protected static int[] softkeySheetWidths = {512, 512, 128};

    protected static final int[][] softkeySpriteLut = {new int[]{0, 0, 0, 0, 0, 320, 160}, new int[]{1, 0, 0, 0, 0, 320, 65}, new int[]{1, 0, 0, 0, 67, 320, 50}, new int[]{1, 0, 0, 0, 117, 320, 90}, new int[]{0, 0, 0, 1, 161, 73, 37}, new int[]{0, -5, -7, 75, 161, 81, 47}, new int[]{0, -1, 1, 237, 161, 73, 34}, new int[]{0, 0, 0, 0, 198, 75, 20}, new int[]{0, -5, -2, 320, 230, 82, 22}, new int[]{0, -1, 0, 237, 196, 73, 17}, new int[]{0, 0, 0, 322, 1, 109, 57}, new int[]{0, 0, 0, 322, 59, 109, 57}, new int[]{0, 0, 0, 322, 117, 56, 109}, new int[]{0, 0, 0, 379, 117, 56, 109}, new int[]{0, 0, 0, 157, 161, 78, 78}, new int[]{0, 0, 0, 432, 13, 21, 19}, new int[]{0, 0, 0, 454, 13, 20, 19}, new int[]{0, 0, 0, 432, 0, 52, 12}, new int[]{0, 0, 0, 432, 53, 52, 12}, new int[]{0, 0, 0, 432, 65, 20, 12}, new int[]{0, 0, 0, 453, 65, 21, 12}, new int[]{1, -1, 0, 320, 0, 85, 46}, new int[]{1, 1, 0, 320, 46, 85, 46}, new int[]{2, 0, 0, 106, 1, 10, 5}, new int[]{2, 0, 0, 106, 7, 10, 5}, new int[]{2, 0, 0, 2, 1, 8, 10}, new int[]{2, 0, 0, 12, 1, 8, 10}, new int[]{2, 0, 0, 22, 1, 8, 10}, new int[]{2, 0, 0, 32, 1, 8, 10}, new int[]{2, 0, 0, 42, 1, 8, 10}, new int[]{2, 0, 0, 52, 1, 8, 10}, new int[]{2, 0, 0, 62, 1, 8, 10}, new int[]{2, 0, 0, 72, 1, 8, 10}, new int[]{2, 0, 0, 82, 1, 8, 10}, new int[]{2, 0, 0, 92, 1, 8, 10}, new int[]{2, 0, 0, 102, 1, 3, 10}, new int[]{2, 0, 0, 0, 15, 21, 11}, new int[]{2, 0, 0, 21, 15, 21, 11}, new int[]{2, 0, 0, 42, 15, 21, 11}, new int[]{2, 0, 0, 63, 15, 21, 11}, new int[]{2, 0, 0, 84, 15, 21, 11}, new int[]{2, 0, 0, 0, 27, 21, 11}, new int[]{2, 0, 0, 21, 27, 21, 11}, new int[]{2, 0, 0, 42, 27, 21, 11}, new int[]{2, 0, 0, 63, 27, 21, 11}, new int[]{2, 0, 0, 84, 27, 21, 11}, new int[]{2, 0, 0, 0, 39, 21, 11}, new int[]{2, 0, 0, 21, 39, 21, 11}, new int[]{2, 0, 0, 42, 39, 21, 11}, new int[]{2, 0, 0, 63, 39, 21, 11}, new int[]{2, 0, 0, 84, 39, 21, 11}};

    public static final int[][] softkeyButtonLayoutLut = {new int[]{10, -7, 10, 10, 4, 5, 6}, new int[]{-6, 10, 10, 10, 4, 5, 6}, new int[]{10, -7, 10, 10, 4, 5, 6}, new int[]{25, 29, 0, -9, 10, 10, -1}, new int[]{27, 27, -5, 20, 11, 11, -1}, new int[]{30, -8, 27, 27, 12, 12, -1}, new int[]{-7, 30, 25, 26, 13, 13, -1}, new int[]{-16, -15, -16, -15, 14, 14, -1}, new int[]{2, 2, 5, 5, 7, 8, 9}, new int[]{2, 2, 5, 5, 7, 8, 9}, new int[]{2, 2, 5, 5, 7, 8, 9}, new int[]{2, 2, 5, 5, 7, 8, 9}, new int[]{10, 10, 10, 10, 7, 8, 9}, new int[]{10, -7, 10, 10, 7, 8, 9}};

    private static final int SOFTKEY_SLOT_HIT_LEFT = 0;

    private static final int SOFTKEY_SLOT_HIT_RIGHT = 1;

    private static final int SOFTKEY_SLOT_HIT_TOP = 2;

    private static final int SOFTKEY_SLOT_HIT_BOTTOM = 3;

    private static final int SOFTKEY_SLOT_BASE_SPRITE = 4;

    private static final int SOFTKEY_SLOT_PRESSED_SPRITE = 5;

    private static final int SOFTKEY_SLOT_ALT_SPRITE = 6;

    protected static String[] SITE_SOFTKEY_LABELS = {"ï½»ï½²ï¾„", "site", "web"};

    private static Calendar clockCalendarScratch;

    private static long clockMinuteStartMs;

    private static long clockMinuteEndMs;

    protected IkarFontContext glyphRenderer;

    protected boolean showSystemBar;

    protected long centerSoftkeyHoldStartMs;

    protected int softkeyBarLayoutMode;

    UiWidget softkeyLeftComponent = null;

    UiWidget softkeyCenterComponent = null;

    UiWidget softkeyRightComponent = null;

    UiWidget softkeySecondaryComponent = null;

    protected IApplication app = IApplication.getInstance();

    protected IkarSurfaceView surfaceHolder = IkarSurfaceView.getInstance();

    protected UiEffectRuntime scriptRuntime = UiEffectRuntime.getInstance();

    private SystemUiBar() {
        setLayoutScalePercent((((this.app.getLayoutScalePercent() * 240) / 100) * 100) / 320);
        this.glyphRenderer = new IkarFontContext();
        this.glyphRenderer.setFontSizeTier(14);
        this.softkeyBarLayoutMode = 0;
        if (((11 > Build.VERSION.SDK_INT || Build.VERSION.SDK_INT > 13) ? (char) 0 : (char) 3) == 3) {
            softkeyButtonLayoutLut[5][0] = 0;
            softkeyButtonLayoutLut[6][1] = 0;
        }
    }

    private void drawClockDisplay(IkarCanvas canvas, float clockOriginX, float clockOriginY) {
        if (clockCalendarScratch == null) {
            clockCalendarScratch = Calendar.getInstance();
        }
        Calendar calendar = clockCalendarScratch;
        long nowMs = System.currentTimeMillis();
        if (nowMs < clockMinuteStartMs || clockMinuteEndMs <= nowMs) {
            calendar.setTimeInMillis(nowMs);
            long minuteStartMs = (nowMs - (calendar.get(13) * 1000)) - calendar.get(14);
            clockMinuteStartMs = minuteStartMs;
            clockMinuteEndMs = minuteStartMs + 60000;
        }
        int hourOfDay = calendar.get(11);
        int minuteOfHour = calendar.get(12);
        String timeFormatSetting = Settings.System.getString(this.app.getContentResolver(), "time_12_24");
        if (timeFormatSetting == null || timeFormatSetting.equals("12")) {
            if (hourOfDay < 12) {
                blitSoftkeySpriteByIndex(canvas, clockOriginX - 81.0f, clockOriginY, 23);
            } else {
                blitSoftkeySpriteByIndex(canvas, clockOriginX - 81.0f, 5.0f + clockOriginY, 24);
            }
            hourOfDay %= 12;
        }
        for (int hourDigitIndex = 0; hourDigitIndex < 2; hourDigitIndex++) {
            blitSoftkeySpriteByIndex(canvas, ((clockOriginX - 63.0f) + 2.0f) - (hourDigitIndex * 9), clockOriginY, (hourOfDay % 10) + 25);
            hourOfDay /= 10;
            if (hourOfDay <= 0) {
                break;
            }
        }
        blitSoftkeySpriteByIndex(canvas, (clockOriginX - 54.0f) + 2.0f, clockOriginY, 35);
        int minuteRemainder = minuteOfHour;
        for (int minuteDigitIndex = 0; minuteDigitIndex < 2; minuteDigitIndex++) {
            blitSoftkeySpriteByIndex(canvas, ((clockOriginX - 40.0f) + 2.0f) - (minuteDigitIndex * 9), clockOriginY, (minuteRemainder % 10) + 25);
            minuteRemainder /= 10;
        }
    }

    private static void blitSoftkeySprite(IkarCanvas canvas, float destX, float destY, float destWidth, float destHeight, int spriteLutIndex) {
        int[] spriteEntry = softkeySpriteLut[spriteLutIndex];
        int sheetIndex = spriteEntry[UiSpriteLut.SHEET];
        IkarBitmap sheetBitmap = softkeyBitmapSheets[sheetIndex];
        float sheetScale = sheetBitmap.getLogicWidth() / (float) softkeySheetWidths[sheetIndex];
        canvas.drawBitmapScaled(
                sheetBitmap,
                spriteEntry[UiSpriteLut.OFFSET_X] + destX,
                spriteEntry[UiSpriteLut.OFFSET_Y] + destY,
                destWidth,
                destHeight,
                (int) ((spriteEntry[UiSpriteLut.SRC_X] * sheetScale) + 0.5f),
                (int) ((spriteEntry[UiSpriteLut.SRC_Y] * sheetScale) + 0.5f),
                (int) ((spriteEntry[UiSpriteLut.WIDTH] * sheetScale) + 0.5f),
                (int) ((spriteEntry[UiSpriteLut.HEIGHT] * sheetScale) + 0.5f));
    }

    private static void blitSoftkeySpriteByIndex(IkarCanvas canvas, float destX, float destY, int spriteLutIndex) {
        int[] spriteEntry = softkeySpriteLut[spriteLutIndex];
        blitSoftkeySprite(canvas, destX, destY, spriteEntry[UiSpriteLut.WIDTH], spriteEntry[UiSpriteLut.HEIGHT], spriteLutIndex);
    }

    private void layoutSoftkeyButton(IkarCanvas canvas, int layoutX, int layoutY, int softkeySlotIndex) {
        layoutSoftkeyButtonInternal(canvas, layoutX, layoutY, softkeySlotIndex, 0, true);
    }

    private void layoutSoftkeyButtonWithCell(IkarCanvas canvas, int layoutX, int layoutY, int softkeySlotIndex, int componentCellIndex) {
        layoutSoftkeyButtonInternal(canvas, layoutX, layoutY, softkeySlotIndex, componentCellIndex, true);
    }

    private void layoutSoftkeyButtonInternal(IkarCanvas canvas, int layoutX, int layoutY, int softkeySlotIndex, int componentCellIndex, boolean drawActiveSoftkey) {
        int[] slotLayout = softkeyButtonLayoutLut[softkeySlotIndex];
        int[] baseSpriteEntry = softkeySpriteLut[slotLayout[SOFTKEY_SLOT_BASE_SPRITE]];
        int baseSpriteLutIndex = slotLayout[SOFTKEY_SLOT_BASE_SPRITE];
        int savedTranslateX = 0;
        int savedTranslateY = 0;
        if (canvas != null) {
            savedTranslateX = canvas.getTranslateX();
            savedTranslateY = canvas.getTranslateY();
            layoutX += savedTranslateX;
            layoutY += savedTranslateY;
            canvas.setTranslate(0, 0);
        }
        int canvasTranslateY = savedTranslateY;
        int canvasTranslateX = savedTranslateX;
        try {
            if (canvas != null) {
                switch (softkeySlotIndex) {
                    case 3:
                    case 4:
                    case 5:
                    case 6:
                    case 7:
                        if (drawActiveSoftkey && isComponentKindActive(softkeySlotIndex) && slotLayout[SOFTKEY_SLOT_PRESSED_SPRITE] != -1) {
                            blitSoftkeySpriteByIndex(canvas, layoutX, layoutY, slotLayout[SOFTKEY_SLOT_PRESSED_SPRITE]);
                            break;
                        }
                        break;
                    default:
                        if (!drawActiveSoftkey) {
                            if (((softkeySlotIndex != 2 && softkeySlotIndex != 8 && softkeySlotIndex != 9 && softkeySlotIndex != 10 && softkeySlotIndex != 11) || this.softkeyBarLayoutMode != 0) && slotLayout[SOFTKEY_SLOT_ALT_SPRITE] != -1) {
                                blitSoftkeySpriteByIndex(canvas, layoutX, layoutY, slotLayout[SOFTKEY_SLOT_ALT_SPRITE]);
                                break;
                            }
                        } else {
                            blitSoftkeySpriteByIndex(canvas, layoutX, layoutY, baseSpriteLutIndex);
                            if (isComponentKindActive(softkeySlotIndex) && slotLayout[SOFTKEY_SLOT_PRESSED_SPRITE] != -1) {
                                blitSoftkeySpriteByIndex(canvas, layoutX, layoutY, slotLayout[SOFTKEY_SLOT_PRESSED_SPRITE]);
                            }
                            String softkeyLabelText = (softkeySlotIndex == 0 || softkeySlotIndex == 2) ? this.surfaceHolder.getSoftkeyLeftLabel() : softkeySlotIndex == 1 ? this.surfaceHolder.getSoftkeyRightLabel() : softkeySlotIndex == 8 ? "debug" : softkeySlotIndex == 9 ? "skip" : softkeySlotIndex == 10 ? "dialog" : softkeySlotIndex == 11 ? "hittest" : null;
                            if (softkeySlotIndex == 12) {
                                blitSoftkeySpriteByIndex(canvas, layoutX + 26, layoutY + 4, 19);
                            } else if (softkeySlotIndex == 13) {
                                blitSoftkeySpriteByIndex(canvas, layoutX + 26, layoutY + 4, 20);
                            }
                            if (softkeyLabelText != null) {
                                int labelDrawX = (((baseSpriteEntry[UiSpriteLut.WIDTH] + baseSpriteEntry[UiSpriteLut.OFFSET_X]) / 2) + layoutX) - 1;
                                int labelDrawY = (((baseSpriteEntry[UiSpriteLut.HEIGHT] + baseSpriteEntry[UiSpriteLut.OFFSET_Y]) / 2) + layoutY) - 1;
                                if (softkeySlotIndex == 2) {
                                    boolean savedVolumeKeyPassthrough = this.surfaceHolder.getAllowVolumeKeyPassthrough();
                                    this.surfaceHolder.setAllowVolumeKeyPassthrough(true);
                                    blitSoftkeySpriteByIndex(canvas, labelDrawX - 27, labelDrawY - 10, 16);
                                    this.surfaceHolder.setAllowVolumeKeyPassthrough(savedVolumeKeyPassthrough);
                                    labelDrawX += 12;
                                }
                                canvas.setDrawColorRgb(0, 0, 0);
                                canvas.drawTextAligned(UiStringTable.lookupSoftkey(softkeyLabelText), labelDrawX, labelDrawY, 34);
                                break;
                            }
                        }
                        break;
                }
            }
            if (drawActiveSoftkey && slotLayout[SOFTKEY_SLOT_PRESSED_SPRITE] != -1) {
                int[] hitSpriteEntry = softkeySpriteLut[slotLayout[SOFTKEY_SLOT_PRESSED_SPRITE]];
                int hitWidth = ((hitSpriteEntry[UiSpriteLut.WIDTH] + slotLayout[SOFTKEY_SLOT_HIT_LEFT]) + slotLayout[SOFTKEY_SLOT_HIT_RIGHT]) - hitSpriteEntry[UiSpriteLut.OFFSET_X];
                int hitHeight = ((hitSpriteEntry[UiSpriteLut.HEIGHT] + slotLayout[SOFTKEY_SLOT_HIT_TOP]) + slotLayout[SOFTKEY_SLOT_HIT_BOTTOM]) - hitSpriteEntry[UiSpriteLut.OFFSET_Y];
                int hitLayoutX = hitSpriteEntry[UiSpriteLut.OFFSET_X] + (layoutX - slotLayout[SOFTKEY_SLOT_HIT_LEFT]);
                int hitLayoutY = (layoutY - slotLayout[SOFTKEY_SLOT_HIT_TOP]) + hitSpriteEntry[UiSpriteLut.OFFSET_Y];
                WidgetHitStyle softkeyHitStyle = (softkeySlotIndex == 3 || softkeySlotIndex == 4 || softkeySlotIndex == 5 || softkeySlotIndex == 6 || softkeySlotIndex == 10) ? WidgetHitStyle.withStyleFlags(1) : null;
                if (softkeySlotIndex == 9 && this.softkeyBarLayoutMode == 0) {
                    softkeyHitStyle = WidgetHitStyle.withStyleFlags(1);
                }
                String softkeyRightLabel = this.surfaceHolder.getSoftkeyRightLabel();
                IkarScene activeScene = GameTickLoop.getInstance().getActiveScene();
                if (this.softkeyBarLayoutMode == 2 && softkeySlotIndex == 1 && softkeyRightLabel.equals(GameRuntime.softkeyLabels[3]) && (activeScene.getSceneKindId() == 4 || activeScene.getSceneKindId() == 3)) {
                    hitLayoutX -= 10;
                    hitWidth += 10;
                    hitLayoutY -= 30;
                    hitHeight += 30;
                }
                if (softkeySlotIndex == 1 && softkeyRightLabel.equals(GameRuntime.softkeyLabels[3]) && activeScene.getSceneKindId() == 5) {
                    hitLayoutX += 30;
                    hitWidth -= 30;
                }
                UiWidget softkeyWidget = addLayoutComponent(softkeySlotIndex, hitLayoutX, hitLayoutY, hitWidth, hitHeight, componentCellIndex, softkeyHitStyle);
                if (softkeyWidget != null) {
                    softkeyWidget.setHitTestPoint(layoutX, layoutY);
                }
                SoftkeyBarSlot softkeySlot = SoftkeyBarSlot.fromId(softkeySlotIndex);
                if (softkeySlot != null) {
                    switch (softkeySlot) {
                        case DPAD_UP:
                            this.softkeyLeftComponent = softkeyWidget;
                            break;
                        case DPAD_RIGHT:
                            this.softkeyCenterComponent = softkeyWidget;
                            break;
                        case DPAD_LEFT:
                            this.softkeyRightComponent = softkeyWidget;
                            break;
                        case DPAD_DOWN:
                            this.softkeySecondaryComponent = softkeyWidget;
                            break;
                    }
                }
            }
        } finally {
            if (canvas != null) {
                canvas.setTranslate(canvasTranslateX, canvasTranslateY);
            }
        }
    }

    public static void loadFromSystemArchive(JarInflater jarInflater) {
        try {
            softkeyBitmapSheets = new IkarBitmap[SOFTKEY_ASSET_FILES.length];
            for (int assetIndex = 0; assetIndex < softkeyBitmapSheets.length; assetIndex++) {
                softkeyBitmapSheets[assetIndex] = IkarBitmap.decodeFromBytes(jarInflater.readEntryBytes(SOFTKEY_ASSET_FILES[assetIndex]));
            }
            int sheet0WidthPx = softkeyBitmapSheets[0].getLogicWidth();
            if (sheet0WidthPx != 384 && sheet0WidthPx != 512 && sheet0WidthPx != 768) {
                softkeySheetWidths[0] = 484;
                softkeySheetWidths[1] = 405;
            }
        } catch (Exception e) {
        }
    }

    private void drawBatteryIcon(IkarCanvas canvas, float iconX, float iconY) {
        if (this.app.isBatteryCharging()) {
            blitSoftkeySpriteByIndex(canvas, iconX, iconY, 50);
        } else {
            blitSoftkeySpriteByIndex(canvas, iconX, iconY, ((this.app.getBatteryLevelPercent() * 14) / 100) + 36);
        }
    }

    public static SystemUiBar getInstance() {
        if (instance == null) {
            instance = new SystemUiBar();
        }
        return instance;
    }

    @Override
    public final synchronized void ingestMotionEvent(MotionEvent motionEvent) {
        boolean matchedVirtualDpadHit = false;
        synchronized (this) {
            super.ingestMotionEvent(motionEvent);
            float layoutScale = this.layoutScalePercent / 100.0f;
            int motionAction = motionEvent.getAction();
            float pointerX = motionEvent.getX();
            float pointerY = motionEvent.getY() - 18.0f;
            IkarScene activeScene = GameTickLoop.getInstance().getActiveScene();
            if (activeScene.getSceneKindId() == 4 && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_MESSAGE && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_RELEASE_MESSAGE && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_TRAINING_RESULT && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_TRAINING_POINTS && ((GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_CONVENTION || GameSimulation.booth.subScreenPhase != 1) && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_YEAR_STATS && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_STAFF_GALLERY_BROWSE && (GameSimulation.screenNav.screenId > ScreenNavigationState.SCREEN_OFFICE || GameSimulation.screenNav.pauseOverlayFlag == 1))) {
                GameScreenLayer gameScreenLayer = (GameScreenLayer) activeScene;
                if (motionAction == 1 || motionAction == 3) {
                    try {
                        float hitTestX = pointerX / layoutScale;
                        float hitTestY = pointerY / layoutScale;
                        if (this.softkeyLeftComponent != null && GameSimulation.input.actionCode == GameInputState.INPUT_UP && GeomUtil.hitTestPointInRect(hitTestX, hitTestY, this.softkeyLeftComponent.layoutX, this.softkeyLeftComponent.layoutY, this.softkeyLeftComponent.layoutWidth, this.softkeyLeftComponent.layoutHeight)) {
                            matchedVirtualDpadHit = true;
                        }
                        if (this.softkeySecondaryComponent != null && GameSimulation.input.actionCode == GameInputState.INPUT_DOWN && GeomUtil.hitTestPointInRect(hitTestX, hitTestY, this.softkeySecondaryComponent.layoutX, this.softkeySecondaryComponent.layoutY, this.softkeySecondaryComponent.layoutWidth, this.softkeySecondaryComponent.layoutHeight)) {
                            matchedVirtualDpadHit = true;
                        }
                        if (this.softkeyCenterComponent != null && GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT && GeomUtil.hitTestPointInRect(hitTestX, hitTestY, this.softkeyCenterComponent.layoutX, this.softkeyCenterComponent.layoutY, this.softkeyCenterComponent.layoutWidth, this.softkeyCenterComponent.layoutHeight)) {
                            matchedVirtualDpadHit = true;
                        }
                        if ((this.softkeyRightComponent != null && GameSimulation.input.actionCode == GameInputState.INPUT_LEFT && GeomUtil.hitTestPointInRect(hitTestX, hitTestY, (float) this.softkeyRightComponent.layoutX, (float) this.softkeyRightComponent.layoutY, (float) this.softkeyRightComponent.layoutWidth, (float) this.softkeyRightComponent.layoutHeight)) ? true : matchedVirtualDpadHit) {
                            GameSimulation.input.actionCode = GameInputState.INPUT_NONE;
                            GameSimulation.input.holdTickCount = 0;
                            GameSimulation.input.keyDownFlag = 0;
                            GameSimulation.input.repeatEventsPending = 0;
                            gameScreenLayer.handleScreenInput();
                            gameScreenLayer.resetKeyStateNextFrame = true;
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    @Override
    protected final void dispatchTouchEvent(TouchEvent touchEvent) {
        UiWidget hitWidget = touchEvent.touchHitComponent;
        int componentKindId = touchEvent.touchHitComponent.componentKindId;
        int touchEventType = touchEvent.touchEventType;
        switch (componentKindId) {
            case 2:
                TouchEvent.TouchEventType panelTouchType = TouchEvent.TouchEventType.fromId(touchEventType);
                if (panelTouchType == TouchEvent.TouchEventType.CLICK) {
                    this.surfaceHolder.keyTap(hitWidget.componentCellIndex);
                }
                GameTickLoop tickLoop = GameTickLoop.getInstance();
                IkarScene activeScene = tickLoop.getActiveScene();
                if (panelTouchType == TouchEvent.TouchEventType.DOWN) {
                    this.centerSoftkeyHoldStartMs = System.currentTimeMillis();
                }
                if (panelTouchType == TouchEvent.TouchEventType.ON && this.centerSoftkeyHoldStartMs > 0 && isComponentKindActive(componentKindId) && activeScene.getSceneKindId() == IkarScene.SceneKind.TITLE_OFFICE.id && System.currentTimeMillis() - this.centerSoftkeyHoldStartMs > 5000) {
                    this.centerSoftkeyHoldStartMs = 0L;
                }
                if (panelTouchType == TouchEvent.TouchEventType.CANCEL || panelTouchType == TouchEvent.TouchEventType.LOST) {
                    this.centerSoftkeyHoldStartMs = 0L;
                    break;
                }
                break;
            case 3:
            case 4:
            case 5:
            case 6:
                TouchEvent.TouchEventType dpadTouchType = TouchEvent.TouchEventType.fromId(touchEventType);
                if (dpadTouchType == TouchEvent.TouchEventType.DOWN) {
                    this.surfaceHolder.keyDown(hitWidget.componentCellIndex);
                }
                if (dpadTouchType == TouchEvent.TouchEventType.LOST || dpadTouchType == TouchEvent.TouchEventType.CANCEL) {
                    this.surfaceHolder.keyUp(hitWidget.componentCellIndex);
                    break;
                }
                break;
            case 7:
            case 8:
            default:
                if (touchEventType == 5) {
                    this.surfaceHolder.keyTap(hitWidget.componentCellIndex);
                    break;
                }
                break;
            case 9:
                if (touchEventType == 0 || (touchEventType == 13 && !this.surfaceHolder.isKeyHeld(hitWidget.componentCellIndex) && isComponentKindActive(componentKindId))) {
                    this.surfaceHolder.keyDown(hitWidget.componentCellIndex);
                }
                if (touchEventType == 6 || touchEventType == 10) {
                    this.surfaceHolder.keyUp(hitWidget.componentCellIndex);
                    break;
                }
                break;
            case 10:
                if (touchEventType == 0 || (touchEventType == 13 && !this.surfaceHolder.isKeyHeld(hitWidget.componentCellIndex) && isComponentKindActive(componentKindId))) {
                    this.surfaceHolder.keyDown(hitWidget.componentCellIndex);
                }
                if (touchEventType == 6 || touchEventType == 10) {
                    this.surfaceHolder.keyUp(hitWidget.componentCellIndex);
                    break;
                }
                break;
            case 11:
                if (touchEventType == 5) {
                    this.showSystemBar = !this.showSystemBar;
                    break;
                }
                break;
            case 12:
            case 13:
                if (touchEventType == 5) {
                    GameRuntime gameRuntime = GameRuntime.getRuntime();
                    int layoutMode = componentKindId == 12 ? 0 : 1;
                    this.softkeyBarLayoutMode = layoutMode;
                    gameRuntime.activeSaveSlot.saveSlotIntFields[13] = layoutMode;
                    try {
                        gameRuntime.saveGame();
                        break;
                    } catch (Exception e) {
                        break;
                    }
                }
                break;
        }
        if (touchEventType != 5 || hitWidget.hitTestX == Integer.MAX_VALUE || softkeyButtonLayoutLut[componentKindId][SOFTKEY_SLOT_PRESSED_SPRITE] == -1 || componentKindId == 12 || componentKindId == 13) {
            return;
        }
        int[] pressedSpriteEntry = softkeySpriteLut[softkeyButtonLayoutLut[componentKindId][SOFTKEY_SLOT_PRESSED_SPRITE]];
        int pressedSheetIndex = pressedSpriteEntry[UiSpriteLut.SHEET];
        float sheetScale = softkeyBitmapSheets[pressedSheetIndex].getLogicWidth() / (float) softkeySheetWidths[pressedSheetIndex];
        this.scriptRuntime.spawnButtonRipple(this, hitWidget.hitTestX + pressedSpriteEntry[UiSpriteLut.OFFSET_X], pressedSpriteEntry[UiSpriteLut.OFFSET_Y] + hitWidget.hitTestY, hitWidget, new Object[]{softkeyBitmapSheets[pressedSheetIndex], new float[]{pressedSpriteEntry[UiSpriteLut.WIDTH], pressedSpriteEntry[UiSpriteLut.HEIGHT], pressedSpriteEntry[UiSpriteLut.SRC_X] * sheetScale, pressedSpriteEntry[UiSpriteLut.SRC_Y] * sheetScale, pressedSpriteEntry[UiSpriteLut.WIDTH] * sheetScale, sheetScale * pressedSpriteEntry[UiSpriteLut.HEIGHT]}});
    }

    private int getSoftkeyBarContentTranslateY(int logicHeightPx, int bottomPaddingPx) {
        if (getContentY() > 0) {
            return 0;
        }
        return logicHeightPx - bottomPaddingPx;
    }

    private int getSoftkeyExpandButtonY(int logicHeightPx, int bottomPaddingPx) {
        if (getContentY() > 0) {
            return logicHeightPx - 28;
        }
        return bottomPaddingPx - 28;
    }

    @Override
    public final void drawLayer(IkarCanvas canvas) {
        long systemBarStartNs = System.nanoTime();
        GameDataArchive gameDataArchive = UiLayerCoordinator.gameDataArchive;
        GameTickLoop tickLoop = GameTickLoop.getInstance();
        IkarFontContext savedFontContext = canvas.copyFontContext();
        try {
            canvas.setViewportRect(getContentX(), getContentY(), getContentWidth(), getContentHeight());
            canvas.setLayoutScalePercent(getLayoutScalePercent());
            canvas.setFontContext(this.glyphRenderer);
            String softkeyLeftLabel = this.surfaceHolder.getSoftkeyLeftLabel();
            boolean isSiteSoftkeyLabel = false;
            for (int siteLabelIndex = 0; siteLabelIndex < SITE_SOFTKEY_LABELS.length; siteLabelIndex++) {
                if (SITE_SOFTKEY_LABELS[siteLabelIndex].equalsIgnoreCase(softkeyLeftLabel)) {
                    isSiteSoftkeyLabel = true;
                    break;
                }
            }
            int logicWidthPx = (getContentWidth() * 100) / getLayoutScalePercent();
            int logicHeightPx = (getContentHeight() * 100) / getLayoutScalePercent();
            int contentGapAbovePx = ((gameDataArchive.getContentY() - getContentY()) * 100) / getLayoutScalePercent();
            int bottomPaddingPx = (((getContentY() + getContentHeight()) - (gameDataArchive.getContentY() + gameDataArchive.getContentHeight())) * 100) / getLayoutScalePercent();
            int barContentTranslateY = getSoftkeyBarContentTranslateY(logicHeightPx, bottomPaddingPx);
            int expandButtonY = getSoftkeyExpandButtonY(logicHeightPx, bottomPaddingPx);
            if (contentGapAbovePx > 0) {
                if (UiLayerCoordinator.isOfficeCompactLayoutActive()) {
                    canvas.setDrawColorRgb(0, 0, 0);
                    canvas.fillRect(0.0f, 0.0f, logicWidthPx, contentGapAbovePx);
                } else {
                int topDividerSpriteHeight = softkeySpriteLut[2][UiSpriteLut.HEIGHT];
                if (topDividerSpriteHeight <= contentGapAbovePx) {
                    blitSoftkeySprite(canvas, 0.0f, 0.0f, softkeySpriteLut[2][UiSpriteLut.WIDTH], contentGapAbovePx, 2);
                } else {
                    blitSoftkeySprite(canvas, 0.0f, contentGapAbovePx - topDividerSpriteHeight, softkeySpriteLut[2][UiSpriteLut.WIDTH], topDividerSpriteHeight, 2);
                }
                }
            }
            if (this.softkeyBarLayoutMode == 0) {
                canvas.setTranslate(0, barContentTranslateY);
                blitSoftkeySpriteByIndex(canvas, 0.0f, 0.0f, 0);
                layoutSoftkeyButtonWithCell(canvas, 104, 0, 3, 131072);
                layoutSoftkeyButtonWithCell(canvas, 106, 107, 4, 524288);
                layoutSoftkeyButtonWithCell(canvas, 79, 27, 5, 65536);
                layoutSoftkeyButtonWithCell(canvas, 186, 25, 6, 262144);
                layoutSoftkeyButtonWithCell(canvas, 121, 41, 7, 1048576);
                if (isSiteSoftkeyLabel) {
                    layoutSoftkeyButtonWithCell(canvas, 5, 7, 2, 2097152);
                    layoutSoftkeyButtonInternal(canvas, 243, 7, 1, 4194304, this.surfaceHolder.getSoftkeyRightLabel().length() > 0);
                    if (UiStringTable.isJapaneseLocale()) {
                        blitSoftkeySpriteByIndex(canvas, 15.0f, 48.0f, 17);
                    } else {
                        blitSoftkeySpriteByIndex(canvas, 15.0f, 48.0f, 18);
                    }
                } else {
                    layoutSoftkeyButtonInternal(canvas, 5, 7, 0, 2097152, this.surfaceHolder.getSoftkeyLeftLabel().length() > 0);
                    layoutSoftkeyButtonInternal(canvas, 243, 7, 1, 4194304, this.surfaceHolder.getSoftkeyRightLabel().length() > 0);
                }
                drawClockDisplay(canvas, 320.0f, 143.0f);
                drawBatteryIcon(canvas, 292.0f, 142.0f);
                layoutSoftkeyButton(canvas, 5, expandButtonY, 13);
            } else if (this.softkeyBarLayoutMode == 1) {
                canvas.setTranslate(0, barContentTranslateY);
                if (getContentY() > 0) {
                    blitSoftkeySprite(canvas, 0.0f, 0.0f, logicWidthPx, softkeySpriteLut[3][UiSpriteLut.HEIGHT], 3);
                } else if (bottomPaddingPx > 0) {
                    if (UiLayerCoordinator.isOfficeCompactLayoutActive()) {
                        canvas.setDrawColorRgb(0, 0, 0);
                        canvas.fillRect(0.0f, logicHeightPx - bottomPaddingPx, logicWidthPx, bottomPaddingPx);
                    } else {
                    int compactBarSpriteHeight = softkeySpriteLut[3][UiSpriteLut.HEIGHT];
                    if (compactBarSpriteHeight <= bottomPaddingPx) {
                        blitSoftkeySprite(canvas, 0.0f, 0.0f, softkeySpriteLut[3][UiSpriteLut.WIDTH], bottomPaddingPx, 3);
                    } else {
                        blitSoftkeySprite(canvas, 0.0f, 0.0f, softkeySpriteLut[3][UiSpriteLut.WIDTH], compactBarSpriteHeight, 3);
                    }
                    }
                }
                if (isSiteSoftkeyLabel) {
                    layoutSoftkeyButtonWithCell(canvas, 5, 7, 2, 2097152);
                    layoutSoftkeyButtonInternal(canvas, 243, 7, 1, 4194304, this.surfaceHolder.getSoftkeyRightLabel().length() > 0);
                    if (UiStringTable.isJapaneseLocale()) {
                        blitSoftkeySpriteByIndex(canvas, 15.0f, 48.0f, 17);
                    } else {
                        blitSoftkeySpriteByIndex(canvas, 15.0f, 48.0f, 18);
                    }
                } else {
                    layoutSoftkeyButtonInternal(canvas, 5, 7, 0, 2097152, this.surfaceHolder.getSoftkeyLeftLabel().length() > 0);
                    layoutSoftkeyButtonInternal(canvas, 243, 7, 1, 4194304, this.surfaceHolder.getSoftkeyRightLabel().length() > 0);
                }
                if (this.app.getDisplayHeightPx() - ((gameDataArchive.getLayoutScalePercent() * 240) / 100) >= (getLayoutScalePercent() * 160) / 100) {
                    layoutSoftkeyButton(canvas, 122, expandButtonY, 12);
                }
            } else if (this.softkeyBarLayoutMode == 2) {
                int compactBarOriginX = logicWidthPx - 85;
                int compactBarOriginY = logicHeightPx - 46;
                blitSoftkeySpriteByIndex(canvas, 0.0f, compactBarOriginY, 21);
                blitSoftkeySpriteByIndex(canvas, compactBarOriginX, compactBarOriginY, 22);
                int compactSoftkeyX = compactBarOriginX + 9;
                int compactSoftkeyY = compactBarOriginY + 7;
                if (isSiteSoftkeyLabel) {
                    layoutSoftkeyButtonWithCell(canvas, 3, compactSoftkeyY, 2, 2097152);
                    layoutSoftkeyButtonInternal(canvas, compactSoftkeyX, compactSoftkeyY, 1, 4194304, this.surfaceHolder.getSoftkeyRightLabel().length() > 0);
                    if (UiStringTable.isJapaneseLocale()) {
                        blitSoftkeySpriteByIndex(canvas, 13.0f, compactSoftkeyY - 20, 17);
                    } else {
                        blitSoftkeySpriteByIndex(canvas, 13.0f, compactSoftkeyY - 20, 18);
                    }
                } else {
                    layoutSoftkeyButtonInternal(canvas, 3, compactSoftkeyY, 0, 2097152, this.surfaceHolder.getSoftkeyLeftLabel().length() > 0);
                    layoutSoftkeyButtonInternal(canvas, compactSoftkeyX, compactSoftkeyY, 1, 4194304, this.surfaceHolder.getSoftkeyRightLabel().length() > 0);
                }
                if (tickLoop.getActiveScene().getSceneKindId() == 4 && GameScreenLayer.isPauseOverlayOpen()) {
                    drawClockDisplay(canvas, logicWidthPx + 2, (compactSoftkeyY - 20) + 1);
                    drawBatteryIcon(canvas, (logicWidthPx + 2) - 28, compactSoftkeyY - 20);
                }
            }
        } catch (Exception e) {
        } finally {
            canvas.setLayoutScalePercent(100);
            canvas.resetViewport();
            canvas.setFontContext(savedFontContext);
            RdgsPerf.addSystemBarMs((System.nanoTime() - systemBarStartNs) / 1_000_000L);
        }
    }

    @Override
    public final boolean shouldClearDrawListOnSceneTransition() {
        return false;
    }

    @Override
    public final void onOrientationAnimBegin() {
    }

    public final void setSoftkeyBarLayoutMode(int layoutMode) {
        this.softkeyBarLayoutMode = layoutMode;
    }

    public final int getSoftkeyBarLayoutMode() {
        return this.softkeyBarLayoutMode;
    }
}
