package kui;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LightingColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Region;
import android.os.Build;
import android.view.Display;
import android.view.WindowManager;
import java.lang.reflect.Array;
import ikar.android.util.UiStringTable;
import ikar.android.boot.IkarBootConfig;

/**
 * Ikar 2D canvas wrapper — clip stack, blend modes, bitmap/text draw.
 * Bound to Android {@link Canvas} or off-screen {@link IkarBitmap} bitmap.
 */
public final class IkarCanvas {

    protected static IkarBitmap sharedScaleUpBitmapWrapper;

    protected static IkarCanvas sharedScaleUpCanvas;

    protected boolean enableScaleUpFilter;

    protected int[] scaleUpThresholdSize;

    protected int scaleUpMode;

    private int[] clipBoundsScratch;

    private int lightingFilterGray;

    private LightingColorFilter lightingColorFilter;

    private ViewportRect viewportRectCopy;

    public Canvas androidCanvas;

    protected IkarBitmap backingBitmapWrapper;

    protected ViewportRect viewportRect;

    protected IkarFontContext activeFontContext;

    protected IkarFontContext fontContextScratch;

    protected float[][] clipStack;

    protected int clipStackDepth;

    private int canvasClipSaveDepth;

    private int canvasBaseSaveCount;

    protected Region clipRegion;

    protected int[][] blendModeStack;

    protected int blendModeStackDepth;

    protected int translateX;

    protected int translateY;

    protected int surfaceWidthPx;

    protected int surfaceHeightPx;

    protected int blendMode;

    protected int blendAlphaA;

    protected int blendAlphaB;

    protected int drawFlipFlags;

    protected boolean bitmapFilterEnabled;

    protected float[] textWidthScratch;

    protected Paint drawPaint;

    protected int layoutScalePercent;

    protected int scaleDenomW;

    protected int scaleDenomH;

    protected Matrix matrixScratch;

    protected static IkarBitmap[] blendScratchBitmapWrappers = new IkarBitmap[2];

    protected static IkarCanvas[] blendScratchCanvases = new IkarCanvas[2];

    protected static int[][] blendSrcPixelsScratch = new int[2][];

    protected static int[][] blendDstPixelsScratch = new int[2][];

    protected static int[] blendRectScratch = new int[4];

    private static RectF scratchRectF0 = new RectF();

    private static RectF scratchRectF1 = new RectF();

    private static RectF scratchRectF2 = new RectF();

    private static int[] scratchIntPair = new int[2];

    private static float[] scratchFloatPair = new float[2];

    private static Rect bitmapSrcRectScratch = new Rect();

    private static RectF bitmapDstRectScratch = new RectF();

    private static Rect scaleUpDestRectScratch = new Rect();

    private static Paint scaleUpPaintScratch = new Paint();

    private static int[] scratchIntQuad = new int[4];

    public IkarCanvas(Canvas canvas) {
        this.viewportRect = new ViewportRect();
        this.clipRegion = new Region();
        this.layoutScalePercent = 100;
        this.scaleDenomW = 1;
        this.scaleDenomH = 1;
        this.matrixScratch = new Matrix();
        this.scaleUpThresholdSize = new int[2];
        this.clipBoundsScratch = new int[4];
        this.lightingFilterGray = 255;
        this.lightingColorFilter = new LightingColorFilter(Color.rgb(this.lightingFilterGray, this.lightingFilterGray, this.lightingFilterGray), 0);
        this.viewportRectCopy = new ViewportRect();
        bindCanvas(canvas, (IkarBitmap) null);
    }

    public IkarCanvas(IkarBitmap bitmapWrapper) {
        this.viewportRect = new ViewportRect();
        this.clipRegion = new Region();
        this.layoutScalePercent = 100;
        this.scaleDenomW = 1;
        this.scaleDenomH = 1;
        this.matrixScratch = new Matrix();
        this.scaleUpThresholdSize = new int[2];
        this.clipBoundsScratch = new int[4];
        this.lightingFilterGray = 255;
        this.lightingColorFilter = new LightingColorFilter(Color.rgb(this.lightingFilterGray, this.lightingFilterGray, this.lightingFilterGray), 0);
        this.viewportRectCopy = new ViewportRect();
        bindCanvas(new Canvas((Bitmap) bitmapWrapper.getBitmapHandle()), bitmapWrapper);
    }

    public static int rgbColor(int red, int green, int blue) {
        return Color.argb(255, red, green, blue);
    }

    private void blitBitmapInternal(Bitmap bitmap, float destX, float destY, float destW, float destH, int srcX, int srcY, int srcW, int srcH) {
        IkarSurfaceView surfaceView = IkarSurfaceView.getInstance();
        if (srcX < 0) {
            srcW += srcX;
            srcX = 0;
        }
        if (srcX + srcW > bitmap.getWidth()) {
            srcW = bitmap.getWidth() - srcX;
        }
        if (srcY < 0) {
            srcH += srcY;
            srcY = 0;
        }
        if (srcY + srcH > bitmap.getHeight()) {
            srcH = bitmap.getHeight() - srcY;
        }
        if (srcW <= 0 || srcH <= 0) {
            return;
        }
        IkarCanvas blendPass = beginBlendDrawPass(destX, destY, destW, destH);
        Rect rect = bitmapSrcRectScratch;
        RectF rectF = bitmapDstRectScratch;
        rect.set(srcX, srcY, srcX + srcW, srcY + srcH);
        rectF.set(destX - 0.005f, destY - 0.005f, destX + destW + 0.01f, destY + destH + 0.01f);
        int scaledWidthRemainder = ((int) ((this.layoutScalePercent * destW) / 100.0f)) % srcW;
        int scaledHeightRemainder = ((int) ((this.layoutScalePercent * destH) / 100.0f)) % srcH;
        boolean filterWasEnabled = this.bitmapFilterEnabled;
        boolean enableFilterForDraw = surfaceView.getAllowVolumeKeyPassthrough() && ((1 < scaledWidthRemainder && scaledWidthRemainder < srcW + (-1)) || (1 < scaledHeightRemainder && scaledHeightRemainder < srcH + (-1)));
        if (filterWasEnabled != enableFilterForDraw) {
            setBitmapFilterEnabled(enableFilterForDraw);
        }
        if (this.drawFlipFlags == 0) {
            drawBitmapWithOptionalScaleUp(blendPass.androidCanvas, bitmap, rect, rectF, this.drawPaint);
        } else {
            Matrix matrix = blendPass.androidCanvas.getMatrix();
            switch (this.drawFlipFlags) {
                case 1:
                    blendPass.androidCanvas.scale(-1.0f, 1.0f, rectF.left + (rectF.width() / 2.0f), rectF.top + (rectF.height() / 2.0f));
                    break;
                case 2:
                    blendPass.androidCanvas.scale(1.0f, -1.0f, rectF.left + (rectF.width() / 2.0f), rectF.top + (rectF.height() / 2.0f));
                    break;
                case 3:
                    blendPass.androidCanvas.scale(-1.0f, -1.0f, rectF.left + (rectF.width() / 2.0f), rectF.top + (rectF.height() / 2.0f));
                    break;
            }
            drawBitmapWithOptionalScaleUp(blendPass.androidCanvas, bitmap, rect, rectF, this.drawPaint);
            blendPass.androidCanvas.setMatrix(matrix);
        }
        if (filterWasEnabled != enableFilterForDraw) {
            setBitmapFilterEnabled(filterWasEnabled);
        }
        finishBlendDrawPass();
    }

