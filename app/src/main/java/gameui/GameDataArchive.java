package gameui;

import android.graphics.Bitmap;
import android.os.Environment;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Date;
import java.util.Vector;
import ikar.android.scene.IkarScene;
import uilayer.UiLayer;
import uilayer.UiSpriteLutEntry;
import uilayer.WidgetHitInsetEntry;
import uilayer.UiWidget;
import uilayer.TouchEvent;
import uilayer.WidgetHitStyle;
import kui.IkarFontContext;
import kui.IkarCanvas;
import kui.IkarBitmap;
import kui.IApplication;
import kui.IkarSurfaceView;
import ikar.android.util.IntBitUtil;
import ikar.android.util.JarInflater;
import ikar.android.util.RdgsLog;
import game.GameTickLoop;
import game.GameSimulation;
import game.GameUiDrawUtil;
import game.ScreenNavigationState;
import game.GameInputState;
import game.IkarGameScene;
import game.GameScreenLayer;
import game.RdgsPerf;

/**
 * Script/widget archive bridge — loads {@code system.dat} UI tables, creates Ikar widgets,
 * routes touch to {@link GameScreenLayer}. Singleton via {@link #getInstance()};
 * also {@link GameSimulation#dataArchive} and scene {@code uiBridge}
 */
public final class GameDataArchive extends UiLayer {

    protected static GameDataArchive instance;

    protected static IkarBitmap[] buttonEffectSheets;

    protected static final String[] BUTTON_EFFECT_FILES = {"buttoneffect.png"};

    protected static final int[] BUTTON_EFFECT_WIDTHS = {128};

    public static final UiSpriteLutEntry[] buttonEffectSpriteLut = {
            new UiSpriteLutEntry(0, -5, -8, 0, 57, 15, 20),
            new UiSpriteLutEntry(0, -4, -8, 15, 57, 15, 20),
            new UiSpriteLutEntry(0, -9, -12, 31, 57, 20, 26),
            new UiSpriteLutEntry(0, -6, -12, 52, 57, 20, 26),
            new UiSpriteLutEntry(0, -11, -11, 1, 85, 22, 21),
            new UiSpriteLutEntry(0, -11, -11, 24, 85, 22, 21),
            new UiSpriteLutEntry(0, -14, -14, 47, 85, 28, 28),
            new UiSpriteLutEntry(0, -14, -14, 76, 85, 28, 28),
            new UiSpriteLutEntry(0, 0, 0, 70, 1, 7, 26),
            new UiSpriteLutEntry(0, 0, 0, 78, 1, 8, 26),
            new UiSpriteLutEntry(0, 0, 0, 87, 1, 7, 26),
            new UiSpriteLutEntry(0, -2, -13, 73, 57, 9, 23),
    };

    protected static final WidgetHitInsetEntry[] widgetHitInsetLut = {
            new WidgetHitInsetEntry(10, 10, 5, 5, true, true),
            new WidgetHitInsetEntry(34, 34, 20, 20, false, true),
            new WidgetHitInsetEntry(15, 15, 10, 10, true, true),
            new WidgetHitInsetEntry(0, 0, 0, 0, true, true),
            new WidgetHitInsetEntry(0, 0, 0, 0, false, true),
            new WidgetHitInsetEntry(0, 0, 0, 0, true, true),
            new WidgetHitInsetEntry(10, 25, 10, 10, true, true),
            new WidgetHitInsetEntry(0, 25, 10, 10, true, true),
            new WidgetHitInsetEntry(240, 240, 10, 10, true, true),
            new WidgetHitInsetEntry(0, -10, 3, 3, true, true),
            new WidgetHitInsetEntry(0, 0, 11, 10, true, true),
            new WidgetHitInsetEntry(0, 0, 0, 0, false, false),
            new WidgetHitInsetEntry(20, 20, 0, 0, false, true),
            new WidgetHitInsetEntry(0, 0, 0, 0, false, false),
            new WidgetHitInsetEntry(0, 0, 0, 0, false, false),
            new WidgetHitInsetEntry(0, 0, 0, 0, false, true),
            new WidgetHitInsetEntry(0, 0, 0, 0, true, true),
            new WidgetHitInsetEntry(0, 0, 0, 0, true, true),
            new WidgetHitInsetEntry(0, 0, 0, 0, false, true),
            new WidgetHitInsetEntry(0, 0, 0, 0, true, true),
            new WidgetHitInsetEntry(0, 0, 0, 0, true, true),
            new WidgetHitInsetEntry(0, 0, 0, 0, true, true),
            new WidgetHitInsetEntry(0, 0, 0, 0, true, true),
            new WidgetHitInsetEntry(0, 0, 0, 0, true, true),
    };

    protected IkarBitmap layerBitmap;

    protected IkarCanvas layerCanvas;

    public final void invalidateLayerBitmap() {
        if (this.layerBitmap != null) {
            this.layerCanvas.releaseCanvas();
            this.layerBitmap.dispose();
            this.layerBitmap = null;
            this.layerCanvas = null;
        }
    }

    protected IkarFontContext glyphRenderer;

    private long focusedComponentId;

    private int buttonRippleAnimTick;

    private boolean screenshotPending;

    private String screenshotFilename;

    private int screenshotScalePercent;

    String screenshotResultMessage;

    private boolean softkeyMenuExpanded;

    protected Vector<RippleInvalidateRect> deferredInvalidateRects = new Vector<>();

    private int highlightAnimPhase = 0;

    private int lastDialogClosePhase = -1;

    private final ScrollThumbBounds scrollThumbBoundsScratch = new ScrollThumbBounds();

    protected IApplication app = IApplication.getInstance();

    protected IkarSurfaceView surfaceHolder = IkarSurfaceView.getInstance();

    protected UiEffectRuntime scriptRuntime = UiEffectRuntime.getInstance();

    protected GameTickLoop tickLoop = GameTickLoop.getInstance();

    private GameDataArchive() {
        setLayoutScalePercent(IApplication.getInstance().getLayoutScalePercent());
        this.glyphRenderer = new IkarFontContext();
        this.focusedComponentId = -1L;
        this.buttonRippleAnimTick = 0;
    }

    public static UiWidget createWidget(IkarCanvas canvas, int widgetKind, int layoutX, int layoutY, int layoutWidth, int layoutHeight) {
        return instance.createWidgetInternal(canvas, widgetKind, layoutX, layoutY, layoutWidth, layoutHeight, 0, null);
    }

    public static UiWidget createWidgetWithCell(IkarCanvas canvas, int widgetKind, int layoutX, int layoutY, int layoutWidth, int layoutHeight, int formFieldId) {
        if (canvas != null) {
            switch (UiWidget.WidgetKind.fromId(widgetKind)) {
                case BUTTON:
                case BUTTON_ALT:
                case CAROUSEL_KEYS_ALT:
                    if (!instance.isComponentActive(widgetKind, formFieldId)) {
                        drawFilledRect(canvas, layoutX, layoutY + 3, formFieldId == 16 ? 0 : 1);
                        break;
                    } else {
                        drawFilledRect(canvas, layoutX, layoutY + 3, formFieldId == 16 ? 2 : 3);
                        break;
                    }
            }
        }
        return instance.createWidgetInternal(canvas, widgetKind, layoutX, layoutY, layoutWidth, layoutHeight, formFieldId, null);
    }

    public static UiWidget createWidgetWithStyle(IkarCanvas canvas, int widgetKind, int layoutX, int layoutY, int layoutWidth, int layoutHeight, int formFieldId, WidgetHitStyle hitStyle) {
        if (canvas != null) {
            switch (UiWidget.WidgetKind.fromId(widgetKind)) {
                case BUTTON:
                case BUTTON_ALT:
                case CAROUSEL_KEYS_ALT:
                    if (!instance.isComponentActive(widgetKind, formFieldId)) {
                        drawFilledRect(canvas, layoutX, layoutY + 3, formFieldId == 16 ? 0 : 1);
                        break;
                    } else {
                        drawFilledRect(canvas, layoutX, layoutY + 3, formFieldId == 16 ? 2 : 3);
                        break;
                    }
            }
        }
        return instance.createWidgetInternal(canvas, widgetKind, layoutX, layoutY, layoutWidth, layoutHeight, formFieldId, hitStyle);
    }

    public static UiWidget createWidgetFromSheet(IkarCanvas canvas, int widgetKind, IkarBitmap spriteSheet, int srcX, int destX, int destY, int blitWidth, int blitHeight, int formFieldId, WidgetHitStyle hitStyle) {
        int layoutX = srcX;
        int layoutY = destX + destY;
        if (canvas != null) {
            canvas.drawBitmap(spriteSheet, layoutX, layoutY, 0, 0, blitWidth, blitHeight);
        }
        UiWidget widget = instance.createWidgetInternal(canvas, widgetKind, layoutX, layoutY, blitWidth, blitHeight, formFieldId, hitStyle);
        if (widget == null) {
            return null;
        }
        if (canvas == null) {
            widget.setHitTestPoint(layoutX, layoutY);
            return widget;
        }
        widget.setHitTestPoint(canvas.getTranslateX() + layoutX, canvas.getTranslateY() + layoutY);
        return widget;
    }

    public static UiWidget createSpriteWidget(IkarCanvas canvas, IkarBitmap spriteSheet, int destX, int spriteFrameIndex) {
        return createWidgetFromSheet(canvas, 0, spriteSheet, 68, destX, 0, 104, 22, spriteFrameIndex, null);
    }

    private boolean shouldSkipPauseRadioKeyTapAfterTouch() {
        return GameSimulation.screenNav.isPauseOverlayOpen()
                && GameSimulation.screenNav.isPauseSubmenuScreen(GameSimulation.screenNav.screenId);
    }

