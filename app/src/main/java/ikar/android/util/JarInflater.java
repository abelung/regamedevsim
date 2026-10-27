package ikar.android.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import ikar.android.content.AssetReader;
import ikar.android.content.GameAssetLoader;
import ikar.android.boot.IkarBootConfig;

/**
 * Reads Ikar XOR-encrypted {@code .dat} archives (JarInflater format).
 * Layout: BE header + entry table + payload blob.
 */
public final class JarInflater {

    private String[] entryNames;

    private int[] dataOffsets;

    private int[] storedSizes;

    private byte[] entryFlags;

    private byte[] dataBlob;

    private String assetPathPrefix;

    public JarInflater(String assetPathPrefix) {
        this.assetPathPrefix = assetPathPrefix;
        if (!this.assetPathPrefix.endsWith("/")) {
            this.assetPathPrefix += "/";
        }
        String datAssetPath = this.assetPathPrefix.substring(0, this.assetPathPrefix.length() - 1) + ".dat";
        for (String candidatePath : new String[]{datAssetPath, this.assetPathPrefix + datAssetPath}) {
            InputStream assetInputStream = openRawAssetStream(candidatePath);
            if (assetInputStream != null) {
                try {
                    parseArchiveFromStream(assetInputStream);
                    return;
                } catch (java.io.IOException e) {
                    throw new RuntimeException(e);
                } finally {
                    try {
                        assetInputStream.close();
                    } catch (Exception e) {
                    }
                }
            }
        }
    }

    public JarInflater(byte[] archiveBytes) {
        ByteArrayInputStream archiveInputStream = new ByteArrayInputStream(archiveBytes);
        try {
            parseArchiveFromStream(archiveInputStream);
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                archiveInputStream.close();
            } catch (Exception e) {
            }
        }
    }

    private void parseArchiveFromStream(InputStream inputStream) throws java.io.IOException {
        BinaryStreamUtil.readInt32Be(inputStream);
        int dataBlobSize = BinaryStreamUtil.readInt32Be(inputStream);
        int entryCount = BinaryStreamUtil.readInt32Be(inputStream);
        this.entryNames = new String[entryCount];
        this.dataOffsets = new int[entryCount];
        this.storedSizes = new int[entryCount];
        this.entryFlags = new byte[entryCount];
        for (int nameIndex = 0; nameIndex < entryCount; nameIndex++) {
            this.entryNames[nameIndex] = new String(BinaryStreamUtil.readFully(inputStream, BinaryStreamUtil.readInt32Be(inputStream)));
        }
        for (int offsetIndex = 0; offsetIndex < entryCount; offsetIndex++) {
            this.dataOffsets[offsetIndex] = BinaryStreamUtil.readInt32Be(inputStream);
        }
        for (int sizeIndex = 0; sizeIndex < entryCount; sizeIndex++) {
            this.storedSizes[sizeIndex] = BinaryStreamUtil.readInt32Be(inputStream);
        }
        this.entryFlags = BinaryStreamUtil.readFully(inputStream, this.entryFlags.length);
        this.dataBlob = BinaryStreamUtil.readFully(inputStream, dataBlobSize);
    }

    private int findEntryIndex(String entryName) {
        if (entryName == null || this.entryNames == null) {
            return -1;
        }
        for (String candidatePath : AssetReader.buildAssetCandidatePaths(IkarBootConfig.normalizeAssetExtension(entryName.trim()))) {
            for (int entryIndex = 0; entryIndex < this.entryNames.length; entryIndex++) {
                if (candidatePath.equalsIgnoreCase(this.entryNames[entryIndex])) {
                    return entryIndex;
                }
            }
        }
        return -1;
    }

    private InputStream openRawAssetStream(String assetPath) {
        String normalizedPath = IkarBootConfig.normalizeAssetExtension(assetPath);
        try {
            return normalizedPath.startsWith("/") ? getClass().getResourceAsStream(normalizedPath) : AssetReader.openAssetAsStream(normalizedPath);
        } catch (Exception e) {
            return null;
        }
    }

    private boolean assetFileExists(String assetPath) {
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
        if (this.assetPathPrefix != null) {
            InputStream prefixedAssetStream = openRawAssetStream(this.assetPathPrefix + entryName);
            if (prefixedAssetStream != null) {
                return prefixedAssetStream;
            }
        }
        int entryIndex = findEntryIndex(entryName);
        if (entryIndex == -1) {
            return null;
        }
        int payloadOffset = this.dataOffsets[entryIndex];
        int payloadSize = ((this.dataBlob[payloadOffset + 0] & 255) << 24) | ((this.dataBlob[payloadOffset + 1] & 255) << 16) | ((this.dataBlob[payloadOffset + 2] & 255) << 8) | ((this.dataBlob[payloadOffset + 3] & 255) << 0);
        byte[] entryBytes = new byte[payloadSize];
        System.arraycopy(this.dataBlob, payloadOffset + 4, entryBytes, 0, payloadSize);
        if ((this.entryFlags[entryIndex] & 1) == 0 || this.storedSizes[entryIndex] <= 0) {
            return new ByteArrayInputStream(entryBytes);
        }
        throw new RuntimeException("JarInflater.openEntryStream() compression not supported");
    }

    public final void release() {
        this.dataBlob = null;
        this.entryFlags = null;
        this.storedSizes = null;
        this.dataOffsets = null;
        this.entryNames = null;
        this.assetPathPrefix = null;
    }

    public final String getAssetPathPrefix() {
        return this.assetPathPrefix;
    }

    public final boolean entryExists(String entryName) {
        return this.assetPathPrefix != null ? assetFileExists(this.assetPathPrefix + entryName) : findEntryIndex(entryName) != -1;
    }

    public final byte[] readEntryBytes(String entryName) {
        if (this.assetPathPrefix != null) {
            byte[] prefixedAssetBytes = GameAssetLoader.readAssetBytes(this.assetPathPrefix + entryName);
            if (prefixedAssetBytes != null) {
                return prefixedAssetBytes;
            }
        }
        int entryIndex = findEntryIndex(entryName);
        if (entryIndex == -1) {
            return null;
        }
        InputStream entryStream = openEntryStream(entryName);
        if (entryStream == null) {
            return null;
        }
        try (InputStream stream = entryStream;
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            byte[] readBuffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = stream.read(readBuffer)) >= 0) {
                outputStream.write(readBuffer, 0, bytesRead);
            }
            return outputStream.toByteArray();
        } catch (java.io.IOException ioError) {
            throw new RuntimeException(ioError);
        }
    }
}
