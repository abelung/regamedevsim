package kui;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.util.Vector;
import ikar.android.content.GameAssetLoader;
import ikar.android.geom.GeomUtil;
import uilayer.UiLayerHost;
import ikar.android.util.ObjectList;
import ikar.android.util.BinaryStreamUtil;
import ikar.android.boot.IkarBootConfig;

/**
 * Bitmap / sprite-sheet handle — lazy PNG/GIF load, .seb atlas frames, LRU cache.
 * Used with {@link IkarCanvas#drawBitmap*} and {@link #createCanvas()}.
 */
public final class IkarBitmap {

    private static Bitmap chromaKeyScratchBitmap;

    private static int[] chromaKeyPixelScratch;

    protected static int totalPixelAreaCache;

    protected static int maxCachedBitmapCount;

    protected static int maxCachedPixelArea;

    protected byte cellHeight;

    protected int lastDrawTimestampMs;

    protected int chromaKeyColor;

    protected boolean chromaKeyEnabled;

    private int bitmapWidthPx;

    private int bitmapHeightPx;

    private int layoutScalePercent;

    protected Bitmap bitmap;

    protected String debugLabel;

    protected int logicWidth;

    protected int logicHeight;

    protected byte[] rawImageBytes;

    protected String assetPath;

    protected String paletteAssetPath;

    protected int cachedAlphaLevel;

    protected Bitmap alphaBlendBitmap;

    protected byte[] sharedFrameTable;

    protected short[] uniqueFrameTable;

    protected byte[] frameIndexTableCompact;

    protected short[] frameIndexTable;

    protected int atlasColumnCount;

    protected int atlasRowCount;

    protected int framesPerCell;

    protected byte[] atlasCellLookupTable;

    protected short[] atlasExtendedCellTable;

    protected IkarBitmap[] subBitmapSheets;

    protected byte cellWidth;

    protected static ObjectList loadedBitmapLruList = new ObjectList();

    protected static Vector<IkarBitmap> alphaBlendBitmapCache = new Vector<>();

    private static boolean enableOomRecovery = true;

    private static int[] frameRectScratch7 = new int[7];

    private static int[] atlasCellRectScratch4 = new int[4];

    private static int[] gifPaletteOffsetScratch = new int[2];

    private static int[] imageDimensionsScratch2 = new int[2];

    private IkarBitmap(Bitmap bitmap) {
        this.bitmap = null;
        this.debugLabel = "";
        this.bitmap = bitmap;
        this.logicWidth = bitmap.getWidth();
        this.logicHeight = bitmap.getHeight();
        this.layoutScalePercent = 100;
    }

    public IkarBitmap(String assetPath, String paletteAssetPath) {
        this.bitmap = null;
        this.debugLabel = "";
        this.assetPath = assetPath;
        this.logicWidth = 240;
        this.logicHeight = 240;
        this.layoutScalePercent = 100;
        this.paletteAssetPath = paletteAssetPath;
    }

    public IkarBitmap(byte[] rawImageBytes) {
        this.bitmap = null;
        this.debugLabel = "";
        int[] imageDimensions = parseImageDimensions(rawImageBytes);
        this.rawImageBytes = rawImageBytes;
        this.logicWidth = imageDimensions[0];
        this.logicHeight = imageDimensions[1];
        this.layoutScalePercent = 100;
    }

    public static IkarBitmap createRgb565Scaled(int width, int height) {
        return createBitmap(width, height, true, Bitmap.Config.RGB_565);
    }

    public static IkarBitmap createBitmap(int width, int height, boolean scaleToLayout, Bitmap.Config config) {
        int layoutScalePercent = scaleToLayout ? IApplication.getInstance().getLayoutScalePercent() : 100;
        int recoveryStage = 0;
        while (true) {
            int stage = recoveryStage;
            try {
                IkarBitmap bitmapSheet = new IkarBitmap(Bitmap.createBitmap((width * layoutScalePercent) / 100, (height * layoutScalePercent) / 100, config));
                bitmapSheet.bitmapWidthPx = bitmapSheet.logicWidth;
                bitmapSheet.bitmapHeightPx = bitmapSheet.logicHeight;
                bitmapSheet.layoutScalePercent = layoutScalePercent;
                bitmapSheet.logicWidth = width;
                bitmapSheet.logicHeight = height;
                return bitmapSheet;
            } catch (OutOfMemoryError e) {
                handleOutOfMemory(stage, e);
                recoveryStage = stage + 1;
            }
        }
    }

