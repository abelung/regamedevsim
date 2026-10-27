package game;

import kui.IkarBitmap;
import runtime.GameRuntime;

/** Shared UI/office sprite sheets, title art, event panels, and hard-sprite LRU keys. */
public final class AssetTextureState {

    public static final int SPRITE_INTERFACE_BAR = 73;
    public static final int SPRITE_MAIN00 = 74;
    public static final int SPRITE_MAIN_UI = 75;
    public static final int SPRITE_PC = 76;
    public static final int SPRITE_TITLE0 = 78;
    public static final int SPRITE_TITLE1 = 79;

    public static final int HARD_SPRITE_NAME_OFFSET = 44;
    public static final int FLOOR_SPRITE_INDEX_OFFSET = 39;
    public static final int EVENT_PANEL_SPRITE_INDEX_OFFSET = 27;
    public static final int OFFICE_OVERLAY_SPRITE_BASE_INDEX = 42;

    public enum BackgroundTextureKind {
        FLOOR(0),
        OVERLAY(1),
        EVENT_PANEL(4);

        public final int id;

        BackgroundTextureKind(int id) {
            this.id = id;
        }

        public boolean matches(int kind) {
            return this.id == kind;
        }
    }

    public static final String[] spriteBaseNames = {
            "body0", "body1", "body2", "body3", "body4", "body5", "body6", "body7", "body8", "body9",
            "body10", "body11", "body12", "body13", "body14", "body15", "body16", "body17", "body18",
            "body19", "body20", "body21", "body22", "body23", "body24", "chair", "desk0", "event0",
            "event1", "event2", "event3", "event4", "event5", "event6", "event7", "event8", "face0",
            "face1", "face2", "floor0", "floor1", "floor2", "floorparts0", "fukidasi", "hard00",
            "hard01", "hard02", "hard03", "hard04", "hard05", "hard06", "hard07", "hard08", "hard09",
            "hard10", "hard11", "hard12", "hard13", "hard14", "hard15", "hard16", "hard17", "hard18",
            "hard19", "hard20", "hard21", "hard22", "hard23", "hard24", "hard25", "hard26", "hard27",
            "hard28", "interface0", "jobtype", "main00", "main01", "pc", "title0", "title1",
    };

    public IkarBitmap titleBgTexture;

    public IkarBitmap titleMascotTexture;

    public IkarBitmap main00SpriteSheet;

    public IkarBitmap mainUiSpriteSheet;

    public IkarBitmap pcSpriteSheet;

    public IkarBitmap interfaceBarSpriteSheet;

    public IkarBitmap eventPanelTexture;

    int titleBgTextureKeyIndex = -1;

    int eventPanelTextureKeyIndex = -1;

    int titleMascotTextureKeyIndex = -1;

    public int backgroundLoadKind;

    public final int[] pendingKeyActionQueue = new int[]{-1, -1, -1, -1, -1};

    public void queueBootLoadStep(int loadKind) {
        GameSimulation.boot.textureLoadCounter++;
        backgroundLoadKind = loadKind;
    }

    public void clearPendingHardSpriteQueue() {
        for (int queueIndex = 0; queueIndex < pendingKeyActionQueue.length; queueIndex++) {
            pendingKeyActionQueue[queueIndex] = -1;
        }
    }

    public void releaseEventPanelTexture() {
        eventPanelTexture = null;
    }

    public void clearTitleTextures() {
        titleBgTexture = null;
        titleMascotTexture = null;
    }

    public void releaseTransientWeekTextures() {
        releaseEventPanelTexture();
        IkarBitmap[] hardSpriteTextures = GameSimulation.sprites.hardSpriteTextures;
        for (int hardSpriteReleaseIndex = 0; hardSpriteReleaseIndex < hardSpriteTextures.length; hardSpriteReleaseIndex++) {
            hardSpriteTextures[hardSpriteReleaseIndex] = null;
        }
        clearPendingHardSpriteQueue();
    }

    public void reloadTitleScreenTextures(GameRuntime runtime) {
        titleBgTexture = null;
        titleMascotTexture = null;
        titleBgTextureKeyIndex = SPRITE_TITLE0;
        titleMascotTextureKeyIndex = SPRITE_TITLE1;
        titleBgTexture = runtime.findTextureByName(spriteBaseNames[SPRITE_TITLE0] + ".png");
        titleMascotTexture = runtime.findTextureByName(spriteBaseNames[SPRITE_TITLE1] + ".png");
    }

