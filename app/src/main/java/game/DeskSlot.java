package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Office desk slot: staff assignment and linked sprite pool indices (50 slots). */
public final class DeskSlot {

    public int staffRosterId;
    public int seatedBodySpriteSlot;
    public int walkingBodySpriteSlot;
    public int walkingFaceSpriteSlot;
    public int chairSpriteSlot;

    public void readFromSave(DataInputStream in) throws IOException {
        staffRosterId = in.readInt();
        seatedBodySpriteSlot = in.readInt();
        walkingBodySpriteSlot = in.readInt();
        walkingFaceSpriteSlot = in.readInt();
        chairSpriteSlot = in.readInt();
    }

    public void writeToSave(DataOutputStream out) throws IOException {
        out.writeInt(staffRosterId);
        out.writeInt(seatedBodySpriteSlot);
        out.writeInt(walkingBodySpriteSlot);
        out.writeInt(walkingFaceSpriteSlot);
        out.writeInt(chairSpriteSlot);
    }
}
