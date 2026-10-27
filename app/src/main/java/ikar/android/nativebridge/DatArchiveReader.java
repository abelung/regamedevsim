package ikar.android.nativebridge;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import ikar.android.content.AssetReader;
import ikar.android.util.BinaryStreamUtil;
import ikar.android.content.GameAssetLoader;
import ikar.android.boot.IkarBootConfig;

/**
 * In-memory {@code .dat} archive reader (JarInflater wire format, no compression support).
 * Dex duplicate of {@link ikar.android.util.JarInflater} in {@code nativebridge}.
 */
public final class DatArchiveReader {

    private String[] entryNames;

    private int[] entryDataOffsets;

    private int[] entryStoredSizes;

    private byte[] entryFlags;

    private byte[] dataBlob;

    private String assetBasePath;

    public DatArchiveReader(String assetBasePath) {
        this.assetBasePath = assetBasePath;
        if (!this.assetBasePath.endsWith("/")) {
            this.assetBasePath += "/";
        }
        String datFileName = this.assetBasePath.substring(0, this.assetBasePath.length() - 1) + ".dat";
        for (String candidatePath : new String[]{datFileName, this.assetBasePath + datFileName}) {
            InputStream inputStream = openAssetStream(candidatePath);
            if (inputStream != null) {
                try {
                    parseArchiveHeader(inputStream);
                    return;
                } catch (java.io.IOException e) {
                    throw new RuntimeException(e);
                } finally {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        } catch (Exception e) {
                        }
                    }
                }
            }
        }
    }

    public DatArchiveReader(byte[] archiveBytes) {
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(archiveBytes);
        try {
            parseArchiveHeader(byteArrayInputStream);
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                byteArrayInputStream.close();
            } catch (Exception e) {
            }
        }
    }

    private void parseArchiveHeader(InputStream inputStream) throws java.io.IOException {
        BinaryStreamUtil.readInt32Be(inputStream);
        int dataBlobSize = BinaryStreamUtil.readInt32Be(inputStream);
        int entryCount = BinaryStreamUtil.readInt32Be(inputStream);
        this.entryNames = new String[entryCount];
        this.entryDataOffsets = new int[entryCount];
        this.entryStoredSizes = new int[entryCount];
        this.entryFlags = new byte[entryCount];
        for (int nameIndex = 0; nameIndex < entryCount; nameIndex++) {
            this.entryNames[nameIndex] = new String(BinaryStreamUtil.readFully(inputStream, BinaryStreamUtil.readInt32Be(inputStream)));
        }
        for (int offsetIndex = 0; offsetIndex < entryCount; offsetIndex++) {
            this.entryDataOffsets[offsetIndex] = BinaryStreamUtil.readInt32Be(inputStream);
        }
        for (int sizeIndex = 0; sizeIndex < entryCount; sizeIndex++) {
            this.entryStoredSizes[sizeIndex] = BinaryStreamUtil.readInt32Be(inputStream);
        }
        this.entryFlags = BinaryStreamUtil.readFully(inputStream, this.entryFlags.length);
        this.dataBlob = BinaryStreamUtil.readFully(inputStream, dataBlobSize);
    }

    private int findEntryIndex(String assetName) {
        if (assetName == null || this.entryNames == null) {
            return -1;
        }
        for (String candidatePath : AssetReader.buildAssetCandidatePaths(IkarBootConfig.normalizeAssetExtension(assetName.trim()))) {
            for (int entryIndex = 0; entryIndex < this.entryNames.length; entryIndex++) {
                if (candidatePath.equalsIgnoreCase(this.entryNames[entryIndex])) {
                    return entryIndex;
                }
            }
        }
        return -1;
    }

    private InputStream openAssetStream(String assetPath) {
        String normalizedPath = IkarBootConfig.normalizeAssetExtension(assetPath);
        try {
            return normalizedPath.startsWith("/") ? getClass().getResourceAsStream(normalizedPath) : AssetReader.openAssetAsStream(normalizedPath);
        } catch (Exception e) {
            return null;
        }
    }

    private boolean assetExistsOnDisk(String assetPath) {
        String normalizedPath = IkarBootConfig.normalizeAssetExtension(assetPath);
        if (!normalizedPath.startsWith("/")) {
            try {
                return AssetReader.assetExists(normalizedPath);
            } catch (Exception e) {
                return false;
            }
        }
        try (InputStream resourceStream = getClass().getResourceAsStream(normalizedPath)) {
            return resourceStream != null;
        } catch (Exception ignored) {
            return false;
        }
    }

    public final InputStream openEntryStream(String entryName) {
        InputStream passthroughStream;
        if (this.assetBasePath != null && (passthroughStream = openAssetStream(this.assetBasePath + entryName)) != null) {
            return passthroughStream;
        }
        int entryIndex = findEntryIndex(entryName);
        if (entryIndex == -1) {
            return null;
        }
        int payloadSize = ((this.dataBlob[this.entryDataOffsets[entryIndex] + 0] & 255) << 24) | ((this.dataBlob[this.entryDataOffsets[entryIndex] + 1] & 255) << 16) | ((this.dataBlob[this.entryDataOffsets[entryIndex] + 2] & 255) << 8) | ((this.dataBlob[this.entryDataOffsets[entryIndex] + 3] & 255) << 0);
        byte[] entryBytes = new byte[payloadSize];
        System.arraycopy(this.dataBlob, this.entryDataOffsets[entryIndex] + 4, entryBytes, 0, payloadSize);
        if ((this.entryFlags[entryIndex] & 1) == 0 || this.entryStoredSizes[entryIndex] <= 0) {
            return new ByteArrayInputStream(entryBytes);
        }
        throw new RuntimeException("JarInflater.getInputStream() does not support compression");
    }

    public final void releaseArchiveBuffers() {
        this.dataBlob = null;
        this.entryFlags = null;
        this.entryStoredSizes = null;
        this.entryDataOffsets = null;
        this.entryNames = null;
        this.assetBasePath = null;
    }

    public final String getAssetBasePath() {
        return this.assetBasePath;
    }

    public final boolean entryExists(String entryName) {
        return this.assetBasePath != null ? assetExistsOnDisk(this.assetBasePath + entryName) : findEntryIndex(entryName) != -1;
    }

    public final byte[] readEntryBytes(String entryName) {
        long entryByteLength;
        InputStream entryStream;
        byte[] passthroughBytes;
        byte[] fallbackBytes;
        if (this.assetBasePath != null && (passthroughBytes = GameAssetLoader.readAssetBytes(this.assetBasePath + entryName)) != null) {
            return passthroughBytes;
        }
        if (this.assetBasePath == null || (fallbackBytes = GameAssetLoader.readAssetBytes(this.assetBasePath + entryName)) == null) {
            int entryIndex = findEntryIndex(entryName);
            entryByteLength = entryIndex == -1 ? -1L : this.entryStoredSizes[entryIndex];
        } else {
            entryByteLength = fallbackBytes.length;
        }
        if (((int) entryByteLength) == -1 || (entryStream = openEntryStream(entryName)) == null) {
            return null;
        }
        try (InputStream stream = entryStream;
             ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
            byte[] readBuffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = stream.read(readBuffer)) >= 0) {
                byteArrayOutputStream.write(readBuffer, 0, bytesRead);
            }
            return byteArrayOutputStream.toByteArray();
        } catch (java.io.IOException ioError) {
            throw new RuntimeException(ioError);
        }
    }
}