    private void setWidgetGridValue(int formFieldId, int cellIndex, UiWidget widget) {
        IkarScene activeScene = this.tickLoop.getActiveScene();
        int formFieldIdMasked = formFieldId & (-65536);
        if (formFieldIdMasked != 0) {
            int previousValue = activeScene.readScriptFormField(formFieldIdMasked, 0);
            activeScene.writeScriptFormField(formFieldIdMasked, cellIndex);
            if (previousValue != cellIndex && formFieldIdMasked == GameSimulation.FORM_FIELD_DEV_STAFF_ASSIGN_SCROLL) {
                this.tickLoop.requestFullLayerRender();
            }
        }
        if (widget == null || widget.hitStyle == null || widget.hitStyle.styleParamH == null) {
            return;
        }
        int[] boundFormFieldIds = widget.hitStyle.styleParamH;
        for (int boundFieldIndex = 0; boundFieldIndex < boundFormFieldIds.length; boundFieldIndex++) {
            activeScene.writeScriptFormField(boundFormFieldIds[boundFieldIndex] & (-65536), IntBitUtil.splitIntToShortPair(boundFormFieldIds[boundFieldIndex])[IntBitUtil.INT16_PAIR_LO]);
        }
    }

    private void handleCarouselTouch(int widgetKind, int cellIndexPacked, TouchEvent touchEvent) {
        if (cellIndexPacked == 0) {
            cellIndexPacked = 20;
        }
        boolean isPrimaryCell = IntBitUtil.splitIntToShortPair(cellIndexPacked)[IntBitUtil.INT16_PAIR_HI] == 0;
        switch (TouchEvent.TouchEventType.fromId(widgetKind)) {
            case CLICK:
                if (!isPrimaryCell) {
                    selectWidgetCell(cellIndexPacked, touchEvent.touchHitComponent);
                    break;
                } else {
                    this.surfaceHolder.keyTap(1 << cellIndexPacked);
                    break;
                }
        }
    }

    private void selectWidgetCell(int cellIndexPacked, UiWidget widget) {
        setWidgetGridValue((-65536) & cellIndexPacked, IntBitUtil.splitIntToShortPair(cellIndexPacked)[IntBitUtil.INT16_PAIR_LO], widget);
    }

    private void jumpScrollBarToTouch(int scrollBarCellIndex, int[] scrollStyleParams, UiWidget widget) {
        if (scrollStyleParams[WidgetHitStyle.SCROLL_STYLE_TOTAL_ROWS] <= scrollStyleParams[WidgetHitStyle.SCROLL_STYLE_VISIBLE_ROWS]) {
            return;
        }
        WidgetHitStyle scrollHitStyle = widget.hitStyle;
        if (scrollHitStyle == null || scrollHitStyle.gridLayoutParams == null) {
            return;
        }
        int[] gridLayout = scrollHitStyle.gridLayoutParams;
        int trackOriginY = gridLayout[WidgetHitStyle.GRID_LAYOUT_ORIGIN_Y];
        int trackHeight = gridLayout[WidgetHitStyle.GRID_LAYOUT_HEIGHT];
        int rowCount = gridLayout[WidgetHitStyle.GRID_LAYOUT_ROW_COUNT];
        if (trackHeight <= 0 || rowCount <= 1) {
            return;
        }
        int touchY = this.scrollOffsetY;
        int cellIndex = ((touchY - trackOriginY) * rowCount) / trackHeight;
        int maxCellIndex = scrollStyleParams[WidgetHitStyle.SCROLL_STYLE_TOTAL_ROWS]
                - scrollStyleParams[WidgetHitStyle.SCROLL_STYLE_VISIBLE_ROWS];
        if (cellIndex < 0) {
            cellIndex = 0;
        }
        if (cellIndex > maxCellIndex) {
            cellIndex = maxCellIndex;
        }
        setWidgetGridValue(scrollBarCellIndex, cellIndex, widget);
    }

    private static void drawStyledRect(IkarCanvas canvas, float destX, float destY, float destWidth, float destHeight, int spriteLutIndex) {
        UiSpriteLutEntry sprite = buttonEffectSpriteLut[spriteLutIndex];
        if (!isButtonEffectSheetReady(sprite.sheet)) {
            return;
        }
        float sheetScale = buttonEffectSheets[sprite.sheet].getLogicWidth() / BUTTON_EFFECT_WIDTHS[sprite.sheet];
        canvas.setBlendMode(3, 255, 0);
        try {
            canvas.drawBitmapScaled(buttonEffectSheets[sprite.sheet], (sprite.offsetX * 0.75f) + destX, (sprite.offsetY * 0.75f) + destY, destWidth, destHeight, (int) ((sprite.srcX * sheetScale) + 0.5f), (int) ((sprite.srcY * sheetScale) + 0.5f), (int) ((sprite.width * sheetScale) + 0.5f), (int) ((sprite.height * sheetScale) + 0.5f));
        } finally {
            canvas.resetBlendMode();
        }
    }

    private static boolean isButtonEffectSheetReady(int sheetIndex) {
        return buttonEffectSheets != null
                && sheetIndex >= 0
                && sheetIndex < buttonEffectSheets.length
                && buttonEffectSheets[sheetIndex] != null;
    }

    private static WidgetHitInsetEntry resolveHitInset(int widgetKind, WidgetHitStyle hitStyle) {
        WidgetHitInsetEntry defaults = widgetHitInsetLut[widgetKind];
        if (hitStyle == null || hitStyle.hitRectBounds == null) {
            return defaults;
        }
        int[] bounds = hitStyle.hitRectBounds;
        return defaults.withInsets(bounds[0], bounds[1], bounds[2], bounds[3]);
    }

    private static void drawTitlePickerArrowFallback(IkarCanvas canvas, float destX, float destY, int spriteLutIndex,
            float destWidth, float destHeight) {
        IkarBitmap sheet = GameSimulation.textures.mainUiSpriteSheet;
        if (sheet == null) {
            return;
        }
        UiSpriteLutEntry sprite = buttonEffectSpriteLut[spriteLutIndex];
        float drawX = destX + (sprite.offsetX * 0.75f);
        float drawY = destY + (sprite.offsetY * 0.75f);
        boolean isLeft = spriteLutIndex == 0 || spriteLutIndex == 2;
        int srcX = isLeft ? 20 : 16;
        GameUiDrawUtil.blitSpriteStretch(canvas, sheet, (int) drawX, (int) drawY, (int) destWidth, (int) destHeight, srcX, 0, 4, 8);
    }

    private static void drawTitlePickerArrow(IkarCanvas canvas, float destX, float destY, int spriteLutIndex,
            float destWidth, float destHeight) {
        UiSpriteLutEntry sprite = buttonEffectSpriteLut[spriteLutIndex];
        if (!isButtonEffectSheetReady(sprite.sheet)) {
            drawTitlePickerArrowFallback(canvas, destX, destY, spriteLutIndex, destWidth, destHeight);
            return;
        }
        IkarBitmap effectSheet = buttonEffectSheets[sprite.sheet];
        float drawX = destX + (sprite.offsetX * 0.75f);
        float drawY = destY + (sprite.offsetY * 0.75f);
        float sheetScale = effectSheet.getLogicWidth() / (float) BUTTON_EFFECT_WIDTHS[sprite.sheet];
        int srcX = (int) ((sprite.srcX * sheetScale) + 0.5f);
        int srcY = (int) ((sprite.srcY * sheetScale) + 0.5f);
        int srcW = (int) ((sprite.width * sheetScale) + 0.5f);
        int srcH = (int) ((sprite.height * sheetScale) + 0.5f);
        canvas.setBlendMode(3, 255, 0);
        try {
            GameUiDrawUtil.blitSpriteStretch(canvas, effectSheet, (int) drawX, (int) drawY, (int) destWidth, (int) destHeight, srcX, srcY, srcW, srcH);
        } finally {
            canvas.resetBlendMode();
        }
    }

    private static void drawFilledRect(IkarCanvas canvas, float destX, float destY, int spriteLutIndex) {
        UiSpriteLutEntry sprite = buttonEffectSpriteLut[spriteLutIndex];
        float destWidth = sprite.width * 0.75f;
        float destHeight = sprite.height * 0.75f;
        if (spriteLutIndex >= 0 && spriteLutIndex <= 3) {
            drawTitlePickerArrow(canvas, destX, destY, spriteLutIndex, destWidth, destHeight);
            return;
        }
        if (!isButtonEffectSheetReady(sprite.sheet)) {
            return;
        }
        drawStyledRect(canvas, destX, destY, destWidth, destHeight, spriteLutIndex);
    }

    private static byte[] readButtonEffectEntryBytes(JarInflater jarInflater, String fileName) {
        byte[] entryBytes = jarInflater.readEntryBytes(fileName);
        if (entryBytes != null) {
            return entryBytes;
        }
        String[] densityPaths = {
                "drawable-mdpi/" + fileName,
                "drawable-hdpi/" + fileName,
                "drawable-ldpi/" + fileName
        };
        for (int pathIndex = 0; pathIndex < densityPaths.length; pathIndex++) {
            entryBytes = jarInflater.readEntryBytes(densityPaths[pathIndex]);
            if (entryBytes != null) {
                return entryBytes;
            }
        }
        return null;
    }

    public static void loadFromSystemArchive(JarInflater jarInflater) {
        try {
            buttonEffectSheets = new IkarBitmap[BUTTON_EFFECT_FILES.length];
            for (int effectSheetIndex = 0; effectSheetIndex < buttonEffectSheets.length; effectSheetIndex++) {
                byte[] entryBytes = readButtonEffectEntryBytes(jarInflater, BUTTON_EFFECT_FILES[effectSheetIndex]);
                if (entryBytes == null) {
                    buttonEffectSheets[effectSheetIndex] = null;
                } else {
                    IkarBitmap effectSheet = IkarBitmap.decodeFromBytes(entryBytes);
                    if (effectSheet != null) {
                        effectSheet.setChromaKeyColor(0xFFFFFF);
                        effectSheet.bakeChromaKeyToOpaqueBitmap();
                    }
                    buttonEffectSheets[effectSheetIndex] = effectSheet;
                }
            }
            if (!isButtonEffectSheetReady(0)) {
                RdgsLog.w("GameDataArchive: buttoneffect.png missing from system.dat");
            }
        } catch (Exception e) {
            RdgsLog.w("GameDataArchive: buttoneffect load failed: " + e);
        }
    }

