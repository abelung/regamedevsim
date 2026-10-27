package game;

import java.io.InputStream;
import ikar.android.content.SaveDataStore;
import ikar.android.content.GameAssetLoader;
import kui.IkarMessageDialog;
import kui.IkarFontContext;
import kui.IkarCanvas;
import kui.IkarBitmap;
import kui.AssetPackLoader;
import kui.SoundPlayer;
import ikar.android.util.JarInflater;
import ikar.android.util.UiStringTable;
import ikar.android.util.BinaryStreamUtil;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.RdgsLog;
import ikar.android.boot.IkarBootConfig;
import runtime.GameRuntime;
import gameui.SystemUiBar;

public final class BootLoadScene extends IkarGameScene implements Runnable {

    static IkarFontContext bootSplashBitmap;

    private static final int[][] BOOT_SOFTKEY_BINDINGS = {new int[]{0, 0}, new int[]{0, 0}, new int[]{0, 0}, new int[]{0, 0}, new int[]{0, 0}};

    private int loadingDotAnimFrame;

    private int loadStepIndex;

    private int loadPhaseFlag;

    private int loadProgressCounter;

    private GameScreenLayer bootGameUiLayer;

    private String statusMessage;

    private Thread bootLoadThread;

    private Exception bootLoadException;

    private AssetPackLoader bootAssetPack;

    private enum BootPhase {
        INIT,
        LOADING,
        AUTHENTICATING,
        ERROR,
        COMPLETE
    }

    private BootPhase bootPhase;

    public BootLoadScene() {
        super(0);
    }

    private void setBootSoftkeys(BootPhase phase) {
        int[] bootSoftkeyBindingRow = BOOT_SOFTKEY_BINDINGS[phase.ordinal()];
        setSoftkeyLabels(GameRuntime.softkeyLabels[bootSoftkeyBindingRow[0]], GameRuntime.softkeyLabels[bootSoftkeyBindingRow[1]]);
        this.bootPhase = phase;
        this.loadingDotAnimFrame = 0;
    }

    private void drawBootProgressBar(IkarCanvas canvas) {
        int bootDisplayPhase = GameSimulation.textures.backgroundLoadKind;
        if (bootSplashBitmap == null) {
            bootSplashBitmap = new IkarFontContext();
            if (!UiStringTable.isJapaneseLocale()) {
                bootSplashBitmap.setTypefaceStyle(1);
                bootSplashBitmap.setTypefaceFamilyIndex(2);
            }
        }
        canvas.setFontContext(bootSplashBitmap);
        canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
        canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
        canvas.fillRect(0.0f, 0.0f, 240.0f, 240.0f);
        for (int gradientRowIndex = 0; gradientRowIndex <= 50; gradientRowIndex++) {
            canvas.setDrawColor(IkarCanvas.rgbColor(125 - ((gradientRowIndex * 105) / 50), 142 - ((gradientRowIndex * 82) / 50), 168 - ((gradientRowIndex * 48) / 50)));
            GameUiDrawUtil.fillUiRect(canvas, 60, gradientRowIndex + 95, 120, 1);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(10, 30, 70));
        canvas.drawRectOutline(60.0f, 95.0f, 121.0f, 51.0f);
        canvas.setDrawColor(IkarCanvas.rgbColor(125, 145, 185));
        canvas.drawRectOutline(61.0f, 96.0f, 118.0f, 48.0f);
        canvas.setDrawColor(IkarCanvas.rgbColor(225, 225, 255));
        canvas.drawRectOutline(60.0f, 95.0f, 120.0f, 50.0f);
        int progressBarStepCount = bootDisplayPhase == 0 ? GameSimulation.boot.bootLoadSkipTitleAssets == 0 ? 7 : 102 : 19;
        int progressBarFillWidth = (GameSimulation.boot.textureLoadCounter * 72) / progressBarStepCount;
        if (bootDisplayPhase <= 1) {
            canvas.setDrawColor(IkarCanvas.rgbColor(64, 40, 50));
            GameUiDrawUtil.fillUiRect(canvas, 76, 131, progressBarFillWidth, 4);
            canvas.setDrawColor(IkarCanvas.rgbColor(234, 63, 60));
            GameUiDrawUtil.fillUiRect(canvas, 76, 130, progressBarFillWidth, 1);
            canvas.setDrawColor(IkarCanvas.rgbColor(235, 82, 80));
            GameUiDrawUtil.fillUiRect(canvas, 76, 131, progressBarFillWidth, 1);
            canvas.setDrawColor(IkarCanvas.rgbColor(235, 110, 107));
            GameUiDrawUtil.fillUiRect(canvas, 76, 132, progressBarFillWidth, 1);
            canvas.setDrawColor(IkarCanvas.rgbColor(237, 139, 138));
            GameUiDrawUtil.fillUiRect(canvas, 76, 133, progressBarFillWidth, 1);
        }
        GameUiDrawUtil.blitSprite(canvas, this.bootAssetPack.bitmapSheets[0], 154, 106, 0, 0, 15, 27);
        GameSimulation.boot.bootLoadSpinnerFrame = (GameSimulation.boot.bootLoadSpinnerFrame + 1) % 4;
        String bootStatusLabel = "Starting app";
        for (int spinnerDotIndex = 0; spinnerDotIndex < GameSimulation.boot.bootLoadSpinnerFrame; spinnerDotIndex++) {
            bootStatusLabel = bootStatusLabel + ".";
        }
        if (bootDisplayPhase <= 2) {
            canvas.setDrawColor(IkarCanvas.rgbColor(20, 60, 120));
            GameUiDrawUtil.drawUiText(canvas, bootStatusLabel, 76, 119);
            canvas.setDrawColor(IkarCanvas.rgbColor(240, 240, 240));
            GameUiDrawUtil.drawUiText(canvas, bootStatusLabel, 76, 120);
        }
    }

