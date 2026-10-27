package game;

import java.util.Vector;
import ikar.android.scene.IkarScene;
import uilayer.UiWidget;
import uilayer.TouchEvent;
import uilayer.WidgetHitStyle;
import kui.IkarCanvas;
import kui.IkarBitmap;
import kui.IApplication;
import kui.SoundPlayer;
import kui.IkarSurfaceView;
import ikar.android.util.UiStringTable;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.IntBitUtil;
import ikar.android.boot.IkarBootConfig;
import runtime.GameRuntime;
import gameui.SystemUiBar;
import gameui.GameDataArchive;

public final class GameScreenLayer extends IkarGameScene {

    private static final int[][] softkeyLabelIndicesByMode = {new int[]{0, 3, 13}, new int[]{0, 0, 13}, new int[]{0, 0, 13}, new int[]{0, 3, 0}};

    private static final int FORM_FIELD_SELECTED_BUTTON = 2 << 16;

    private static final int FORM_FIELD_OFFICE_SPEED = 7 << 16;

    private static final int FORM_FIELD_CONFIRM_DIALOG = 12 << 16;

    private static final int FORM_FIELD_MENU_PICKER = 13 << 16;

    private static final int FORM_FIELD_MENU_LIST_ROW = 14 << 16;

    private static final int FORM_FIELD_MENU_PICKER_AND_ROW = 15 << 16;

    private static final int FORM_FIELD_DEV_STAFF_ASSIGN_SCROLL = 16 << 16;

    private static final int FORM_FIELD_MESSAGE_PORTRAIT = 17 << 16;

    private static final int FORM_FIELD_SCREEN_ID = 18 << 16;

    private static final int FORM_FIELD_PAUSE_MENU_CURSOR = 19 << 16;

    private static final int FORM_FIELD_PROJECT_BANNER_READY = 20 << 16;

    private static final int FORM_FIELD_SOUND_VOLUME_BGM = 21 << 16;

    private static final int FORM_FIELD_SOUND_VOLUME_SE = 22 << 16;

    private static final int FORM_FIELD_VOLUME_KEY_PASSTHROUGH = 23 << 16;

    public int uiLayerMode;

    public boolean skipRenderThisFrame;

    public int selectedButtonIndex;

    public int dialogResultAction;

    public int uiLayerSnapshotField;

    public int[] dialogFrameAnimState;

    public int sceneLoadProgress;

    public int confirmedButtonIndex;

    public int inputDelayTicks;

    public long lastKeyTimeMs;

    public int previousKeyMask;

    public boolean resetKeyStateNextFrame;

    private int dialogInitPhase;

    private int viewportClipEnabled;

    int dialogClosePhase;

    private int dialogListCursor;

    String[] buttonLabels;

    private String messageText;

    int dialogScrollOffset;

    int dialogListFocus;

    private ConventionScreenInputHandler conventionScreenInputHandler;

    private EducationShopScreenInputHandler educationShopScreenInputHandler;

    private DebugWindowScreenInputHandler debugWindowScreenInputHandler;
    private DevelopDebugMenuInputHandler developDebugMenuInputHandler;

    private TitleHubScreenInputHandler titleHubScreenInputHandler;
    private StaffMenuScreenInputHandler staffMenuScreenInputHandler;

    public GameScreenLayer() {
        super(4);
        this.sceneLoadProgress = -1;
        this.confirmedButtonIndex = -1;
        this.resetKeyStateNextFrame = false;
        this.dialogListFocus = -1;
        this.skipRenderThisFrame = true;
    }

    public GameScreenLayer(int uiLayerMode) {
        super(4);
        this.sceneLoadProgress = -1;
        this.confirmedButtonIndex = -1;
        this.resetKeyStateNextFrame = false;
        this.dialogListFocus = -1;
        this.uiLayerMode = uiLayerMode;
        this.selectedButtonIndex = 0;
        this.skipRenderThisFrame = true;
    }

    public static GameScreenLayer createMessageDialog(String messageText) {
        return createConfirmDialog(messageText, "");
    }

    private static final int[][] RELEASE_CUTSCENE_STAFF_SINGLE = {
        {20, 0, 35},
        {55, 35, 62},
        {117, 97, 64},
        {181, 161, 39},
    };

    private static final int[][] RELEASE_CUTSCENE_STAFF_CONTEST = {
        {20, 0, 47},
        {67, 47, 50},
        {117, 97, 53},
        {170, 150, 47},
    };

