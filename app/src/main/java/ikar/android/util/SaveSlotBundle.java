package ikar.android.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Typed save-game blob — nested {@link SaveSlotBundle} slots plus int/long/string/byte arrays.
 * Wire format via {@link BinaryStreamUtil}; used by {@link runtime.GameRuntime#activeSaveSlot}.
 */
public final class SaveSlotBundle {

    public enum SaveSlotFieldKind {
        NESTED(0),
        INT(1),
        LONG(2),
        STRING(3),
        BLOB(4);

        public final int id;

        SaveSlotFieldKind(int id) {
            this.id = id;
        }

        public boolean matches(int fieldKind) {
            return this.id == fieldKind;
        }

        public static SaveSlotFieldKind fromId(int id) {
            for (SaveSlotFieldKind kind : values()) {
                if (kind.id == id) {
                    return kind;
                }
            }
            return null;
        }
    }

    public SaveSlotBundle[] nestedSaveSlots;

    public int[] saveSlotIntFields;

    public long[] saveSlotLongFields;

    public String[] saveSlotStringFields;

    public byte[][] saveBlobChunks;

    public SaveSlotBundle() {
    }

    private SaveSlotBundle(SaveSlotBundle source) {
        if (source == null) {
            return;
        }
        copyIntFields(source.saveSlotIntFields);
        copyLongFields(source.saveSlotLongFields);
        copyStringFields(source.saveSlotStringFields);
        copyBlobChunks(source.saveBlobChunks);
        copyNestedSlots(source.nestedSaveSlots);
    }

    public SaveSlotBundle(SaveSlotBundle[] nestedSlots, int[] intFields, long[] longFields, String[] stringFields, byte[][] blobChunks) {
        copyIntFields(intFields);
        copyLongFields(longFields);
        copyStringFields(stringFields);
        copyBlobChunks(blobChunks);
        copyNestedSlots(nestedSlots);
    }

    private void deserializeFromStream(InputStream inputStream) throws java.io.IOException {
        int sectionCount = BinaryStreamUtil.readInt32Be(inputStream);
        for (int sectionIndex = 0; sectionIndex < sectionCount; sectionIndex++) {
            int fieldKind = BinaryStreamUtil.readInt32Be(inputStream);
            int fieldCount = BinaryStreamUtil.readInt32Be(inputStream);
            if (SaveSlotFieldKind.NESTED.matches(fieldKind)) {
                if (this.nestedSaveSlots == null) {
                    this.nestedSaveSlots = new SaveSlotBundle[fieldCount];
                }
                for (int nestedIndex = 0; nestedIndex < fieldCount; nestedIndex++) {
                    SaveSlotBundle nested = new SaveSlotBundle(this.nestedSaveSlots[nestedIndex]);
                    nested.loadFromBytes(BinaryStreamUtil.readLengthPrefixedBytes(inputStream));
                    if (nestedIndex >= 0 && nestedIndex < this.nestedSaveSlots.length) {
                        this.nestedSaveSlots[nestedIndex] = nested;
                    }
                }
            } else if (SaveSlotFieldKind.INT.matches(fieldKind)) {
                if (this.saveSlotIntFields == null) {
                    this.saveSlotIntFields = new int[fieldCount];
                }
                for (int intIndex = 0; intIndex < fieldCount; intIndex++) {
                    int intValue = BinaryStreamUtil.readInt32Be(inputStream);
                    if (intIndex >= 0 && intIndex < this.saveSlotIntFields.length) {
                        this.saveSlotIntFields[intIndex] = intValue;
                    }
                }
            } else if (SaveSlotFieldKind.LONG.matches(fieldKind)) {
                if (this.saveSlotLongFields == null) {
                    this.saveSlotLongFields = new long[fieldCount];
                }
                for (int longIndex = 0; longIndex < fieldCount; longIndex++) {
                    long slotLong = LongBytesUtil.readInt64Be(BinaryStreamUtil.readFully(inputStream, 8));
                    if (longIndex >= 0 && longIndex < this.saveSlotLongFields.length) {
                        this.saveSlotLongFields[longIndex] = slotLong;
                    }
                }
            } else if (SaveSlotFieldKind.STRING.matches(fieldKind)) {
                if (this.saveSlotStringFields == null) {
                    this.saveSlotStringFields = new String[fieldCount];
                }
                for (int stringIndex = 0; stringIndex < fieldCount; stringIndex++) {
                    byte[] stringBytes = BinaryStreamUtil.readLengthPrefixedBytes(inputStream);
                    if (stringIndex >= 0 && stringIndex < this.saveSlotStringFields.length) {
                        this.saveSlotStringFields[stringIndex] = IkarStringUtil.decodeBytesAutoCharset(stringBytes);
                    }
                }
            } else if (SaveSlotFieldKind.BLOB.matches(fieldKind)) {
                if (this.saveBlobChunks == null) {
                    this.saveBlobChunks = new byte[fieldCount][];
                }
                for (int blobIndex = 0; blobIndex < fieldCount; blobIndex++) {
                    byte[] blobBytes = BinaryStreamUtil.readLengthPrefixedBytes(inputStream);
                    if (blobIndex >= 0 && blobIndex < this.saveBlobChunks.length) {
                        this.saveBlobChunks[blobIndex] = blobBytes;
                    }
                }
            }
        }
    }

    private int fieldCountForKind(SaveSlotFieldKind kind) {
        switch (kind) {
            case NESTED:
                return this.nestedSaveSlots == null ? 0 : this.nestedSaveSlots.length;
            case INT:
                return this.saveSlotIntFields == null ? 0 : this.saveSlotIntFields.length;
            case LONG:
                return this.saveSlotLongFields == null ? 0 : this.saveSlotLongFields.length;
            case STRING:
                return this.saveSlotStringFields == null ? 0 : this.saveSlotStringFields.length;
            case BLOB:
                return this.saveBlobChunks == null ? 0 : this.saveBlobChunks.length;
            default:
                return 0;
        }
    }

    private void serializeToStream(OutputStream outputStream) throws java.io.IOException {
        SaveSlotFieldKind[] fieldKinds = SaveSlotFieldKind.values();
        BinaryStreamUtil.writeInt32Be(outputStream, fieldKinds.length);
        for (SaveSlotFieldKind fieldKind : fieldKinds) {
            BinaryStreamUtil.writeInt32Be(outputStream, fieldKind.id);
            BinaryStreamUtil.writeInt32Be(outputStream, fieldCountForKind(fieldKind));
            switch (fieldKind) {
                case NESTED:
                    if (this.nestedSaveSlots != null) {
                        for (SaveSlotBundle nestedSlot : this.nestedSaveSlots) {
                            BinaryStreamUtil.writeByteArray(outputStream, nestedSlot.toBytes(), true);
                        }
                    }
                    break;
                case INT:
                    if (this.saveSlotIntFields != null) {
                        for (int intValue : this.saveSlotIntFields) {
                            BinaryStreamUtil.writeInt32Be(outputStream, intValue);
                        }
                    }
                    break;
                case LONG:
                    if (this.saveSlotLongFields != null) {
                        for (long longValue : this.saveSlotLongFields) {
                            BinaryStreamUtil.writeInt64Be(outputStream, longValue);
                        }
                    }
                    break;
                case STRING:
                    if (this.saveSlotStringFields != null) {
                        for (String stringValue : this.saveSlotStringFields) {
                            BinaryStreamUtil.writeByteArray(outputStream, stringValue.getBytes(), true);
                        }
                    }
                    break;
                case BLOB:
                    if (this.saveBlobChunks != null) {
                        for (byte[] blobChunk : this.saveBlobChunks) {
                            BinaryStreamUtil.writeByteArray(outputStream, blobChunk, true);
                        }
                    }
                    break;
                default:
                    break;
            }
        }
    }

    private void copyIntFields(int[] intFields) {
        this.saveSlotIntFields = null;
        if (intFields == null) {
            return;
        }
        this.saveSlotIntFields = new int[intFields.length];
        System.arraycopy(intFields, 0, this.saveSlotIntFields, 0, this.saveSlotIntFields.length);
    }

    private void copyLongFields(long[] longFields) {
        this.saveSlotLongFields = null;
        if (longFields == null) {
            return;
        }
        this.saveSlotLongFields = new long[longFields.length];
        System.arraycopy(longFields, 0, this.saveSlotLongFields, 0, this.saveSlotLongFields.length);
    }

    private void copyStringFields(String[] stringFields) {
        this.saveSlotStringFields = null;
        if (stringFields == null) {
            return;
        }
        this.saveSlotStringFields = new String[stringFields.length];
        System.arraycopy(stringFields, 0, this.saveSlotStringFields, 0, this.saveSlotStringFields.length);
    }

    private void copyNestedSlots(SaveSlotBundle[] nestedSlots) {
        this.nestedSaveSlots = null;
        if (nestedSlots == null) {
            return;
        }
        this.nestedSaveSlots = new SaveSlotBundle[nestedSlots.length];
        for (int i = 0; i < this.nestedSaveSlots.length; i++) {
            this.nestedSaveSlots[i] = new SaveSlotBundle(nestedSlots[i]);
        }
    }

    private void copyBlobChunks(byte[][] blobChunks) {
        this.saveBlobChunks = null;
        if (blobChunks == null) {
            return;
        }
        this.saveBlobChunks = new byte[blobChunks.length][];
        for (int i = 0; i < this.saveBlobChunks.length; i++) {
            this.saveBlobChunks[i] = new byte[blobChunks[i].length];
            System.arraycopy(blobChunks[i], 0, this.saveBlobChunks[i], 0, this.saveBlobChunks[i].length);
        }
    }

    public final void loadFromBytes(byte[] bytes) {
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bytes);
        try {
            deserializeFromStream(byteArrayInputStream);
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
            serializeToStream(byteArrayOutputStream);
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