    @Override
    public final void renderScene(IkarCanvas canvas) {
        int animDotThreshold = 4;
        super.renderScene(canvas);
        canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
        canvas.fillRect(0.0f, 0.0f, this.uiBridge.getViewportWidth(), this.uiBridge.getViewportHeight());
        canvas.setTranslate((this.uiBridge.getViewportWidth() - 240) / 2, (this.uiBridge.getViewportHeight() - 240) / 2);
        if (this.bootPhase != BootPhase.INIT) {
            if (this.bootPhase == BootPhase.LOADING || this.bootPhase == BootPhase.AUTHENTICATING) {
                String bootStatusLabel = "Starting app";
                while (animDotThreshold < this.loadingDotAnimFrame) {
                    bootStatusLabel = bootStatusLabel + ".";
                    animDotThreshold += 4;
                }
                drawBootProgressBar(canvas);
            }
        }
        canvas.setTranslate(0, 0);
    }

    @Override
    public final boolean initScene() {
        super.initScene();
        if (!this.runtime.loadSystemSaveTemplate()) {
            SaveDataStore.migrateLegacySaves();
            this.runtime.resetActiveSaveSlot();
            this.runtime.gameSim.wipePrimarySaveSlot();
        }
        this.surfaceHolder.resetDoubleTapWindow();
        this.surfaceHolder.resetBackKeyGraceFrames();
        this.bootAssetPack = new AssetPackLoader();
        this.bootAssetPack.loadFromBytes(GameAssetLoader.readAssetBytes("load.dat"));
        this.loadStepIndex = 0;
        SystemUiBar.getInstance().setSoftkeyBarLayoutMode(this.runtime.activeSaveSlot.saveSlotIntFields[13]);
        setBootSoftkeys(BootPhase.INIT);
        this.statusMessage = null;
        this.bootLoadThread = new Thread(this);
        this.bootLoadThread.start();
        return true;
    }

