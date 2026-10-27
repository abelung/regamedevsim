package game;

import ikar.android.util.RdgsLog;
import kui.IkarCanvas;

/** Debug overlay: staff walk polylines (10 points) + coordinate logs (RDGS tag). */
final class OfficeWalkPathDebug {

    static final int MAX_ENTITIES = 20;
    static final int POINT_COUNT = 10;

    static final int JERK_VIRT_DELTA = 60;

    static int enabled = 0;

    private static final int[][] PATH_SCREEN_X = new int[MAX_ENTITIES][POINT_COUNT];
    private static final int[][] PATH_SCREEN_Y = new int[MAX_ENTITIES][POINT_COUNT];
    private static final int[] PATH_POINT_COUNT = new int[MAX_ENTITIES];

    private static final int[] PREV_VIRT_X = new int[MAX_ENTITIES];
    private static final int[] PREV_VIRT_Y = new int[MAX_ENTITIES];
    private static final boolean[] HAS_PREV_VIRT = new boolean[MAX_ENTITIES];

    private static int drawFrameCounter = 0;
    private static long lastDrawNanos = 0;
    private static int lastDrawAnimTick = -1;
    private static final int[] PREV_DRAW_X = new int[MAX_ENTITIES];
    private static final int[] PREV_DRAW_Y = new int[MAX_ENTITIES];
    private static final boolean[] HAS_PREV_DRAW = new boolean[MAX_ENTITIES];

    private static final int[] PATH_COLOR_RGB = {
            0xFF0000, 0x00FF00, 0x0088FF, 0xFF8800, 0xFF00FF, 0x00FFFF,
            0xFFFF00, 0xFF4444, 0x44FF44, 0x4444FF
    };

    private OfficeWalkPathDebug() {
    }

    static void setEnabled(boolean on) {
        enabled = on ? 1 : 0;
        if (!on) {
            clearAll();
        }
        RdgsLog.i("OfficeWalkPathDebug: " + (on ? "enabled" : "disabled"));
    }

    static boolean isEnabled() {
        return enabled == 1;
    }

    static void clearAll() {
        for (int entityIndex = 0; entityIndex < MAX_ENTITIES; entityIndex++) {
            PATH_POINT_COUNT[entityIndex] = 0;
            HAS_PREV_VIRT[entityIndex] = false;
            HAS_PREV_DRAW[entityIndex] = false;
        }
        drawFrameCounter = 0;
        lastDrawNanos = 0;
        lastDrawAnimTick = -1;
    }

    static void beginDrawFrame() {
        if (enabled == 0) {
            return;
        }
        long now = System.nanoTime();
        long dtMs = lastDrawNanos == 0 ? 0 : (now - lastDrawNanos) / 1_000_000L;
        lastDrawNanos = now;
        drawFrameCounter++;
        int simAdvanced = GameSimulation.clock.animTick - lastDrawAnimTick;
        lastDrawAnimTick = GameSimulation.clock.animTick;
        RdgsLog.d("OfficeWalkDraw FRAME draw=" + drawFrameCounter
                + " animTick=" + GameSimulation.clock.animTick
                + " simAdvanced=" + simAdvanced
                + " dtMs=" + dtMs);
    }

    static void recordDraw(int entityIndex, OfficeEntity entity, int drawScreenX, int drawScreenY, int bodyFrameIndex) {
        if (enabled == 0 || entityIndex < 0 || entityIndex >= MAX_ENTITIES || entity.active <= 0) {
            return;
        }
        int dDrawX = 0;
        int dDrawY = 0;
        if (HAS_PREV_DRAW[entityIndex]) {
            dDrawX = drawScreenX - PREV_DRAW_X[entityIndex];
            dDrawY = drawScreenY - PREV_DRAW_Y[entityIndex];
        }
        PREV_DRAW_X[entityIndex] = drawScreenX;
        PREV_DRAW_Y[entityIndex] = drawScreenY;
        HAS_PREV_DRAW[entityIndex] = true;
        RdgsLog.d("OfficeWalkDraw draw=" + drawFrameCounter
                + " entity=" + entityIndex
                + " roster=" + entity.rosterId
                + " drawScreen=(" + drawScreenX + "," + drawScreenY + ")"
                + " dDraw=(" + dDrawX + "," + dDrawY + ")"
                + " virt=(" + entity.walkPosX + "," + entity.walkPosY + ")"
                + " animTick=" + GameSimulation.clock.animTick
                + " bodyFrame=" + bodyFrameIndex);
    }

