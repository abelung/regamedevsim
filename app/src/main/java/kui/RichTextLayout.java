package kui;

import ikar.android.util.ObjectList;
import ikar.android.util.UiStringTable;
import ikar.android.util.IkarStringUtil;

/**
 * Rich-text layout — parses {@code <co=>}/{@code <si=>} markup, word-wrap, typewriter draw.
 * Static pool {@link #drawCachedStyledText} used from message dialog (screen 14).
 */
public final class RichTextLayout {

    private static final String[] richTextMarkupTags = {"<co=>", "</co>", "<si=>", "</si>", "<st=>", "</st>", "<bl=>", "</bl>", "<po=>"};

    private static RichTextLayout[] layoutCachePool = new RichTextLayout[8];

    private static int layoutCacheWriteIndex = 0;

    private TextRun[] textRuns;

    private IkarFontContext baseFontContext;

    private int defaultTextColor;

    private String sourceText;

    private int sourceTextHash;

    private int totalCharCount;

    private float wrapWidthPx;

    private float maxHeightPx;

    private int typewriterProgressMillis;

    private int typewriterMillisPerChar;

    private int lineSpacingPx;

    private int alignmentFlags;

    private float maxLineWidthPx;

    private boolean breakAtJapanesePunctuation;

    private boolean autoShrinkToFit;

    private float layoutScalePercent;

    private int debugMinFontSizePx;

    private class TextRun {

        public IkarFontContext fontContext;

        public int textColor;

        public int typewriterDelayChars;

        public int typewriterShownChars;

        public float cumulativeWidthPx;

        public float posX = 0.0f;

        public float posY = 0.0f;

        public String text = "";

        public TextRun(IkarFontContext fontContext, int textColor, int typewriterDelayChars) {
            this.fontContext = new IkarFontContext(fontContext);
            this.textColor = textColor;
            this.typewriterDelayChars = typewriterDelayChars;
        }
    }

    public RichTextLayout() {
        this(!UiStringTable.isJapaneseLocale());
    }

    private RichTextLayout(boolean autoShrinkToFit) {
        this.textRuns = new TextRun[0];
        this.baseFontContext = new IkarFontContext();
        this.defaultTextColor = IkarCanvas.rgbColor(0, 0, 0);
        this.sourceText = "";
        this.sourceTextHash = this.sourceText.hashCode();
        this.typewriterProgressMillis = 0;
        this.wrapWidthPx = -1.0f;
        this.maxHeightPx = -1.0f;
        this.typewriterMillisPerChar = 1000;
        this.lineSpacingPx = 0;
        this.maxLineWidthPx = 0.0f;
        this.alignmentFlags = 17;
        this.breakAtJapanesePunctuation = false;
        this.layoutScalePercent = IApplication.getInstance().getLayoutScalePercent();
        this.autoShrinkToFit = autoShrinkToFit;
    }

