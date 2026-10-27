package game;

/** Office scrolling news banner queue and screen banner text. */
public final class ScrollingBannerState {

    public static final int SLOT_COUNT = 16;

    public String randomEventBannerText;

    public String educationConsoleUnlockBannerText = "";

    public final ScrollingBannerSlot[] slots = new ScrollingBannerSlot[SLOT_COUNT];

    public ScrollingBannerState() {
        for (int slotIndex = 0; slotIndex < slots.length; slotIndex++) {
            slots[slotIndex] = new ScrollingBannerSlot();
        }
    }

    public void enqueue(String bannerText) {
        enqueue(bannerText, -1);
    }

    public void enqueue(String bannerText, int iconMode) {
        for (int slotIndex = 0; slotIndex < slots.length; slotIndex++) {
            if (slots[slotIndex].ticksRemaining == 0) {
                slots[slotIndex].text = bannerText;
                slots[slotIndex].ticksRemaining = 96;
                slots[slotIndex].startTick = slots[slotIndex].ticksRemaining;
                slots[slotIndex].iconMode = iconMode;
                return;
            }
        }
    }

    public void tickOffice(GameSimulation sim) {
        for (int bannerSlotIndex = 0; bannerSlotIndex < slots.length && slots[bannerSlotIndex].ticksRemaining > 0; bannerSlotIndex++) {
            ScrollingBannerSlot bannerSlot = slots[bannerSlotIndex];
            if (bannerSlotIndex <= 0 || bannerSlot.ticksRemaining <= 16) {
                if (bannerSlotIndex == 0 && GameSimulation.screenNav.isPauseOverlayClosed()
                        && GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE) {
                    bannerSlot.ticksRemaining = bannerSlot.ticksRemaining - 1;
                }
                if (bannerSlotIndex == 0 && bannerSlot.ticksRemaining == 0) {
                    for (int bannerQueueIndex = 0; bannerQueueIndex < slots.length - 1; bannerQueueIndex++) {
                        ScrollingBannerSlot nextBannerSlot = slots[bannerQueueIndex + 1];
                        ScrollingBannerSlot shiftBannerSlot = slots[bannerQueueIndex];
                        if (nextBannerSlot.text == null) {
                            nextBannerSlot.text = "";
                        }
                        shiftBannerSlot.text = nextBannerSlot.text;
                        shiftBannerSlot.ticksRemaining = nextBannerSlot.ticksRemaining;
                        shiftBannerSlot.iconMode = nextBannerSlot.iconMode;
                    }
                    ScrollingBannerSlot clearedBannerSlot = slots[slots.length - 1];
                    clearedBannerSlot.text = "";
                    clearedBannerSlot.ticksRemaining = 0;
                    clearedBannerSlot.iconMode = 0;
                }
            } else if (GameSimulation.screenNav.isPauseOverlayClosed()
                    && GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE) {
                bannerSlot.ticksRemaining = bannerSlot.ticksRemaining - 1;
            }
            if (GameSimulation.screenNav.isPauseOverlayClosed()
                    && GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE
                    && bannerSlot.startTick - bannerSlot.ticksRemaining == 1) {
                sim.playAudioTrack(1, 3);
            }
        }
    }
}