    @Override
    public final boolean tickScene() {
        super.tickScene();
        if (this.surfaceHolder.consumeKeyReleased(2)) {
            IkarBootConfig.bootLoadDebugToggle = !IkarBootConfig.bootLoadDebugToggle;
        }
        this.loadingDotAnimFrame = (this.loadingDotAnimFrame + 1) % 16;
        if (this.bootPhase != BootPhase.ERROR) {
            if (this.bootPhase == BootPhase.COMPLETE) {
                this.tickLoop.resetToScene(this.runtime.officeScreen);
            }
            try {
                Thread.sleep(50L);
            } catch (InterruptedException e) {
            }
            return true;
        }
        if (this.bootGameUiLayer != null) {
            this.tickLoop.clearSceneStack();
            if ((this.surfaceHolder.getKeysDownThisFrame() & 2048) == 0) {
                return true;
            }
            return true;
        }
        if (this.runtime.dataArchive != null) {
            this.bootGameUiLayer = GameScreenLayer.createMessageDialog(this.statusMessage);
            return this.tickLoop.pushScene(null, this.bootGameUiLayer);
        }
        IkarMessageDialog messageDialog = new IkarMessageDialog(0, "Error");
        messageDialog.setMessageContent(this.statusMessage);
        messageDialog.showDialogAndWait();
        this.tickLoop.clearSceneStack();
        if ((this.surfaceHolder.getKeysDownThisFrame() & 2048) == 0) {
            return true;
        }
        return true;
    }

    @Override
    public final boolean destroyScene() {
        super.destroyScene();
        if (this.bootAssetPack != null) {
            this.bootAssetPack.disposeAll();
        }
        this.bootAssetPack = null;
        return true;
    }