    private void buildTextRuns() {
        boolean canStartNewRun;
        int pendingLineRunStartIndex = 0;
        float pendingLineWidth = 0.0f;
        float pendingLineY = 0.0f;
        float pendingLineStartX = 0.0f;
        int pendingLineFontSizePx = 0;
        boolean nextNeedNewTextRun;
        TextRun textRun;
        int pendingVerticalAlign = 0;
        int pendingHorizontalAlign = 0;
        int pendingTextColor = 0;
        int pendingTypewriterDelayChars = 0;
        TextRun textRun2 = null;
        int tagCloseIndex;
        boolean pendingNeedNewTextRun = false;
        boolean pendingAtWordStart = false;
        int wordEndIndex;
        float charAdvancePx;
        int markupCloseIndex;
        int markupTagIndex;
        String tagAttributeValue;
        int tagNumericArg;
        int tagColorRgb;
        float markupPendingLineY;
        int parsedHexColor;
        if (this.sourceText.length() == 0) {
            this.textRuns = new TextRun[0];
            return;
        }
        int typewriterDelayChars = 0;
        int currentTextColor = this.defaultTextColor;
        int horizontalAlign = this.alignmentFlags & 7;
        int verticalAlign = this.alignmentFlags & 112;
        IkarFontContext activeFontContext = new IkarFontContext(this.baseFontContext);
        activeFontContext.setLayoutScalePercent(this.layoutScalePercent);
        int lineFontSizePx = this.baseFontContext.getTextSizePx();
        float lineStartX = 0.0f;
        float lineY = 0.0f;
        float lineWidth = 0.0f;
        int lineRunStartIndex = 0;
        this.maxLineWidthPx = 0.0f;
        String formattedText = IkarStringUtil.replaceAllLiteral(UiStringTable.formatUiString(this.sourceText), "<br>", "\n");
        boolean needNewTextRun = true;
        boolean atWordStart = true;
        TextRun currentRun = null;
        ObjectList textRunList = new ObjectList();
        int textIndex = 0;
        while (textIndex < formattedText.length()) {
            char charAt = formattedText.charAt(textIndex);
            if (charAt == '<' && (tagCloseIndex = formattedText.indexOf(62, textIndex)) != -1) {
                if (tagCloseIndex - textIndex <= 32) {
                    String substring = formattedText.substring(textIndex, tagCloseIndex + 1);
                    markupTagIndex = -1;
                    for (int tagTableIndex = 0; tagTableIndex < richTextMarkupTags.length; tagTableIndex++) {
                        if (richTextMarkupTags[tagTableIndex].compareTo(substring) == 0 || !(richTextMarkupTags[tagTableIndex].indexOf(61) == -1 || substring.indexOf(61) == -1 || !substring.startsWith(richTextMarkupTags[tagTableIndex].substring(0, richTextMarkupTags[tagTableIndex].indexOf(61) + 1)))) {
                            markupTagIndex = tagTableIndex;
                            break;
                        }
                    }
                    if (markupTagIndex != -1) {
                        int tagDecimalArg = 0;
                        if (substring.indexOf(61) != -1) {
                            tagAttributeValue = substring.substring(substring.indexOf(61) + 1, substring.length() - 1);
                            try {
                                tagDecimalArg = Integer.parseInt(tagAttributeValue);
                            } catch (Exception e) {
                            }
                            try {
                                parsedHexColor = Integer.parseInt(tagAttributeValue, 16);
                            } catch (Exception e2) {
                                parsedHexColor = 0;
                            }
                            if (markupTagIndex == 0 && parsedHexColor == 0 && tagAttributeValue.indexOf(44) != -1) {
                                String[] colorComponents = IkarStringUtil.splitString(tagAttributeValue, ",", true);
                                if (colorComponents.length > 0) {
                                    parsedHexColor |= Integer.parseInt(colorComponents[0]) << 16;
                                }
                                if (1 < colorComponents.length) {
                                    parsedHexColor |= Integer.parseInt(colorComponents[1]) << 8;
                                }
                                if (2 < colorComponents.length) {
                                    int savedDecimalArg = tagDecimalArg;
                                    tagColorRgb = parsedHexColor | (Integer.parseInt(colorComponents[2]) << 0);
                                    tagNumericArg = savedDecimalArg;
                                }
                            }
                            int parsedDecimalArg = tagDecimalArg;
                            tagColorRgb = parsedHexColor;
                            tagNumericArg = parsedDecimalArg;
                        } else {
                            tagAttributeValue = "";
                            tagNumericArg = 0;
                            tagColorRgb = 0;
                        }
                        if (markupTagIndex == 0) {
                            markupPendingLineY = lineY;
                            pendingLineStartX = lineStartX;
                            pendingLineFontSizePx = lineFontSizePx;
                            pendingVerticalAlign = verticalAlign;
                            pendingHorizontalAlign = horizontalAlign;
                            pendingTextColor = IkarCanvas.rgbColor((tagColorRgb >> 16) & 255, (tagColorRgb >> 8) & 255, (tagColorRgb >> 0) & 255);
                            pendingTypewriterDelayChars = typewriterDelayChars;
                        } else if (markupTagIndex == 1) {
                            markupPendingLineY = lineY;
                            pendingLineStartX = lineStartX;
                            pendingLineFontSizePx = lineFontSizePx;
                            pendingVerticalAlign = verticalAlign;
                            pendingHorizontalAlign = horizontalAlign;
                            pendingTextColor = this.defaultTextColor;
                            pendingTypewriterDelayChars = typewriterDelayChars;
                        } else if (markupTagIndex == 2) {
                            activeFontContext.setFontSizeTier(tagNumericArg);
                            if (lineFontSizePx < activeFontContext.getTextSizePx()) {
                                markupPendingLineY = lineY;
                                pendingLineStartX = lineStartX;
                                pendingLineFontSizePx = activeFontContext.getTextSizePx();
                                pendingVerticalAlign = verticalAlign;
                                pendingHorizontalAlign = horizontalAlign;
                                pendingTextColor = currentTextColor;
                                pendingTypewriterDelayChars = typewriterDelayChars;
                            }
                            markupPendingLineY = lineY;
                            pendingLineStartX = lineStartX;
                            pendingLineFontSizePx = lineFontSizePx;
                            pendingVerticalAlign = verticalAlign;
                            pendingHorizontalAlign = horizontalAlign;
                            pendingTextColor = currentTextColor;
                            pendingTypewriterDelayChars = typewriterDelayChars;
                        } else if (markupTagIndex == 3) {
                            activeFontContext.setFontSizeTier(this.baseFontContext.getFontSizeTierIndex());
                            if (lineFontSizePx < activeFontContext.getTextSizePx()) {
                                markupPendingLineY = lineY;
                                pendingLineStartX = lineStartX;
                                pendingLineFontSizePx = activeFontContext.getTextSizePx();
                                pendingVerticalAlign = verticalAlign;
                                pendingHorizontalAlign = horizontalAlign;
                                pendingTextColor = currentTextColor;
                                pendingTypewriterDelayChars = typewriterDelayChars;
                            }
                            markupPendingLineY = lineY;
                            pendingLineStartX = lineStartX;
                            pendingLineFontSizePx = lineFontSizePx;
                            pendingVerticalAlign = verticalAlign;
                            pendingHorizontalAlign = horizontalAlign;
                            pendingTextColor = currentTextColor;
                            pendingTypewriterDelayChars = typewriterDelayChars;
                        } else if (markupTagIndex == 4) {
                            activeFontContext.setTypefaceStyle(tagNumericArg);
                            markupPendingLineY = lineY;
                            pendingLineStartX = lineStartX;
                            pendingLineFontSizePx = lineFontSizePx;
                            pendingVerticalAlign = verticalAlign;
                            pendingHorizontalAlign = horizontalAlign;
                            pendingTextColor = currentTextColor;
                            pendingTypewriterDelayChars = typewriterDelayChars;
                        } else if (markupTagIndex == 5) {
                            activeFontContext.setTypefaceStyle(this.baseFontContext.getTypefaceStyleIndex());
                            markupPendingLineY = lineY;
                            pendingLineStartX = lineStartX;
                            pendingLineFontSizePx = lineFontSizePx;
                            pendingVerticalAlign = verticalAlign;
                            pendingHorizontalAlign = horizontalAlign;
                            pendingTextColor = currentTextColor;
                            pendingTypewriterDelayChars = typewriterDelayChars;
                        } else if (markupTagIndex == 6) {
                            markupPendingLineY = lineY;
                            pendingLineStartX = lineStartX;
                            pendingLineFontSizePx = lineFontSizePx;
                            pendingVerticalAlign = verticalAlign;
                            pendingHorizontalAlign = horizontalAlign;
                            pendingTextColor = currentTextColor;
                            pendingTypewriterDelayChars = tagNumericArg;
                        } else if (markupTagIndex == 7) {
                            markupPendingLineY = lineY;
                            pendingLineStartX = lineStartX;
                            pendingLineFontSizePx = lineFontSizePx;
                            pendingVerticalAlign = verticalAlign;
                            pendingHorizontalAlign = horizontalAlign;
                            pendingTextColor = currentTextColor;
                            pendingTypewriterDelayChars = 0;
                        } else {
                            if (markupTagIndex == 8) {
                                if (tagAttributeValue.indexOf(108) != -1) {
                                    horizontalAlign = 1;
                                }
                                if (tagAttributeValue.indexOf(99) != -1) {
                                    horizontalAlign = 2;
                                }
                                if (tagAttributeValue.indexOf(114) != -1) {
                                    horizontalAlign = 4;
                                }
                                if (tagAttributeValue.indexOf(116) != -1) {
                                    verticalAlign = 16;
                                }
                                if (tagAttributeValue.indexOf(109) != -1) {
                                    verticalAlign = 32;
                                }
                                if (tagAttributeValue.indexOf(98) != -1) {
                                    verticalAlign = 64;
                                }
                                markupPendingLineY = 0.0f;
                                pendingLineStartX = 0.0f;
                                pendingLineFontSizePx = lineFontSizePx;
                                pendingVerticalAlign = verticalAlign;
                                pendingHorizontalAlign = horizontalAlign;
                                pendingTextColor = currentTextColor;
                                pendingTypewriterDelayChars = typewriterDelayChars;
                            }
                            markupPendingLineY = lineY;
                            pendingLineStartX = lineStartX;
                            pendingLineFontSizePx = lineFontSizePx;
                            pendingVerticalAlign = verticalAlign;
                            pendingHorizontalAlign = horizontalAlign;
                            pendingTextColor = currentTextColor;
                            pendingTypewriterDelayChars = typewriterDelayChars;
                        }
                        TextRun textRun4 = currentRun;
                        pendingAtWordStart = atWordStart;
                        pendingNeedNewTextRun = true;
                        textRun2 = textRun4;
                        int savedLineRunStartIndex = lineRunStartIndex;
                        pendingLineWidth = lineWidth;
                        pendingLineY = markupPendingLineY;
                        pendingLineRunStartIndex = savedLineRunStartIndex;
                    }
                } else {
                    tagCloseIndex = textIndex;
                    textRun2 = currentRun;
                    pendingAtWordStart = atWordStart;
                    pendingNeedNewTextRun = needNewTextRun;
                    pendingLineRunStartIndex = lineRunStartIndex;
                    pendingLineWidth = lineWidth;
                    pendingLineY = lineY;
                    pendingLineStartX = lineStartX;
                    pendingLineFontSizePx = lineFontSizePx;
                    pendingVerticalAlign = verticalAlign;
                    pendingHorizontalAlign = horizontalAlign;
                    pendingTextColor = currentTextColor;
                    pendingTypewriterDelayChars = typewriterDelayChars;
                }
                typewriterDelayChars = pendingTypewriterDelayChars;
                currentTextColor = pendingTextColor;
                horizontalAlign = pendingHorizontalAlign;
                verticalAlign = pendingVerticalAlign;
                lineFontSizePx = pendingLineFontSizePx;
                lineStartX = pendingLineStartX;
                lineY = pendingLineY;
                lineWidth = pendingLineWidth;
                lineRunStartIndex = pendingLineRunStartIndex;
                needNewTextRun = pendingNeedNewTextRun;
                atWordStart = pendingAtWordStart;
                currentRun = textRun2;
                textIndex = tagCloseIndex + 1;
            }
            float charWidthPx = 0.0f;
            if (charAt != '\n' && charAt != '\r') {
                charWidthPx = currentRun != null ? activeFontContext.measureTextWidthFloat(currentRun.text + charAt) - currentRun.cumulativeWidthPx : activeFontContext.measureTextWidthFloat(String.valueOf(charAt));
            }
            boolean needsLineBreak = charAt == '\n';
            if (!needsLineBreak && this.wrapWidthPx != -1.0f && lineWidth + charWidthPx > this.wrapWidthPx - 0.0f) {
                if (this.breakAtJapanesePunctuation && (charAt == 12290 || charAt == 12289)) {
                    charWidthPx = 0.0f;
                } else {
                    needsLineBreak = true;
                }
            }
            if (!UiStringTable.isJapaneseLocale() && atWordStart && charAt != ' ') {
                int length = formattedText.length();
                for (int wordScanStart = textIndex; wordScanStart < formattedText.length(); wordScanStart++) {
                    if (formattedText.charAt(wordScanStart) == ' ' || formattedText.charAt(wordScanStart) == '\n' || formattedText.startsWith("<br>", wordScanStart)) {
                        wordEndIndex = wordScanStart;
                        break;
                    }
                }
                wordEndIndex = length;
                if (wordEndIndex - textIndex > 0) {
                    float wordWidthPx = 0.0f;
                    int wordScanIndex = textIndex;
                    while (wordScanIndex < wordEndIndex) {
                        char charAt2 = formattedText.charAt(wordScanIndex);
                        if (charAt2 != '<' || (!(formattedText.startsWith("<co=", wordScanIndex) || formattedText.startsWith("<si=", wordScanIndex) || formattedText.startsWith("<st=", wordScanIndex) || formattedText.startsWith("<po=", wordScanIndex) || formattedText.startsWith("<bl=", wordScanIndex) || formattedText.startsWith("</", wordScanIndex) || formattedText.startsWith("<br>", wordScanIndex)) || (markupCloseIndex = formattedText.indexOf(62, wordScanIndex + 1)) == -1)) {
                            int savedWordScanIndex = wordScanIndex;
                            charAdvancePx = activeFontContext.measureTextWidthFloat(String.valueOf(charAt2)) + wordWidthPx;
                            markupCloseIndex = savedWordScanIndex;
                        } else {
                            charAdvancePx = wordWidthPx;
                        }
                        wordWidthPx = charAdvancePx;
                        wordScanIndex = markupCloseIndex + 1;
                    }
                    if (this.wrapWidthPx != -1.0f && lineWidth + wordWidthPx > this.wrapWidthPx - 0.0f) {
                        needsLineBreak = true;
                    }
                }
                atWordStart = false;
            }
            if (!UiStringTable.isJapaneseLocale() && charAt == ' ') {
                atWordStart = true;
                if (needsLineBreak) {
                    charWidthPx = 0.0f;
                }
            }
            if (needsLineBreak) {
                float lineAlignStartX = horizontalAlign == 2 ? this.wrapWidthPx == -1.0f ? 0.0f - (lineWidth / 2.0f) : (0.0f + ((this.wrapWidthPx - 0.0f) / 2.0f)) - (lineWidth / 2.0f) : lineStartX;
                if (horizontalAlign == 4) {
                    lineAlignStartX = this.wrapWidthPx == -1.0f ? lineAlignStartX - lineWidth : this.wrapWidthPx - lineWidth;
                }
                while (true) {
                    float runPosX = lineAlignStartX;
                    if (lineRunStartIndex >= textRunList.size) {
                        break;
                    }
                    TextRun textRun5 = (TextRun) textRunList.items[lineRunStartIndex];
                    textRun5.posX = runPosX;
                    textRun5.posY = ((lineFontSizePx - textRun5.fontContext.getTextSizePx()) / 2) + lineY;
                    lineAlignStartX = textRun5.cumulativeWidthPx + runPosX;
                    lineRunStartIndex++;
                }
                canStartNewRun = true;
                pendingLineRunStartIndex = textRunList.size;
                pendingLineWidth = 0.0f;
                pendingLineY = lineY + this.lineSpacingPx + lineFontSizePx;
                pendingLineStartX = 0.0f;
                pendingLineFontSizePx = activeFontContext.getTextSizePx();
            } else {
                canStartNewRun = needNewTextRun;
                pendingLineRunStartIndex = lineRunStartIndex;
                pendingLineWidth = lineWidth;
                pendingLineY = lineY;
                pendingLineStartX = lineStartX;
                pendingLineFontSizePx = lineFontSizePx;
            }
            if (charWidthPx <= 0.0f || !canStartNewRun) {
                TextRun textRun6 = currentRun;
                nextNeedNewTextRun = canStartNewRun;
                textRun = textRun6;
            } else {
                TextRun textRun7 = new TextRun(activeFontContext, currentTextColor, typewriterDelayChars);
                textRunList.add(textRun7);
                nextNeedNewTextRun = false;
                textRun = textRun7;
            }
            if (charWidthPx > 0.0f) {
                charAdvancePx = activeFontContext.measureTextWidthFloat(textRun.text + charAt) - textRun.cumulativeWidthPx;
                textRun.text += charAt;
                textRun.cumulativeWidthPx += charAdvancePx;
                pendingLineWidth += charAdvancePx;
                if (this.maxLineWidthPx < pendingLineWidth) {
                    this.maxLineWidthPx = pendingLineWidth;
                }
            }
            pendingVerticalAlign = verticalAlign;
            pendingHorizontalAlign = horizontalAlign;
            pendingTextColor = currentTextColor;
            pendingTypewriterDelayChars = typewriterDelayChars;
            int savedTextIndex = textIndex;
            textRun2 = textRun;
            tagCloseIndex = savedTextIndex;
            boolean savedAtWordStart = atWordStart;
            pendingNeedNewTextRun = nextNeedNewTextRun;
            pendingAtWordStart = savedAtWordStart;
            typewriterDelayChars = pendingTypewriterDelayChars;
            currentTextColor = pendingTextColor;
            horizontalAlign = pendingHorizontalAlign;
            verticalAlign = pendingVerticalAlign;
            lineFontSizePx = pendingLineFontSizePx;
            lineStartX = pendingLineStartX;
            lineY = pendingLineY;
            lineWidth = pendingLineWidth;
            lineRunStartIndex = pendingLineRunStartIndex;
            needNewTextRun = pendingNeedNewTextRun;
            atWordStart = pendingAtWordStart;
            currentRun = textRun2;
            textIndex = tagCloseIndex + 1;
        }
        if (lineRunStartIndex < textRunList.size) {
            float finalLineAlignStartX = horizontalAlign == 2 ? this.wrapWidthPx == -1.0f ? 0.0f - (lineWidth / 2.0f) : (0.0f + ((this.wrapWidthPx - 0.0f) / 2.0f)) - (lineWidth / 2.0f) : lineStartX;
            if (horizontalAlign == 4) {
                finalLineAlignStartX = this.wrapWidthPx == -1.0f ? finalLineAlignStartX - lineWidth : this.wrapWidthPx - lineWidth;
            }
            while (true) {
                float finalRunPosX = finalLineAlignStartX;
                if (lineRunStartIndex >= textRunList.size) {
                    break;
                }
                TextRun textRun8 = (TextRun) textRunList.items[lineRunStartIndex];
                textRun8.posX = finalRunPosX;
                textRun8.posY = ((lineFontSizePx - textRun8.fontContext.getTextSizePx()) / 2) + lineY;
                finalLineAlignStartX = textRun8.cumulativeWidthPx + finalRunPosX;
                lineRunStartIndex++;
            }
            lineY += lineFontSizePx;
        }
        float verticalOffsetY = verticalAlign == 32 ? this.maxHeightPx == -1.0f ? (-lineY) / 2.0f : (this.maxHeightPx - lineY) / 2.0f : verticalAlign == 64 ? this.maxHeightPx == -1.0f ? -lineY : this.maxHeightPx - lineY : 0.0f;
        float clampedVerticalOffsetY = (this.maxHeightPx == -1.0f || verticalOffsetY >= 0.0f) ? verticalOffsetY : 0.0f;
        this.textRuns = new TextRun[textRunList.size];
        int runCopyCursor = 0;
        while (true) {
            int runCopyIndex = runCopyCursor;
            if (runCopyIndex >= this.textRuns.length) {
                return;
            }
            this.textRuns[runCopyIndex] = (TextRun) textRunList.items[runCopyIndex];
            this.textRuns[runCopyIndex].posY += clampedVerticalOffsetY;
            runCopyCursor = runCopyIndex + 1;
        }
    }

