package kui;

import android.content.res.Resources;
import java.lang.reflect.Array;
import ikar.android.util.JarInflater;
import ikar.android.util.IkarLogUtil;
import ikar.android.util.IkarStringUtil;
import ikar.android.boot.IkarBootConfig;

public final class AssetPackLoader {

    protected static String[] manifestFileNames;

    private static final String[] SOUND_EXTENSIONS = {"mld", "mmf", "spf", "mid", "wav", "jet", "ogg"};

    private static final String[] DEFAULT_MANIFEST_FILES = {"img.inf", "seb.inf", "snd.inf", "fig.inf", "act.inf", "tex.inf", "grp.inf"};

    public IkarBitmap[] bitmapSheets;

    public SebAnimation[] sebAnimations;

    public IkarSoundClip[] soundClips;

    public String[][] manifestLines;

    protected int totalManifestEntries;

    protected int loadProgressCounter;

    protected boolean loadComplete;

    protected int retainAssetNameFlags = 255;

    public AssetPackLoader() {
        manifestFileNames = new String[DEFAULT_MANIFEST_FILES.length];
        System.arraycopy(DEFAULT_MANIFEST_FILES, 0, manifestFileNames, 0, DEFAULT_MANIFEST_FILES.length);
        resetPack();
    }

    private void parseManifestFiles(JarInflater jarInflater) {
        if (this.loadComplete) {
            return;
        }
        disposeAll();
        this.totalManifestEntries = 0;
        for (int manifestIndex = 0; manifestIndex < manifestFileNames.length; manifestIndex++) {
            if (manifestFileNames[manifestIndex].length() != 0) {
                String[] manifestLinesRead = IkarStringUtil.readArchiveLines(jarInflater, manifestFileNames[manifestIndex]);
                if (manifestLinesRead != null) {
                    this.manifestLines[manifestIndex] = manifestLinesRead;
                }
                for (int lineIndex = 0; lineIndex < this.manifestLines[manifestIndex].length; lineIndex++) {
                    this.manifestLines[manifestIndex][lineIndex] = this.manifestLines[manifestIndex][lineIndex].trim();
                }
                this.totalManifestEntries += this.manifestLines[manifestIndex].length;
            }
        }
    }

    public static int resolveRawResourceId(String assetPath) {
        String resourceName;
        IApplication app = IApplication.getInstance();
        Resources resources = app.getResources();
        String normalizedPath = IkarBootConfig.normalizeAssetExtension(assetPath);
        String resourceType = "raw";
        int lastSlash = normalizedPath.lastIndexOf(47);
        if (lastSlash != -1) {
            resourceName = normalizedPath.substring(lastSlash + 1);
            int typeStart = normalizedPath.lastIndexOf(47, lastSlash - 1) + 1;
            resourceType = normalizedPath.substring(typeStart, normalizedPath.indexOf(47, typeStart));
        } else {
            resourceName = normalizedPath;
        }
        int dotIndex = resourceName.lastIndexOf(46);
        if (dotIndex != -1) {
            resourceName = resourceName.substring(0, dotIndex);
        }
        return resources.getIdentifier(resourceName, resourceType, app.getPackageName());
    }

    private void resetPack() {
        this.bitmapSheets = new IkarBitmap[0];
        this.sebAnimations = new SebAnimation[0];
        this.soundClips = new IkarSoundClip[0];
        this.manifestLines = (String[][]) Array.newInstance((Class<?>) String.class, DEFAULT_MANIFEST_FILES.length, 0);
        this.loadProgressCounter = 0;
        this.totalManifestEntries = 0;
        this.loadComplete = false;
    }