    public static IkarBitmap decodeFromBytes(byte[] imageBytes) {
        return decodeBitmapFromBytes(imageBytes);
    }

    private static void handleOutOfMemory(int recoveryStage, OutOfMemoryError outOfMemoryError) {
        UiLayerHost uiLayerHost = IkarSurfaceView.getInstance().getUiLayerCoordinator();
        if (enableOomRecovery) {
            if (recoveryStage != 0) {
                if (recoveryStage == 1) {
                    if (uiLayerHost != null) {
                        uiLayerHost.disposeRotationBuffers();
                    }
                } else if (recoveryStage == 2) {
                    for (int cacheIndex = alphaBlendBitmapCache.size() - 1; cacheIndex >= 0; cacheIndex--) {
                        IkarBitmap cachedBitmap = alphaBlendBitmapCache.elementAt(cacheIndex);
                        if (cachedBitmap.alphaBlendBitmap != null) {
                            cachedBitmap.alphaBlendBitmap.recycle();
                        }
                        cachedBitmap.alphaBlendBitmap = null;
                        alphaBlendBitmapCache.removeElementAt(cacheIndex);
                    }
                } else if (recoveryStage >= 3) {
                    throw outOfMemoryError;
                }
            }
        } else if (recoveryStage != 0 && recoveryStage >= 3) {
            throw outOfMemoryError;
        }
        System.gc();
    }

