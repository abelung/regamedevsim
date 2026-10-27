package runtime;

import java.lang.reflect.Array;
import java.util.Random;
import ikar.android.scene.IkarScene;
import ikar.android.content.AssetReader;
import ikar.android.content.IkarHttpClient;
import ikar.android.content.SaveDataStore;
import ikar.android.content.GameAssetLoader;
import kui.IkarFontContext;
import kui.IkarCanvas;
import kui.IkarBitmap;
import kui.AssetPackLoader;
import kui.IApplication;
import kui.SoundPlayer;
import kui.IkarSurfaceView;
import ikar.android.util.XorCipherUtil;
import ikar.android.util.SaveSlotBundle;
import ikar.android.boot.IkarBootConfig;
import org.rdgs.gamedev.Main;
import ikar.android.util.RdgsLog;
import game.GameTickLoop;
import game.GameSimulation;
import game.TitleOfficeScene;
import game.BootLoadScene;
import gameui.UiLayerCoordinator;

public final class GameRuntime {

    public static int saveSlotOffset;

    public SaveSlotBundle lastSaveError;

    public String devicePlatform;

    public boolean runtimeInitComplete;

    public IkarBitmap offscreenBitmap;

    public IkarCanvas offscreenCanvas;

    public BootLoadScene bootScene;

    public TitleOfficeScene officeScreen;

    public GameSimulation gameSim;

    public AssetPackLoader dataArchive;

    public AssetPackLoader gameImagePack;

    public AssetPackLoader soundImagePack;

    public SaveSlotBundle activeSaveSlot;

    private static GameRuntime runtimeInstance = null;

    private static IkarSurfaceView surfaceHolder = null;

    public static String[] dataFileKeys = {"data1", "data2", "data3", "data4", "data5", "data6"};

    public static int[] saveSlotIndices = {0, 1};

    public static final String[][] assetArchiveGroups = {new String[]{"system", "save1", "auto1", "old_system", "old_save1", "old_auto1"}, new String[]{"xls", "com", "game", "sound"}};

    public static String storeListingUrl = null;

    public static final int[] bgmTrackIndices = {0, 1, 2, 3, 4, 5, 6};

    public static final int[] sfxTrackIndices = {7, 8, 9, 10, 11, 12, 13, 14, 15, 16};

    public static final String[] softkeyLabels = buildSoftkeyLabels();

    private static String[] buildSoftkeyLabels() {
        int maxIndex = 0;
        for (SoftkeyLabelId labelId : SoftkeyLabelId.values()) {
            if (labelId.legacyIndex > maxIndex) {
                maxIndex = labelId.legacyIndex;
            }
        }
        String[] labels = new String[maxIndex + 1];
        for (SoftkeyLabelId labelId : SoftkeyLabelId.values()) {
            labels[labelId.legacyIndex] = labelId.label;
        }
        return labels;
    }

    public static String softkeyLabel(SoftkeyLabelId labelId) {
        return labelId.label;
    }

    public static final SaveSlotBundle[] emptySaveSlotTemplates = new SaveSlotBundle[0];

    public static final int[] defaultSaveSlotInts = {120, 0, 0, 5, 5, 0, -1, -1, -1, -1, 0, -1, 0, 1, 0, 0, 0};

    public static final long[] defaultSaveSlotLongs = {0, 0, 0, 0};

    public static final String[] defaultSaveSlotStrings = {"No record", "No record", "", "", "5000", "5000", "", "", "5000", "5000", ""};