    private static boolean rectsOverlap(int aLeft, int aTop, int aWidth, int aHeight, int bLeft, int bTop, int bWidth, int bHeight) {
        return aLeft <= bLeft + bWidth && aTop <= bTop + bHeight && aLeft + aWidth >= bLeft && aTop + aHeight >= bTop;
    }

    private void splitOverlappingHitTargets(UiWidget newWidget, int overlapKindFlags) {
        int drawComponentCount = getDrawComponentCount();
        for (int scanIndex = 0; scanIndex < drawComponentCount; scanIndex++) {
            UiWidget otherWidget = getDrawComponentAt(scanIndex);
            if (otherWidget == newWidget) {
                continue;
            }
            int otherOverlapFlags = widgetHitInsetLut[otherWidget.componentKindId].overlapKind ? (1 << otherWidget.componentKindId) : 0;
            if (otherWidget.hitStyle != null) {
                otherOverlapFlags |= otherWidget.hitStyle.styleParamG;
            }
            if (((otherOverlapFlags & (1 << newWidget.componentKindId)) == 0 && ((1 << otherWidget.componentKindId) & overlapKindFlags) == 0)
                    || newWidget.getHitTestSortKey() != otherWidget.getHitTestSortKey()
                    || !rectsOverlap(newWidget.layoutX, newWidget.layoutY, newWidget.layoutWidth, newWidget.layoutHeight,
                    otherWidget.layoutX, otherWidget.layoutY, otherWidget.layoutWidth, otherWidget.layoutHeight)) {
                continue;
            }
            int overlapWidth = otherWidget.layoutX < newWidget.layoutX
                    ? otherWidget.layoutWidth - (newWidget.layoutX - otherWidget.layoutX)
                    : newWidget.layoutWidth - (otherWidget.layoutX - newWidget.layoutX);
            int overlapHeight = otherWidget.layoutY < newWidget.layoutY
                    ? otherWidget.layoutHeight - (newWidget.layoutY - otherWidget.layoutY)
                    : newWidget.layoutHeight - (otherWidget.layoutY - newWidget.layoutY);
            boolean splitVertically = overlapWidth < overlapHeight;
            if (newWidget.layoutX == otherWidget.layoutX && newWidget.layoutWidth == otherWidget.layoutWidth) {
                splitVertically = false;
            }
            if (newWidget.layoutY == otherWidget.layoutY && newWidget.layoutHeight == otherWidget.layoutHeight) {
                splitVertically = true;
            }
            if (splitVertically) {
                UiWidget leftWidget;
                UiWidget rightWidget;
                if (otherWidget.layoutX < newWidget.layoutX) {
                    leftWidget = otherWidget;
                    rightWidget = newWidget;
                } else {
                    leftWidget = newWidget;
                    rightWidget = otherWidget;
                }
                leftWidget.layoutWidth -= overlapWidth / 2;
                int rightInset = overlapWidth - (overlapWidth / 2);
                rightWidget.layoutX += rightInset;
                rightWidget.layoutWidth -= rightInset;
            } else {
                UiWidget topWidget;
                UiWidget bottomWidget;
                if (otherWidget.layoutY < newWidget.layoutY) {
                    topWidget = otherWidget;
                    bottomWidget = newWidget;
                } else {
                    topWidget = newWidget;
                    bottomWidget = otherWidget;
                }
                bottomWidget.layoutHeight -= overlapHeight / 2;
                int topInset = overlapHeight - (overlapHeight / 2);
                topWidget.layoutY += topInset;
                topWidget.layoutHeight -= topInset;
            }
        }
    }

    private UiWidget registerLayoutWidget(int widgetKind, int layoutLeft, int layoutTop, int layoutWidthOut, int layoutHeightOut,
            int formFieldId, WidgetHitStyle layoutHitStyle, int hitTestX, int hitTestY, int canvasTranslateX, int canvasTranslateY,
            IkarCanvas canvas) {
        if (canvas != null && canvas.getLayoutScalePercent() != getLayoutScalePercent()) {
            double layoutScaleRatio = canvas.getLayoutScalePercent() / getLayoutScalePercent();
            layoutLeft = ((int) ((layoutLeft - canvasTranslateX) * layoutScaleRatio)) + canvasTranslateX;
            layoutTop = ((int) ((layoutTop - canvasTranslateY) * layoutScaleRatio)) + canvasTranslateY;
            layoutWidthOut = (int) (layoutWidthOut * layoutScaleRatio);
            layoutHeightOut = (int) (layoutHeightOut * layoutScaleRatio);
        }
        UiWidget widget = addLayoutComponent(widgetKind, layoutLeft, layoutTop, layoutWidthOut, layoutHeightOut, formFieldId, layoutHitStyle);
        widget.setHitTestPoint(hitTestX, hitTestY);
        int overlapKindFlags = widgetHitInsetLut[widgetKind].overlapKind ? (1 << widgetKind) : 0;
        if (layoutHitStyle != null) {
            overlapKindFlags |= layoutHitStyle.styleParamG;
        }
        splitOverlappingHitTargets(widget, overlapKindFlags);
        return widget;
    }