    private void drawBitmapWithOptionalScaleUp(Canvas canvas, Bitmap bitmap, Rect srcRect, RectF dstRect, Paint paint) {
        if (canvas == null || bitmap == null) {
            return;
        }
        if (!this.enableScaleUpFilter || this.layoutScalePercent % 100 == 0 || srcRect.width() >= this.scaleUpThresholdSize[0] + 1.0d || srcRect.height() >= this.scaleUpThresholdSize[1] + 1.0d) {
            canvas.drawBitmap(bitmap, srcRect, dstRect, paint);
            return;
        }
        Rect upscaleDestRect = scaleUpDestRectScratch;
        Paint upscalePaint = scaleUpPaintScratch;
        if (this.scaleUpMode == 0) {
            upscalePaint.setFilterBitmap(true);
            canvas.drawBitmap(bitmap, srcRect, dstRect, upscalePaint);
            return;
        }
        int scaleFactor = this.scaleUpMode + 1;
        int upscaleWidth = srcRect.width() * scaleFactor;
        int upscaleHeight = scaleFactor * srcRect.height();
        if (sharedScaleUpBitmapWrapper == null || sharedScaleUpBitmapWrapper.getLogicWidth() < upscaleWidth || sharedScaleUpBitmapWrapper.getLogicHeight() < upscaleHeight) {
            if (sharedScaleUpBitmapWrapper != null) {
                sharedScaleUpBitmapWrapper.dispose();
            }
            sharedScaleUpBitmapWrapper = IkarBitmap.createBitmap(upscaleWidth, upscaleHeight, false, Bitmap.Config.ARGB_8888);
            if (sharedScaleUpCanvas != null) {
                sharedScaleUpCanvas.androidCanvas = null;
            }
            sharedScaleUpCanvas = sharedScaleUpBitmapWrapper.createCanvas();
        }
        upscalePaint.setFilterBitmap(false);
        upscaleDestRect.set(0, 0, upscaleWidth, upscaleHeight);
        sharedScaleUpBitmapWrapper.clearToTransparentRgb(255, 255, 255);
        sharedScaleUpCanvas.androidCanvas.drawBitmap(bitmap, srcRect, upscaleDestRect, upscalePaint);
        upscalePaint.setFilterBitmap(true);
        canvas.drawBitmap((Bitmap) sharedScaleUpBitmapWrapper.getBitmapHandle(), upscaleDestRect, dstRect, upscalePaint);
    }

    private static void releaseEmptyBitmapWrapper(IkarBitmap bitmapWrapper) {
        if (bitmapWrapper != null && bitmapWrapper.bitmap == null) {
            try {
                bitmapWrapper.lazyLoadBitmap();
            } catch (Exception e) {
            }
        }
    }

    private void drawTextInternal(TextDrawLayout textLayout, String str, float textX, float textY, int alignmentFlags) {
        int savedFontTier;
        float penX;
        int runStartIndex;
        int previousFontTier = -1;
        if (UiStringTable.isJapaneseLocale() || textLayout == null) {
            savedFontTier = -1;
        } else {
            if (textLayout.getFontSizeTierIndex() != -1 && textLayout.getFontSizeTierIndex() != this.activeFontContext.getFontSizeTierIndex()) {
                previousFontTier = this.activeFontContext.getFontSizeTierIndex();
                this.activeFontContext.setFontSizeTier(textLayout.getFontSizeTierIndex());
            }
            textX = textLayout.adjustX(textX);
            textY = textLayout.adjustY(textY);
            alignmentFlags = textLayout.mergeAlignmentFlags(alignmentFlags);
            savedFontTier = previousFontTier;
        }
        String formattedText = UiStringTable.formatUiString(str);
        if ((alignmentFlags & 2) != 0) {
            textX -= this.activeFontContext.measureTextWidthFloat(formattedText) / 2.0f;
        } else if ((alignmentFlags & 4) != 0) {
            textX -= this.activeFontContext.measureTextWidthFloat(formattedText);
        }
        if ((alignmentFlags & 32) != 0) {
            textY -= this.activeFontContext.getTextSizePx() / 2;
        } else if ((alignmentFlags & 64) != 0) {
            textY -= this.activeFontContext.getTextSizePx();
        }
        int textSizePx = this.activeFontContext.getTextSizePx();
        this.activeFontContext.getHalfLineHeightPx();
        this.drawPaint.setTextSize(textSizePx);
        this.drawPaint.setTypeface(((Paint) this.activeFontContext.getTextPaint()).getTypeface());
        float ascent = (textY - this.drawPaint.ascent()) - 0.9f;
        this.drawPaint.setAntiAlias(true);
        if (this.activeFontContext.getTypefaceFamilyIndex() == 2) {
            this.androidCanvas.drawText(formattedText, textX, ascent, this.drawPaint);
        } else {
            this.activeFontContext.getTextSizePx();
            int glyphSlotWidthTenths = (int) ((this.activeFontContext.getHalfLineHeightPx() * 10.0f) + 0.01f);
            int textWidths = ((Paint) this.activeFontContext.getTextPaint()).getTextWidths(formattedText, this.textWidthScratch);
            runStartIndex = 0;
            float penTenths = textX * 10.0f;
            for (int charIndex = 0; charIndex < textWidths; charIndex++) {
                if (((int) (((this.textWidthScratch[charIndex] * 10.0f) + 10.0f) / glyphSlotWidthTenths)) * glyphSlotWidthTenths <= glyphSlotWidthTenths) {
                    if (charIndex - runStartIndex > 0) {
                        this.drawPaint.setStyle(Paint.Style.FILL_AND_STROKE);
                        this.drawPaint.setStrokeWidth(0.2f);
                        this.androidCanvas.drawText(formattedText.substring(runStartIndex, charIndex), penTenths / 10.0f, ascent, this.drawPaint);
                        penTenths += (charIndex - runStartIndex) * glyphSlotWidthTenths * 2;
                    }
                    this.drawPaint.setStyle(Paint.Style.FILL_AND_STROKE);
                    this.drawPaint.setStrokeWidth(0.1f);
                    this.drawPaint.setTextScaleX(0.9f);
                    this.androidCanvas.drawText(formattedText.substring(charIndex, charIndex + 1), (penTenths / 10.0f) + (((glyphSlotWidthTenths / 10.0f) - (this.textWidthScratch[charIndex] * 0.9f)) / 2.0f), ascent, this.drawPaint);
                    this.drawPaint.setTextScaleX(1.0f);
                    penX = glyphSlotWidthTenths + penTenths;
                    runStartIndex = charIndex + 1;
                } else {
                    penX = penTenths;
                }
                penTenths = penX;
            }
            if (runStartIndex < formattedText.length()) {
                this.drawPaint.setStyle(Paint.Style.FILL_AND_STROKE);
                this.drawPaint.setStrokeWidth(0.2f);
                this.androidCanvas.drawText(formattedText.substring(runStartIndex, formattedText.length()), penTenths / 10.0f, ascent, this.drawPaint);
            }
        }
        this.drawPaint.setAntiAlias(false);
        if (savedFontTier != -1) {
            this.activeFontContext.setFontSizeTier(savedFontTier);
        }
    }

