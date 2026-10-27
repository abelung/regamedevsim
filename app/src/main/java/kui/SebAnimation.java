package kui;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.util.Vector;

public final class SebAnimation {

    private static final ThreadLocal<ParseScratch> parseThreadScratch = new ThreadLocal<>();

    protected AssetPackLoader ownerAssetPack;

    private String assetName;

    private int stripFrameIndex;

    private int frameCount;

    private int[] layerStartIndices;

    private short[] commandTimestamps;

    private byte[] commandBytes;

    private short[] extendedCommandData;

    private byte flipFlags;

    private int[][][] animGroupCache;

    private long boundsPacked;

    private byte[] frameBoundsBytes;

    private short[] extendedBoundsTable;

    private static class ParseScratch {

        private int[][][] resolvedCommandCache;

        private int[][][] frameLayerCache;

        private int[] clipRect;

        private int[] scratchInt4A;

        private int[] scratchInt4B;

        private short[] scratchShort4;

        private int[] interpStateA;

        private int[] interpStateB;

        private ParseScratch() {
            this.resolvedCommandCache = new int[][][]{new int[0][]};
            this.frameLayerCache = new int[0][][];
            this.scratchInt4A = new int[4];
            this.scratchInt4B = new int[4];
            this.scratchShort4 = new short[4];
            this.interpStateA = new int[12];
            this.interpStateB = new int[12];
        }
    }

    public SebAnimation(SebAnimation source) {
        this.assetName = "";
        this.assetName = source.assetName;
        this.frameCount = source.frameCount;
        this.layerStartIndices = source.layerStartIndices;
        this.commandTimestamps = source.commandTimestamps;
        this.commandBytes = source.commandBytes;
        this.extendedCommandData = source.extendedCommandData;
        this.boundsPacked = source.boundsPacked;
        this.frameBoundsBytes = source.frameBoundsBytes;
        this.extendedBoundsTable = source.extendedBoundsTable;
        this.ownerAssetPack = source.ownerAssetPack;
    }

    public SebAnimation(byte[] sebBytes) {
        this.assetName = "";
        try {
            parseSebStream(new ByteArrayInputStream(sebBytes));
        } catch (Exception ignored) {
            // Invalid SEB payload — leave animation empty.
        }
    }

