package ikar.android.nativebridge;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import ikar.android.util.BinaryStreamUtil;
import ikar.android.util.IkarStringUtil;

/**
 * Typed tree node serializer (nested nodes + int/long/string/blob field arrays).
 * Same wire layout as {@link ikar.android.util.SaveSlotBundle} (dex duplicate in {@code nativebridge}).
 */
public final class TypedFieldTree {

    public TypedFieldTree[] nestedNodes;

    public int[] intFields;

    public long[] longFields;

    public String[] stringFields;

    public byte[][] blobFields;

    public TypedFieldTree() {
    }

    private TypedFieldTree(TypedFieldTree source) {
        if (source == null) {
            return;
        }
        copyIntFields(source.intFields);
        copyLongFields(source.longFields);
        copyStringFields(source.stringFields);
        copyBlobFields(source.blobFields);
        copyNestedNodes(source.nestedNodes);
    }

    public TypedFieldTree(TypedFieldTree[] nestedNodes, int[] intFields, long[] longFields, String[] stringFields, byte[][] blobFields) {
        copyIntFields(intFields);
        copyLongFields(longFields);
        copyStringFields(stringFields);
        copyBlobFields(blobFields);
        copyNestedNodes(nestedNodes);
    }

    private void loadFromStream(InputStream inputStream) throws java.io.IOException {
        int sectionCount = BinaryStreamUtil.readInt32Be(inputStream);
        for (int sectionIndex = 0; sectionIndex < sectionCount; sectionIndex++) {
            int fieldKind = BinaryStreamUtil.readInt32Be(inputStream);
            int fieldCount = BinaryStreamUtil.readInt32Be(inputStream);
            if (fieldKind == 0) {
                if (this.nestedNodes == null) {
                    this.nestedNodes = new TypedFieldTree[fieldCount];
                }
                for (int nodeIndex = 0; nodeIndex < fieldCount; nodeIndex++) {
                    TypedFieldTree node = new TypedFieldTree(this.nestedNodes[nodeIndex]);
                    node.loadFromBytes(BinaryStreamUtil.readLengthPrefixedBytes(inputStream));
                    if (nodeIndex >= 0 && nodeIndex < this.nestedNodes.length) {
                        this.nestedNodes[nodeIndex] = node;
                    }
                }
            } else if (fieldKind == 1) {
                if (this.intFields == null) {
                    this.intFields = new int[fieldCount];
                }
                for (int intIndex = 0; intIndex < fieldCount; intIndex++) {
                    int value = BinaryStreamUtil.readInt32Be(inputStream);
                    if (intIndex >= 0 && intIndex < this.intFields.length) {
                        this.intFields[intIndex] = value;
                    }
                }
            } else if (fieldKind == 2) {
                if (this.longFields == null) {
                    this.longFields = new long[fieldCount];
                }
                for (int longIndex = 0; longIndex < fieldCount; longIndex++) {
                    long value = BinaryStreamUtil.readInt64Be(inputStream);
                    if (longIndex >= 0 && longIndex < this.longFields.length) {
                        this.longFields[longIndex] = value;
                    }
                }
            } else if (fieldKind == 3) {
                if (this.stringFields == null) {
                    this.stringFields = new String[fieldCount];
                }
                for (int stringIndex = 0; stringIndex < fieldCount; stringIndex++) {
                    byte[] stringBytes = BinaryStreamUtil.readLengthPrefixedBytes(inputStream);
                    if (stringIndex >= 0 && stringIndex < this.stringFields.length) {
                        this.stringFields[stringIndex] = IkarStringUtil.decodeBytesAutoCharset(stringBytes);
                    }
                }
            } else if (fieldKind == 4) {
                if (this.blobFields == null) {
                    this.blobFields = new byte[fieldCount][];
                }
                for (int blobIndex = 0; blobIndex < fieldCount; blobIndex++) {
                    byte[] blobBytes = BinaryStreamUtil.readLengthPrefixedBytes(inputStream);
                    if (blobIndex >= 0 && blobIndex < this.blobFields.length) {
                        this.blobFields[blobIndex] = blobBytes;
                    }
                }
            }
        }
    }

