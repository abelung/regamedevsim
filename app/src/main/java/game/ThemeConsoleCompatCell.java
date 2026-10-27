package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Theme × console compatibility matrix cell (32 × 128). */
public final class ThemeConsoleCompatCell {

    public byte compatRating;
    public byte unlocked;

    public void readUnlockedFromSave(DataInputStream in) throws IOException {
        unlocked = in.readByte();
    }

    public void writeUnlockedToSave(DataOutputStream out) throws IOException {
        out.writeByte(unlocked);
    }
}
