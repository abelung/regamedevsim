package ikar.android.math;

/** Degree-based trigonometry helpers. */
public final class TrigUtil {
    public static float sinDeg(float degrees) {
        return (float) Math.sin(Math.toRadians(degrees));
    }
}
