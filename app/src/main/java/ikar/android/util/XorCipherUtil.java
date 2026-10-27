package ikar.android.util;

/**
 * Repeating-key XOR for Ikar archive and save blob formats.
 * The key is installed at boot from {@code runtime.GameRuntime}.
 */
public final class XorCipherUtil {

    private static byte[] xorKey = {0};

    public static void setXorKey(byte[] key) {
        xorKey = key;
    }

    private static void xorInPlaceWithKey(byte[] data, byte[] key) {
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (data[i] ^ key[i % key.length]);
        }
    }

    public static void xorEncryptInPlace(byte[] data) {
        xorInPlaceWithKey(data, xorKey);
    }

    public static void xorDecryptInPlace(byte[] data) {
        xorInPlaceWithKey(data, xorKey);
    }
}