    private void parseAtlasStream(InputStream inputStream, IkarBitmap[] bitmapSheets) throws java.io.IOException {
        short s;
        short s2;
        short s3;
        short s4;
        this.subBitmapSheets = bitmapSheets;
        this.atlasCellLookupTable = null;
        Vector sharedInlineFrameKeys = new Vector();
        Vector uniqueFrameRectSources = new Vector();
        this.cellWidth = BinaryStreamUtil.readUInt8(inputStream);
        if (this.cellWidth == -1) {
            this.cellHeight = (byte) -1;
            this.framesPerCell = 1;
            int atlasCellCount = BinaryStreamUtil.readUInt8(inputStream);
            short[][] cellFrameData = new short[atlasCellCount][];
            this.atlasCellLookupTable = new byte[atlasCellCount * 4];
            Vector extendedCellRects = null;
            int cellIndex = 0;
            while (true) {
                int atlasCellIndex = cellIndex;
                if (atlasCellIndex >= cellFrameData.length) {
                    break;
                }
                byte frameCountInCell = BinaryStreamUtil.readUInt8(inputStream);
                boolean usesExtendedCellRect = false;
                short[] cellRect = new short[4];
                for (int rectComponentIndex = 0; rectComponentIndex < cellRect.length; rectComponentIndex++) {
                    cellRect[rectComponentIndex] = (short) (BinaryStreamUtil.readUInt8(inputStream) & 255);
                    if (cellRect[rectComponentIndex] > 255) {
                        usesExtendedCellRect = true;
                    }
                }
                if (usesExtendedCellRect || cellRect[0] == 255) {
                    Vector extendedRects = extendedCellRects == null ? new Vector() : extendedCellRects;
                    extendedRects.addElement(cellRect);
                    this.atlasCellLookupTable[(atlasCellIndex * 4) + 0] = -1;
                    this.atlasCellLookupTable[(atlasCellIndex * 4) + 1] = (byte) (extendedRects.size() - 1);
                    extendedCellRects = extendedRects;
                } else {
                    for (int rectComponentIndex2 = 0; rectComponentIndex2 < cellRect.length; rectComponentIndex2++) {
                        this.atlasCellLookupTable[(atlasCellIndex * 4) + rectComponentIndex2] = (byte) cellRect[rectComponentIndex2];
                    }
                }
                cellFrameData[atlasCellIndex] = new short[frameCountInCell * 7];
                for (int frameDataIndex = 0; frameDataIndex < cellFrameData[atlasCellIndex].length; frameDataIndex++) {
                    cellFrameData[atlasCellIndex][frameDataIndex] = BinaryStreamUtil.readUInt16Be(inputStream);
                }
                if (this.framesPerCell < frameCountInCell) {
                    this.framesPerCell = frameCountInCell;
                }
                cellIndex = atlasCellIndex + 1;
            }
            if (extendedCellRects != null) {
                this.atlasExtendedCellTable = new short[extendedCellRects.size() * 4];
                int extendedRectIndex = 0;
                while (true) {
                    int extRectIndex = extendedRectIndex;
                    if (extRectIndex >= extendedCellRects.size()) {
                        break;
                    }
                    System.arraycopy((short[]) extendedCellRects.elementAt(extRectIndex), 0, this.atlasExtendedCellTable, extRectIndex * 4, 4);
                    extendedRectIndex = extRectIndex + 1;
                }
            }
            this.frameIndexTable = new short[cellFrameData.length * this.framesPerCell];
            s = 0;
            int cellFrameIndex = 0;
            while (cellFrameIndex < cellFrameData.length) {
                short[] frameData = cellFrameData[cellFrameIndex];
                for (int frameSlotIndex = 0; frameSlotIndex < this.framesPerCell; frameSlotIndex++) {
                    this.frameIndexTable[(this.framesPerCell * cellFrameIndex) + frameSlotIndex] = -1;
                }
                int frameDataOffset = 0;
                short maxFrameTableIndex = s;
                int frameIndexInCell = 0;
                while (frameDataOffset < frameData.length) {
                    byte[] inlineFrameKey = new byte[7];
                    for (int keyByteIndex = 0; keyByteIndex < 7; keyByteIndex++) {
                        inlineFrameKey[keyByteIndex] = (byte) frameData[frameDataOffset + keyByteIndex];
                    }
                    if (inlineFrameKey[0] == frameData[frameDataOffset + 0] && (inlineFrameKey[1] & 255) == frameData[frameDataOffset + 1] && (inlineFrameKey[2] & 255) == frameData[frameDataOffset + 2] && (inlineFrameKey[3] & 255) == frameData[frameDataOffset + 3] && (inlineFrameKey[4] & 255) == frameData[frameDataOffset + 4] && (inlineFrameKey[5] & 255) == frameData[frameDataOffset + 5] && (inlineFrameKey[6] & 255) == frameData[frameDataOffset + 6]) {
                        sharedInlineFrameKeys.addElement(inlineFrameKey);
                        s3 = (short) (sharedInlineFrameKeys.size() - 1);
                        if (maxFrameTableIndex < s3) {
                            s4 = s3;
                        } else {
                            s3 = maxFrameTableIndex;
                            s4 = s3;
                        }
                    } else {
                        uniqueFrameRectSources.addElement(frameData);
                        short size = (short) (uniqueFrameRectSources.size() - 1);
                        if (maxFrameTableIndex < size) {
                            maxFrameTableIndex = size;
                        }
                        short s6 = (short) (size | 32768);
                        s3 = maxFrameTableIndex;
                        s4 = s6;
                    }
                    this.frameIndexTable[(this.framesPerCell * cellFrameIndex) + frameIndexInCell] = s4;
                    frameDataOffset += 7;
                    frameIndexInCell++;
                    maxFrameTableIndex = s3;
                }
                cellFrameData[cellFrameIndex] = null;
                cellFrameIndex++;
                s = maxFrameTableIndex;
            }
        } else {
            this.cellHeight = BinaryStreamUtil.readUInt8(inputStream);
            this.atlasColumnCount = BinaryStreamUtil.readUInt8(inputStream);
            this.atlasRowCount = BinaryStreamUtil.readUInt8(inputStream);
            this.framesPerCell = 1;
            short[][][] gridCellFrameData = (short[][][]) Array.newInstance((Class<?>) short[].class, this.atlasRowCount, this.atlasColumnCount);
            for (int rowIndex = 0; rowIndex < gridCellFrameData.length; rowIndex++) {
                for (int columnIndex = 0; columnIndex < gridCellFrameData[rowIndex].length; columnIndex++) {
                    byte frameCountInCell = BinaryStreamUtil.readUInt8(inputStream);
                    gridCellFrameData[rowIndex][columnIndex] = new short[frameCountInCell * 7];
                    short[] cellFrameData = gridCellFrameData[rowIndex][columnIndex];
                    for (int frameDataIndex = 0; frameDataIndex < cellFrameData.length; frameDataIndex++) {
                        cellFrameData[frameDataIndex] = BinaryStreamUtil.readUInt16Be(inputStream);
                    }
                    if (this.framesPerCell < frameCountInCell) {
                        this.framesPerCell = frameCountInCell;
                    }
                }
            }
            this.frameIndexTable = new short[this.atlasColumnCount * this.atlasRowCount * this.framesPerCell];
            short maxFrameTableIndex = 0;
            for (int rowIndex = 0; rowIndex < gridCellFrameData.length; rowIndex++) {
                int columnIndex = 0;
                while (columnIndex < gridCellFrameData[rowIndex].length) {
                    short[] frameData = gridCellFrameData[rowIndex][columnIndex];
                    for (int frameSlotIndex = 0; frameSlotIndex < this.framesPerCell; frameSlotIndex++) {
                        this.frameIndexTable[(((this.atlasColumnCount * rowIndex) + columnIndex) * this.framesPerCell) + frameSlotIndex] = -1;
                    }
                    int frameDataOffset = 0;
                    short cellMaxFrameIndex = maxFrameTableIndex;
                    int frameIndexInCell = 0;
                    while (frameDataOffset < frameData.length) {
                        byte[] inlineFrameKey = new byte[7];
                        for (int keyByteIndex = 0; keyByteIndex < 7; keyByteIndex++) {
                            inlineFrameKey[keyByteIndex] = (byte) frameData[frameDataOffset + keyByteIndex];
                        }
                        if (inlineFrameKey[0] == frameData[frameDataOffset + 0] && (inlineFrameKey[1] & 255) == frameData[frameDataOffset + 1] && (inlineFrameKey[2] & 255) == frameData[frameDataOffset + 2] && (inlineFrameKey[3] & 255) == frameData[frameDataOffset + 3] && (inlineFrameKey[4] & 255) == frameData[frameDataOffset + 4] && (inlineFrameKey[5] & 255) == frameData[frameDataOffset + 5] && (inlineFrameKey[6] & 255) == frameData[frameDataOffset + 6]) {
                            sharedInlineFrameKeys.addElement(inlineFrameKey);
                            s2 = (short) (sharedInlineFrameKeys.size() - 1);
                            if (cellMaxFrameIndex < s2) {
                                cellMaxFrameIndex = s2;
                            }
                        } else {
                            uniqueFrameRectSources.addElement(frameData);
                            short uniqueRectIndex = (short) (uniqueFrameRectSources.size() - 1);
                            if (cellMaxFrameIndex < uniqueRectIndex) {
                                cellMaxFrameIndex = uniqueRectIndex;
                            }
                            s2 = (short) (uniqueRectIndex | 32768);
                        }
                        this.frameIndexTable[(((this.atlasColumnCount * rowIndex) + columnIndex) * this.framesPerCell) + frameIndexInCell] = s2;
                        frameDataOffset += 7;
                        frameIndexInCell++;
                    }
                    gridCellFrameData[rowIndex][columnIndex] = null;
                    columnIndex++;
                    maxFrameTableIndex = cellMaxFrameIndex;
                }
            }
            s = maxFrameTableIndex;
        }
        if (s < 127) {
            this.frameIndexTableCompact = new byte[this.frameIndexTable.length];
            for (int frameTableIndex = 0; frameTableIndex < this.frameIndexTableCompact.length; frameTableIndex++) {
                if (this.frameIndexTable[frameTableIndex] == -1) {
                    this.frameIndexTableCompact[frameTableIndex] = -1;
                } else {
                    this.frameIndexTableCompact[frameTableIndex] = (byte) (this.frameIndexTable[frameTableIndex] & 127);
                    if ((this.frameIndexTable[frameTableIndex] & 32768) != 0) {
                        byte[] compactTable = this.frameIndexTableCompact;
                        compactTable[frameTableIndex] = (byte) (compactTable[frameTableIndex] | 128);
                    }
                }
            }
            this.frameIndexTable = null;
        }
        if (sharedInlineFrameKeys.size() > 0) {
            this.sharedFrameTable = new byte[sharedInlineFrameKeys.size() * 7];
            for (int sharedKeyIndex = 0; sharedKeyIndex < sharedInlineFrameKeys.size(); sharedKeyIndex++) {
                System.arraycopy((byte[]) sharedInlineFrameKeys.elementAt(sharedKeyIndex), 0, this.sharedFrameTable, sharedKeyIndex * 7, 7);
            }
        }
        if (uniqueFrameRectSources.size() <= 0) {
            return;
        }
        this.uniqueFrameTable = new short[uniqueFrameRectSources.size() * 7];
        for (int uniqueRectIndex = 0; uniqueRectIndex < uniqueFrameRectSources.size(); uniqueRectIndex++) {
            System.arraycopy((short[]) uniqueFrameRectSources.elementAt(uniqueRectIndex), 0, this.uniqueFrameTable, uniqueRectIndex * 7, 7);
        }
    }

