package ikar.android.content;

import android.content.SharedPreferences;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import kui.IApplication;
import ikar.android.util.Crc32Util;
import ikar.android.util.LongBytesUtil;
import ikar.android.util.XorCipherUtil;
import ikar.android.util.IkarIntegrityException;
import ikar.android.util.IkarLogUtil;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.RdgsLog;
import ikar.android.util.SaveSlotBundle;

/**
 * Save slot I/O — SharedPreferences keys, CRC trailer, Base64 blob ({@link Base64Codec}).
 * Store ids: {@code 0} = game saves, {@code 1} = boot/asset archives.
 */
public class SaveDataStore {

    private static String[] assetArchivePaths;

    private int storeId;

    public static class Base64Codec {

        static final boolean assertionsEnabled;

        private static final byte[] STANDARD_ALPHABET;

        private static final byte[] STANDARD_DECODABET;

        private static final byte[] URL_SAFE_ALPHABET;

        private static final byte[] URL_SAFE_DECODABET;

        private static final byte[] ORDERED_ALPHABET;

        private static final byte[] ORDERED_DECODABET;

        static {
            assertionsEnabled = !SaveDataStore.class.desiredAssertionStatus();
            STANDARD_ALPHABET = new byte[]{65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 97, 98, 99, 100, 101, 102, 103, 104, 105, 106, 107, 108, 109, 110, 111, 112, 113, 114, 115, 116, 117, 118, 119, 120, 121, 122, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 43, 47};
            STANDARD_DECODABET = new byte[]{-9, -9, -9, -9, -9, -9, -9, -9, -9, -5, -5, -9, -9, -5, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -5, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, 62, -9, -9, -9, 63, 52, 53, 54, 55, 56, 57, 58, 59, 60, 61, -9, -9, -9, -1, -9, -9, -9, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, -9, -9, -9, -9, -9, -9, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9};
            URL_SAFE_ALPHABET = new byte[]{65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 97, 98, 99, 100, 101, 102, 103, 104, 105, 106, 107, 108, 109, 110, 111, 112, 113, 114, 115, 116, 117, 118, 119, 120, 121, 122, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 45, 95};
            URL_SAFE_DECODABET = new byte[]{-9, -9, -9, -9, -9, -9, -9, -9, -9, -5, -5, -9, -9, -5, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -5, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, 62, -9, -9, 52, 53, 54, 55, 56, 57, 58, 59, 60, 61, -9, -9, -9, -1, -9, -9, -9, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, -9, -9, -9, -9, 63, -9, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9};
            ORDERED_ALPHABET = new byte[]{45, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 95, 97, 98, 99, 100, 101, 102, 103, 104, 105, 106, 107, 108, 109, 110, 111, 112, 113, 114, 115, 116, 117, 118, 119, 120, 121, 122};
            ORDERED_DECODABET = new byte[]{-9, -9, -9, -9, -9, -9, -9, -9, -9, -5, -5, -9, -9, -5, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -5, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, 0, -9, -9, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, -9, -9, -9, -1, -9, -9, -9, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, -9, -9, -9, -9, 37, -9, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 58, 59, 60, 61, 62, 63, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9, -9};
        }

        public static String encodeToAscii(byte[] source) {
            String encoded = encodeToAsciiSlice(source, source.length);
            if (assertionsEnabled || encoded != null) {
                return encoded;
            }
            throw new AssertionError();
        }

        private static String encodeToAsciiSlice(byte[] source, int len) {
            byte[] result;
            if (source == null) {
                throw new NullPointerException("Cannot serialize a null array.");
            }
            if (len < 0) {
                throw new IllegalArgumentException("Cannot have length offset: " + len);
            }
            if (len + 0 > source.length) {
                throw new IllegalArgumentException(String.format("Cannot have offset of %d and length of %d with array of length %d", 0, Integer.valueOf(len), Integer.valueOf(source.length)));
            }
            byte[] outBuff = new byte[(len % 3 > 0 ? 4 : 0) + ((len / 3) * 4)];
            int wholeTriplesEnd = len - 2;
            int outBuffPosn = 0;
            int srcPos = 0;
            while (srcPos < wholeTriplesEnd) {
                encodeQuantum(source, srcPos + 0, 3, outBuff, outBuffPosn);
                srcPos += 3;
                outBuffPosn += 4;
            }
            if (srcPos < len) {
                encodeQuantum(source, srcPos + 0, len - srcPos, outBuff, outBuffPosn);
                outBuffPosn += 4;
            }
            if (outBuffPosn <= outBuff.length - 1) {
                byte[] trimmed = new byte[outBuffPosn];
                System.arraycopy(outBuff, 0, trimmed, 0, outBuffPosn);
                result = trimmed;
            } else {
                result = outBuff;
            }
            try {
                return new String(result, "US-ASCII");
            } catch (UnsupportedEncodingException e) {
                return new String(result);
            }
        }