    private void drawToCanvas(IkarCanvas canvas) {
        if (canvas.getLayoutScalePercent() != this.layoutScalePercent) {
            this.layoutScalePercent = canvas.getLayoutScalePercent();
            buildTextRuns();
        }
        int clipBottomPadding = (UiStringTable.isJapaneseLocale() || 0.0f >= this.maxHeightPx) ? 0 : 2;
        if (this.debugMinFontSizePx != 0 && this.autoShrinkToFit && this.wrapWidthPx != -1.0f && this.maxHeightPx != -1.0f) {
            int minFontSizePx = this.debugMinFontSizePx;
            if (minFontSizePx == -1) {
                minFontSizePx = this.baseFontContext.getTextSizePx();
            }
            int firstRunFontSizePx = this.textRuns.length > 0 ? this.textRuns[0].fontContext.getTextSizePx() : -1;
            if (firstRunFontSizePx != -1 && firstRunFontSizePx != this.baseFontContext.getTextSizePx() && firstRunFontSizePx < minFontSizePx) {
                canvas.setDrawColorRgb(255, 0, 0);
                canvas.drawRectOutlineInset(24.0f, 103.0f, this.wrapWidthPx + 4.0f, this.maxHeightPx + 4.0f);
                canvas.drawRectOutlineInset(23.0f, 102.0f, this.wrapWidthPx + 6.0f, this.maxHeightPx + 6.0f);
            }
        }
        if (this.wrapWidthPx != -1.0f) {
            canvas.pushClipAt(26.0f, 105.0f, this.wrapWidthPx, clipBottomPadding + this.maxHeightPx);
        }
        int typewriterCharsRemaining = this.typewriterProgressMillis / 1000;
        for (int runIndex = 0; runIndex < this.textRuns.length && typewriterCharsRemaining > 0; runIndex++) {
            TextRun textRun = this.textRuns[runIndex];
            float maxHeightPx = this.maxHeightPx;
            int visibleCharCount = typewriterCharsRemaining > textRun.text.length() ? textRun.text.length() : typewriterCharsRemaining;
            if ((textRun.typewriterDelayChars <= 0 || textRun.typewriterShownChars < textRun.typewriterDelayChars) && typewriterCharsRemaining != 0 && (maxHeightPx == -1.0f || (textRun.posY + 105.0f + textRun.fontContext.getTextSizePx() >= 105.0f && maxHeightPx + 105.0f >= textRun.posY + 105.0f))) {
                canvas.setDrawColor(textRun.textColor);
                if (typewriterCharsRemaining >= textRun.text.length()) {
                    textRun.fontContext.drawTextCenterOnCanvas(canvas, textRun.text, textRun.posX + 26.0f, textRun.posY + 105.0f);
                } else {
                    textRun.fontContext.drawTextCenterOnCanvas(canvas, textRun.text.substring(0, typewriterCharsRemaining), textRun.posX + 26.0f, textRun.posY + 105.0f);
                }
            }
            typewriterCharsRemaining -= visibleCharCount;
        }
        if (this.wrapWidthPx != -1.0f) {
            canvas.popClip();
        }
    }

