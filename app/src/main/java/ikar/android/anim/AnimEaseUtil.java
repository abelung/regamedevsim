package ikar.android.anim;

import ikar.android.math.TrigUtil;

/** Easing helpers for timed float/int animation segments. */
public final class AnimEaseUtil {
    public static float lerpFloat(float startValue, float endValue, float segmentDuration, float elapsedMs, float curveAmplitude) {
        if (elapsedMs < 0.0f) {
            return startValue;
        }
        if (elapsedMs >= segmentDuration) {
            return endValue;
        }
        float t = elapsedMs / segmentDuration;
        float easedValue = ((t + (TrigUtil.sinDeg(((3.1415927f * t) * 180.0f) / 3.1415927f) * (curveAmplitude / 314.15927f))) * (endValue - startValue)) + startValue;
        if (startValue < endValue) {
            if (easedValue < startValue) {
                easedValue = startValue;
            }
            if (easedValue > endValue) {
                return endValue;
            }
        } else {
            if (easedValue > startValue) {
                easedValue = startValue;
            }
            if (easedValue < endValue) {
                return endValue;
            }
        }
        return easedValue;
    }

    public static int lerpInt(int startValue, int endValue, int segmentDuration, int elapsedMs, int curveAmplitude) {
        if (elapsedMs < 0) {
            return startValue;
        }
        if (elapsedMs >= segmentDuration) {
            return endValue;
        }
        float t = elapsedMs / segmentDuration;
        int easedValue = (int) (((t + (TrigUtil.sinDeg(((3.1415927f * t) * 180.0f) / 3.1415927f) * (curveAmplitude / 314.15927f))) * (endValue - startValue)) + startValue);
        if (startValue < endValue) {
            if (easedValue < startValue) {
                easedValue = startValue;
            }
            if (easedValue > endValue) {
                return endValue;
            }
        } else {
            if (easedValue > startValue) {
                easedValue = startValue;
            }
            if (easedValue < endValue) {
                return endValue;
            }
        }
        return easedValue;
    }
}