    static void recordEntity(int entityIndex, OfficeEntity entity) {
        if (enabled == 0 || entityIndex < 0 || entityIndex >= MAX_ENTITIES || entity.active <= 0) {
            return;
        }
        int screenX = OfficeWalkCoordHelper.walkVirtualToScreenX(entity.walkPosX, entity.walkPosY);
        int screenY = OfficeWalkCoordHelper.walkVirtualToScreenY(entity.walkPosX, entity.walkPosY);

        int dxVirt = 0;
        int dyVirt = 0;
        int deltaManhattan = 0;
        boolean isJerk = false;
        if (HAS_PREV_VIRT[entityIndex]) {
            dxVirt = entity.walkPosX - PREV_VIRT_X[entityIndex];
            dyVirt = entity.walkPosY - PREV_VIRT_Y[entityIndex];
            deltaManhattan = Math.abs(dxVirt) + Math.abs(dyVirt);
            isJerk = deltaManhattan > JERK_VIRT_DELTA;
        }
        PREV_VIRT_X[entityIndex] = entity.walkPosX;
        PREV_VIRT_Y[entityIndex] = entity.walkPosY;
        HAS_PREV_VIRT[entityIndex] = true;

        RdgsLog.d((isJerk ? "OfficeWalkDebug JERK: " : "OfficeWalkDebug: ")
                + "tick=" + GameSimulation.clock.animTick
                + " entity=" + entityIndex
                + " roster=" + entity.rosterId
                + " virt=(" + entity.walkPosX + "," + entity.walkPosY + ")"
                + " dVirt=(" + dxVirt + "," + dyVirt + ")|" + deltaManhattan
                + " screen=(" + screenX + "," + screenY + ")"
                + " targetVirt=(" + entity.walkTargetX + "," + entity.walkTargetY + ")"
                + " facing=" + entity.facingDeg
                + " deskSlot=" + entity.deskSlot
                + " walkTargetDesk=" + entity.walkTargetDesk
                + " behavior=" + entity.behaviorState
                + " atDesk=" + entity.atDeskFlag);

        int pointCount = PATH_POINT_COUNT[entityIndex];
        if (pointCount > 0) {
            int lastX = PATH_SCREEN_X[entityIndex][pointCount - 1];
            int lastY = PATH_SCREEN_Y[entityIndex][pointCount - 1];
            if (lastX == screenX && lastY == screenY) {
                return;
            }
        }
        if (pointCount >= POINT_COUNT) {
            for (int shiftIndex = 0; shiftIndex < POINT_COUNT - 1; shiftIndex++) {
                PATH_SCREEN_X[entityIndex][shiftIndex] = PATH_SCREEN_X[entityIndex][shiftIndex + 1];
                PATH_SCREEN_Y[entityIndex][shiftIndex] = PATH_SCREEN_Y[entityIndex][shiftIndex + 1];
            }
            pointCount = POINT_COUNT - 1;
        }
        PATH_SCREEN_X[entityIndex][pointCount] = screenX;
        PATH_SCREEN_Y[entityIndex][pointCount] = screenY;
        PATH_POINT_COUNT[entityIndex] = pointCount + 1;
    }

    static void recordTeleport(int entityIndex, OfficeEntity entity, String reason) {
        if (enabled == 0 || entityIndex < 0 || entityIndex >= MAX_ENTITIES || entity.active <= 0) {
            return;
        }
        int fromX = HAS_PREV_VIRT[entityIndex] ? PREV_VIRT_X[entityIndex] : entity.walkPosX;
        int fromY = HAS_PREV_VIRT[entityIndex] ? PREV_VIRT_Y[entityIndex] : entity.walkPosY;
        RdgsLog.d("OfficeWalkDebug TELEPORT(" + reason + "): "
                + "tick=" + GameSimulation.clock.animTick
                + " entity=" + entityIndex
                + " roster=" + entity.rosterId
                + " from=(" + fromX + "," + fromY + ")"
                + " to=(" + entity.walkPosX + "," + entity.walkPosY + ")"
                + " targetVirt=(" + entity.walkTargetX + "," + entity.walkTargetY + ")"
                + " deskSlot=" + entity.deskSlot
                + " walkTargetDesk=" + entity.walkTargetDesk
                + " behavior=" + entity.behaviorState);
    }

    static void draw(IkarCanvas canvas) {
        if (enabled == 0) {
            return;
        }
        for (int entityIndex = 0; entityIndex < GameSimulation.office.officeEntityHighWater && entityIndex < MAX_ENTITIES; entityIndex++) {
            if (GameSimulation.office.officeEntities[entityIndex].active <= 0) {
                continue;
            }
            int pointCount = PATH_POINT_COUNT[entityIndex];
            if (pointCount < 2) {
                continue;
            }
            int color = PATH_COLOR_RGB[entityIndex % PATH_COLOR_RGB.length];
            int r = (color >> 16) & 255;
            int g = (color >> 8) & 255;
            int b = color & 255;
            canvas.setDrawColor(IkarCanvas.rgbColor(r, g, b));
            for (int segmentIndex = 1; segmentIndex < pointCount; segmentIndex++) {
                int x0 = PATH_SCREEN_X[entityIndex][segmentIndex - 1];
                int y0 = PATH_SCREEN_Y[entityIndex][segmentIndex - 1];
                int x1 = PATH_SCREEN_X[entityIndex][segmentIndex];
                int y1 = PATH_SCREEN_Y[entityIndex][segmentIndex];
                canvas.drawLine(x0, y0, x1, y1);
            }
            for (int pointIndex = 0; pointIndex < pointCount; pointIndex++) {
                int px = PATH_SCREEN_X[entityIndex][pointIndex];
                int py = PATH_SCREEN_Y[entityIndex][pointIndex];
                canvas.fillRect(px - 1, py - 1, 3.0f, 3.0f);
            }
            OfficeEntity entity = GameSimulation.office.officeEntities[entityIndex];
            int targetScreenX = OfficeWalkCoordHelper.walkVirtualToScreenX(entity.walkTargetX, entity.walkTargetY);
            int targetScreenY = OfficeWalkCoordHelper.walkVirtualToScreenY(entity.walkTargetX, entity.walkTargetY);
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
            canvas.drawLine(
                    PATH_SCREEN_X[entityIndex][pointCount - 1],
                    PATH_SCREEN_Y[entityIndex][pointCount - 1],
                    targetScreenX,
                    targetScreenY);
            canvas.fillRect(targetScreenX - 2, targetScreenY - 2, 5.0f, 5.0f);
        }
    }
}