    public static void drawCachedStyledText(IkarCanvas canvas, String text, int textColor) {
        RichTextLayout layout;
        IkarFontContext savedFontContext = canvas.copyFontContext();
        float canvasLayoutScale = canvas.getLayoutScalePercent();
        UiStringTable.isJapaneseLocale();
        int savedFontTierIndex = savedFontContext.getFontSizeTierIndex();
        int hashCode = text.hashCode();
        int cacheSlotIndex = 0;
        while (true) {
            if (cacheSlotIndex >= layoutCachePool.length) {
                layout = null;
                break;
            }
            RichTextLayout layout2 = layoutCachePool[cacheSlotIndex];
            if (layout2 != null && layout2.sourceTextHash == hashCode && layout2.sourceText.length() == text.length() && layout2.sourceText.equals(text) && layout2.wrapWidthPx == 187.0f && layout2.maxHeightPx == 32.0f && layout2.defaultTextColor == textColor && layout2.lineSpacingPx == 6 && layout2.alignmentFlags == 34 && layout2.baseFontContext.getFontSizeTierIndex() == savedFontTierIndex && layout2.layoutScalePercent == canvasLayoutScale) {
                layout = layout2;
                break;
            }
            cacheSlotIndex++;
        }
        if (layout != null) {
            layout.drawToCanvas(canvas);
            return;
        }
        RichTextLayout layout3 = new RichTextLayout(true);
        layout3.layoutScalePercent = canvasLayoutScale;
        layout3.wrapWidthPx = 187.0f;
        layout3.maxHeightPx = 32.0f;
        layout3.baseFontContext.setFontSizeTier(savedFontContext.getFontSizeTierIndex());
        layout3.defaultTextColor = textColor;
        layout3.lineSpacingPx = 6;
        layout3.alignmentFlags = 34;
        if (text == null) {
            text = "";
        }
        layout3.sourceText = text;
        layout3.sourceTextHash = layout3.sourceText.hashCode();
        layout3.typewriterProgressMillis = 0;
        layout3.buildTextRuns();
        IkarFontContext activeFontContext = new IkarFontContext(layout3.baseFontContext);
        if (layout3.autoShrinkToFit && layout3.maxHeightPx > 0.0f) {
            while (layout3.maxHeightPx + 1.0f < layout3.computeLayoutHeightPx()) {
                int shrinkFontSizePx = layout3.baseFontContext.getTextSizePx() - 1;
                layout3.baseFontContext.setFontSizeTier(shrinkFontSizePx);
                layout3.buildTextRuns();
                if (shrinkFontSizePx == 3) {
                    break;
                }
            }
            if (layout3.maxHeightPx < layout3.computeLayoutHeightPx()) {
                layout3.maxHeightPx = layout3.computeLayoutHeightPx();
            }
        }
        layout3.totalCharCount = 0;
        for (int runIndex = 0; runIndex < layout3.textRuns.length; runIndex++) {
            layout3.totalCharCount += layout3.textRuns[runIndex].text.length();
        }
        layout3.baseFontContext = activeFontContext;
        layout3.typewriterProgressMillis = layout3.totalCharCount * 1000;
        if (layoutCachePool[layoutCacheWriteIndex] != null) {
            RichTextLayout layout4 = layoutCachePool[layoutCacheWriteIndex];
            for (int length = layout4.textRuns.length - 1; length >= 0; length--) {
                TextRun textRun = layout4.textRuns[length];
                textRun.fontContext.releaseTextPaint();
                textRun.fontContext = null;
                textRun.text = null;
                layout4.textRuns[length] = null;
            }
            layout4.baseFontContext.releaseTextPaint();
            layout4.baseFontContext = null;
            layout4.sourceText = "";
        }
        layoutCachePool[layoutCacheWriteIndex] = layout3;
        layoutCacheWriteIndex = (layoutCacheWriteIndex + 1) % layoutCachePool.length;
        layout3.drawToCanvas(canvas);
    }

    private int computeLayoutHeightPx() {
        float maxBottomY = 0.0f;
        for (int runIndex = 0; runIndex < this.textRuns.length; runIndex++) {
            TextRun textRun = this.textRuns[runIndex];
            if (textRun.text.length() != 0 && textRun.posY + textRun.fontContext.getTextSizePx() > maxBottomY) {
                maxBottomY = textRun.posY + textRun.fontContext.getTextSizePx();
            }
        }
        return (int) (0.9f + maxBottomY);
    }
}
