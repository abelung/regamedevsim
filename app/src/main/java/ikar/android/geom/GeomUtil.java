package ikar.android.geom;

/** Geometry helpers (hit tests, power-of-two sizing). */
public final class GeomUtil {

    public static final int nextPowerOfTwo(int value) {
        int powerOfTwo = value > 0 ? 2 : 1;
        for (int bitIndex = 1; bitIndex < value; bitIndex++) {
            powerOfTwo *= 2;
        }
        return powerOfTwo;
    }

    public static final boolean hitTestPointInRect(float pointX, float pointY, float rectX, float rectY, float rectWidth, float rectHeight) {
        return rectX < pointX && pointX < rectX + rectWidth && rectY < pointY && pointY < rectY + rectHeight;
    }
}