        public static byte[] decodeFromAscii(String str) {
            return decodeAsciiWithOptionalGzip(str);
        }

        private static byte[] encodeQuantum(byte[] src, int srcOffset, int numSigBytes, byte[] dest, int destOffset) {
            byte[] alphabet = STANDARD_ALPHABET;
            int inBuff = (numSigBytes > 2 ? (src[srcOffset + 2] << 24) >>> 24 : 0)
                    | (numSigBytes > 1 ? (src[srcOffset + 1] << 24) >>> 16 : 0)
                    | (numSigBytes > 0 ? (src[srcOffset] << 24) >>> 8 : 0);
            switch (numSigBytes) {
                case 1:
                    dest[destOffset] = alphabet[inBuff >>> 18];
                    dest[destOffset + 1] = alphabet[(inBuff >>> 12) & 63];
                    dest[destOffset + 2] = 61;
                    dest[destOffset + 3] = 61;
                    break;
                case 2:
                    dest[destOffset] = alphabet[inBuff >>> 18];
                    dest[destOffset + 1] = alphabet[(inBuff >>> 12) & 63];
                    dest[destOffset + 2] = alphabet[(inBuff >>> 6) & 63];
                    dest[destOffset + 3] = 61;
                    break;
                case 3:
                    dest[destOffset] = alphabet[inBuff >>> 18];
                    dest[destOffset + 1] = alphabet[(inBuff >>> 12) & 63];
                    dest[destOffset + 2] = alphabet[(inBuff >>> 6) & 63];
                    dest[destOffset + 3] = alphabet[inBuff & 63];
                    break;
            }
            return dest;
        }

        private static byte[] decodeAsciiWithOptionalGzip(String str) {
            if (str == null) {
                throw new NullPointerException("Input string was null.");
            }
            byte[] bytes;
            try {
                bytes = str.getBytes("US-ASCII");
            } catch (UnsupportedEncodingException e) {
                bytes = str.getBytes();
            }
            byte[] decoded = decodeBase64Bytes(bytes, bytes.length);
            if (decoded == null || decoded.length < 4) {
                return decoded;
            }
            int gzipMagic = (decoded[0] & 255) | ((decoded[1] << 8) & 65280);
            if (gzipMagic != 35615) {
                return decoded;
            }
            byte[] readBuffer = new byte[2048];
            ByteArrayOutputStream byteArrayOutputStream = null;
            ByteArrayInputStream byteArrayInputStream = null;
            GZIPInputStream gzipInputStream = null;
            try {
                byteArrayOutputStream = new ByteArrayOutputStream();
                byteArrayInputStream = new ByteArrayInputStream(decoded);
                gzipInputStream = new GZIPInputStream(byteArrayInputStream);
                while (true) {
                    int read = gzipInputStream.read(readBuffer);
                    if (read < 0) {
                        break;
                    }
                    byteArrayOutputStream.write(readBuffer, 0, read);
                }
                decoded = byteArrayOutputStream.toByteArray();
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                if (byteArrayOutputStream != null) {
                    try {
                        byteArrayOutputStream.close();
                    } catch (Exception ignored) {
                    }
                }
                if (gzipInputStream != null) {
                    try {
                        gzipInputStream.close();
                    } catch (Exception ignored) {
                    }
                }
                if (byteArrayInputStream != null) {
                    try {
                        byteArrayInputStream.close();
                    } catch (Exception ignored) {
                    }
                }
            }
            return decoded;
        }