    private void parseSebStream(InputStream inputStream) throws java.io.IOException {
        int layerCount;
        int formatVersion;
        int pendingMaxX;
        int pendingMinY;
        int pendingMinX;
        int pendingVisibleCount;
        int commandKind;
        int maxYCandidate;
        int maxXCandidate;
        resetSebParser();
        try (DataInputStream dataInput = new DataInputStream(inputStream)) {
                byte headerByte = dataInput.readByte();
                if (headerByte < 0) {
                    layerCount = dataInput.readShort();
                    formatVersion = -headerByte;
                } else {
                    layerCount = (short) (((headerByte & 255) << 8) | (dataInput.readByte() & 255));
                    formatVersion = 0;
                }
                this.frameCount = dataInput.readShort();
                short[][] layerTimestampRows = new short[layerCount][];
                byte[][] layerCommandByteRows = new byte[layerCount][];
                int[] commandScratch = new int[12];
                Vector extendedCommandList = null;
                int layerIndex = 0;
                while (layerIndex < layerCount) {
                    int layerCommandCount = dataInput.readShort();
                    if (formatVersion == 0) {
                        dataInput.readShort();
                    }
                    layerTimestampRows[layerIndex] = new short[layerCommandCount];
                    layerCommandByteRows[layerIndex] = new byte[layerCommandCount * 8];
                    Vector layerExtendedList = extendedCommandList;
                    for (int commandIndex = 0; commandIndex < layerCommandCount; commandIndex++) {
                        if (formatVersion == 0) {
                            commandScratch[0] = dataInput.readShort();
                            commandScratch[1] = dataInput.readShort();
                            commandScratch[2] = dataInput.readShort();
                            commandScratch[3] = dataInput.readShort();
                            commandScratch[4] = dataInput.readShort();
                            commandScratch[5] = dataInput.readShort();
                            commandScratch[6] = dataInput.readShort();
                            commandScratch[7] = dataInput.readShort();
                            commandScratch[8] = dataInput.readShort();
                            commandScratch[9] = dataInput.readShort();
                            commandScratch[10] = 0;
                            commandScratch[11] = -1;
                            if (commandScratch[1] < 0) {
                                int metaHighWord = 65280 & commandScratch[8];
                                int colorRed = commandScratch[8] & 255;
                                int colorGreen = (commandScratch[9] & 65280) >>> 8;
                                int colorBlue = commandScratch[9] & 255;
                                if (metaHighWord == 8192) {
                                    commandScratch[10] = 1;
                                } else if (metaHighWord == 16384) {
                                    commandScratch[10] = 2;
                                } else if (metaHighWord == 32768) {
                                    commandScratch[10] = 3;
                                }
                                commandScratch[11] = ((commandScratch[10] != 0 ? 128 : 255) << 24) | (colorRed << 16) | (colorGreen << 8) | (colorBlue << 0);
                            }
                        } else if (formatVersion == 1) {
                            commandScratch[0] = dataInput.readShort();
                            commandScratch[1] = dataInput.readShort();
                            commandScratch[6] = dataInput.readShort();
                            commandScratch[7] = dataInput.readShort();
                            commandScratch[10] = dataInput.read();
                            commandScratch[8] = 0;
                            commandScratch[9] = 0;
                            if ((commandScratch[1] >= 0 && commandScratch[10] != 0) || commandScratch[1] == -2 || commandScratch[1] == -3 || commandScratch[1] == -4 || commandScratch[1] == -5 || commandScratch[1] == -6) {
                                commandScratch[11] = (dataInput.read() << 24) | (dataInput.read() << 16) | (dataInput.read() << 8) | (dataInput.read() << 0);
                            }
                            if (commandScratch[1] >= 0 || commandScratch[1] == -8) {
                                commandScratch[2] = dataInput.readShort();
                                commandScratch[3] = dataInput.readShort();
                            }
                            commandScratch[4] = dataInput.readShort();
                            commandScratch[5] = dataInput.readShort();
                            if (commandScratch[1] >= 0) {
                                byte commandFlagsByte = dataInput.readByte();
                                if ((commandFlagsByte & 1) != 0) {
                                    commandScratch[8] = 1;
                                }
                                if ((commandFlagsByte & 2) != 0) {
                                    commandScratch[9] = 1;
                                }
                            }
                        }
                        int blendAlphaChannel = ((commandScratch[11] & (-16777216)) >> 24) & 255;
                        if (commandScratch[10] == 1 && blendAlphaChannel == 255) {
                            commandScratch[10] = 0;
                        }
                        layerTimestampRows[layerIndex][commandIndex] = (short) commandScratch[0];
                        byte[] commandBytesRow = layerCommandByteRows[layerIndex];
                        int commandByteOffset = commandIndex * 8;
                        commandBytesRow[commandByteOffset + 0] = (byte) commandScratch[1];
                        commandBytesRow[commandByteOffset + 1] = (byte) commandScratch[6];
                        commandBytesRow[commandByteOffset + 2] = (byte) commandScratch[7];
                        commandBytesRow[commandByteOffset + 3] = (byte) commandScratch[2];
                        commandBytesRow[commandByteOffset + 4] = (byte) commandScratch[3];
                        commandBytesRow[commandByteOffset + 5] = (byte) commandScratch[4];
                        commandBytesRow[commandByteOffset + 6] = (byte) commandScratch[5];
                        commandBytesRow[commandByteOffset + 7] = (byte) ((commandScratch[8] << 6) | (commandScratch[9] << 5) | commandScratch[10]);
                        if (commandScratch[10] != 0 || commandScratch[1] == -2 || commandScratch[1] == -3 || commandScratch[1] == -4 || commandScratch[1] == -8 || commandBytesRow[commandByteOffset + 0] != commandScratch[1] || commandBytesRow[commandByteOffset + 1] != commandScratch[6] || commandBytesRow[commandByteOffset + 2] != commandScratch[7] || (commandBytesRow[commandByteOffset + 3] & 255) != commandScratch[2] || (commandBytesRow[commandByteOffset + 4] & 255) != commandScratch[3] || (commandBytesRow[commandByteOffset + 5] & 255) != commandScratch[4] || (commandBytesRow[commandByteOffset + 6] & 255) != commandScratch[5]) {
                            if (layerExtendedList == null) {
                                layerExtendedList = new Vector();
                            }
                            commandBytesRow[commandByteOffset + 0] = Byte.MIN_VALUE;
                            commandBytesRow[commandByteOffset + 1] = (byte) layerExtendedList.size();
                            commandBytesRow[commandByteOffset + 2] = (byte) ((commandScratch[11] >> 24) & 255);
                            commandBytesRow[commandByteOffset + 3] = (byte) ((commandScratch[11] >> 16) & 255);
                            commandBytesRow[commandByteOffset + 4] = (byte) ((commandScratch[11] >> 8) & 255);
                            commandBytesRow[commandByteOffset + 5] = (byte) ((commandScratch[11] >> 0) & 255);
                            layerExtendedList.addElement(new short[]{(short) commandScratch[1], (short) commandScratch[6], (short) commandScratch[7], (short) commandScratch[2], (short) commandScratch[3], (short) commandScratch[4], (short) commandScratch[5]});
                        }
                    }
                    layerIndex++;
                    extendedCommandList = layerExtendedList;
                }
                int totalCommandCount = 0;
                for (byte[] layerByteRow : layerCommandByteRows) {
                    totalCommandCount += layerByteRow.length / 8;
                }
                this.layerStartIndices = new int[layerCommandByteRows.length];
                this.commandTimestamps = new short[totalCommandCount];
                this.commandBytes = new byte[totalCommandCount * 8];
                int commandWriteIndex = 0;
                for (int layerCopyIndex = 0; layerCopyIndex < this.layerStartIndices.length; layerCopyIndex++) {
                    this.layerStartIndices[layerCopyIndex] = commandWriteIndex;
                    System.arraycopy(layerCommandByteRows[layerCopyIndex], 0, this.commandBytes, commandWriteIndex * 8, layerCommandByteRows[layerCopyIndex].length);
                    System.arraycopy(layerTimestampRows[layerCopyIndex], 0, this.commandTimestamps, commandWriteIndex, layerTimestampRows[layerCopyIndex].length);
                    commandWriteIndex += layerTimestampRows[layerCopyIndex].length;
                }
                if (extendedCommandList != null) {
                    this.extendedCommandData = new short[extendedCommandList.size() * 7];
                    for (int extendedCommandCopyIndex = 0; extendedCommandCopyIndex < extendedCommandList.size(); extendedCommandCopyIndex++) {
                        System.arraycopy((short[]) extendedCommandList.elementAt(extendedCommandCopyIndex), 0, this.extendedCommandData, extendedCommandCopyIndex * 7, 7);
                    }
                    extendedCommandList.removeAllElements();
                }
                Vector extendedBoundsList = null;
                this.frameBoundsBytes = new byte[this.frameCount * 4];
                int[] totalBoundsScratch = new int[4];
                int frameIndex = 0;
                while (frameIndex < this.frameCount) {
                    int[][] frameLayers = buildFrameLayers(frameIndex);
                    if (frameLayers != null) {
                        int minX = 0;
                        int minY = 0;
                        int maxX = 0;
                        int maxY = 0;
                        int visibleLayerCount = 0;
                        int layerScanIndex = 0;
                        while (layerScanIndex < frameLayers.length) {
                            if (frameLayers[layerScanIndex] == null || (commandKind = frameLayers[layerScanIndex][1]) == -1 || commandKind == -9 || commandKind == -8) {
                                pendingMaxX = maxX;
                                pendingMinY = minY;
                                pendingMinX = minX;
                                pendingVisibleCount = visibleLayerCount;
                            } else {
                                if (visibleLayerCount == 0) {
                                    pendingMinX = frameLayers[layerScanIndex][6];
                                    pendingMinY = frameLayers[layerScanIndex][7];
                                    maxXCandidate = frameLayers[layerScanIndex][4] + frameLayers[layerScanIndex][6];
                                    maxYCandidate = frameLayers[layerScanIndex][7] + frameLayers[layerScanIndex][5];
                                } else {
                                    if (minX > frameLayers[layerScanIndex][6]) {
                                        minX = frameLayers[layerScanIndex][6];
                                    }
                                    if (minY > frameLayers[layerScanIndex][7]) {
                                        minY = frameLayers[layerScanIndex][7];
                                    }
                                    if (maxX < frameLayers[layerScanIndex][6] + frameLayers[layerScanIndex][4]) {
                                        maxX = frameLayers[layerScanIndex][4] + frameLayers[layerScanIndex][6];
                                    }
                                    if (maxY < frameLayers[layerScanIndex][7] + frameLayers[layerScanIndex][5]) {
                                        maxYCandidate = frameLayers[layerScanIndex][7] + frameLayers[layerScanIndex][5];
                                        maxXCandidate = maxX;
                                        pendingMinY = minY;
                                        pendingMinX = minX;
                                    } else {
                                        maxYCandidate = maxY;
                                        maxXCandidate = maxX;
                                        pendingMinY = minY;
                                        pendingMinX = minX;
                                    }
                                }
                                pendingVisibleCount = visibleLayerCount + 1;
                                int boundsBottom = maxYCandidate;
                                pendingMaxX = maxXCandidate;
                                maxY = boundsBottom;
                            }
                            layerScanIndex++;
                            visibleLayerCount = pendingVisibleCount;
                            minX = pendingMinX;
                            minY = pendingMinY;
                            maxX = pendingMaxX;
                        }
                        int boundsWidth = maxX - minX;
                        int boundsHeight = maxY - minY;
                        int frameBoundsOffset = frameIndex * 4;
                        this.frameBoundsBytes[frameBoundsOffset + 0] = (byte) minX;
                        this.frameBoundsBytes[frameBoundsOffset + 1] = (byte) minY;
                        this.frameBoundsBytes[frameBoundsOffset + 2] = (byte) boundsWidth;
                        this.frameBoundsBytes[frameBoundsOffset + 3] = (byte) boundsHeight;
                        if (this.frameBoundsBytes[frameBoundsOffset + 0] != Byte.MIN_VALUE && ((byte) minX) == minX && ((byte) minY) == minY && ((byte) boundsWidth) == boundsWidth && ((byte) boundsHeight) == boundsHeight) {
                            extendedBoundsList = extendedBoundsList;
                        } else {
                            extendedBoundsList = extendedBoundsList == null ? new Vector() : extendedBoundsList;
                            this.frameBoundsBytes[frameBoundsOffset + 0] = Byte.MIN_VALUE;
                            this.frameBoundsBytes[frameBoundsOffset + 1] = (byte) (extendedBoundsList.size() / 4);
                            extendedBoundsList.addElement(new Short((short) minX));
                            extendedBoundsList.addElement(new Short((short) minY));
                            extendedBoundsList.addElement(new Short((short) boundsWidth));
                            extendedBoundsList.addElement(new Short((short) boundsHeight));
                        }
                        if (frameIndex == 0) {
                            totalBoundsScratch[0] = minX;
                            totalBoundsScratch[1] = minY;
                            totalBoundsScratch[2] = maxX;
                            totalBoundsScratch[3] = maxY;
                        } else {
                            if (totalBoundsScratch[0] > minX) {
                                totalBoundsScratch[0] = minX;
                            }
                            if (totalBoundsScratch[1] > minY) {
                                totalBoundsScratch[1] = minY;
                            }
                            if (totalBoundsScratch[2] < maxX) {
                                totalBoundsScratch[2] = maxX;
                            }
                            if (totalBoundsScratch[3] < maxY) {
                                totalBoundsScratch[3] = maxY;
                            }
                        }
                    } else {
                        extendedBoundsList = extendedBoundsList;
                    }
                    frameIndex++;
                    extendedBoundsList = extendedBoundsList;
                }
                totalBoundsScratch[2] = totalBoundsScratch[2] - totalBoundsScratch[0];
                totalBoundsScratch[3] = totalBoundsScratch[3] - totalBoundsScratch[1];
                this.boundsPacked = ((((short) totalBoundsScratch[0]) & 65535) << 48) | ((((short) totalBoundsScratch[1]) & 65535) << 32) | ((((short) totalBoundsScratch[2]) & 65535) << 16) | (((short) totalBoundsScratch[3]) & 65535);
                if (extendedBoundsList != null) {
                    this.extendedBoundsTable = new short[extendedBoundsList.size()];
                    for (int extBoundsCopyIndex = 0; extBoundsCopyIndex < this.extendedBoundsTable.length; extBoundsCopyIndex++) {
                        this.extendedBoundsTable[extBoundsCopyIndex] = ((Short) extendedBoundsList.elementAt(extBoundsCopyIndex)).shortValue();
                    }
                }
        }
    }

