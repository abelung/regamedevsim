package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Theme catalog entry (24 slots, {@code AddZyanru}). */
public final class ThemeDefinition {

    public int externalId;
    public String name = "";
    public int unlockState;
    public int devCostPoints;
    public int statPoints;
    public int genrePointsBonus;
    public int salesPoints;
    public int unlockRequiredJobIndex;
    public int unlockRequiredJobLevel;
    public int salesMilestonePoints;
    public final int[] budgetCategoryByTier = new int[3];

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
