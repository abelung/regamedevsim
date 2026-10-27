package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Active game sales chart slot (8 entries). */
public final class SaleSlot {

    public int gameIndex = -1;
    public int endCooldownWeeks;
    public int hypePrice;
    public int listPrice;
    public int monthSalesMultiplier;
    public int salePrice;
    public final int[] weeklyUnits = new int[16];
    public final int[] chartWeeks = new int[16];
    public final int[] flags = new int[16];

    public void readFromSave(DataInputStream in) throws IOException {
        gameIndex = in.readInt();
        if (gameIndex < 0) {
            return;
        }
        endCooldownWeeks = in.readInt();
        hypePrice = in.readInt();
        listPrice = in.readInt();
        monthSalesMultiplier = in.readInt();
        salePrice = in.readInt();
        for (int saleWeekIndex = 0; saleWeekIndex < weeklyUnits.length; saleWeekIndex++) {
            weeklyUnits[saleWeekIndex] = in.readInt();
            chartWeeks[saleWeekIndex] = in.readInt();
            flags[saleWeekIndex] = in.readInt();
        }
    }

    public void writeToSave(DataOutputStream out) throws IOException {
        out.writeInt(gameIndex);
        if (gameIndex < 0) {
            return;
        }
        out.writeInt(endCooldownWeeks);
        out.writeInt(hypePrice);
        out.writeInt(listPrice);
        out.writeInt(monthSalesMultiplier);
        out.writeInt(salePrice);
        for (int saleWeekIndex = 0; saleWeekIndex < weeklyUnits.length; saleWeekIndex++) {
            out.writeInt(weeklyUnits[saleWeekIndex]);
            out.writeInt(chartWeeks[saleWeekIndex]);
            out.writeInt(flags[saleWeekIndex]);
        }
    }
}
