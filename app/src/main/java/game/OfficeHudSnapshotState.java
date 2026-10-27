package game;

/** Last-drawn office HUD values and deferred floor-texture reload ({@link GameSimulation#officeHud}). */
public final class OfficeHudSnapshotState {

    public static final int SLOT_COUNT = 8;

    public int moneyYenMan = -1;

    public int floorTextureReloadTicks;

    public int weekTickTenth = -1;

    public int weekIndex = -1;

    public int projectBannerSignature = -1;

    public final int[] reserved = new int[SLOT_COUNT - 5];

    public void invalidateAll() {
        moneyYenMan = -1;
        weekTickTenth = -1;
        weekIndex = -1;
        projectBannerSignature = -1;
        for (int reservedIndex = 0; reservedIndex < reserved.length; reservedIndex++) {
            reserved[reservedIndex] = -1;
        }
        floorTextureReloadTicks = -1;
    }

    public void scheduleFloorTextureReload(int ticks) {
        floorTextureReloadTicks = ticks;
    }

    public boolean tickFloorTextureReload(GameSimulation sim) {
        if (floorTextureReloadTicks <= 0) {
            return false;
        }
        floorTextureReloadTicks--;
        sim.loadOfficeFloorAndOverlay(GameSimulation.sprites.officeSizeTier);
        return true;
    }
}