    public void loadCoreUiSheets(GameRuntime runtime) {
        mainUiSpriteSheet = runtime.findTextureByName(spriteBaseNames[SPRITE_MAIN_UI] + ".png");
        pcSpriteSheet = runtime.findTextureByName(spriteBaseNames[SPRITE_PC] + ".png");
        main00SpriteSheet = runtime.findTextureByName(spriteBaseNames[SPRITE_MAIN00] + ".png");
        interfaceBarSpriteSheet = runtime.findTextureByName(spriteBaseNames[SPRITE_INTERFACE_BAR] + ".png");
        titleBgTexture = runtime.findTextureByName(spriteBaseNames[SPRITE_TITLE0] + ".png");
        titleMascotTexture = runtime.findTextureByName(spriteBaseNames[SPRITE_TITLE1] + ".png");
    }

    public void loadOfficeFloorAndOverlay(GameRuntime runtime, int officeSizeTier) {
        loadBackgroundTexture(runtime, BackgroundTextureKind.FLOOR.id, officeSizeTier);
        loadBackgroundTexture(runtime, BackgroundTextureKind.OVERLAY.id, OFFICE_OVERLAY_SPRITE_BASE_INDEX);
    }

    public boolean needsBackgroundReload(int backgroundTextureKind, int spriteBaseIndex) {
        if (BackgroundTextureKind.FLOOR.matches(backgroundTextureKind)) {
            return titleBgTextureKeyIndex != spriteBaseIndex;
        }
        if (BackgroundTextureKind.OVERLAY.matches(backgroundTextureKind)) {
            return titleMascotTextureKeyIndex != spriteBaseIndex;
        }
        if (BackgroundTextureKind.EVENT_PANEL.matches(backgroundTextureKind)) {
            return eventPanelTextureKeyIndex != spriteBaseIndex;
        }
        return false;
    }

    public void loadBackgroundTexture(GameRuntime runtime, int backgroundTextureKind, int spriteBaseIndex) {
        if (BackgroundTextureKind.FLOOR.matches(backgroundTextureKind)) {
            int titleBgSpriteIndex = spriteBaseIndex + FLOOR_SPRITE_INDEX_OFFSET;
            titleBgTexture = null;
            titleBgTexture = runtime.findTextureByName(spriteBaseNames[titleBgSpriteIndex] + ".png");
            titleBgTextureKeyIndex = titleBgSpriteIndex;
            return;
        }
        if (BackgroundTextureKind.OVERLAY.matches(backgroundTextureKind)) {
            titleMascotTexture = null;
            titleMascotTextureKeyIndex = spriteBaseIndex;
            titleMascotTexture = runtime.findTextureByName(spriteBaseNames[spriteBaseIndex] + ".png");
            return;
        }
        if (BackgroundTextureKind.EVENT_PANEL.matches(backgroundTextureKind)) {
            int eventPanelSpriteIndex = spriteBaseIndex + EVENT_PANEL_SPRITE_INDEX_OFFSET;
            eventPanelTextureKeyIndex = eventPanelSpriteIndex;
            eventPanelTexture = null;
            eventPanelTexture = runtime.findTextureByName(spriteBaseNames[eventPanelSpriteIndex] + ".png");
        }
    }

    public void ensureHardSpriteTextureLoaded(GameRuntime runtime, int spriteIndex) {
        if (GameSimulation.sprites.hardSpriteTextures[spriteIndex] != null) {
            return;
        }
        GameSimulation.sprites.hardSpriteTextures[spriteIndex] =
                runtime.findTextureByName(spriteBaseNames[spriteIndex + HARD_SPRITE_NAME_OFFSET] + ".png");
        int evictedIndex = pendingKeyActionQueue[0];
        if (evictedIndex != -1 && GameSimulation.sprites.hardSpriteTextures[evictedIndex] != null) {
            GameSimulation.sprites.hardSpriteTextures[evictedIndex] = null;
        }
        for (int queueIndex = 0; queueIndex < pendingKeyActionQueue.length - 1; queueIndex++) {
            pendingKeyActionQueue[queueIndex] = pendingKeyActionQueue[queueIndex + 1];
        }
        pendingKeyActionQueue[pendingKeyActionQueue.length - 1] = spriteIndex;
    }
}