    private UiWidget createWidgetInternal(IkarCanvas canvas, int widgetKind, int layoutX, int layoutY, int layoutWidth, int layoutHeight, int formFieldId, WidgetHitStyle hitStyle) {
        int hitRight;
        int hitLeft;
        WidgetHitStyle layoutHitStyle;
        int hitBottom;
        int layoutRightScratch;
        int layoutLeft;
        int layoutWidthOut;
        int layoutHeightOut;
        ScrollThumbBounds scrollThumbBounds;
        int scrollHitX;
        UiWidget.WidgetKind resolvedDrawWidgetKind = UiWidget.WidgetKind.fromId(widgetKind);
        if (canvas != null) {
            if (resolvedDrawWidgetKind == UiWidget.WidgetKind.CAROUSEL_NEXT) {
                int arrowLutIndex = isComponentCaptured(widgetKind, formFieldId) ? 3 : 1;
                drawTitlePickerArrowFallback(canvas, ((layoutX + layoutWidth) - 15) - 2,
                        ((layoutHeight / 2) + layoutY) - 4, arrowLutIndex, 4, 8);
            } else if (resolvedDrawWidgetKind == UiWidget.WidgetKind.CAROUSEL_PREV) {
                int arrowLutIndex = isComponentCaptured(widgetKind, formFieldId) ? 2 : 0;
                drawTitlePickerArrowFallback(canvas, (layoutX + 15) - 2,
                        ((layoutHeight / 2) + layoutY) - 4, arrowLutIndex, 4, 8);
            } else if (resolvedDrawWidgetKind == UiWidget.WidgetKind.SLIDER) {
                int sliderTrackY = ((layoutHeight - 4) / 2) + layoutY;
                int sliderCellWidth = (layoutWidth - 2) / (hitStyle.gridLayoutParams[WidgetHitStyle.GRID_LAYOUT_COLUMN_COUNT] - 1);
                canvas.setDrawColorRgb(30, 30, 30);
                canvas.fillRect(layoutX + 1, sliderTrackY, layoutWidth - 2, 4.0f);
                canvas.fillRect(layoutX, sliderTrackY + 1, layoutWidth, 2.0f);
                drawFilledRect(canvas, (getWidgetCellValue(formFieldId) * sliderCellWidth) + layoutX, sliderTrackY + 2, 11);
                layoutX = ((getWidgetCellValue(formFieldId) * sliderCellWidth) + layoutX) - 15;
                layoutWidth = 32;
            } else if (resolvedDrawWidgetKind == UiWidget.WidgetKind.SCROLL_BAR) {
                int scrollTotalRows = hitStyle.customStyleParams[WidgetHitStyle.SCROLL_STYLE_TOTAL_ROWS];
                int scrollVisibleRows = hitStyle.customStyleParams[WidgetHitStyle.SCROLL_STYLE_VISIBLE_ROWS];
                int scrollTrackTop = layoutY;
                boolean scrollBarDragging = scrollTotalRows <= scrollVisibleRows ? false : isComponentActive(widgetKind, formFieldId);
                if (scrollBarDragging) {
                    clearFocusedWidget();
                }
                this.softkeyMenuExpanded = (hitStyle == null || (hitStyle.styleFlags & 512) == 0) ? false : true;
                int widgetCellValue = getWidgetCellValue(formFieldId);
                int scrollMaxIndex = scrollTotalRows - 1;
                int scrollTrackHeight = layoutHeight - 1;
                if (scrollTrackHeight <= 1) {
                    scrollTrackHeight = 1;
                }
                canvas.setDrawColor(IkarCanvas.rgbColor(216, 230, 255));
                canvas.fillRect(layoutX, layoutY, 5.0f, scrollTrackHeight);
                if (scrollMaxIndex < scrollVisibleRows - 1) {
                    scrollMaxIndex = scrollVisibleRows - 1;
                }
                int thumbTop = ((widgetCellValue * scrollTrackHeight) / (scrollMaxIndex + 1)) + layoutY;
                int thumbHeightRaw = (scrollVisibleRows * scrollTrackHeight) / (scrollMaxIndex + 1);
                int thumbHeight = thumbTop + thumbHeightRaw > layoutY + scrollTrackHeight ? scrollTrackHeight - thumbTop : thumbHeightRaw;
                if (thumbHeight <= 0) {
                    scrollThumbBounds = null;
                } else {
                    canvas.setDrawColor(IkarCanvas.rgbColor(161, 210, 255));
                    canvas.fillRect(layoutX, thumbTop, 5.0f, thumbHeight);
                    if (scrollBarDragging) {
                        canvas.setDrawColor(IkarCanvas.rgbColor(47, 246, 95));
                    } else {
                        canvas.setDrawColor(IkarCanvas.rgbColor(121, 160, 255));
                    }
                    canvas.fillRect(layoutX + 1, thumbTop, 3.0f, thumbHeight);
                    canvas.fillRect(layoutX, thumbTop + 1, 5.0f, thumbHeight - 2);
                    this.scrollThumbBoundsScratch.top = thumbTop;
                    this.scrollThumbBoundsScratch.height = thumbHeight;
                    scrollThumbBounds = this.scrollThumbBoundsScratch;
                }
                if (scrollThumbBounds != null) {
                    int scrollPageCount = scrollTotalRows - scrollVisibleRows;
                    if (scrollBarDragging && scrollPageCount > 0) {
                        hitStyle.styleFlags |= 36;
                        if (canvas != null) {
                            scrollHitX = canvas.getTranslateX() + layoutX;
                            layoutY += canvas.getTranslateY();
                        } else {
                            scrollHitX = layoutX;
                        }
                        if (scrollVisibleRows == 1) {
                            hitStyle.gridLayoutParams = new int[]{scrollHitX, layoutY, layoutWidth, layoutHeight, 0, scrollTotalRows};
                        } else {
                            hitStyle.gridRowCount = (layoutHeight - scrollThumbBounds.height) / scrollPageCount;
                            if (hitStyle.gridRowCount <= 0) {
                                hitStyle.gridRowCount = 1;
                            }
                        }
                        layoutX -= 30;
                        layoutY = -1000;
                        layoutWidth = 125;
                        layoutHeight = 2000;
                    } else if (scrollPageCount <= 0) {
                        layoutY = scrollThumbBounds.top;
                        layoutWidth = 5;
                        layoutHeight = scrollThumbBounds.height;
                    } else {
                        layoutY = scrollTrackTop;
                        layoutWidth = 5;
                        layoutHeight = scrollTrackHeight + 1;
                        if (canvas != null) {
                            scrollHitX = canvas.getTranslateX() + layoutX;
                        } else {
                            scrollHitX = layoutX;
                        }
                        int trackOriginY = scrollTrackTop + (canvas != null ? canvas.getTranslateY() : 0);
                        if (scrollVisibleRows == 1) {
                            hitStyle.gridLayoutParams = new int[]{scrollHitX, trackOriginY, 5, scrollTrackHeight, 0, scrollTotalRows};
                        } else {
                            hitStyle.gridRowCount = (scrollTrackHeight - scrollThumbBounds.height) / scrollPageCount;
                            if (hitStyle.gridRowCount <= 0) {
                                hitStyle.gridRowCount = 1;
                            }
                        }
                    }
                }
            }
        }
        if (this.tickLoop.getRenderingScene() != this.tickLoop.getActiveScene()) {
            IkarScene activeScene = this.tickLoop.getActiveScene();
            IkarScene renderingScene = this.tickLoop.getRenderingScene();
            if (activeScene.getSceneKindId() != renderingScene.getSceneKindId()
                    || activeScene.getSceneKindId() != 4
                    || !GameScreenLayer.isPauseOverlayOpen()) {
                return null;
            }
        }
        if (hitStyle != null && (hitStyle.styleFlags & 64) != 0) {
            return null;
        }
        int canvasTranslateY = 0;
        int canvasTranslateX = 0;
        if (canvas != null) {
            canvasTranslateX = canvas.getTranslateX();
            canvasTranslateY = canvas.getTranslateY();
            layoutX += canvasTranslateX;
            layoutY += canvasTranslateY;
            canvas.setTranslate(0, 0);
        }
        if (canvas != null && hitStyle != null) {
            try {
                if ((hitStyle.styleFlags & 16) != 0) {
                    if (instance != null && instance.focusedComponentId == IntBitUtil.packInt32PairToLong(widgetKind, formFieldId) && !isPointerDown()) {
                        this.deferredInvalidateRects.add(new RippleInvalidateRect(
                                RippleInvalidateRect.KIND_BUTTON_FOCUS,
                                canvas.getTranslateX() + layoutX,
                                canvas.getTranslateY() + layoutY,
                                layoutWidth,
                                layoutHeight));
                    }
                }
                int savedDrawColor = canvas.getDrawColor();
                int highlightColor = IkarCanvas.rgbColor(239, 154, 22);
                if ((hitStyle.styleFlags & 256) != 0 && getWidgetCellValue(formFieldId) != (65535 & formFieldId)) {
                    canvas.setDrawColor(highlightColor);
                    int sin = (int) (96.0d * Math.sin(Math.toRadians((this.highlightAnimPhase % 45) * 4)));
                    canvas.setBlendMode(1, sin, 255 - sin);
                    if (hitStyle.customStyleParams != null) {
                        canvas.fillRect(hitStyle.customStyleParams[WidgetHitStyle.HIGHLIGHT_OVERLAY_X] + canvasTranslateX, hitStyle.customStyleParams[WidgetHitStyle.HIGHLIGHT_OVERLAY_Y] + canvasTranslateY, hitStyle.customStyleParams[WidgetHitStyle.HIGHLIGHT_OVERLAY_WIDTH], hitStyle.customStyleParams[WidgetHitStyle.HIGHLIGHT_OVERLAY_HEIGHT]);
                    } else {
                        canvas.fillRect(layoutX, layoutY, layoutWidth, layoutHeight);
                    }
                    canvas.resetBlendMode();
                }
                if ((hitStyle.styleFlags & 128) != 0) {
                    canvas.setDrawColor(highlightColor);
                    int focusOutlineInset = (this.highlightAnimPhase / 12) % 2;
                    canvas.drawRectOutline(layoutX + focusOutlineInset, layoutY + focusOutlineInset, layoutWidth - (focusOutlineInset * 2), layoutHeight - (focusOutlineInset * 2));
                }
                canvas.setDrawColor(savedDrawColor);
            } catch (Throwable t) {
                canvas.setTranslate(canvasTranslateX, canvasTranslateY);
                throw t;
            }
        }
        if (!this.needsLayoutPass) {
            if (canvas != null) {
                canvas.setTranslate(canvasTranslateX, canvasTranslateY);
            }
            return null;
        }
        WidgetHitInsetEntry hitInset = resolveHitInset(widgetKind, hitStyle);
        int hitLeftBound = layoutX - hitInset.insetLeft;
        int hitRightBound = layoutX + layoutWidth + hitInset.insetRight;
        int hitTop = layoutY - hitInset.insetTop;
        int hitBottomBound = layoutY + layoutHeight + hitInset.insetBottom;
        UiWidget.WidgetKind resolvedWidgetKind = UiWidget.WidgetKind.fromId(widgetKind);
        switch (resolvedWidgetKind) {
            case RADIO_GROUP:
                if (this.tickLoop.getRenderingScene() != this.tickLoop.getActiveScene()) {
                    hitRight = layoutX + layoutWidth;
                    hitLeft = hitLeftBound;
                    layoutHitStyle = hitStyle;
                    hitBottom = hitBottomBound;
                    break;
                }
                hitRight = hitRightBound;
                hitLeft = hitLeftBound;
                layoutHitStyle = hitStyle;
                hitBottom = hitBottomBound;
                break;
            case MENU_LIST_ROW:
                if (getScrollPaneComponent() != null) {
                    hitBottom = hitBottomBound;
                    hitRight = hitRightBound;
                    hitLeft = layoutX;
                    layoutHitStyle = hitStyle;
                    break;
                }
                hitRight = hitRightBound;
                hitLeft = hitLeftBound;
                layoutHitStyle = hitStyle;
                hitBottom = hitBottomBound;
                break;
            case SELECTABLE:
            default:
                hitRight = hitRightBound;
                hitLeft = hitLeftBound;
                layoutHitStyle = hitStyle;
                hitBottom = hitBottomBound;
                break;
            case SOFTKEY_MENU_ITEM:
                if (this.softkeyMenuExpanded) {
                    hitRight = hitRightBound + 120;
                    hitLeft = hitLeftBound;
                    layoutHitStyle = hitStyle;
                    hitBottom = hitBottomBound;
                    break;
                }
                hitRight = hitRightBound;
                hitLeft = hitLeftBound;
                layoutHitStyle = hitStyle;
                hitBottom = hitBottomBound;
                break;
            case SCROLL_LIST:
                if (isComponentKindActive(UiWidget.WidgetKind.SCROLL_LIST.id)) {
                    hitLeft = 0;
                    hitRight = 240;
                    hitTop = 0;
                    hitBottom = 240;
                    layoutHitStyle = hitStyle;
                    break;
                } else if (hitLeftBound < 120) {
                    hitRight = 125;
                    hitLeft = 0;
                    layoutHitStyle = hitStyle;
                    hitBottom = hitBottomBound;
                    break;
                } else {
                    hitRight = 240;
                    hitLeft = 125;
                    layoutHitStyle = hitStyle;
                    hitBottom = hitBottomBound;
                    break;
                }
            case SLIDER:
                if (isComponentActive(widgetKind, formFieldId)) {
                    hitStyle.styleFlags |= 8;
                    hitLeft = 0;
                    hitTop = 0;
                    hitRight = getViewportWidth();
                    hitBottom = getViewportHeight();
                    layoutHitStyle = hitStyle;
                    break;
                }
                hitRight = hitRightBound;
                hitLeft = hitLeftBound;
                layoutHitStyle = hitStyle;
                hitBottom = hitBottomBound;
                break;
            case SCROLL_BAR:
                if (isComponentActive(widgetKind, formFieldId)) {
                    if (hitStyle == null) {
                        hitStyle = new WidgetHitStyle();
                    }
                    hitStyle.styleFlags |= 8;
                    hitRight = hitRightBound;
                    hitLeft = hitLeftBound;
                    layoutHitStyle = hitStyle;
                    hitBottom = hitBottomBound;
                    break;
                } else {
                    hitTop -= 20;
                    hitRight = hitRightBound;
                    hitLeft = hitLeftBound;
                    layoutHitStyle = hitStyle;
                    hitBottom = hitBottomBound + 20;
                    break;
                }
            case PICKER_ROW:
                int stackComponentCount = getDrawComponentCount();
                int stackScanIndex = 0;
                int stackTop = hitTop;
                while (stackScanIndex < stackComponentCount) {
                    UiWidget existingWidget = getDrawComponentAt(stackScanIndex);
                    UiWidget.WidgetKind existingWidgetKind = UiWidget.WidgetKind.fromId(existingWidget.componentKindId);
                    if (existingWidgetKind == UiWidget.WidgetKind.FULLSCREEN_PANEL || existingWidgetKind == UiWidget.WidgetKind.DIALOG_CELL) {
                        int stackAlignMode = formFieldId & 65535;
                        if (stackAlignMode == 0) {
                            if (rectsOverlap(hitLeftBound, stackTop, hitRightBound - hitLeftBound, hitBottomBound - stackTop, existingWidget.layoutX, existingWidget.layoutY, existingWidget.layoutWidth, existingWidget.layoutHeight)) {
                                stackTop = existingWidget.layoutY + existingWidget.layoutHeight;
                            }
                        } else if (stackAlignMode == 1 && rectsOverlap(hitLeftBound, stackTop, hitRightBound - hitLeftBound, hitBottomBound - stackTop, existingWidget.layoutX, existingWidget.layoutY, existingWidget.layoutWidth, existingWidget.layoutHeight)) {
                            hitBottomBound = existingWidget.layoutY;
                            stackScanIndex++;
                            continue;
                        }
                    }
                    stackScanIndex++;
                }
                hitTop = stackTop;
                hitRight = hitRightBound;
                hitLeft = hitLeftBound;
                layoutHitStyle = hitStyle;
                hitBottom = hitBottomBound;
                break;
        }
        if (resolvedWidgetKind == UiWidget.WidgetKind.VOLUME_CONTROL && isComponentKindActive(UiWidget.WidgetKind.VOLUME_CONTROL.id)) {
            hitTop = 0;
            hitBottom += 240;
        }
        if (canvas != null) {
            IkarCanvas.ViewportRect viewportRect = canvas.copyViewportRect();
            double viewportScaleRatio = getLayoutScalePercent() / canvas.getLayoutScalePercent();
            int viewportOffsetX = (int) (((viewportRect.x * 100) / getLayoutScalePercent()) * viewportScaleRatio);
            int viewportOffsetY = (int) (viewportScaleRatio * ((viewportRect.y * 100) / getLayoutScalePercent()));
            hitLeft += viewportOffsetX;
            hitRight += viewportOffsetX;
            hitTop += viewportOffsetY;
            hitBottom += viewportOffsetY;
        }
        if (hitInset.clampToContent && (layoutHitStyle == null || (layoutHitStyle.styleFlags & 32) == 0)) {
            int layoutScalePercent = canvas != null ? canvas.getLayoutScalePercent() : getLayoutScalePercent();
            int contentWidthScaled = (getContentWidth() * 100) / layoutScalePercent;
            int contentHeightScaled = (getContentHeight() * 100) / layoutScalePercent;
            if (hitLeft < 0) {
                hitLeft = 0;
            }
            if (hitTop < 0) {
                hitTop = 0;
            }
            if (hitRight > contentWidthScaled) {
                hitRight = contentWidthScaled;
            }
            if (hitBottom > contentHeightScaled) {
                hitBottom = contentHeightScaled;
                layoutRightScratch = hitRight;
                layoutLeft = hitLeft;
                layoutWidthOut = layoutRightScratch - layoutLeft;
                layoutHeightOut = hitBottom - hitTop;
                if (canvas != null) {
                    canvas.setTranslate(canvasTranslateX, canvasTranslateY);
                }
                return registerLayoutWidget(widgetKind, layoutLeft, hitTop, layoutWidthOut, layoutHeightOut, formFieldId, layoutHitStyle, layoutX, layoutY, canvasTranslateX, canvasTranslateY, canvas);
            }
        }
        layoutRightScratch = hitRight;
        layoutLeft = hitLeft;
        layoutWidthOut = layoutRightScratch - layoutLeft;
        layoutHeightOut = hitBottom - hitTop;
        if (canvas != null) {
            canvas.setTranslate(canvasTranslateX, canvasTranslateY);
        }
        return registerLayoutWidget(widgetKind, layoutLeft, hitTop, layoutWidthOut, layoutHeightOut, formFieldId, layoutHitStyle, layoutX, layoutY, canvasTranslateX, canvasTranslateY, canvas);
    }