    private void loadAssetsFromArchive(JarInflater jarInflater) {
        IkarSoundClip loadedClip;
        int[][] manifestSlotIndices = null;
        if (!this.loadComplete) {
            this.loadProgressCounter = 0;
            int[][] slotIndicesByManifest = new int[this.manifestLines.length][];
            for (int manifestIndex = 0; manifestIndex < this.manifestLines.length; manifestIndex++) {
                slotIndicesByManifest[manifestIndex] = new int[this.manifestLines[manifestIndex].length];
                for (int lineIndex = 0; lineIndex < this.manifestLines[manifestIndex].length; lineIndex++) {
                    slotIndicesByManifest[manifestIndex][lineIndex] = -1;
                    String[] tabColumns = IkarStringUtil.splitString(this.manifestLines[manifestIndex][lineIndex], "\t", true);
                    if (tabColumns.length >= 2) {
                        slotIndicesByManifest[manifestIndex][lineIndex] = Integer.parseInt(tabColumns[0]);
                        this.manifestLines[manifestIndex][lineIndex] = tabColumns[1];
                    }
                }
            }
            manifestSlotIndices = slotIndicesByManifest;
        }
        if (!this.loadComplete) {
            this.bitmapSheets = new IkarBitmap[this.manifestLines[0].length];
            this.sebAnimations = new SebAnimation[this.manifestLines[1].length];
            this.soundClips = new IkarSoundClip[this.manifestLines[2].length];
        }
        int bitmapIndex = 0;
        while (bitmapIndex < this.manifestLines[0].length) {
            if (shouldLoadManifestLine(this.manifestLines[0][bitmapIndex])) {
                String[] imageFlagParts = IkarStringUtil.splitString(basenameOfPath(this.manifestLines[0][bitmapIndex]), ",", true);
                String imagePath = imageFlagParts[0];
                String palettePath = null;
                boolean loadFromResources = false;
                boolean loadFromBinary = false;
                for (int flagIndex = 1; flagIndex < imageFlagParts.length; flagIndex++) {
                    if (!imageFlagParts[flagIndex].equalsIgnoreCase("p")) {
                        if (imageFlagParts[flagIndex].equalsIgnoreCase("bin")) {
                            loadFromBinary = true;
                        } else if (imageFlagParts[flagIndex].equalsIgnoreCase("res")) {
                            loadFromResources = true;
                        } else if (imageFlagParts[flagIndex].toLowerCase().endsWith(".pal")) {
                            palettePath = imageFlagParts[flagIndex];
                        }
                    }
                }
                if (loadFromBinary) {
                    try {
                        if (!this.loadComplete || jarInflater.entryExists(imagePath)) {
                            this.bitmapSheets[bitmapIndex] = new IkarBitmap(IkarBitmap.mergeGifPaletteIntoImage(jarInflater.readEntryBytes(imagePath), palettePath != null ? jarInflater.readEntryBytes(palettePath) : null));
                        }
                    } catch (Exception e) {
                        IkarLogUtil.logError("loadImage failed:" + imagePath, e);
                    }
                } else if (loadFromResources) {
                    this.bitmapSheets[bitmapIndex] = new IkarBitmap(jarInflater.getAssetPathPrefix() + imagePath, palettePath);
                } else if (!this.loadComplete || jarInflater.entryExists(imagePath)) {
                    this.bitmapSheets[bitmapIndex] = IkarBitmap.decodeFromBytes(IkarBitmap.mergeGifPaletteIntoImage(jarInflater.readEntryBytes(imagePath), palettePath != null ? jarInflater.readEntryBytes(palettePath) : null));
                }
                if ((this.retainAssetNameFlags & 1) != 0 && this.bitmapSheets[bitmapIndex] != null) {
                    this.bitmapSheets[bitmapIndex].setDebugLabel(imagePath);
                }
            }
            bitmapIndex++;
            this.loadProgressCounter++;
        }
        String[] dedupeSebPaths = new String[this.manifestLines[1].length];
        int sebIndex = 0;
        while (sebIndex < this.manifestLines[1].length) {
            if (shouldLoadManifestLine(this.manifestLines[1][sebIndex])) {
                String[] sebFlagParts = IkarStringUtil.splitAndTrim(basenameOfPath(this.manifestLines[1][sebIndex]), ",");
                boolean flipU = false;
                boolean flipV = false;
                int animGroupIndex = 0;
                for (int sebFlagIndex = 1; sebFlagIndex < sebFlagParts.length; sebFlagIndex++) {
                    char flagChar = sebFlagParts[sebFlagIndex].charAt(0);
                    if (flagChar == 'u') {
                        flipU = true;
                    } else if (flagChar == 'v') {
                        flipV = true;
                    } else if (flagChar == 'c') {
                        animGroupIndex = Integer.parseInt(sebFlagParts[sebFlagIndex].substring(1));
                    }
                }
                String sebPath = sebFlagParts[0];
                dedupeSebPaths[sebIndex] = sebPath;
                SebAnimation sharedAnim = null;
                int priorSebIndex = 0;
                while (true) {
                    if (priorSebIndex >= sebIndex) {
                        break;
                    }
                    try {
                        if (sebPath.equals(dedupeSebPaths[priorSebIndex])) {
                            sharedAnim = this.sebAnimations[priorSebIndex];
                            break;
                        }
                        priorSebIndex++;
                    } catch (Exception e2) {
                        IkarLogUtil.logError("loadSeb failed:" + sebPath, e2);
                    }
                }
                if (sharedAnim == null) {
                    this.sebAnimations[sebIndex] = new SebAnimation(jarInflater.readEntryBytes(sebPath));
                } else {
                    this.sebAnimations[sebIndex] = new SebAnimation(sharedAnim);
                }
                if ((this.retainAssetNameFlags & 2) != 0) {
                    this.sebAnimations[sebIndex].setAssetName(sebPath);
                }
                this.sebAnimations[sebIndex].ownerAssetPack = this;
                this.sebAnimations[sebIndex].setFlipFlags(flipU, flipV);
                if (animGroupIndex > 0) {
                    this.sebAnimations[sebIndex].setAnimGroupIndex(animGroupIndex);
                }
            }
            sebIndex++;
            this.loadProgressCounter++;
        }
        int soundIndex = 0;
        while (soundIndex < this.manifestLines[2].length) {
            if (shouldLoadManifestLine(this.manifestLines[2][soundIndex])) {
                String soundPathLower = IkarBootConfig.normalizeAssetExtension(this.manifestLines[2][soundIndex].toLowerCase());
                int soundExtIndex = 0;
                while (true) {
                    if (soundExtIndex >= SOUND_EXTENSIONS.length) {
                        soundExtIndex = -1;
                        break;
                    } else if (soundPathLower.endsWith(SOUND_EXTENSIONS[soundExtIndex])) {
                        break;
                    } else {
                        soundExtIndex++;
                    }
                }
                if (soundExtIndex != -1) {
                    String soundBasename = basenameOfPath(this.manifestLines[2][soundIndex]);
                    try {
                        String normalizedSoundPath = IkarBootConfig.normalizeAssetExtension(soundBasename);
                        switch (soundExtIndex) {
                            case 5:
                                loadedClip = JetPlayerClip.createFromResourceName(normalizedSoundPath);
                                break;
                            case 6:
                                loadedClip = MediaPlayerClip.createFromResourceName(normalizedSoundPath);
                                break;
                            default:
                                loadedClip = null;
                                break;
                        }
                        this.soundClips[soundIndex] = loadedClip;
                        if ((this.retainAssetNameFlags & 4) != 0) {
                            this.soundClips[soundIndex].setClipLabel(soundBasename);
                        }
                    } catch (Exception e3) {
                        IkarLogUtil.logError("loadSound failed:" + soundBasename, e3);
                    }
                }
            }
            soundIndex++;
            this.loadProgressCounter++;
        }
        if (!this.loadComplete) {
            for (int manifestKindIndex = 0; manifestKindIndex < manifestSlotIndices.length; manifestKindIndex++) {
                int slotCount = manifestSlotIndices[manifestKindIndex].length;
                for (int slotIndex = 0; slotIndex < manifestSlotIndices[manifestKindIndex].length; slotIndex++) {
                    if (manifestSlotIndices[manifestKindIndex][slotIndex] + 1 > slotCount) {
                        slotCount = manifestSlotIndices[manifestKindIndex][slotIndex] + 1;
                    }
                }
                for (int lineIndex = 0; lineIndex < manifestSlotIndices[manifestKindIndex].length; lineIndex++) {
                    int nextFreeSlot = 0;
                    while (manifestSlotIndices[manifestKindIndex][lineIndex] == -1) {
                        boolean slotTaken = false;
                        for (int slotProbeIndex = 0; slotProbeIndex < manifestSlotIndices[manifestKindIndex].length; slotProbeIndex++) {
                            if (manifestSlotIndices[manifestKindIndex][slotProbeIndex] == nextFreeSlot) {
                                slotTaken = true;
                            }
                        }
                        if (!slotTaken) {
                            manifestSlotIndices[manifestKindIndex][lineIndex] = nextFreeSlot;
                        }
                        nextFreeSlot++;
                    }
                }
                String[] reindexedManifestLines = new String[slotCount];
                for (int manifestLineIndex = 0; manifestLineIndex < this.manifestLines[manifestKindIndex].length; manifestLineIndex++) {
                    reindexedManifestLines[manifestSlotIndices[manifestKindIndex][manifestLineIndex]] = this.manifestLines[manifestKindIndex][manifestLineIndex];
                }
                this.manifestLines[manifestKindIndex] = reindexedManifestLines;
                if (manifestKindIndex == 0) {
                    IkarBitmap[] reindexedSheets = new IkarBitmap[slotCount];
                    for (int bitmapReindex = 0; bitmapReindex < this.bitmapSheets.length; bitmapReindex++) {
                        reindexedSheets[manifestSlotIndices[manifestKindIndex][bitmapReindex]] = this.bitmapSheets[bitmapReindex];
                    }
                    this.bitmapSheets = reindexedSheets;
                } else if (manifestKindIndex == 1) {
                    SebAnimation[] reindexedAnims = new SebAnimation[slotCount];
                    for (int animReindex = 0; animReindex < this.sebAnimations.length; animReindex++) {
                        reindexedAnims[manifestSlotIndices[manifestKindIndex][animReindex]] = this.sebAnimations[animReindex];
                    }
                    this.sebAnimations = reindexedAnims;
                }
            }
        }
        if (this.bitmapSheets != null) {
            for (int atlasIndex = 0; atlasIndex < this.bitmapSheets.length; atlasIndex++) {
                if (this.bitmapSheets[atlasIndex] != null) {
                    String bitmapBasename = IkarStringUtil.splitAndTrim(basenameOfPath(this.manifestLines[0][atlasIndex]), ",")[0];
                    String atlasOptPath = bitmapBasename.substring(0, bitmapBasename.length() - 3) + "opt";
                    if (jarInflater.entryExists(atlasOptPath)) {
                        this.bitmapSheets[atlasIndex].loadAtlasMetadata(jarInflater.readEntryBytes(atlasOptPath), this.bitmapSheets);
                    }
                }
            }
        }
        this.loadComplete = true;
    }

