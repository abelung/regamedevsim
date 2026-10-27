package ikar.android.util;

import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Big-endian binary stream helpers — used by {@link JarInflater}, saves, {@link kui.IkarBitmap} atlas,
 * native-bridge typed trees ({@link ikar.android.nativebridge.TypedFieldTree}).
 */
public final class BinaryStreamUtil {
    private static final byte[] INT64_SCRATCH = new byte[8];

    public static void writeInt32Be(OutputStream outputStream, int value) throws IOException {
        outputStream.write((byte) ((value >> 24) & 255));
        outputStream.write((byte) ((value >> 16) & 255));
        outputStream.write((byte) ((value >> 8) & 255));
        outputStream.write((byte) ((value >> 0) & 255));
    }

    public static void writeByteArray(OutputStream outputStream, byte[] bytes, boolean writeLengthPrefix) throws IOException {
        if (writeLengthPrefix) {
            writeInt32Be(outputStream, bytes.length);
        }
        if (bytes.length > 0) {
            outputStream.write(bytes);
        }
    }

    public static byte[] readLengthPrefixedBytes(InputStream inputStream) throws IOException {
        return readFully(inputStream, readInt32Be(inputStream));
    }

    public static byte[] readFully(InputStream inputStream, int byteCount) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        byte[] readBuffer = new byte[byteCount];
        int bytesReadTotal = 0;
        while (bytesReadTotal < byteCount) {
            int bytesRead = inputStream.read(readBuffer, 0, byteCount - bytesReadTotal);
            if (bytesRead < 0) {
                break;
            }
            bytesReadTotal += bytesRead;
            if (bytesRead > 0) {
                outputStream.write(readBuffer, 0, bytesRead);
            }
        }
        if (bytesReadTotal < byteCount) {
            throw new EOFException("request[" + byteCount + "] read[" + bytesReadTotal + "]");
        }
        return outputStream.toByteArray();
    }

    public static byte[] readAllBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        byte[] readBuffer = new byte[1024];
        while (true) {
            int bytesRead = inputStream.read(readBuffer, 0, readBuffer.length);
            if (bytesRead < 0) {
                return outputStream.toByteArray();
            }
            if (bytesRead > 0) {
                outputStream.write(readBuffer, 0, bytesRead);
            }
        }
    }

    public static byte readUInt8(InputStream inputStream) throws IOException {
        return readFully(inputStream, 1)[0];
    }

    public static short readUInt16Be(InputStream inputStream) throws IOException {
        byte[] raw = readFully(inputStream, 2);
        return (short) ((raw[1] & 255) | ((raw[0] & 255) << 8));
    }

    public static int readInt32Be(InputStream inputStream) throws IOException {
        byte[] raw = readFully(inputStream, 4);
        return (raw[3] & 255) | ((raw[0] & 255) << 24) | ((raw[1] & 255) << 16) | ((raw[2] & 255) << 8);
    }

    public static void writeInt64Be(OutputStream outputStream, long value) throws IOException {
        outputStream.write(LongBytesUtil.writeInt64Be(value, INT64_SCRATCH));
    }

    public static long readInt64Be(InputStream inputStream) throws IOException {
        return LongBytesUtil.readInt64Be(readFully(inputStream, 8));
    }
}
