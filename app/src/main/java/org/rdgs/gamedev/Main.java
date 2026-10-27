package org.rdgs.gamedev;

import android.content.pm.ApplicationInfo;
import android.os.Bundle;
import ikar.android.boot.IkarBootConfig;
import ikar.android.scene.IkarSceneRunner;
import ikar.android.content.SaveDataStore;
import kui.IkarSoundClip;
import kui.IkarMessageDialog;
import kui.IkarCanvas;
import kui.IApplication;
import kui.SoundPlayer;
import kui.IkarSurfaceView;
import ikar.android.util.JarInflater;
import ikar.android.util.UiStringTable;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.RdgsLog;
import game.GameTickLoop;
import game.RdgsPerf;
import game.GameSimulation;
import game.ScreenNavigationState;
import game.RdgsDiag;
import game.RdgsGameLog;
import runtime.GameRuntime;

public class Main extends IApplication {

    public static IkarSoundClip activeAdOverlay;

    public static int adOverlayDismissTicks;

    public Main() {
        registerInstance(this);
    }

    public static void setAdOverlay(IkarSoundClip adOverlayClip) {
        GameRuntime.getRuntime();
        SoundPlayer soundPlayer = SoundPlayer.getInstance();
        activeAdOverlay = adOverlayClip;
        adOverlayDismissTicks = 20;
        if (activeAdOverlay != null) {
            soundPlayer.setChannelVolume(0, 0);
        } else {
            GameSimulation gameSim = GameRuntime.getRuntime().gameSim;
            soundPlayer.setChannelVolume(0, GameSimulation.audio.soundVolumeLevels[0] * 51);
        }
    }