    public static void setEnableOomRecovery(boolean enableOomRecovery) {
        IkarBitmap.enableOomRecovery = enableOomRecovery;
    }

    public static byte[] mergeGifPaletteIntoImage(byte[] gifBytes, byte[] paletteBytes) {
        int[] paletteOffsetAndSize = null;
        int scanOffset = 13;
        if (paletteBytes != null && gifBytes != null) {
            int paletteColorCount = paletteBytes.length / 3;
            if (gifBytes.length >= 4 && gifBytes[0] == 71 && gifBytes[1] == 73 && gifBytes[2] == 70) {
                byte logicalScreenDescriptor = gifBytes[10];
                if (((logicalScreenDescriptor >> 7) & 1) != 1) {
                    while (true) {
                        if (scanOffset < gifBytes.length) {
                            byte blockMarker = gifBytes[scanOffset];
                            if (blockMarker != 44) {
                                if (blockMarker != 33) {
                                    break;
                                }
                                scanOffset += gifBytes[scanOffset + 2] + 3;
                                if (gifBytes[scanOffset] == 0) {
                                    scanOffset++;
                                }
                            } else {
                                byte imageDescriptor = gifBytes[scanOffset + 9];
                                if (((imageDescriptor >> 7) & 1) == 1) {
                                    gifPaletteOffsetScratch[0] = scanOffset + 10;
                                    gifPaletteOffsetScratch[1] = GeomUtil.nextPowerOfTwo((imageDescriptor & 7) + 1);
                                    paletteOffsetAndSize = gifPaletteOffsetScratch;
                                }
                            }
                        } else {
                            break;
                        }
                    }
                } else {
                    gifPaletteOffsetScratch[0] = 13;
                    gifPaletteOffsetScratch[1] = GeomUtil.nextPowerOfTwo((logicalScreenDescriptor & 7) + 1);
                    paletteOffsetAndSize = gifPaletteOffsetScratch;
                }
                if (paletteOffsetAndSize != null) {
                    int colorsToCopy = paletteColorCount > paletteBytes.length / 3 ? paletteBytes.length / 3 : paletteColorCount;
                    if (colorsToCopy > paletteOffsetAndSize[1]) {
                        colorsToCopy = paletteOffsetAndSize[1];
                    }
                    System.arraycopy(paletteBytes, 0, gifBytes, paletteOffsetAndSize[0], colorsToCopy * 3);
                }
            }
        }
        return gifBytes;
    }

