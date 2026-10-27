package ikar.android.util;

public final class Crc32Util {

    private static long[] crcTable = null;

    public static long crc32(byte[] data) {
        if (crcTable == null) {
            crcTable = new long[256];
            for (int tableIndex = 0; tableIndex < 256; tableIndex++) {
                long crcBits = tableIndex;
                for (int bitIndex = 0; bitIndex < 8; bitIndex++) {
                    crcBits = (1 & crcBits) == 0 ? (crcBits >> 1) ^ 3988292384L : crcBits >> 1;
                }
                crcTable[tableIndex] = crcBits;
            }
        }
        long crc = 4294967295L;
        for (byte dataByte : data) {
            crc = (crc >> 8) ^ crcTable[(((int) crc) ^ dataByte) & 255];
        }
        return crc ^ 4294967295L;
    }
}