    private void writeToStream(OutputStream outputStream) throws java.io.IOException {
        BinaryStreamUtil.writeInt32Be(outputStream, 5);
        int fieldKind = 0;
        while (fieldKind < 5) {
            BinaryStreamUtil.writeInt32Be(outputStream, fieldKind);
            BinaryStreamUtil.writeInt32Be(outputStream, (fieldKind != 0 || this.nestedNodes == null) ? (fieldKind != 1 || this.intFields == null) ? (fieldKind != 2 || this.longFields == null) ? (fieldKind != 3 || this.stringFields == null) ? (fieldKind != 4 || this.blobFields == null) ? 0 : this.blobFields.length : this.stringFields.length : this.longFields.length : this.intFields.length : this.nestedNodes.length);
            if (fieldKind == 0) {
                if (this.nestedNodes != null) {
                    for (int nodeIndex = 0; nodeIndex < this.nestedNodes.length; nodeIndex++) {
                        BinaryStreamUtil.writeByteArray(outputStream, this.nestedNodes[nodeIndex].toBytes(), true);
                    }
                }
            } else if (fieldKind == 1) {
                if (this.intFields != null) {
                    for (int intIndex = 0; intIndex < this.intFields.length; intIndex++) {
                        BinaryStreamUtil.writeInt32Be(outputStream, this.intFields[intIndex]);
                    }
                }
            } else if (fieldKind == 2) {
                if (this.longFields != null) {
                    for (int longIndex = 0; longIndex < this.longFields.length; longIndex++) {
                        BinaryStreamUtil.writeInt64Be(outputStream, this.longFields[longIndex]);
                    }
                }
            } else if (fieldKind == 3) {
                if (this.stringFields != null) {
                    for (int stringIndex = 0; stringIndex < this.stringFields.length; stringIndex++) {
                        BinaryStreamUtil.writeByteArray(outputStream, this.stringFields[stringIndex].getBytes(), true);
                    }
                }
            } else if (fieldKind == 4 && this.blobFields != null) {
                for (int blobIndex = 0; blobIndex < this.blobFields.length; blobIndex++) {
                    BinaryStreamUtil.writeByteArray(outputStream, this.blobFields[blobIndex], true);
                }
            }
            fieldKind++;
        }
    }

    private void copyIntFields(int[] source) {
        this.intFields = null;
        if (source == null) {
            return;
        }
        this.intFields = new int[source.length];
        System.arraycopy(source, 0, this.intFields, 0, this.intFields.length);
    }

    private void copyLongFields(long[] source) {
        this.longFields = null;
        if (source == null) {
            return;
        }
        this.longFields = new long[source.length];
        System.arraycopy(source, 0, this.longFields, 0, this.longFields.length);
    }

    private void copyStringFields(String[] source) {
        this.stringFields = null;
        if (source == null) {
            return;
        }
        this.stringFields = new String[source.length];
        System.arraycopy(source, 0, this.stringFields, 0, this.stringFields.length);
    }

    private void copyNestedNodes(TypedFieldTree[] source) {
        this.nestedNodes = null;
        if (source == null) {
            return;
        }
        this.nestedNodes = new TypedFieldTree[source.length];
        for (int i = 0; i < this.nestedNodes.length; i++) {
            this.nestedNodes[i] = new TypedFieldTree(source[i]);
        }
    }

    private void copyBlobFields(byte[][] source) {
        this.blobFields = null;
        if (source == null) {
            return;
        }
        this.blobFields = new byte[source.length][];
        for (int i = 0; i < this.blobFields.length; i++) {
            this.blobFields[i] = new byte[source[i].length];
            System.arraycopy(source[i], 0, this.blobFields[i], 0, this.blobFields[i].length);
        }
    }

    public final void loadFromBytes(byte[] bytes) {
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bytes);
        try {
            loadFromStream(byteArrayInputStream);
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                byteArrayInputStream.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public final byte[] toBytes() {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try {
            writeToStream(byteArrayOutputStream);
            return byteArrayOutputStream.toByteArray();
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                byteArrayOutputStream.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
