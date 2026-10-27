package game;

/** Item shop modes ({@link BoothState#subScreenPhase} on {@link GameSimulation#SCREEN_ITEM_SHOP}). */
public enum ItemShopPhase {
    USE(0),
    PURCHASE(1),
    UNKNOWN(-1);

    public final int id;

    ItemShopPhase(int id) {
        this.id = id;
    }

    public boolean matches(int phase) {
        return this.id == phase;
    }

    public static ItemShopPhase fromId(int phase) {
        for (ItemShopPhase value : values()) {
            if (value.id == phase) {
                return value;
            }
        }
        return UNKNOWN;
    }
}
