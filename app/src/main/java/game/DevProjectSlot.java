package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Dev project / genre slot (30 entries). Indexed by slot or genre id. */
public final class DevProjectSlot {

    public String title = "";
    public int slotState;
    public int genreId;
    public int hardSpriteIndex;
    public int devCostMan;
    public int genreSalesWeightPercent;
    public int sequelFlag;
    public int baseCost;
    public int cumulativeSales;
    public int genrePoints;
    public int themeStatPoints;
    public int genreStatPoints;
    public int genreLevel;
    public int startWeek;
    public int salesStartWeek;
    public int salesEndWeek;
    public int leadStaffRosterId;
    public int registerField15;
    public int registerField16;
    public int devBudgetMan;

    public void readFromSave(DataInputStream in) throws IOException {
        slotState = in.readInt();
        sequelFlag = in.readInt();
        cumulativeSales = in.readInt();
        themeStatPoints = in.readInt();
        genreStatPoints = in.readInt();
        genreLevel = in.readInt();
        startWeek = in.readInt();
    }

    public void writeToSave(DataOutputStream out) throws IOException {
        out.writeInt(slotState);
        out.writeInt(sequelFlag);
        out.writeInt(cumulativeSales);
        out.writeInt(themeStatPoints);
        out.writeInt(genreStatPoints);
        out.writeInt(genreLevel);
        out.writeInt(startWeek);
    }
}
