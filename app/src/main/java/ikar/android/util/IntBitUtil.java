package ikar.android.util;

/**
 * Bit tests, bit clears, and 32/16-bit pair pack/split helpers (UI component ids, alignment flags).
 *
 * <p>Scratch arrays are reused and returned directly — callers must consume immediately (Ikar engine style).
 */
public final class IntBitUtil {

    public static final int INT16_PAIR_HI = 0;

    public static final int INT16_PAIR_LO = 1;

    private static short[] intToShortPairScratch = new short[2];

    private static int[] longToIntPairScratch = new int[2];

    public static boolean hasAnyFlag(int flags, int mask) {
        return (flags & mask) != 0;
    }

    public static int[] splitLongToInt32Pair(long value) {
        longToIntPairScratch[0] = (int) (((-4294967296L) & value) >> 32);
        longToIntPairScratch[1] = (int) (4294967295L & value);
        return longToIntPairScratch;
    }

    public static short[] splitIntToShortPair(int value) {
        intToShortPairScratch[0] = (short) (((-65536) & value) >> 16);
        intToShortPairScratch[1] = (short) (65535 & value);
        return intToShortPairScratch;
    }

    public static int clearBits(int value, int mask) {
        return (mask ^ (-1)) & value;
    }

    public static long packInt32PairToLong(int hi, int lo) {
        return ((hi & 4294967295L) << 32) | (lo & 4294967295L);
    }
}