    public static final byte[][] defaultSaveSlotBytes = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, 1, 0);

    public static final SaveSlotBundle[] backupSaveSlotTemplates = {new SaveSlotBundle()};

    public static final int[] backupSaveSlotInts = new int[0];

    public static final long[] backupSaveSlotLongs = new long[0];

    public static final String[] backupSaveSlotStrings = {""};

    public static final byte[][] backupSaveSlotBytes = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, 1, 0);

    private static Random random = new Random();

    public int[] touchStateScratch = new int[3];

    public static GameRuntime getRuntime() {
        if (runtimeInstance == null) {
            GameRuntime runtime = new GameRuntime();
            runtimeInstance = runtime;
            surfaceHolder = IkarSurfaceView.getInstance();
            IApplication.getInstance();
            runtime.devicePlatform = IApplication.getMidpSystemProperty("microedition.platform");
            IApplication.getInstance();
            IApplication.getMidpSystemProperty("MIDlet-Jar-URL");
            IkarBootConfig.initPlatformUrls();
            storeListingUrl = null;
            try {
                SaveDataStore.setAssetArchivePaths(assetArchiveGroups[1]);
                GameAssetLoader.setAssetRootPrefix("rdgs/gamedev");
                int[] xorKeyIntWords = {857870592, 2003195204, -1146447480, -1122868};
                byte[] xorKeyBytes = new byte[xorKeyIntWords.length * 4];
                for (int wordIndex = 0; wordIndex < xorKeyIntWords.length; wordIndex++) {
                    int word = xorKeyIntWords[wordIndex];
                    int base = wordIndex * 4;
                    xorKeyBytes[base] = (byte) (word & 255);
                    xorKeyBytes[base + 1] = (byte) ((word >> 8) & 255);
                    xorKeyBytes[base + 2] = (byte) ((word >> 16) & 255);
                    xorKeyBytes[base + 3] = (byte) ((word >> 24) & 255);
                }
                XorCipherUtil.setXorKey(xorKeyBytes);
                SaveDataStore.migrateFilesToPreferences();
            } catch (Exception e) {
                e.printStackTrace();
            }
            AssetReader.setIntegrityHashPairs(new long[]{4188198356L, 3159683939L, 397312356, 883144927, 1348013988, 1134495816, 1766122277, 3536909391L, 3309258413L, 2279954101L});
            UiLayerCoordinator.initUiLayers();
            IkarBitmap canvasProbeBitmap = null;
            IkarCanvas canvasProbe = null;
            try {
                canvasProbeBitmap = IkarBitmap.createRgb565Scaled(4, 4);
                canvasProbe = canvasProbeBitmap.createCanvas();
                canvasProbe.setDrawColor(IkarCanvas.rgbColor(0, 0, 0));
                canvasProbe.fillRect(0.0f, 0.0f, 4.0f, 4.0f);
                canvasProbe.setBlendMode(1, 128, 128);
                canvasProbe.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
                canvasProbe.fillRect(0.0f, 0.0f, 4.0f, 4.0f);
                canvasProbe.setBlendMode(0, 255, 0);
                runtime.runtimeInitComplete = false;
                runtime.bootScene = new BootLoadScene();
                runtime.officeScreen = new TitleOfficeScene();
                runtime.gameSim = new GameSimulation();
            } finally {
                if (canvasProbe != null) {
                    canvasProbe.releaseCanvas();
                }
                if (canvasProbeBitmap != null) {
                    canvasProbeBitmap.dispose();
                }
            }
        }
        return runtimeInstance;
    }

    public static void drawPanelBorder(IkarCanvas canvas, int panelLeft, int panelTop, int panelRight, int panelBottom) {
        canvas.setDrawColor(IkarCanvas.rgbColor(223, 238, 255));
        canvas.fillRect(panelLeft, panelTop, panelRight - panelLeft, panelBottom - panelTop);
        canvas.setDrawColor(IkarCanvas.rgbColor(223, 238, 255));
        canvas.setDrawColor(IkarCanvas.rgbColor(128, 184, 255));
        canvas.drawRectOutline(panelLeft + 1, panelTop + 1, (panelRight - panelLeft) - 3, (panelBottom - panelTop) - 3);
    }

    public static void drawCenteredDialog(IkarCanvas canvas, int dialogContentHeight, int dialogClampOffsetY, String titleText) {
        IkarFontContext titleFontContext = canvas.copyFontContext();
        canvas.setDrawColor(IkarCanvas.rgbColor(27, 91, 167));
        canvas.drawRectOutline(9.0f, (((120 - (dialogContentHeight / 2)) - 1) + dialogClampOffsetY) - 1, 221.0f, dialogContentHeight + 2);
        canvas.setDrawColor(IkarCanvas.rgbColor(174, 206, 255));
        canvas.fillRect(10.0f, ((120 - (dialogContentHeight / 2)) - 1) + dialogClampOffsetY, 220.0f, dialogContentHeight - 1);
        canvas.setDrawColor(IkarCanvas.rgbColor(100, 167, 239));
        canvas.drawRectOutline(10.0f, ((120 - (dialogContentHeight / 2)) - 1) + dialogClampOffsetY, 219.0f, dialogContentHeight);
        canvas.setDrawColor(IkarCanvas.rgbColor(174, 206, 255));
        canvas.drawRectOutline(10.0f, ((120 - (dialogContentHeight / 2)) - 1) + dialogClampOffsetY, 218.0f, dialogContentHeight - 1);
        canvas.setDrawColor(IkarCanvas.rgbColor(140, 175, 242));
        canvas.fillRect(11.0f, (120 - (dialogContentHeight / 2)) + dialogClampOffsetY + 16, 218.0f, 1.0f);
        canvas.setDrawColor(IkarCanvas.rgbColor(192, 218, 195));
        canvas.fillRect(11.0f, (120 - (dialogContentHeight / 2)) + dialogClampOffsetY + 16 + 1, 218.0f, 1.0f);
        canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
        canvas.drawTextCenter(titleText, 120 - (titleFontContext.measureTextWidthPx(titleText) / 2), ((120 - (dialogContentHeight / 2)) - 1) + dialogClampOffsetY + 3);
    }

    public static boolean isSoftkeyAction(int softkeyLabelIndex) {
        return isSoftkeyAction(SoftkeyLabelId.fromLegacyIndex(softkeyLabelIndex));
    }

    public static boolean isSoftkeyAction(SoftkeyLabelId labelId) {
        String softkeyLeftLabel = surfaceHolder.getSoftkeyLeftLabel();
        String softkeyRightLabel = surfaceHolder.getSoftkeyRightLabel();
        if (softkeyLeftLabel.equals(labelId.label) && surfaceHolder.consumeKeyReleased(2097152)) {
            return true;
        }
        return softkeyRightLabel.equals(labelId.label) && surfaceHolder.consumeKeyReleased(4194304);
    }

    public static boolean isForegroundScene(IkarScene scene) {
        return scene == GameTickLoop.getInstance().getActiveScene();
    }

    /** Offline builds never contact a registration server. */
    public static byte[] postOfflineRegistrationAck(String companyNameParam, String registrationKind) {
        return new byte[0];
    }

    public static String getNetworkStatusMessage() {
        String detail = IkarHttpClient.getNetworkErrorMessage();
        return detail != null ? detail : "Network access is disabled.";
    }

    public final void startNewGameWithCompanyName(String companyName) {
        saveSlotOffset = 0;
        this.activeSaveSlot.saveSlotIntFields[10] = 0;
        IApplication app = IApplication.getInstance();
        if (app.getDisplayWidthPx() <= 480 || app.getDisplayHeightPx() <= 480) {
            this.activeSaveSlot.saveSlotIntFields[14] = 1;
        }
        surfaceHolder.setAllowVolumeKeyPassthrough(this.activeSaveSlot.saveSlotIntFields[14] == 1);
        saveGame();
        this.lastSaveError = new SaveSlotBundle(backupSaveSlotTemplates, backupSaveSlotInts, backupSaveSlotLongs, backupSaveSlotStrings, backupSaveSlotBytes);
        this.lastSaveError.saveSlotStringFields[0] = companyName;
    }

    public final void writeBackupSaveSlot(boolean isAutoSaveSlot) {
        SaveDataStore saveStore = null;
        try {
            saveStore = SaveDataStore.openStore(0);
            saveStore.writeSlot((isAutoSaveSlot ? 2 : 1) + saveSlotOffset, this.lastSaveError.toBytes());
            saveGame();
        } finally {
            if (saveStore != null) {
                SaveDataStore.releaseStore();
            }
        }
    }

    public final IkarBitmap findTextureByName(String textureFileName) {
        String[] manifestEntryNames = this.gameImagePack.manifestLines[0];
        for (int manifestEntryIndex = 0; manifestEntryIndex < manifestEntryNames.length; manifestEntryIndex++) {
            if (textureFileName.equals(manifestEntryNames[manifestEntryIndex])) {
                return this.gameImagePack.bitmapSheets[manifestEntryIndex];
            }
        }
        return null;
    }

    public final void resetActiveSaveSlot() {
        this.activeSaveSlot = new SaveSlotBundle(emptySaveSlotTemplates, defaultSaveSlotInts, defaultSaveSlotLongs, defaultSaveSlotStrings, defaultSaveSlotBytes);
    }

    public final void playBgmTrack(int clipIndex) {
        if (this.soundImagePack.soundClips[clipIndex].getPlaybackState() == 2) {
            return;
        }
        for (int bgmSlotIndex = 0; bgmSlotIndex < bgmTrackIndices.length; bgmSlotIndex++) {
            if (this.soundImagePack.soundClips[bgmTrackIndices[bgmSlotIndex]].getPlaybackState() == 2) {
                this.soundImagePack.soundClips[bgmTrackIndices[bgmSlotIndex]].stopAndRelease();
            }
        }
        SoundPlayer.getInstance().playClipIfAllowed(this.soundImagePack.soundClips[clipIndex]);
    }

    public final void loadSaveFromSlot(boolean isAutoSaveSlot) {
        int storeSlotIndex = (isAutoSaveSlot ? 2 : 1) + saveSlotOffset;
        SaveDataStore saveStore = null;
        saveSlotOffset = 0;
        this.activeSaveSlot.saveSlotIntFields[10] = 0;
        saveGame();
        try {
            saveStore = SaveDataStore.openStore(0);
            byte[] slotBytes = SaveDataStore.readBytes(0, storeSlotIndex);
            if (slotBytes == null || slotBytes.length <= 8) {
                RdgsLog.e("GameRuntime: loadSaveFromSlot empty or missing data storeSlot=" + storeSlotIndex);
            }
            this.lastSaveError = new SaveSlotBundle(backupSaveSlotTemplates, backupSaveSlotInts, backupSaveSlotLongs, backupSaveSlotStrings, backupSaveSlotBytes);
            this.lastSaveError.loadFromBytes(slotBytes);
            byte[] gameBlob = this.lastSaveError.saveBlobChunks[0];
            surfaceHolder.setAllowVolumeKeyPassthrough(this.activeSaveSlot.saveSlotIntFields[14] == 1);
        } catch (Exception e) {
            RdgsLog.e("GameRuntime: loadSaveFromSlot FAILED storeSlot=" + storeSlotIndex + " auto=" + isAutoSaveSlot, e);
            throw e;
        } finally {
            if (saveStore != null) {
                SaveDataStore.releaseStore();
            }
        }
    }

    public final void resumeSoundTrack(int clipIndex) {
        SoundPlayer soundPlayer = SoundPlayer.getInstance();
        if (this.soundImagePack.soundClips[clipIndex] != null) {
            if (this.soundImagePack.soundClips[clipIndex].getPlaybackState() == 3 || this.soundImagePack.soundClips[clipIndex].getPlaybackState() == 0) {
                soundPlayer.playClipIfAllowed(this.soundImagePack.soundClips[clipIndex]);
            }
        }
    }

    public final boolean loadSystemSaveTemplate() {
        SaveDataStore saveStore;
        try {
            saveStore = SaveDataStore.openStore(0);
            try {
                if (saveStore.getSlotCount() == 0) {
                    if (saveStore != null) {
                        SaveDataStore.releaseStore();
                    }
                    return false;
                }
                if (saveStore.getSlotCount() == 3) {
                    System.out.println("loadSystem\u3000" + saveStore.getSlotCount());
                    saveStore.allocateSlot();
                    saveStore.allocateSlot();
                    saveStore.allocateSlot();
                    System.out.println("loadSystem\u3000" + saveStore.getSlotCount());
                    byte[] systemSaveSlotBytes = saveStore.readSlot(0);
                    saveStore.writeSlot(3, systemSaveSlotBytes);
                    byte[] manualSaveSlotBytes = saveStore.readSlot(1);
                    saveStore.writeSlot(4, manualSaveSlotBytes);
                    byte[] autoSaveSlotBytes = saveStore.readSlot(2);
                    saveStore.writeSlot(5, autoSaveSlotBytes);
                    resetActiveSaveSlot();
                    this.activeSaveSlot.saveBlobChunks[0] = systemSaveSlotBytes;
                    saveGame();
                    this.lastSaveError = new SaveSlotBundle(backupSaveSlotTemplates, backupSaveSlotInts, backupSaveSlotLongs, backupSaveSlotStrings, backupSaveSlotBytes);
                    this.lastSaveError.saveBlobChunks[0] = manualSaveSlotBytes;
                    writeBackupSaveSlot(false);
                    this.lastSaveError = new SaveSlotBundle(backupSaveSlotTemplates, backupSaveSlotInts, backupSaveSlotLongs, backupSaveSlotStrings, backupSaveSlotBytes);
                    this.lastSaveError.saveBlobChunks[0] = autoSaveSlotBytes;
                    writeBackupSaveSlot(true);
                    this.activeSaveSlot = null;
                    this.lastSaveError = null;
                }
                if (saveStore != null) {
                    SaveDataStore.releaseStore();
                }
                resetActiveSaveSlot();
                this.activeSaveSlot.loadFromBytes(SaveDataStore.readBytes(0, 0));
                System.out.println("loadSystem\u3000" + (this.activeSaveSlot.saveBlobChunks == null));
                return true;
            } catch (Throwable th) {
                if (saveStore != null) {
                    SaveDataStore.releaseStore();
                }
                throw th;
            }
        } catch (Throwable th2) {
            return false;
        }
    }

    public final void saveGame() {
        SaveDataStore saveStore = null;
        try {
            saveStore = SaveDataStore.openStore(0);
            saveStore.writeSlot(0, this.activeSaveSlot.toBytes());
        } finally {
            if (saveStore != null) {
                SaveDataStore.releaseStore();
            }
        }
    }

    public final void openStoreListing(int jingleClipIndex) {
    }
}