    private boolean shouldLoadManifestLine(String manifestLine) {
        if (manifestLine == null || manifestLine.length() == 0) {
            return false;
        }
        return (manifestLine.indexOf("\\") == -1 && manifestLine.indexOf("/") == -1) ? !this.loadComplete : this.loadComplete;
    }

    private static String basenameOfPath(String path) {
        int lastBackslash = path.lastIndexOf(92);
        if (lastBackslash != -1) {
            path = path.substring(lastBackslash + 1);
        }
        int lastSlash = path.lastIndexOf(47);
        if (lastSlash != -1) {
            path = path.substring(lastSlash + 1);
        }
        return path.trim();
    }

    public final void disposeAll() {
        for (int soundIndex = this.soundClips.length - 1; soundIndex >= 0; soundIndex--) {
            if (this.soundClips[soundIndex] != null) {
                this.soundClips[soundIndex].dispose();
            }
            this.soundClips[soundIndex] = null;
        }
        for (int sebIndex = this.sebAnimations.length - 1; sebIndex >= 0; sebIndex--) {
            if (this.sebAnimations[sebIndex] != null) {
                this.sebAnimations[sebIndex].resetSebParser();
            }
            this.sebAnimations[sebIndex] = null;
        }
        for (int bitmapIndex = this.bitmapSheets.length - 1; bitmapIndex >= 0; bitmapIndex--) {
            if (this.bitmapSheets[bitmapIndex] != null) {
                this.bitmapSheets[bitmapIndex].dispose();
            }
            this.bitmapSheets[bitmapIndex] = null;
        }
        resetPack();
    }