        private static byte[] decodeBase64Bytes(byte[] src, int len) {
            if (src == null) {
                throw new NullPointerException("Cannot decode null source array.");
            }
            if (len + 0 > src.length) {
                throw new IllegalArgumentException(String.format("Source array with length %d cannot have offset of %d and process %d bytes.", Integer.valueOf(src.length), 0, Integer.valueOf(len)));
            }
            if (len == 0) {
                return new byte[0];
            }
            if (len < 4) {
                throw new IllegalArgumentException("Base64-encoded string must have at least four characters, but length specified was " + len);
            }
            byte[] decodabet = STANDARD_DECODABET;
            byte[] outBuff = new byte[(len * 3) / 4];
            byte[] b4 = new byte[4];
            int b4Posn = 0;
            int outBuffPosn = 0;
            for (int srcPos = 0; srcPos < len + 0; srcPos++) {
                byte sbiDecode = decodabet[src[srcPos] & 255];
                if (sbiDecode < -5) {
                    throw new RuntimeException(new IOException(String.format("Bad Base64 input character decimal %d in array position %d", Integer.valueOf(src[srcPos] & 255), Integer.valueOf(srcPos))));
                }
                if (sbiDecode < -1) {
                    continue;
                }
                b4[b4Posn] = src[srcPos];
                b4Posn++;
                if (b4Posn <= 3) {
                    continue;
                }
                if (3 >= b4.length) {
                    throw new IllegalArgumentException(String.format("Source array with length %d cannot have offset of %d and still process four bytes.", Integer.valueOf(b4.length), 0));
                }
                if (outBuffPosn < 0 || outBuffPosn + 2 >= outBuff.length) {
                    throw new IllegalArgumentException(String.format("Destination array with length %d cannot have offset of %d and still store three bytes.", Integer.valueOf(outBuff.length), Integer.valueOf(outBuffPosn)));
                }
                byte[] dec = STANDARD_DECODABET;
                int decodedBytes;
                if (b4[2] == 61) {
                    outBuff[outBuffPosn] = (byte) ((((dec[b4[1]] & 255) << 12) | ((dec[b4[0]] & 255) << 18)) >>> 16);
                    decodedBytes = 1;
                } else if (b4[3] == 61) {
                    int outInt = ((dec[b4[2]] & 255) << 6) | ((dec[b4[0]] & 255) << 18) | ((dec[b4[1]] & 255) << 12);
                    outBuff[outBuffPosn] = (byte) (outInt >>> 16);
                    outBuff[outBuffPosn + 1] = (byte) (outInt >>> 8);
                    decodedBytes = 2;
                } else {
                    int outInt = (dec[b4[3]] & 255) | ((dec[b4[0]] & 255) << 18) | ((dec[b4[1]] & 255) << 12) | ((dec[b4[2]] & 255) << 6);
                    outBuff[outBuffPosn] = (byte) (outInt >> 16);
                    outBuff[outBuffPosn + 1] = (byte) (outInt >> 8);
                    outBuff[outBuffPosn + 2] = (byte) outInt;
                    decodedBytes = 3;
                }
                outBuffPosn += decodedBytes;
                b4Posn = 0;
                if (src[srcPos] == 61) {
                    break;
                }
            }
            byte[] out = new byte[outBuffPosn];
            System.arraycopy(outBuff, 0, out, 0, outBuffPosn);
            return out;
        }
    }

    private SaveDataStore(int storeId) {
        this.storeId = storeId;
    }

    private static void writePrefBytes(String prefKey, byte[] blob) {
        IApplication app = IApplication.getInstance();
        if (blob == null) {
            blob = new byte[0];
        }
        String encoded = Base64Codec.encodeToAscii(blob);
        SharedPreferences.Editor edit = app.getPreferences(0).edit();
        edit.putString(prefKey, encoded);
        if (!edit.commit()) {
            throw new RuntimeException(new IOException("commit failed"));
        }
    }

    public static void writeOverlaySave(byte[] overlayBlob) {
        openStore(0).writeSlot(1, overlayBlob);
    }

    public static void setAssetArchivePaths(String[] archivePaths) {
        assetArchivePaths = archivePaths;
    }