    public static IkarBitmap createRgb565Unscaled(int width, int height) {
        return createBitmap(width, height, false, Bitmap.Config.RGB_565);
    }

    public static IkarBitmap decodeBitmapFromBytes(byte[] imageBytes) {
        int recoveryStage = 0;
        while (true) {
            try {
                return new IkarBitmap(BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length));
            } catch (OutOfMemoryError e) {
                handleOutOfMemory(recoveryStage, e);
                recoveryStage++;
            }
        }
    }

    private int[] readFrameRectFromTable(int tableKind, int frameIndex) {
        int tableOffset = frameIndex * 7;
        int[] frameRect = frameRectScratch7;
        if (tableKind == 0) {
            frameRect[0] = this.sharedFrameTable[tableOffset + 0];
            frameRect[1] = this.sharedFrameTable[tableOffset + 1] & 255;
            frameRect[2] = this.sharedFrameTable[tableOffset + 2] & 255;
            frameRect[3] = this.sharedFrameTable[tableOffset + 3] & 255;
            frameRect[4] = this.sharedFrameTable[tableOffset + 4] & 255;
            frameRect[5] = this.sharedFrameTable[tableOffset + 5] & 255;
            frameRect[6] = this.sharedFrameTable[tableOffset + 6] & 255;
        } else {
            frameRect[0] = this.uniqueFrameTable[tableOffset + 0];
            frameRect[1] = this.uniqueFrameTable[tableOffset + 1];
            frameRect[2] = this.uniqueFrameTable[tableOffset + 2];
            frameRect[3] = this.uniqueFrameTable[tableOffset + 3];
            frameRect[4] = this.uniqueFrameTable[tableOffset + 4];
            frameRect[5] = this.uniqueFrameTable[tableOffset + 5];
            frameRect[6] = this.uniqueFrameTable[tableOffset + 6];
        }
        return frameRect;
    }

    private static int[] parseImageDimensions(byte[] imageBytes) {
        int segmentOffset;
        int scanOffset = 2;
        int[] dimensions = imageDimensionsScratch2;
        dimensions[1] = 0;
        dimensions[0] = 0;
        if (imageBytes.length >= 3 && imageBytes[0] == 71 && imageBytes[1] == 73 && imageBytes[2] == 70) {
            dimensions[0] = ((imageBytes[6] & 255) << 0) | ((imageBytes[7] & 255) << 8);
            dimensions[1] = ((imageBytes[8] & 255) << 0) | ((imageBytes[9] & 255) << 8);
        } else if (imageBytes.length >= 8 && (imageBytes[0] & 255) == 137 && imageBytes[1] == 80 && imageBytes[2] == 78 && imageBytes[3] == 71 && imageBytes[4] == 13 && imageBytes[5] == 10 && imageBytes[6] == 26 && imageBytes[7] == 10) {
            dimensions[0] = ((imageBytes[16] & 255) << 24) | ((imageBytes[17] & 255) << 16) | ((imageBytes[18] & 255) << 8) | ((imageBytes[19] & 255) << 0);
            dimensions[1] = ((imageBytes[20] & 255) << 24) | ((imageBytes[21] & 255) << 16) | ((imageBytes[22] & 255) << 8) | ((imageBytes[23] & 255) << 0);
        } else if (imageBytes.length >= 2 && (imageBytes[0] & 255) == 255 && imageBytes[1] == 216) {
            while (true) {
                int marker = (imageBytes[scanOffset + 0] << 8) | imageBytes[scanOffset + 1];
                segmentOffset = scanOffset + 2;
                int segmentLength = (imageBytes[segmentOffset + 0] << 8) | imageBytes[segmentOffset + 1];
                if (marker == 65472) {
                    break;
                }
                scanOffset = segmentOffset + segmentLength;
            }
            dimensions[1] = (imageBytes[segmentOffset + 3] << 8) | imageBytes[segmentOffset + 4];
            dimensions[0] = imageBytes[segmentOffset + 6] | (imageBytes[segmentOffset + 5] << 8);
        }
        return dimensions;
    }

    private void evictBitmapFromCache() {
        if (this.bitmap == null) {
            return;
        }
        if (this.rawImageBytes == null && this.assetPath == null) {
            return;
        }
        if (this.bitmap != null) {
            this.bitmap.recycle();
        }
        this.bitmap = null;
        if (this.alphaBlendBitmap != null) {
            this.alphaBlendBitmap.recycle();
        }
        this.alphaBlendBitmap = null;
        alphaBlendBitmapCache.removeElement(this);
        loadedBitmapLruList.remove(this);
        totalPixelAreaCache -= this.logicWidth * this.logicHeight;
    }

    public final Object getBitmapHandle() {
        return this.bitmap;
    }

    public final void setDebugLabel(String debugLabel) {
        this.debugLabel = debugLabel;
    }

    public final void loadAtlasMetadata(byte[] atlasBytes, IkarBitmap[] bitmapSheets) {
        ByteArrayInputStream byteArrayInputStream = null;
        try {
            byteArrayInputStream = new ByteArrayInputStream(atlasBytes);
            parseAtlasStream(byteArrayInputStream, bitmapSheets);
        } catch (Throwable ex) {
        } finally {
            if (byteArrayInputStream != null) {
                try {
                    byteArrayInputStream.close();
                } catch (Exception closeEx) {
                    closeEx.printStackTrace();
                }
            }
        }
    }

    public final int[] getAtlasCellRect(int cellIndex) {
        int lookupOffset = cellIndex * 4;
        int[] cellRect = atlasCellRectScratch4;
        if (this.atlasCellLookupTable[lookupOffset + 0] != -1) {
            cellRect[0] = this.atlasCellLookupTable[lookupOffset + 0] & 255;
            cellRect[1] = this.atlasCellLookupTable[lookupOffset + 1] & 255;
            cellRect[2] = this.atlasCellLookupTable[lookupOffset + 2] & 255;
            cellRect[3] = this.atlasCellLookupTable[lookupOffset + 3] & 255;
        } else {
            int extendedOffset = this.atlasCellLookupTable[lookupOffset + 1] * 4;
            cellRect[0] = this.atlasExtendedCellTable[extendedOffset + 0];
            cellRect[1] = this.atlasExtendedCellTable[extendedOffset + 1];
            cellRect[2] = this.atlasExtendedCellTable[extendedOffset + 2];
            cellRect[3] = this.atlasExtendedCellTable[extendedOffset + 3];
        }
        return cellRect;
    }

    public final int[] getFrameRectAtCell(int columnIndex, int rowIndex, int frameIndex) {
        if (this.frameIndexTableCompact != null) {
            byte compactIndex = this.frameIndexTableCompact[(((this.atlasColumnCount * rowIndex) + columnIndex) * this.framesPerCell) + frameIndex];
            if (compactIndex != -1) {
                return readFrameRectFromTable((compactIndex & 128) != 0 ? 1 : 0, compactIndex & Byte.MAX_VALUE);
            }
        } else if (this.frameIndexTable != null) {
            short frameTableIndex = this.frameIndexTable[(((this.atlasColumnCount * rowIndex) + columnIndex) * this.framesPerCell) + frameIndex];
            if (frameTableIndex != -1) {
                return readFrameRectFromTable((32768 & frameTableIndex) != 0 ? 1 : 0, frameTableIndex & Short.MAX_VALUE);
            }
        }
        return null;
    }

    public final int[] getFrameRectByIndex(short frameTableIndex) {
        return readFrameRectFromTable((32768 & frameTableIndex) == 0 ? 0 : 1, frameTableIndex & Short.MAX_VALUE);
    }

    public final Bitmap createChromaKeyBitmap(int chromaKeyColor) {
        if (this.bitmap == null) {
            return null;
        }
        int width = this.bitmap.getWidth();
        int height = this.bitmap.getHeight();
        if (chromaKeyScratchBitmap != null && (chromaKeyScratchBitmap.getWidth() < this.bitmap.getWidth() || chromaKeyScratchBitmap.getHeight() < this.bitmap.getHeight())) {
            if (width < chromaKeyScratchBitmap.getWidth()) {
                width = chromaKeyScratchBitmap.getWidth();
            }
            if (height < chromaKeyScratchBitmap.getHeight()) {
                height = chromaKeyScratchBitmap.getHeight();
            }
            chromaKeyScratchBitmap = null;
            chromaKeyPixelScratch = null;
        }
        if (chromaKeyScratchBitmap == null) {
            chromaKeyScratchBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            chromaKeyPixelScratch = new int[width * height];
        }
        chromaKeyScratchBitmap.eraseColor(Color.argb(0, 0, 0, 0));
        int bitmapWidth = this.bitmap.getWidth();
        int bitmapHeight = this.bitmap.getHeight();
        this.bitmap.getPixels(chromaKeyPixelScratch, 0, bitmapWidth, 0, 0, bitmapWidth, bitmapHeight);
        int pixelCount = bitmapHeight * bitmapWidth;
        int chromaKeyRgb = chromaKeyColor & 16777215;
        for (int pixelIndex = 0; pixelIndex < pixelCount; pixelIndex++) {
            if ((chromaKeyPixelScratch[pixelIndex] & 16777215) == chromaKeyRgb) {
                chromaKeyPixelScratch[pixelIndex] = chromaKeyPixelScratch[pixelIndex] & 16777215;
            }
        }
        chromaKeyScratchBitmap.setPixels(chromaKeyPixelScratch, 0, bitmapWidth, 0, 0, bitmapWidth, bitmapHeight);
        return chromaKeyScratchBitmap;
    }

    public final void setChromaKeyColor(int chromaKeyColor) {
        this.chromaKeyColor = chromaKeyColor;
        this.chromaKeyEnabled = true;
    }

    public final void bakeChromaKeyToOpaqueBitmap() {
        if (this.bitmap == null) {
            lazyLoadBitmap();
        }
        if (this.bitmap == null) {
            return;
        }
        int bitmapWidth = this.bitmap.getWidth();
        int bitmapHeight = this.bitmap.getHeight();
        int pixelCount = bitmapWidth * bitmapHeight;
        int[] pixels = new int[pixelCount];
        this.bitmap.getPixels(pixels, 0, bitmapWidth, 0, 0, bitmapWidth, bitmapHeight);
        int chromaKeyRgb = this.chromaKeyColor & 16777215;
        int maskRgb = 16711935;
        for (int pixelIndex = 0; pixelIndex < pixelCount; pixelIndex++) {
            int pixel = pixels[pixelIndex];
            int alpha = (pixel >>> 24) & 255;
            int rgb = pixel & 16777215;
            if (alpha == 0 || rgb == chromaKeyRgb) {
                pixels[pixelIndex] = (-16777216) | maskRgb;
                continue;
            }
            int red = (rgb >> 16) & 255;
            int green = (rgb >> 8) & 255;
            int blue = rgb & 255;
            int luminance = ((red * 30) + (green * 59) + (blue * 11)) / 100;
            if (luminance < 140) {
                alpha = (alpha * 72) / 255;
            }
            if (alpha == 0) {
                pixels[pixelIndex] = (-16777216) | maskRgb;
            } else {
                pixels[pixelIndex] = (alpha << 24) | rgb;
            }
        }
        Bitmap bakedBitmap = Bitmap.createBitmap(bitmapWidth, bitmapHeight, Bitmap.Config.ARGB_8888);
        bakedBitmap.setPixels(pixels, 0, bitmapWidth, 0, 0, bitmapWidth, bitmapHeight);
        if (this.bitmap != chromaKeyScratchBitmap) {
            this.bitmap.recycle();
        }
        this.bitmap = bakedBitmap;
        this.logicWidth = bitmapWidth;
        this.logicHeight = bitmapHeight;
        setChromaKeyColor(maskRgb);
    }

    public final void ensureBitmapLoaded() {
        lazyLoadBitmap();
    }

    public final void lazyLoadBitmap() {
        if (this.bitmap != null) {
            return;
        }
        if (this.rawImageBytes == null && this.assetPath == null) {
            return;
        }
        byte[] imageBytes = this.rawImageBytes;
        if (imageBytes == null && this.assetPath != null) {
            imageBytes = GameAssetLoader.readAssetBytes(this.assetPath);
            if (this.paletteAssetPath != null) {
                mergeGifPaletteIntoImage(imageBytes, GameAssetLoader.readAssetBytes(this.paletteAssetPath));
            }
        }
        if (imageBytes != null) {
            int recoveryStage = 0;
            while (true) {
                try {
                    this.bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                    break;
                } catch (OutOfMemoryError e) {
                    handleOutOfMemory(recoveryStage, e);
                    recoveryStage++;
                }
            }
            this.logicWidth = this.bitmap.getWidth();
            this.logicHeight = this.bitmap.getHeight();
            this.lastDrawTimestampMs = IkarBootConfig.canvasTickTimestampMs;
            this.layoutScalePercent = 100;
            loadedBitmapLruList.add(this);
            totalPixelAreaCache += this.logicWidth * this.logicHeight;
            int maxBitmapCount = maxCachedBitmapCount;
            int maxPixelArea = maxCachedPixelArea;
            while (loadedBitmapLruList.size > 1) {
                if ((maxBitmapCount <= 0 || maxBitmapCount >= loadedBitmapLruList.size) && (maxPixelArea <= 0 || maxPixelArea >= totalPixelAreaCache)) {
                    return;
                }
                IkarBitmap lruEvictCandidate = null;
                long bestEvictScore = Long.MIN_VALUE;
                for (int scanIndex = 0; scanIndex < loadedBitmapLruList.size - 1; scanIndex++) {
                    IkarBitmap cachedBitmap = (IkarBitmap) loadedBitmapLruList.items[scanIndex];
                    long evictScore = ((IkarBootConfig.canvasTickTimestampMs - cachedBitmap.lastDrawTimestampMs) * 1000) - ((cachedBitmap.logicWidth * cachedBitmap.logicHeight) / 100);
                    if (bestEvictScore < evictScore) {
                        lruEvictCandidate = cachedBitmap;
                        bestEvictScore = evictScore;
                    }
                }
                lruEvictCandidate.evictBitmapFromCache();
            }
        }
    }

    public final void clearToTransparentRgb(int red, int green, int blue) {
        if (this.bitmap != null) {
            this.bitmap.eraseColor(IkarCanvas.rgbColorTransparent(red, green, blue));
        }
    }

    public final IkarCanvas createCanvas() {
        if (this.bitmap != null) {
            return new IkarCanvas(this);
        }
        return null;
    }

    public final int getLogicHeight() {
        return this.logicHeight;
    }

    public final int getLogicWidth() {
        return this.logicWidth;
    }

    public final void dispose() {
        evictBitmapFromCache();
        this.subBitmapSheets = null;
        this.sharedFrameTable = null;
        this.bitmap = null;
        this.assetPath = null;
        this.rawImageBytes = null;
        this.paletteAssetPath = null;
        this.logicHeight = 0;
        this.logicWidth = 0;
    }

    public final int getBitmapHeightPx() {
        return this.bitmapHeightPx;
    }

    public final int getBitmapWidthPx() {
        return this.bitmapWidthPx;
    }

    public final int getLayoutScalePercent() {
        return this.layoutScalePercent;
    }

    public final String toString() {
        return "[" + this.debugLabel + "] " + super.toString();
    }
}
