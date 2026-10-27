package game;

/** Office floor sprite pool, Y-sort draw order, and walk-graph nodes (128 each). */
public final class OfficeSpriteLayer {

    public static final int CAPACITY = 128;

    public final OfficeSpriteSlot[] sprites = new OfficeSpriteSlot[CAPACITY];
    public final int[] depthSortOrder = new int[CAPACITY];
    public final OfficeWalkNode[] walkNodes = new OfficeWalkNode[CAPACITY];

    public OfficeSpriteLayer() {
        for (int i = 0; i < sprites.length; i++) {
            sprites[i] = new OfficeSpriteSlot();
        }
        for (int i = 0; i < walkNodes.length; i++) {
            walkNodes[i] = new OfficeWalkNode();
        }
    }
}
