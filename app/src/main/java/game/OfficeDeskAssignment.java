package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Staff seated at one office desk position (12 slots by office tier). */
public final class OfficeDeskAssignment {

    public int staffRosterId = -1;
    public int statBoostUsedFlag;

    public void readFromSave(DataInputStream in) throws IOException {
        staffRosterId = in.readInt();
        statBoostUsedFlag = in.readInt();
    }

    public void writeToSave(DataOutputStream out) throws IOException {
        out.writeInt(staffRosterId);
        out.writeInt(statBoostUsedFlag);
    }
}