    public final void loadFromDirectory(String directoryPath) {
        int dotIndex = directoryPath.lastIndexOf(46);
        if (dotIndex != -1) {
            directoryPath = directoryPath.substring(0, dotIndex);
        }
        if (directoryPath.equals("sound")) {
            directoryPath = "/res/raw";
        }
        JarInflater jarInflater = null;
        try {
            jarInflater = new JarInflater(directoryPath);
            parseManifestFiles(jarInflater);
            loadAssetsFromArchive(jarInflater);
        } catch (Throwable ex) {
        } finally {
            if (jarInflater != null) {
                jarInflater.release();
            }
        }
    }

    public final void blitArchiveAnimStrip(IkarCanvas canvas, float stripY) {
        this.sebAnimations[1].blitAnimationStrip(canvas, stripY, this.bitmapSheets);
    }

    public final void blitArchiveAnimFrame(IkarCanvas canvas, float posX, float posY, int frameIndex) {
        this.sebAnimations[0].blitAnimationAt(canvas, posX, posY, this.bitmapSheets, frameIndex % this.sebAnimations[0].getAnimFrameCount());
    }

    public final void loadFromBytes(byte[] archiveBytes) {
        JarInflater jarInflater = null;
        try {
            jarInflater = new JarInflater(archiveBytes);
            parseManifestFiles(jarInflater);
            loadAssetsFromArchive(jarInflater);
        } catch (Throwable ex) {
        } finally {
            if (jarInflater != null) {
                jarInflater.release();
            }
        }
    }
}