    private int getWidgetCellValue(int formFieldId) {
        return this.tickLoop.getActiveScene().readScriptFormField((-65536) & formFieldId, 0);
    }

    public static GameDataArchive getInstance() {
        if (instance == null) {
            instance = new GameDataArchive();
        }
        return instance;
    }

    public static UiWidget createFullscreenOverlay() {
        return instance.createWidgetInternal(null, 2, 0, 0, instance.getViewportWidth(), instance.getViewportHeight(), 0, null);
    }

    public static void clearFocusedWidget() {
        if (instance == null) {
            return;
        }
        instance.focusedComponentId = -1L;
        instance.buttonRippleAnimTick = 0;
    }

    @Override
    protected final void dispatchTouchEvent(TouchEvent touchEvent) {
        int carouselUsesKeyDown;
        UiWidget hitWidget = touchEvent.touchHitComponent;
        if (!(this.tickLoop.getActiveScene() instanceof IkarGameScene) || ((IkarGameScene) this.tickLoop.getActiveScene()).allowTouchWidgetDispatch(touchEvent)) {
            switch (UiWidget.WidgetKind.fromId(hitWidget.componentKindId)) {
                case SPRITE:
                    int spriteTouchType = touchEvent.touchEventType;
                    int spriteCellIndex = hitWidget.componentCellIndex;
                    switch (TouchEvent.TouchEventType.fromId(spriteTouchType)) {
                        case UP:
                            this.surfaceHolder.keyTap(1048576);
                            break;
                        case ENTER:
                            setWidgetGridValue(917504, IntBitUtil.splitIntToShortPair(spriteCellIndex)[IntBitUtil.INT16_PAIR_LO], touchEvent.touchHitComponent);
                            break;
                    }
                    break;
                case BUTTON:
                case BUTTON_ALT:
                    int buttonTouchType = touchEvent.touchEventType;
                    int buttonCellIndex = hitWidget.componentCellIndex;
                    UiWidget rippleWidget = touchEvent.touchHitComponent;
                    switch (TouchEvent.TouchEventType.fromId(buttonTouchType)) {
                        case CLICK:
                            this.surfaceHolder.keyTap(1 << buttonCellIndex);
                            int rippleOriginX = rippleWidget.hitTestX;
                            int rippleOriginY = rippleWidget.hitTestY;
                            UiSpriteLutEntry buttonSprite = buttonEffectSpriteLut[buttonCellIndex == 16 ? 2 : 3];
                            float effectSheetScale = buttonEffectSheets[buttonSprite.sheet].getLogicWidth() / BUTTON_EFFECT_WIDTHS[buttonSprite.sheet];
                            ButtonRippleEffect ripple = this.scriptRuntime.spawnButtonRipple(this, rippleOriginX + (buttonSprite.offsetX * 0.75f), rippleOriginY + (buttonSprite.offsetY * 0.75f), rippleWidget, new Object[]{buttonEffectSheets[buttonSprite.sheet], new float[]{buttonSprite.width * 0.75f, buttonSprite.height * 0.75f, buttonSprite.srcX * effectSheetScale, buttonSprite.srcY * effectSheetScale, buttonSprite.width * effectSheetScale, effectSheetScale * buttonSprite.height}});
                            ripple.velocityX = 10.0f;
                            if (buttonCellIndex == 16) {
                                ripple.velocityX *= -1.0f;
                            }
                            break;
                    }
                    break;
                case FULLSCREEN_PANEL:
                    int panelTouchType = touchEvent.touchEventType;
                    int panelCellIndex = hitWidget.componentCellIndex;
                    switch (TouchEvent.TouchEventType.fromId(panelTouchType)) {
                        case UP:
                        case ENTER:
                            selectWidgetCell(panelCellIndex, touchEvent.touchHitComponent);
                            if (panelTouchType == TouchEvent.TouchEventType.UP.id) {
                                this.surfaceHolder.keyTap(1048576);
                                break;
                            }
                            break;
                    }
                    break;
                case DIALOG_CELL:
                    int dialogTouchType = touchEvent.touchEventType;
                    int dialogCellIndex = hitWidget.componentCellIndex;
                    switch (TouchEvent.TouchEventType.fromId(dialogTouchType)) {
                        case UP:
                        case ENTER:
                        case CLICK:
                            selectWidgetCell(dialogCellIndex, touchEvent.touchHitComponent);
                            if (dialogTouchType == TouchEvent.TouchEventType.UP.id
                                    || dialogTouchType == TouchEvent.TouchEventType.CLICK.id) {
                                this.surfaceHolder.keyTap(1048576);
                                break;
                            }
                            break;
                    }
                    break;
                case CAROUSEL:
                    handleCarouselTouch(touchEvent.touchEventType, hitWidget.componentCellIndex, touchEvent);
                    break;
                case CAROUSEL_KEYS:
                case CAROUSEL_KEYS_ALT:
                    int carouselKeyTouchType = touchEvent.touchEventType;
                    int carouselKeyCellIndex = hitWidget.componentCellIndex;
                    if (carouselKeyCellIndex == 0) {
                        carouselKeyCellIndex = 20;
                    }
                    carouselUsesKeyDown = IntBitUtil.splitIntToShortPair(carouselKeyCellIndex)[IntBitUtil.INT16_PAIR_HI] == 0 ? 1 : 0;
                    switch (TouchEvent.TouchEventType.fromId(carouselKeyTouchType)) {
                        case DOWN:
                            if (carouselUsesKeyDown == 0) {
                                selectWidgetCell(carouselKeyCellIndex, touchEvent.touchHitComponent);
                                break;
                            } else {
                                this.surfaceHolder.keyDown(1 << carouselKeyCellIndex);
                                break;
                            }
                        case LOST:
                        case CANCEL:
                            if (carouselUsesKeyDown != 0) {
                                this.surfaceHolder.keyUp(1 << carouselKeyCellIndex);
                                break;
                            }
                            break;
                    }
                    break;
                case RADIO_GROUP:
                    int radioTouchType = touchEvent.touchEventType;
                    int radioCellIndex = hitWidget.componentCellIndex;
                    switch (TouchEvent.TouchEventType.fromId(radioTouchType)) {
                        case UP:
                        case ENTER:
                            if (getWidgetCellValue(1179648) != 0) {
                                if (getWidgetCellValue(1245184) != radioCellIndex) {
                                    setWidgetGridValue(1245184, radioCellIndex, touchEvent.touchHitComponent);
                                }
                                if (radioTouchType == TouchEvent.TouchEventType.UP.id) {
                                    if (shouldSkipPauseRadioKeyTapAfterTouch()) {
                                        break;
                                    }
                                    this.surfaceHolder.keyTap(1048576);
                                }
                            } else {
                                setWidgetGridValue(1245184, radioCellIndex, touchEvent.touchHitComponent);
                                if (radioTouchType == TouchEvent.TouchEventType.UP.id) {
                                    if (shouldSkipPauseRadioKeyTapAfterTouch()) {
                                        break;
                                    }
                                    this.surfaceHolder.keyTap(1048576);
                                }
                            }
                            break;
                    }
                    break;
                case MENU_LIST_ROW:
                    int menuRowTouchType = touchEvent.touchEventType;
                    int menuRowCellIndex = hitWidget.componentCellIndex;
                    switch (TouchEvent.TouchEventType.fromId(menuRowTouchType)) {
                        case UP:
                        case ENTER:
                            if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_ENGINE_CONTRACT_LIST) {
                            }
                            setWidgetGridValue(917504, IntBitUtil.splitIntToShortPair(menuRowCellIndex)[IntBitUtil.INT16_PAIR_LO], touchEvent.touchHitComponent);
                            if (menuRowTouchType == TouchEvent.TouchEventType.UP.id) {
                                if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_ENGINE_CONTRACT_LIST) {
                                }
                                this.surfaceHolder.keyTap(1048576);
                                break;
                            }
                            break;
                    }
                    break;
                case SELECTABLE:
                    int selectTouchType = touchEvent.touchEventType;
                    int selectCellIndex = hitWidget.componentCellIndex;
                    UiWidget selectableWidget = touchEvent.touchHitComponent;
                    switch (TouchEvent.TouchEventType.fromId(selectTouchType)) {
                        case UP:
                        case ENTER:
                            selectWidgetCell(selectCellIndex, touchEvent.touchHitComponent);
                            if (selectTouchType == TouchEvent.TouchEventType.UP.id) {
                                if (selectableWidget.hasHitStyleFlag(16) && this.focusedComponentId != selectableWidget.packKindAndCellIndex()) {
                                    this.focusedComponentId = touchEvent.touchHitComponent.packKindAndCellIndex();
                                    break;
                                } else {
                                    this.surfaceHolder.keyTap(1048576);
                                    break;
                                }
                            }
                            break;
                    }
                    break;
                case SOFTKEY_MENU_ITEM:
                    int softkeyTouchType = touchEvent.touchEventType;
                    int softkeyCellIndex = hitWidget.componentCellIndex;
                    UiWidget softkeyWidget = touchEvent.touchHitComponent;
                    switch (TouchEvent.TouchEventType.fromId(softkeyTouchType)) {
                        case UP:
                        case ENTER:
                            selectWidgetCell(softkeyCellIndex, touchEvent.touchHitComponent);
                            if (softkeyTouchType == TouchEvent.TouchEventType.UP.id) {
                                if (softkeyWidget.hasHitStyleFlag(16) && this.focusedComponentId != softkeyWidget.packKindAndCellIndex()) {
                                    this.focusedComponentId = touchEvent.touchHitComponent.packKindAndCellIndex();
                                    if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_ENGINE_CONTRACT_LIST) {
                                    }
                                    break;
                                } else {
                                    if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_ENGINE_CONTRACT_LIST
                                            || GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_ENGINE_CONTRACT_CONFIRM) {
                                    }
                                    this.surfaceHolder.keyTap(1048576);
                                    break;
                                }
                            }
                            break;
                    }
                    break;
                case SCROLL_LIST:
                    int scrollListTouchType = touchEvent.touchEventType;
                    int scrollListCellIndex = hitWidget.componentCellIndex;
                    switch (TouchEvent.TouchEventType.fromId(scrollListTouchType)) {
                        case DOWN:
                            selectWidgetCell(scrollListCellIndex, touchEvent.touchHitComponent);
                            break;
                        case CLICK:
                            this.surfaceHolder.keyTap(GameInputState.SOFTKEY_BIT_DOWN);
                            break;
                        case GRID_DRAG:
                            if (touchEvent.localY > 0) {
                                this.surfaceHolder.keyTap(GameInputState.SOFTKEY_BIT_DOWN);
                            }
                            if (touchEvent.localY < 0) {
                                this.surfaceHolder.keyTap(GameInputState.SOFTKEY_BIT_LEFT);
                                break;
                            }
                            break;
                    }
                    break;
                case SLIDER:
                    int sliderTouchType = touchEvent.touchEventType;
                    int sliderCellIndex = hitWidget.componentCellIndex;
                    switch (TouchEvent.TouchEventType.fromId(sliderTouchType)) {
                        case CELL_DRAG:
                            setWidgetGridValue(sliderCellIndex, touchEvent.localY, touchEvent.touchHitComponent);
                            break;
                    }
                    break;
                case SCROLL_BAR:
                    int scrollBarTouchType = touchEvent.touchEventType;
                    int scrollBarCellIndex = hitWidget.componentCellIndex;
                    int[] scrollStyleParams = touchEvent.touchHitComponent.hitStyle.customStyleParams;
                    switch (TouchEvent.TouchEventType.fromId(scrollBarTouchType)) {
                        case CLICK:
                            jumpScrollBarToTouch(scrollBarCellIndex, scrollStyleParams, touchEvent.touchHitComponent);
                            break;
                        case GRID_DRAG:
                            int scrollCellValue = getWidgetCellValue(scrollBarCellIndex) + touchEvent.gridCellX;
                            int scrollMaxCellValue = scrollStyleParams[WidgetHitStyle.SCROLL_STYLE_TOTAL_ROWS] - scrollStyleParams[WidgetHitStyle.SCROLL_STYLE_VISIBLE_ROWS];
                            if (scrollCellValue > scrollMaxCellValue) {
                                scrollCellValue = scrollMaxCellValue;
                            }
                            if (scrollCellValue < 0) {
                                scrollCellValue = 0;
                            }
                            setWidgetGridValue(scrollBarCellIndex, scrollCellValue, touchEvent.touchHitComponent);
                            break;
                        case CELL_DRAG:
                            setWidgetGridValue(scrollBarCellIndex, touchEvent.gridCellX, touchEvent.touchHitComponent);
                            break;
                    }
                    break;
                case PICKER_ROW:
                    int pickerTouchType = touchEvent.touchEventType;
                    int pickerCellIndex = hitWidget.componentCellIndex;
                    switch (TouchEvent.TouchEventType.fromId(pickerTouchType)) {
                        case ON:
                            IkarScene k = GameTickLoop.getInstance().getActiveScene();
                            if (k.getSceneKindId() == 4) {
                                GameScreenLayer gameScreenLayer = (GameScreenLayer) k;
                                if (gameScreenLayer.getDialogClosePhase() != this.lastDialogClosePhase) {
                                    this.lastDialogClosePhase = gameScreenLayer.getDialogClosePhase();
                                    UiWidget pickerWidget = touchEvent.touchHitComponent;
                                    int[] pickerStyleParams = pickerWidget.hitStyle.customStyleParams;
                                    int pickerCellValue = getWidgetCellValue(pickerWidget.componentCellIndex);
                                    if (touchEvent.touchPointerIndex == 0 && touchEvent.localX == 0) {
                                        int nextPickerValue = (pickerWidget.componentCellIndex & 65535) == 0 ? pickerCellValue - 1 : pickerCellValue + 1;
                                        int pickerMaxCellValue = pickerStyleParams[WidgetHitStyle.SCROLL_STYLE_TOTAL_ROWS] - pickerStyleParams[WidgetHitStyle.SCROLL_STYLE_VISIBLE_ROWS];
                                        if (nextPickerValue > pickerMaxCellValue) {
                                            nextPickerValue = pickerMaxCellValue;
                                        }
                                        setWidgetGridValue(pickerWidget.componentCellIndex, nextPickerValue >= 0 ? nextPickerValue : 0, touchEvent.touchHitComponent);
                                        break;
                                    }
                                }
                            }
                            break;
                    }
                    break;
                case VOLUME_CONTROL:
                    int volumeTouchType = touchEvent.touchEventType;
                    int volumeCellIndex = hitWidget.componentCellIndex;
                    switch (TouchEvent.TouchEventType.fromId(volumeTouchType)) {
                        case LEAVE:
                        case CANCEL:
                            setWidgetGridValue(1310720, 0, touchEvent.touchHitComponent);
                            break;
                        case CLICK:
                            if (getWidgetCellValue(1310720) == 0) {
                                this.surfaceHolder.keyTap(1048576);
                                break;
                            }
                            break;
                        case GRID_DRAG:
                            setWidgetGridValue(1310720, 1, touchEvent.touchHitComponent);
                            if (touchEvent.gridCellX >= 0) {
                                if (touchEvent.gridCellX > 0) {
                                    this.surfaceHolder.keyTap(524288);
                                    break;
                                }
                            } else {
                                this.surfaceHolder.keyTap(131072);
                                break;
                            }
                            break;
                        default:
                            break;
                    }
                    break;
                case FOCUS_OVERLAY:
                    int focusTouchType = touchEvent.touchEventType;
                    int focusCellIndex = hitWidget.componentCellIndex;
                    switch (TouchEvent.TouchEventType.fromId(focusTouchType)) {
                        case DOWN:
                            this.buttonRippleAnimTick = 0;
                            if (findScrollBarTouchEvent(TouchEvent.TouchEventType.DOWN.id) == null) {
                                if (this.focusedComponentId == -1 || findTouchEvent(this.focusedComponentId, TouchEvent.TouchEventType.DOWN.id) == null) {
                                    clearFocusedWidget();
                                    break;
                                }
                            }
                            break;
                        case UP:
                            if (this.focusedComponentId == -1 || findScrollBarTouchEvent(TouchEvent.TouchEventType.UP.id) != null || findTouchEvent(this.focusedComponentId, TouchEvent.TouchEventType.UP.id) != null) {
                            }
                            break;
                        case DRAG:
                            if (this.focusedComponentId == -1 || findTouchEvent(this.focusedComponentId, TouchEvent.TouchEventType.DRAG.id) != null) {
                            }
                            break;
                    }
                    clearFocusedWidget();
                    break;
                case SOFTKEY_CHORD_DOWN:
                    int chordDownTouchType = touchEvent.touchEventType;
                    int chordDownCellIndex = hitWidget.componentCellIndex;
                    if (chordDownCellIndex == 0) {
                        chordDownCellIndex = 20;
                    }
                    carouselUsesKeyDown = IntBitUtil.splitIntToShortPair(chordDownCellIndex)[IntBitUtil.INT16_PAIR_HI] == 0 ? 1 : 0;
                    switch (TouchEvent.TouchEventType.fromId(chordDownTouchType)) {
                        case DOWN:
                            if (carouselUsesKeyDown == 0) {
                                selectWidgetCell(chordDownCellIndex, touchEvent.touchHitComponent);
                                break;
                            } else {
                                this.surfaceHolder.keyDown(1 << chordDownCellIndex);
                                break;
                            }
                    }
                    break;
                case SOFTKEY_CHORD_UP:
                    int chordUpTouchType = touchEvent.touchEventType;
                    int chordUpCellIndex = hitWidget.componentCellIndex;
                    if (chordUpCellIndex == 0) {
                        chordUpCellIndex = 20;
                    }
                    carouselUsesKeyDown = IntBitUtil.splitIntToShortPair(chordUpCellIndex)[IntBitUtil.INT16_PAIR_HI] == 0 ? 1 : 0;
                    switch (TouchEvent.TouchEventType.fromId(chordUpTouchType)) {
                        case UP:
                            if (carouselUsesKeyDown == 0) {
                                selectWidgetCell(chordUpCellIndex, touchEvent.touchHitComponent);
                                break;
                            } else {
                                this.surfaceHolder.keyDown(1 << chordUpCellIndex);
                                break;
                            }
                    }
                    break;
                case PLACEHOLDER_18:
                    int placeholderTouchType = touchEvent.touchEventType;
                    int placeholderCellIndex = hitWidget.componentCellIndex;
                    break;
                case CAROUSEL_PREV:
                    handleCarouselTouch(touchEvent.touchEventType, hitWidget.componentCellIndex, touchEvent);
                    break;
                case CAROUSEL_NEXT:
                    handleCarouselTouch(touchEvent.touchEventType, hitWidget.componentCellIndex, touchEvent);
                    break;
                case TOGGLE_ON:
                    int toggleTouchType = touchEvent.touchEventType;
                    int toggleCellIndex = hitWidget.componentCellIndex;
                    switch (TouchEvent.TouchEventType.fromId(toggleTouchType)) {
                        case ON:
                            selectWidgetCell(toggleCellIndex, touchEvent.touchHitComponent);
                            break;
                    }
            }
        }
    }

    @Override
    public final void beginLayoutPass(IkarCanvas canvas) {
        super.beginLayoutPass(canvas);
    }

    @Override
    public final void endLayoutPass(IkarCanvas canvas) {
        UiWidget scrollBarScratch;
        UiWidget bottomSoftkeyScratch;
        UiWidget topSoftkeyScratch;
        UiWidget topSoftkeyWidget = null;
        UiWidget bottomSoftkeyWidget = null;
        UiWidget scrollBarWidget = null;
        UiWidget focusOverlayWidget = null;
        int drawComponentCount = getDrawComponentCount();
        for (int scanIndex = 0; scanIndex < drawComponentCount; scanIndex++) {
            UiWidget currentWidget = getDrawComponentAt(scanIndex);
            UiWidget.WidgetKind currentWidgetKind = UiWidget.WidgetKind.fromId(currentWidget.componentKindId);
            if (currentWidgetKind == UiWidget.WidgetKind.SCROLL_BAR) {
                scrollBarScratch = currentWidget;
                bottomSoftkeyScratch = bottomSoftkeyWidget;
                topSoftkeyScratch = topSoftkeyWidget;
            } else if (currentWidgetKind == UiWidget.WidgetKind.SOFTKEY_MENU_ITEM) {
                short softkeyRowIndex = IntBitUtil.splitIntToShortPair(currentWidget.componentCellIndex)[IntBitUtil.INT16_PAIR_LO];
                UiWidget topCandidate = (topSoftkeyWidget == null || IntBitUtil.splitIntToShortPair(topSoftkeyWidget.componentCellIndex)[IntBitUtil.INT16_PAIR_LO] > softkeyRowIndex) ? currentWidget : topSoftkeyWidget;
                if (bottomSoftkeyWidget == null || IntBitUtil.splitIntToShortPair(bottomSoftkeyWidget.componentCellIndex)[IntBitUtil.INT16_PAIR_LO] < softkeyRowIndex) {
                    bottomSoftkeyScratch = currentWidget;
                    topSoftkeyScratch = topCandidate;
                    scrollBarScratch = scrollBarWidget;
                } else {
                    bottomSoftkeyScratch = bottomSoftkeyWidget;
                    topSoftkeyScratch = topCandidate;
                    scrollBarScratch = scrollBarWidget;
                }
            } else {
                scrollBarScratch = scrollBarWidget;
                bottomSoftkeyScratch = bottomSoftkeyWidget;
                topSoftkeyScratch = topSoftkeyWidget;
            }
            if (!currentWidget.hasHitStyleFlag(16)) {
                currentWidget = focusOverlayWidget;
            }
            focusOverlayWidget = currentWidget;
            scrollBarWidget = scrollBarScratch;
            bottomSoftkeyWidget = bottomSoftkeyScratch;
            topSoftkeyWidget = topSoftkeyScratch;
        }
        if (topSoftkeyWidget != null) {
            topSoftkeyWidget.layoutY -= 10;
            topSoftkeyWidget.layoutHeight += 10;
        }
        if (bottomSoftkeyWidget != null) {
            bottomSoftkeyWidget.layoutHeight += 10;
        }
        if (topSoftkeyWidget != null && scrollBarWidget != null) {
            int[] scrollStyleParamsCopy = new int[scrollBarWidget.hitStyle.customStyleParams.length];
            System.arraycopy(scrollBarWidget.hitStyle.customStyleParams, 0, scrollStyleParamsCopy, 0, scrollStyleParamsCopy.length);
            WidgetHitStyle pickerHitStyle = WidgetHitStyle.withCustomStyleParams(scrollStyleParamsCopy);
            if (isComponentCaptured(9, topSoftkeyWidget.componentCellIndex) || isComponentCaptured(13, scrollBarWidget.componentCellIndex | 0)) {
                addLayoutComponent(13, topSoftkeyWidget.layoutX, 0, topSoftkeyWidget.layoutWidth, topSoftkeyWidget.layoutY, scrollBarWidget.componentCellIndex | 0, pickerHitStyle);
            }
            if (isComponentCaptured(9, bottomSoftkeyWidget.componentCellIndex) || isComponentCaptured(13, scrollBarWidget.componentCellIndex | 1)) {
                addLayoutComponent(13, bottomSoftkeyWidget.layoutX, bottomSoftkeyWidget.layoutHeight + bottomSoftkeyWidget.layoutY, bottomSoftkeyWidget.layoutWidth, 240, scrollBarWidget.componentCellIndex | 1, pickerHitStyle);
            }
        }
        if (focusOverlayWidget != null) {
            addLayoutComponent(15, 0, 0, getViewportWidth(), getViewportHeight(), 0, WidgetHitStyle.withStyleFlags(1));
        }
        int savedTranslateX = canvas.getTranslateX();
        int savedTranslateY = canvas.getTranslateY();
        int savedLayoutScalePercent = canvas.getLayoutScalePercent();
        canvas.setTranslate((getContentX() * 100) / this.app.getLayoutScalePercent(), (getContentY() * 100) / this.app.getLayoutScalePercent());
        canvas.setLayoutScalePercent(getLayoutScalePercent() + 1);
        for (int rippleRectIndex = 0; rippleRectIndex < this.deferredInvalidateRects.size(); rippleRectIndex++) {
            RippleInvalidateRect invalidateRect = this.deferredInvalidateRects.elementAt(rippleRectIndex);
            if (invalidateRect.kind == RippleInvalidateRect.KIND_BUTTON_FOCUS) {
                int rippleLeft;
                int rippleTop;
                int rippleWidth;
                int rippleHeight;
                int ripplePhaseDivisor;
                if (invalidateRect.width <= 30 || invalidateRect.height <= 30) {
                    rippleLeft = invalidateRect.x;
                    rippleTop = invalidateRect.y;
                    rippleWidth = invalidateRect.width;
                    rippleHeight = invalidateRect.height;
                    ripplePhaseDivisor = 2;
                } else {
                    rippleLeft = invalidateRect.x + 4;
                    rippleTop = invalidateRect.y + 3;
                    rippleWidth = invalidateRect.width - 8;
                    rippleHeight = invalidateRect.height - 6;
                    ripplePhaseDivisor = 3;
                }
                int rippleAnimFrame = (this.buttonRippleAnimTick / ripplePhaseDivisor) % 6;
                int rippleAlpha = rippleAnimFrame == 0 ? 255 : rippleAnimFrame == 1 ? 224 : rippleAnimFrame == 2 ? 192 : rippleAnimFrame == 3 ? 160 : rippleAnimFrame == 4 ? 128 : 96;
                int rippleDrawTop = rippleTop - 3;
                int rippleDrawHeight = rippleHeight + 6;
                int rippleCenterX = rippleLeft + (rippleWidth / 2);
                int rippleHalfWidth = rippleWidth / 2;
                canvas.setBlendMode(1, rippleAlpha, 255 - rippleAlpha);
                drawStyledRect(canvas, rippleCenterX - 5, rippleDrawTop, 5.0f, rippleDrawHeight, 8);
                drawStyledRect(canvas, rippleLeft + 2, rippleDrawTop, rippleWidth - 4, rippleDrawHeight, 9);
                drawStyledRect(canvas, rippleCenterX + rippleHalfWidth, rippleDrawTop, 5.0f, rippleDrawHeight, 10);
                if (rippleAnimFrame > 0) {
                    drawStyledRect(canvas, (rippleCenterX - 5) - rippleAnimFrame, rippleDrawTop - rippleAnimFrame, 5.0f, (rippleAnimFrame * 2) + rippleDrawHeight, 8);
                    drawStyledRect(canvas, rippleCenterX - rippleAnimFrame, rippleDrawTop - rippleAnimFrame, (rippleAnimFrame * 2) + rippleHalfWidth, (rippleAnimFrame * 2) + rippleDrawHeight, 9);
                    drawStyledRect(canvas, rippleCenterX + rippleHalfWidth + rippleAnimFrame, rippleDrawTop - rippleAnimFrame, 5.0f, (rippleAnimFrame * 2) + rippleDrawHeight, 10);
                }
                canvas.setBlendMode(0, 255, 0);
                this.buttonRippleAnimTick = (this.buttonRippleAnimTick + 1) % Integer.MAX_VALUE;
            }
        }
        this.deferredInvalidateRects.removeAllElements();
        this.highlightAnimPhase = (this.highlightAnimPhase + 1) % Integer.MAX_VALUE;
        canvas.setLayoutScalePercent(savedLayoutScalePercent);
        canvas.setTranslate(savedTranslateX, savedTranslateY);
        super.endLayoutPass(canvas);
    }

    @Override
    protected final void flushTouchBatch() {
        super.flushTouchBatch();
    }

    @Override
    public final void drawLayer(IkarCanvas canvas) {
        if (this.screenshotPending && this.layerBitmap != null) {
            if (Environment.getExternalStorageState().equals("mounted")) {
                String storageRoot = System.getenv("EXTERNAL_STORAGE2");
                if (storageRoot == null) {
                    storageRoot = System.getenv("EXTERNAL_STORAGE");
                }
                if (storageRoot == null) {
                    storageRoot = Environment.getExternalStorageDirectory().getPath();
                }
                File screenshotDir = new File(storageRoot + "/rdgs/");
                screenshotDir.mkdirs();
                Date captureTime = new Date();
                String screenshotBasename = this.screenshotFilename;
                if (screenshotBasename == null) {
                    screenshotBasename = String.format("%4d%02d%02d-%02d%02d%02d.png",
                            captureTime.getYear() + 1900, captureTime.getMonth(), captureTime.getDate(),
                            captureTime.getHours(), captureTime.getMinutes(), captureTime.getSeconds());
                }
                String outputPath = screenshotDir.getAbsolutePath() + "/" + screenshotBasename;
                Bitmap outputBitmap = null;
                FileOutputStream outputStream = null;
                try {
                    Bitmap layerAndroidBitmap = (Bitmap) this.layerBitmap.getBitmapHandle();
                    if (this.screenshotScalePercent == 0) {
                        IkarBitmap fullSurfaceBitmap = IkarBitmap.createBitmap(this.surfaceHolder.getWidth(), this.surfaceHolder.getHeight(), false, Bitmap.Config.ARGB_8888);
                        IkarCanvas fullSurfaceCanvas = fullSurfaceBitmap.createCanvas();
                        fullSurfaceCanvas.setDrawColorRgb(0, 0, 0);
                        fullSurfaceCanvas.fillRect(0.0f, 0.0f, fullSurfaceBitmap.getLogicWidth(), fullSurfaceBitmap.getLogicHeight());
                        fullSurfaceCanvas.drawBitmapScaled(this.layerBitmap, getContentX(), getContentY(), getContentWidth(), getContentHeight(), 0, 0, this.layerBitmap.getLogicWidth(), this.layerBitmap.getLogicHeight());
                        SystemUiBar.getInstance().drawLayer(fullSurfaceCanvas);
                        outputBitmap = (Bitmap) fullSurfaceBitmap.getBitmapHandle();
                    } else {
                        outputBitmap = Bitmap.createScaledBitmap(layerAndroidBitmap,
                                (layerAndroidBitmap.getWidth() * this.screenshotScalePercent) / 100,
                                (layerAndroidBitmap.getHeight() * this.screenshotScalePercent) / 100, true);
                    }
                    outputStream = new FileOutputStream(outputPath);
                    Bitmap.CompressFormat compressFormat = Bitmap.CompressFormat.PNG;
                    String lowerBasename = screenshotBasename.toLowerCase();
                    if (lowerBasename.endsWith(".jpg") || lowerBasename.endsWith(".jpeg")) {
                        compressFormat = Bitmap.CompressFormat.JPEG;
                    }
                    if (!outputBitmap.compress(compressFormat, 100, outputStream)) {
                        throw new Exception("compress result=false");
                    }
                    outputStream.flush();
                    this.screenshotResultMessage = screenshotDir.getAbsolutePath() + "/\n" + screenshotBasename;
                    this.app.getMainThreadHandler().post(new ScreenshotResultToastShortRunnable(this));
                } catch (Exception e) {
                    e.printStackTrace();
                    this.screenshotResultMessage = "Capture failed\n" + e;
                    this.app.getMainThreadHandler().post(new ScreenshotResultToastLongRunnable(this));
                } finally {
                    if (outputStream != null) {
                        try {
                            outputStream.close();
                        } catch (Exception ignored) {
                        }
                    }
                    if (outputBitmap != null) {
                        outputBitmap.recycle();
                    }
                    this.screenshotPending = false;
                }
            } else {
                this.screenshotResultMessage = "No SD card";
                this.app.getMainThreadHandler().post(new ScreenshotResultToastLongRunnable(this));
                this.screenshotPending = false;
            }
        }
        int layoutScalePercent = this.app.getLayoutScalePercent();
        int layerWidth = (getContentWidth() * 100) / layoutScalePercent;
        int layerHeight = (getContentHeight() * 100) / layoutScalePercent;
        if (this.layerBitmap == null || this.layerBitmap.getLogicWidth() != layerWidth || this.layerBitmap.getLogicHeight() != layerHeight) {
            if (this.layerBitmap != null) {
                this.layerCanvas.releaseCanvas();
                this.layerBitmap.dispose();
            }
            this.layerBitmap = IkarBitmap.createRgb565Scaled(layerWidth, layerHeight);
            this.layerCanvas = this.layerBitmap.createCanvas();
            IkarScene primaryScene = this.tickLoop.getSceneAt(0);
            this.tickLoop.requestFullLayerRender();
            if (primaryScene.getSceneKindId() == 2) {
                ((GameSimulation) primaryScene).recreateOffscreenStatusBarBitmap();
            }
        }
        this.layerCanvas = this.surfaceHolder.prepareCanvas(this.layerCanvas);
        this.layerCanvas.setFontContext(this.glyphRenderer);
        long layerSceneStartNs = System.nanoTime();
        this.tickLoop.renderAllScenes(this.layerCanvas);
        RdgsPerf.addLayerSceneMs((System.nanoTime() - layerSceneStartNs) / 1_000_000L);
        this.surfaceHolder.unlockCanvasAndPost(this.layerCanvas);
        long layerBlitStartNs = System.nanoTime();
        canvas.drawBitmapScaled(this.layerBitmap, getContentX(), getContentY(), getContentWidth(), getContentHeight(), 0, 0, this.layerBitmap.getLogicWidth(), this.layerBitmap.getLogicHeight());
        RdgsPerf.addLayerBlitMs((System.nanoTime() - layerBlitStartNs) / 1_000_000L);
        if (SystemUiBar.getInstance().showSystemBar) {
            return;
        }
        canvas.setDrawColorRgb(255, 0, 0);
        canvas.drawLine(getContentX(), getContentY() + ((this.scrollOffsetY * getLayoutScalePercent()) / 100.0f), getContentX() + getContentWidth(), getContentY() + ((this.scrollOffsetY * getLayoutScalePercent()) / 100.0f));
        canvas.drawLine(getContentX() + ((this.scrollOffsetX * getLayoutScalePercent()) / 100.0f), getContentY(), getContentX() + ((this.scrollOffsetX * getLayoutScalePercent()) / 100.0f), getContentY() + getContentHeight());
    }

    @Override
    public final boolean shouldClearDrawListOnSceneTransition() {
        return true;
    }

    @Override
    public final void onOrientationAnimBegin() {
        clearFocusedWidget();
    }

    @Override
    public final void onLayerPause() {
        clearFocusedWidget();
    }

    @Override
    public final void onLayerResume() {
    }

    @Override
    public final void onLayerDestroy() {
    }

    public final int getViewportWidth() {
        return (getContentWidth() * 100) / getLayoutScalePercent();
    }

    public final int getViewportHeight() {
        return (getContentHeight() * 100) / getLayoutScalePercent();
    }

    private static final class ScrollThumbBounds {
        int top;
        int height;
    }

    private static final class RippleInvalidateRect {
        static final int KIND_BUTTON_FOCUS = 0;

        final int kind;
        final int x;
        final int y;
        final int width;
        final int height;

        RippleInvalidateRect(int kind, int x, int y, int width, int height) {
            this.kind = kind;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
    }
}