    public static boolean migrateFilesToPreferences() {
        IApplication app = IApplication.getInstance();
        for (String fileName : app.fileList()) {
            FileInputStream fileInputStream = null;
            try {
                fileInputStream = app.openFileInput(fileName);
                byte[] fileBytes = new byte[fileInputStream.available()];
                fileInputStream.read(fileBytes);
                if (fileName.length() == 4 && Character.isDigit(fileName.charAt(0))) {
                    int storeIdFromKey = fileName.charAt(0) - '0';
                    int slotFromKey = Integer.parseInt(fileName) % 1000;
                    SaveDataStore.openStore(storeIdFromKey).writeSlot(slotFromKey, fileBytes);
                } else {
                    SharedPreferences.Editor prefsEditor = app.getPreferences(0).edit();
                    prefsEditor.putString(fileName, Base64Codec.encodeToAscii(fileBytes));
                    if (!prefsEditor.commit()) {
                        throw new RuntimeException(new IOException("commit failed"));
                    }
                }
                app.deleteFile(fileName);
            } catch (Exception e) {
                return false;
            } finally {
                if (fileInputStream != null) {
                    try {
                        fileInputStream.close();
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return true;
    }

    public static byte[] readBytes(int storeId, int slotIndex) {
        return openStore(storeId).readSlot(slotIndex);
    }

    private static String buildPrefKey(int storeId, int slotIndex) {
        return storeId + IkarStringUtil.padToByteWidth(String.valueOf(slotIndex), 3, '0');
    }

    public static void migrateLegacySaves() {
        migrateFilesToPreferences();
    }

    public static SaveDataStore openStore(int storeId) {
        return new SaveDataStore(storeId);
    }

    public static void releaseStore() {
    }

    public final void writeSlot(int slotIndex, byte[] payload) {
        byte[][] payloadHolder = {payload};
        if (this.storeId != 1 || assetArchivePaths == null) {
            IApplication.getInstance();
            String prefKey = buildPrefKey(this.storeId, slotIndex);
            byte[] payloadBytes = payloadHolder[0];
            payloadHolder[0] = null;
            byte[] wrappedBlob = new byte[payloadBytes.length + 8];
            long payloadCrc = Crc32Util.crc32(payloadBytes);
            System.arraycopy(new byte[]{(byte) ((payloadCrc >> 56) & 255), (byte) ((payloadCrc >> 48) & 255), (byte) ((payloadCrc >> 40) & 255), (byte) ((payloadCrc >> 32) & 255), (byte) ((payloadCrc >> 24) & 255), (byte) ((payloadCrc >> 16) & 255), (byte) ((payloadCrc >> 8) & 255), (byte) ((payloadCrc >> 0) & 255)}, 0, wrappedBlob, 0, 8);
            System.arraycopy(payloadBytes, 0, wrappedBlob, 8, payloadBytes.length);
            XorCipherUtil.xorEncryptInPlace(wrappedBlob);
            writePrefBytes(prefKey, wrappedBlob);
        }
    }

    public final byte[] readSlot(int slotIndex) {
        if (this.storeId == 1 && assetArchivePaths != null) {
            return GameAssetLoader.readAssetBytes(assetArchivePaths[slotIndex] + (assetArchivePaths[slotIndex].endsWith(".dat") ? "" : ".dat"));
        }
        IApplication.getInstance();
        String encodedBlob = IApplication.getInstance().getPreferences(0).getString(buildPrefKey(this.storeId, slotIndex), null);
        byte[] rawBlob = encodedBlob != null ? Base64Codec.decodeFromAscii(encodedBlob) : null;
        if (rawBlob == null) {
            rawBlob = new byte[0];
        }
        if (rawBlob.length == 0) {
            return rawBlob;
        }
        byte[] payload = unwrapSaveSlotPayload(slotIndex, rawBlob);
        if (payload != null) {
            return payload;
        }
        IkarLogUtil.formatMessage("data=" + rawBlob.length + ",crc=legacy-fail");
        throw new RuntimeException(new IkarIntegrityException());
    }

    private byte[] unwrapSaveSlotPayload(int slotIndex, byte[] rawBlob) {
        boolean[] crcVerified = {false};
        byte[] decrypted = rawBlob.clone();
        XorCipherUtil.xorDecryptInPlace(decrypted);
        byte[] payload = extractWrappedPayload(decrypted, crcVerified);
        if (payload != null) {
            if (needsMigrationRewrite(payload, rawBlob)) {
                RdgsLog.w("SaveDataStore: migrating slot store=" + this.storeId + " index=" + slotIndex
                        + " bytes=" + rawBlob.length + " payload=" + payload.length
                        + " crcOk=" + crcVerified[0]);
                writeSlot(slotIndex, payload);
            }
            return payload;
        }
        byte[] altDecrypted = rawBlob.clone();
        xorDecryptWithAlternateKey(altDecrypted);
        crcVerified[0] = false;
        payload = extractWrappedPayload(altDecrypted, crcVerified);
        if (payload != null) {
            RdgsLog.w("SaveDataStore: recovered slot with alternate XOR key store=" + this.storeId
                    + " index=" + slotIndex + " bytes=" + rawBlob.length);
            writeSlot(slotIndex, payload);
            return payload;
        }
        if (looksLikeSaveSlotBundle(rawBlob)) {
            RdgsLog.w("SaveDataStore: migrating plain legacy slot store=" + this.storeId + " index=" + slotIndex
                    + " bytes=" + rawBlob.length);
            writeSlot(slotIndex, rawBlob);
            return rawBlob;
        }
        return null;
    }

    private static boolean needsMigrationRewrite(byte[] payload, byte[] rawBlob) {
        byte[] wrapped = new byte[payload.length + 8];
        long payloadCrc = Crc32Util.crc32(payload);
        wrapped[0] = (byte) ((payloadCrc >> 56) & 255);
        wrapped[1] = (byte) ((payloadCrc >> 48) & 255);
        wrapped[2] = (byte) ((payloadCrc >> 40) & 255);
        wrapped[3] = (byte) ((payloadCrc >> 32) & 255);
        wrapped[4] = (byte) ((payloadCrc >> 24) & 255);
        wrapped[5] = (byte) ((payloadCrc >> 16) & 255);
        wrapped[6] = (byte) ((payloadCrc >> 8) & 255);
        wrapped[7] = (byte) ((payloadCrc >> 0) & 255);
        System.arraycopy(payload, 0, wrapped, 8, payload.length);
        XorCipherUtil.xorEncryptInPlace(wrapped);
        return !java.util.Arrays.equals(wrapped, rawBlob);
    }

    private byte[] extractWrappedPayload(byte[] decrypted, boolean[] crcVerified) {
        if (decrypted.length >= 8) {
            long trailerCrc = LongBytesUtil.readInt64Be(decrypted);
            byte[] payload = new byte[decrypted.length - 8];
            System.arraycopy(decrypted, 8, payload, 0, payload.length);
            if (Crc32Util.crc32(payload) == trailerCrc) {
                crcVerified[0] = true;
                return payload;
            }
            if (looksLikeSaveSlotBundle(payload)) {
                return payload;
            }
        }
        if (looksLikeSaveSlotBundle(decrypted)) {
            return decrypted;
        }
        return null;
    }

    private static void xorDecryptWithAlternateKey(byte[] data) {
        byte[] altKey = new byte[16];
        int[] xorKeyIntWords = {857870592, 2003195204, -1146447480, -1122868};
        for (int xorKeyByteIndex = 0; xorKeyByteIndex < altKey.length; xorKeyByteIndex++) {
            altKey[xorKeyByteIndex] = (byte) ((xorKeyIntWords[xorKeyByteIndex / 4] >> ((xorKeyByteIndex % 4) * 8)) & 255);
        }
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (data[i] ^ altKey[i % altKey.length]);
        }
    }

    private static boolean looksLikeSaveSlotBundle(byte[] bytes) {
        if (bytes == null || bytes.length < 12) {
            return false;
        }
        int sectionCount = ((bytes[0] & 255) << 24) | ((bytes[1] & 255) << 16) | ((bytes[2] & 255) << 8) | (bytes[3] & 255);
        if (sectionCount < 1 || sectionCount > SaveSlotBundle.SaveSlotFieldKind.values().length) {
            return false;
        }
        try {
            SaveSlotBundle probe = new SaveSlotBundle();
            probe.loadFromBytes(bytes);
            return probe.saveBlobChunks != null
                    && probe.saveBlobChunks.length > 0
                    && probe.saveBlobChunks[0] != null
                    && probe.saveBlobChunks[0].length > 8;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public final int getSlotByteLength(int slotIndex) {
        byte[] slotBytes;
        if ((this.storeId != 1 || assetArchivePaths == null) && (slotBytes = readSlot(slotIndex)) != null) {
            return slotBytes.length;
        }
        return 0;
    }

    public final int allocateSlot() {
        if (this.storeId == 1 && assetArchivePaths != null) {
            return -1;
        }
        IApplication.getInstance();
        int nextSlot = getSlotCount();
        writePrefBytes(buildPrefKey(this.storeId, nextSlot), new byte[0]);
        return nextSlot;
    }

    public final int getSlotCount() {
        int nextSlotIndex;
        if (this.storeId == 1 && assetArchivePaths != null) {
            return 0;
        }
        Map<String, ?> allPrefs = IApplication.getInstance().getPreferences(0).getAll();
        if (allPrefs.size() > 0) {
            nextSlotIndex = 0;
            for (String prefKey : allPrefs.keySet()) {
                if (prefKey.charAt(0) == this.storeId + 48) {
                    int slotFromKey = Integer.parseInt(prefKey) % 1000;
                    nextSlotIndex = nextSlotIndex <= slotFromKey ? slotFromKey + 1 : nextSlotIndex;
                }
            }
        } else {
            nextSlotIndex = 0;
        }
        return nextSlotIndex;
    }
}