    private void drawGameOverSequence(IkarCanvas canvas, int releaseCutsceneOfficeBgIndex) {
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 20, 72, 0, 0, 200, 80);
        canvas.setClipFromViewportAndDraw(20.0f, 72.0f, 200.0f, 80.0f);
        switch (releaseCutsceneOfficeBgIndex) {
            case 0:
                drawReleaseCutsceneSingleRelease(canvas);
                break;
            case 1:
                drawReleaseCutsceneContest(canvas);
                break;
            case 2:
                drawReleaseCutsceneReviewBanner(canvas);
                break;
            default:
                break;
        }
        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
    }

    private void drawReleaseCutsceneSingleRelease(IkarCanvas canvas) {
        GameSimulation.releaseCutscene.releaseCutsceneDropOffset += GameSimulation.releaseCutscene.releaseCutsceneDropVelocity;
        GameSimulation.releaseCutscene.releaseCutsceneDropVelocity += 3;
        if (GameSimulation.releaseCutscene.releaseCutsceneDropOffset >= 0) {
            GameSimulation.releaseCutscene.releaseCutsceneDropVelocity = -40;
            GameSimulation.releaseCutscene.releaseCutsceneDropOffset = 0;
        }
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 80,
            (GameSimulation.releaseCutscene.releaseCutsceneDropOffset / 10) + 117, 153, 126, 44, 35);
        drawReleaseCutsceneBouncingStaff(canvas, RELEASE_CUTSCENE_STAFF_SINGLE, 107);
    }

    private void drawReleaseCutsceneContest(IkarCanvas canvas) {
        int leadStaffBounceY = releaseCutsceneStaffBounceOffsetY(0);
        drawReleaseCutsceneBouncingStaff(canvas, RELEASE_CUTSCENE_STAFF_CONTEST, 111);
        int tearY = leadStaffBounceY + 138;
        int tearYAlt = leadStaffBounceY + 140;
        int drop = GameSimulation.releaseCutscene.releaseCutsceneDropOffset;
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 42, (drop % 30) + tearY, 197, 80, 3, 5);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 42, ((drop + 15) % 30) + tearY, 197, 80, 3, 5);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 36, ((drop + 7) % 30) + tearYAlt, 197, 80, 3, 5);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 36, ((drop + 22) % 30) + tearYAlt, 197, 80, 3, 5);
        GameSimulation.releaseCutscene.releaseCutsceneDropOffset++;
    }

    private void drawReleaseCutsceneReviewBanner(IkarCanvas canvas) {
        if (GameSimulation.releaseCutscene.releaseCutsceneReviewTier == 1) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 48, 115, 0, 80, 200, 16);
        } else if (GameSimulation.releaseCutscene.releaseCutsceneReviewTier == 2) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture, 48, 113, 0, 96, 200, 18);
        }
    }

    private void drawReleaseCutsceneBouncingStaff(IkarCanvas canvas, int[][] staffLayout, int baseY) {
        for (int slotIndex = 0; slotIndex < 4; slotIndex++) {
            int bounceY = releaseCutsceneStaffBounceOffsetY(slotIndex);
            int[] slot = staffLayout[slotIndex];
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.eventPanelTexture,
                slot[0], bounceY + baseY, slot[1], 80, slot[2], 45 - bounceY);
            GameSimulation.releaseCutscene.releaseCutsceneStaffBouncePhase[slotIndex]++;
        }
    }

    private int releaseCutsceneStaffBounceOffsetY(int slotIndex) {
        return GameSimulation.releaseCutscene.staffBounceOffsetY(
                GameSimulation.releaseCutscene.releaseCutsceneStaffBouncePhase[slotIndex]);
    }

    private void drawDialogPanel(IkarCanvas canvas, int panelLeft, int panelTop, int panelRight, int panelBottom) {
        canvas.setDrawColorRgb(255, 255, 255);
        canvas.fillRect(panelLeft, panelTop, panelRight - panelLeft, panelBottom - panelTop);
        canvas.setDrawColorRgb(202, 212, 244);
        canvas.drawRectOutline(panelLeft + 1, panelTop + 1, (panelRight - panelLeft) - 3, (panelBottom - panelTop) - 3);
        canvas.setDrawColorRgb(240, 242, 250);
        canvas.fillRect(panelLeft, panelTop, 4.0f, 4.0f);
        canvas.fillRect(panelRight - 4, panelTop, 4.0f, 4.0f);
        canvas.fillRect(panelRight - 4, panelBottom - 4, 4.0f, 4.0f);
        canvas.fillRect(panelLeft, panelBottom - 4, 4.0f, 4.0f);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, panelLeft, panelTop, 8, 0, 4, 4);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, panelRight - 4, panelTop, 12, 0, 4, 4);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, panelRight - 4, panelBottom - 4, 12, 4, 4, 4);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, panelLeft, panelBottom - 4, 8, 4, 4, 4);
    }

    private void drawScreenTitleBar(IkarCanvas canvas, int barWidth, int barHeight, int yOffset, String titleText) {
        canvas.setDrawColorRgb(70, 84, 79);
        canvas.fillRect((120 - (barWidth / 2)) - 2, ((120 - (barHeight / 2)) - 2) + yOffset, barWidth + 5, (barHeight + 5) - 1);
        canvas.setDrawColorRgb(160, 177, 240);
        canvas.fillRect((120 - (barWidth / 2)) - 1, ((120 - (barHeight / 2)) - 1) + yOffset, barWidth + 2, (barHeight + 2) - 1);
        canvas.setDrawColorRgb(240, 242, 250);
        canvas.fillRect(120 - (barWidth / 2), (120 - (barHeight / 2)) + yOffset, barWidth, barHeight - 1);
        canvas.setDrawColorRgb(146, 173, 213);
        canvas.fillRect(120 - (barWidth / 2), (120 - (barHeight / 2)) + yOffset + 16, barWidth + 1, 1.0f);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 120 - (barWidth / 2), (120 - (barHeight / 2)) + yOffset, 0, 52, barWidth - 2, 16);
        if (barWidth - 1 >= 120) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (120 - (barWidth / 2)) + 120, (120 - (barHeight / 2)) + yOffset, 0, 52, barWidth - 120, 16);
        }
        canvas.setDrawColorRgb(0, 0, 100);
        GameUiDrawUtil.drawUiText(canvas, titleText, 120 - (GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(titleText) / 2), ((120 - (barHeight / 2)) - 1) + yOffset + 15);
        canvas.setDrawColorRgb(0, 0, 0);
    }

    private void registerTitleBarPageNavWidgets(IkarCanvas canvas, int barWidth, int barHeight, int yOffset) {
        int animOffset = (GameSimulation.clock.animTick / 2) % 3;
        int arrowY = (120 - (barHeight / 2)) + yOffset + 4;
        GameDataArchive.createWidgetWithCell(canvas, 1, 30 - animOffset, arrowY, 4, 8, 16);
        GameDataArchive.createWidgetWithCell(canvas, 1, animOffset + 206, arrowY, 4, 8, 18);
    }

    private void drawSoftkeyMenu(IkarCanvas canvas, String[] menuLabels, int menuTopY, int selectedRowIndex, int menuWidthPx) {
        if (shouldSuppressSoftkeyMenuOnDoubleTap()) {
            return;
        }
        int animScale = GameSimulation.softkeyBar.pauseMenu.advanceMenuRowAnim();

        int layoutScale = GameSimulation.softkeyBar.pauseMenu.panelScale;
        int menuPanelHeightPx = (menuLabels.length * 25) + 3;
        int scaledMenuWidth = (layoutScale * menuWidthPx) / 3;
        int scaledPanelHeight = (animScale * menuPanelHeightPx) / 3;
        int innerWidth = ((menuWidthPx - 2) * layoutScale) / 3;
        int innerHeight = ((menuPanelHeightPx - 2) * animScale) / 3;
        int rowWidth = ((menuWidthPx - 2) * animScale) / 3;
        int rowHeight = (animScale * 26) / 3;

        canvas.setDrawColorRgb(72, 76, 79);
        canvas.drawRectOutline(84.0f, menuTopY, scaledMenuWidth, scaledPanelHeight);
        canvas.setDrawColorRgb(135, 147, 156);
        canvas.drawRectOutline(85.0f, menuTopY + 1, innerWidth, innerHeight);

        for (int rowIndex = 0; rowIndex < menuLabels.length; rowIndex++) {
            int rowY = (rowIndex * 25) + menuTopY + 1;
            GameUiDrawUtil.blitSpriteStretch(canvas, GameSimulation.textures.mainUiSpriteSheet, 85, rowY, rowWidth, rowHeight,
                58, 10, (animScale * 73) / 3, (animScale * 20) / 3);
            GameDataArchive.createWidgetWithStyle(canvas, 7, 85, rowY, rowWidth, rowHeight,
                FORM_FIELD_MENU_LIST_ROW | rowIndex,
                WidgetHitStyle.withStyleFlags(8));
        }

        canvas.setDrawColorRgb(159, 189, 255);
        GameUiDrawUtil.blitSpriteStretch(canvas, GameSimulation.textures.mainUiSpriteSheet, 85,
            (selectedRowIndex * 25) + menuTopY + 1, menuWidthPx - 2, 26, 58, 30, 73, 20);
        canvas.setDrawColorRgb(23, 40, 91);
        for (int labelIndex = 0; labelIndex < menuLabels.length; labelIndex++) {
            drawSoftkeyMenuLabel(canvas, menuLabels[labelIndex], menuTopY + (labelIndex * 25) + 20);
        }
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet,
            (menuWidthPx - 75) + ((GameSimulation.clock.animTick / 9) % 2) + 152,
            menuTopY + 1 + (selectedRowIndex * 25) + 4, 66, 0, 16, 10);
    }

    private static final int SOFTKEY_BACK_KEY_MASK = 1048576;

    private boolean shouldSuppressSoftkeyMenuOnDoubleTap() {
        if (!isSoftkeyMenuWidgetProbeScreen()) {
            return false;
        }
        int touchX = this.uiBridge.scrollOffsetX;
        int touchY = this.uiBridge.scrollOffsetY;
        int layoutScale = GameSimulation.softkeyBar.pauseMenu.panelScale;
        int hitRight = (layoutScale * 76) / 3 + 6;
        int rowHeight = (layoutScale * 26) / 3;
        for (int probeIndex = 0; probeIndex < 5; probeIndex++) {
            int widgetRowY = (probeIndex * 25) + 26;
            if (touchX > 6 && touchX < hitRight && touchY > widgetRowY && touchY < widgetRowY + rowHeight) {
                return this.surfaceHolder.wasKeyDoubleTapped(SOFTKEY_BACK_KEY_MASK);
            }
        }
        return false;
    }

    private boolean isSoftkeyMenuWidgetProbeScreen() {
        switch (GameSimulation.screenNav.screenId) {
            case ScreenNavigationState.SCREEN_TITLE_HUB:
            case ScreenNavigationState.SCREEN_PAUSE:
            case ScreenNavigationState.SCREEN_OPTIONS_MENU:
            case ScreenNavigationState.SCREEN_MAIN_MENU:
            case ScreenNavigationState.SCREEN_BOOTH_HUB:
                return true;
            default:
                return false;
        }
    }

    private void drawSoftkeyMenuLabel(IkarCanvas canvas, String label, int textY) {
        if (UiStringTable.isJapaneseLocale()) {
            GameUiDrawUtil.drawUiText(canvas, label, 94, textY);
        } else if (isCompactSoftkeyMenuLabel(label)) {
            GameUiDrawUtil.drawSmallUiTextAligned(canvas, label, 121, textY, -1);
        } else {
            GameUiDrawUtil.drawUiTextAligned(canvas, label, 121, textY, -1);
        }
    }

    private boolean isCompactSoftkeyMenuLabel(String label) {
        return label == GameSimulation.zzData.strings[1774]
            || label == GameSimulation.zzData.strings[1566]
            || label == GameSimulation.zzData.strings[1567];
    }

    private void drawOfficeSubmenu(IkarCanvas canvas) {
        drawDialogPanel(canvas, 18, 85, 220, 195);
        canvas.setClipFromViewportAndDraw(0.0f, 88.0f, 240.0f, 17.0f);
        this.runtime.gameSim.drawStaffPortraitSprite(canvas, 82, 88, 23, 8, 4);
        this.runtime.gameSim.drawStaffPortraitSprite(canvas, 148, 88, 10, 2, 4);
        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
        canvas.setDrawColorRgb(60, 100, 200);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.STAFF_GENDER_MALE), 109, 103);
        GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.STAFF_GENDER_FEMALE), 175, 103);
        canvas.setDrawColorRgb(60, 100, 200);
        if (UiStringTable.isJapaneseLocale()) {
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.JOB_FAIR_AGE_5_12), 32, 119);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.JOB_FAIR_AGE_13_18), 32, 136);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.JOB_FAIR_AGE_19_24), 32, 153);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.JOB_FAIR_AGE_25_40), 32, 170);
            GameUiDrawUtil.drawUiText(canvas, GameSimulation.zzData.str(ZzDataStringId.JOB_FAIR_AGE_41_PLUS), 32, 187);
            return;
        }
        GameUiDrawUtil.drawUiTextAligned(canvas, "Age", 64, 103, 1);
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.str(ZzDataStringId.JOB_FAIR_AGE_5_12), 64, 119, 1);
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.str(ZzDataStringId.JOB_FAIR_AGE_13_18), 64, 136, 1);
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.str(ZzDataStringId.JOB_FAIR_AGE_19_24), 64, 153, 1);
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.str(ZzDataStringId.JOB_FAIR_AGE_25_40), 64, 170, 1);
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.str(ZzDataStringId.JOB_FAIR_AGE_41_PLUS), 64, 187, 1);
    }

    public static GameScreenLayer createConfirmDialog(String messageText, String buttonLabelsText) {
        GameScreenLayer confirmDialogLayer = new GameScreenLayer();
        confirmDialogLayer.uiLayerMode = 0;
        confirmDialogLayer.dialogInitPhase = 0;
        confirmDialogLayer.viewportClipEnabled = 0;
        confirmDialogLayer.selectedButtonIndex = 0;
        confirmDialogLayer.messageText = messageText;
        if (buttonLabelsText.length() == 0) {
            buttonLabelsText = "\u4e86\u89e3";
        }
        confirmDialogLayer.buttonLabels = IkarStringUtil.splitString(buttonLabelsText, "\t", true);
        return confirmDialogLayer;
    }

    private void drawScreensDevPick(IkarCanvas canvas) {
        switch (GameSimulation.screenNav.screenId) {
            case ScreenNavigationState.SCREEN_MESSAGE:
                drawDevPickMessageBox(canvas);
                break;
            case ScreenNavigationState.SCREEN_CONFIRM:
                drawDevPickConfirmDialog(canvas);
                break;
            case ScreenNavigationState.SCREEN_BOOTH:
                drawDevPickBoothScreen(canvas);
                break;
            case ScreenNavigationState.SCREEN_DEV_SETUP:
                drawDevPickDevSetupScreen(canvas);
                break;
            case ScreenNavigationState.SCREEN_PAUSE:
                drawInfoPauseMenu(canvas);
                break;
            default:
                break;
        }
    }

    private void drawDevPickMessageBox(IkarCanvas canvas) {
        DevPickMessageBoxDrawer.draw(canvas, this::drawScreenTitleBar, this::drawDialogPanel, this.runtime.gameSim);
    }

    private void drawDevPickConfirmDialog(IkarCanvas canvas) {
        int confirmDialogKind = GameSimulation.confirm.dialogKind;
        drawScreenTitleBar(canvas, 200, 110, 0, GameSimulation.zzData.str(ZzDataStringId.CONFIRM_DIALOG_TITLE));
        drawDialogPanel(canvas, 26, 90, 213, 148);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        drawConfirmDialogBody(canvas, confirmDialogKind);
        drawConfirmDialogButtons(canvas, confirmDialogKind);
    }

    private void drawConfirmDialogBody(IkarCanvas canvas, int confirmDialogKind) {
        if (confirmDialogKind > 0 && confirmDialogKind < 50) {
            int confirmPairStringBaseIndex = (confirmDialogKind * 2) + 1600;
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[confirmPairStringBaseIndex], 120, 117, -1);
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[confirmPairStringBaseIndex + 1], 120, 133, -1);
            return;
        }
        if (confirmDialogKind >= 50 && confirmDialogKind < 100) {
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[(confirmDialogKind + 1700) - 50], 120, 125, -1);
            return;
        }
        switch (ConfirmDialogKind.fromId(confirmDialogKind)) {
            case EXIT_GAME:
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2006], 120, 126, -1);
                break;
            case LITE_STORE_LINK:
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2007], 120, 117, -1);
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2008], 120, 135, -1);
                break;
            case RETURN_OFFICE:
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2009], 120, 126, -1);
                break;
            case CANCEL_DEV_PROJECT:
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2010], 120, 117, -1);
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2011], 120, 135, -1);
                break;
            case DEV_COMPLETE_EVENT:
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2012], 120, 117, -1);
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2013], 120, 135, -1);
                break;
            case TRIGGER_PHASE_13:
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2014], 120, 117, -1);
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2015], 120, 135, -1);
                break;
            case LITE_NOOP:
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2007], 120, 117, -1);
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2005], 120, 135, -1);
                break;
            case HIRE_STAFF: {
                StaffMember staff = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId];
                GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1094], staff.defaultName), 120, 117, -1);
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2072], 120, 135, -1);
                break;
            }
            case DEV_RELEASE_CONFIRM:
                GameUiDrawUtil.drawUiTextAligned(canvas, IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1095], GameSimulation.devProject.slots[GameSimulation.devProject.activeSlot].title), 120, 117, -1);
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[2016], 120, 133, -1);
                break;
            case UNKNOWN:
            default:
                break;
        }
    }

    private void drawConfirmDialogButtons(IkarCanvas canvas, int confirmDialogKind) {
        if (confirmDialogKind < ConfirmDialogKind.EXIT_GAME.id) {
            canvas.setDrawColor(IkarCanvas.rgbColor(175, 175, 255));
            GameUiDrawUtil.fillUiRect(canvas, 101, 155, 38, 14);
            canvas.setDrawColor(IkarCanvas.rgbColor(0, 0, 0));
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1916], 120, 168, -1);
            GameDataArchive.createWidget(canvas, 2, 0, 0, 240, 240);
            return;
        }
        int confirmChoiceHighlightX = ((GameSimulation.confirm.dialogChoiceIndex * 64) + 88) - 25;
        canvas.setDrawColor(IkarCanvas.rgbColor(175, 175, 255));
        GameUiDrawUtil.fillUiRect(canvas, confirmChoiceHighlightX, 155, 50, 14);
        canvas.setDrawColor(IkarCanvas.rgbColor(0, 0, 0));
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1917], 88, 168, -1);
        GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1918], 152, 168, -1);
        GameDataArchive.createWidgetWithCell(canvas, 3, 56, 147, 64, 32, 786432);
        GameDataArchive.createWidgetWithCell(canvas, 3, 120, 147, 64, 32, 786433);
    }

    private void drawDevPickPauseMenu(IkarCanvas canvas) {
        drawSoftkeyMenu(canvas, new String[]{GameSimulation.zzData.strings[1560], GameSimulation.zzData.strings[1561], GameSimulation.zzData.strings[1562], GameSimulation.zzData.strings[1563]}, (GameSimulation.screenNav.pauseMenuCursorIndex * 25) + 25, GameSimulation.menuNav.listRowIndex, 75);
    }

    private void drawInfoPauseMenu(IkarCanvas canvas) {
        drawSoftkeyMenu(
                canvas,
                new String[]{
                    GameSimulation.zzData.strings[1560],
                    GameSimulation.zzData.strings[1561],
                    GameSimulation.zzData.strings[1562],
                    GameSimulation.zzData.strings[1563],
                    GameSimulation.zzData.str(ZzDataStringId.INFO_MENU_MARKET_RELEASES)
                },
                (GameSimulation.screenNav.pauseMenuCursorIndex * 25) + 25,
                GameSimulation.menuNav.listRowIndex,
                75);
    }

    private void drawDevPickBoothScreen(IkarCanvas canvas) {
        DevPickBoothScreenDrawer.draw(canvas, this::drawScreenTitleBar, this::drawDialogPanel);
    }

    private void drawDevPickDevSetupScreen(IkarCanvas canvas) {
        DevPickDevSetupScreenDrawer.draw(
                canvas,
                this::drawScreenTitleBar,
                this::drawDialogPanel,
                this.runtime.gameSim::ensureHardSpriteTextureLoaded);
    }

    private void drawScreensDevProgress(IkarCanvas canvas) {
        switch (GameSimulation.screenNav.screenId) {
            case ScreenNavigationState.SCREEN_STAFF_MENU:
                drawDevProgressStaffMenu(canvas);
                break;
            case ScreenNavigationState.SCREEN_STAFF_ASSIGN:
                drawDevProgressStaffAssign(canvas);
                break;
            case ScreenNavigationState.SCREEN_DEV_SLOT_PICK:
                drawDevProgressDevSlotPick(canvas);
                break;
            case ScreenNavigationState.SCREEN_RELEASE_CONFIRM:
                drawDevProgressReleaseConfirm(canvas);
                break;
            case ScreenNavigationState.SCREEN_SEQUEL_PICK:
                drawDevProgressSequelPick(canvas);
                break;
            case ScreenNavigationState.SCREEN_RELEASE_MESSAGE:
                drawDevProgressReleaseMessage(canvas);
                break;
            case ScreenNavigationState.SCREEN_JOB_RETRAIN:
                drawDevProgressJobRetrain(canvas);
                break;
            case ScreenNavigationState.SCREEN_TRAINING_RESULT:
                drawDevProgressTrainingResult(canvas);
                break;
            case ScreenNavigationState.SCREEN_ENGINE_CONTRACT_LIST:
                drawDevProgressEngineContractList(canvas);
                break;
            case ScreenNavigationState.SCREEN_BOOTH_HUB:
                drawDevProgressBoothHub(canvas);
                break;
            default:
                break;
        }
    }

    private void drawDevProgressStaffMenu(IkarCanvas canvas) {
        StaffMenuScreenDrawer.draw(canvas, this::drawScreenTitleBar, this::drawDialogPanel, this.runtime.gameSim::drawStaffPortraitSprite);
    }

    private void drawDevProgressStaffAssign(IkarCanvas canvas) {
        StaffAssignScreenDrawer.draw(canvas, this::drawScreenTitleBar, this::drawDialogPanel);
    }

    private void drawDevProgressDevSlotPick(IkarCanvas canvas) {
        DevSlotPickScreenDrawer.draw(canvas, this::drawScreenTitleBar, this::drawDialogPanel, this.runtime.gameSim::ensureHardSpriteTextureLoaded);
    }

    private void drawDevProgressReleaseConfirm(IkarCanvas canvas) {
        ReleaseConfirmScreenDrawer.draw(
                canvas,
                this::drawScreenTitleBar,
                this::drawDialogPanel,
                this.runtime.gameSim::drawStaffPortraitSprite,
                this.runtime.gameSim::playAudioTrack,
                new ReleaseConfirmScreenDrawer.DialogAnimState() {
                    @Override
                    public int getDialogClosePhase() {
                        return GameScreenLayer.this.dialogClosePhase;
                    }

                    @Override
                    public int[] getOrCreateDialogFrameAnimState() {
                        if (GameScreenLayer.this.dialogFrameAnimState == null) {
                            GameScreenLayer.this.dialogFrameAnimState = new int[4];
                        }
                        return GameScreenLayer.this.dialogFrameAnimState;
                    }
                });
    }

    private void drawDevProgressSequelPick(IkarCanvas canvas) {
        SequelPickScreenDrawer.draw(canvas, this::drawScreenTitleBar, this::drawDialogPanel, this.runtime.gameSim::ensureHardSpriteTextureLoaded);
    }

    private void drawDevProgressReleaseMessage(IkarCanvas canvas) {
        ReleaseMessageScreenDrawer.draw(canvas, this::drawScreenTitleBar, this::drawGameOverSequence);
    }

    private void drawDevProgressJobRetrain(IkarCanvas canvas) {
        JobRetrainScreenDrawer.draw(canvas, this::drawScreenTitleBar, this::drawDialogPanel, this.runtime.gameSim::drawStaffPortraitSprite);
    }

    private void drawDevProgressTrainingResult(IkarCanvas canvas) {
        TrainingResultScreenDrawer.draw(
                canvas,
                this::drawScreenTitleBar,
                this::drawDialogPanel,
                this.runtime.gameSim::drawStaffPortraitSprite,
                this.runtime.gameSim::playAudioTrack);
    }

    private void drawDevProgressEngineContractList(IkarCanvas canvas) {
        EngineContractListScreenDrawer.draw(canvas, this::drawScreenTitleBar, this::drawDialogPanel);
    }

    private void drawDevProgressBoothHub(IkarCanvas canvas) {
        drawSoftkeyMenu(
                canvas,
                new String[]{
                        GameSimulation.zzData.strings[1774],
                        GameSimulation.zzData.strings[1566],
                        GameSimulation.zzData.strings[1567]
                },
                (GameSimulation.screenNav.pauseMenuCursorIndex * 25) + 25,
                GameSimulation.menuNav.listRowIndex,
                75);
    }

    public static boolean isPauseOverlayOpen() {
        return !GameSimulation.screenNav.isPauseOverlayClosed();
    }

    private void drawScreensMenus(IkarCanvas canvas) {
        switch (GameSimulation.screenNav.screenId) {
            case ScreenNavigationState.SCREEN_STAFF_GALLERY_EDITOR:
                drawMenuStaffGalleryEditor(canvas);
                break;
            case ScreenNavigationState.SCREEN_DEV_PICKER:
                drawMenuDevPicker(canvas);
                break;
            case ScreenNavigationState.SCREEN_DESK_SWAP:
                drawMenuDeskSwap(canvas);
                break;
            case ScreenNavigationState.SCREEN_JOB_FAIR_RECRUIT:
                drawMenuJobFairRecruit(canvas);
                break;
            case ScreenNavigationState.SCREEN_RELEASE_CUTSCENE:
                drawMenuReleaseCutscene(canvas);
                break;
            case ScreenNavigationState.SCREEN_ITEM_SHOP:
                drawMenuItemShop(canvas);
                break;
            case ScreenNavigationState.SCREEN_ITEM_USE:
                drawMenuItemUse(canvas);
                break;
            case ScreenNavigationState.SCREEN_ENGINE_CONTRACT_CONFIRM:
                drawMenuEngineContractConfirm(canvas);
                break;
            case ScreenNavigationState.SCREEN_TRAINING_POINTS:
                drawMenuTrainingPoints(canvas);
                break;
            case ScreenNavigationState.SCREEN_GAME_EXPO_BOOTH:
                drawGameExpoBoothMenu(canvas);
                break;
            default:
                break;
        }
    }

    private void drawMenuStaffGalleryEditor(IkarCanvas canvas) {
        StaffGalleryEditorScreenDrawer.draw(canvas, this.runtime.gameSim::drawStaffPortraitSprite);
    }

    private void drawMenuDevPicker(IkarCanvas canvas) {
        DevPickerScreenDrawer.draw(
                canvas,
                this::drawScreenTitleBar,
                this::drawDialogPanel,
                this::registerTitleBarPageNavWidgets,
                this::drawOfficeSubmenu);
    }

    private void drawMenuDeskSwap(IkarCanvas canvas) {
        DeskSwapScreenDrawer.draw(canvas, this.runtime.gameSim::drawStaffPortraitSprite);
    }

    private void drawMenuJobFairRecruit(IkarCanvas canvas) {
        JobFairRecruitScreenDrawer.draw(canvas, this::drawScreenTitleBar, this::drawDialogPanel);
    }

    private void drawMenuReleaseCutscene(IkarCanvas canvas) {
        ReleaseCutsceneScreenDrawer.draw(canvas, this::drawScreenTitleBar, this::drawDialogPanel, this.runtime.gameSim::drawStaffPortraitSprite);
    }

    private void drawMenuItemShop(IkarCanvas canvas) {
        ItemShopScreenDrawer.draw(
                canvas,
                this::drawScreenTitleBar,
                this::drawDialogPanel,
                this.runtime.gameSim::showAnnouncement);
    }

    private void drawMenuItemUse(IkarCanvas canvas) {
        ItemUseScreenDrawer.draw(
                canvas,
                this::drawScreenTitleBar,
                this::drawDialogPanel,
                this.runtime.gameSim::showAnnouncement);
    }

    private void drawMenuEngineContractConfirm(IkarCanvas canvas) {
        EngineContractConfirmScreenDrawer.draw(
                canvas,
                this::drawScreenTitleBar,
                this::drawDialogPanel,
                this.runtime.gameSim::drawStaffPortraitSprite,
                this.runtime.gameSim::showAnnouncement);
    }

    private void drawMenuTrainingPoints(IkarCanvas canvas) {
        TrainingPointsScreenDrawer.draw(
                canvas,
                this::drawScreenTitleBar,
                this::drawDialogPanel,
                this.runtime.gameSim::drawStaffPortraitSprite,
                this.runtime.gameSim::playAudioTrack);
    }

    private void drawGameExpoBoothMenu(IkarCanvas canvas) {
        GameExpoBoothScreenDrawer.draw(canvas, this::drawScreenTitleBar, this::drawDialogPanel, this.runtime.gameSim::drawStaffPortraitSprite);
    }

    private void drawScreensMisc(IkarCanvas canvas) {
        ScreensMiscDrawer.draw(canvas, buildScreensMiscDrawContext());
    }

    private ScreensMiscDrawer.DrawContext buildScreensMiscDrawContext() {
        return new ScreensMiscDrawer.DrawContext(
                this::drawScreenTitleBar,
                this::drawDialogPanel,
                this::registerTitleBarPageNavWidgets,
                this.runtime.gameSim::drawStaffPortraitSprite,
                this.runtime.gameSim::ensureHardSpriteTextureLoaded,
                this.runtime.gameSim::playAudioTrack,
                this.uiBridge,
                this::drawOfficeSubmenu);
    }

    @Override
    public final void renderScene(IkarCanvas canvas) {
        super.renderScene(canvas);
        applyViewportTranslate(canvas);
        try {
            if (shouldRenderLayerContent()) {
                handleModalDialogStackVisibility();
                if (shouldDrawForegroundLayer()) {
                    renderUiLayerByMode(canvas);
                }
            }
        } catch (Exception e) {
            throw e;
        } finally {
            finishRenderFrame(canvas);
        }
    }

    private void applyViewportTranslate(IkarCanvas canvas) {
        if (this.viewportClipEnabled == 0) {
            this.uiBridge.getViewportHeight();
        }
        int viewportLogicHeight = this.uiBridge.getViewportHeight();
        canvas.setTranslate(
                (this.uiBridge.getViewportWidth() - 240) / 2,
                gameui.UiLayerCoordinator.officeViewportOffsetY(viewportLogicHeight));
    }

    private boolean shouldRenderLayerContent() {
        return !this.skipRenderThisFrame && this.inputDelayTicks <= 0;
    }

    private void handleModalDialogStackVisibility() {
        if (isPauseOverlayOpen()) {
            return;
        }

        if (GameRuntime.isForegroundScene(this)) {
            return;
        }

        IkarScene activeScene = this.tickLoop.getActiveScene();
        if (activeScene.getSceneKindId() != 4) {
            return;
        }

        GameScreenLayer topDialogLayer = (GameScreenLayer) activeScene;
        if (isPauseOverlayOpen() || topDialogLayer.uiLayerMode == this.uiLayerMode) {
            for (int stackIndex = this.tickLoop.getSceneStackSize() - 2; stackIndex >= 0; stackIndex--) {
                IkarScene stackScene = this.tickLoop.getSceneAt(stackIndex);
                if (stackScene == this) {
                    break;
                }

                if (stackScene.getSceneKindId() != 4 || !isPauseOverlayOpen()) {
                    break;
                }
            }
        }
    }

    private boolean shouldDrawForegroundLayer() {
        return GameSimulation.screenNav.isPauseOverlayOpen() || isActiveForegroundScene();
    }

    private void renderUiLayerByMode(IkarCanvas canvas) {
        if (this.uiLayerMode == 0 || this.uiLayerMode == 2) {
            GameScreenLayerMessageDrawer.draw(
                    canvas,
                    new GameScreenLayerMessageDrawer.DrawContext(
                            this.messageText,
                            this.buttonLabels,
                            this.selectedButtonIndex,
                            this::drawScreenTitleBar,
                            this::drawDialogPanel));
        } else if (this.uiLayerMode == 3) {
            GameScreenLayerMainUiDrawer.draw(canvas, buildMainUiDrawContext());
            GameSimulation.viewport.clearMainUiDrawPending();
        }
    }

    private GameScreenLayerMainUiDrawer.DrawContext buildMainUiDrawContext() {
        return new GameScreenLayerMainUiDrawer.DrawContext(
                this::drawScreenTitleBar,
                this::drawDialogPanel,
                this::drawSoftkeyMenu,
                this.runtime.gameSim::drawStaffPortraitSprite,
                this.dialogClosePhase,
                this.runtime.activeSaveSlot.saveSlotIntFields[14],
                new GameScreenLayerMainUiDrawer.SubScreensDraw() {
                    @Override
                    public void drawDevPick(IkarCanvas c) {
                        drawScreensDevPick(c);
                    }

                    @Override
                    public void drawDevProgress(IkarCanvas c) {
                        drawScreensDevProgress(c);
                    }

                    @Override
                    public void drawMenus(IkarCanvas c) {
                        drawScreensMenus(c);
                    }

                    @Override
                    public void drawMisc(IkarCanvas c) {
                        drawScreensMisc(c);
                    }
                });
    }

    private void finishRenderFrame(IkarCanvas canvas) {
        canvas.setTranslate(0, 0);
        GameSimulation.viewport.clearMainUiDrawPending();
        if (this.lastKeyTimeMs != 0 && System.currentTimeMillis() - this.lastKeyTimeMs < 500) {
            GameDataArchive.getInstance().clearDrawList();
        }
    }

    @Override
    public final boolean initScene() {
        super.initScene();
        this.dialogScrollOffset = -1;
        this.dialogListCursor = 0;
        new Vector();
        int softkeyLeftIndex = softkeyLabelIndicesByMode[this.uiLayerMode][0];
        int softkeyRightIndex = softkeyLabelIndicesByMode[this.uiLayerMode][1];
        if (this.uiLayerMode != 3) {
            setSoftkeyLabels(GameRuntime.softkeyLabels[softkeyLeftIndex], GameRuntime.softkeyLabels[softkeyRightIndex]);
        } else {
            setSoftkeyLabels(GameSimulation.softkeyBar.leftLabel, GameSimulation.softkeyBar.rightLabel);
        }
        if (this.uiLayerMode == 3) {
            this.skipRenderThisFrame = false;
        }
        return true;
    }

    @Override
    public final boolean allowTouchWidgetDispatch(TouchEvent touchEvent) {
        UiWidget UiWidget = touchEvent.touchHitComponent;
        return true;
    }

    @Override
    public final boolean tickScene() {
        return GameScreenLayerTickHandler.tick(this);
    }

    boolean tickSceneSuper() {
        return super.tickScene();
    }

    @Override
    public final boolean destroyScene() {
        super.destroyScene();
        return true;
    }

    public final void handleScreenInput() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL && (((GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE && GameSimulation.screenNav.isPauseOverlayOpen()) || GameSimulation.screenNav.screenId > ScreenNavigationState.SCREEN_OFFICE) && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_OFFICE && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_OVERLAY_2 && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_OVERLAY_4 && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_TITLE_HUB && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_OPTIONS_MENU && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_MAIN_MENU && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_DEVELOP_DEBUG_MENU && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_MESSAGE && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_CONFIRM && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_BOOTH && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_DEV_SETUP && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_PAUSE && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_STAFF_MENU && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_STAFF_ASSIGN && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_DEV_SLOT_PICK && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_RELEASE_CONFIRM && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_SEQUEL_PICK && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_RESERVED_24 && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_RELEASE_MESSAGE && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_JOB_RETRAIN && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_TRAINING_RESULT && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_BOOTH_HUB && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_RESERVED_31 && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_DESK_SWAP && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_RESERVED_34 && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_JOB_FAIR_RECRUIT && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_RELEASE_CUTSCENE && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_SALES_CHART && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_ITEM_SHOP && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_ITEM_USE && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_ENGINE_CONTRACT_LIST && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_ENGINE_CONTRACT_CONFIRM && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_TRAINING_POINTS && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_GAME_EXPO_BOOTH && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_CONVENTION && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_YEAR_STATS && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_EDUCATION_SHOP && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_EDUCATION_RESULT && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_HALL_OF_FAME && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_GAME_OVER && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_ENDING && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_DEBUG && GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_HOF_EDIT)) {
            handleScreenInputGlobalCancel();
            return;
        }
        if (GameSimulation.screenNav.isPauseOverlayOpen() && GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE) {
            handleScreenInputPauseOverlay();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_TITLE_HUB) {
            handleScreenInputTitleHub();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OPTIONS_MENU) {
            handleScreenInputOptionsMenu();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_STAFF_GALLERY_BROWSE) {
            handleScreenInputStaffGalleryBrowse();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_MAIN_MENU) {
            handleScreenInputMainMenu();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_DEVELOP_DEBUG_MENU) {
            handleScreenInputDevelopDebugMenu();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_DEBUG) {
            handleScreenInputDebugWindow();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_UNLOCK_PICKER) {
            handleScreenInputUnlockPicker();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_ENGINE_MENU) {
            handleScreenInputEngineMenu();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_DEV_BUDGET || GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_DEV_BUDGET_CONFIRM) {
            handleScreenInputDevBudget();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_MESSAGE) {
            handleScreenInputMessage();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_CONFIRM) {
            handleScreenInputConfirm();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_BOOTH) {
            handleScreenInputBooth();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_DEV_SETUP) {
            handleScreenInputDevSetup();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_PAUSE) {
            handleScreenInputPause();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_STAFF_MENU) {
            handleScreenInputStaffMenu();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_STAFF_ASSIGN) {
            handleScreenInputStaffAssign();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_DEV_SLOT_PICK) {
            handleScreenInputDevSlotPick();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_RELEASE_CONFIRM) {
            handleScreenInputReleaseConfirm();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_SEQUEL_PICK) {
            handleScreenInputSequelPick();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_RELEASE_MESSAGE) {
            handleScreenInputReleaseMessage();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_JOB_RETRAIN) {
            handleScreenInputJobRetrain();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_TRAINING_RESULT) {
            handleScreenInputTrainingResult();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_ENGINE_CONTRACT_LIST) {
            handleScreenInputEngineContractList();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_BOOTH_HUB) {
            handleScreenInputBoothHub();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_STAFF_GALLERY_EDITOR) {
            handleScreenInputStaffGalleryEditor();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_DEV_PICKER) {
            handleScreenInputDevPicker();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_DESK_SWAP) {
            handleScreenInputDeskSwap();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_JOB_FAIR_RECRUIT) {
            JobFairRecruitScreenDrawer.handleInput(this::openYearEndReleaseMessageIfPendingDeltas);
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_RELEASE_CUTSCENE) {
            handleScreenInputReleaseCutscene();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_ITEM_SHOP) {
            handleScreenInputItemShop();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_ITEM_USE) {
            handleScreenInputItemUse();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_ENGINE_CONTRACT_CONFIRM) {
            handleScreenInputEngineContractConfirm();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_TRAINING_POINTS) {
            handleScreenInputTrainingPoints();
            return;
        }
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_GAME_EXPO_BOOTH) {
            handleScreenInputGameExpoBooth();
            return;
        }
        handleScreenInputConventionOrLateScreens();
    }

    private void handleScreenInputGlobalCancel() {
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
        GameSimulation.screenNav.closePauseOverlay();
        GameSimulation.input.holdTickCount = -999;
        return;
    }

    private void handleScreenInputPauseOverlay() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            GameSimulation.screenNav.pauseMenuCursorIndex--;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            GameSimulation.screenNav.pauseMenuCursorIndex++;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT || GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            GameSimulation.screenNav.closePauseOverlay();
            GameSimulation.input.keyDownFlag = 0;
        }
        if (GameSimulation.screenNav.pauseMenuCursorIndex < 0) {
            GameSimulation.screenNav.pauseMenuCursorIndex = ScreenNavigationState.PAUSE_MENU_LAST;
        }
        if (GameSimulation.screenNav.pauseMenuCursorIndex > ScreenNavigationState.PAUSE_MENU_LAST) {
            GameSimulation.screenNav.pauseMenuCursorIndex = ScreenNavigationState.PAUSE_MENU_DEVELOP;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK
                || GameSimulation.input.actionCode == GameInputState.INPUT_DOWN
                || GameSimulation.input.actionCode == GameInputState.INPUT_OK) {
            GameSimulation.softkeyBar.pauseMenu.resetMenuRowAnim();
            GameSimulation.menuNav.listRowIndex = 0;
            GameSimulation.viewport.clearMainUiDrawPending();
            GameSimulation.input.backKeyHandledFlag = 1;
            int pauseSubmenuScreenId = GameSimulation.screenNav.screenIdForPauseMenuCursor(
                    GameSimulation.screenNav.pauseMenuCursorIndex);
            GameSimulation.screenNav.screenId = pauseSubmenuScreenId;
        }
        return;
    }

    private void handleScreenInputTitleHub() {
        if (titleHubScreenInputHandler == null) {
            titleHubScreenInputHandler = new TitleHubScreenInputHandler(() -> this.runtime.gameSim);
        }
        titleHubScreenInputHandler.handleInput();
    }

    private void handleScreenInputOptionsMenu() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            int prevRowIndex = GameSimulation.menuNav.listRowIndex - 1;
            GameSimulation.menuNav.listRowIndex = prevRowIndex;
            if (prevRowIndex < 0) {
                GameSimulation.menuNav.listRowIndex = ScreenNavigationState.OptionsMenuRow.LAST.id;
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            int nextRowIndex = GameSimulation.menuNav.listRowIndex + 1;
            GameSimulation.menuNav.listRowIndex = nextRowIndex;
            if (nextRowIndex > ScreenNavigationState.OptionsMenuRow.LAST.id) {
                GameSimulation.menuNav.listRowIndex = 0;
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL || GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
            GameSimulation.input.holdTickCount = -999;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK
                || GameSimulation.input.actionCode == GameInputState.INPUT_DOWN
                || GameSimulation.input.actionCode == GameInputState.INPUT_OK) {
            switch (GameSimulation.screenNav.optionsMenuRow()) {
                case SAVE:
                    GameSimulation.economy.companySaveActive = 1;
                    GameSimulation.boot.gameSessionActive = 1;
                    GameSimulation.economy.snapshotPrimaryProfile(GameSimulation.clock.weekIndex);
                    this.runtime.gameSim.updateHallOfFameRecords();
                    this.runtime.gameSim.commitCompanySavePhase(0);
                    this.runtime.gameSim.commitCompanySavePhase(1);
                    break;
                case UNLOCK_PICKER:
                    GameSimulation.menuNav.listRowIndex = 0;
                    GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_UNLOCK_PICKER;
                    break;
                case STAFF_GALLERY:
                    GameSimulation.staffGallery.pageIndex = 0;
                    GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_STAFF_GALLERY_BROWSE;
                    break;
                case HOF_EDIT:
                    this.runtime.gameSim.updateHallOfFameRecords();
                    GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_HOF_EDIT;
                    GameSimulation.menuNav.pickerIndex = 0;
                    GameSimulation.menuNav.listRowIndex = 0;
                    break;
                case EXIT_GAME:
                    GameSimulation.confirm.dialogChoiceIndex = 1;
                    GameSimulation.confirm.returnScreenId = ScreenNavigationState.SCREEN_OFFICE;
                    GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONFIRM;
                    GameSimulation.confirm.dialogKind = 150;
                    break;
                default:
                    break;
            }
            GameSimulation.screenNav.closePauseOverlay();
            return;
        }
        return;
    }

    private void handleScreenInputStaffGalleryBrowse() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN || GameSimulation.input.actionCode == GameInputState.INPUT_BACK) {
            GameSimulation.staffGallery.pageIndex++;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            GameSimulation.staffGallery.pageIndex--;
        }
        if (GameSimulation.staffGallery.pageIndex > 28) {
            GameSimulation.staffGallery.pageIndex = 0;
        }
        if (GameSimulation.staffGallery.pageIndex < 0) {
            GameSimulation.staffGallery.pageIndex = 28;
            return;
        }
        return;
    }

    private void handleScreenInputDevelopDebugMenu() {
        if (developDebugMenuInputHandler == null) {
            developDebugMenuInputHandler = new DevelopDebugMenuInputHandler(
                    this::advanceWrappedMenuRow, () -> this.runtime.gameSim);
        }
        developDebugMenuInputHandler.handleInput();
    }

    private void handleScreenInputMainMenu() {
        int mainMenuRowCount = GameSimulation.screenNav.developMenuVisibleRowCount();
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            advanceWrappedMenuRow(-1, mainMenuRowCount);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            advanceWrappedMenuRow(1, mainMenuRowCount);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL || GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
            GameSimulation.input.holdTickCount = -999;
            return;
        }
        if (GameSimulation.input.actionCode != GameInputState.INPUT_BACK
                && GameSimulation.input.actionCode != GameInputState.INPUT_DOWN
                && GameSimulation.input.actionCode != GameInputState.INPUT_OK) {
            return;
        }
        GameSimulation.screenNav.closePauseOverlay();
        switch (GameSimulation.screenNav.developMenuRow()) {
            case NEW_GAME:
                handleMainMenuDevelopNewGame();
                break;
            case ENGINE_CONTRACT:
                handleMainMenuEngineContract();
                break;
            case CONSOLE_RELEASE:
                handleMainMenuConsoleRelease();
                break;
            case SEQUEL:
                handleMainMenuSequel();
                break;
            case DEBUG:
                handleMainMenuDevelopDebug();
                break;
            default:
                break;
        }
    }

    private void advanceWrappedMenuRow(int delta, int rowCount) {
        int nextRowIndex = GameSimulation.menuNav.listRowIndex + delta;
        if (nextRowIndex < 0) {
            GameSimulation.menuNav.listRowIndex = rowCount - 1;
        } else if (nextRowIndex >= rowCount) {
            GameSimulation.menuNav.listRowIndex = 0;
        } else {
            GameSimulation.menuNav.listRowIndex = nextRowIndex;
        }
    }

    private boolean blockMainMenuIfDevInProgress(boolean logBlockedDevelopFlow) {
        if (GameSimulation.devProject.progress > 0) {
            if (logBlockedDevelopFlow) {
            }
            this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[1431], 0);
            return true;
        }
        return false;
    }

    private void beginDevProjectFlowFromMainMenu() {
        if (GameSimulation.clock.weekIndex == 0 && GameSimulation.gameCatalog.gamesReleasedCount == 0) {
            GameSimulation.reloadThemeAndConsoleUnlockFromZzData();
        }
        GameSimulation.prepareNewDevProjectSelections();
        this.runtime.gameSim.loadOfficeBackgroundTexture(4, 7);
        GameSimulation.sequelSales.sourceGameIndex = -1;
        GameSimulation.menuNav.listRowIndex = 0;
    }

    private void handleMainMenuDevelopNewGame() {
        if (blockMainMenuIfDevInProgress(true)) {
            return;
        }
        beginDevProjectFlowFromMainMenu();
        GameSimulation.viewport.clearMainUiDrawPending();
        if (GameSimulation.tutorialMilestones.newGameBudgetHint != 0) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_BUDGET;
            return;
        }
        GameSimulation.tutorialMilestones.newGameBudgetHint = 1;
        this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[2192], 13);
    }

    private void handleMainMenuEngineContract() {
        GameSimulation.menuNav.listItemCount = 0;
        for (int contractSlotIndex = 0; contractSlotIndex < GameSimulation.devContracts.contractSlots.length; contractSlotIndex++) {
            DevContractSlot contractSlot = GameSimulation.devContracts.contractSlots[contractSlotIndex];
            if (contractSlot.slotState == 1) {
                GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.listItemCount++] = contractSlotIndex;
            }
        }
        if (GameSimulation.menuNav.listItemCount == 0) {
            this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[1432], 0);
            return;
        }
        GameSimulation.menuNav.scrollOffset = 0;
        GameSimulation.menuNav.listRowIndex = 0;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_ENGINE_CONTRACT_LIST;
    }

    private void handleMainMenuConsoleRelease() {
        if (blockMainMenuIfDevInProgress(false)) {
            return;
        }
        if (!GameSimulation.office.hasDirectorOnStaffRoster()) {
            this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[2191], 0);
            return;
        }
        this.runtime.gameSim.loadOfficeBackgroundTexture(4, 7);
        GameSimulation.menuNav.listRowIndex = 0;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONSOLE_RELEASE;
    }

    private void handleMainMenuDevelopDebug() {
        GameSimulation.menuNav.listRowIndex = 0;
        GameSimulation.menuNav.pageIndex = 0;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEVELOP_DEBUG_MENU;
    }

    private void handleMainMenuSequel() {
        if (blockMainMenuIfDevInProgress(false)) {
            return;
        }
        beginDevProjectFlowFromMainMenu();
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_BUDGET_CONFIRM;
    }

    private void handleScreenInputUnlockPicker() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            advanceWrappedMenuRow(-1, ScreenNavigationState.UnlockPickerMenuRow.ROW_COUNT);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            advanceWrappedMenuRow(1, ScreenNavigationState.UnlockPickerMenuRow.ROW_COUNT);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_OK) {
            handleUnlockPickerSoftkeyLayoutToggle();
            return;
        }
        int volumeDelta = unlockPickerVolumeDelta();
        if (volumeDelta == 0) {
            return;
        }
        switch (GameSimulation.screenNav.unlockPickerMenuRow()) {
            case OFFICE_SPEED:
                GameSimulation.simPerf.officeSpeedMode = (GameSimulation.simPerf.officeSpeedMode + 1) % 2;
                break;
            case BGM_VOLUME:
                adjustUnlockPickerSoundVolume(0, volumeDelta);
                break;
            case SFX_VOLUME:
                adjustUnlockPickerSoundVolume(1, volumeDelta);
                break;
            case VOLUME_KEY_PASSTHROUGH:
                toggleVolumeKeyPassthrough();
                break;
            default:
                break;
        }
    }

    private int unlockPickerVolumeDelta() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN) {
            return 1;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            return -1;
        }
        return 0;
    }

    private void adjustUnlockPickerSoundVolume(int channelIndex, int delta) {
        int level = GameSimulation.audio.soundVolumeLevels[channelIndex] + delta;
        if (level > 5) {
            level = 0;
        } else if (level < 0) {
            level = 5;
        }
        GameSimulation.audio.soundVolumeLevels[channelIndex] = level;
        if (channelIndex == 0 && level == 1 && delta > 0) {
            this.runtime.gameSim.playAudioTrack(0, GameSimulation.audio.savedBgmTrackIndex);
        } else if (channelIndex == 0 && level == 5 && delta < 0) {
            this.runtime.gameSim.playAudioTrack(0, GameSimulation.audio.savedBgmTrackIndex);
        }
        SoundPlayer soundPlayer = SoundPlayer.getInstance();
        soundPlayer.setChannelVolume(channelIndex, level * 51);
        soundPlayer.setChannelMuted(channelIndex, level == 0);
        if (channelIndex == 1) {
            this.runtime.gameSim.playAudioTrack(1, 3);
        }
    }

    private void toggleVolumeKeyPassthrough() {
        this.runtime.activeSaveSlot.saveSlotIntFields[14] = (this.runtime.activeSaveSlot.saveSlotIntFields[14] + 1) % 2;
        this.surfaceHolder.setAllowVolumeKeyPassthrough(this.runtime.activeSaveSlot.saveSlotIntFields[14] == 1);
    }

    private void handleUnlockPickerSoftkeyLayoutToggle() {
        SystemUiBar uiBar = SystemUiBar.getInstance();
        uiBar.setSoftkeyBarLayoutMode(uiBar.getSoftkeyBarLayoutMode() == 0 ? 1 : 0);
        this.runtime.gameSim.saveCompanyProfileToSlot();
        this.runtime.gameSim.updateSoftkeyBar();
        this.surfaceHolder.commitSoftkeyLabels();
    }

    private void handleScreenInputEngineMenu() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN || GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            int nextPageIndex = GameSimulation.menuNav.pageIndex + 1;
            GameSimulation.menuNav.pageIndex = nextPageIndex;
            GameSimulation.menuNav.pageIndex = nextPageIndex % 2;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            int prevRowIndex = GameSimulation.menuNav.listRowIndex - 1;
            GameSimulation.menuNav.listRowIndex = prevRowIndex;
            if (prevRowIndex < 0) {
                GameSimulation.menuNav.listRowIndex = 0;
                int prevScrollOffset = GameSimulation.menuNav.scrollOffset - 1;
                GameSimulation.menuNav.scrollOffset = prevScrollOffset;
                if (prevScrollOffset < 0) {
                    GameSimulation.menuNav.listRowIndex = 5;
                    int wrappedScrollOffset = (GameSimulation.menuNav.listItemCount - 5) - 1;
                    GameSimulation.menuNav.scrollOffset = wrappedScrollOffset;
                    if (wrappedScrollOffset < 0) {
                        GameSimulation.menuNav.scrollOffset = 0;
                    }
                }
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            int nextRowIndex = GameSimulation.menuNav.listRowIndex + 1;
            GameSimulation.menuNav.listRowIndex = nextRowIndex;
            if (nextRowIndex > 5) {
                GameSimulation.menuNav.listRowIndex = 5;
                int nextScrollOffset = GameSimulation.menuNav.scrollOffset + 1;
                GameSimulation.menuNav.scrollOffset = nextScrollOffset;
                if (nextScrollOffset > (GameSimulation.menuNav.listItemCount - 5) - 1) {
                    GameSimulation.menuNav.listRowIndex = 0;
                    GameSimulation.menuNav.scrollOffset = 0;
                }
            }
        }
        if (GameSimulation.input.actionCode != GameInputState.INPUT_BACK || GameSimulation.menuNav.scrollOffset + GameSimulation.menuNav.listRowIndex >= GameSimulation.menuNav.listItemCount) {
            return;
        }
        GameSimulation.menuNav.screenStates[ScreenNavigationState.SCREEN_ENGINE_MENU].listRowIndex = GameSimulation.menuNav.listRowIndex;
        GameSimulation.menuNav.screenStates[ScreenNavigationState.SCREEN_ENGINE_MENU].scrollOffset = GameSimulation.menuNav.scrollOffset;
        GameSimulation.menuNav.pickerIndex = GameSimulation.menuNav.scrollOffset + GameSimulation.menuNav.listRowIndex;
        GameSimulation.menuNav.listRowIndex = 0;
        GameSimulation.menuNav.scrollOffset = 0;
        GameSimulation.booth.subScreenPhase = 0;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_STAFF_MENU;
        return;
    }

    private void handleScreenInputDevBudget() {
        int inputCode = GameSimulation.input.actionCode;
        if (inputCode == GameInputState.INPUT_UP || inputCode == GameInputState.INPUT_LEFT) {
            advanceWrappedMenuRow(-1, GameSimulation.screenNav.devBudgetMenuRowCount());
        } else if (inputCode == GameInputState.INPUT_RIGHT || inputCode == GameInputState.INPUT_DOWN) {
            advanceWrappedMenuRow(1, GameSimulation.screenNav.devBudgetMenuRowCount());
        } else if (inputCode == GameInputState.INPUT_CANCEL) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
        } else if (inputCode == GameInputState.INPUT_BACK || inputCode == GameInputState.INPUT_OK) {
            handleDevBudgetRowConfirm();
        }
    }

    private void resetDevBudgetMenuListState() {
        GameSimulation.menuNav.pageIndex = 0;
        GameSimulation.menuNav.scrollOffset = 0;
        GameSimulation.menuNav.pickerIndex = 0;
        GameSimulation.menuNav.listRowIndex = 0;
        GameSimulation.menuNav.listItemCount = 0;
    }

    private void appendDevBudgetMenuListItem(int itemId, int selectedId, int itemsPerPage) {
        if (selectedId == itemId) {
            GameSimulation.menuNav.pageIndex = GameSimulation.menuNav.listItemCount / itemsPerPage;
            GameSimulation.menuNav.listRowIndex = GameSimulation.menuNav.listItemCount % itemsPerPage;
        }
        GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.listItemCount++] = itemId;
    }

    private void handleDevBudgetRowConfirm() {
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_DEV_BUDGET_CONFIRM) {
            switch (GameSimulation.screenNav.devBudgetSequelConfirmMenuRow()) {
                case GENRE:
                    openDevBudgetSequelGenrePicker();
                    break;
                case SOURCE:
                    openDevBudgetSequelSourcePicker();
                    break;
                case DIRECTOR:
                    openDevBudgetDirectorPicker();
                    break;
                case CONFIRM:
                    confirmDevBudgetProjectStart();
                    break;
                default:
                    break;
            }
            return;
        }
        switch (GameSimulation.screenNav.devBudgetNewGameMenuRow()) {
            case GENRE:
                openDevBudgetNewGameGenrePicker();
                break;
            case THEME:
                openDevBudgetThemePicker();
                break;
            case CONSOLE:
                openDevBudgetConsolePicker();
                break;
            case DIRECTOR:
                openDevBudgetDirectorPicker();
                break;
            case CONFIRM:
                confirmDevBudgetProjectStart();
                break;
            default:
                break;
        }
    }

    private void openDevBudgetNewGameGenrePicker() {
        resetDevBudgetMenuListState();
        for (int genreSlotIndex = 0; genreSlotIndex < GameSimulation.devProject.slotCountMax; genreSlotIndex++) {
            DevProjectSlot projectSlot = GameSimulation.devProject.slots[genreSlotIndex];
            if (GameSimulation.marketList.isHardwarePlatformSelectable(projectSlot)) {
                appendDevBudgetMenuListItem(genreSlotIndex, GameSimulation.devProject.selectedGenreId, 6);
            }
        }
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_BOOTH;
        GameSimulation.booth.subScreenPhase = 1;
    }

    private void openDevBudgetSequelGenrePicker() {
        GameSimulation.devProject.pickerSlotCount = 0;
        for (int projectSlotIndex = 0; projectSlotIndex < GameSimulation.devProject.slotCountMax; projectSlotIndex++) {
            DevProjectSlot projectSlot = GameSimulation.devProject.slots[projectSlotIndex];
            if (projectSlot.slotState == 2) {
                if (GameSimulation.devProject.selectedGenreId == projectSlotIndex) {
                    GameSimulation.menuNav.pickerIndex = GameSimulation.devProject.pickerSlotCount;
                }
                GameSimulation.devProject.pickerSlotOrder[GameSimulation.devProject.pickerSlotCount++] = projectSlotIndex;
            }
        }
        GameSimulation.booth.subScreenPhase = 2;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_SLOT_PICK;
    }

    private void openDevBudgetThemePicker() {
        resetDevBudgetMenuListState();
        for (int themeIndex = 0; themeIndex < GameSimulation.catalog.internalThemeCount; themeIndex++) {
            ThemeDefinition theme = GameSimulation.catalog.themeDefinitions[themeIndex];
            if (theme.unlockState >= 2) {
                appendDevBudgetMenuListItem(themeIndex, GameSimulation.devProject.selectedThemeId, 6);
            }
        }
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_BOOTH;
        GameSimulation.booth.subScreenPhase = 2;
    }

    private void openDevBudgetConsolePicker() {
        resetDevBudgetMenuListState();
        for (int consoleIndex = 0; consoleIndex < GameSimulation.catalog.internalConsoleCount; consoleIndex++) {
            ConsoleDefinition console = GameSimulation.catalog.consoleDefinitions[consoleIndex];
            if (console.unlockState >= 2) {
                appendDevBudgetMenuListItem(consoleIndex, GameSimulation.devProject.selectedConsoleId, 6);
            }
        }
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_BOOTH;
        GameSimulation.booth.subScreenPhase = 3;
    }

    private void openDevBudgetSequelSourcePicker() {
        GameSimulation.menuNav.listItemCount = 0;
        for (int gameIndex = 0; gameIndex < GameSimulation.gameCatalog.games.length; gameIndex++) {
            Game game = GameSimulation.gameCatalog.games[gameIndex];
            if (game.releaseStatus > 0 && game.reviewTotal >= 32 && game.sequelUsedFlag == 0) {
                GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.listItemCount++] = gameIndex;
            }
        }
        if (GameSimulation.menuNav.listItemCount == 0) {
            this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[1433], ScreenNavigationState.SCREEN_DEV_BUDGET_CONFIRM);
            return;
        }
        for (int sortOuterIndex = 0; sortOuterIndex < GameSimulation.menuNav.listItemCount; sortOuterIndex++) {
            for (int sortInnerIndex = sortOuterIndex; sortInnerIndex > 0; sortInnerIndex--) {
                int innerGameIndex = GameSimulation.menuNav.listItemIds[sortInnerIndex];
                int prevGameIndex = GameSimulation.menuNav.listItemIds[sortInnerIndex - 1];
                Game innerGame = GameSimulation.gameCatalog.games[innerGameIndex];
                Game prevGame = GameSimulation.gameCatalog.games[prevGameIndex];
                if (innerGame.releaseWeek < prevGame.releaseWeek) {
                    GameSimulation.menuNav.listItemIds[sortInnerIndex - 1] = innerGameIndex;
                    GameSimulation.menuNav.listItemIds[sortInnerIndex] = prevGameIndex;
                }
            }
        }
        GameSimulation.menuNav.pickerIndex = GameSimulation.menuNav.listItemCount - 1;
        GameSimulation.menuNav.listRowIndex = 0;
        GameSimulation.menuNav.pageIndex = 0;
        GameSimulation.menuNav.scrollOffset = 0;
        GameSimulation.booth.subScreenPhase = 1;
        GameSimulation.confirm.returnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_SEQUEL_PICK;
    }

    private void openDevBudgetDirectorPicker() {
        resetDevBudgetMenuListState();
        for (int directorIndex = 0; directorIndex < GameSimulation.catalog.directorEntryCount; directorIndex++) {
            appendDevBudgetMenuListItem(directorIndex, GameSimulation.catalog.selectedDirectorIndex, 5);
        }
        GameSimulation.confirm.returnScreenId = GameSimulation.screenNav.screenId;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_ITEM_USE;
    }

    private void confirmDevBudgetProjectStart() {
        int devBudgetCostMan = GameSimulation.computeProjectStartDevCostMan();
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_DEV_BUDGET_CONFIRM && GameSimulation.sequelSales.sourceGameIndex == -1) {
            this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[1434], GameSimulation.screenNav.screenId);
            return;
        }
        if (GameSimulation.economy.moneyYenMan < devBudgetCostMan) {
            GameSimulation.confirm.returnScreenId = GameSimulation.screenNav.screenId;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONFIRM;
            GameSimulation.confirm.dialogKind = 52;
            return;
        }
        GameSimulation.devProject.currentBudgetMan = devBudgetCostMan;
        GameSimulation.economy.moneyYenMan -= devBudgetCostMan;
        GameSimulation.monthlyBudget.refreshRemainingFromWeeksTotal();
        GameSimulation.menuNav.listRowIndex = 0;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_EDUCATION_SHOP;
    }

    private void handleScreenInputMessage() {
        if (GameSimulation.input.actionCode != GameInputState.INPUT_BACK
                && GameSimulation.input.actionCode != GameInputState.INPUT_OK) {
            return;
        }
        if (advanceMessageScrollPageIfNeeded()) {
            return;
        }
        GameSimulation.message.finishStandardDismissal(this.runtime.gameSim);
        if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE
                && GameSimulation.screenNav.isTutorialIdle()) {
            GameSimulation.viewport.clearMainUiDrawPending();
            this.runtime.gameSim.prepareDirectorWalkInAfterIntro();
            popSelfFromStack();
        }
        dispatchPendingMessageAction();
        GameSimulation.devProject.staffPickerDismissFlag = -1;
        GameSimulation.input.actionCode = GameInputState.INPUT_NONE;
        GameSimulation.input.repeatEventsPending = 0;
        GameSimulation.input.holdTickCount = -999;
    }

    private boolean advanceMessageScrollPageIfNeeded() {
        return GameSimulation.message.advanceScrollPageIfNeeded(MessageDialogState.STANDARD_LINES_PER_PAGE);
    }

    private void dispatchPendingMessageAction() {
        int messageActionId = GameSimulation.message.pendingMessageActionId;
        if (messageActionId <= 0) {
            return;
        }
        GameSimulation.message.pendingMessageActionId = 0;
        switch (MessageActionId.fromId(messageActionId)) {
            case DEV_CONFIRM_SEQUEL_RELEASE:
                runDevConfirmSequelRelease();
                break;
            case STAFF_ASSIGN_PHASE:
                runStaffAssignPhase();
                break;
            case ENGINE_UPGRADE_CUTSCENE:
                runEngineUpgradeCutscene();
                break;
            case DEV_OVER_BUDGET_RELEASE:
                runDevOverBudgetRelease();
                break;
            case JOB_FAIR_HIRE:
                runJobFairHire();
                break;
            case TUTORIAL_RELEASE_CUTSCENE:
                runTutorialReleaseCutscene();
                break;
            case TUTORIAL_IDLE_BGM_OFF:
                runTutorialIdleBgmOff();
                break;
            case THEME_POP_DECLINE:
                runThemePopDecline();
                break;
            case THEME_POP_RELEASE:
                runThemePopRelease();
                break;
            case TRAINING_POINTS:
                runTrainingPoints();
                break;
            case ITEM_SHOP_INTRO:
                runItemShopIntro();
                break;
            case MORALE_PERK_RELEASE:
                runMoralePerkRelease();
                break;
            case GAME_EXPO_PARADE:
                runGameExpoParade();
                break;
            case TUTORIAL_END_IDLE:
                runTutorialEndIdle();
                break;
            case OFFICE_UPGRADE_ANNOUNCE:
                runOfficeUpgradeAnnounce();
                break;
            case RELEASE_HYPE_FLAG:
                runReleaseHypeFlag();
                break;
            case YEAR_END_STATS:
                runYearEndStats();
                break;
            case TRIGGER_PHASE_7:
                runDevMilestoneGraphicsAssign();
                break;
            case TRIGGER_PHASE_8:
                runDevMilestoneSoundAssign();
                break;
            case FAN_EVENT_RELEASE:
                runFanEventRelease();
                break;
            case STAFF_SALARY_DEDUCT:
                runStaffSalaryDeduct();
                break;
            case GENERIC_RELEASE_ANNOUNCE:
                runGenericReleaseAnnounce();
                break;
            case HALL_OF_FAME_CUTSCENE:
                runHallOfFameCutscene();
                break;
            case SEQUEL_SALES_START:
                runSequelSalesStart();
                break;
            case YEAR_STATS_OVERLAY:
                runYearStatsOverlay();
                break;
            case OPEN_CONFIRM_155:
                runOpenConfirm155();
                break;
            case TRIGGER_PHASE_14:
                runTriggerPhase14();
                break;
            case LITE_STORE_SHUTDOWN:
                runLiteStoreShutdown();
                break;
            default:
                break;
        }
    }

    private void runDevConfirmSequelRelease() {
        DevProjectSlot activeSlot = GameSimulation.devProject.slots[GameSimulation.devProject.activeSlot];
        activeSlot.sequelFlag = 1;
        GameSimulation.economy.addMoney(-activeSlot.baseCost, 2);
        this.runtime.gameSim.playAudioTrack(1, 1);
        this.runtime.gameSim.showAnnouncement(IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1835], activeSlot.title), 14, 3);
        GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex = 0;
        this.runtime.gameSim.loadOfficeBackgroundTexture(4, GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex);
        GameSimulation.releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_DEV_SLOT_PICK;
        GameSimulation.releaseCutscene.releaseCutscenePhase = 5;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
    }

    private void runStaffAssignPhase() {
        GameSimulation.trainingPoints.devAssignSuppressConfirmBack = true;
        this.runtime.gameSim.triggerGamePhase(6);
        this.inputDelayTicks = 4;
    }

    private void runEngineUpgradeCutscene() {
        int randomMessageVariant = GameSimulation.randomInt(3);
        GameSimulation.cutsceneOverlay.animTick = 0;
        String engineCutsceneMessage = "";
        if (randomMessageVariant == 0) {
            engineCutsceneMessage = GameSimulation.zzData.strings[2188];
        } else if (randomMessageVariant == 1) {
            engineCutsceneMessage = GameSimulation.zzData.strings[2189];
        } else if (randomMessageVariant == 2) {
            engineCutsceneMessage = IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2190], GameSimulation.economy.activeCompanyName);
        }
        int cutsceneDurationWeeks = GameSimulation.catalog.devContractBlueprints[GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].blueprintId].cutsceneDurationWeeks;
        GameSimulation.cutsceneOverlay.animTick = cutsceneDurationWeeks + GameSimulation.randomInt(5);
        this.runtime.gameSim.loadOfficeBackgroundTexture(4, 7);
        this.runtime.gameSim.openMessageScreen(engineCutsceneMessage, 52, 1, 14, 4, GameSimulation.zzData.strings[63], GameSimulation.catalog.devContractBlueprints[GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].blueprintId].cutscenePortraitBodyId, GameSimulation.catalog.devContractBlueprints[GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].blueprintId].cutscenePortraitFaceId);
    }

    private void runDevOverBudgetRelease() {
        this.runtime.gameSim.playAudioTrack(1, 2);
        this.runtime.gameSim.showAnnouncement(GameSimulation.zzData.strings[1435], 14, 3);
        GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex = 1;
        this.runtime.gameSim.loadOfficeBackgroundTexture(4, GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex);
        GameSimulation.releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_DEV_SLOT_PICK;
        GameSimulation.releaseCutscene.releaseCutscenePhase = 5;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
    }

    private void runJobFairHire() {
        GameSimulation.economy.addMoney(-GameSimulation.office.staffMembers[GameSimulation.jobFair.targetStaffRosterId].hireFeeMan, 5);
        this.runtime.gameSim.runGamePhaseAction(1, GameSimulation.jobFair.targetStaffRosterId);
    }

    private void runTutorialReleaseCutscene() {
        this.runtime.gameSim.playAudioTrack(0, 4);
        this.runtime.gameSim.loadOfficeBackgroundTexture(4, 5);
        GameSimulation.screenNav.setTutorialReleaseCutscene();
    }

    private void runTutorialIdleBgmOff() {
        this.runtime.gameSim.playAudioTrack(0, -1);
        GameSimulation.screenNav.setTutorialIdle();
    }

    private void runThemePopDecline() {
        String themePopDeclineMessage = GameSimulation.zzData.strings[2275];
        int newThemePopularity = GameSimulation.economy.themePopularity - 12;
        GameSimulation.economy.themePopularity = newThemePopularity;
        if (newThemePopularity < 0) {
            GameSimulation.economy.themePopularity = 0;
        }
        this.runtime.gameSim.openMessageScreen(themePopDeclineMessage, 0, 1, 14, 4, GameSimulation.zzData.strings[63], GameSimulation.catalog.devContractBlueprints[GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].blueprintId].cutscenePortraitBodyId, GameSimulation.catalog.devContractBlueprints[GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].blueprintId].cutscenePortraitFaceId);
        GameSimulation.message.pendingMessageActionId = 10;
        for (int officeEntityIndex = 0; officeEntityIndex < GameSimulation.office.officeEntityHighWater; officeEntityIndex++) {
            OfficeEntity entity = GameSimulation.office.officeEntities[officeEntityIndex];
            if (entity.active > 0) {
                GameSimulation.flushStaffDevBubble(officeEntityIndex, 2);
            }
        }
        GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].slotState = 0;
        GameSimulation.devProject.progress = 0;
        GameSimulation.devProject.setTypeGame();
        if (GameSimulation.projectBanner.pages[GameSimulation.projectBanner.selectedPage].entryKind == 0) {
            GameSimulation.projectBanner.selectedPage = 0;
        }
    }

    private void runThemePopRelease() {
        this.runtime.gameSim.playAudioTrack(1, 2);
        this.runtime.gameSim.showAnnouncement(GameSimulation.zzData.strings[2276], 14, 3);
        GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex = 1;
        this.runtime.gameSim.loadOfficeBackgroundTexture(4, GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex);
        GameSimulation.releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
    }

    private void runTrainingPoints() {
        GameSimulation.projectBanner.scrollMode = 1;
        GameSimulation.menuNav.pickerIndex = 0;
        this.runtime.gameSim.loadOfficeBackgroundTexture(4, 6);
        GameSimulation.cutsceneOverlay.animTick = 0;
        if (GameSimulation.trainingPoints.devAssignBubbleGame) {
            GameSimulation.trainingPoints.devAssignBubbleGame = false;
            GameSimulation.booth.subScreenPhase = TrainingPointsPhase.BUBBLE_GAME.id;
        } else {
            GameSimulation.booth.subScreenPhase = TrainingPointsPhase.CHOICE.id;
        }
        GameSimulation.trainingPoints.itemUseCutsceneActive = 0;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_TRAINING_POINTS;
    }

    private void runItemShopIntro() {
        GameSimulation.itemShop.populatePurchaseMenu();
        if (GameSimulation.itemShop.introRemainingShows == 0) {
            this.runtime.gameSim.openMessageScreen(GameSimulation.zzData.strings[1436], 0, 1, 14, 4, GameSimulation.message.dialogPortraitSlots[GameSimulation.message.dialogPortraitSlotIndex].name, GameSimulation.message.dialogPortraitSlots[GameSimulation.message.dialogPortraitSlotIndex].bodySpriteId, GameSimulation.message.dialogPortraitSlots[GameSimulation.message.dialogPortraitSlotIndex].faceSpriteId);
            this.runtime.gameSim.triggerGamePhase(3);
        } else {
            GameSimulation.menuNav.pickerIndex = 0;
            GameSimulation.booth.subScreenPhase = 1;
            this.runtime.gameSim.openMessageScreen(GameSimulation.zzData.strings[2187], 40, 1, 14, 4, GameSimulation.message.dialogPortraitSlots[GameSimulation.message.dialogPortraitSlotIndex].name, GameSimulation.message.dialogPortraitSlots[GameSimulation.message.dialogPortraitSlotIndex].bodySpriteId, GameSimulation.message.dialogPortraitSlots[GameSimulation.message.dialogPortraitSlotIndex].faceSpriteId);
        }
    }

    private void runMoralePerkRelease() {
        this.runtime.gameSim.playAudioTrack(1, 1);
        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.STAFF_MORALE_BOOST.index] += 5;
        if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.STAFF_MORALE_BOOST.index] >= PerkCounterSlot.STAFF_MORALE_BOOST_CAP) {
            GameSimulation.perks.perkCounterFlags[PerkCounterSlot.STAFF_MORALE_BOOST.index] = PerkCounterSlot.STAFF_MORALE_BOOST_CAP;
        }
        this.runtime.gameSim.showAnnouncement(GameSimulation.zzData.strings[2277], 14, 3);
        GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex = 0;
        this.runtime.gameSim.loadOfficeBackgroundTexture(4, GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex);
        GameSimulation.releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
    }

    private void runGameExpoParade() {
        GameSimulation.hallOfFame.refreshEntryCount();
        int[] hallOfFameRankOrder = new int[10];
        for (int rankOrderInitIndex = 0; rankOrderInitIndex < GameSimulation.hallOfFame.entryCount; rankOrderInitIndex++) {
            hallOfFameRankOrder[rankOrderInitIndex] = rankOrderInitIndex;
        }
        for (int rankBubbleSortOuter = 0; rankBubbleSortOuter < GameSimulation.hallOfFame.entryCount; rankBubbleSortOuter++) {
            for (int rankBubbleSortInner = rankBubbleSortOuter; rankBubbleSortInner > 0 && GameSimulation.hallOfFame.rankEntries[hallOfFameRankOrder[rankBubbleSortInner]].salesUnits > GameSimulation.hallOfFame.rankEntries[hallOfFameRankOrder[rankBubbleSortInner - 1]].salesUnits; rankBubbleSortInner--) {
                int rankSwapTemp = hallOfFameRankOrder[rankBubbleSortInner - 1];
                hallOfFameRankOrder[rankBubbleSortInner - 1] = hallOfFameRankOrder[rankBubbleSortInner];
                hallOfFameRankOrder[rankBubbleSortInner] = rankSwapTemp;
            }
        }
        for (int paradeEntityIndex = 0; paradeEntityIndex < GameSimulation.releaseCutscene.paradeEntities.length; paradeEntityIndex++) {
            int paradeStartXRandom = (GameSimulation.randomInt(2) * 340) - 50;
            GameSimulation.releaseCutscene.paradeEntities[paradeEntityIndex].posX = (paradeStartXRandom + GameSimulation.randomInt(40)) * 10;
            GameSimulation.releaseCutscene.paradeEntities[paradeEntityIndex].posY = (GameSimulation.randomInt(23) + 176) * 10;
            GameSimulation.releaseCutscene.paradeEntities[paradeEntityIndex].staffSlotIndex = -1;
            int specialStaffSlotPick = GameSimulation.randomInt(50) + 1;
            GameSimulation.releaseCutscene.paradeEntities[paradeEntityIndex].bodySpriteId = GameSimulation.office.staffMembers[GameSimulation.office.specialStaffRosterIdBySlot[specialStaffSlotPick]].bodySpriteId;
            GameSimulation.releaseCutscene.paradeEntities[paradeEntityIndex].faceSpriteId = GameSimulation.office.staffMembers[GameSimulation.office.specialStaffRosterIdBySlot[specialStaffSlotPick]].faceSpriteId;
        }
        GameSimulation.screenNav.setTutorialParade();
        GameSimulation.booth.visitorGainFromGame = (GameSimulation.economy.themePopularity * 2) + (GameSimulation.booth.consoleTierIndex * 10);
        if (GameSimulation.economy.masterpieceGameCount < 20) {
            GameSimulation.booth.visitorGainFromGame += GameSimulation.economy.masterpieceGameCount;
        } else {
            GameSimulation.booth.visitorGainFromGame += GameSimulation.economy.masterpieceGameCount / 5;
        }
        if (GameSimulation.hallOfFame.rankEntries[hallOfFameRankOrder[0]].salesUnits > 500000) {
            if (GameSimulation.hallOfFame.rankEntries[hallOfFameRankOrder[0]].salesUnits <= 1000000) {
                GameSimulation.booth.visitorGainFromGame += 30;
            } else if (GameSimulation.hallOfFame.rankEntries[hallOfFameRankOrder[0]].salesUnits <= 3000000) {
                GameSimulation.booth.visitorGainFromGame += 40;
            } else if (GameSimulation.hallOfFame.rankEntries[hallOfFameRankOrder[0]].salesUnits <= 8000000) {
                GameSimulation.booth.visitorGainFromGame += 100;
            } else if (GameSimulation.hallOfFame.rankEntries[hallOfFameRankOrder[0]].salesUnits <= 15000000) {
                GameSimulation.booth.visitorGainFromGame += 150;
            } else {
                GameSimulation.booth.visitorGainFromGame += 200;
            }
        }
        if (GameSimulation.sequelSales.projectCount <= 3) {
            GameSimulation.booth.visitorGainFromGame += GameSimulation.sequelSales.projectCount * 25;
        } else {
            GameSimulation.booth.visitorGainFromGame += 100;
        }
        GameSimulation.booth.visitorGainFromFans = (GameSimulation.economy.fanCount < 300 ? (((GameSimulation.economy.fanCount + 0) * 20) / 300) + 10 : GameSimulation.economy.fanCount < 1000 ? (((GameSimulation.economy.fanCount - 300) * 20) / 700) + 30 : GameSimulation.economy.fanCount < 2000 ? (((GameSimulation.economy.fanCount - 1000) * 20) / 1000) + 50 : GameSimulation.economy.fanCount < 3000 ? (((GameSimulation.economy.fanCount - 2000) * 30) / 1000) + 70 : GameSimulation.economy.fanCount < 5000 ? (((GameSimulation.economy.fanCount - 3000) * 30) / 2000) + 100 : (((GameSimulation.economy.fanCount - 5000) * 50) / 5000) + 130) + (GameSimulation.booth.consoleTierIndex * 10);
        if (GameSimulation.devContracts.ownedEngineLevelBySlot[0] <= 5) {
            GameSimulation.booth.visitorGainFromFans += GameSimulation.devContracts.ownedEngineLevelBySlot[0] * 10;
        } else {
            GameSimulation.booth.visitorGainFromFans += 60;
        }
        if (GameSimulation.devContracts.ownedEngineLevelBySlot[1] <= 5) {
            GameSimulation.booth.visitorGainFromFans += GameSimulation.devContracts.ownedEngineLevelBySlot[1] * 10;
        } else {
            GameSimulation.booth.visitorGainFromFans += 60;
        }
        if (GameSimulation.devContracts.ownedEngineLevelBySlot[3] <= 5) {
            GameSimulation.booth.visitorGainFromFans += GameSimulation.devContracts.ownedEngineLevelBySlot[1] * 15;
        } else {
            GameSimulation.booth.visitorGainFromFans += 80;
        }
        if (GameSimulation.devContracts.ownedEngineLevelBySlot[4] <= 3) {
            GameSimulation.booth.visitorGainFromFans += GameSimulation.devContracts.ownedEngineLevelBySlot[4] * 15;
        } else {
            GameSimulation.booth.visitorGainFromFans += 80;
        }
        GameSimulation.releaseCutscene.releaseParadeDurationTicks = 300;
        for (int paradeStaffSlotIndex = 0; paradeStaffSlotIndex < 4; paradeStaffSlotIndex++) {
            GameSimulation.releaseCutscene.paradeStaffSlotActive[paradeStaffSlotIndex] = 0;
        }
        GameSimulation.audio.savedBgmTrackIndex = 5;
        this.runtime.gameSim.playAudioTrack(0, GameSimulation.audio.savedBgmTrackIndex);
        GameSimulation.booth.peakVisitorRecordAnimTick = 0;
        GameSimulation.releaseCutscene.releaseParadeTick = 0;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
    }

    private void runTutorialEndIdle() {
        this.runtime.gameSim.playAudioTrack(0, -1);
        GameSimulation.screenNav.setTutorialIdle();
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
    }

    private void runOfficeUpgradeAnnounce() {
        OfficeUpgradeAction.beginAnnounceCutscene(this.runtime.gameSim);
    }

    private void runReleaseHypeFlag() {
        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.RELEASE_HYPE_FLAG.index] = 1;
    }

    private void runYearEndStats() {
        int yearStatPointsDeltaTotal = 0;
        for (int yearStatCellIndex = 0; yearStatCellIndex < 10; yearStatCellIndex++) {
            YearStatCell yearStatCell = GameSimulation.yearEndStats.grid[yearStatCellIndex % 5][yearStatCellIndex / 5];
            if (yearStatCell.points + yearStatCell.delta > 999) {
                yearStatCell.delta = 999 - yearStatCell.points;
            }
            yearStatPointsDeltaTotal += yearStatCell.delta;
        }
        GameSimulation.menuNav.screenStates[16].listPageIndex = GameSimulation.menuNav.pageIndex;
        if (yearStatPointsDeltaTotal != 0) {
            GameSimulation.cutsceneOverlay.animTick = 0;
            GameSimulation.menuNav.pageIndex = 0;
            GameSimulation.cutsceneOverlay.returnScreenId = ScreenNavigationState.SCREEN_BOOTH;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_YEAR_STATS;
        } else if (GameSimulation.tutorialMilestones.boothYearStatsNoChange == 0) {
            GameSimulation.tutorialMilestones.boothYearStatsNoChange = 1;
            this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[1437], 16);
        } else {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_BOOTH;
        }
    }

    private void runDevMilestoneGraphicsAssign() {
        GameSimulation.trainingPoints.devAssignSuppressConfirmBack = true;
        this.runtime.gameSim.triggerGamePhase(7);
        this.inputDelayTicks = 4;
    }

    private void runDevMilestoneSoundAssign() {
        GameSimulation.trainingPoints.devAssignSuppressConfirmBack = true;
        this.runtime.gameSim.triggerGamePhase(8);
        this.inputDelayTicks = 4;
    }

    private void runFanEventRelease() {
        this.runtime.gameSim.playAudioTrack(1, 2);
        if (GameSimulation.perks.playerPerkFlags.fanParade > 0) {
            GameSimulation.perks.perkShortFlags[46] = 1;
        }
        this.runtime.gameSim.showAnnouncement(GameSimulation.zzData.strings[1837], 14, 3);
        GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex = 1;
        this.runtime.gameSim.loadOfficeBackgroundTexture(4, GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex);
        GameSimulation.releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
    }

    private void runStaffSalaryDeduct() {
        for (int payrollDeskSlotIndex = 1; payrollDeskSlotIndex < GameSimulation.office.staffSlotCount; payrollDeskSlotIndex++) {
            if (GameSimulation.office.officeDeskAssignments[payrollDeskSlotIndex].staffRosterId >= 0) {
                GameSimulation.economy.addMoney(-GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[payrollDeskSlotIndex].staffRosterId].jobTitleIndex, 5);
            }
        }
        GameSimulation.enqueueScrollingBanner(GameSimulation.zzData.strings[1838]);
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
    }

    private void runGenericReleaseAnnounce() {
        this.runtime.gameSim.playAudioTrack(1, 1);
        this.runtime.gameSim.showAnnouncement(GameSimulation.zzData.strings[1512], 14, 3);
        GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex = 0;
        this.runtime.gameSim.loadOfficeBackgroundTexture(4, GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex);
        GameSimulation.releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
    }

    private void runHallOfFameCutscene() {
        GameSimulation.cutsceneOverlay.animTick = 0;
        GameSimulation.cutsceneOverlay.returnScreenId = GameSimulation.screenNav.screenId;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_HALL_OF_FAME;
    }

    private void runSequelSalesStart() {
        for (int saleSlotIndex = 0; saleSlotIndex < GameSimulation.gameCatalog.saleSlots.length; saleSlotIndex++) {
            SaleSlot saleSlot = GameSimulation.gameCatalog.saleSlots[saleSlotIndex];
            if (saleSlot.gameIndex == 999) {
                saleSlot.gameIndex = -1;
            }
        }
        int freeSaleSlotIndex = 0;
        while (true) {
            if (freeSaleSlotIndex >= GameSimulation.gameCatalog.saleSlots.length) {
                freeSaleSlotIndex = -1;
                break;
            } else if (GameSimulation.gameCatalog.saleSlots[freeSaleSlotIndex].gameIndex == -1) {
                break;
            } else {
                freeSaleSlotIndex++;
            }
        }
        GameSimulation.sequelSales.chartSlotIndex = freeSaleSlotIndex;
        GameSimulation.gameCatalog.saleSlots[freeSaleSlotIndex].gameIndex = 999;
        GameSimulation.gameCatalog.saleSlots[freeSaleSlotIndex].endCooldownWeeks = 0;
        for (int weeklyChartClearIndex = 0; weeklyChartClearIndex < GameSimulation.gameCatalog.saleSlots[freeSaleSlotIndex].weeklyUnits.length; weeklyChartClearIndex++) {
            GameSimulation.gameCatalog.saleSlots[freeSaleSlotIndex].weeklyUnits[weeklyChartClearIndex] = 0;
            GameSimulation.gameCatalog.saleSlots[freeSaleSlotIndex].chartWeeks[weeklyChartClearIndex] = 0;
        }
        for (int saleSlotFlagClearIndex = 0; saleSlotFlagClearIndex < GameSimulation.gameCatalog.saleSlots[freeSaleSlotIndex].flags.length; saleSlotFlagClearIndex++) {
            GameSimulation.gameCatalog.saleSlots[freeSaleSlotIndex].flags[saleSlotFlagClearIndex] = 0;
        }
        int genreSequelBaseUnits = 0;
        if (GameSimulation.devProject.genreId == 0) {
            genreSequelBaseUnits = 0;
        } else if (GameSimulation.devProject.genreId == 1) {
            genreSequelBaseUnits = 1500000;
        } else if (GameSimulation.devProject.genreId == 2) {
            genreSequelBaseUnits = 4000000;
        } else if (GameSimulation.devProject.genreId == 3) {
            genreSequelBaseUnits = 5000000;
        }
        long sequelGenreBaseSales = 2000000 + genreSequelBaseUnits;
        int themeSequelBonusUnits = 0;
        if (GameSimulation.devProject.themeId == 0) {
            themeSequelBonusUnits = 0;
        } else if (GameSimulation.devProject.themeId == 1) {
            themeSequelBonusUnits = 1000000;
        } else if (GameSimulation.devProject.themeId == 2) {
            themeSequelBonusUnits = 2000000;
        } else if (GameSimulation.devProject.themeId == 3) {
            themeSequelBonusUnits = 4000000;
        } else if (GameSimulation.devProject.themeId == 4) {
            themeSequelBonusUnits = 5000000;
        }
        long sequelFanAdjustedSales = (GameSimulation.economy.fanCount * 700) + themeSequelBonusUnits + sequelGenreBaseSales;
        int unlockedThemeSalesTotal = 0;
        for (int themeUnlockScanIndex = 0; themeUnlockScanIndex < GameSimulation.catalog.internalThemeCount; themeUnlockScanIndex++) {
            if (GameSimulation.catalog.themeDefinitions[themeUnlockScanIndex].unlockState >= 2) {
                unlockedThemeSalesTotal += GameSimulation.catalog.themeDefinitions[themeUnlockScanIndex].salesPoints;
            }
        }
        long sequelThemeAdjustedSales = sequelFanAdjustedSales + (((unlockedThemeSalesTotal * 30000) / (GameSimulation.catalog.internalThemeCount * 50)) * 100);
        int unlockedConsoleSalesTotal = 0;
        for (int consoleUnlockScanIndex = 0; consoleUnlockScanIndex < GameSimulation.catalog.internalConsoleCount; consoleUnlockScanIndex++) {
            if (GameSimulation.catalog.consoleDefinitions[consoleUnlockScanIndex].unlockState >= 2) {
                unlockedConsoleSalesTotal += GameSimulation.catalog.consoleDefinitions[consoleUnlockScanIndex].salesPoints;
            }
        }
        long sequelConsoleAdjustedSales = sequelThemeAdjustedSales + (((unlockedConsoleSalesTotal * 30000) / (GameSimulation.catalog.internalConsoleCount * 50)) * 100);
        int staffJobLevelTotal = 0;
        for (int payrollDeskSlotScanIndex = 1; payrollDeskSlotScanIndex < 9; payrollDeskSlotScanIndex++) {
            if (GameSimulation.office.officeDeskAssignments[payrollDeskSlotScanIndex].staffRosterId >= 0) {
                for (int staffJobTypeIndex = 0; staffJobTypeIndex < 8; staffJobTypeIndex++) {
                    staffJobLevelTotal += GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[payrollDeskSlotScanIndex].staffRosterId].jobLevelByJobId[staffJobTypeIndex];
                }
            }
        }
        long sequelSalesTargetRaw = (((staffJobLevelTotal * 30000) / 320) * 100) + sequelConsoleAdjustedSales;
        if (GameSimulation.devProject.consoleId == 0) {
            sequelSalesTargetRaw = (sequelSalesTargetRaw * 100) / 100;
        } else if (GameSimulation.devProject.consoleId == 1) {
            if (GameSimulation.sequelSales.projectCount <= 2) {
                sequelSalesTargetRaw = (sequelSalesTargetRaw * 60) / 100;
            } else {
                if (GameSimulation.sequelSales.projectCount > 6) {
                    int sequelCountForSalesScale = GameSimulation.sequelSales.projectCount;
                    sequelSalesTargetRaw = ((GameSimulation.clock.weekIndex / 4) - ((GameSimulation.clock.weekIndex / 48) * 12)) + 1 == 12 ? (sequelSalesTargetRaw * ((sequelCountForSalesScale * 4) + 80)) / 100 : (sequelSalesTargetRaw * ((sequelCountForSalesScale * 2) + 80)) / 100;
                }
            }
        }
        GameSimulation.sequelSales.targetUnits = (int) sequelSalesTargetRaw;
        GameSimulation.sequelSales.trackingPhase = 1;
        GameSimulation.sequelSales.hypeDecay = 100;
        GameSimulation.sequelSales.reviewBoost = GameSimulation.sequelSales.targetUnits / 15000;
        GameSimulation.sequelSales.baselineUnits = (GameSimulation.sequelSales.targetUnits / 15000) + 200;
        GameSimulation.sequelSales.cooldownWeeks = (GameSimulation.sequelSales.targetUnits / 15000) + 200;
        GameSimulation.sequelSales.revenuePaidMan = 0;
        GameSimulation.sequelSales.projectCount++;
        GameSimulation.devProject.activeSlot = GameSimulation.devProject.slotByReleaseIndex[GameSimulation.sequelSales.slotLookupGenreId];
        DevProjectSlot sequelSlot = GameSimulation.devProject.slots[GameSimulation.devProject.activeSlot];
        sequelSlot.slotState = 2;
        sequelSlot.title = GameSimulation.zzData.strings[6] + GameSimulation.sequelSales.projectCount;
        sequelSlot.hardSpriteIndex = GameSimulation.devProject.consoleId + 25;
        if (GameSimulation.devProject.genreId == 3 && GameSimulation.devProject.themeId == 4 && GameSimulation.devProject.consoleId == 0) {
            sequelSlot.hardSpriteIndex = 28;
        }
        if (GameSimulation.devProject.genreId == 3 && GameSimulation.devProject.themeId == 4 && GameSimulation.devProject.consoleId == 1) {
            sequelSlot.hardSpriteIndex = 27;
        }
        sequelSlot.sequelFlag = 1;
        sequelSlot.startWeek = GameSimulation.clock.weekIndex;
        sequelSlot.cumulativeSales = 0;
        GameSimulation.devProject.progress = 0;
        GameSimulation.devProject.setTypeGame();
        if (GameSimulation.projectBanner.pages[GameSimulation.projectBanner.selectedPage].entryKind == 0) {
            GameSimulation.projectBanner.selectedPage = 0;
        }
        GameSimulation.menuNav.pickerIndex = 1;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_ENDING;
    }

    private void runYearStatsOverlay() {
        GameSimulation.cutsceneOverlay.animTick = 0;
        GameSimulation.menuNav.pageIndex = 0;
        GameSimulation.cutsceneOverlay.returnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_YEAR_STATS;
    }

    private void runOpenConfirm155() {
        GameSimulation.confirm.dialogChoiceIndex = 0;
        GameSimulation.confirm.returnScreenId = GameSimulation.screenNav.screenId;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONFIRM;
        GameSimulation.confirm.dialogKind = 155;
    }

    private void runTriggerPhase14() {
        this.runtime.gameSim.triggerGamePhase(14);
    }

    private void runLiteStoreShutdown() {
        GameSimulation.openLiteVersionStoreListing();
        try {
            Thread.sleep(1000L);
        } catch (InterruptedException e) {
        }
        IApplication.getInstance().shutdown();
    }

    private void handleScreenInputConfirm() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN
                || GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            advanceWrappedMenuRow(1, ConfirmDialogKind.CHOICE_COUNT);
            return;
        }
        if (!isConfirmDismissInput()) {
            return;
        }
        handleConfirmDismiss();
        GameSimulation.input.backKeyHandledFlag = 1;
    }

    private boolean isConfirmDismissInput() {
        return (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL
                && GameSimulation.confirm.dialogKind < ConfirmDialogKind.EXIT_GAME.id)
                || GameSimulation.input.actionCode == GameInputState.INPUT_BACK;
    }

    private void dismissConfirmToReturnScreen() {
        GameSimulation.screenNav.screenId = GameSimulation.confirm.returnScreenId;
        GameSimulation.confirm.dialogKind = 0;
        GameSimulation.input.actionCode = GameInputState.INPUT_NONE;
        GameSimulation.input.holdTickCount = -999;
        GameSimulation.input.keyDownFlag = 0;
    }

    private void handleConfirmDismiss() {
        int kind = GameSimulation.confirm.dialogKind;
        if (kind < ConfirmDialogKind.EXIT_GAME.id
                || GameSimulation.input.actionCode != GameInputState.INPUT_BACK
                || GameSimulation.confirm.dialogChoiceIndex != 0) {
            dismissConfirmToReturnScreen();
            return;
        }
        switch (ConfirmDialogKind.fromId(kind)) {
            case EXIT_GAME:
                GameSimulation.confirm.dialogKind = 0;
                this.runtime.gameSim.returnToTitleFromActiveGame();
                break;
            case LITE_STORE_LINK:
                handleConfirmLiteStoreLink();
                break;
            case RETURN_OFFICE:
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                break;
            case CANCEL_DEV_PROJECT:
                handleConfirmCancelDevProject();
                break;
            case DEV_COMPLETE_EVENT:
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.DEV_COMPLETE, 0, 0);
                break;
            case TRIGGER_PHASE_13:
                this.runtime.gameSim.triggerGamePhase(13);
                break;
            case HIRE_STAFF:
                handleConfirmHireStaff();
                break;
            case DEV_RELEASE_CONFIRM:
                handleConfirmDevRelease();
                break;
            case LITE_NOOP:
            default:
                break;
        }
    }

    private void handleConfirmLiteStoreLink() {
        try {
            IkarSurfaceView.openUrlInBrowser(IkarBootConfig.storeListingUrl);
            dismissConfirmToReturnScreen();
        } catch (Exception e) {
        }
    }

    private void handleConfirmCancelDevProject() {
        for (int officeEntityIndex = 0; officeEntityIndex < GameSimulation.office.officeEntityHighWater; officeEntityIndex++) {
            OfficeEntity entity = GameSimulation.office.officeEntities[officeEntityIndex];
            if (entity.active > 0) {
                GameSimulation.flushStaffDevBubble(officeEntityIndex, 2);
            }
        }
        for (int staffSlotIndex = 1; staffSlotIndex < GameSimulation.office.staffSlotCount; staffSlotIndex++) {
            if (GameSimulation.office.officeDeskAssignments[staffSlotIndex].staffRosterId >= 0) {
                GameSimulation.office.officeEntities[GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[staffSlotIndex].staffRosterId].officeEntityIndex].staminaCurrent = 0;
            }
        }
        GameSimulation.devProject.progress = 0;
        GameSimulation.devProject.setTypeGame();
        if (GameSimulation.projectBanner.pages[GameSimulation.projectBanner.selectedPage].entryKind == 0) {
            GameSimulation.projectBanner.selectedPage = 0;
        }
        this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[1839], 0);
        GameSimulation.message.pendingMessageActionId = 23;
    }

    private void handleConfirmHireStaff() {
        GameSimulation.hireOrFireStaff(1, GameSimulation.office.selectedStaffRosterId, 0);
        StaffMember staff = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId];
        this.runtime.gameSim.openMessageScreen(
                GameSimulation.zzData.strings[GameSimulation.randomInt(5) + 1990],
                0, 1, 14, 4,
                staff.defaultName, staff.bodySpriteId, staff.faceSpriteId);
        if (GameSimulation.jobFair.hireViaJobFairFlag == 1) {
            GameSimulation.message.pendingMessageActionId = 5;
        }
    }

    private void handleConfirmDevRelease() {
        GameSimulation.tutorialMilestones.releaseOrWealthDialog = 1;
        DevProjectSlot activeSlot = GameSimulation.devProject.slots[GameSimulation.devProject.activeSlot];
        String devConfirmTitleLine = IkarStringUtil.formatIndexedPlaceholders(
                GameSimulation.zzData.strings[2185],
                activeSlot.title);
        boolean devConfirmOverBudget = activeSlot.devBudgetMan > GameSimulation.economy.moneyYenMan;
        String devConfirmMessageLine = devConfirmTitleLine
                + (devConfirmOverBudget ? GameSimulation.zzData.strings[2278] : GameSimulation.zzData.strings[2279]);
        String devConfirmFullMessage;
        if (devConfirmOverBudget) {
            devConfirmFullMessage = devConfirmMessageLine + GameSimulation.zzData.strings[2184];
            GameSimulation.message.pendingMessageActionId = 4;
        } else {
            devConfirmFullMessage = devConfirmMessageLine + GameSimulation.zzData.strings[2280];
            GameSimulation.message.pendingMessageActionId = 1;
        }
        this.runtime.gameSim.openMessageScreen(devConfirmFullMessage, 21, 1, 14, 4, GameSimulation.zzData.strings[7], 0, 0);
    }

    private static final int BOOTH_GRID_ROWS_PER_PAGE = 6;
    private static final int BOOTH_GRID_LAST_ROW_INDEX = BOOTH_GRID_ROWS_PER_PAGE - 1;

    private void handleScreenInputBooth() {
        advanceBoothGridNavigation();
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            handleBoothCancel();
        }
        if ((GameSimulation.input.actionCode != GameInputState.INPUT_BACK && GameSimulation.input.actionCode != GameInputState.INPUT_OK)
                || !isBoothMenuSelectionInRange()) {
            return;
        }
        handleBoothConfirm();
    }

    private int boothMenuFlatIndex() {
        return (GameSimulation.menuNav.pageIndex * BOOTH_GRID_ROWS_PER_PAGE) + GameSimulation.menuNav.listRowIndex;
    }

    private int boothMenuPageCount() {
        return (GameSimulation.menuNav.listItemCount - 1) / BOOTH_GRID_ROWS_PER_PAGE;
    }

    private boolean isBoothMenuSelectionInRange() {
        return boothMenuFlatIndex() < GameSimulation.menuNav.listItemCount;
    }

    private int boothSelectedMenuItemId() {
        return GameSimulation.menuNav.listItemIds[boothMenuFlatIndex()];
    }

    private boolean boothSubScreenHasPaginatedList() {
        int phase = GameSimulation.booth.subScreenPhase;
        return (phase >= BoothSubScreenPhase.GENRE_PICK.id && phase < BoothSubScreenPhase.SEQUEL_PICK.id)
                || phase == BoothSubScreenPhase.MARKETING.id;
    }

    private void advanceBoothGridNavigation() {
        int inputCode = GameSimulation.input.actionCode;
        if (inputCode == GameInputState.INPUT_UP) {
            advanceWrappedMenuRow(-1, BOOTH_GRID_ROWS_PER_PAGE);
        } else if (inputCode == GameInputState.INPUT_RIGHT) {
            advanceWrappedMenuRow(1, BOOTH_GRID_ROWS_PER_PAGE);
        } else if (inputCode == GameInputState.INPUT_DOWN) {
            if (boothSubScreenHasPaginatedList()) {
                advanceWrappedMenuListPage(1, BOOTH_GRID_ROWS_PER_PAGE);
            } else {
                advanceBoothGridDown();
            }
        } else if (inputCode == GameInputState.INPUT_LEFT) {
            if (boothSubScreenHasPaginatedList()) {
                advanceWrappedMenuListPage(-1, BOOTH_GRID_ROWS_PER_PAGE);
            } else {
                advanceBoothGridLeft();
            }
        }
    }

    private void advanceBoothGridDown() {
        int flatIndex = boothMenuFlatIndex();
        if (GameSimulation.menuNav.listRowIndex < BOOTH_GRID_LAST_ROW_INDEX
                && flatIndex + 1 < GameSimulation.menuNav.listItemCount) {
            GameSimulation.menuNav.listRowIndex++;
            return;
        }
        int nextPageIndex = GameSimulation.menuNav.pageIndex + 1;
        if (nextPageIndex > boothMenuPageCount()) {
            nextPageIndex = 0;
        }
        GameSimulation.menuNav.pageIndex = nextPageIndex;
        GameSimulation.menuNav.listRowIndex = 0;
    }

    private void advanceBoothGridLeft() {
        if (GameSimulation.menuNav.listRowIndex > 0) {
            GameSimulation.menuNav.listRowIndex--;
            return;
        }
        int prevPageIndex = GameSimulation.menuNav.pageIndex - 1;
        if (prevPageIndex < 0) {
            prevPageIndex = boothMenuPageCount();
        }
        GameSimulation.menuNav.pageIndex = prevPageIndex;
        int lastRowOnPage = GameSimulation.menuNav.listItemCount - (prevPageIndex * BOOTH_GRID_ROWS_PER_PAGE);
        GameSimulation.menuNav.listRowIndex = lastRowOnPage > BOOTH_GRID_ROWS_PER_PAGE
                ? BOOTH_GRID_LAST_ROW_INDEX
                : lastRowOnPage - 1;
        if (GameSimulation.menuNav.listRowIndex < 0) {
            GameSimulation.menuNav.listRowIndex = 0;
        }
    }

    private void handleBoothCancel() {
        int phase = GameSimulation.booth.subScreenPhase;
        if (phase >= BoothSubScreenPhase.DEV_BUDGET_PLACEHOLDER.id
                && phase <= BoothSubScreenPhase.DEV_BUDGET_LAST) {
            GameSimulation.menuNav.listRowIndex = phase - 1;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_BUDGET;
        } else if (phase == BoothSubScreenPhase.CONSOLE_RELEASE_GENRE.id) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONSOLE_RELEASE;
            GameSimulation.menuNav.listRowIndex = 0;
        } else if (phase == BoothSubScreenPhase.CONSOLE_RELEASE_THEME.id) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONSOLE_RELEASE;
            GameSimulation.menuNav.listRowIndex = 1;
        } else if (phase == BoothSubScreenPhase.CONSOLE_RELEASE_CONSOLE.id) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONSOLE_RELEASE;
            GameSimulation.menuNav.listRowIndex = 2;
        } else {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
        }
    }

    private void handleBoothConfirm() {
        int phase = GameSimulation.booth.subScreenPhase;
        if (phase <= BoothSubScreenPhase.DEV_BUDGET_LAST) {
            handleBoothDevBudgetPhaseConfirm(phase);
            return;
        }
        switch (BoothSubScreenPhase.fromId(phase)) {
            case SEQUEL_PICK:
                handleBoothSequelPickConfirm();
                break;
            case MARKET_RELEASES:
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                break;
            case JOB_FAIR:
                handleBoothJobFairConfirm();
                break;
            case MARKETING:
                handleBoothMarketingCampaignConfirm();
                break;
            case CONSOLE_RELEASE_GENRE:
            case CONSOLE_RELEASE_THEME:
            case CONSOLE_RELEASE_CONSOLE:
                handleBoothConsoleReleasePhaseConfirm(phase);
                break;
            default:
                break;
        }
    }

    private void handleBoothDevBudgetPhaseConfirm(int phase) {
        if (phase == BoothSubScreenPhase.GENRE_PICK.id) {
            GameSimulation.devProject.selectedGenreId = boothSelectedMenuItemId();
        } else if (phase == BoothSubScreenPhase.THEME_PICK.id) {
            GameSimulation.devProject.selectedThemeId = boothSelectedMenuItemId();
        } else if (phase == BoothSubScreenPhase.CONSOLE_PICK.id) {
            GameSimulation.devProject.selectedConsoleId = boothSelectedMenuItemId();
        }
        GameSimulation.menuNav.listRowIndex = phase - 1;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_BUDGET;
        GameSimulation.input.backKeyHandledFlag = 1;
    }

    private void handleBoothSequelPickConfirm() {
        GameSimulation.menuNav.scrollOffset = 0;
        GameSimulation.menuNav.pickerIndex = boothMenuFlatIndex();
        GameSimulation.booth.subScreenPhase = BoothSubScreenPhase.DEV_BUDGET_PLACEHOLDER.id;
        GameSimulation.confirm.returnScreenId = ScreenNavigationState.SCREEN_BOOTH;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_SEQUEL_PICK;
    }

    private void handleBoothJobFairConfirm() {
        int entryIndex = boothSelectedMenuItemId();
        JobFairEntry jobFairEntry = GameSimulation.jobFair.entries[entryIndex];
        if (GameSimulation.economy.moneyYenMan < jobFairEntry.costMan) {
            openInsufficientFundsConfirm(ScreenNavigationState.SCREEN_BOOTH);
            return;
        }
        this.runtime.gameSim.jobFair.confirmBoothEntry(this.runtime.gameSim, entryIndex);
    }

    private void handleBoothConsoleReleasePhaseConfirm(int phase) {
        int itemId = GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.listRowIndex];
        if (phase == BoothSubScreenPhase.CONSOLE_RELEASE_GENRE.id) {
            GameSimulation.devProject.genreId = itemId;
        } else if (phase == BoothSubScreenPhase.CONSOLE_RELEASE_THEME.id) {
            GameSimulation.devProject.themeId = itemId;
        } else if (phase == BoothSubScreenPhase.CONSOLE_RELEASE_CONSOLE.id) {
            GameSimulation.devProject.consoleId = itemId;
        }
        GameSimulation.menuNav.listRowIndex = phase - BoothSubScreenPhase.CONSOLE_RELEASE_FIRST;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONSOLE_RELEASE;
    }

    private void openInsufficientFundsConfirm(int returnScreenId) {
        GameSimulation.confirm.returnScreenId = returnScreenId;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONFIRM;
        GameSimulation.confirm.dialogKind = 52;
    }

    private void handleBoothMarketingCampaignConfirm() {
        GameSimulation.catalog.selectedMarketingCampaignIndex = boothSelectedMenuItemId();
        MarketingCampaignDefinition campaign = GameSimulation.catalog.marketingCampaignDefinitions[GameSimulation.catalog.selectedMarketingCampaignIndex];
        if (GameSimulation.gameCatalog.gamesReleasedCount == 0) {
            this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[2183], 0);
            return;
        }
        if (GameSimulation.economy.moneyYenMan < campaign.costMan) {
            openInsufficientFundsConfirm(GameSimulation.screenNav.screenId);
            return;
        }
        GameSimulation.economy.addMoney(-campaign.costMan, 4);
        if (campaign.typeId == 2 && GameSimulation.perks.perkCounterFlags[PerkCounterSlot.MARKETING_CHAIN_STAGE.index] == 0) {
            GameSimulation.perks.perkCounterFlags[PerkCounterSlot.MARKETING_CHAIN_STAGE.index] = 1;
        }
        applyMarketingCampaignFanStats(campaign);
        for (int saleSlotIndex = 0; saleSlotIndex < GameSimulation.gameCatalog.saleSlots.length; saleSlotIndex++) {
            SaleSlot saleSlot = GameSimulation.gameCatalog.saleSlots[saleSlotIndex];
            if (saleSlot.gameIndex >= 0) {
                GameSimulation.gameCatalog.addSaleSlotHype(saleSlotIndex, campaign.hypeGain);
            }
        }
        applyMarketingCampaignStatEffects(campaign);
        String marketingCampaignNameLine = IkarStringUtil.formatIndexedPlaceholders(
                GameSimulation.zzData.strings[64], campaign.name);
        String marketingCampaignMessage = (GameSimulation.devProject.progress <= 0 || !GameSimulation.devProject.isAtMostConsole())
                ? marketingCampaignNameLine + IkarStringUtil.formatIndexedPlaceholders(
                        GameSimulation.zzData.strings[2182], GameSimulation.economy.activeCompanyName)
                : marketingCampaignNameLine + IkarStringUtil.formatIndexedPlaceholders(
                        GameSimulation.zzData.strings[2181], GameSimulation.economy.activeCompanyName);
        this.runtime.gameSim.showMessageDialog(marketingCampaignMessage, 19);
        GameSimulation.message.pendingMessageActionId = 19;
    }

    private void applyMarketingCampaignFanStats(MarketingCampaignDefinition campaign) {
        StaffDevStatsState.StaffProjectStat fans = StaffDevStatsState.StaffProjectStat.FANS;
        if (fans.get() < campaign.minFanLevel) {
            fans.set(campaign.fanGain + fans.get());
        }
        if (fans.get() > 100) {
            fans.set(100);
        }
        StaffDevStatsState.StaffProjectStat fun = StaffDevStatsState.StaffProjectStat.FUN;
        if (GameSimulation.devProject.isGameOrSequel()) {
            int themeConsoleStatBonus = (GameSimulation.catalog.themeDefinitions[GameSimulation.devProject.selectedThemeId].statPoints
                    + GameSimulation.catalog.consoleDefinitions[GameSimulation.devProject.selectedConsoleId].statPoints) / 10;
            if (fun.get() + themeConsoleStatBonus < campaign.minFanLevel / 2) {
                fun.set(themeConsoleStatBonus + fun.get());
            }
        }
        if (fun.get() > 100) {
            fun.set(100);
        }
    }

    private void applyMarketingCampaignStatEffects(MarketingCampaignDefinition campaign) {
        for (int statCategoryIndex = 0; statCategoryIndex < 5; statCategoryIndex++) {
            for (int statAxisIndex = 0; statAxisIndex < 2; statAxisIndex++) {
                YearStatCell statCell = GameSimulation.yearEndStats.grid[statCategoryIndex][statAxisIndex];
                MarketingCampaignStatEffect effect = campaign.statEffects[statCategoryIndex][statAxisIndex];
                if (effect.delta <= 0) {
                    statCell.delta = effect.delta;
                } else {
                    int progressPercent = (statCell.points * 100) / effect.threshold;
                    if (progressPercent < 70) {
                        if (effect.delta < 5) {
                            statCell.delta = effect.delta + GameSimulation.randomInt(2);
                        } else {
                            statCell.delta = (effect.delta - 1) + GameSimulation.randomInt(effect.delta / 5);
                        }
                    } else if (progressPercent < 95) {
                        if (effect.delta < 5) {
                            statCell.delta = (effect.delta / 2) + GameSimulation.randomInt(2);
                        } else {
                            statCell.delta = ((effect.delta / 2) - 1) + GameSimulation.randomInt(3);
                        }
                    } else if (progressPercent < 105 && GameSimulation.randomInt(2) == 0) {
                        statCell.delta = GameSimulation.randomInt(effect.delta);
                    }
                }
            }
        }
    }

    private void handleScreenInputDevSetup() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN || GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            int nextPickerIndex = GameSimulation.menuNav.pickerIndex + 1;
            GameSimulation.menuNav.pickerIndex = nextPickerIndex;
            GameSimulation.menuNav.pickerIndex = nextPickerIndex % 2;
        }
        if (GameSimulation.devProject.isConsole()) {
            if (GameSimulation.input.actionCode == GameInputState.INPUT_MENU && GameSimulation.menuNav.pickerIndex == 0) {
                GameSimulation.input.textInputMode = 2;
                this.runtime.gameSim.commitTextInputDialog();
            }
            if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK && GameSimulation.menuNav.pickerIndex == 1) {
                this.runtime.gameSim.triggerGamePhase(9);
                GameSimulation.cutsceneOverlay.animTick = 0;
                GameSimulation.cutsceneOverlay.step = 0;
                this.runtime.gameSim.loadOfficeBackgroundTexture(4, 8);
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_CONFIRM;
                return;
            }
            return;
        }
        if (GameSimulation.devProject.isEngineUpgrade()) {
            if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                return;
            }
            return;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK) {
            if (GameSimulation.menuNav.pickerIndex == 0) {
                GameSimulation.confirm.dialogChoiceIndex = 1;
                GameSimulation.confirm.returnScreenId = GameSimulation.screenNav.screenId;
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONFIRM;
                GameSimulation.confirm.dialogKind = 153;
                return;
            }
            if (GameSimulation.menuNav.pickerIndex == 1) {
                if (GameSimulation.devProject.isGame()) {
                    this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[1840], GameSimulation.screenNav.screenId);
                    return;
                }
                GameSimulation.confirm.dialogChoiceIndex = 0;
                GameSimulation.confirm.returnScreenId = GameSimulation.screenNav.screenId;
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONFIRM;
                GameSimulation.confirm.dialogKind = 154;
                return;
            }
            return;
        }
        return;
    }

    private void handleScreenInputPause() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            advanceWrappedMenuRow(-1, ScreenNavigationState.InfoMenuRow.ROW_COUNT);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            advanceWrappedMenuRow(1, ScreenNavigationState.InfoMenuRow.ROW_COUNT);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL
                || GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
            GameSimulation.input.holdTickCount = -999;
            return;
        }
        if (GameSimulation.input.actionCode != GameInputState.INPUT_BACK
                && GameSimulation.input.actionCode != GameInputState.INPUT_DOWN) {
            return;
        }
        GameSimulation.screenNav.closePauseOverlay();
        switch (GameSimulation.screenNav.infoMenuRow()) {
            case SALES_HISTORY:
                openInfoMenuSalesHistory();
                break;
            case ENGINE_MENU:
                openInfoMenuEngineStaffList();
                break;
            case STATS_REPORT:
                this.runtime.gameSim.triggerGamePhase(4);
                break;
            case EDUCATION:
                GameSimulation.menuNav.pickerIndex = 0;
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_EDUCATION_PICKER;
                break;
            case RELEASES:
                openInfoMenuMarketReleases();
                break;
            default:
                break;
        }
    }

    private void openInfoMenuSalesHistory() {
        this.runtime.gameSim.runGamePhaseAction(2, 0);
        if (GameSimulation.menuNav.listItemCount == 0) {
            this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[1841], 0);
            return;
        }
        GameSimulation.menuNav.pickerIndex = 0;
        GameSimulation.menuNav.listRowIndex = 0;
        GameSimulation.menuNav.pageIndex = 0;
        GameSimulation.menuNav.scrollOffset = 0;
        GameSimulation.booth.subScreenPhase = BoothSubScreenPhase.SEQUEL_PICK.id;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_BOOTH;
    }

    private void openInfoMenuMarketReleases() {
        this.runtime.gameSim.buildInfoMenuMarketReleaseList();
        if (GameSimulation.menuNav.listItemCount == 0) {
            this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.str(ZzDataStringId.INFO_MENU_MARKET_RELEASES_EMPTY), 0);
            return;
        }
        GameSimulation.menuNav.pickerIndex = 0;
        GameSimulation.menuNav.listRowIndex = 0;
        GameSimulation.menuNav.pageIndex = 0;
        GameSimulation.menuNav.scrollOffset = 0;
        GameSimulation.booth.subScreenPhase = BoothSubScreenPhase.MARKET_RELEASES.id;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_BOOTH;
    }

    private void openInfoMenuEngineStaffList() {
        GameSimulation.menuNav.listItemCount = 0;
        for (int staffSlotIndex = 1; staffSlotIndex < GameSimulation.office.staffSlotCount; staffSlotIndex++) {
            if (GameSimulation.office.officeDeskAssignments[staffSlotIndex].staffRosterId >= 0) {
                GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.listItemCount++] = staffSlotIndex;
            }
        }
        GameSimulation.menuNav.pageIndex = 0;
        GameSimulation.menuNav.scrollOffset = 0;
        GameSimulation.menuNav.pickerIndex = 0;
        GameSimulation.menuNav.listRowIndex = 0;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_ENGINE_MENU;
    }

    private void advanceWrappedPickerIndex(int delta, int itemCount) {
        int nextIndex = GameSimulation.menuNav.pickerIndex + delta;
        GameSimulation.menuNav.pickerIndex = nextIndex;
        if (nextIndex > itemCount - 1) {
            GameSimulation.menuNav.pickerIndex = 0;
        } else if (nextIndex < 0) {
            GameSimulation.menuNav.pickerIndex = itemCount - 1;
        }
    }

    private void handleStaffMenuPickerNav(int itemCount) {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN) {
            advanceWrappedPickerIndex(1, itemCount);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            advanceWrappedPickerIndex(-1, itemCount);
        }
    }

    private void handleScreenInputStaffMenu() {
        if (staffMenuScreenInputHandler == null) {
            staffMenuScreenInputHandler = new StaffMenuScreenInputHandler(
                    this::advanceWrappedPickerIndex,
                    this::openInsufficientFundsConfirm,
                    () -> this.runtime.gameSim);
        }
        staffMenuScreenInputHandler.handleInput();
    }

    private void handleScreenInputStaffAssign() {
        if (GameSimulation.menuNav.pickerIndex == 1) {
            if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN) {
                int nextStaffAssignScroll = GameSimulation.menuNav.scrollOffset + 1;
                GameSimulation.menuNav.scrollOffset = nextStaffAssignScroll;
                if (nextStaffAssignScroll > 2) {
                    GameSimulation.menuNav.scrollOffset = 0;
                }
            }
            if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
                int prevStaffAssignScroll = GameSimulation.menuNav.scrollOffset - 1;
                GameSimulation.menuNav.scrollOffset = prevStaffAssignScroll;
                if (prevStaffAssignScroll < 0) {
                    GameSimulation.menuNav.scrollOffset = 2;
                }
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_PICKER;
            GameSimulation.menuNav.listRowIndex = GameSimulation.menuNav.pickerIndex;
            return;
        }
        return;
    }

    private void handleScreenInputDevSlotPick() {
        handleDevSlotPickerNav();
        switch (DevSlotPickPhase.fromId(GameSimulation.booth.subScreenPhase)) {
            case NEW_GAME:
                handleDevSlotPickNewGameInput();
                break;
            case DEV_PICKER_RETURN:
                handleDevSlotPickDevPickerReturnInput();
                break;
            case SEQUEL_BUDGET:
                handleDevSlotPickSequelBudgetInput();
                break;
            case OFFICE_ONLY:
                if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
                    GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                }
                break;
            default:
                break;
        }
    }

    private void handleDevSlotPickerNav() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN) {
            advanceWrappedPickerIndex(1, GameSimulation.devProject.pickerSlotCount);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            advanceWrappedPickerIndex(-1, GameSimulation.devProject.pickerSlotCount);
        }
    }

    private int selectedDevPickerSlotIndex() {
        return GameSimulation.devProject.pickerSlotOrder[GameSimulation.menuNav.pickerIndex];
    }

    private void openDevReleaseConfirmDialog() {
        GameSimulation.confirm.dialogChoiceIndex = 0;
        GameSimulation.confirm.returnScreenId = GameSimulation.screenNav.screenId;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONFIRM;
        GameSimulation.confirm.dialogKind = ConfirmDialogKind.DEV_RELEASE_CONFIRM.id;
    }

    private void handleDevSlotPickNewGameInput() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_BUDGET;
            GameSimulation.menuNav.listRowIndex = 0;
            return;
        }
        if (GameSimulation.input.actionCode != GameInputState.INPUT_BACK
                && GameSimulation.input.actionCode != GameInputState.INPUT_OK) {
            return;
        }
        confirmDevSlotPickSelection(false);
    }

    private void handleDevSlotPickDevPickerReturnInput() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_PICKER;
        }
    }

    private void handleDevSlotPickSequelBudgetInput() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_BUDGET_CONFIRM;
            GameSimulation.menuNav.listRowIndex = 0;
            return;
        }
        if (GameSimulation.input.actionCode != GameInputState.INPUT_BACK
                && GameSimulation.input.actionCode != GameInputState.INPUT_OK) {
            return;
        }
        confirmDevSlotPickSelection(true);
    }

    private void confirmDevSlotPickSelection(boolean sequelBudgetFlow) {
        int pickedSlotIndex = selectedDevPickerSlotIndex();
        GameSimulation.devProject.activeSlot = pickedSlotIndex;
        DevProjectSlot projectSlot = GameSimulation.devProject.slots[pickedSlotIndex];
        if (projectSlot.sequelFlag != 0) {
            GameSimulation.devProject.selectedGenreId = pickedSlotIndex;
            GameSimulation.menuNav.listRowIndex = 0;
            GameSimulation.screenNav.screenId = sequelBudgetFlow
                    ? ScreenNavigationState.SCREEN_DEV_BUDGET_CONFIRM
                    : ScreenNavigationState.SCREEN_DEV_BUDGET;
            return;
        }
        if (!sequelBudgetFlow) {
            if (GameSimulation.gameCatalog.gamesReleasedCount == 0) {
                this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[1313], GameSimulation.screenNav.screenId);
                return;
            }
            if (projectSlot.baseCost > GameSimulation.economy.moneyYenMan) {
                openInsufficientFundsConfirm(GameSimulation.screenNav.screenId);
                return;
            }
        }
        openDevReleaseConfirmDialog();
    }

    private void handleScreenInputReleaseConfirm() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK && GameSimulation.cutsceneOverlay.ready == 1) {
            GameSimulation.cutsceneOverlay.ready = 0;
            GameSimulation.gameCatalog.gamesReleasedCount++;
            if (GameSimulation.gameCatalog.games.length == GameSimulation.gameCatalog.gamesReleasedCount && GameSimulation.tutorialMilestones.fullCatalogReleased == 0) {
                GameSimulation.tutorialMilestones.fullCatalogReleased = 1;
            }
            GameSimulation.perks.perkCounterFlags[PerkCounterSlot.LAST_RELEASE_WEEK.index] = GameSimulation.clock.weekIndex;
            GameSimulation.perks.perkCounterFlags[PerkCounterSlot.FAN_SLUMP_STAGE.index] = 0;
            for (int genreIndex = 0; genreIndex < 8; genreIndex++) {
                GameSimulation.gameMarket.genrePopularityPoints[genreIndex] = GameSimulation.gameMarket.genrePopularityPoints[genreIndex] + GameSimulation.monthlyBudget.byCategory[genreIndex];
            }
            Game currentGame = GameSimulation.gameCatalog.games[GameSimulation.gameCatalog.currentGameIndex];
            int reviewTotal = currentGame.reviewTotal;
            if (reviewTotal >= 32) {
                this.runtime.gameSim.playAudioTrack(1, 1);
                GameSimulation.economy.masterpieceGameCount++;
                this.runtime.gameSim.showAnnouncement(GameSimulation.zzData.strings[1438], 14, 3);
                GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex = 0;
                this.runtime.gameSim.loadOfficeBackgroundTexture(4, GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex);
                GameSimulation.releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
                GameSimulation.releaseCutscene.releaseCutscenePhase = 3;
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
                return;
            }
            String releaseReviewMessageLine = "";
            if (GameSimulation.sequelSales.sourceGameIndex != -1) {
                releaseReviewMessageLine = "" + GameSimulation.zzData.strings[1321];
            } else if (reviewTotal <= 10) {
                releaseReviewMessageLine = "" + GameSimulation.zzData.strings[1314];
            } else if (reviewTotal <= 16) {
                releaseReviewMessageLine = "" + GameSimulation.zzData.strings[1315];
            } else if (reviewTotal <= 20) {
                releaseReviewMessageLine = "" + GameSimulation.zzData.strings[1316];
            } else if (reviewTotal <= 24) {
                releaseReviewMessageLine = "" + GameSimulation.zzData.strings[1317];
            } else if (reviewTotal <= 28) {
                releaseReviewMessageLine = "" + GameSimulation.zzData.strings[1318];
            } else if (reviewTotal <= 30) {
                releaseReviewMessageLine = "" + GameSimulation.zzData.strings[1319];
            } else if (reviewTotal <= 32) {
                releaseReviewMessageLine = "" + GameSimulation.zzData.strings[1320];
            }
            this.runtime.gameSim.showMessageDialog(releaseReviewMessageLine, 0);
            return;
        }
        return;
    }

    private void handleScreenInputSequelPick() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN
                || GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            int nextPickerIndex = GameSimulation.menuNav.pickerIndex + 1;
            GameSimulation.menuNav.pickerIndex = nextPickerIndex;
            if (nextPickerIndex > GameSimulation.menuNav.listItemCount - 1) {
                GameSimulation.menuNav.pickerIndex = 0;
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT
                || GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            int prevPickerIndex = GameSimulation.menuNav.pickerIndex - 1;
            GameSimulation.menuNav.pickerIndex = prevPickerIndex;
            if (prevPickerIndex < 0) {
                GameSimulation.menuNav.pickerIndex = GameSimulation.menuNav.listItemCount - 1;
            }
        }
        if (GameSimulation.booth.subScreenPhase == 0) {
            if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL
                    || GameSimulation.input.actionCode == GameInputState.INPUT_BACK
                    || GameSimulation.input.actionCode == GameInputState.INPUT_OK) {
                int returnScreenId = GameSimulation.confirm.returnScreenId;
                GameSimulation.screenNav.screenId = returnScreenId;
                if (returnScreenId == ScreenNavigationState.SCREEN_BOOTH) {
                    GameSimulation.booth.subScreenPhase = 5;
                    return;
                }
                return;
            }
            return;
        }
        if (GameSimulation.booth.subScreenPhase == 1) {
            if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
                GameSimulation.menuNav.listRowIndex = 1;
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_BUDGET_CONFIRM;
            } else if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK
                    || GameSimulation.input.actionCode == GameInputState.INPUT_OK) {
                GameSimulation.sequelSales.sourceGameIndex = GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.pickerIndex];
                Game sourceGame = GameSimulation.gameCatalog.games[GameSimulation.sequelSales.sourceGameIndex];
                GameSimulation.devProject.selectedThemeId = sourceGame.themeId;
                GameSimulation.devProject.selectedConsoleId = sourceGame.consoleId;
                GameSimulation.menuNav.listRowIndex = 1;
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_BUDGET_CONFIRM;
            }
            return;
        }
        return;
    }

    private void handleScreenInputReleaseMessage() {
        handleReleaseMessagePortraitNav();
        if (GameSimulation.message.messageAdvanceBlinkTick < 17) {
            return;
        }
        int inputCode = GameSimulation.input.actionCode;
        if (isReleaseMessageOfficeUpgradeChoiceVisible()) {
            if (inputCode == GameInputState.INPUT_CANCEL) {
                GameSimulation.message.messagePortraitPickIndex = 1;
                if (!advanceReleaseMessageScrollPageIfNeeded()) {
                    dismissReleaseMessage();
                }
                GameSimulation.input.holdTickCount = -999;
                return;
            }
            if (inputCode != GameInputState.INPUT_BACK && inputCode != GameInputState.INPUT_OK) {
                return;
            }
        } else if (inputCode != GameInputState.INPUT_BACK) {
            return;
        }
        if (advanceReleaseMessageScrollPageIfNeeded()) {
            GameSimulation.input.holdTickCount = -999;
            return;
        }
        dismissReleaseMessage();
        GameSimulation.input.holdTickCount = -999;
    }

    private static boolean isReleaseMessageOfficeUpgradeChoiceVisible() {
        return GameSimulation.releaseCutscene.releaseCutscenePhase == ReleaseCutscenePhase.OFFICE_UPGRADE.id
                && GameSimulation.message.messagePortraitPickIndex >= 0
                && GameSimulation.message.messageScrollPageIndex
                        >= (GameSimulation.message.messageLineCount - 1) / MessageDialogState.RELEASE_LINES_PER_PAGE;
    }

    private void handleReleaseMessagePortraitNav() {
        if ((GameSimulation.input.actionCode != GameInputState.INPUT_DOWN
                && GameSimulation.input.actionCode != GameInputState.INPUT_LEFT
                && GameSimulation.input.actionCode != GameInputState.INPUT_RIGHT)
                || GameSimulation.message.messageScrollPageIndex < (GameSimulation.message.messageLineCount - 1)
                        / MessageDialogState.RELEASE_LINES_PER_PAGE
                || GameSimulation.message.messagePortraitPickIndex < 0) {
            return;
        }
        GameSimulation.message.messagePortraitPickIndex = (GameSimulation.message.messagePortraitPickIndex + 1) % 2;
    }

    private boolean advanceReleaseMessageScrollPageIfNeeded() {
        if (GameSimulation.message.messageScrollPageIndex >= (GameSimulation.message.messageLineCount - 1)
                / MessageDialogState.RELEASE_LINES_PER_PAGE) {
            return false;
        }
        GameSimulation.message.messageAdvanceBlinkTick = 0;
        GameSimulation.message.messageScrollPageIndex++;
        if (GameSimulation.message.messageScrollSavedPageIndex == GameSimulation.message.messageScrollPageIndex) {
            GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex = GameSimulation.releaseCutscene.savedReleaseCutsceneBgIndex;
            this.runtime.gameSim.loadOfficeBackgroundTexture(4, GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex);
        }
        return true;
    }

    private void dismissReleaseMessage() {
        GameSimulation.message.messagePortraitCompactLayout = 0;
        GameSimulation.message.messageScrollSavedPageIndex = 0;
        GameSimulation.message.messageScrollPageIndex = 0;
        if (GameSimulation.releaseCutscene.pendingCutsceneMoneyMan != 0) {
            GameSimulation.economy.addMoney(GameSimulation.releaseCutscene.pendingCutsceneMoneyMan, GameSimulation.releaseCutscene.pendingCutsceneMoneyReason);
        }
        GameSimulation.releaseCutscene.pendingCutsceneMoneyMan = 0;
        dispatchReleaseCutscenePhaseDismiss(ReleaseCutscenePhase.fromId(GameSimulation.releaseCutscene.releaseCutscenePhase));
        GameSimulation.releaseCutscene.releaseCutscenePhase = 0;
        GameSimulation.message.messagePortraitPickIndex = -1;
        GameSimulation.releaseCutscene.releaseCutsceneReviewTier = 0;
        openYearStatsIfPendingDeltas();
    }

    private void dispatchReleaseCutscenePhaseDismiss(ReleaseCutscenePhase phase) {
        switch (phase) {
            case RETURN_SCREEN:
                GameSimulation.screenNav.screenId = GameSimulation.releaseCutscene.releaseCutsceneReturnScreenId;
                if (GameSimulation.audio.savedBgmTrackForRestore > 0) {
                    GameSimulation.audio.savedBgmTrackIndex = GameSimulation.audio.savedBgmTrackForRestore;
                    GameSimulation.audio.savedBgmTrackForRestore = 0;
                    this.runtime.gameSim.playAudioTrack(0, GameSimulation.audio.savedBgmTrackIndex);
                }
                GameSimulation.releaseCutscene.releaseCutscenePhase = 0;
                break;
            case STAFF_SOCIAL_CHOICE:
                handleReleaseMessageStaffSocialChoice();
                break;
            case OFFICE_UPGRADE:
                handleReleaseMessageOfficeUpgradeChoice();
                break;
            case MASTERPIECE_FOLLOWUP:
                this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[1439], 0);
                break;
            case DEV_SLOT_PICK:
                this.runtime.gameSim.loadOfficeBackgroundTexture(4, 7);
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_SLOT_PICK;
                break;
            case DEV_BURNOUT_CLEAR:
                GameSimulation.perks.perkCounterFlags[PerkCounterSlot.DEV_BURNOUT_EVENT_DELAY.index] = 0;
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                break;
            case ITEM_STAT_DRAIN:
                int itemStatCategoryIndex = GameSimulation.trainingPoints.reviewStatCategoryIndex;
                GameSimulation.staffDevStats.stats.set(itemStatCategoryIndex,
                        GameSimulation.staffDevStats.stats.get(itemStatCategoryIndex)
                                - GameSimulation.trainingPoints.itemEffectDurationWeeks);
                GameSimulation.projectBanner.scrollMode = 0;
                break;
            case ITEM_FAN_DRAIN:
                GameSimulation.staffDevStats.stats.creativity = GameSimulation.staffDevStats.stats.creativity - GameSimulation.trainingPoints.itemEffectDurationWeeks;
                break;
            default:
                break;
        }
    }

    private void handleReleaseMessageStaffSocialChoice() {
        StaffMember staff = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId];
        OfficeEntity entity = GameSimulation.office.officeEntities[staff.officeEntityIndex];
        if (GameSimulation.message.messagePortraitPickIndex == 0) {
            entity.walkTargetDesk = 10;
            entity.idleAnimKind = 8;
            BoothStaffSlot boothStaff = GameSimulation.booth.staffSlots[entity.boothStaffSlotIndex];
            boothStaff.socialActionCount = 0;
            boothStaff.socialActionFlag = 0;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
        } else {
            GameSimulation.startOfficeEntityAction(staff.officeEntityIndex, 23, 40, 0, 1);
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
        }
    }

    private void handleReleaseMessageOfficeUpgradeChoice() {
        if (GameSimulation.message.messagePortraitPickIndex == 0) {
            OfficeUpgradeAction.applyUpgrade(this.runtime.gameSim);
        } else {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
        }
    }

    private boolean hasPendingYearStatDeltas() {
        for (int yearStatDeltaScanIndex = 0; yearStatDeltaScanIndex < 10; yearStatDeltaScanIndex++) {
            if (GameSimulation.yearEndStats.grid[yearStatDeltaScanIndex % 5][yearStatDeltaScanIndex / 5].delta != 0) {
                return true;
            }
        }
        return false;
    }

    private void openYearStatsIfPendingDeltas() {
        if (!hasPendingYearStatDeltas()) {
            return;
        }
        GameSimulation.cutsceneOverlay.animTick = 0;
        GameSimulation.cutsceneOverlay.returnScreenId = GameSimulation.screenNav.screenId;
        GameSimulation.menuNav.pageIndex = 0;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_YEAR_STATS;
    }

    private static final int JOB_RETRAIN_ROWS_PER_PAGE = 6;

    private void handleScreenInputJobRetrain() {
        ItemCatalogEntry selectedCatalogItem = GameSimulation.catalog.itemCatalogEntries[GameSimulation.catalog.selectedItemCatalogIndex];
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            advancePagedScrollGridUp(JOB_RETRAIN_ROWS_PER_PAGE, GameSimulation.menuNav.retrainJobCount);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            advancePagedScrollGridRight(JOB_RETRAIN_ROWS_PER_PAGE, GameSimulation.menuNav.retrainJobCount);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            GameSimulation.booth.subScreenPhase = StaffMenuPhase.ITEM_SHOP_STAFF.id;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_STAFF_MENU;
            GameSimulation.menuNav.scrollOffset = 0;
            GameSimulation.menuNav.listRowIndex = 0;
            return;
        }
        if ((GameSimulation.input.actionCode != GameInputState.INPUT_BACK
                && GameSimulation.input.actionCode != GameInputState.INPUT_OK)
                || !isJobRetrainSelectionInRange()) {
            return;
        }
        confirmJobRetrainSelection(selectedCatalogItem);
    }

    private int jobRetrainFlatIndex() {
        return GameSimulation.menuNav.scrollOffset + GameSimulation.menuNav.listRowIndex;
    }

    private boolean isJobRetrainSelectionInRange() {
        return jobRetrainFlatIndex() < GameSimulation.menuNav.retrainJobCount;
    }

    private int pagedScrollGridMaxScrollOffset(int rowsPerPage, int itemCount) {
        int maxScrollOffset = itemCount - rowsPerPage;
        return maxScrollOffset < 0 ? 0 : maxScrollOffset;
    }

    private void advancePagedScrollGridUp(int rowsPerPage, int itemCount) {
        int prevRowIndex = GameSimulation.menuNav.listRowIndex - 1;
        GameSimulation.menuNav.listRowIndex = prevRowIndex;
        if (prevRowIndex >= 0) {
            return;
        }
        GameSimulation.menuNav.listRowIndex = 0;
        int prevScrollOffset = GameSimulation.menuNav.scrollOffset - 1;
        GameSimulation.menuNav.scrollOffset = prevScrollOffset;
        if (prevScrollOffset >= 0) {
            return;
        }
        GameSimulation.menuNav.listRowIndex = rowsPerPage - 1;
        GameSimulation.menuNav.scrollOffset = pagedScrollGridMaxScrollOffset(rowsPerPage, itemCount);
    }

    private void advancePagedScrollGridRight(int rowsPerPage, int itemCount) {
        int nextRowIndex = GameSimulation.menuNav.listRowIndex + 1;
        GameSimulation.menuNav.listRowIndex = nextRowIndex;
        if (nextRowIndex <= rowsPerPage - 1) {
            return;
        }
        GameSimulation.menuNav.listRowIndex = rowsPerPage - 1;
        int nextScrollOffset = GameSimulation.menuNav.scrollOffset + 1;
        GameSimulation.menuNav.scrollOffset = nextScrollOffset;
        if (nextScrollOffset <= pagedScrollGridMaxScrollOffset(rowsPerPage, itemCount)) {
            return;
        }
        GameSimulation.menuNav.listRowIndex = 0;
        GameSimulation.menuNav.scrollOffset = 0;
    }

    private void confirmJobRetrainSelection(ItemCatalogEntry selectedCatalogItem) {
        StaffMember staff = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId];
        int selectedJobId = GameSimulation.devProject.assignJobIdOrder[jobRetrainFlatIndex()];
        if (staff.jobId == selectedJobId) {
            this.runtime.gameSim.showMessageDialog(
                    IkarStringUtil.formatIndexedPlaceholders(
                            GameSimulation.zzData.strings[1510],
                            GameSimulation.catalog.jobDefinitions[staff.jobId].title),
                    GameSimulation.screenNav.screenId);
            return;
        }
        GameSimulation.items.useRules.completeUseSessionConsume();
        staff.jobId = selectedJobId;
        if (staff.jobLevelByJobId[selectedJobId] == 0) {
            staff.jobLevelByJobId[selectedJobId] = 1;
        }
        this.runtime.gameSim.openMessageScreen(
                IkarStringUtil.formatIndexedPlaceholders(
                        GameSimulation.zzData.strings[2281],
                        GameSimulation.catalog.jobDefinitions[staff.jobId].title),
                0, 1, 14, 4,
                staff.defaultName, staff.bodySpriteId, staff.faceSpriteId);
    }

    private void handleScreenInputTrainingResult() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK && GameSimulation.cutsceneOverlay.animTick != 0 && GameSimulation.cutsceneOverlay.ready == 1) {
            StaffMember staff = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId];
            for (int trainingStatIndex = 0; trainingStatIndex < 4; trainingStatIndex++) {
                staff.stats.axes[trainingStatIndex].basePoints = staff.stats.axes[trainingStatIndex].basePoints + GameSimulation.trainingStaffRoster.lastStatDeltas[trainingStatIndex];
            }
            int selectedStaffJobId = staff.jobId;
            staff.jobLevelByJobId[selectedStaffJobId] = staff.jobLevelByJobId[selectedStaffJobId] + 1;
            staff.jobTitleIndex = (staff.jobTitleIndex * 120) / 100;
            GameSimulation.cutsceneOverlay.ready = 0;
            GameSimulation.booth.subScreenPhase = 0;
            GameSimulation.menuNav.pickerIndex = GameSimulation.menuNav.screenStates[19].pickerSnapshot;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_STAFF_MENU;
            if (GameSimulation.tutorialMilestones.staffLevelUpHint == 0) {
                GameSimulation.tutorialMilestones.staffLevelUpHint = 1;
                this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[1332], GameSimulation.screenNav.screenId);
                return;
            }
            return;
        }
        return;
    }

    private void handleScreenInputEngineContractList() {
        int inputCode = GameSimulation.input.actionCode;
        if (inputCode == GameInputState.INPUT_MENU) {
            inputCode = GameInputState.INPUT_BACK;
        }
        if (inputCode == GameInputState.INPUT_UP) {
            int prevRowIndex = GameSimulation.menuNav.listRowIndex - 1;
            GameSimulation.menuNav.listRowIndex = prevRowIndex;
            if (prevRowIndex < 0) {
                GameSimulation.menuNav.listRowIndex = 0;
                int prevScrollOffset = GameSimulation.menuNav.scrollOffset - 1;
                GameSimulation.menuNav.scrollOffset = prevScrollOffset;
                if (prevScrollOffset < 0) {
                    GameSimulation.menuNav.listRowIndex = 4;
                    int scrollWrapBottom = (GameSimulation.menuNav.listItemCount - 4) - 1;
                    GameSimulation.menuNav.scrollOffset = scrollWrapBottom;
                    if (scrollWrapBottom < 0) {
                        GameSimulation.menuNav.scrollOffset = 0;
                    }
                }
            }
            return;
        }
        if (inputCode == GameInputState.INPUT_RIGHT) {
            int nextRowIndex = GameSimulation.menuNav.listRowIndex + 1;
            GameSimulation.menuNav.listRowIndex = nextRowIndex;
            if (nextRowIndex > 4) {
                GameSimulation.menuNav.listRowIndex = 4;
                int nextScrollOffset = GameSimulation.menuNav.scrollOffset + 1;
                GameSimulation.menuNav.scrollOffset = nextScrollOffset;
                if (nextScrollOffset > (GameSimulation.menuNav.listItemCount - 4) - 1) {
                    GameSimulation.menuNav.listRowIndex = 0;
                    GameSimulation.menuNav.scrollOffset = 0;
                }
            }
            return;
        }
        if (inputCode == GameInputState.INPUT_CANCEL) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
            GameSimulation.input.holdTickCount = -999;
            return;
        }
        if (inputCode != GameInputState.INPUT_BACK
                && inputCode != GameInputState.INPUT_DOWN
                && inputCode != GameInputState.INPUT_OK) {
            return;
        }
        if (GameSimulation.menuNav.scrollOffset + GameSimulation.menuNav.listRowIndex >= GameSimulation.menuNav.listItemCount) {
            return;
        }
        GameSimulation.menuNav.pickerIndex = GameSimulation.menuNav.scrollOffset + GameSimulation.menuNav.listRowIndex;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_ENGINE_CONTRACT_CONFIRM;
        GameSimulation.input.backKeyHandledFlag = 1;
        return;
    }

    private void handleScreenInputBoothHub() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            int prevRowIndex = GameSimulation.menuNav.listRowIndex - 1;
            GameSimulation.menuNav.listRowIndex = prevRowIndex;
            if (prevRowIndex < 0) {
                GameSimulation.menuNav.listRowIndex = 2;
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            int nextRowIndex = GameSimulation.menuNav.listRowIndex + 1;
            GameSimulation.menuNav.listRowIndex = nextRowIndex;
            if (nextRowIndex > 2) {
                GameSimulation.menuNav.listRowIndex = 0;
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL || GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
            GameSimulation.input.holdTickCount = -999;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK || GameSimulation.input.actionCode == GameInputState.INPUT_DOWN) {
            GameSimulation.screenNav.closePauseOverlay();
            if (GameSimulation.menuNav.listRowIndex == 0) {
                GameSimulation.menuNav.pageIndex = 0;
                GameSimulation.menuNav.scrollOffset = 0;
                GameSimulation.menuNav.pickerIndex = 0;
                GameSimulation.menuNav.listRowIndex = 0;
                GameSimulation.menuNav.listItemCount = 0;
                for (int marketingCampaignIndex = 0; marketingCampaignIndex < GameSimulation.catalog.marketingCampaignCount; marketingCampaignIndex++) {
                    if (GameSimulation.catalog.marketingCampaignDefinitions[marketingCampaignIndex].minOfficeTier <= GameSimulation.sprites.officeSizeTier) {
                        int marketingMenuWriteIndex = GameSimulation.menuNav.listItemCount;
                        GameSimulation.menuNav.listItemCount = marketingMenuWriteIndex + 1;
                        GameSimulation.menuNav.listItemIds[marketingMenuWriteIndex] = marketingCampaignIndex;
                    }
                }
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_BOOTH;
                GameSimulation.booth.subScreenPhase = 7;
                return;
            }
            if (GameSimulation.menuNav.listRowIndex == 1) {
                GameSimulation.itemShop.populateOwnedMenu();
                if (GameSimulation.menuNav.listItemCount == 0) {
                    this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[1842], 0);
                    return;
                }
                GameSimulation.menuNav.pickerIndex = 0;
                GameSimulation.booth.subScreenPhase = 0;
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_ITEM_SHOP;
                return;
            }
            if (GameSimulation.menuNav.listRowIndex == 2) {
                for (int deskSlotIndex = 0; deskSlotIndex < GameSimulation.office.staffSlotCount; deskSlotIndex++) {
                    if (GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId >= 0) {
                        GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].deskPresenceFlag = 0;
                        if (GameSimulation.office.officeEntities[GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].officeEntityIndex].walkTargetDesk == GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].assignedDeskSlot) {
                            GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].deskPresenceFlag = 1;
                        }
                    }
                }
                GameSimulation.menuNav.listItemCount = 0;
                for (int deskSwapMenuSlot = 1; deskSwapMenuSlot < GameSimulation.office.staffSlotCount; deskSwapMenuSlot++) {
                    int deskSwapMenuWriteIndex = GameSimulation.menuNav.listItemCount;
                    GameSimulation.menuNav.listItemCount = deskSwapMenuWriteIndex + 1;
                    GameSimulation.menuNav.listItemIds[deskSwapMenuWriteIndex] = deskSwapMenuSlot;
                }
                GameSimulation.menuNav.scrollOffset = 0;
                GameSimulation.menuNav.pickerIndex = 0;
                GameSimulation.menuNav.listRowIndex = 0;
                GameSimulation.cutsceneOverlay.animTick = 0;
                GameSimulation.cutsceneOverlay.step = 0;
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DESK_SWAP;
                return;
            }
            return;
        }
        return;
    }

    private static final int STAFF_GALLERY_LAYOUT_SETTINGS = 0;
    private static final int STAFF_GALLERY_LAYOUT_SHEET = 1;

    private void handleScreenInputStaffGalleryEditor() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_OK) {
            GameSimulation.staffGallery.layoutMode = (GameSimulation.staffGallery.layoutMode + 1) % 2;
            GameSimulation.staffGallery.cursorRow = 0;
            return;
        }
        if (GameSimulation.staffGallery.layoutMode == STAFF_GALLERY_LAYOUT_SETTINGS) {
            handleStaffGalleryEditorSettingsInput();
        } else if (GameSimulation.staffGallery.layoutMode == STAFF_GALLERY_LAYOUT_SHEET) {
            handleStaffGalleryEditorSheetInput();
        }
    }

    private void handleStaffGalleryEditorSettingsInput() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            advanceStaffGalleryCursorRow(-1);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            advanceStaffGalleryCursorRow(1);
        }
        adjustStaffGalleryEditorRowValue(GameSimulation.input.actionCode);
    }

    private void handleStaffGalleryEditorSheetInput() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN) {
            GameSimulation.menuNav.pickerIndex++;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            GameSimulation.menuNav.pickerIndex--;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            GameSimulation.menuNav.listRowIndex--;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            GameSimulation.menuNav.listRowIndex++;
        }
    }

    private void advanceStaffGalleryCursorRow(int delta) {
        int nextRow = GameSimulation.staffGallery.cursorRow + delta;
        if (nextRow < 0) {
            GameSimulation.staffGallery.cursorRow = StaffGalleryEditorRow.ROW_COUNT - 1;
        } else if (nextRow >= StaffGalleryEditorRow.ROW_COUNT) {
            GameSimulation.staffGallery.cursorRow = 0;
        } else {
            GameSimulation.staffGallery.cursorRow = nextRow;
        }
    }

    private static int wrapGalleryIndex(int index, int delta, int count) {
        int nextIndex = index + delta;
        if (nextIndex < 0) {
            return count - 1;
        }
        if (nextIndex >= count) {
            return 0;
        }
        return nextIndex;
    }

    private void adjustStaffGalleryEditorRowValue(int inputCode) {
        StaffGalleryEditorRow row = StaffGalleryEditorRow.fromId(GameSimulation.staffGallery.cursorRow);
        if (row.dualAxisAdvance) {
            if (inputCode != GameInputState.INPUT_DOWN && inputCode != GameInputState.INPUT_LEFT) {
                return;
            }
            applyStaffGalleryEditorRowDelta(row, 1);
            return;
        }
        if (inputCode == GameInputState.INPUT_DOWN) {
            applyStaffGalleryEditorRowDelta(row, 1);
        } else if (inputCode == GameInputState.INPUT_LEFT) {
            applyStaffGalleryEditorRowDelta(row, -1);
        }
    }

    private void applyStaffGalleryEditorRowDelta(StaffGalleryEditorRow row, int delta) {
        switch (row) {
            case FACE:
                GameSimulation.staffGallery.faceSpriteId = wrapGalleryIndex(
                        GameSimulation.staffGallery.faceSpriteId, delta, row.wrapCount);
                break;
            case BODY:
                GameSimulation.staffGallery.bodySpriteId = wrapGalleryIndex(
                        GameSimulation.staffGallery.bodySpriteId, delta, row.wrapCount);
                break;
            case FACING:
                GameSimulation.staffGallery.facingIndex = wrapGalleryIndex(
                        GameSimulation.staffGallery.facingIndex, delta, row.wrapCount);
                break;
            case ANIM_TOGGLE:
                GameSimulation.staffGallery.animEnabled = wrapGalleryIndex(
                        GameSimulation.staffGallery.animEnabled, delta, row.wrapCount);
                break;
            case BODY_GRID_TOGGLE:
                GameSimulation.staffGallery.showBodyGrid = wrapGalleryIndex(
                        GameSimulation.staffGallery.showBodyGrid, delta, row.wrapCount);
                break;
            case EXTENDED_FRAMES_TOGGLE:
                GameSimulation.staffGallery.showExtendedFrames = wrapGalleryIndex(
                        GameSimulation.staffGallery.showExtendedFrames, delta, row.wrapCount);
                break;
            default:
                break;
        }
    }

    private static final int DEV_PICKER_STATS_ROW_COUNT = 2;
    private static final int DEV_PICKER_RELEASED_LIST_ROWS = 6;

    private void handleScreenInputDevPicker() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN) {
            advanceDevPickerPage(1);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            advanceDevPickerPage(-1);
        }
        switch (DevPickerPage.fromId(GameSimulation.menuNav.pageIndex)) {
            case STATS:
                handleDevPickerStatsPageInput();
                break;
            case RELEASED_GAMES:
                handleDevPickerReleasedGamesPageInput();
                break;
            default:
                break;
        }
    }

    private void advanceDevPickerPage(int delta) {
        int nextPage = GameSimulation.menuNav.pageIndex + delta;
        if (nextPage < 0) {
            nextPage = DevPickerPage.PAGE_COUNT - 1;
        } else if (nextPage >= DevPickerPage.PAGE_COUNT) {
            nextPage = 0;
        }
        GameSimulation.menuNav.pageIndex = nextPage;
        GameSimulation.menuNav.listRowIndex = 0;
    }

    private void handleDevPickerStatsPageInput() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            advanceWrappedMenuRow(-1, DEV_PICKER_STATS_ROW_COUNT);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            advanceWrappedMenuRow(1, DEV_PICKER_STATS_ROW_COUNT);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK) {
            returnToStaffAssignFromDevPicker();
        }
    }

    private void returnToStaffAssignFromDevPicker() {
        GameSimulation.menuNav.scrollOffset = 0;
        GameSimulation.menuNav.pickerIndex = GameSimulation.menuNav.listRowIndex;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_STAFF_ASSIGN;
    }

    private void handleDevPickerReleasedGamesPageInput() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            advancePagedScrollGridUp(DEV_PICKER_RELEASED_LIST_ROWS, GameSimulation.devProject.pickerSlotCount);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            advancePagedScrollGridRight(DEV_PICKER_RELEASED_LIST_ROWS, GameSimulation.devProject.pickerSlotCount);
        }
        if (GameSimulation.input.actionCode != GameInputState.INPUT_BACK || !isDevPickerReleasedSelectionInRange()) {
            return;
        }
        openDevPickerReleasedGameSlotPick();
    }

    private boolean isDevPickerReleasedSelectionInRange() {
        return GameSimulation.menuNav.scrollOffset + GameSimulation.menuNav.listRowIndex
                < GameSimulation.devProject.pickerSlotCount;
    }

    private void openDevPickerReleasedGameSlotPick() {
        GameSimulation.menuNav.pickerIndex = GameSimulation.menuNav.scrollOffset + GameSimulation.menuNav.listRowIndex;
        GameSimulation.booth.subScreenPhase = DevSlotPickPhase.DEV_PICKER_RETURN.id;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_SLOT_PICK;
    }

    private void handleScreenInputDeskSwap() {
        handleDeskSwapGridNav();
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            handleDeskSwapCancel();
        }
        if (GameSimulation.input.actionCode != GameInputState.INPUT_BACK || !isDeskSwapSelectionInRange()) {
            return;
        }
        handleDeskSwapSelectConfirm();
    }

    private void handleDeskSwapGridNav() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN
                || GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            GameSimulation.menuNav.pickerIndex = (GameSimulation.menuNav.pickerIndex + 1) % 2;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            advanceWrappedMenuRow(-1, deskSwapGridRowCount());
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            advanceWrappedMenuRow(1, deskSwapGridRowCount());
        }
    }

    private int deskSwapGridRowCount() {
        return (GameSimulation.office.staffSlotCount - 1) / 2;
    }

    private int deskSwapFlatIndex() {
        return (1 - GameSimulation.menuNav.pickerIndex) + (GameSimulation.menuNav.listRowIndex * 2);
    }

    private boolean isDeskSwapSelectionInRange() {
        return deskSwapFlatIndex() < GameSimulation.menuNav.listItemCount;
    }

    private void handleDeskSwapCancel() {
        if (DeskSwapSelectPhase.PRIMARY.matches(GameSimulation.cutsceneOverlay.animTick)) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
        } else {
            GameSimulation.cutsceneOverlay.animTick = DeskSwapSelectPhase.PRIMARY.id;
        }
    }

    private void handleDeskSwapSelectConfirm() {
        switch (DeskSwapSelectPhase.fromId(GameSimulation.cutsceneOverlay.animTick)) {
            case PRIMARY:
                beginDeskSwapSecondarySelection();
                break;
            case SECONDARY:
                completeDeskSwap();
                break;
            default:
                break;
        }
    }

    private void beginDeskSwapSecondarySelection() {
        GameSimulation.deskSwap.primarySlot = deskSwapFlatIndex();
        GameSimulation.cutsceneOverlay.animTick = DeskSwapSelectPhase.SECONDARY.id;
        GameSimulation.cutsceneOverlay.step = 0;
    }

    private void completeDeskSwap() {
        GameSimulation.deskSwap.secondarySlot = deskSwapFlatIndex();
        if (GameSimulation.deskSwap.primarySlot != GameSimulation.deskSwap.secondarySlot) {
            swapDeskStaffAssignments(GameSimulation.deskSwap.primarySlot, GameSimulation.deskSwap.secondarySlot);
        }
        GameSimulation.cutsceneOverlay.animTick = DeskSwapSelectPhase.PRIMARY.id;
        GameSimulation.cutsceneOverlay.step = 10;
    }

    private void swapDeskStaffAssignments(int primaryFlatIndex, int secondaryFlatIndex) {
        int primaryDeskSlot = GameSimulation.menuNav.listItemIds[primaryFlatIndex];
        int secondaryDeskSlot = GameSimulation.menuNav.listItemIds[secondaryFlatIndex];
        int rosterScratch = GameSimulation.office.deskSlots[primaryDeskSlot].staffRosterId;
        GameSimulation.office.deskSlots[primaryDeskSlot].staffRosterId =
                GameSimulation.office.deskSlots[secondaryDeskSlot].staffRosterId;
        GameSimulation.office.deskSlots[secondaryDeskSlot].staffRosterId = rosterScratch;
        if (GameSimulation.office.deskSlots[primaryDeskSlot].staffRosterId >= 0) {
            GameSimulation.office.staffMembers[GameSimulation.office.deskSlots[primaryDeskSlot].staffRosterId].assignedDeskSlot =
                    primaryDeskSlot;
        }
        if (GameSimulation.office.deskSlots[secondaryDeskSlot].staffRosterId >= 0) {
            GameSimulation.office.staffMembers[GameSimulation.office.deskSlots[secondaryDeskSlot].staffRosterId].assignedDeskSlot =
                    secondaryDeskSlot;
        }
    }

    private boolean openYearEndReleaseMessageIfPendingDeltas() {
        if (!hasPendingYearStatDeltas()) {
            return false;
        }
        playYearEndStatsAnnouncementIfConfigured(sumPendingYearStatDeltas());
        GameSimulation.yearEndStats.displayMode = 0;
        this.runtime.gameSim.loadOfficeBackgroundTexture(4, GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex);
        GameSimulation.releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
        return true;
    }

    private int sumPendingYearStatDeltas() {
        int yearStatPointsSum = 0;
        for (int yearStatDeltaScanIndex = 0; yearStatDeltaScanIndex < 10; yearStatDeltaScanIndex++) {
            yearStatPointsSum += GameSimulation.yearEndStats.grid[yearStatDeltaScanIndex % 5][yearStatDeltaScanIndex / 5].delta;
        }
        return yearStatPointsSum;
    }

    private void playYearEndStatsAnnouncementIfConfigured(int yearStatPointsSum) {
        int announcementStringId = -1;
        if (GameSimulation.yearEndStats.displayMode == 0) {
            announcementStringId = yearStatPointsSum < 0 ? 1844 : 1845;
        } else if (GameSimulation.yearEndStats.displayMode == 1) {
            announcementStringId = yearStatPointsSum < 0 ? 2284 : 2285;
        }
        if (announcementStringId < 0) {
            return;
        }
        boolean negativeYearStats = yearStatPointsSum < 0;
        this.runtime.gameSim.playAudioTrack(1, negativeYearStats ? 2 : 1);
        GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex = negativeYearStats ? 1 : 0;
        this.runtime.gameSim.showAnnouncement(
                IkarStringUtil.formatIndexedPlaceholders(
                        GameSimulation.zzData.strings[announcementStringId],
                        GameSimulation.economy.activeCompanyName),
                14, 3);
    }

    private void handleScreenInputReleaseCutscene() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK && GameSimulation.cutsceneOverlay.ready == 1) {
            GameSimulation.cutsceneOverlay.ready = 0;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
            return;
        }
        return;
    }

    private void handleScreenInputItemShop() {
        handleStaffMenuPickerNav(GameSimulation.menuNav.listItemCount);
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            handleItemShopCancel();
            return;
        }
        if (GameSimulation.input.actionCode != GameInputState.INPUT_BACK
                && GameSimulation.input.actionCode != GameInputState.INPUT_OK) {
            return;
        }
        ItemCatalogEntry selectedItem = selectedItemShopCatalogItem();
        if (GameSimulation.booth.subScreenPhase != ItemShopPhase.USE.id) {
            if (ItemShopPhase.PURCHASE.matches(GameSimulation.booth.subScreenPhase)) {
                confirmItemShopPurchase(selectedItem);
            }
            return;
        }
        confirmItemShopUse(selectedItem);
    }

    private ItemCatalogEntry selectedItemShopCatalogItem() {
        GameSimulation.catalog.selectedItemCatalogIndex = GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.pickerIndex];
        return GameSimulation.catalog.itemCatalogEntries[GameSimulation.catalog.selectedItemCatalogIndex];
    }

    private void handleItemShopCancel() {
        if (ItemShopPhase.USE.matches(GameSimulation.booth.subScreenPhase)) {
            GameSimulation.items.useRules.cancelUseSession();
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
            return;
        }
        openItemShopPortraitMessage(GameSimulation.zzData.strings[1846], 0, 1);
        this.runtime.gameSim.triggerGamePhase(3);
    }

    private void openItemShopPortraitMessage(String messageText, int returnScreenId, int messageKind) {
        this.runtime.gameSim.openMessageScreen(
                messageText,
                returnScreenId,
                messageKind,
                14,
                4,
                GameSimulation.message.dialogPortraitSlots[GameSimulation.message.dialogPortraitSlotIndex].name,
                GameSimulation.message.dialogPortraitSlots[GameSimulation.message.dialogPortraitSlotIndex].bodySpriteId,
                GameSimulation.message.dialogPortraitSlots[GameSimulation.message.dialogPortraitSlotIndex].faceSpriteId);
    }

    private void confirmItemShopPurchase(ItemCatalogEntry item) {
        if (GameSimulation.economy.moneyYenMan < GameSimulation.calcItemCatalogPriceMan(GameSimulation.catalog.selectedItemCatalogIndex)) {
            openInsufficientFundsConfirm(GameSimulation.screenNav.screenId);
            return;
        }
        if (item.ownedCount >= 99) {
            openItemShopPortraitMessage(
                    IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2174], item.name),
                    GameSimulation.screenNav.screenId,
                    1);
            return;
        }
        GameSimulation.economy.addMoney(-GameSimulation.calcItemCatalogPriceMan(GameSimulation.catalog.selectedItemCatalogIndex), 3);
        GameSimulation.itemShop.introRemainingShows--;
        item.ownedCount = item.ownedCount + 1;
        openItemShopPortraitMessage(
                IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2173], item.name),
                0,
                1);
        GameSimulation.message.pendingMessageActionId = 13;
    }

    private void confirmItemShopUse(ItemCatalogEntry item) {
        if (item.useKind == 1 && GameSimulation.devProject.progress <= 0) {
            this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[2177], ScreenNavigationState.SCREEN_ITEM_SHOP);
            return;
        }
        if (GameSimulation.items.useRules.isInstantUseType(item.typeId)) {
            GameSimulation.items.useRules.beginUseSession(GameSimulation.catalog.selectedItemCatalogIndex);
            applyInstantItemShopUse(item);
            return;
        }
        char rejectReason = GameSimulation.items.useRules.rejectStatBoostUseReason(
                item, GameSimulation.catalog.selectedItemCatalogIndex);
        if (rejectReason == ItemUseRules.REJECT_INSUFFICIENT_DEV_POINTS) {
            this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[2175], GameSimulation.screenNav.screenId);
            return;
        }
        if (rejectReason == ItemUseRules.REJECT_STAT_AT_CAP) {
            this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[2176], GameSimulation.screenNav.screenId);
            return;
        }
        GameSimulation.items.useRules.beginUseSession(GameSimulation.catalog.selectedItemCatalogIndex);
        openItemShopStaffPicker();
    }

    private void applyInstantItemShopUse(ItemCatalogEntry item) {
        GameSimulation.items.useRules.recordUse(item);
        GameSimulation.items.useRules.completeUseSessionConsume();
        if (GameSimulation.items.useRules.isStaminaRestoreType(item.typeId)) {
            GameSimulation.items.useRules.applyStaminaRestoreAllDesks();
            GameSimulation.message.pendingMessageActionId = 14;
        }
        this.runtime.gameSim.showMessageDialog(
                IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1509], item.name),
                0);
    }

    private void rebuildTrainingStaffListFromOccupiedDesks() {
        GameSimulation.trainingStaffRoster.listCount = 0;
        for (int staffSlotIndex = 1; staffSlotIndex < GameSimulation.office.staffSlotCount; staffSlotIndex++) {
            int staffRosterId = GameSimulation.office.officeDeskAssignments[staffSlotIndex].staffRosterId;
            if (staffRosterId >= 0) {
                int trainingStaffWriteIndex = GameSimulation.trainingStaffRoster.listCount;
                GameSimulation.trainingStaffRoster.listCount = trainingStaffWriteIndex + 1;
                GameSimulation.trainingStaffRoster.rosterIds[trainingStaffWriteIndex] = staffRosterId;
            }
        }
    }

    private void openItemShopStaffPicker() {
        rebuildTrainingStaffListFromOccupiedDesks();
        GameSimulation.menuNav.screenStates[ScreenNavigationState.SCREEN_ITEM_SHOP].pickerSnapshot = GameSimulation.menuNav.pickerIndex;
        GameSimulation.menuNav.screenStates[ScreenNavigationState.SCREEN_ITEM_SHOP].scrollOffset = GameSimulation.menuNav.scrollOffset;
        GameSimulation.menuNav.pageIndex = 0;
        GameSimulation.menuNav.scrollOffset = 0;
        GameSimulation.menuNav.pickerIndex = 0;
        GameSimulation.menuNav.listRowIndex = 0;
        GameSimulation.booth.subScreenPhase = StaffMenuPhase.ITEM_SHOP_STAFF.id;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_STAFF_MENU;
    }

    private static final int ITEM_USE_DIRECTOR_ROWS_PER_PAGE = 5;

    private void handleScreenInputItemUse() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            advanceWrappedMenuRow(-1, ITEM_USE_DIRECTOR_ROWS_PER_PAGE);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            advanceWrappedMenuRow(1, ITEM_USE_DIRECTOR_ROWS_PER_PAGE);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN) {
            advanceWrappedMenuListPage(1, ITEM_USE_DIRECTOR_ROWS_PER_PAGE);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            advanceWrappedMenuListPage(-1, ITEM_USE_DIRECTOR_ROWS_PER_PAGE);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            returnToDevBudgetFromDirectorPicker(false);
            return;
        }
        if (GameSimulation.input.actionCode != GameInputState.INPUT_BACK
                && GameSimulation.input.actionCode != GameInputState.INPUT_OK) {
            return;
        }
        if (!isItemUseDirectorSelectionInRange()) {
            return;
        }
        GameSimulation.catalog.selectedDirectorIndex =
                GameSimulation.menuNav.listItemIds[itemUseDirectorFlatIndex()];
        returnToDevBudgetFromDirectorPicker(true);
    }

    private int menuListLastPageIndex(int rowsPerPage) {
        return (GameSimulation.menuNav.listItemCount - 1) / rowsPerPage;
    }

    private void advanceWrappedMenuListPage(int delta, int rowsPerPage) {
        int nextPage = GameSimulation.menuNav.pageIndex + delta;
        if (nextPage < 0) {
            GameSimulation.menuNav.pageIndex = menuListLastPageIndex(rowsPerPage);
        } else if (nextPage > menuListLastPageIndex(rowsPerPage)) {
            GameSimulation.menuNav.pageIndex = 0;
        } else {
            GameSimulation.menuNav.pageIndex = nextPage;
        }
    }

    private int itemUseDirectorFlatIndex() {
        return (GameSimulation.menuNav.pageIndex * ITEM_USE_DIRECTOR_ROWS_PER_PAGE)
                + GameSimulation.menuNav.listRowIndex;
    }

    private boolean isItemUseDirectorSelectionInRange() {
        return itemUseDirectorFlatIndex() < GameSimulation.menuNav.listItemCount;
    }

    private void returnToDevBudgetFromDirectorPicker(boolean markBackKeyHandled) {
        if (GameSimulation.confirm.returnScreenId == ScreenNavigationState.SCREEN_DEV_BUDGET) {
            GameSimulation.menuNav.listRowIndex = 3;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_BUDGET;
        } else {
            GameSimulation.menuNav.listRowIndex = 2;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_BUDGET_CONFIRM;
        }
        if (markBackKeyHandled) {
            GameSimulation.input.backKeyHandledFlag = 1;
        }
    }

    private void handleScreenInputEngineContractConfirm() {
        int inputCode = GameSimulation.input.actionCode;
        if (inputCode == GameInputState.INPUT_MENU) {
            inputCode = GameInputState.INPUT_BACK;
        }
        if (inputCode == GameInputState.INPUT_DOWN) {
            int nextPickerIndex = GameSimulation.menuNav.pickerIndex + 1;
            GameSimulation.menuNav.pickerIndex = nextPickerIndex;
            if (nextPickerIndex > GameSimulation.menuNav.listItemCount - 1) {
                GameSimulation.menuNav.pickerIndex = 0;
            }
            return;
        }
        if (inputCode == GameInputState.INPUT_LEFT) {
            int prevPickerIndex = GameSimulation.menuNav.pickerIndex - 1;
            GameSimulation.menuNav.pickerIndex = prevPickerIndex;
            if (prevPickerIndex < 0) {
                GameSimulation.menuNav.pickerIndex = GameSimulation.menuNav.listItemCount - 1;
            }
            return;
        }
        if (inputCode == GameInputState.INPUT_CANCEL) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_ENGINE_CONTRACT_LIST;
            return;
        }
        if (inputCode == GameInputState.INPUT_BACK
                || inputCode == GameInputState.INPUT_OK) {
            if (GameSimulation.devProject.progress > 0) {
                this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[1431], 0);
                return;
            }
            GameSimulation.input.backKeyHandledFlag = 1;
            int contractSlotIndex = GameSimulation.menuNav.listItemIds[GameSimulation.menuNav.pickerIndex];
            this.runtime.gameSim.beginEngineContractFromOffer(contractSlotIndex);
            return;
        }
        return;
    }

    private static final int TRAINING_POINTS_INITIAL_BUDGET = 20;
    private static final int TRAINING_POINTS_HIGH_BUDGET_THRESHOLD = 40;

    private void handleScreenInputTrainingPoints() {
        switch (TrainingPointsPhase.fromId(GameSimulation.booth.subScreenPhase)) {
            case CHOICE:
                if (handleTrainingPointsChoiceInput()) {
                    applyTrainingPointsInputFooter();
                }
                break;
            case BUDGET:
                handleTrainingPointsBudgetInput();
                break;
            case ITEM_USE_CUTSCENE:
                handleTrainingPointsItemUseCutsceneInput();
                break;
            case BUBBLE_GAME:
                handleTrainingPointsBubbleGameInput();
                break;
            case RESULT:
                handleTrainingPointsResultInput();
                applyTrainingPointsInputFooter();
                break;
            default:
                break;
        }
    }

    private void applyTrainingPointsInputFooter() {
        GameSimulation.projectBanner.scrollMode = 0;
    }

    private void toggleTrainingPointsChoicePicker() {
        GameSimulation.menuNav.pickerIndex = (GameSimulation.menuNav.pickerIndex + 1) % 2;
    }

    private boolean handleTrainingPointsChoiceInput() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN
                || GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            toggleTrainingPointsChoicePicker();
        }
        if (GameSimulation.input.actionCode != GameInputState.INPUT_BACK) {
            return false;
        }
        if (GameSimulation.menuNav.pickerIndex == 0) {
            return beginTrainingPointsBudgetPhase();
        }
        StaffMember staff = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId];
        GameSimulation.startOfficeEntityAction(staff.officeEntityIndex, 23, 40, 0, 1);
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
        return true;
    }

    private boolean beginTrainingPointsBudgetPhase() {
        if (GameSimulation.economy.totalDevPoints == 0) {
            this.runtime.gameSim.showMessageDialog(
                    GameSimulation.zzData.strings[2169], ScreenNavigationState.SCREEN_TRAINING_POINTS);
            return false;
        }
        if (GameSimulation.economy.moneyYenMan < GameSimulation.trainingPoints.trainingPointsAwarded) {
            this.runtime.gameSim.showMessageDialog(
                    GameSimulation.zzData.strings[2170], ScreenNavigationState.SCREEN_TRAINING_POINTS);
            return false;
        }
        GameSimulation.trainingPoints.trainingPointsBudget = TRAINING_POINTS_INITIAL_BUDGET;
        if (TRAINING_POINTS_INITIAL_BUDGET > GameSimulation.economy.totalDevPoints) {
            GameSimulation.trainingPoints.trainingPointsBudget = GameSimulation.economy.totalDevPoints;
        }
        this.runtime.gameSim.triggerGamePhase(11);
        GameSimulation.menuNav.pickerIndex = 1;
        GameSimulation.booth.subScreenPhase = TrainingPointsPhase.BUDGET.id;
        return false;
    }

    private void handleTrainingPointsBudgetInput() {
        handleTrainingPointsBudgetNav();
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            GameSimulation.menuNav.pickerIndex = 0;
            GameSimulation.booth.subScreenPhase = TrainingPointsPhase.CHOICE.id;
            return;
        }
        if (GameSimulation.input.actionCode != GameInputState.INPUT_BACK) {
            return;
        }
        if (GameSimulation.cutsceneOverlay.animTick != 0) {
            dismissTrainingPointsBudgetCutscene();
            return;
        }
        rollTrainingPointsSession();
    }

    private void handleTrainingPointsBudgetNav() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP
                || GameSimulation.input.actionCode == GameInputState.INPUT_DOWN) {
            adjustTrainingPointsBudget(1);
        } else if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT
                || GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            adjustTrainingPointsBudget(-1);
        }
    }

    private void adjustTrainingPointsBudget(int delta) {
        if (delta > 0) {
            int nextBudget = GameSimulation.trainingPoints.trainingPointsBudget + 1;
            GameSimulation.trainingPoints.trainingPointsBudget = nextBudget;
            if (nextBudget > GameSimulation.economy.totalDevPoints) {
                GameSimulation.trainingPoints.trainingPointsBudget = GameSimulation.economy.totalDevPoints;
            }
        } else {
            int prevBudget = GameSimulation.trainingPoints.trainingPointsBudget - 1;
            GameSimulation.trainingPoints.trainingPointsBudget = prevBudget;
            if (prevBudget <= 0) {
                GameSimulation.trainingPoints.trainingPointsBudget = 1;
            }
        }
        this.runtime.gameSim.triggerGamePhase(11);
    }

    private void dismissTrainingPointsBudgetCutscene() {
        if (GameSimulation.cutsceneOverlay.ready != 1) {
            return;
        }
        GameSimulation.cutsceneOverlay.ready = 0;
        GameSimulation.cutsceneOverlay.animTick = 0;
        GameSimulation.booth.subScreenPhase = TrainingPointsPhase.RESULT.id;
        GameSimulation.trainingPoints.trainingActiveStatIndex = GameSimulation.trainingPoints.reviewStatCategoryIndex;
        if (GameSimulation.trainingPoints.trainingResultOutcomeKind == 0) {
            GameSimulation.trainingPoints.trainingActiveStatIndex = 4;
        } else {
            StaffMember staff = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId];
            GameSimulation.startOfficeEntityAction(staff.officeEntityIndex, 21, 40, 0, 1);
        }
        GameSimulation.trainingPoints.trainingAnimTick = GameSimulation.trainingPoints.itemEffectDurationWeeks;
        GameSimulation.trainingPoints.trainingDialogSpeedMultiplier = 4;
        if (GameSimulation.trainingPoints.trainingResultOutcomeKind == 1) {
            GameSimulation.trainingPoints.trainingResultRevealFlag = 0;
            GameSimulation.trainingPoints.trainingComboCounter = 40;
            GameSimulation.trainingPoints.trainingDialogText = IkarStringUtil.formatIndexedPlaceholders(
                    GameSimulation.zzData.strings[68],
                    GameSimulation.trainingPoints.reviewStatCategoryNames[GameSimulation.trainingPoints.reviewStatCategoryIndex]
                            + "\t" + GameSimulation.trainingPoints.itemEffectDurationWeeks);
            return;
        }
        if (GameSimulation.devProject.isEngineUpgrade()) {
            openDevProjectTrainingItemReleaseMessage(
                    IkarStringUtil.formatIndexedPlaceholders(
                            GameSimulation.zzData.strings[2168],
                            GameSimulation.trainingPoints.reviewStatCategoryNames[GameSimulation.trainingPoints.reviewStatCategoryIndex]));
            return;
        }
        if (!GameSimulation.devProject.isTraining()) {
            GameSimulation.trainingPoints.trainingResultRevealFlag = 1;
            GameSimulation.trainingPoints.trainingComboCounter = 43;
            GameSimulation.trainingPoints.trainingDialogText = IkarStringUtil.formatIndexedPlaceholders(
                    GameSimulation.zzData.strings[70], String.valueOf(GameSimulation.trainingPoints.itemEffectDurationWeeks));
            return;
        }
        openDevProjectTrainingItemReleaseMessage(
                IkarStringUtil.formatIndexedPlaceholders(
                        GameSimulation.zzData.strings[2167],
                        GameSimulation.trainingPoints.reviewStatCategoryNames[GameSimulation.trainingPoints.reviewStatCategoryIndex]));
    }

    private void openDevProjectTrainingItemReleaseMessage(String announcementText) {
        if (GameSimulation.trainingPoints.itemEffectDurationWeeks > 0) {
            GameSimulation.trainingPoints.trainingDialogText = IkarStringUtil.formatIndexedPlaceholders(
                    GameSimulation.zzData.strings[69],
                    GameSimulation.trainingPoints.reviewStatCategoryNames[GameSimulation.trainingPoints.reviewStatCategoryIndex]
                            + "\t" + GameSimulation.trainingPoints.itemEffectDurationWeeks);
        }
        this.runtime.gameSim.showAnnouncement(announcementText, 16, 3);
        openTrainingReleaseMessage(1 - GameSimulation.trainingPoints.trainingResultOutcomeKind, 7);
    }

    private void openTrainingReleaseMessage(int officeBgIndex, int releasePhase) {
        GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex = officeBgIndex;
        this.runtime.gameSim.loadOfficeBackgroundTexture(4, officeBgIndex);
        GameSimulation.releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
        GameSimulation.releaseCutscene.releaseCutscenePhase = releasePhase;
    }

    private void rollTrainingPointsSession() {
        GameSimulation.economy.addMoney(-GameSimulation.trainingPoints.trainingPointsAwarded, 0);
        GameSimulation.economy.totalDevPoints -= GameSimulation.trainingPoints.trainingPointsBudget;
        resetTrainingBubbleValues();
        GameSimulation.trainingPoints.trainingSuccessPercentDisplay =
                GameSimulation.trainingPoints.trainingSuccessPercentDisplay + (GameSimulation.randomInt(11) - 5);
        GameSimulation.trainingPoints.trainingResultOutcomeKind =
                GameSimulation.randomInt(100) < GameSimulation.trainingPoints.trainingSuccessPercentDisplay ? 1 : 0;
        GameSimulation.trainingPoints.itemEffectDurationWeeks = computeTrainingSessionEffectWeeks();
        clampTrainingSessionEffectWeeks();
        GameSimulation.cutsceneOverlay.animTick = 1;
        GameSimulation.screenNav.previousScreenId = -1;
    }

    private void resetTrainingBubbleValues() {
        for (int bubbleStatSlotIndex = 0; bubbleStatSlotIndex < 5; bubbleStatSlotIndex++) {
            GameSimulation.trainingPoints.trainingBubbles[bubbleStatSlotIndex].statValue = 0;
        }
    }

    private int computeTrainingSkillWeightSum() {
        int rosterId = GameSimulation.office.selectedStaffRosterId;
        switch (GameSimulation.trainingPoints.reviewStatCategoryIndex) {
            case 0:
                return ((GameSimulation.getStaffStatPoints(rosterId, 0) * 66) / 100)
                        + ((GameSimulation.getStaffStatPoints(rosterId, 1) * 33) / 100);
            case 1:
                return ((GameSimulation.getStaffStatPoints(rosterId, 0) * 33) / 100)
                        + ((GameSimulation.getStaffStatPoints(rosterId, 1) * 66) / 100);
            case 2:
                return ((GameSimulation.getStaffStatPoints(rosterId, 2) * 80) / 100)
                        + ((GameSimulation.getStaffStatPoints(rosterId, 0) * 20) / 100);
            case 3:
                return ((GameSimulation.getStaffStatPoints(rosterId, 3) * 80) / 100)
                        + ((GameSimulation.getStaffStatPoints(rosterId, 1) * 20) / 100);
            default:
                return 0;
        }
    }

    private int computeTrainingSessionEffectWeeks() {
        int trainingSkillWeightSum = computeTrainingSkillWeightSum();
        int effectWeeks = trainingSkillWeightSum >= 100 ? 20 : trainingSkillWeightSum / 5;
        effectWeeks += GameSimulation.staffDevStats.stats.get(GameSimulation.trainingPoints.reviewStatCategoryIndex) / 10;
        if (GameSimulation.trainingPoints.trainingPointsBudget >= TRAINING_POINTS_HIGH_BUDGET_THRESHOLD) {
            effectWeeks += 20;
        } else {
            effectWeeks += GameSimulation.trainingPoints.trainingPointsBudget / 2;
        }
        effectWeeks += GameSimulation.randomInt(11) - 5;
        if (GameSimulation.randomInt(5) == 0) {
            effectWeeks = (effectWeeks * 130) / 100;
        }
        if (effectWeeks < 12) {
            effectWeeks = GameSimulation.randomInt(6) + 11;
        }
        if (GameSimulation.trainingPoints.trainingResultOutcomeKind == 0 && effectWeeks >= 18) {
            effectWeeks = GameSimulation.randomInt(5) + 18;
        }
        return effectWeeks;
    }

    private void clampTrainingSessionEffectWeeks() {
        TrainingPointsState trainingPoints = GameSimulation.trainingPoints;
        trainingPoints.itemEffectDurationWeeks = GameSimulation.staffDevStats.clampItemEffectDurationWeeks(
                trainingPoints.reviewStatCategoryIndex,
                trainingPoints.trainingResultOutcomeKind,
                trainingPoints.itemEffectDurationWeeks);
    }

    private void handleTrainingPointsItemUseCutsceneInput() {
        if (GameSimulation.input.actionCode != GameInputState.INPUT_BACK
                || GameSimulation.cutsceneOverlay.ready != 1) {
            return;
        }
        ItemCatalogEntry selectedItem =
                GameSimulation.catalog.itemCatalogEntries[GameSimulation.catalog.selectedItemCatalogIndex];
        GameSimulation.cutsceneOverlay.ready = 0;
        String itemUseAnnouncementText = resolveItemUseCutsceneAnnouncement(selectedItem);
        if (itemUseAnnouncementText == null) {
            return;
        }
        this.runtime.gameSim.showAnnouncement(itemUseAnnouncementText, 15, 3);
        this.runtime.gameSim.loadOfficeBackgroundTexture(4, GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex);
        GameSimulation.releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
    }

    private String resolveItemUseCutsceneAnnouncement(ItemCatalogEntry selectedItem) {
        if (selectedItem.typeId <= 4) {
            if (selectedItem.typeId <= 3) {
                beginItemUseStatRevealCutscene();
                return null;
            }
            if (GameSimulation.trainingPoints.itemEffectDurationWeeks == 0) {
                this.runtime.gameSim.playAudioTrack(1, 2);
                GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex = 1;
                return GameSimulation.zzData.strings[2165];
            }
            this.runtime.gameSim.playAudioTrack(1, 1);
            GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex = 0;
            GameSimulation.releaseCutscene.releaseCutscenePhase = 8;
            return IkarStringUtil.formatIndexedPlaceholders(
                    GameSimulation.zzData.strings[2164], String.valueOf(GameSimulation.trainingPoints.itemEffectDurationWeeks));
        }
        if (GameSimulation.trainingPoints.itemEffectDurationWeeks == 0) {
            this.runtime.gameSim.playAudioTrack(1, 2);
            GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex = 1;
            return GameSimulation.zzData.strings[2161];
        }
        this.runtime.gameSim.playAudioTrack(1, 1);
        GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex = 2;
        GameSimulation.releaseCutscene.releaseCutsceneReviewTier = 1;
        return IkarStringUtil.formatIndexedPlaceholders(
                GameSimulation.zzData.strings[2162], String.valueOf(GameSimulation.trainingPoints.itemEffectDurationWeeks));
    }

    private void beginItemUseStatRevealCutscene() {
        GameSimulation.cutsceneOverlay.animTick = 0;
        GameSimulation.booth.subScreenPhase = TrainingPointsPhase.RESULT.id;
        GameSimulation.trainingPoints.trainingActiveStatIndex = GameSimulation.trainingPoints.reviewStatCategoryIndex;
        GameSimulation.trainingPoints.trainingAnimTick = GameSimulation.trainingPoints.itemEffectDurationWeeks;
        GameSimulation.trainingPoints.trainingDialogSpeedMultiplier = 4;
        GameSimulation.trainingPoints.trainingResultRevealFlag = 0;
        if (GameSimulation.trainingPoints.trainingAnimTick == 0) {
            GameSimulation.trainingPoints.trainingComboCounter = 43;
            GameSimulation.trainingPoints.trainingDialogText = IkarStringUtil.formatIndexedPlaceholders(
                    GameSimulation.zzData.strings[2166],
                    GameSimulation.trainingPoints.reviewStatCategoryNames[GameSimulation.trainingPoints.reviewStatCategoryIndex]);
        } else {
            GameSimulation.trainingPoints.trainingComboCounter = 40;
            GameSimulation.trainingPoints.trainingDialogText = IkarStringUtil.formatIndexedPlaceholders(
                    GameSimulation.zzData.strings[68],
                    GameSimulation.trainingPoints.reviewStatCategoryNames[GameSimulation.trainingPoints.reviewStatCategoryIndex]
                            + "\t" + GameSimulation.trainingPoints.itemEffectDurationWeeks);
        }
    }

    private void handleTrainingPointsBubbleGameInput() {
        if (GameSimulation.input.actionCode != GameInputState.INPUT_BACK
                || GameSimulation.cutsceneOverlay.ready != 1) {
            return;
        }
        GameSimulation.cutsceneOverlay.ready = 0;
        GameSimulation.trainingPoints.trainingBubbleWaitFlag = 0;
        applyOutsourceStaffTrainingBonusIfNeeded();
        if (TrainingPointsFocus.PROGRAMMER.matches(GameSimulation.menuNav.pageIndex)) {
            this.runtime.gameSim.triggerGamePhase(12);
        } else {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
        }
        applyTrainingBubbleStatGains();
        GameSimulation.projectBanner.scrollMode = 0;
    }

    private void applyOutsourceStaffTrainingBonusIfNeeded() {
        StaffMember staff = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId];
        if (staff.hireRoleCategory == 0) {
            return;
        }
        int jobTitleIndex = staff.jobTitleIndex;
        StaffDevStatsState.ProjectStats stats = GameSimulation.staffDevStats.stats;
        stats.fun = stats.fun + GameSimulation.office.staffMembers[jobTitleIndex].outsourceJobWeeks;
        stats.fans = stats.fans + GameSimulation.office.staffMembers[jobTitleIndex].outsourceJobStatGain;
        if (stats.fun > 100) {
            stats.fun = 100;
        }
        if (stats.fans > 100) {
            stats.fans = 100;
        }
    }

    private void applyTrainingBubbleStatGains() {
        StaffDevStatsState.ProjectStats stats = GameSimulation.staffDevStats.stats;
        for (int statSlotIndex = 0; statSlotIndex < 5; statSlotIndex++) {
            stats.add(statSlotIndex, GameSimulation.trainingPoints.trainingBubbles[statSlotIndex].statValue);
        }
    }

    private void handleTrainingPointsResultInput() {
        if (GameSimulation.input.actionCode != GameInputState.INPUT_BACK
                || GameSimulation.cutsceneOverlay.ready != 1) {
            return;
        }
        GameSimulation.cutsceneOverlay.ready = 0;
        GameSimulation.trainingPoints.trainingBubbleWaitFlag = 0;
        if (GameSimulation.trainingPoints.itemUseCutsceneActive == 0) {
            openTrainingPointsResultMessage(buildTrainingPointsResultMessage());
            return;
        }
        GameSimulation.staffDevStats.stats.add(GameSimulation.trainingPoints.reviewStatCategoryIndex,
                GameSimulation.trainingPoints.itemEffectDurationWeeks);
        GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
    }

    private String buildTrainingPointsResultMessage() {
        if (GameSimulation.trainingPoints.trainingResultOutcomeKind == 1) {
            if (GameSimulation.trainingPoints.reviewStatCategoryIndex >= 0 && GameSimulation.trainingPoints.reviewStatCategoryIndex <= 3) {
                GameSimulation.staffDevStats.stats.add(GameSimulation.trainingPoints.reviewStatCategoryIndex,
                        GameSimulation.trainingPoints.itemEffectDurationWeeks);
            }
            String itemUseStatBoostPrefix = GameSimulation.zzData.strings[2158];
            if (GameSimulation.devProject.isEngineUpgrade() || GameSimulation.devProject.isTraining()) {
                return itemUseStatBoostPrefix + GameSimulation.zzData.strings[2159];
            }
            StaffDevStatsState.ProjectStats stats = GameSimulation.staffDevStats.stats;
            stats.fun = stats.fun + 20;
            if (stats.fun > 100) {
                stats.fun = 100;
            }
            return itemUseStatBoostPrefix + GameSimulation.zzData.strings[2160];
        }
        if (GameSimulation.trainingPoints.reviewStatCategoryIndex >= 0 && GameSimulation.trainingPoints.reviewStatCategoryIndex <= 3) {
            StaffDevStatsState.ProjectStats stats = GameSimulation.staffDevStats.stats;
            stats.creativity = stats.creativity + GameSimulation.trainingPoints.itemEffectDurationWeeks;
            if (GameSimulation.devProject.isGame()) {
                stats.fun = stats.fun - 15;
                if (stats.fun < 0) {
                    stats.fun = 0;
                }
            }
        }
        return GameSimulation.zzData.strings[GameSimulation.randomInt(3) + 2155];
    }

    private void openTrainingPointsResultMessage(String messageText) {
        StaffMember staff = GameSimulation.office.staffMembers[GameSimulation.office.selectedStaffRosterId];
        this.runtime.gameSim.openMessageScreen(
                messageText, 0, 1, 14, 4, staff.defaultName, staff.bodySpriteId, staff.faceSpriteId);
    }

    private static final int GAME_EXPO_BOOTH_ROW_COUNT = 5;

    private void handleScreenInputGameExpoBooth() {
        int inputCode = GameSimulation.input.actionCode;
        if (inputCode == GameInputState.INPUT_UP || inputCode == GameInputState.INPUT_LEFT) {
            advanceWrappedMenuRow(-1, GAME_EXPO_BOOTH_ROW_COUNT);
        } else if (inputCode == GameInputState.INPUT_RIGHT || inputCode == GameInputState.INPUT_DOWN) {
            advanceWrappedMenuRow(1, GAME_EXPO_BOOTH_ROW_COUNT);
        } else if (inputCode == GameInputState.INPUT_BACK || inputCode == GameInputState.INPUT_CANCEL) {
            skipGameExpoBoothAttendance();
        } else if (inputCode == GameInputState.INPUT_OK) {
            confirmGameExpoBoothSelection();
        }
    }

    private void skipGameExpoBoothAttendance() {
        this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[1370], 0);
    }

    private void confirmGameExpoBoothSelection() {
        int selectedRow = GameSimulation.menuNav.listRowIndex;
        if (selectedRow > 0
                && GameSimulation.economy.moneyYenMan < CompanyEconomyState.themeSalesPointThresholds[selectedRow]) {
            openInsufficientFundsConfirm(GameSimulation.screenNav.screenId);
            return;
        }
        if (selectedRow == 0) {
            this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[1370], 0);
            return;
        }
        completeBoothTierPurchase(selectedRow);
    }

    private void completeBoothTierPurchase(int selectedBoothTierIndex) {
        GameSimulation.booth.consoleTierIndex = selectedBoothTierIndex;
        applyBoothTierPurchasePerkFlags(selectedBoothTierIndex);
        GameSimulation.economy.addMoney(-CompanyEconomyState.themeSalesPointThresholds[selectedBoothTierIndex], 4);
        this.runtime.gameSim.showMessageDialog(buildBoothTierPurchaseMessage(selectedBoothTierIndex), 0);
        GameSimulation.message.pendingMessageActionId = 15;
    }

    private void applyBoothTierPurchasePerkFlags(int selectedBoothTierIndex) {
        if (selectedBoothTierIndex < 4) {
            if (GameSimulation.perks.perkShortFlags[60] == 0) {
                GameSimulation.perks.perkShortFlags[60] = 1;
            }
            return;
        }
        if (GameSimulation.perks.perkShortFlags[61] == 0 && GameSimulation.perks.perkShortFlags[60] == 2) {
            GameSimulation.perks.perkShortFlags[61] = 1;
        }
    }

    private String buildBoothTierPurchaseMessage(int selectedBoothTierIndex) {
        String boothTierPurchaseMessage = GameSimulation.zzData.strings[1371]
                + GameSimulation.zzData.strings[selectedBoothTierIndex + 1372];
        if (selectedBoothTierIndex != 4) {
            return boothTierPurchaseMessage;
        }
        GameSimulation.booth.paradeVisitorBonusTier = 0;
        return boothTierPurchaseMessage + IkarStringUtil.formatIndexedPlaceholders(
                GameSimulation.zzData.strings[GameSimulation.booth.paradeVisitorBonusTier + 1820],
                GameSimulation.economy.activeCompanyName);
    }

    private static final int EDUCATION_PICKER_COUNT = 5;
    private static final int CONSOLE_RELEASE_ROW_COUNT = 4;

    private void handleScreenInputConventionOrLateScreens() {
        switch (GameSimulation.screenNav.screenId) {
            case ScreenNavigationState.SCREEN_CONVENTION:
                handleScreenInputConvention();
                break;
            case ScreenNavigationState.SCREEN_YEAR_STATS:
                handleScreenInputYearStats();
                break;
            case ScreenNavigationState.SCREEN_EDUCATION_PICKER:
                handleScreenInputEducationPicker();
                break;
            case ScreenNavigationState.SCREEN_EDUCATION_SHOP:
                handleScreenInputEducationShop();
                break;
            case ScreenNavigationState.SCREEN_EDUCATION_RESULT:
                handleScreenInputEducationResult();
                break;
            case ScreenNavigationState.SCREEN_HALL_OF_FAME:
                handleScreenInputHallOfFame();
                break;
            case ScreenNavigationState.SCREEN_CONSOLE_RELEASE:
                handleScreenInputConsoleRelease();
                break;
            case ScreenNavigationState.SCREEN_GAME_OVER:
                handleScreenInputGameOver();
                break;
            case ScreenNavigationState.SCREEN_ENDING:
                handleScreenInputEnding();
                break;
            case ScreenNavigationState.SCREEN_HOF_EDIT:
                handleScreenInputHofEdit();
                break;
            case ScreenNavigationState.SCREEN_GOTY:
                handleScreenInputGoty();
                break;
            case ScreenNavigationState.SCREEN_DEBUG:
                handleScreenInputDebugWindow();
                break;
            default:
                break;
        }
    }

    private void handleScreenInputConvention() {
        if (conventionScreenInputHandler == null) {
            conventionScreenInputHandler = new ConventionScreenInputHandler(
                    this::advanceBoothGridNavigation,
                    this::isBoothMenuSelectionInRange,
                    this::boothSelectedMenuItemId,
                    this::openInsufficientFundsConfirm,
                    () -> this.runtime.gameSim);
        }
        conventionScreenInputHandler.handleInput();
    }

    private void handleScreenInputEducationPicker() {
        handleStaffMenuPickerNav(EDUCATION_PICKER_COUNT);
    }

    private void handleScreenInputYearStats() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK && GameSimulation.cutsceneOverlay.ready == 1) {
            GameSimulation.cutsceneOverlay.ready = 0;
            for (int yearStatCellIndex = 0; yearStatCellIndex < 10; yearStatCellIndex++) {
                YearStatCell yearStatCell = GameSimulation.yearEndStats.grid[yearStatCellIndex % 5][yearStatCellIndex / 5];
                yearStatCell.points = yearStatCell.points + yearStatCell.delta;
                yearStatCell.delta = 0;
            }
            if (GameSimulation.cutsceneOverlay.returnScreenId == ScreenNavigationState.SCREEN_BOOTH) {
                GameSimulation.booth.subScreenPhase = 7;
            }
            GameSimulation.menuNav.pageIndex = GameSimulation.menuNav.screenStates[ScreenNavigationState.SCREEN_BOOTH].listPageIndex;
            GameSimulation.screenNav.screenId = GameSimulation.cutsceneOverlay.returnScreenId;
            return;
        }
        return;
    }

    private void handleScreenInputEducationShop() {
        if (educationShopScreenInputHandler == null) {
            educationShopScreenInputHandler = new EducationShopScreenInputHandler(
                    this::advanceWrappedMenuRow,
                    () -> this.runtime.gameSim);
        }
        educationShopScreenInputHandler.handleInput();
    }

    private void handleScreenInputEducationResult() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK) {
            GameSimulation.devProject.progressForceTickFlag = 1;
            int totalDevPointsAfterGrant = GameSimulation.economy.totalDevPoints + GameSimulation.cutsceneOverlay.animTick;
            GameSimulation.economy.totalDevPoints = totalDevPointsAfterGrant;
            if (totalDevPointsAfterGrant > 999) {
                GameSimulation.economy.totalDevPoints = 999;
            }
            GameSimulation.economy.addMoney(GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].contractPayMan, 1);
            GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].slotState = 0;
            GameSimulation.devProject.progress = 0;
            GameSimulation.devProject.setTypeGame();
            if (GameSimulation.projectBanner.pages[GameSimulation.projectBanner.selectedPage].entryKind == 0) {
                GameSimulation.projectBanner.selectedPage = 0;
            }
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
            return;
        }
        return;
    }

    private void handleScreenInputHallOfFame() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK && GameSimulation.cutsceneOverlay.ready == 1) {
            GameSimulation.cutsceneOverlay.ready = 0;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
            return;
        }
        return;
    }

    private void handleScreenInputConsoleRelease() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            advanceWrappedMenuRow(-1, CONSOLE_RELEASE_ROW_COUNT);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            advanceWrappedMenuRow(1, CONSOLE_RELEASE_ROW_COUNT);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK) {
            if (GameSimulation.menuNav.listRowIndex > 2) {
                if (GameSimulation.economy.moneyYenMan < GameSimulation.devProject.currentBudgetMan) {
                    openInsufficientFundsConfirm(GameSimulation.screenNav.screenId);
                    return;
                } else if (GameSimulation.sequelSales.trackingPhase <= 0) {
                    this.runtime.gameSim.triggerGamePhase(13);
                    return;
                } else {
                    this.runtime.gameSim.showMessageDialog(IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[2151], GameSimulation.devProject.slots[GameSimulation.devProject.slotByReleaseIndex[GameSimulation.sequelSales.slotLookupGenreId]].title), 0);
                    GameSimulation.message.pendingMessageActionId = 29;
                    return;
                }
            }
            int producerStaffCount = 0;
            for (int deskSlotIndex = 1; deskSlotIndex < GameSimulation.office.staffSlotCount; deskSlotIndex++) {
                if (GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId >= 0 && GameSimulation.office.staffMembers[GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId].jobId == 6) {
                    producerStaffCount++;
                }
            }
            GameSimulation.booth.subScreenPhase = GameSimulation.menuNav.listRowIndex + 8;
            GameSimulation.menuNav.listItemCount = 0;
            if (GameSimulation.menuNav.listRowIndex == 0) {
                GameSimulation.menuNav.listRowIndex = 0;
                for (int tier0CourseIndex = 0; tier0CourseIndex < GameSimulation.catalog.trainingCourseTier0Count; tier0CourseIndex++) {
                    if (tier0CourseIndex <= 2 || (tier0CourseIndex == 3 && producerStaffCount >= 4)) {
                        if (GameSimulation.devProject.genreId == tier0CourseIndex) {
                            GameSimulation.menuNav.listRowIndex = GameSimulation.menuNav.listItemCount;
                        }
                        int[] menuListItemIds = GameSimulation.menuNav.listItemIds;
                        int menuListWriteIndex = GameSimulation.menuNav.listItemCount;
                        GameSimulation.menuNav.listItemCount = menuListWriteIndex + 1;
                        menuListItemIds[menuListWriteIndex] = tier0CourseIndex;
                    }
                }
            } else if (GameSimulation.menuNav.listRowIndex == 1) {
                GameSimulation.menuNav.listRowIndex = 0;
                for (int tier1CourseIndex = 0; tier1CourseIndex < GameSimulation.catalog.trainingCourseTier1Count; tier1CourseIndex++) {
                    if (tier1CourseIndex <= 3 || (tier1CourseIndex == 4 && producerStaffCount >= 6)) {
                        if (GameSimulation.devProject.themeId == tier1CourseIndex) {
                            GameSimulation.menuNav.listRowIndex = GameSimulation.menuNav.listItemCount;
                        }
                        int[] menuListItemIds = GameSimulation.menuNav.listItemIds;
                        int menuListWriteIndex = GameSimulation.menuNav.listItemCount;
                        GameSimulation.menuNav.listItemCount = menuListWriteIndex + 1;
                        menuListItemIds[menuListWriteIndex] = tier1CourseIndex;
                    }
                }
            } else if (GameSimulation.menuNav.listRowIndex == 2) {
                GameSimulation.menuNav.listRowIndex = 0;
                for (int tier2CourseIndex = 0; tier2CourseIndex < GameSimulation.catalog.trainingCourseTier2Count; tier2CourseIndex++) {
                    if (GameSimulation.devProject.consoleId == tier2CourseIndex) {
                        GameSimulation.menuNav.listRowIndex = GameSimulation.menuNav.listItemCount;
                    }
                    int[] menuListItemIds = GameSimulation.menuNav.listItemIds;
                    int menuListWriteIndex = GameSimulation.menuNav.listItemCount;
                    GameSimulation.menuNav.listItemCount = menuListWriteIndex + 1;
                    menuListItemIds[menuListWriteIndex] = tier2CourseIndex;
                }
            }
            GameSimulation.menuNav.pageIndex = 0;
            GameSimulation.menuNav.scrollOffset = 0;
            GameSimulation.menuNav.pickerIndex = 0;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_BOOTH;
            return;
        }
        return;
    }

    private void handleScreenInputGameOver() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK) {
            this.runtime.gameSim.showMessageDialog(GameSimulation.zzData.strings[2298], 0);
            return;
        }
        return;
    }

    private void handleScreenInputEnding() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN || GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            int nextPickerIndex = GameSimulation.menuNav.pickerIndex + 1;
            GameSimulation.menuNav.pickerIndex = nextPickerIndex;
            GameSimulation.menuNav.pickerIndex = nextPickerIndex % 2;
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_MENU && GameSimulation.menuNav.pickerIndex == 0) {
            GameSimulation.input.textInputMode = 3;
            this.runtime.gameSim.commitTextInputDialog();
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK && GameSimulation.menuNav.pickerIndex == 1) {
            this.runtime.gameSim.playAudioTrack(1, 1);
            this.runtime.gameSim.showAnnouncement(IkarStringUtil.formatIndexedPlaceholders(GameSimulation.zzData.strings[1506], GameSimulation.sequelSales.projectCount + "\t" + GameSimulation.devProject.slots[GameSimulation.devProject.activeSlot].title), 14, 3);
            GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex = 2;
            GameSimulation.releaseCutscene.releaseCutsceneReviewTier = 1;
            this.runtime.gameSim.loadOfficeBackgroundTexture(4, GameSimulation.releaseCutscene.releaseCutsceneOfficeBgIndex);
            GameSimulation.releaseCutscene.releaseCutsceneReturnScreenId = ScreenNavigationState.SCREEN_OFFICE;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_RELEASE_MESSAGE;
            GameSimulation.projectBanner.selectedPage = 1;
            return;
        }
        return;
    }

    private void handleScreenInputHofEdit() {
        try {
            if (GameSimulation.debug.overlaySubMode == 0) {
                if (GameSimulation.input.actionCode == GameInputState.INPUT_UP || GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
                    int nextRowIndex = GameSimulation.menuNav.listRowIndex + 1;
                    GameSimulation.menuNav.listRowIndex = nextRowIndex;
                    GameSimulation.menuNav.listRowIndex = nextRowIndex % 2;
                }
                if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN || GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
                    int nextPickerIndex = GameSimulation.menuNav.pickerIndex + 1;
                    GameSimulation.menuNav.pickerIndex = nextPickerIndex;
                    GameSimulation.menuNav.pickerIndex = nextPickerIndex % 2;
                }
                if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
                    GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                    GameSimulation.menuNav.listRowIndex = 2;
                }
            }
            if (GameSimulation.debug.overlaySubMode == 1) {
                if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
                    int prevRowIndex = GameSimulation.menuNav.listRowIndex - 1;
                    GameSimulation.menuNav.listRowIndex = prevRowIndex;
                    if (prevRowIndex < 0) {
                        GameSimulation.menuNav.listRowIndex = 3;
                    }
                }
                if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
                    int nextRowIndex = GameSimulation.menuNav.listRowIndex + 1;
                    GameSimulation.menuNav.listRowIndex = nextRowIndex;
                    if (nextRowIndex > 3) {
                        GameSimulation.menuNav.listRowIndex = 0;
                    }
                }
                if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
                    GameSimulation.debug.overlaySubMode = 0;
                    GameSimulation.menuNav.listRowIndex = 1;
                    return;
                } else if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK) {
                    GameSimulation.hallOfFameEdit.savedRowIndex = GameSimulation.menuNav.listRowIndex;
                    GameSimulation.hallOfFameEdit.activeFlag = 1;
                    GameSimulation.hallOfFameEdit.softkeyMode = 0;
                    GameSimulation.menuNav.listRowIndex = 0;
                    GameSimulation.hallOfFameEdit.scrollTop = -1;
                    GameSimulation.refreshSeatedStaffSprites();
                    return;
                }
            }
            if (GameSimulation.debug.overlaySubMode == 2) {
                GameSimulation.hallOfFameEdit.cursorSavedTop = GameSimulation.hallOfFameEdit.scrollTop;
                GameSimulation.hallOfFameEdit.cursorSavedMax = GameSimulation.hallOfFameEdit.scrollMax;
                GameSimulation.hallOfFameEdit.cursorSavedFacing = GameSimulation.hallOfFameEdit.facingFlag;
                if (GameSimulation.input.actionCode == GameInputState.INPUT_UP && GameSimulation.hallOfFameEdit.scrollTop > 0) {
                    GameSimulation.hallOfFameEdit.scrollTop--;
                    GameSimulation.hallOfFameEdit.activeFlag = 1;
                    GameSimulation.refreshSeatedStaffSprites();
                }
                if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT && GameSimulation.hallOfFameEdit.scrollMax > 0) {
                    GameSimulation.hallOfFameEdit.scrollTop = GameSimulation.hallOfFameEdit.scrollMax;
                    GameSimulation.hallOfFameEdit.activeFlag = 1;
                    GameSimulation.refreshSeatedStaffSprites();
                }
                if (GameSimulation.input.actionCode == GameInputState.INPUT_OK) {
                    GameSimulation.hallOfFameEdit.facingFlag = 1;
                    GameSimulation.hallOfFameEdit.activeFlag = 1;
                    GameSimulation.refreshSeatedStaffSprites();
                }
                if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
                    GameSimulation.screenNav.previousScreenId = -1;
                    GameSimulation.debug.overlaySubMode = 1;
                    GameSimulation.menuNav.listRowIndex = GameSimulation.hallOfFameEdit.savedRowIndex;
                    return;
                }
            }
            if (GameSimulation.debug.overlaySubMode == 3 && GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
                GameSimulation.debug.overlaySubMode = 0;
                return;
            }
            return;
        } catch (Exception e2) {
            GameSimulation.confirm.returnScreenId = GameSimulation.screenNav.screenId;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONFIRM;
            GameSimulation.confirm.dialogKind = 3;
            GameSimulation.hallOfFameEdit.activeFlag = 0;
            GameSimulation.input.keyDownFlag = 0;
        }
    }

    private void handleScreenInputGoty() {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_UP) {
            int prevPickerIndex = GameSimulation.menuNav.pickerIndex - 1;
            GameSimulation.menuNav.pickerIndex = prevPickerIndex;
            if (prevPickerIndex < 0) {
                GameSimulation.menuNav.pickerIndex = 1;
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_RIGHT) {
            int nextPickerIndex = GameSimulation.menuNav.pickerIndex + 1;
            GameSimulation.menuNav.pickerIndex = nextPickerIndex;
            if (nextPickerIndex > 1) {
                GameSimulation.menuNav.pickerIndex = 0;
            }
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_BACK
                || GameSimulation.input.actionCode == GameInputState.INPUT_OK) {
            int gotySaveSlot = ((GameSimulation.menuNav.pickerIndex + 1) % 2) + 1;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
            GameSimulation.input.backKeyHandledFlag = 1;
            this.runtime.gameSim.loadOrResetGame(1, gotySaveSlot);
        }
        GameSimulation.input.keyDownFlag = 0;
        return;
    }

    private void handleScreenInputDebugWindow() {
        if (debugWindowScreenInputHandler == null) {
            debugWindowScreenInputHandler = new DebugWindowScreenInputHandler(() -> this.runtime.gameSim);
        }
        debugWindowScreenInputHandler.handleInput();
    }

    public final int getDialogClosePhase() {
        return this.dialogClosePhase;
    }

    @Override
    public final int readScriptFormField(int formFieldId, int formSubFieldIndex) {
        int formFieldIdMasked = (-65536) & formFieldId;
        switch (formFieldIdMasked) {
            case FORM_FIELD_SELECTED_BUTTON:
                return this.selectedButtonIndex;
            case FORM_FIELD_OFFICE_SPEED:
                return GameSimulation.simPerf.officeSpeedMode;
            case FORM_FIELD_CONFIRM_DIALOG:
                return GameSimulation.confirm.dialogChoiceIndex;
            case FORM_FIELD_MENU_PICKER:
                return GameSimulation.menuNav.pickerIndex;
            case FORM_FIELD_MENU_LIST_ROW:
                return GameSimulation.menuNav.listRowIndex;
            case FORM_FIELD_MENU_PICKER_AND_ROW:
                return formSubFieldIndex == 0 ? GameSimulation.menuNav.pickerIndex : GameSimulation.menuNav.listRowIndex;
            case FORM_FIELD_DEV_STAFF_ASSIGN_SCROLL:
                return GameSimulation.menuNav.scrollOffset;
            case FORM_FIELD_MESSAGE_PORTRAIT:
                return GameSimulation.message.messagePortraitPickIndex;
            case FORM_FIELD_SCREEN_ID:
                return GameSimulation.screenNav.screenId;
            case FORM_FIELD_PAUSE_MENU_CURSOR:
                return GameSimulation.screenNav.pauseMenuCursorIndex;
            case FORM_FIELD_PROJECT_BANNER_READY:
                return !GameSimulation.projectBanner.assetReady ? 0 : 1;
            case FORM_FIELD_SOUND_VOLUME_BGM:
                return GameSimulation.audio.soundVolumeLevels[0];
            case FORM_FIELD_SOUND_VOLUME_SE:
                return GameSimulation.audio.soundVolumeLevels[1];
            case FORM_FIELD_VOLUME_KEY_PASSTHROUGH:
                return this.runtime.activeSaveSlot.saveSlotIntFields[14];
            default:
                return super.readScriptFormField(formFieldIdMasked, formSubFieldIndex);
        }
    }

    @Override
    public final void writeScriptFormField(int formFieldId, int formSubFieldIndex) {
        int formFieldIdMasked = (-65536) & formFieldId;
        SoundPlayer soundPlayer = SoundPlayer.getInstance();
        switch (formFieldIdMasked) {
            case FORM_FIELD_SELECTED_BUTTON:
                this.selectedButtonIndex = formSubFieldIndex;
                break;
            case FORM_FIELD_OFFICE_SPEED:
                GameSimulation.simPerf.officeSpeedMode = formSubFieldIndex;
                break;
            case FORM_FIELD_CONFIRM_DIALOG:
                GameSimulation.confirm.dialogChoiceIndex = formSubFieldIndex;
                break;
            case FORM_FIELD_MENU_PICKER:
                GameSimulation.menuNav.pickerIndex = formSubFieldIndex;
                break;
            case FORM_FIELD_MENU_LIST_ROW:
                GameSimulation.menuNav.listRowIndex = IntBitUtil.splitIntToShortPair(formSubFieldIndex)[1];
                break;
            case FORM_FIELD_MENU_PICKER_AND_ROW:
                GameSimulation.menuNav.pickerIndex = (65280 & formSubFieldIndex) >> 8;
                GameSimulation.menuNav.listRowIndex = formSubFieldIndex & 255;
                break;
            case FORM_FIELD_DEV_STAFF_ASSIGN_SCROLL:
                if (GameSimulation.menuNav.scrollOffset != formSubFieldIndex) {
                    GameSimulation.menuNav.scrollOffset = formSubFieldIndex;
                    GameTickLoop.getInstance().requestFullLayerRender();
                } else {
                    GameSimulation.menuNav.scrollOffset = formSubFieldIndex;
                }
                if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_STAFF_MENU
                        && StaffMenuPhase.HIRE_STAFF.matches(GameSimulation.booth.subScreenPhase)) {
                    GameSimulation.menuNav.listRowIndex = 0;
                }
                break;
            case FORM_FIELD_MESSAGE_PORTRAIT:
                GameSimulation.message.messagePortraitPickIndex = formSubFieldIndex;
                break;
            case FORM_FIELD_SCREEN_ID:
                GameSimulation.screenNav.screenId = formSubFieldIndex;
                break;
            case FORM_FIELD_PAUSE_MENU_CURSOR:
                GameSimulation.screenNav.applyPauseMenuCursorSelection(formSubFieldIndex);
                break;
            case FORM_FIELD_PROJECT_BANNER_READY:
                GameSimulation.projectBanner.assetReady = formSubFieldIndex == 1;
                break;
            case FORM_FIELD_SOUND_VOLUME_BGM:
                if (GameSimulation.audio.soundVolumeLevels[0] != formSubFieldIndex) {
                    GameSimulation.audio.soundVolumeLevels[0] = formSubFieldIndex;
                    soundPlayer.setChannelVolume(0, GameSimulation.audio.soundVolumeLevels[GameSimulation.menuNav.listRowIndex - 1] * 51);
                    soundPlayer.setChannelMuted(0, GameSimulation.audio.soundVolumeLevels[GameSimulation.menuNav.listRowIndex + (-1)] == 0);
                    soundPlayer.refreshAllChannelVolumes();
                    break;
                }
                break;
            case FORM_FIELD_SOUND_VOLUME_SE:
                if (GameSimulation.audio.soundVolumeLevels[1] != formSubFieldIndex) {
                    GameSimulation.audio.soundVolumeLevels[1] = formSubFieldIndex;
                    soundPlayer.setChannelVolume(1, GameSimulation.audio.soundVolumeLevels[GameSimulation.menuNav.listRowIndex - 1] * 51);
                    soundPlayer.setChannelMuted(1, GameSimulation.audio.soundVolumeLevels[GameSimulation.menuNav.listRowIndex + (-1)] == 0);
                    soundPlayer.refreshAllChannelVolumes();
                    this.runtime.gameSim.playAudioTrack(1, 3);
                    break;
                }
                break;
            case FORM_FIELD_VOLUME_KEY_PASSTHROUGH:
                this.runtime.activeSaveSlot.saveSlotIntFields[14] = formSubFieldIndex;
                this.surfaceHolder.setAllowVolumeKeyPassthrough(this.runtime.activeSaveSlot.saveSlotIntFields[14] == 1);
                break;
            default:
                super.writeScriptFormField(formFieldIdMasked, formSubFieldIndex);
                break;
        }
    }

    public final String toString() {
        return "SubForm:" + this.uiLayerMode;
    }
}