    @Override
    protected final void runMainGameLoop() {
        GameRuntime runtime = GameRuntime.getRuntime();
        IkarSurfaceView surfaceView = IkarSurfaceView.getInstance();
        surfaceView.setNavBarColorArgb(IkarCanvas.rgbColor(70, 28, 142));
        GameTickLoop tickLoop = GameTickLoop.getInstance();
        surfaceView.attachToActivity(this);
        tickLoop.resetToScene(runtime.bootScene);

        JarInflater jarInflater = null;
        try {
            jarInflater = new JarInflater(SaveDataStore.readBytes(1, 0));
            String[] softkeyLines = IkarStringUtil.readArchiveLines(jarInflater, "softkey.txt");
            if (softkeyLines != null) {
                String[][] softkeyTableRows = new String[softkeyLines.length][];
                for (int rowIndex = 0; rowIndex < softkeyTableRows.length; rowIndex++) {
                    softkeyTableRows[rowIndex] = IkarStringUtil.splitString(softkeyLines[rowIndex], "\t", false);
                }
                UiStringTable.loadSoftkeyTable(softkeyTableRows);
            }
            String[] uiTextLines = IkarStringUtil.readArchiveLines(jarInflater, "text.txt");
            if (uiTextLines != null) {
                String[][] uiTextTableRows = new String[uiTextLines.length][];
                for (int rowIndex = 0; rowIndex < uiTextTableRows.length; rowIndex++) {
                    uiTextLines[rowIndex] = IkarStringUtil.replaceAllLiteral(uiTextLines[rowIndex], "\\n", "\n");
                    uiTextTableRows[rowIndex] = IkarStringUtil.splitString(uiTextLines[rowIndex], "\t", false);
                }
                UiStringTable.loadUiTextTable(uiTextTableRows);
            }
        } catch (Exception e) {
            RdgsLog.w("Main: softkey/text table load failed (non-fatal)", e);
        } finally {
            if (jarInflater != null) {
                jarInflater.release();
            }
        }

        while (tickLoop.getSceneStackSize() > 0) {
            try {
                if (GameSimulation.isOfficeSpeedFast()
                            && GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE
                            && GameSimulation.screenNav.isTutorialIdle()
                            && GameSimulation.screenNav.isPauseOverlayClosed()) {
                        tickLoop.setTargetTickRate(30);
                    } else if (GameSimulation.screenNav.isPauseOverlayOpen()) {
                        tickLoop.setTargetTickRate(20);
                    } else if (GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_MESSAGE || GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_RELEASE_MESSAGE || GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_TRAINING_RESULT || GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_TRAINING_POINTS || ((GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_CONVENTION && GameSimulation.booth.subScreenPhase == 1) || GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_YEAR_STATS || GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_STAFF_GALLERY_BROWSE)) {
                        tickLoop.setTargetTickRate(20);
                    } else {
                        tickLoop.setTargetTickRate(20);
                    }
                    int savedTickRate = tickLoop.getTargetTickRate();
                    RdgsPerf.markTickStart();
                    tickLoop.runOneTick();
                    RdgsPerf.markFrameEnd(tickLoop.getMeasuredFps(), savedTickRate);
                    tickLoop.setTargetTickRate(savedTickRate);
                if (activeAdOverlay != null && (activeAdOverlay.getPlaybackState() == 3 || activeAdOverlay.getPlaybackState() == 0)) {
                    int dismissTicksRemaining = adOverlayDismissTicks;
                    adOverlayDismissTicks = dismissTicksRemaining - 1;
                    if (dismissTicksRemaining <= 0) {
                        setAdOverlay((IkarSoundClip) null);
                    }
                }
            } catch (Throwable th) {
                RdgsLog.e("Main.runMainGameLoop: tick crash stack=" + tickLoop.getSceneStackSize()
                        + " screen=" + GameSimulation.screenNav.screenId
                        + "(" + RdgsDiag.screenName(GameSimulation.screenNav.screenId) + ")"
                        + " loadPhase=" + GameSimulation.boot.lastLoadPhase, th);
                if (runtime.lastSaveError == null) {
                    IkarMessageDialog messageDialog = new IkarMessageDialog(0, "Error");
                    messageDialog.setMessageContent("An error occurred.");
                    messageDialog.showDialogAndWait();
                } else {
                    String sceneStackDump = "";
                    for (int sceneIndex = 0; sceneIndex < tickLoop.getSceneStackSize(); sceneIndex++) {
                        sceneStackDump = sceneStackDump + tickLoop.getSceneAt(sceneIndex) + "\n";
                    }
                    StringBuilder errorLogBuilder = new StringBuilder();
                    String[] saveSlotStrings = runtime.activeSaveSlot.saveSlotStringFields;
                    saveSlotStrings[10] = errorLogBuilder.append(saveSlotStrings[10]).append(th.toString()).append(":").append(sceneStackDump).toString();
                    if (runtime.activeSaveSlot.saveSlotStringFields[10].length() > 1024) {
                        runtime.activeSaveSlot.saveSlotStringFields[10] = runtime.activeSaveSlot.saveSlotStringFields[10].substring(runtime.activeSaveSlot.saveSlotStringFields[10].length() - 1024);
                    }
                    try {
                        runtime.saveGame();
                    } catch (Exception e2) {
                    }
                    IkarMessageDialog messageDialog2 = new IkarMessageDialog(0, "Error");
                    messageDialog2.setMessageContent("An error occurred.");
                    messageDialog2.showDialogAndWait();
                }
                shutdown();
                return;
            }
        }
        shutdown();
    }

    @Override
    public final void onApplicationStop() {
        GameTickLoop.getInstance().requestEngineShutdown();
    }

    @Override
    protected void onCreate(Bundle bundle) {
        IkarBootConfig.forcedLocaleIndex = 1;
        UiStringTable.ensureEnglishLocale();
        super.onCreate(bundle);
        if (isDebuggableBuild()) {
            RdgsGameLog.initIfDebug();
            IkarBootConfig.showOfficeFpsHud = true;
            IkarBootConfig.debugCompactOfficeLayout = false;
        }
    }

    private boolean isDebuggableBuild() {
        return (getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
    }

    @Override
    public final IkarSceneRunner getSceneRunner() {
        return GameTickLoop.getInstance();
    }
}
