package kui;

import ikar.android.util.IntBitUtil;
import ikar.android.util.IkarStringUtil;

/**
 * Parsed layout spec for {@link IkarCanvas#drawTextWithLayout} — font tier, xy offsets, align flags.
 * Spec: {@code tier,xOp+val,yOp+val,alignFlags} (comma-separated, e.g. {@code "10,,+2"})
 */
public final class TextDrawLayout {

    protected static TextDrawLayout sharedInstance;

    protected int fontSizeTierIndex;

    protected int[] xAxisTransformSpec;

    protected int[] yAxisTransformSpec;

    protected int alignmentFlagsOverride;

    public TextDrawLayout() {
        parseLayoutSpec((String) null);
    }

    private static float applyAxisTransform(float value, int[] axisTransformSpec) {
        if (axisTransformSpec == null) {
            return value;
        }
        float delta = axisTransformSpec[1] / 10.0f;
        return axisTransformSpec[0] == 0 ? delta : axisTransformSpec[0] == 1 ? value + delta : axisTransformSpec[0] == 2 ? value - delta : axisTransformSpec[0] == 3 ? value * delta : value / delta;
    }

    public static TextDrawLayout getShared(String layoutSpec) {
        if (sharedInstance == null) {
            sharedInstance = new TextDrawLayout();
        }
        sharedInstance.parseLayoutSpec(layoutSpec);
        return sharedInstance;
    }

    private void parseLayoutSpec(String layoutSpec) {
        this.fontSizeTierIndex = -1;
        this.yAxisTransformSpec = null;
        this.xAxisTransformSpec = null;
        this.alignmentFlagsOverride = -1;
        if (layoutSpec == null) {
            return;
        }
        String[] specParts = IkarStringUtil.splitString(layoutSpec, ",", true);
        for (int partIndex = 0; partIndex < specParts.length; partIndex++) {
            String trim = specParts[partIndex].trim();
            if (trim.length() != 0) {
                if (partIndex == 0) {
                    this.fontSizeTierIndex = Integer.parseInt(trim);
                } else if (partIndex == 1 || partIndex == 2) {
                    char charAt = trim.charAt(0);
                    if (charAt == '+' || charAt == '-' || charAt == '*' || charAt == '/') {
                        trim = trim.substring(1);
                    }
                    int scaledTenths = (int) (Float.parseFloat(trim) * 10.0f);
                    int[] axisTransformSpec = new int[2];
                    if (charAt == '+') {
                        axisTransformSpec[0] = 1;
                    } else if (charAt == '-') {
                        axisTransformSpec[0] = 2;
                    } else if (charAt == '*') {
                        axisTransformSpec[0] = 3;
                    } else if (charAt == '/') {
                        axisTransformSpec[0] = 4;
                    }
                    axisTransformSpec[1] = scaledTenths;
                    if (partIndex == 1) {
                        this.xAxisTransformSpec = axisTransformSpec;
                    } else {
                        this.yAxisTransformSpec = axisTransformSpec;
                    }
                } else if (partIndex == 3) {
                    this.alignmentFlagsOverride = Integer.parseInt(trim);
                }
            }
        }
    }

    public final float adjustX(float value) {
        return applyAxisTransform(value, this.xAxisTransformSpec);
    }

    public final int getFontSizeTierIndex() {
        return this.fontSizeTierIndex;
    }

    public final int mergeAlignmentFlags(int alignmentFlags) {
        if (this.alignmentFlagsOverride == -1) {
            return alignmentFlags;
        }
        if (IntBitUtil.hasAnyFlag(this.alignmentFlagsOverride, 7)) {
            alignmentFlags = IntBitUtil.clearBits(alignmentFlags, 7);
        }
        if (IntBitUtil.hasAnyFlag(this.alignmentFlagsOverride, 112)) {
            alignmentFlags = IntBitUtil.clearBits(alignmentFlags, 112);
        }
        return alignmentFlags | this.alignmentFlagsOverride;
    }

    public final float adjustY(float value) {
        return applyAxisTransform(value, this.yAxisTransformSpec);
    }
}
