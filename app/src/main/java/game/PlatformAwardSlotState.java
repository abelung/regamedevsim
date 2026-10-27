package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Per-slot GOTY / expo award progress ({@link GameMarketState#platformAwardSlots}). */
public final class PlatformAwardSlotState {

    public int releaseState;

    public int unlockWeek;

    public void readFromSave(DataInputStream in) throws IOException {
        releaseState = in.readInt();
        unlockWeek = in.readInt();
    }

    public void writeToSave(DataOutputStream out) throws IOException {
        out.writeInt(releaseState);
        out.writeInt(unlockWeek);
    }
}
