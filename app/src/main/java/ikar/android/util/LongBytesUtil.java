package ikar.android.util;

public final class LongBytesUtil {
    public static long readInt64Be(byte[] bytes) {
        return ((bytes[0] & 255) << 56) | ((bytes[1] & 255) << 48) | ((bytes[2] & 255) << 40) | ((bytes[3] & 255) << 32) | ((bytes[4] & 255) << 24) | ((bytes[5] & 255) << 16) | ((bytes[6] & 255) << 8) | (bytes[7] & 255);
    }

    public static byte[] writeInt64Be(long value, byte[] dest) {
        dest[0] = (byte) ((value >> 56) & 255);
        dest[1] = (byte) ((value >> 48) & 255);
        dest[2] = (byte) ((value >> 40) & 255);
        dest[3] = (byte) ((value >> 32) & 255);
        dest[4] = (byte) ((value >> 24) & 255);
        dest[5] = (byte) ((value >> 16) & 255);
        dest[6] = (byte) ((value >> 8) & 255);
        dest[7] = (byte) (value & 255);
        return dest;
    }
}
