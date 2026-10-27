package game;

import android.content.pm.ApplicationInfo;
import ikar.android.scene.IkarScene;
import ikar.android.util.RdgsLog;
import kui.IApplication;

/** Debug state snapshots for RDGS (logcat tag {@link RdgsLog#TAG}). */
public final class RdgsDiag {

    private static int lastHeartbeatScreenId = -1;
    private static int lastHeartbeatStackDepth = -1;
    private static long lastHeartbeatMs = 0L;
    private static long lastRenderSkipLogMs = 0L;
    private static String lastRenderSkipReason = "";

    private RdgsDiag() {
    }

    public static boolean isEnabled() {
        IApplication app = IApplication.getInstance();
        return app != null
                && (app.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
    }

    public static String screenName(int screenId) {
        switch (screenId) {
            case ScreenNavigationState.SCREEN_OFFICE:
                return "OFFICE";
            case ScreenNavigationState.SCREEN_OVERLAY_2:
                return "OVERLAY_2";
            case ScreenNavigationState.SCREEN_OVERLAY_4:
                return "OVERLAY_4";
            case ScreenNavigationState.SCREEN_TITLE_HUB:
                return "TITLE_HUB";
            case ScreenNavigationState.SCREEN_OPTIONS_MENU:
                return "OPTIONS_MENU";
            case ScreenNavigationState.SCREEN_STAFF_GALLERY_BROWSE:
                return "STAFF_GALLERY";
            case ScreenNavigationState.SCREEN_MAIN_MENU:
                return "MAIN_MENU";
            case ScreenNavigationState.SCREEN_UNLOCK_PICKER:
                return "UNLOCK_PICKER";
            case ScreenNavigationState.SCREEN_ENGINE_MENU:
                return "ENGINE_MENU";
            case ScreenNavigationState.SCREEN_DEV_BUDGET:
                return "DEV_BUDGET";
            case ScreenNavigationState.SCREEN_MESSAGE:
                return "MESSAGE";
            case ScreenNavigationState.SCREEN_CONFIRM:
                return "CONFIRM";
            case ScreenNavigationState.SCREEN_BOOTH:
                return "BOOTH";
            case ScreenNavigationState.SCREEN_DEV_SETUP:
                return "DEV_SETUP";
            case ScreenNavigationState.SCREEN_PAUSE:
                return "INFO_MENU";
            case ScreenNavigationState.SCREEN_STAFF_MENU:
                return "STAFF_MENU";
            case ScreenNavigationState.SCREEN_STAFF_ASSIGN:
                return "STAFF_ASSIGN";
            case ScreenNavigationState.SCREEN_DEV_SLOT_PICK:
                return "DEV_SLOT_PICK";
            case ScreenNavigationState.SCREEN_RELEASE_CONFIRM:
                return "RELEASE_CONFIRM";
            case ScreenNavigationState.SCREEN_SEQUEL_PICK:
                return "SEQUEL_PICK";
            case ScreenNavigationState.SCREEN_RELEASE_MESSAGE:
                return "RELEASE_MESSAGE";
            case ScreenNavigationState.SCREEN_JOB_RETRAIN:
                return "JOB_RETRAIN";
            case ScreenNavigationState.SCREEN_TRAINING_RESULT:
                return "TRAINING_RESULT";
            case ScreenNavigationState.SCREEN_ENGINE_CONTRACT_LIST:
                return "ENGINE_CONTRACT_LIST";
            case ScreenNavigationState.SCREEN_BOOTH_HUB:
                return "BOOTH_HUB";
            case ScreenNavigationState.SCREEN_STAFF_GALLERY_EDITOR:
                return "STAFF_GALLERY_EDITOR";
            case ScreenNavigationState.SCREEN_DEV_PICKER:
                return "DEV_PICKER";
            case ScreenNavigationState.SCREEN_DESK_SWAP:
                return "DESK_SWAP";
            case ScreenNavigationState.SCREEN_JOB_FAIR_RECRUIT:
                return "JOB_FAIR_RECRUIT";
            case ScreenNavigationState.SCREEN_RELEASE_CUTSCENE:
                return "RELEASE_CUTSCENE";
            case ScreenNavigationState.SCREEN_SALES_CHART:
                return "SALES_CHART";
            case ScreenNavigationState.SCREEN_ITEM_SHOP:
                return "ITEM_SHOP";
            case ScreenNavigationState.SCREEN_ITEM_USE:
                return "ITEM_USE";
            case ScreenNavigationState.SCREEN_ENGINE_CONTRACT_CONFIRM:
                return "ENGINE_CONTRACT_CONFIRM";
            case ScreenNavigationState.SCREEN_TRAINING_POINTS:
                return "TRAINING_POINTS";
            case ScreenNavigationState.SCREEN_GAME_EXPO_BOOTH:
                return "GAME_EXPO_BOOTH";
            case ScreenNavigationState.SCREEN_DEV_BUDGET_CONFIRM:
                return "DEV_BUDGET_CONFIRM";
            case ScreenNavigationState.SCREEN_CONVENTION:
                return "CONVENTION";
            case ScreenNavigationState.SCREEN_YEAR_STATS:
                return "YEAR_STATS";
            case ScreenNavigationState.SCREEN_EDUCATION_PICKER:
                return "EDUCATION_PICKER";
            case ScreenNavigationState.SCREEN_EDUCATION_SHOP:
                return "EDUCATION_SHOP";
            case ScreenNavigationState.SCREEN_EDUCATION_RESULT:
                return "EDUCATION_RESULT";
            case ScreenNavigationState.SCREEN_HALL_OF_FAME:
                return "HALL_OF_FAME";
            case ScreenNavigationState.SCREEN_CONSOLE_RELEASE:
                return "CONSOLE_RELEASE";
            case ScreenNavigationState.SCREEN_GAME_OVER:
                return "GAME_OVER";
            case ScreenNavigationState.SCREEN_ENDING:
                return "ENDING";
            case ScreenNavigationState.SCREEN_DEBUG:
                return "DEBUG";
            case ScreenNavigationState.SCREEN_HOF_EDIT:
                return "HOF_EDIT";
            case ScreenNavigationState.SCREEN_GOTY:
                return "GOTY_SAVE_PICKER";
            case ScreenNavigationState.SCREEN_DEVELOP_DEBUG_MENU:
                return "DEVELOP_DEBUG_MENU";
            default:
                return "screen#" + screenId;
        }
    }

    public static String statCategoryName(int statIndex) {
        if (statIndex >= 0 && statIndex < GameSimulation.trainingPoints.reviewStatCategoryNames.length) {
            return GameSimulation.trainingPoints.reviewStatCategoryNames[statIndex];
        }
        return "stat#" + statIndex;
    }

    public static String screenOpenContext(int screenId) {
        switch (screenId) {
            case ScreenNavigationState.SCREEN_TRAINING_POINTS:
                return " trainPhase=" + GameSimulation.booth.subScreenPhase
                        + " focus=" + TrainingPointsFocus.fromId(GameSimulation.menuNav.pageIndex)
                        + " stat=" + statCategoryName(GameSimulation.trainingPoints.reviewStatCategoryIndex)
                        + "(" + GameSimulation.trainingPoints.reviewStatCategoryIndex + ")"
                        + " itemUse=" + GameSimulation.trainingPoints.itemUseCutsceneActive
                        + " roster=" + GameSimulation.office.selectedStaffRosterId;
            case ScreenNavigationState.SCREEN_STAFF_MENU:
                return " staffPhase=" + StaffMenuPhase.fromId(GameSimulation.booth.subScreenPhase)
                        + " pendingAssignPhase=" + GameSimulation.getPendingDevAssignGamePhaseId()
                        + " candidates=" + GameSimulation.trainingStaffRoster.listCount
                        + " picker=" + GameSimulation.menuNav.pickerIndex;
            case ScreenNavigationState.SCREEN_MESSAGE:
            case ScreenNavigationState.SCREEN_RELEASE_MESSAGE:
                return " msgAction=" + GameSimulation.message.pendingMessageActionId
                        + " msgLines=" + GameSimulation.message.messageLineCount;
            case ScreenNavigationState.SCREEN_CONFIRM:
                return " confirmKind=" + GameSimulation.confirm.dialogKind
                        + " choice=" + GameSimulation.confirm.dialogChoiceIndex;
            default:
                if (GameSimulation.devProject.progress > 0) {
                    return " dev=" + devProgressPercent() + "%";
                }
                return "";
        }
    }

    public static void logState(String tag) {
        if (!isEnabled()) {
            return;
        }
        GameTickLoop tickLoop = GameTickLoop.getInstance();
        IkarScene activeScene = tickLoop.getActiveScene();
        int activeKind = activeScene != null ? activeScene.getSceneKindId() : -1;
        int stackDepth = tickLoop.getSceneStackSize();
        StringBuilder eventQueue = new StringBuilder();
        for (int eventIndex = 0; eventIndex < GameSimulation.events.queue.length; eventIndex++) {
            if (!GameSimulation.events.queue[eventIndex].isEmpty()) {
                if (eventQueue.length() > 0) {
                    eventQueue.append(',');
                }
                eventQueue.append(GameSimulation.events.queue[eventIndex].eventType);
                eventQueue.append(':');
                eventQueue.append(GameSimulation.events.queue[eventIndex].arg1);
            }
        }
        RdgsLog.d("Diag[" + tag + "] screen=" + GameSimulation.screenNav.screenId + "(" + screenName(GameSimulation.screenNav.screenId)
                + ") pause=" + GameSimulation.screenNav.pauseOverlayFlag
                + " tutorial=" + GameSimulation.screenNav.tutorialPhase
                + " sim=" + GameSimulation.boot.simulationRunning
                + " inputEn=" + GameSimulation.input.dispatchEnabled
                + " drawPending=" + GameSimulation.viewport.getMainUiDrawPendingFlag()
                + " msgPage=" + GameSimulation.message.messageScrollPageIndex
                + "/" + GameSimulation.message.messageLineCount
                + " pendingMsgAct=" + GameSimulation.message.pendingMessageActionId
                + " confirmKind=" + GameSimulation.confirm.dialogKind
                + " boothPhase=" + GameSimulation.booth.subScreenPhase
                + " tutPending=" + GameSimulation.events.tutorialEventPendingCount
                + " introMilestone=" + GameSimulation.tutorialMilestones.introSecretary
                + " inputAct=" + inputActionName(GameSimulation.input.actionCode)
                + " activeKind=" + activeKind
                + " stack=" + stackDepth
                + " events=" + eventQueue);
        if (activeScene != null && activeScene.getSceneKindId() == 4) {
            GameScreenLayer layer = (GameScreenLayer) activeScene;
            RdgsLog.d("Diag[" + tag + "] layer uiMode=" + layer.uiLayerMode
                    + " skipRender=" + layer.skipRenderThisFrame
                    + " inputDelay=" + layer.inputDelayTicks);
        }
        if (GameSimulation.devProject.progress > 0 || GameSimulation.devProject.isGame()) {
            RdgsLog.d("Diag[" + tag + "] dev " + devProgressSummary());
        }
    }

    public static void logOpenMessage(int returnScreenId, int lineCount, int portraitBodyId, int portraitFaceId,
            String messageText) {
        RdgsLog.d("GameSim: openMessageScreen -> SCREEN_MESSAGE returnScreenId=" + returnScreenId
                + " lines=" + lineCount + " portrait=" + portraitBodyId + "/" + portraitFaceId
                + " preview=\"" + previewText(messageText, 72) + "\"");
        logState("openMessage");
    }

    public static void logSceneStack(String reason) {
        if (!isEnabled()) {
            return;
        }
        GameTickLoop tickLoop = GameTickLoop.getInstance();
        int stackDepth = tickLoop.getSceneStackSize();
        StringBuilder stack = new StringBuilder();
        for (int stackIndex = 0; stackIndex < stackDepth; stackIndex++) {
            IkarScene scene = tickLoop.getSceneAt(stackIndex);
            stack.append(stackIndex).append(':').append(scene.getSceneKindId());
            if (scene.getSceneKindId() == 4) {
                stack.append('/').append(((GameScreenLayer) scene).uiLayerMode);
            }
            stack.append(' ');
        }
        RdgsLog.d("Diag stack[" + reason + "] depth=" + stackDepth + " " + stack);
    }

    public static void heartbeat() {
        if (!isEnabled()) {
            return;
        }
        GameTickLoop tickLoop = GameTickLoop.getInstance();
        int screenId = GameSimulation.screenNav.screenId;
        int stackDepth = tickLoop.getSceneStackSize();
        long now = System.currentTimeMillis();
        if (screenId != lastHeartbeatScreenId || stackDepth != lastHeartbeatStackDepth) {
            logState("screen->" + screenName(screenId));
            logSceneStack("screenChange");
            RdgsLog.event("screen", screenName(lastHeartbeatScreenId) + "->" + screenName(screenId)
                    + " id=" + screenId
                    + " boothPhase=" + GameSimulation.booth.subScreenPhase
                    + screenOpenContext(screenId));
            lastHeartbeatScreenId = screenId;
            lastHeartbeatStackDepth = stackDepth;
            lastHeartbeatMs = now;
            return;
        }
        if (now - lastHeartbeatMs >= 2000L) {
            logState("heartbeat");
            logDevSnapshot("heartbeat");
            lastHeartbeatMs = now;
        }
    }

    public static void logRenderSkip(GameScreenLayer layer, String reason) {
        if (!isEnabled()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (reason.equals(lastRenderSkipReason) && now - lastRenderSkipLogMs < 1000L) {
            return;
        }
        lastRenderSkipReason = reason;
        lastRenderSkipLogMs = now;
        RdgsLog.w("GameScreenLayer: render SKIP " + reason
                + " screen=" + GameSimulation.screenNav.screenId + "(" + screenName(GameSimulation.screenNav.screenId) + ")"
                + " uiMode=" + layer.uiLayerMode
                + " skipFrame=" + layer.skipRenderThisFrame
                + " inputDelay=" + layer.inputDelayTicks
                + " drawPending=" + GameSimulation.viewport.getMainUiDrawPendingFlag());
    }

    private static long lastOfficeSimMs = 0L;

    private static long lastOfficeSimSkipMs = 0L;
    private static String lastOfficeSimSkipReason = "";

    public static void logOfficeSimSkip(
            int simulationRunning,
            int screenId,
            int pauseOverlayFlag,
            int textInputMode,
            int tutorialPhase,
            int tutorialEventPendingCount) {
        if (!isEnabled()) {
            return;
        }
        IkarScene activeScene = GameTickLoop.getInstance().getActiveScene();
        int activeKind = activeScene != null ? activeScene.getSceneKindId() : -1;
        String reason;
        if (simulationRunning != 1) {
            reason = "simulationRunning=" + simulationRunning;
        } else if (screenId != ScreenNavigationState.SCREEN_OFFICE) {
            reason = "screen=" + screenId + "(" + screenName(screenId) + ")";
        } else if (!GameSimulation.screenNav.isPauseOverlayClosed()) {
            reason = "pauseOpen";
        } else if (textInputMode != 0) {
            reason = "textInput=" + textInputMode;
        } else {
            reason = "unknown";
        }
        long now = System.currentTimeMillis();
        if (reason.equals(lastOfficeSimSkipReason) && now - lastOfficeSimSkipMs < 3000L) {
            return;
        }
        lastOfficeSimSkipReason = reason;
        lastOfficeSimSkipMs = now;
        RdgsLog.d("Diag[officeSimSkip] " + reason
                + " tutPhase=" + tutorialPhase
                + " tutPending=" + tutorialEventPendingCount
                + " activeKind=" + activeKind
                + " stack=" + GameTickLoop.getInstance().getSceneStackSize()
                + " introMilestone=" + GameSimulation.tutorialMilestones.introSecretary);
    }

    private static long lastTutorialSimSkipMs = 0L;
    private static int lastTutorialSimSkipPhase = -1;

    public static void logOfficeSimSkipTutorialIdle(int tutorialPhase) {
        if (!isEnabled()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (tutorialPhase == lastTutorialSimSkipPhase && now - lastTutorialSimSkipMs < 3000L) {
            return;
        }
        lastTutorialSimSkipPhase = tutorialPhase;
        lastTutorialSimSkipMs = now;
        IkarScene activeScene = GameTickLoop.getInstance().getActiveScene();
        int activeKind = activeScene != null ? activeScene.getSceneKindId() : -1;
        RdgsLog.d("Diag[officeSimSkip] tutorialPhase=" + tutorialPhase
                + " (need IDLE=0 for entity sim)"
                + " activeKind=" + activeKind
                + " stack=" + GameTickLoop.getInstance().getSceneStackSize());
    }

    public static void logOfficeSimPulse() {
        if (!isEnabled()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastOfficeSimMs < 2000L) {
            return;
        }
        lastOfficeSimMs = now;
        int entityIndex = 0;
        String entityInfo = "entity0 inactive";
        if (entityIndex < GameSimulation.office.officeEntityHighWater
                && GameSimulation.office.officeEntities[entityIndex].active > 0) {
            entityInfo = "entity0 roster=" + GameSimulation.office.officeEntities[entityIndex].rosterId
                    + " deskSlot=" + GameSimulation.office.officeEntities[entityIndex].deskSlot
                    + " spawn=" + (GameSimulation.office.officeEntities[entityIndex].deskSlot == 100)
                    + " stamina=" + GameSimulation.office.officeEntities[entityIndex].staminaCurrent
                    + "/" + GameSimulation.office.staffMembers[GameSimulation.office.officeEntities[entityIndex].rosterId].staminaMax
                    + " behavior=" + GameSimulation.office.officeEntities[entityIndex].behaviorState
                    + " cutsceneTick=" + GameSimulation.clock.newGameCutsceneTick;
        }
        RdgsLog.d("Diag officeSim weekTick=" + GameSimulation.clock.weekTick
                + "/" + GameSimulation.clock.ticksPerWeek
                + " hudSnap=" + GameSimulation.officeHud.floorTextureReloadTicks
                + " " + entityInfo);
    }

    public static String previewText(String text, int maxLen) {
        if (text == null) {
            return "";
        }
        String flat = text.replace('\n', ' ').replace('\r', ' ').replace('|', '/');
        if (flat.length() <= maxLen) {
            return flat;
        }
        return flat.substring(0, maxLen) + "...";
    }

    public static void logEngineContract(String phase, String detail) {
        if (!isEnabled()) {
            return;
        }
        int flatIndex = GameSimulation.menuNav.scrollOffset + GameSimulation.menuNav.listRowIndex;
        RdgsLog.i("EngineContract[" + phase + "] screen=" + GameSimulation.screenNav.screenId
                + "(" + screenName(GameSimulation.screenNav.screenId) + ")"
                + " action=" + inputActionName(GameSimulation.input.actionCode)
                + " hold=" + GameSimulation.input.holdTickCount
                + " keyDown=" + GameSimulation.input.keyDownFlag
                + " backHandled=" + GameSimulation.input.backKeyHandledFlag
                + " row=" + GameSimulation.menuNav.listRowIndex
                + " scroll=" + GameSimulation.menuNav.scrollOffset
                + " flat=" + flatIndex
                + " picker=" + GameSimulation.menuNav.pickerIndex
                + " count=" + GameSimulation.menuNav.listItemCount
                + " devProgress=" + GameSimulation.devProject.progress
                + (detail != null && detail.length() > 0 ? " " + detail : ""));
    }

    public static String inputActionName(int actionCode) {
        switch (actionCode) {
            case GameInputState.INPUT_UP:
                return "UP";
            case GameInputState.INPUT_DOWN:
                return "DOWN";
            case GameInputState.INPUT_RIGHT:
                return "RIGHT";
            case GameInputState.INPUT_LEFT:
                return "LEFT";
            case GameInputState.INPUT_OK:
                return "OK";
            case GameInputState.INPUT_CANCEL:
                return "CANCEL";
            case GameInputState.INPUT_BACK:
                return "BACK";
            case GameInputState.INPUT_MENU:
                return "MENU";
            case GameInputState.INPUT_NONE:
                return "NONE";
            default:
                return "act#" + actionCode;
        }
    }

    private static long lastInputLogMs = 0L;
    private static String lastInputLogLine = "";

    public static void logInput(String tag, String detail) {
        if (!isEnabled()) {
            return;
        }
        String line = "Diag[input:" + tag + "] " + detail;
        long now = System.currentTimeMillis();
        if (line.equals(lastInputLogLine) && now - lastInputLogMs < 300L) {
            return;
        }
        lastInputLogLine = line;
        lastInputLogMs = now;
        RdgsLog.d(line);
    }

    private static int lastLoggedInputAction = -1;
    private static int lastLoggedInputScreen = -1;

    public static void logInputDispatch(int actionCode, String phase) {
        if (!isEnabled()) {
            return;
        }
        int screenId = GameSimulation.screenNav.screenId;
        if (actionCode == lastLoggedInputAction && screenId == lastLoggedInputScreen
                && phase.equals("repeat")) {
            return;
        }
        lastLoggedInputAction = actionCode;
        lastLoggedInputScreen = screenId;
        IkarScene activeScene = GameTickLoop.getInstance().getActiveScene();
        int activeKind = activeScene != null ? activeScene.getSceneKindId() : -1;
        RdgsLog.d("Diag[input:dispatch] phase=" + phase
                + " action=" + inputActionName(actionCode)
                + " screen=" + screenId + "(" + screenName(screenId) + ")"
                + " pause=" + GameSimulation.screenNav.pauseOverlayFlag
                + " inputEn=" + GameSimulation.input.dispatchEnabled
                + " sim=" + GameSimulation.boot.simulationRunning
                + " activeKind=" + activeKind
                + " softkeys=[" + softkeyLabelsSummary() + "]");
    }

    public static void logInputBlocked(String reason) {
        if (!isEnabled()) {
            return;
        }
        logInput("blocked", reason
                + " inputEn=" + GameSimulation.input.dispatchEnabled
                + " sim=" + GameSimulation.boot.simulationRunning
                + " textInput=" + GameSimulation.input.textInputMode);
    }

    private static String lastSoftkeyLeft = "";
    private static String lastSoftkeyRight = "";

    public static void logSoftkeyBar(String reason, String left, String right) {
        if (!isEnabled()) {
            return;
        }
        if (left.equals(lastSoftkeyLeft) && right.equals(lastSoftkeyRight)) {
            return;
        }
        lastSoftkeyLeft = left;
        lastSoftkeyRight = right;
        RdgsLog.d("Diag[softkey] " + reason + " left=\"" + left + "\" right=\"" + right + "\""
                + " screen=" + GameSimulation.screenNav.screenId + "(" + screenName(GameSimulation.screenNav.screenId) + ")"
                + " introMilestone=" + GameSimulation.tutorialMilestones.introSecretary);
    }

    public static String softkeyLabelsSummary() {
        kui.IkarSurfaceView surface = kui.IkarSurfaceView.getInstance();
        if (surface == null) {
            return "?/?";
        }
        return "\"" + surface.getSoftkeyLeftLabel() + "\"/\"" + surface.getSoftkeyRightLabel() + "\"";
    }

    private static boolean lastCanvasOk = true;

    public static void logCanvasPrepare(boolean surfaceReady, boolean lockOk, boolean returnedNull) {
        if (!isEnabled()) {
            return;
        }
        boolean ok = !returnedNull;
        if (ok && lastCanvasOk) {
            return;
        }
        lastCanvasOk = ok;
        if (returnedNull) {
            RdgsLog.w("Diag[canvas] prepare FAIL surfaceReady=" + surfaceReady
                    + " lockOk=" + lockOk);
        } else {
            RdgsLog.d("Diag[canvas] prepare ok surfaceReady=" + surfaceReady);
        }
    }

    private static int lastIntroHoldMilestone = -1;

    public static void logIntroSimGate(boolean hold) {
        if (!isEnabled()) {
            return;
        }
        int milestone = GameSimulation.tutorialMilestones.introSecretary;
        if (milestone == lastIntroHoldMilestone) {
            return;
        }
        lastIntroHoldMilestone = milestone;
        RdgsLog.d("Diag[introSim] hold=" + hold
                + " milestone=" + milestone
                + " screen=" + GameSimulation.screenNav.screenId + "(" + screenName(GameSimulation.screenNav.screenId) + ")"
                + (hold ? " (office sim paused until secretary dismissed)" : " (office sim running)"));
    }

    public static void logDevelopFlow(String phase, String detail) {
        if (!isEnabled()) {
            return;
        }
        RdgsLog.d("Diag[develop:" + phase + "] " + detail
                + " screen=" + GameSimulation.screenNav.screenId + "(" + screenName(GameSimulation.screenNav.screenId) + ")"
                + " pause=" + GameSimulation.screenNav.pauseOverlayFlag
                + " pauseCursor=" + GameSimulation.screenNav.pauseMenuCursorIndex
                + " menuRow=" + GameSimulation.menuNav.listRowIndex
                + " tutM12=" + GameSimulation.tutorialMilestones.newGameBudgetHint
                + " drawPending=" + GameSimulation.viewport.getMainUiDrawPendingFlag()
                + " inputAct=" + inputActionName(GameSimulation.input.actionCode));
    }

    public static void logEarlyReturn(int sceneKind, int lifecycleState, int tickResult) {
        if (!isEnabled()) {
            return;
        }
        RdgsLog.d("Diag[loop] earlyReturn sceneKind=" + sceneKind
                + " lifecycle=" + lifecycleState
                + " tickResult=" + tickResult
                + " (render deferred to next tick)");
    }

    private static long lastDevSnapshotMs = 0L;
    private static int lastLoggedDevProgress = -1;
    private static int lastLoggedTotalDevPoints = -1;
    private static String lastDevDeskBlockedLine = "";

    public static String devProgressSummary() {
        int target = GameSimulation.devProject.progressTarget;
        int pct = target > 0 ? (GameSimulation.devProject.progress * 100) / target : 0;
        return "type=" + GameSimulation.devProject.type
                + " progress=" + GameSimulation.devProject.progress + "/" + target + "(" + pct + "%)"
                + " devPts=" + GameSimulation.economy.totalDevPoints
                + " streak=" + GameSimulation.devProject.statGainStreakCount
                + " milestoneT=" + GameSimulation.devProject.milestoneTimer
                + " assignGrid=" + GameSimulation.booth.staffAssignGrid[0][0]
                + "/" + GameSimulation.booth.staffAssignGrid[0][1]
                + "/" + GameSimulation.booth.staffAssignGrid[0][2]
                + " perk40=" + GameSimulation.perks.playerPerkFlags.salesAward40
                + " perk80=" + GameSimulation.perks.playerPerkFlags.themeAward80
                + " pendingAssign=" + GameSimulation.getPendingDevAssignGamePhaseId()
                + " team=" + GameSimulation.devProject.assignedStaffCount
                + " released=" + GameSimulation.gameCatalog.gamesReleasedCount
                + " deskWorkers=" + countDevDeskWorkers();
    }

    public static void logDevSnapshot(String reason) {
        if (!isEnabled()) {
            return;
        }
        if (GameSimulation.screenNav.screenId != ScreenNavigationState.SCREEN_OFFICE || GameSimulation.devProject.progress <= 0) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastDevSnapshotMs < 2000L) {
            return;
        }
        lastDevSnapshotMs = now;
        RdgsLog.d("Diag[dev:" + reason + "] " + devProgressSummary()
                + " week=" + GameSimulation.clock.weekIndex
                + " weekTick=" + GameSimulation.clock.weekTick + "/" + GameSimulation.clock.ticksPerWeek
                + " bannerPage=" + GameSimulation.projectBanner.selectedPage);
        logDevDeskBlockedSummary(reason);
    }

    public static void logDevEvent(String event, String detail) {
        if (!isEnabled()) {
            return;
        }
        RdgsLog.i("Diag[dev:" + event + "] " + detail + " | " + devProgressSummary()
                + " screen=" + GameSimulation.screenNav.screenId + "(" + screenName(GameSimulation.screenNav.screenId) + ")");
    }

    public static void logDevProgressChange(int previousProgress, String reason) {
        if (!isEnabled()) {
            return;
        }
        if (previousProgress == GameSimulation.devProject.progress) {
            return;
        }
        if (GameSimulation.devProject.progress == lastLoggedDevProgress && reason.equals("streak")) {
            return;
        }
        lastLoggedDevProgress = GameSimulation.devProject.progress;
        RdgsLog.i("Diag[dev:progress] " + reason
                + " " + previousProgress + "->" + GameSimulation.devProject.progress
                + " (" + devProgressPercent() + "%)"
                + " devPts=" + GameSimulation.economy.totalDevPoints
                + " streak=" + GameSimulation.devProject.statGainStreakCount);
    }

    public static void logDevBubbleFlush(int officeEntityIndex, int flushMode, int statIndex, int bubbleValue) {
        if (!isEnabled()) {
            return;
        }
        int rosterId = officeEntityIndex >= 0 && officeEntityIndex < GameSimulation.office.officeEntities.length
                ? GameSimulation.office.officeEntities[officeEntityIndex].rosterId : -1;
        int totalBefore = lastLoggedTotalDevPoints >= 0 ? lastLoggedTotalDevPoints : GameSimulation.economy.totalDevPoints;
        if (GameSimulation.economy.totalDevPoints != lastLoggedTotalDevPoints) {
            lastLoggedTotalDevPoints = GameSimulation.economy.totalDevPoints;
        }
        RdgsLog.d("Diag[dev:bubble] entity=" + officeEntityIndex
                + " roster=" + rosterId
                + " flush=" + flushMode
                + " stat=" + statIndex
                + " val=" + bubbleValue
                + " totalDevPts=" + GameSimulation.economy.totalDevPoints
                + (GameSimulation.economy.totalDevPoints != totalBefore ? " (was " + totalBefore + ")" : "")
                + " progress=" + devProgressPercent() + "%");
    }

    private static int devProgressPercent() {
        int target = GameSimulation.devProject.progressTarget;
        return target > 0 ? (GameSimulation.devProject.progress * 100) / target : 0;
    }

    private static int countDevDeskWorkers() {
        int count = 0;
        for (int deskSlotIndex = 1; deskSlotIndex < GameSimulation.office.staffSlotCount; deskSlotIndex++) {
            int rosterId = GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId;
            if (rosterId < 0) {
                continue;
            }
            if (GameSimulation.office.staffMembers[rosterId].specialStaffSlot <= 0) {
                continue;
            }
            int entityIndex = GameSimulation.office.staffMembers[rosterId].officeEntityIndex;
            if (entityIndex < 0 || GameSimulation.office.officeEntities[entityIndex].active <= 0) {
                continue;
            }
            if (GameSimulation.office.officeEntities[entityIndex].atDeskFlag != 1) {
                continue;
            }
            if (GameSimulation.office.officeEntities[entityIndex].deskSlot
                    != GameSimulation.office.staffMembers[rosterId].assignedDeskSlot) {
                continue;
            }
            count++;
        }
        return count;
    }

    private static void logDevDeskBlockedSummary(String reason) {
        if (GameSimulation.devProject.progress <= 0) {
            return;
        }
        StringBuilder blocked = new StringBuilder();
        for (int deskSlotIndex = 1; deskSlotIndex < GameSimulation.office.staffSlotCount; deskSlotIndex++) {
            int rosterId = GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId;
            if (rosterId < 0) {
                continue;
            }
            int entityIndex = GameSimulation.office.staffMembers[rosterId].officeEntityIndex;
            if (entityIndex < 0 || GameSimulation.office.officeEntities[entityIndex].active <= 0
                    || GameSimulation.office.officeEntities[entityIndex].atDeskFlag != 1) {
                continue;
            }
            String blockReason = null;
            if (GameSimulation.office.staffMembers[rosterId].specialStaffSlot <= 0) {
                blockReason = "notSpecialStaff";
            } else if (GameSimulation.office.officeEntities[entityIndex].deskSlot
                    != GameSimulation.office.staffMembers[rosterId].assignedDeskSlot) {
                blockReason = "wrongDesk slot=" + GameSimulation.office.officeEntities[entityIndex].deskSlot
                        + " want=" + GameSimulation.office.staffMembers[rosterId].assignedDeskSlot;
            } else if (GameSimulation.devProject.milestoneTimer > 0) {
                blockReason = "milestoneTimer=" + GameSimulation.devProject.milestoneTimer;
            }
            if (blockReason != null) {
                if (blocked.length() > 0) {
                    blocked.append(';');
                }
                blocked.append("r").append(rosterId).append(':').append(blockReason);
            }
        }
        if (blocked.length() == 0) {
            lastDevDeskBlockedLine = "";
            return;
        }
        String line = "blockedAtDesk[" + reason + "] " + blocked;
        if (line.equals(lastDevDeskBlockedLine)) {
            return;
        }
        lastDevDeskBlockedLine = line;
        RdgsLog.w("Diag[dev:desk] " + line);
    }
}
