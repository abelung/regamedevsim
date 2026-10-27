package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** One staff skill axis: innate base points and training bonus (save: base then trained). */
public final class StaffStatAxis {

    public int basePoints;
    public int trainedPoints;

    public void readFromSave(DataInputStream in) throws IOException {
        basePoints = in.readInt();
        trainedPoints = in.readInt();
    }

    public void writeToSave(DataOutputStream out) throws IOException {
        out.writeInt(basePoints);
        out.writeInt(trainedPoints);
    }
}