    private void blitFrameLayer(IkarCanvas canvas, float posX, float posY, IkarBitmap[] bitmapSheets, int frameIndex, int layerIndex) {
        if (layerIndex != -1) {
            drawSebCommand(canvas, posX, posY, bitmapSheets, resolveCommandAtFrame(frameIndex, layerIndex));
            return;
        }
        int[][] frameLayers = buildFrameLayers(frameIndex);
        if (frameLayers == null) {
            return;
        }
        for (int drawLayerIndex = 0; drawLayerIndex < this.layerStartIndices.length; drawLayerIndex++) {
            drawSebCommand(canvas, posX, posY, bitmapSheets, frameLayers[drawLayerIndex]);
        }
    }

    private static void drawSebCommand(IkarCanvas canvas, float posX, float posY, IkarBitmap[] bitmapSheets, int[] command) {
        if (command == null) {
            return;
        }
        ParseScratch scratch = getParseScratch();
        float drawX = posX + command[6];
        float drawY = posY + command[7];
        boolean hasBlendMode = command[10] != 0;
        if (hasBlendMode) {
            int blendAlpha = ((command[11] & (-16777216)) >> 24) & 255;
            if (canvas.getBlendMode() == 0 && canvas.getBlendAlphaA() != 255 && (blendAlpha = (blendAlpha * canvas.getBlendAlphaA()) / 255) > 255) {
                blendAlpha = 255;
            }
            if (command[10] == 1) {
                canvas.pushBlendMode(1, blendAlpha, 255 - blendAlpha);
            } else if (command[10] == 2) {
                canvas.pushBlendMode(1, blendAlpha, 255);
            } else if (command[10] == 3) {
                canvas.pushBlendMode(2, blendAlpha, 255);
            }
        }
        if (command[1] >= 0) {
            int srcX = command[2];
            int srcY = command[3];
            int srcWidth = command[4];
            int srcHeight = command[5];
            boolean drawVisible;
            int clippedHeight;
            int clippedWidth;
            int clippedSrcY;
            int clippedSrcX;
            float clippedDrawY;
            if (scratch.clipRect == null || bitmapSheets[command[1]].atlasCellLookupTable != null) {
                clippedHeight = srcHeight;
                clippedDrawY = drawY;
                clippedSrcY = srcY;
                clippedSrcX = srcX;
                drawVisible = true;
                clippedWidth = srcWidth;
            } else {
                if (drawX < scratch.clipRect[0]) {
                    float clipAdjustX = scratch.clipRect[0] - drawX;
                    drawX += clipAdjustX;
                    srcX = (int) (srcX + clipAdjustX);
                    srcWidth = (int) (srcWidth - clipAdjustX);
                }
                clippedWidth = ((float) srcWidth) + drawX > ((float) (scratch.clipRect[0] + scratch.clipRect[2])) ? (int) ((scratch.clipRect[0] + scratch.clipRect[2]) - drawX) : srcWidth;
                if (clippedWidth <= 0) {
                    drawVisible = false;
                    clippedHeight = srcHeight;
                    clippedDrawY = drawY;
                    clippedSrcY = srcY;
                    clippedSrcX = srcX;
                } else {
                    if (drawY < scratch.clipRect[1]) {
                        float clipAdjustY = scratch.clipRect[1] - drawY;
                        float adjustedDrawY = drawY + clipAdjustY;
                        int adjustedSrcY = (int) (srcY + clipAdjustY);
                        clippedHeight = (int) (srcHeight - clipAdjustY);
                        clippedSrcY = adjustedSrcY;
                        clippedDrawY = adjustedDrawY;
                    } else {
                        clippedHeight = srcHeight;
                        clippedSrcY = srcY;
                        clippedDrawY = drawY;
                    }
                    clippedHeight = ((float) clippedHeight) + clippedDrawY > ((float) (scratch.clipRect[1] + scratch.clipRect[3])) ? (int) ((scratch.clipRect[1] + scratch.clipRect[3]) - clippedDrawY) : clippedHeight;
                    if (clippedHeight <= 0) {
                        drawVisible = false;
                        clippedSrcX = srcX;
                    } else {
                        drawVisible = true;
                        clippedSrcX = srcX;
                    }
                }
            }
            if (drawVisible) {
                int flipFlags = (command[8] * 1) + (command[9] * 2);
                if (flipFlags != 0) {
                    canvas.setDrawFlipFlags(flipFlags);
                }
                canvas.drawBitmap(bitmapSheets[command[1]], drawX, clippedDrawY, clippedSrcX, clippedSrcY, clippedWidth, clippedHeight);
                if (flipFlags != 0) {
                    canvas.setDrawFlipFlags(0);
                }
            }
        } else if (command[1] == -2) {
            canvas.setDrawColor(IkarCanvas.rgbColor(((command[11] & 16711680) >> 16) & 255, ((command[11] & 65280) >> 8) & 255, ((command[11] & 255) >> 0) & 255));
            canvas.fillRect(drawX, drawY, command[4], command[5]);
        } else if (command[1] == -3) {
            canvas.setDrawColor(IkarCanvas.rgbColor(((command[11] & 16711680) >> 16) & 255, ((command[11] & 65280) >> 8) & 255, ((command[11] & 255) >> 0) & 255));
            canvas.drawRectOutline(drawX, drawY, command[4], command[5]);
        } else if (command[1] == -4) {
            canvas.setDrawColor(IkarCanvas.rgbColor(((command[11] & 16711680) >> 16) & 255, ((command[11] & 65280) >> 8) & 255, ((command[11] & 255) >> 0) & 255));
            canvas.drawLine(drawX, drawY, command[4] + drawX, command[5] + drawY);
        }
        if (hasBlendMode) {
            canvas.popBlendMode();
        }
    }