    @Override
    public final void run() {
        boolean applyBootVolumePreset;
        String zzDataTextBlob;
        InputStream zzDataInputStream;
        this.loadPhaseFlag = 0;
        this.loadProgressCounter = 0;
        try {
            if (this.bootPhase == BootPhase.INIT) {
                try {
                    if (this.runtime.activeSaveSlot.saveSlotIntFields[0] < 120) {
                        this.runtime.activeSaveSlot.saveSlotIntFields[0] = 120;
                        this.runtime.saveGame();
                    }
                    this.runtime.activeSaveSlot.saveSlotIntFields[5] = this.runtime.activeSaveSlot.saveSlotIntFields[5] - 1;
                    this.runtime.saveGame();
                    setBootSoftkeys(BootPhase.LOADING);
                } catch (Exception e) {
                    RdgsLog.e("BootLoadScene INIT failed", e);
                    this.bootLoadException = e;
                    this.statusMessage = "Load failed.";
                    setBootSoftkeys(BootPhase.ERROR);
                    this.bootLoadThread = null;
                    return;
                }
            }
            if (this.bootPhase == BootPhase.LOADING) {
                try {
                    this.loadPhaseFlag = 4;
                    this.loadProgressCounter = 0;
                    if (this.runtime.dataArchive != null) {
                        this.runtime.dataArchive.disposeAll();
                    }
                    SaveDataStore.openStore(1).readSlot(0);
                    SaveDataStore.releaseStore();
                    this.loadProgressCounter++;
                    if (this.runtime.dataArchive != null) {
                        this.runtime.dataArchive.disposeAll();
                    }
                    this.runtime.dataArchive = new AssetPackLoader();
                    this.runtime.dataArchive.loadFromBytes(SaveDataStore.readBytes(1, 1));
                    this.loadProgressCounter++;
                    if (this.runtime.gameImagePack != null) {
                        this.runtime.gameImagePack.disposeAll();
                    }
                    this.runtime.gameImagePack = new AssetPackLoader();
                    this.runtime.gameImagePack.loadFromBytes(SaveDataStore.readBytes(1, 2));
                    this.loadProgressCounter++;
                    if (this.runtime.soundImagePack != null) {
                        this.runtime.soundImagePack.disposeAll();
                    }
                    this.runtime.soundImagePack = null;
                    this.runtime.soundImagePack = new AssetPackLoader();
                    this.runtime.soundImagePack.loadFromDirectory(GameRuntime.assetArchiveGroups[1][3]);
                    for (int bgmClipIndex = 0; bgmClipIndex < GameRuntime.bgmTrackIndices.length; bgmClipIndex++) {
                        this.runtime.soundImagePack.soundClips[GameRuntime.bgmTrackIndices[bgmClipIndex]].enableLoop();
                        this.runtime.soundImagePack.soundClips[GameRuntime.bgmTrackIndices[bgmClipIndex]].setChannelIndex(0);
                    }
                    for (int sfxClipIndex = 0; sfxClipIndex < GameRuntime.sfxTrackIndices.length; sfxClipIndex++) {
                        this.runtime.soundImagePack.soundClips[GameRuntime.sfxTrackIndices[sfxClipIndex]].setChannelIndex(1);
                    }
                    this.loadProgressCounter++;
                    if (GameSimulation.boot.simulationRunning == 0) {
                        this.runtime.gameSim.loadOrResetGame(0, -1);
                        if (GameSimulation.boot.bootSceneTransitionFlag != 0) {
                            GameSimulation.boot.bootSceneTransitionFlag = 0;
                        }
                        GameSimulation.economy.secondarySessionFlag++;
                        GameSimulation.boot.textureLoadCounter = 0;
                        try {
                            if (GameSimulation.boot.bootLoadProgressTicks >= 120) {
                                applyBootVolumePreset = false;
                            } else {
                                this.runtime.gameSim.queueBackgroundTextureLoad(2);
                                if (GameSimulation.economy.secondarySessionFlag != 0) {
                                    GameSimulation.refreshSeatedStaffSprites();
                                }
                                GameSimulation.refreshSeatedStaffSprites();
                                this.runtime.gameSim.queueBackgroundTextureLoad(0);
                                GameSimulation.audio.soundVolumeLevels[0] = 4;
                                GameSimulation.audio.soundVolumeLevels[1] = 4;
                                GameSimulation.boot.bootLoadProgressTicks = 120;
                                applyBootVolumePreset = true;
                            }
                            GameSimulation.boot.textureLoadCounter = 0;
                            GameSimulation.sprites.faceSpriteTextures = new IkarBitmap[36];
                            for (int faceSpriteIndex = 0; faceSpriteIndex < GameSimulation.sprites.faceSpriteTextures.length; faceSpriteIndex++) {
                                GameSimulation.sprites.faceSpriteTextures[faceSpriteIndex] = this.runtime.findTextureByName("face_" + faceSpriteIndex + ".png");
                            }
                            this.runtime.gameSim.queueBackgroundTextureLoad(1);
                            this.runtime.gameSim.queueBackgroundTextureLoad(1);
                            this.runtime.gameSim.queueBackgroundTextureLoad(1);
                            for (int bodySpriteIndex = 0; bodySpriteIndex < 25; bodySpriteIndex++) {
                                GameSimulation.sprites.bodySpriteTextures[bodySpriteIndex] = this.runtime.findTextureByName(GameSimulation.textures.spriteBaseNames[bodySpriteIndex + 0] + ".png");
                            }
                            GameSimulation.textures.loadCoreUiSheets(this.runtime);
                            for (int coreUiSheetLoadStep = 0; coreUiSheetLoadStep < 6; coreUiSheetLoadStep++) {
                                this.runtime.gameSim.queueBackgroundTextureLoad(1);
                            }
                            GameSimulation.speechBubbles.spriteSheet = this.runtime.findTextureByName(GameSimulation.textures.spriteBaseNames[43] + ".png");
                            this.runtime.gameSim.queueBackgroundTextureLoad(1);
                            GameSimulation.sprites.officeSpriteSheets[0] = this.runtime.findTextureByName(GameSimulation.textures.spriteBaseNames[77] + ".png");
                            this.runtime.gameSim.queueBackgroundTextureLoad(1);
                            GameSimulation.sprites.officeSpriteSheets[1] = this.runtime.findTextureByName(GameSimulation.textures.spriteBaseNames[25] + ".png");
                            this.runtime.gameSim.queueBackgroundTextureLoad(1);
                            GameSimulation.sprites.officeSpriteSheets[2] = this.runtime.findTextureByName(GameSimulation.textures.spriteBaseNames[26] + ".png");
                            this.runtime.gameSim.queueBackgroundTextureLoad(1);
                            GameSimulation.speechBubbles.bugBubbleTexture = this.runtime.findTextureByName("bugbubble.png");
                            this.runtime.gameSim.queueBackgroundTextureLoad(1);
                            byte[] zzDataJarBytes = SaveDataStore.openStore(1).readSlot(0);
                            SaveDataStore.releaseStore();
                            byte[] zzDataRawBytes = null;
                            zzDataInputStream = null;
                            try {
                                JarInflater jarInflater = new JarInflater(zzDataJarBytes);
                                try {
                                    zzDataInputStream = jarInflater.openEntryStream(ZzDataStringTable.TEXT_FILE_NAME);
                                    zzDataRawBytes = BinaryStreamUtil.readAllBytes(zzDataInputStream);
                                } finally {
                                    if (zzDataInputStream != null) {
                                        try {
                                            zzDataInputStream.close();
                                        } catch (Exception closeEx) {
                                            closeEx.printStackTrace();
                                        }
                                    }
                                }
                            } catch (Exception ex) {
                                ex.printStackTrace();
                            }
                            zzDataTextBlob = new String(zzDataRawBytes);
                            GameSimulation.zzData.loadFromTextBlob(zzDataTextBlob);
                            GameSimulation.zzData.applyRdgsPatches();
                            this.runtime.gameSim.queueBackgroundTextureLoad(1);
                            if (GameSimulation.boot.bootLoadTextureWarmupFlag == 0) {
                                GameSimulation.boot.bootLoadTextureWarmupFlag = 1;
                                this.runtime.gameSim.initNewGameWorldState();
                            }
                            GameSimulation.zzData.applyWalkMotionLut(GameSimulation.walkMotionLut);
                            GameSimulation.zzData.applyThemeConsoleCompatGrid(GameSimulation.catalog);
                            this.runtime.gameSim.queueBackgroundTextureLoad(1);
                            GameSimulation.menuNav.listRowIndex = 0;
                            if (GameSimulation.economy.companySaveActive != 1 || GameSimulation.boot.gameSessionActive == 1) {
                                GameSimulation.menuNav.listRowIndex = 1;
                            }
                            if (applyBootVolumePreset) {
                                GameSimulation.audio.soundVolumeLevels[0] = 3;
                                GameSimulation.audio.soundVolumeLevels[1] = 3;
                                if (GameSimulation.speechBubbles.presetWriteIndex == 0) {
                                    GameSimulation.speechBubbles.presetWriteIndex = 120;
                                }
                            }
                            this.runtime.gameSim.queueBackgroundTextureLoad(1);
                            this.runtime.gameSim.commitCompanySavePhase(0);
                            this.runtime.gameSim.queueBackgroundTextureLoad(1);
                            GameSimulation.audio.savedBgmTrackIndex = 0;
                            SoundPlayer soundPlayer = SoundPlayer.getInstance();
                            soundPlayer.setChannelVolume(0, GameSimulation.audio.soundVolumeLevels[0] * 51);
                            soundPlayer.setChannelMuted(0, GameSimulation.audio.soundVolumeLevels[0] != 0);
                            soundPlayer.setChannelVolume(1, GameSimulation.audio.soundVolumeLevels[1] * 51);
                            soundPlayer.setChannelMuted(1, GameSimulation.audio.soundVolumeLevels[1] != 0);
                            GameSimulation.screenNav.tutorialPhase = 5;
                            GameSimulation.audio.savedBgmTrackIndex = 3;
                            this.runtime.gameSim.playAudioTrack(0, GameSimulation.audio.savedBgmTrackIndex);
                            this.runtime.gameSim.queueBackgroundTextureLoad(1);
                            GameSimulation.boot.simulationRunning = 1;
                            this.runtime.gameSim.updateSoftkeyBar();
                            if (GameSimulation.boot.bootLoadOffscreenBitmap != null) {
                                GameSimulation.boot.bootLoadOffscreenBitmap = null;
                            }
                        } catch (Exception e5) {
                            e5.printStackTrace();
                            throw e5;
                        }
                    }
                    this.loadProgressCounter++;
                    this.runtime.saveGame();
                } catch (Exception e6) {
                    RdgsLog.e("BootLoadScene LOADING failed", e6);
                    this.bootLoadException = e6;
                    this.statusMessage = "Load failed.";
                    setBootSoftkeys(BootPhase.ERROR);
                    this.bootLoadThread = null;
                    return;
                }
            }
            setBootSoftkeys(BootPhase.COMPLETE);
            this.bootLoadThread = null;
        } catch (RuntimeException | Error bootError) {
            RdgsLog.e("BootLoadScene.run uncaught", bootError);
            this.bootLoadThread = null;
            throw bootError;
        }
    }

    public final String toString() {
        return "BootLoadScene:" + this.bootPhase.name();
    }
}
