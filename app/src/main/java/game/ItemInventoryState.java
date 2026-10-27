package game;

/** Item type use counters (save) and zz_data {@code AddItem} typeId → catalog row mapping (boot). */
public final class ItemInventoryState {

    public static final int TYPE_COUNT = 16;

    public final int[] useCountByTypeId = new int[TYPE_COUNT];

    public final int[] typeToCatalogIndex = new int[TYPE_COUNT];

    public int activeUseCatalogIndex = -1;

    public void resetUseCounts() {
        for (int typeIndex = 0; typeIndex < useCountByTypeId.length; typeIndex++) {
            useCountByTypeId[typeIndex] = 0;
        }
    }
}
