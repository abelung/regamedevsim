package kui;

import android.graphics.Paint;
import android.graphics.Typeface;
import ikar.android.util.UiStringTable;

/**
 * Font / glyph metrics context — typeface selection, text width, layout scale.
 * Bound to {@link IkarCanvas#setFontContext} for drawText* calls.
 */
public final class IkarFontContext {

    private static Typeface cachedDefaultTypeface;

    private int fontSizeTierIndex;

    private int typefaceStyleIndex;

    private int typefaceFamilyIndex;

    private int textSizePx;

    private Paint textPaint;

    private float layoutScaleFactor;

    private static final int[] fontSizePxByTier = {12, 24, 30};

    private static final int[] halfWidthCharPxByTier = {6, 12, 15};

    private static final int[] typefaceStyleFlags = {0, 1, 2};

    private static final Typeface[] typefaceFamilies = {Typeface.MONOSPACE, Typeface.MONOSPACE, Typeface.SANS_SERIF};

    private static float[] charWidthScratch = new float[1024];

    private static int monospaceHalfWidthDetectState = -1;

    public IkarFontContext() {
        this.layoutScaleFactor = 1.0f;
        initDefaultFont();
    }

    public IkarFontContext(IkarFontContext other) {
        this.layoutScaleFactor = 1.0f;
        this.textPaint = new Paint();
        this.textPaint.setLinearText(true);
        setFontSizeTier(other.fontSizeTierIndex);
        int styleIndex = other.typefaceStyleIndex;
        int familyIndex = other.typefaceFamilyIndex;
        this.typefaceStyleIndex = styleIndex;
        this.typefaceFamilyIndex = familyIndex;
        this.textPaint.setTypeface(Typeface.create(typefaceFamilies[this.typefaceFamilyIndex], typefaceStyleFlags[this.typefaceStyleIndex]));
    }

    private float measureTextWidthFloatInternal(String text) {
        float accumulatedWidth = 0.0f;
        if (text == null || this.textPaint == null) {
            return 0.0f;
        }
        UiStringTable.isJapaneseLocale();
        if (this.typefaceFamilyIndex != 2) {
            int quantizeUnit = (int) (((this.textSizePx / 2.0f) * 10.0f) + 0.01f);
            for (int charIndex = 0; charIndex < this.textPaint.getTextWidths(UiStringTable.formatUiString(text), charWidthScratch); charIndex++) {
                accumulatedWidth += ((int) (((charWidthScratch[charIndex] * 10.0f) + 5.0f) / quantizeUnit)) * quantizeUnit;
            }
            return ((int) (accumulatedWidth + 9.0f)) / 10;
        }
        String formattedText = UiStringTable.formatUiString(text);
        float savedTextSize = this.textPaint.getTextSize();
        this.textPaint.setTextSize((((int) ((this.layoutScaleFactor * savedTextSize) + 0.5f)) / this.layoutScaleFactor) + 0.01f);
        this.textPaint.setAntiAlias(true);
        float measureText = this.textPaint.measureText(formattedText);
        this.textPaint.setAntiAlias(false);
        this.textPaint.setTextSize(savedTextSize);
        return measureText;
    }

    public final int measureTextWidthPx(String text) {
        if (text == null || this.textPaint == null) {
            return 0;
        }
        return (int) (measureTextWidthFloatInternal(text) + 0.01f);
    }

