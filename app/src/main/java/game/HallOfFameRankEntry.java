package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Top-selling game entry in the hall-of-fame rank list (10 ranks). */
public final class HallOfFameRankEntry {

    public String title = "";
    public int salesUnits;
    public int gameSlotId = -1;

    public void readFromSave(DataInputStream in) throws IOException {
        title = in.readUTF();
        salesUnits = in.readInt();
        gameSlotId = in.readInt();
    }

    public void writeToSave(DataOutputStream out) throws IOException {
        out.writeUTF(title);
        out.writeInt(salesUnits);
        out.writeInt(gameSlotId);
    }
}
