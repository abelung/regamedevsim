package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Console catalog entry (96 slots, {@code AddNaiyo}). */
public final class ConsoleDefinition {

    public int externalId;
    public String displayName = "";
    public int unlockState;
    public int devCostPoints;
    public int statPoints;
    public int fanRequirement;
    public int salesMilestonePoints;
    public int salesPoints;
    public final int[] budgetCategoryByTier = new int[3];
    public final int[] educationUnlockReq = new int[3];

    public void readProgressFromSave(DataInputStream in) throws IOException {
        unlockState = in.readInt();
        salesPoints = in.readInt();
        salesMilestonePoints = in.readInt();
        statPoints = in.readInt();
    }

    public void writeProgressToSave(DataOutputStream out) throws IOException {
        out.writeInt(unlockState);
        out.writeInt(salesPoints);
        out.writeInt(salesMilestonePoints);
        out.writeInt(statPoints);
    }
}