    private void setBitmapFilterEnabled(boolean enabled) {
        this.bitmapFilterEnabled = enabled;
        this.drawPaint.setFilterBitmap(this.bitmapFilterEnabled);
    }

    public static int rgbColorTransparent(int red, int green, int blue) {
        return Color.argb(0, red, green, blue);
    }

    private void blitBitmapWrapperScaled(IkarBitmap bitmapWrapper, float destX, float destY, float destW, float destH, int srcX, int srcY, int srcW, int srcH) {
        int scaledSrcX;
        int scaledSrcY;
        int scaledSrcW;
        int scaledSrcH;
        int wrapperLayoutScale = bitmapWrapper.getLayoutScalePercent();
        if (wrapperLayoutScale != 100) {
            scaledSrcX = (srcX * wrapperLayoutScale) / 100;
            scaledSrcY = (srcY * wrapperLayoutScale) / 100;
            scaledSrcW = (srcW * wrapperLayoutScale) / 100;
            scaledSrcH = (wrapperLayoutScale * srcH) / 100;
        } else {
            scaledSrcH = srcH;
            scaledSrcW = srcW;
            scaledSrcY = srcY;
            scaledSrcX = srcX;
        }
        if (IkarBootConfig.enableCanvasAlphaBlend && this.blendMode == 0 && this.blendAlphaA < 255 && !bitmapWrapper.chromaKeyEnabled) {
            try {
                if (bitmapWrapper.alphaBlendBitmap == null || bitmapWrapper.cachedAlphaLevel != this.blendAlphaA) {
                    if (bitmapWrapper.alphaBlendBitmap != null) {
                        bitmapWrapper.alphaBlendBitmap.recycle();
                    }
                    bitmapWrapper.alphaBlendBitmap = null;
                    Bitmap bitmap = (Bitmap) bitmapWrapper.getBitmapHandle();
                    bitmapWrapper.cachedAlphaLevel = this.blendAlphaA;
                    bitmapWrapper.alphaBlendBitmap = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_4444);
                    IkarBitmap.alphaBlendBitmapCache.add(bitmapWrapper);
                    Canvas canvas = new Canvas(bitmapWrapper.alphaBlendBitmap);
                    if (bitmapWrapper.cachedAlphaLevel != this.lightingFilterGray) {
                        this.lightingFilterGray = bitmapWrapper.cachedAlphaLevel;
                        this.lightingColorFilter = new LightingColorFilter(Color.rgb(this.lightingFilterGray, this.lightingFilterGray, this.lightingFilterGray), 0);
                    }
                    this.drawPaint.setColorFilter(this.lightingColorFilter);
                    canvas.drawBitmap(bitmap, 0.0f, 0.0f, this.drawPaint);
                    this.drawPaint.setColorFilter(null);
                }
                resetBlendMode();
                blitBitmapInternal(bitmapWrapper.alphaBlendBitmap, destX, destY, destW, destH, scaledSrcX, scaledSrcY, scaledSrcW, scaledSrcH);
                setBlendMode(0, bitmapWrapper.cachedAlphaLevel, 255);
                return;
            } catch (Throwable th) {
            }
        }
        blitBitmapInternal(bitmapWrapper.chromaKeyEnabled ? chromaKeyBitmapOrSource(bitmapWrapper) : (Bitmap) bitmapWrapper.getBitmapHandle(), destX, destY, destW, destH, scaledSrcX, scaledSrcY, scaledSrcW, scaledSrcH);
    }

    private static Bitmap chromaKeyBitmapOrSource(IkarBitmap bitmapWrapper) {
        Bitmap chromaBitmap = bitmapWrapper.createChromaKeyBitmap(bitmapWrapper.chromaKeyColor);
        if (chromaBitmap != null) {
            return chromaBitmap;
        }
        return (Bitmap) bitmapWrapper.getBitmapHandle();
    }

    private void blitBitmapWrapper(IkarBitmap bitmapWrapper, float destX, float destY, int srcX, int srcY, int srcW, int srcH) {
        blitBitmapWrapperScaled(bitmapWrapper, destX, destY, srcW, srcH, srcX, srcY, srcW, srcH);
    }

    public static int getPlatformDrawFlags() {
        return 0;
    }

    private void resetCanvasClipState() {
        if (this.androidCanvas == null) {
            this.canvasClipSaveDepth = 0;
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            while (this.canvasClipSaveDepth > 0) {
                this.androidCanvas.restore();
                this.canvasClipSaveDepth--;
            }
            applyCanvasTransform();
            return;
        }
        while (this.canvasClipSaveDepth > 0) {
            this.androidCanvas.restore();
            this.canvasClipSaveDepth--;
        }
    }

    private void applyDeviceClipRect(float clipX, float clipY, float clipW, float clipH) {
        int left = (int) (clipX + 0.01f);
        int top = (int) (clipY + 0.01f);
        int right = (int) (clipX + clipW + 0.01f);
        int bottom = (int) (clipY + clipH + 0.01f);
        this.androidCanvas.getMatrix(this.matrixScratch);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            this.androidCanvas.save();
            this.canvasClipSaveDepth++;
            this.androidCanvas.setMatrix(null);
            this.androidCanvas.clipRect(left, top, right, bottom);
        } else {
            this.androidCanvas.setMatrix(null);
            this.androidCanvas.clipRect(left, top, right, bottom, Region.Op.REPLACE);
        }
        this.androidCanvas.setMatrix(this.matrixScratch);
    }

    private void pushClipInternal(float clipX, float clipY, float clipW, float clipH) {
        if (this.clipStackDepth > 0) {
            float[] parentClip = this.clipStack[this.clipStackDepth - 1];
            float clipRight = clipX + clipW;
            if (clipRight > parentClip[0] + parentClip[2]) {
                clipRight = parentClip[0] + parentClip[2];
            }
            float clipBottom = clipY + clipH;
            if (clipBottom > parentClip[1] + parentClip[3]) {
                clipBottom = parentClip[1] + parentClip[3];
            }
            if (clipX < parentClip[0]) {
                clipX = parentClip[0];
            }
            if (clipY < parentClip[1]) {
                clipY = parentClip[1];
            }
            clipW = clipRight - clipX;
            clipH = clipBottom - clipY;
            if (clipW < 0.0f) {
                clipW = 0.0f;
            }
            if (clipH < 0.0f) {
                clipH = 0.0f;
            }
        }
        float[] clipRect = this.clipStack[this.clipStackDepth];
        clipRect[0] = clipX;
        clipRect[1] = clipY;
        clipRect[2] = clipW;
        clipRect[3] = clipH;
        this.clipStackDepth++;
        applyDeviceClipRect(clipX, clipY, clipW, clipH);
    }

    private IkarCanvas beginBlendDrawPass(float destX, float destY, float destW, float destH) {
        int blendLeft = (int) (destX + 0.01f);
        int blendTop = (int) (destY + 0.01f);
        int blendWidth = (int) (destW + 0.01f);
        int blendHeight = (int) (destH + 0.01f);
        if (this.blendMode == 0 && this.blendAlphaA >= 255) {
            return this;
        }
        if (this.blendMode == 0) {
            if (this.blendAlphaA != this.lightingFilterGray) {
                this.lightingFilterGray = this.blendAlphaA;
                this.lightingColorFilter = new LightingColorFilter(Color.rgb(this.lightingFilterGray, this.lightingFilterGray, this.lightingFilterGray), 0);
            }
            this.drawPaint.setColorFilter(this.lightingColorFilter);
            return this;
        }
        if (this.blendMode == 1 && this.blendAlphaA + this.blendAlphaB == 255) {
            this.drawPaint.setAlpha(this.blendAlphaA);
            return this;
        }
        if (this.backingBitmapWrapper == null) {
            return this;
        }
        int blendScratchSlot = this.backingBitmapWrapper.getLayoutScalePercent() != 100 ? 1 : 0;
        if (blendScratchBitmapWrappers[blendScratchSlot] == null || blendScratchBitmapWrappers[blendScratchSlot].getLayoutScalePercent() != this.backingBitmapWrapper.getLayoutScalePercent() || blendScratchBitmapWrappers[blendScratchSlot].getLogicWidth() < blendWidth || blendScratchBitmapWrappers[blendScratchSlot].getLogicHeight() < blendHeight) {
            if (blendScratchBitmapWrappers[blendScratchSlot] != null) {
                blendScratchCanvases[blendScratchSlot].androidCanvas = null;
                blendScratchBitmapWrappers[blendScratchSlot].dispose();
            }
            blendScratchBitmapWrappers[blendScratchSlot] = IkarBitmap.createBitmap(blendWidth, blendHeight, this.backingBitmapWrapper.getLayoutScalePercent() != 100, Bitmap.Config.ARGB_8888);
            blendScratchCanvases[blendScratchSlot] = blendScratchBitmapWrappers[blendScratchSlot].createCanvas();
            blendSrcPixelsScratch[blendScratchSlot] = new int[blendScratchBitmapWrappers[blendScratchSlot].getBitmapWidthPx() * blendScratchBitmapWrappers[blendScratchSlot].getBitmapHeightPx()];
            blendDstPixelsScratch[blendScratchSlot] = new int[blendSrcPixelsScratch[blendScratchSlot].length];
        }
        blendScratchCanvases[blendScratchSlot].resetDrawState();
        blendScratchBitmapWrappers[blendScratchSlot].clearToTransparentRgb(0, 0, 0);
        blendRectScratch[0] = blendLeft;
        blendRectScratch[1] = blendTop;
        blendRectScratch[2] = blendWidth;
        blendRectScratch[3] = blendHeight;
        blendScratchCanvases[blendScratchSlot].setTranslate(-blendLeft, -blendTop);
        blendScratchCanvases[blendScratchSlot].setDrawColor(this.drawPaint.getColor());
        return blendScratchCanvases[blendScratchSlot];
    }

    private void applyCanvasTransform() {
        this.androidCanvas.setMatrix(null);
        this.androidCanvas.translate(this.viewportRect.x, this.viewportRect.y);
        this.androidCanvas.scale(this.layoutScalePercent / 100.0f, this.layoutScalePercent / 100.0f);
        this.androidCanvas.translate(this.translateX, this.translateY);
    }

    private void finishBlendDrawPass() {
        if (this.blendMode != 0 || this.blendAlphaA < 255) {
            if (this.blendMode == 0) {
                this.drawPaint.setColorFilter(null);
                return;
            }
            if (this.blendMode == 1 && this.blendAlphaA + this.blendAlphaB == 255) {
                this.drawPaint.setAlpha(255);
                return;
            }
            if (this.backingBitmapWrapper != null) {
                int blendScratchSlot = this.backingBitmapWrapper.getLayoutScalePercent() != 100 ? 1 : 0;
                int wrapperLayoutScale = blendScratchBitmapWrappers[blendScratchSlot].getLayoutScalePercent();
                Bitmap scratchBitmap = (Bitmap) blendScratchBitmapWrappers[blendScratchSlot].getBitmapHandle();
                Bitmap destBitmap = (Bitmap) this.backingBitmapWrapper.getBitmapHandle();
                int clipLeft;
                int clipTop;
                int clipWidth;
                int clipHeight;
                if (this.clipStackDepth == 0) {
                    clipLeft = this.viewportRect.x;
                    clipTop = this.viewportRect.y;
                    clipWidth = this.viewportRect.width;
                    clipHeight = this.viewportRect.height;
                } else {
                    clipLeft = (int) this.clipStack[this.clipStackDepth - 1][0];
                    clipTop = (int) this.clipStack[this.clipStackDepth - 1][1];
                    clipWidth = (int) this.clipStack[this.clipStackDepth - 1][2];
                    clipHeight = (int) this.clipStack[this.clipStackDepth - 1][3];
                }
                int destLeft = ((blendRectScratch[0] + this.translateX) * wrapperLayoutScale) / 100;
                int destTop = ((blendRectScratch[1] + this.translateY) * wrapperLayoutScale) / 100;
                int destWidth = (blendRectScratch[2] * wrapperLayoutScale) / 100;
                int destHeight = (wrapperLayoutScale * blendRectScratch[3]) / 100;
                int srcOffsetX = 0;
                int srcOffsetY = 0;
                if (destLeft < clipLeft) {
                    srcOffsetX = clipLeft - destLeft;
                    destWidth -= clipLeft - destLeft;
                    destLeft = clipLeft;
                }
                if (destTop < clipTop) {
                    srcOffsetY = clipTop - destTop;
                    destHeight -= clipTop - destTop;
                    destTop = clipTop;
                }
                if (destLeft + destWidth > clipLeft + clipWidth) {
                    destWidth = (clipLeft + clipWidth) - destLeft;
                }
                if (destTop + destHeight > clipTop + clipHeight) {
                    destHeight = (clipHeight + clipTop) - destTop;
                }
                if (destWidth <= 0 || destHeight <= 0) {
                    return;
                }
                int[] srcPixels = blendSrcPixelsScratch[blendScratchSlot];
                int[] dstPixels = blendDstPixelsScratch[blendScratchSlot];
                scratchBitmap.getPixels(srcPixels, 0, destWidth, srcOffsetX, srcOffsetY, destWidth, destHeight);
                destBitmap.getPixels(dstPixels, 0, destWidth, destLeft, destTop, destWidth, destHeight);
                int pixelCount = destHeight * destWidth;
                if (this.blendMode == 1) {
                    for (int pixelIndex = 0; pixelIndex < pixelCount; pixelIndex++) {
                        int srcAlpha = (srcPixels[pixelIndex] >> 24) & 255;
                        if (srcAlpha != 0) {
                            int srcWeight = srcAlpha * this.blendAlphaA;
                            int dstWeight = ((dstPixels[pixelIndex] >> 24) & 255) * this.blendAlphaB;
                            int srcRgb = ((srcWeight * (srcPixels[pixelIndex] & 255)) / 65025) | (((((srcPixels[pixelIndex] >> 16) & 255) * srcWeight) / 65025) << 16) | (((((srcPixels[pixelIndex] >> 8) & 255) * srcWeight) / 65025) << 8);
                            int dstRgb = ((dstWeight * (dstPixels[pixelIndex] & 255)) / 65025) | (((((dstPixels[pixelIndex] >> 16) & 255) * dstWeight) / 65025) << 16) | (((((dstPixels[pixelIndex] >> 8) & 255) * dstWeight) / 65025) << 8);
                            int avgRgb = ((srcRgb & dstRgb) + (((srcRgb ^ dstRgb) >> 1) & 2139062143)) & (-2139062144);
                            int screenRgb = (avgRgb << 1) - (avgRgb >> 7);
                            dstPixels[pixelIndex] = ((srcRgb + dstRgb) - screenRgb) | (-16777216) | screenRgb;
                        }
                    }
                } else if (this.blendMode == 2) {
                    for (int pixelIndex = 0; pixelIndex < pixelCount; pixelIndex++) {
                        int srcAlpha = (srcPixels[pixelIndex] >> 24) & 255;
                        if (srcAlpha != 0) {
                            int srcWeight = srcAlpha * this.blendAlphaA;
                            int dstWeight = ((dstPixels[pixelIndex] >> 24) & 255) * this.blendAlphaB;
                            int red = ((((dstPixels[pixelIndex] >> 16) & 255) * dstWeight) / 65025) - ((((srcPixels[pixelIndex] >> 16) & 255) * srcWeight) / 65025);
                            int green = ((((dstPixels[pixelIndex] >> 8) & 255) * dstWeight) / 65025) - ((((srcPixels[pixelIndex] >> 8) & 255) * srcWeight) / 65025);
                            int blue = ((dstWeight * ((dstPixels[pixelIndex] >> 0) & 255)) / 65025) - ((srcWeight * ((srcPixels[pixelIndex] >> 0) & 255)) / 65025);
                            if (red < 0) {
                                red = 0;
                            }
                            if (red > 255) {
                                red = 255;
                            }
                            if (green < 0) {
                                green = 0;
                            }
                            if (green > 255) {
                                green = 255;
                            }
                            if (blue < 0) {
                                blue = 0;
                            }
                            if (blue > 255) {
                                blue = 255;
                            }
                            dstPixels[pixelIndex] = blue | (green << 8) | (red << 16) | (-16777216);
                        }
                    }
                } else if (this.blendMode == 3) {
                    for (int pixelIndex = 0; pixelIndex < pixelCount; pixelIndex++) {
                        int srcAlpha = (srcPixels[pixelIndex] >>> 24) & 255;
                        if (srcAlpha != 0) {
                            int srcWeight = (srcAlpha * this.blendAlphaA) / 255;
                            int invWeight = 255 - srcWeight;
                            int red = (((srcPixels[pixelIndex] >> 16) & 255) * srcWeight) + (((dstPixels[pixelIndex] >> 16) & 255) * invWeight);
                            int green = (((srcPixels[pixelIndex] >> 8) & 255) * srcWeight) + (((dstPixels[pixelIndex] >> 8) & 255) * invWeight);
                            int blue = ((srcPixels[pixelIndex] & 255) * srcWeight) + ((dstPixels[pixelIndex] & 255) * invWeight);
                            dstPixels[pixelIndex] = ((red / 255) << 16) | ((green / 255) << 8) | (blue / 255) | (-16777216);
                        }
                    }
                }
                destBitmap.setPixels(dstPixels, 0, destWidth, destLeft, destTop, destWidth, destHeight);
            }
        }
    }

    public final Object getCanvasHandle() {
        return this.androidCanvas;
    }

    public final void setClipFromViewportAndDraw(float clipX, float clipY, float clipW, float clipH) {
        resetCanvasClipState();
        this.clipStackDepth = 0;
        pushClipInternal(this.viewportRect.x, this.viewportRect.y, this.viewportRect.width, this.viewportRect.height);
        pushClipAt(clipX, clipY, clipW, clipH);
    }

    public final void setDrawColor(int colorArgb) {
        this.drawPaint.setColor(colorArgb);
    }

    public final void setTranslate(int translateX, int translateY) {
        this.translateX = translateX;
        this.translateY = translateY;
        applyCanvasTransform();
    }

    public final void setViewportRect(int viewportX, int viewportY, int viewportW, int viewportH) {
        resetViewport();
        this.viewportRect.set((this.layoutScalePercent * viewportX) / 100, (this.layoutScalePercent * viewportY) / 100, (this.layoutScalePercent * viewportW) / 100, (this.layoutScalePercent * viewportH) / 100);
        setTranslate(0, 0);
        resetClipToViewport();
    }

    protected final void bindCanvas(Canvas canvas, IkarBitmap bitmapWrapper) {
        this.androidCanvas = canvas;
        this.backingBitmapWrapper = bitmapWrapper;
        IApplication app = IApplication.getInstance();
        Display defaultDisplay = ((WindowManager) app.getSystemService("window")).getDefaultDisplay();
        int layoutScalePercent = app.getLayoutScalePercent();
        if (bitmapWrapper != null) {
            layoutScalePercent = bitmapWrapper.getLayoutScalePercent();
        }
        if (this.textWidthScratch == null) {
            this.textWidthScratch = new float[1024];
        }
        if (bitmapWrapper == null) {
            this.surfaceWidthPx = defaultDisplay.getWidth();
            this.surfaceHeightPx = defaultDisplay.getHeight();
        } else {
            this.surfaceWidthPx = bitmapWrapper.getBitmapWidthPx();
            this.surfaceHeightPx = bitmapWrapper.getBitmapHeightPx();
        }
        this.viewportRect.set(0, 0, this.surfaceWidthPx, this.surfaceHeightPx);
        if (this.activeFontContext == null) {
            this.activeFontContext = new IkarFontContext();
        }
        if (this.fontContextScratch == null) {
            this.fontContextScratch = new IkarFontContext();
        }
        this.activeFontContext.initDefaultFont();
        setFontContext(this.activeFontContext);
        if (this.drawPaint == null) {
            this.drawPaint = new Paint();
        }
        this.bitmapFilterEnabled = layoutScalePercent % 100 != 0;
        this.bitmapFilterEnabled = true;
        this.drawPaint.setFilterBitmap(this.bitmapFilterEnabled);
        this.drawPaint.setLinearText(true);
        if (bitmapWrapper != null) {
            setLayoutScalePercent(bitmapWrapper.getLayoutScalePercent());
        } else {
            setLayoutScalePercent(100);
        }
        if (this.clipStack == null) {
            this.clipStack = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 32, 4);
        }
        this.clipStackDepth = 0;
        this.canvasClipSaveDepth = 0;
        if (this.blendModeStack == null) {
            this.blendModeStack = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 32, 3);
        }
        this.blendModeStackDepth = 0;
        this.blendMode = 0;
        this.blendAlphaA = 255;
        this.blendAlphaB = 0;
        if (this.androidCanvas != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            this.canvasBaseSaveCount = this.androidCanvas.getSaveCount();
        } else {
            this.canvasBaseSaveCount = 1;
        }
    }

    public final void drawTextCenter(String str, float textX, float textY) {
        drawTextInternal((TextDrawLayout) null, str, textX, textY, 17);
    }

    public final void drawTextAligned(String str, float textX, float textY, int alignmentFlags) {
        drawTextInternal((TextDrawLayout) null, str, textX, textY, alignmentFlags);
    }

    public final void setFontContext(IkarFontContext fontContext) {
        this.activeFontContext.copyFrom(fontContext);
        this.activeFontContext.setLayoutScalePercent(this.layoutScalePercent);
    }

    public final void drawBitmapScaled(IkarBitmap bitmapWrapper, float destX, float destY, float destW, float destH, int srcX, int srcY, int srcW, int srcH) {
        if (bitmapWrapper == null) {
            return;
        }
        int matchedCellIndex;
        IkarBitmap sheetWrapper;
        releaseEmptyBitmapWrapper(bitmapWrapper);
        if (bitmapWrapper.framesPerCell == 0) {
            blitBitmapWrapperScaled(bitmapWrapper, destX, destY, destW, destH, srcX, srcY, srcW, srcH);
            bitmapWrapper.lastDrawTimestampMs = IkarBootConfig.canvasTickTimestampMs;
            return;
        }
        float scaleX = destW / srcW;
        float scaleY = destH / srcH;
        if (bitmapWrapper.atlasCellLookupTable == null) {
            int cellColumn = srcX / bitmapWrapper.cellWidth;
            int cellRow = srcY / bitmapWrapper.cellHeight;
            if (cellRow < 0 || bitmapWrapper.atlasRowCount <= cellRow || cellColumn < 0 || bitmapWrapper.atlasColumnCount <= cellColumn) {
                return;
            }
            if (destW != bitmapWrapper.cellWidth || destH != bitmapWrapper.cellHeight) {
                pushClipAt(destX, destY, destW, destH);
            }
            int cellOffsetX = srcX % bitmapWrapper.cellWidth;
            int cellOffsetY = srcY % bitmapWrapper.cellHeight;
            for (int frameIndex = 0; frameIndex < bitmapWrapper.framesPerCell; frameIndex++) {
                int[] frameRect = bitmapWrapper.getFrameRectAtCell(cellColumn, cellRow, frameIndex);
                if (frameRect != null) {
                    if (frameRect[0] != -1) {
                        sheetWrapper = bitmapWrapper.subBitmapSheets[frameRect[0]];
                        releaseEmptyBitmapWrapper(sheetWrapper);
                    } else {
                        sheetWrapper = bitmapWrapper;
                    }
                    float drawX = (frameRect[1] * scaleX) + destX;
                    if ((this.drawFlipFlags & 1) != 0) {
                        drawX = (destW - (((frameRect[1] - cellOffsetX) + frameRect[5]) * scaleX)) + destX + (cellOffsetX * scaleX);
                    }
                    float drawY = (this.drawFlipFlags & 2) != 0 ? (destH - (((frameRect[2] - cellOffsetY) + frameRect[6]) * scaleY)) + destY + (cellOffsetY * scaleY) : (frameRect[2] * scaleY) + destY;
                    float[] activeClip = this.clipStackDepth > 0 ? this.clipStack[this.clipStackDepth - 1] : null;
                    float layoutScale = this.layoutScalePercent / 100.0f;
                    if (activeClip != null) {
                        float frameLeft = (drawX - (cellOffsetX * scaleX)) * layoutScale;
                        float frameTop = (drawY - (cellOffsetY * scaleY)) * layoutScale;
                        float frameRight = frameLeft + (frameRect[5] * scaleX) * layoutScale;
                        float frameBottom = frameTop + (frameRect[6] * scaleY) * layoutScale;
                        if (activeClip[0] > frameRight || activeClip[1] > frameBottom || activeClip[0] + activeClip[2] < frameLeft || activeClip[1] + activeClip[3] < frameTop) {
                            continue;
                        }
                    }
                    blitBitmapWrapperScaled(sheetWrapper, drawX - (cellOffsetX * scaleX), drawY - (cellOffsetY * scaleY), frameRect[5] * scaleX, frameRect[6] * scaleY, frameRect[3], frameRect[4], frameRect[5], frameRect[6]);
                    sheetWrapper.lastDrawTimestampMs = IkarBootConfig.canvasTickTimestampMs;
                }
            }
            if (destW == bitmapWrapper.cellWidth && destH == bitmapWrapper.cellHeight) {
                return;
            }
            popClip();
            return;
        }
        int atlasCellCount = bitmapWrapper.atlasCellLookupTable.length / 4;
        int scanIndex = 0;
        while (true) {
            if (scanIndex >= atlasCellCount) {
                matchedCellIndex = -1;
                break;
            }
            int lookupOffset = scanIndex * 4;
            if (bitmapWrapper.atlasCellLookupTable[lookupOffset + 0] == -1) {
                int extendedOffset = bitmapWrapper.atlasCellLookupTable[lookupOffset + 1] * 4;
                if (bitmapWrapper.atlasExtendedCellTable[extendedOffset + 0] == srcX && bitmapWrapper.atlasExtendedCellTable[extendedOffset + 1] == srcY && bitmapWrapper.atlasExtendedCellTable[extendedOffset + 2] == srcW && bitmapWrapper.atlasExtendedCellTable[extendedOffset + 3] == srcH) {
                    matchedCellIndex = scanIndex;
                    break;
                }
                scanIndex++;
            } else {
                if ((bitmapWrapper.atlasCellLookupTable[lookupOffset + 0] & 255) == srcX && (bitmapWrapper.atlasCellLookupTable[lookupOffset + 1] & 255) == srcY && (bitmapWrapper.atlasCellLookupTable[lookupOffset + 2] & 255) == srcW && (bitmapWrapper.atlasCellLookupTable[lookupOffset + 3] & 255) == srcH) {
                    matchedCellIndex = scanIndex;
                    break;
                }
                scanIndex++;
            }
        }
        if (matchedCellIndex == -1) {
            return;
        }
        int[] cellRect = bitmapWrapper.getAtlasCellRect(matchedCellIndex);
        for (int frameIndex = 0; frameIndex < bitmapWrapper.framesPerCell; frameIndex++) {
            int frameTableIndex = (bitmapWrapper.framesPerCell * matchedCellIndex) + frameIndex;
            int[] frameRect = bitmapWrapper.getFrameRectByIndex(bitmapWrapper.frameIndexTableCompact != null ? bitmapWrapper.frameIndexTableCompact[frameTableIndex] : bitmapWrapper.frameIndexTable[frameTableIndex]);
            if (frameRect != null) {
                if (frameRect[0] != -1) {
                    sheetWrapper = bitmapWrapper.subBitmapSheets[frameRect[0]];
                    releaseEmptyBitmapWrapper(sheetWrapper);
                } else {
                    sheetWrapper = bitmapWrapper;
                }
                float drawX = (frameRect[1] * scaleX) + destX;
                if ((this.drawFlipFlags & 1) != 0) {
                    drawX = (cellRect[2] - (frameRect[1] + frameRect[5])) + destX;
                }
                float drawY = (frameRect[2] * scaleY) + destY;
                if ((this.drawFlipFlags & 2) != 0) {
                    drawY = (cellRect[3] - (frameRect[2] + frameRect[6])) + destY;
                }
                if (this.clipStackDepth == 0 || (this.clipStack[this.clipStackDepth - 1][0] <= (frameRect[5] * scaleX) + drawX && this.clipStack[this.clipStackDepth - 1][1] <= (frameRect[6] * scaleY) + drawY && this.clipStack[this.clipStackDepth - 1][0] + this.clipStack[this.clipStackDepth - 1][2] >= drawX && this.clipStack[this.clipStackDepth - 1][1] + this.clipStack[this.clipStackDepth - 1][3] >= drawY)) {
                    blitBitmapWrapperScaled(sheetWrapper, drawX, drawY, frameRect[5] * scaleX, frameRect[6] * scaleY, frameRect[3], frameRect[4], frameRect[5], frameRect[6]);
                }
                sheetWrapper.lastDrawTimestampMs = IkarBootConfig.canvasTickTimestampMs;
            }
        }
    }

    public final void drawBitmap(IkarBitmap bitmapWrapper, float destX, float destY, int srcX, int srcY, int srcW, int srcH) {
        if (bitmapWrapper == null) {
            return;
        }
        int matchedCellIndex;
        IkarBitmap sheetWrapper;
        releaseEmptyBitmapWrapper(bitmapWrapper);
        if (bitmapWrapper.framesPerCell == 0) {
            blitBitmapWrapper(bitmapWrapper, destX, destY, srcX, srcY, srcW, srcH);
            bitmapWrapper.lastDrawTimestampMs = IkarBootConfig.canvasTickTimestampMs;
            return;
        }
        if (bitmapWrapper.atlasCellLookupTable == null) {
            int cellColumn = srcX / bitmapWrapper.cellWidth;
            int cellRow = srcY / bitmapWrapper.cellHeight;
            if (cellRow < 0 || bitmapWrapper.atlasRowCount <= cellRow || cellColumn < 0 || bitmapWrapper.atlasColumnCount <= cellColumn) {
                return;
            }
            if (srcW != bitmapWrapper.cellWidth || srcH != bitmapWrapper.cellHeight) {
                pushClipAt(destX, destY, srcW, srcH);
            }
            int cellOffsetX = srcX % bitmapWrapper.cellWidth;
            int cellOffsetY = srcY % bitmapWrapper.cellHeight;
            for (int frameIndex = 0; frameIndex < bitmapWrapper.framesPerCell; frameIndex++) {
                int[] frameRect = bitmapWrapper.getFrameRectAtCell(cellColumn, cellRow, frameIndex);
                if (frameRect != null) {
                    if (frameRect[0] != -1) {
                        sheetWrapper = bitmapWrapper.subBitmapSheets[frameRect[0]];
                        releaseEmptyBitmapWrapper(sheetWrapper);
                    } else {
                        sheetWrapper = bitmapWrapper;
                    }
                    float drawX = frameRect[1] + destX;
                    if ((this.drawFlipFlags & 1) != 0) {
                        drawX = (srcW - ((frameRect[1] - cellOffsetX) + frameRect[5])) + destX + cellOffsetX;
                    }
                    blitBitmapWrapper(sheetWrapper, drawX - cellOffsetX, ((this.drawFlipFlags & 2) != 0 ? ((srcH - ((frameRect[2] - cellOffsetY) + frameRect[6])) + destY) + cellOffsetY : frameRect[2] + destY) - cellOffsetY, frameRect[3], frameRect[4], frameRect[5], frameRect[6]);
                    sheetWrapper.lastDrawTimestampMs = IkarBootConfig.canvasTickTimestampMs;
                }
            }
            if (srcW == bitmapWrapper.cellWidth && srcH == bitmapWrapper.cellHeight) {
                return;
            }
            popClip();
            return;
        }
        int atlasCellCount = bitmapWrapper.atlasCellLookupTable.length / 4;
        int scanIndex = 0;
        while (true) {
            if (scanIndex >= atlasCellCount) {
                matchedCellIndex = -1;
                break;
            }
            int lookupOffset = scanIndex * 4;
            if (bitmapWrapper.atlasCellLookupTable[lookupOffset + 0] == -1) {
                int extendedOffset = bitmapWrapper.atlasCellLookupTable[lookupOffset + 1] * 4;
                if (bitmapWrapper.atlasExtendedCellTable[extendedOffset + 0] == srcX && bitmapWrapper.atlasExtendedCellTable[extendedOffset + 1] == srcY && bitmapWrapper.atlasExtendedCellTable[extendedOffset + 2] == srcW && bitmapWrapper.atlasExtendedCellTable[extendedOffset + 3] == srcH) {
                    matchedCellIndex = scanIndex;
                    break;
                }
                scanIndex++;
            } else {
                if ((bitmapWrapper.atlasCellLookupTable[lookupOffset + 0] & 255) == srcX && (bitmapWrapper.atlasCellLookupTable[lookupOffset + 1] & 255) == srcY && (bitmapWrapper.atlasCellLookupTable[lookupOffset + 2] & 255) == srcW && (bitmapWrapper.atlasCellLookupTable[lookupOffset + 3] & 255) == srcH) {
                    matchedCellIndex = scanIndex;
                    break;
                }
                scanIndex++;
            }
        }
        if (matchedCellIndex == -1) {
            return;
        }
        int[] cellRect = bitmapWrapper.getAtlasCellRect(matchedCellIndex);
        for (int frameIndex = 0; frameIndex < bitmapWrapper.framesPerCell; frameIndex++) {
            int frameTableIndex = (bitmapWrapper.framesPerCell * matchedCellIndex) + frameIndex;
            int[] frameRect = bitmapWrapper.getFrameRectByIndex(bitmapWrapper.frameIndexTableCompact != null ? bitmapWrapper.frameIndexTableCompact[frameTableIndex] : bitmapWrapper.frameIndexTable[frameTableIndex]);
            if (frameRect != null) {
                if (frameRect[0] != -1) {
                    sheetWrapper = bitmapWrapper.subBitmapSheets[frameRect[0]];
                    releaseEmptyBitmapWrapper(sheetWrapper);
                } else {
                    sheetWrapper = bitmapWrapper;
                }
                float drawX = frameRect[1] + destX;
                if ((this.drawFlipFlags & 1) != 0) {
                    drawX = (cellRect[2] - (frameRect[1] + frameRect[5])) + destX;
                }
                float drawY = frameRect[2] + destY;
                if ((this.drawFlipFlags & 2) != 0) {
                    drawY = (cellRect[3] - (frameRect[2] + frameRect[6])) + destY;
                }
                blitBitmapWrapper(sheetWrapper, drawX, drawY, frameRect[3], frameRect[4], frameRect[5], frameRect[6]);
                sheetWrapper.lastDrawTimestampMs = IkarBootConfig.canvasTickTimestampMs;
            }
        }
    }

    public final void drawTextWithLayout(TextDrawLayout textLayout, String str, float textX, float textY) {
        drawTextInternal(textLayout, str, textX, textY, 17);
    }

    public final void popClip() {
        if (this.clipStackDepth > 1) {
            this.clipStackDepth--;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                this.androidCanvas.restore();
                if (this.canvasClipSaveDepth > 0) {
                    this.canvasClipSaveDepth--;
                }
                applyCanvasTransform();
            } else {
                float[] activeClip = this.clipStack[this.clipStackDepth - 1];
                applyDeviceClipRect(activeClip[0], activeClip[1], activeClip[2], activeClip[3]);
            }
        }
    }

    public final void pushClipAt(float clipX, float clipY, float clipW, float clipH) {
        float layoutScale = this.layoutScalePercent / 100.0f;
        pushClipInternal(this.viewportRect.x + ((this.translateX + clipX) * layoutScale), this.viewportRect.y + ((this.translateY + clipY) * layoutScale), clipW * layoutScale, layoutScale * clipH);
    }

    public final void setDrawFlipFlags(int drawFlipFlags) {
        this.drawFlipFlags = drawFlipFlags;
    }

    public final void resetClipToViewport() {
        resetCanvasClipState();
        this.clipStackDepth = 0;
        pushClipInternal(this.viewportRect.x, this.viewportRect.y, this.viewportRect.width, this.viewportRect.height);
    }

    public final void drawLine(float x1, float y1, float x2, float y2) {
        float bboxW;
        float bboxX;
        float bboxY;
        float deltaX = x2 - x1;
        float deltaY = y2 - y1;
        if (deltaX < 0.0f) {
            bboxW = x1 - x2;
            bboxX = x2;
        } else {
            bboxW = deltaX;
            bboxX = x1;
        }
        if (deltaY < 0.0f) {
            deltaY = y1 - y2;
            bboxY = y2;
        } else {
            bboxY = y1;
        }
        if (Math.abs(bboxW) < 1.0f || Math.abs(deltaY) < 1.0f) {
            fillRect(bboxX, bboxY, bboxW + 1.0f, deltaY + 1.0f);
        } else {
            beginBlendDrawPass(bboxX, bboxY, bboxW, deltaY).androidCanvas.drawLine(x1, y1, x2, y2, this.drawPaint);
            finishBlendDrawPass();
        }
    }

    public final void setLayoutScalePercent(int layoutScalePercent) {
        this.layoutScalePercent = layoutScalePercent;
        applyCanvasTransform();
    }

    public final void setDrawColorRgb(int red, int green, int blue) {
        setDrawColor(rgbColor(red, green, blue));
    }

    public final void releaseCanvas() {
        this.androidCanvas = null;
    }

    public final void drawRectOutline(float rectX, float rectY, float rectW, float rectH) {
        IkarCanvas blendPass = beginBlendDrawPass(rectX, rectY, 1.0f + rectW, 1.0f + rectH);
        float left = rectX - 0.005f;
        float right = rectX + rectW + 1.0f + 0.01f;
        float top = rectY - 0.005f;
        float bottom = rectY + rectH + 1.0f + 0.01f;
        this.drawPaint.setStyle(Paint.Style.FILL);
        blendPass.androidCanvas.drawRect(left, top, right, 1.0f + top, this.drawPaint);
        blendPass.androidCanvas.drawRect(left, bottom - 1.0f, right, bottom, this.drawPaint);
        blendPass.androidCanvas.drawRect(left, top, left + 1.0f, bottom, this.drawPaint);
        blendPass.androidCanvas.drawRect(right - 1.0f, top, right, bottom, this.drawPaint);
        finishBlendDrawPass();
    }

    public final void setBlendMode(int blendMode, int alphaA, int alphaB) {
        if (blendMode == 1 && alphaA + alphaB == 256) {
            alphaB--;
        }
        this.blendMode = blendMode;
        this.blendAlphaA = alphaA;
        this.blendAlphaB = alphaB;
    }

    public final void detachCanvas() {
        this.androidCanvas = null;
    }

    public final void drawRectOutlineInset(float rectX, float rectY, float rectW, float rectH) {
        drawRectOutline(rectX, rectY, rectW - 1.0f, rectH - 1.0f);
    }

    public final void pushBlendMode(int blendMode, int alphaA, int alphaB) {
        int[] savedBlend = this.blendModeStack[this.blendModeStackDepth];
        savedBlend[0] = this.blendMode;
        savedBlend[1] = this.blendAlphaA;
        savedBlend[2] = this.blendAlphaB;
        this.blendModeStackDepth++;
        this.blendMode = blendMode;
        this.blendAlphaA = alphaA;
        this.blendAlphaB = alphaB;
    }

    public final void fillRect(float rectX, float rectY, float rectW, float rectH) {
        IkarCanvas blendPass = beginBlendDrawPass(rectX, rectY, rectW, rectH);
        this.drawPaint.setStyle(Paint.Style.FILL);
        blendPass.androidCanvas.drawRect(rectX - 0.005f, rectY - 0.005f, rectX + rectW + 0.01f, rectY + rectH + 0.01f, this.drawPaint);
        finishBlendDrawPass();
    }

    public final int getDrawColor() {
        return this.drawPaint.getColor();
    }

    public final IkarFontContext copyFontContext() {
        this.fontContextScratch.copyFrom(this.activeFontContext);
        return this.fontContextScratch;
    }

    public final void resetDrawState() {
        resetViewport();
        setBlendMode(0, 255, 0);
        this.drawFlipFlags = 0;
        setDrawColor(rgbColor(0, 0, 0));
        resetClipToViewport();
        this.translateY = 0;
        this.translateX = 0;
        this.layoutScalePercent = 100;
        if (this.androidCanvas != null) {
            this.androidCanvas.setMatrix(null);
        }
        if (this.backingBitmapWrapper == null) {
            setLayoutScalePercent(100);
        } else {
            setLayoutScalePercent(this.backingBitmapWrapper.getLayoutScalePercent());
        }
    }

    public final int getTranslateX() {
        return this.translateX;
    }

    public final int getTranslateY() {
        return this.translateY;
    }

    public final void resetBlendMode() {
        setBlendMode(0, 255, 0);
    }

    public final int getBlendMode() {
        return this.blendMode;
    }

    public final int getBlendAlphaA() {
        return this.blendAlphaA;
    }

    public final void popBlendMode() {
        if (this.blendModeStackDepth <= 0) {
            return;
        }
        this.blendModeStackDepth--;
        int[] savedBlend = this.blendModeStack[this.blendModeStackDepth];
        setBlendMode(savedBlend[0], savedBlend[1], savedBlend[2]);
    }

    public final int getLayoutScalePercent() {
        return this.layoutScalePercent;
    }

    public final ViewportRect copyViewportRect() {
        this.viewportRectCopy.set(this.viewportRect);
        return this.viewportRectCopy;
    }

    public final void resetViewport() {
        this.viewportRect.set(0, 0, this.surfaceWidthPx, this.surfaceHeightPx);
        setTranslate(0, 0);
        resetClipToViewport();
    }

    public static final class ViewportRect {
        public int x;
        public int y;
        public int width;
        public int height;

        public ViewportRect() {
        }

        public ViewportRect(int x, int y, int width, int height) {
            set(x, y, width, height);
        }

        public void set(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        public void set(ViewportRect other) {
            set(other.x, other.y, other.width, other.height);
        }
    }
}