    private int[] resolveCommandAtFrame(int frameIndex, int layerIndex) {
        ParseScratch scratch = getParseScratch();
        if (this.layerStartIndices.length >= scratch.resolvedCommandCache.length) {
            scratch.resolvedCommandCache = new int[this.layerStartIndices.length + 5][][];
            for (int cacheLayerCount = 0; cacheLayerCount < scratch.resolvedCommandCache.length; cacheLayerCount++) {
                scratch.resolvedCommandCache[cacheLayerCount] = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, cacheLayerCount, 12);
            }
        }
        if (this.animGroupCache != null) {
            for (int groupIndex = 0; groupIndex < this.animGroupCache.length && (this.animGroupCache[groupIndex][layerIndex][0]) != -1; groupIndex++) {
                if (this.animGroupCache[groupIndex][layerIndex][0] == frameIndex) {
                    int[] cachedCommand = this.animGroupCache[groupIndex][layerIndex];
                    for (int shiftIndex = groupIndex - 1; shiftIndex >= 0; shiftIndex--) {
                        this.animGroupCache[shiftIndex + 1][layerIndex] = this.animGroupCache[shiftIndex][layerIndex];
                    }
                    this.animGroupCache[0][layerIndex] = cachedCommand;
                    return this.animGroupCache[0][layerIndex];
                }
            }
            int[] evictedCommand = this.animGroupCache[this.animGroupCache.length - 1][layerIndex];
            for (int shiftIndex = this.animGroupCache.length - 1; shiftIndex > 0; shiftIndex--) {
                this.animGroupCache[shiftIndex][layerIndex] = this.animGroupCache[shiftIndex - 1][layerIndex];
            }
            this.animGroupCache[0][layerIndex] = evictedCommand;
        }
        int[] resolvedCommand = this.animGroupCache != null ? this.animGroupCache[0][layerIndex] : scratch.resolvedCommandCache[this.layerStartIndices.length][layerIndex];
        int layerStart = this.layerStartIndices[layerIndex];
        int layerEnd = (this.commandBytes.length / 8) - 1;
        if (layerIndex + 1 < this.layerStartIndices.length) {
            layerEnd = this.layerStartIndices[layerIndex + 1] - 1;
        }
        if (layerStart > layerEnd || frameIndex < this.commandTimestamps[layerStart] || frameIndex > this.commandTimestamps[layerEnd]) {
            return null;
        }
        int searchLo = layerStart;
        if (frameIndex >= 2) {
            while (true) {
                int searchMid = ((layerEnd - searchLo) / 2) + searchLo;
                if (searchMid == searchLo || this.commandTimestamps[searchMid] == frameIndex) {
                    break;
                }
                if (this.commandTimestamps[searchMid] < frameIndex) {
                    searchLo = searchMid;
                } else {
                    layerEnd = searchMid;
                }
            }
        }
        while (true) {
            if (searchLo > layerEnd) {
                return null;
            }
            if (frameIndex == this.commandTimestamps[searchLo]) {
                decodeCommandBytes(searchLo, resolvedCommand);
                return resolvedCommand;
            }
            if (frameIndex < this.commandTimestamps[searchLo]) {
                int prevCommandIndex = searchLo - 1;
                int timestampDelta = this.commandTimestamps[searchLo] - this.commandTimestamps[prevCommandIndex];
                int frameOffset = frameIndex - this.commandTimestamps[prevCommandIndex];
                decodeCommandBytes(prevCommandIndex, scratch.interpStateA);
                decodeCommandBytes(searchLo, scratch.interpStateB);
                resolvedCommand[0] = frameIndex;
                resolvedCommand[1] = scratch.interpStateA[1];
                if (resolvedCommand[1] >= 0) {
                    resolvedCommand[2] = scratch.interpStateA[2] + ((((scratch.interpStateB[2] - scratch.interpStateA[2]) * 4096) / timestampDelta) * frameOffset) / 4096;
                    resolvedCommand[3] = scratch.interpStateA[3] + ((((scratch.interpStateB[3] - scratch.interpStateA[3]) * 4096) / timestampDelta) * frameOffset) / 4096;
                    resolvedCommand[4] = scratch.interpStateA[4] + ((((scratch.interpStateB[4] - scratch.interpStateA[4]) * 4096) / timestampDelta) * frameOffset) / 4096;
                    resolvedCommand[5] = scratch.interpStateA[5] + ((((scratch.interpStateB[5] - scratch.interpStateA[5]) * 4096) / timestampDelta) * frameOffset) / 4096;
                    resolvedCommand[6] = scratch.interpStateA[6] + ((((scratch.interpStateB[6] - scratch.interpStateA[6]) * 4096) / timestampDelta) * frameOffset) / 4096;
                    resolvedCommand[7] = scratch.interpStateA[7] + ((frameOffset * (((scratch.interpStateB[7] - scratch.interpStateA[7]) * 4096) / timestampDelta)) / 4096);
                } else {
                    resolvedCommand[2] = scratch.interpStateA[2];
                    resolvedCommand[3] = scratch.interpStateA[3];
                    resolvedCommand[4] = scratch.interpStateA[4];
                    resolvedCommand[5] = scratch.interpStateA[5];
                }
                resolvedCommand[8] = scratch.interpStateA[8];
                resolvedCommand[9] = scratch.interpStateA[9];
                resolvedCommand[10] = scratch.interpStateA[10];
                resolvedCommand[11] = scratch.interpStateA[11];
                return resolvedCommand;
            }
            searchLo++;
        }
    }

    private int[] decodeCommandBytes(int commandIndex, int[] decodedCommand) {
        decodedCommand[0] = this.commandTimestamps[commandIndex];
        int byteOffset = commandIndex * 8;
        if (this.commandBytes[byteOffset + 0] == Byte.MIN_VALUE) {
            decodedCommand[11] = ((this.commandBytes[byteOffset + 2] & 255) << 24) | ((this.commandBytes[byteOffset + 3] & 255) << 16) | ((this.commandBytes[byteOffset + 4] & 255) << 8) | (this.commandBytes[byteOffset + 5] & 255);
            int extendedDataOffset = (this.commandBytes[byteOffset + 1] & 255) * 7;
            decodedCommand[1] = this.extendedCommandData[extendedDataOffset + 0];
            decodedCommand[6] = this.extendedCommandData[extendedDataOffset + 1];
            decodedCommand[7] = this.extendedCommandData[extendedDataOffset + 2];
            decodedCommand[2] = this.extendedCommandData[extendedDataOffset + 3];
            decodedCommand[3] = this.extendedCommandData[extendedDataOffset + 4];
            decodedCommand[4] = this.extendedCommandData[extendedDataOffset + 5];
            decodedCommand[5] = this.extendedCommandData[extendedDataOffset + 6];
        } else {
            decodedCommand[1] = this.commandBytes[byteOffset + 0];
            decodedCommand[6] = this.commandBytes[byteOffset + 1];
            decodedCommand[7] = this.commandBytes[byteOffset + 2];
            decodedCommand[2] = this.commandBytes[byteOffset + 3] & 255;
            decodedCommand[3] = this.commandBytes[byteOffset + 4] & 255;
            decodedCommand[4] = this.commandBytes[byteOffset + 5] & 255;
            decodedCommand[5] = this.commandBytes[byteOffset + 6] & 255;
        }
        decodedCommand[10] = this.commandBytes[byteOffset + 7] & 15;
        decodedCommand[8] = (this.commandBytes[byteOffset + 7] >> 6) & 1;
        decodedCommand[9] = (this.commandBytes[byteOffset + 7] >> 5) & 1;
        if ((this.flipFlags & 2) != 0) {
            decodedCommand[8] = (decodedCommand[8] + 1) % 2;
            if (decodedCommand[1] == -8) {
                decodedCommand[6] = decodedCommand[6] * (-1);
                decodedCommand[2] = decodedCommand[2] * (-1);
                decodedCommand[4] = decodedCommand[4] * (-1);
            } else {
                decodedCommand[6] = ((-decodedCommand[4]) / 2) + (((-decodedCommand[4]) / 2) - decodedCommand[6]);
            }
        }
        if ((this.flipFlags & 1) != 0) {
            decodedCommand[9] = (decodedCommand[9] + 1) % 2;
            if (decodedCommand[1] == -8) {
                decodedCommand[7] = decodedCommand[7] * (-1);
                decodedCommand[3] = decodedCommand[3] * (-1);
                decodedCommand[5] = decodedCommand[5] * (-1);
            } else {
                decodedCommand[7] = ((-decodedCommand[5]) / 2) + (((-decodedCommand[5]) / 2) - decodedCommand[7]);
            }
        }
        return decodedCommand;
    }

    private int[][] buildFrameLayers(int frameIndex) {
        ParseScratch scratch = getParseScratch();
        int layerCount = this.layerStartIndices.length;
        if (scratch.frameLayerCache == null || scratch.frameLayerCache.length <= layerCount) {
            scratch.frameLayerCache = new int[layerCount + 1][][];
            for (int cacheLayerCount = 0; cacheLayerCount < scratch.frameLayerCache.length; cacheLayerCount++) {
                scratch.frameLayerCache[cacheLayerCount] = new int[cacheLayerCount][];
            }
        }
        int[][] frameLayers = scratch.frameLayerCache[layerCount];
        for (int layerIndex = 0; layerIndex < layerCount; layerIndex++) {
            frameLayers[layerIndex] = resolveCommandAtFrame(frameIndex, layerIndex);
        }
        return frameLayers;
    }

    private static ParseScratch getParseScratch() {
        ParseScratch scratch = parseThreadScratch.get();
        if (scratch != null) {
            return scratch;
        }
        ParseScratch newScratch = new ParseScratch();
        parseThreadScratch.set(newScratch);
        return newScratch;
    }

    public final void resetSebParser() {
        this.stripFrameIndex = 0;
        this.frameCount = 0;
        if (this.animGroupCache != null) {
            for (int groupIndex = this.animGroupCache.length - 1; groupIndex >= 0; groupIndex--) {
                this.animGroupCache[groupIndex] = null;
            }
        }
        this.animGroupCache = null;
        this.layerStartIndices = null;
        this.commandTimestamps = null;
        this.commandBytes = null;
        this.extendedCommandData = null;
    }

    public final void setAnimGroupIndex(int groupCount) {
        this.animGroupCache = new int[groupCount][][];
        for (int groupIndex = 0; groupIndex < this.animGroupCache.length; groupIndex++) {
            this.animGroupCache[groupIndex] = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, this.layerStartIndices.length, 12);
            for (int layerIndex = 0; layerIndex < this.animGroupCache[groupIndex].length; layerIndex++) {
                this.animGroupCache[groupIndex][layerIndex][0] = -1;
            }
        }
    }

    public final void setAssetName(String assetName) {
        this.assetName = assetName;
    }

    public final void blitAnimationAt(IkarCanvas canvas, float posX, float posY, IkarBitmap[] bitmapSheets, int frameIndex) {
        blitFrameLayer(canvas, posX, posY, bitmapSheets, frameIndex, -1);
    }

    public final void blitAnimationStrip(IkarCanvas canvas, float stripY, IkarBitmap[] bitmapSheets) {
        for (int layerIndex = 0; layerIndex < this.layerStartIndices.length; layerIndex++) {
            blitFrameLayer(canvas, 0.0f, stripY, bitmapSheets, this.stripFrameIndex, layerIndex);
        }
    }

    public final void setFlipFlags(boolean flipU, boolean flipV) {
        if (this.animGroupCache != null) {
            for (int groupIndex = 0; groupIndex < this.animGroupCache.length; groupIndex++) {
                for (int layerIndex = 0; layerIndex < this.animGroupCache[groupIndex].length; layerIndex++) {
                    this.animGroupCache[groupIndex][layerIndex][0] = -1;
                }
            }
        }
        this.flipFlags = (byte) 0;
        if (flipU) {
            this.flipFlags = (byte) (this.flipFlags | 2);
        }
        if (flipV) {
            this.flipFlags = (byte) (this.flipFlags | 1);
        }
    }

    public final int getAnimFrameCount() {
        return this.frameCount;
    }

    public final String toString() {
        return "[" + this.assetName + "] " + super.toString();
    }
}