    protected final void initDefaultFont() {
        if (this.textPaint == null) {
            this.textPaint = new Paint();
        }
        this.textPaint.setLinearText(true);
        setFontSizeTier(0);
        if (UiStringTable.isJapaneseLocale()) {
            this.typefaceStyleIndex = 0;
            if (monospaceHalfWidthDetectState == 0) {
                this.typefaceFamilyIndex = 2;
            } else {
                this.typefaceFamilyIndex = 0;
            }
        } else {
            this.typefaceStyleIndex = 1;
            this.typefaceFamilyIndex = 2;
        }
        if (cachedDefaultTypeface == null) {
            cachedDefaultTypeface = Typeface.create(typefaceFamilies[this.typefaceFamilyIndex], typefaceStyleFlags[this.typefaceStyleIndex]);
        }
        this.textPaint.setTypeface(cachedDefaultTypeface);
        if (this.typefaceFamilyIndex == 0 && monospaceHalfWidthDetectState == -1) {
            if (measureTextWidthPx("ぃ") == 12 && measureTextWidthPx("ト") == 12 && measureTextWidthPx(".") == 6 && measureTextWidthPx("ｲ") == 6) {
                monospaceHalfWidthDetectState = 1;
            } else {
                monospaceHalfWidthDetectState = 0;
            }
            if (monospaceHalfWidthDetectState == 0) {
                this.typefaceFamilyIndex = 2;
                cachedDefaultTypeface = Typeface.create(typefaceFamilies[this.typefaceFamilyIndex], typefaceStyleFlags[this.typefaceStyleIndex]);
                this.textPaint.setTypeface(cachedDefaultTypeface);
            }
        }
    }

    public final void setLayoutScalePercent(float layoutScalePercent) {
        this.layoutScaleFactor = layoutScalePercent / 100.0f;
        this.textPaint.setTextSize((((int) ((this.textSizePx * this.layoutScaleFactor) + 0.5f)) / this.layoutScaleFactor));
    }

    public final void setFontSizeTier(int fontSizeTier) {
        this.textSizePx = fontSizeTier;
        this.fontSizeTierIndex = fontSizeTier;
        if (this.fontSizeTierIndex < fontSizePxByTier.length) {
            this.textSizePx = fontSizePxByTier[fontSizeTier];
        }
        this.textPaint.setTextSize(this.textSizePx);
        if (monospaceHalfWidthDetectState == 1) {
            if (this.textSizePx < 12) {
                setTypefaceFamilyIndex(2);
            } else {
                setTypefaceFamilyIndex(0);
            }
        }
    }

    public final void copyFrom(IkarFontContext other) {
        this.fontSizeTierIndex = other.fontSizeTierIndex;
        this.typefaceStyleIndex = other.typefaceStyleIndex;
        this.typefaceFamilyIndex = other.typefaceFamilyIndex;
        this.textSizePx = other.textSizePx;
        this.layoutScaleFactor = other.layoutScaleFactor;
        this.textPaint.set(other.textPaint);
    }

    public final void drawTextCenterOnCanvas(IkarCanvas canvas, String text, float centerX, float centerY) {
        IkarFontContext savedFontContext = canvas.copyFontContext();
        canvas.setFontContext(this);
        canvas.drawTextCenter(text, centerX, centerY);
        canvas.setFontContext(savedFontContext);
    }

    public final float measureTextWidthFloat(String text) {
        return measureTextWidthFloatInternal(text);
    }

    public final Object getTextPaint() {
        return this.textPaint;
    }

    public final void setTypefaceStyle(int styleIndex) {
        if (this.typefaceStyleIndex != styleIndex) {
            this.textPaint.setTypeface(Typeface.create(typefaceFamilies[this.typefaceFamilyIndex], typefaceStyleFlags[styleIndex]));
        }
        this.typefaceStyleIndex = styleIndex;
    }

    public final int getFontSizeTierIndex() {
        return this.fontSizeTierIndex;
    }

    public final void setTypefaceFamilyIndex(int familyIndex) {
        if (this.typefaceFamilyIndex != familyIndex) {
            this.textPaint.setTypeface(Typeface.create(typefaceFamilies[familyIndex], typefaceStyleFlags[this.typefaceStyleIndex]));
        }
        this.typefaceFamilyIndex = familyIndex;
    }

    public final int getTypefaceStyleIndex() {
        return this.typefaceStyleIndex;
    }

    public final int getTypefaceFamilyIndex() {
        return this.typefaceFamilyIndex;
    }

    public final int getTextSizePx() {
        return this.textSizePx;
    }

    public final float getHalfLineHeightPx() {
        return this.textSizePx / 2.0f;
    }

    public final void releaseTextPaint() {
        this.textPaint = null;
    }
}
