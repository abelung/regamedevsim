package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Job-fair booth staff pair slot (2 slots). */
public final class BoothStaffSlot {

    public int officeEntityIndex;
    public int socialActionCount;
    public int socialActionFlag;

    public void readFromSave(DataInputStream in) throws IOException {
        officeEntityIndex = in.readInt();
        socialActionCount = in.readInt();
        socialActionFlag = in.readInt();
    }

    public void writeToSave(DataOutputStream out) throws IOException {
        out.writeInt(officeEntityIndex);
        out.writeInt(socialActionCount);
        out.writeInt(socialActionFlag);
    }
}
