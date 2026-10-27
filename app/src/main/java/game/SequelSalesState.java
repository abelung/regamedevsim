package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Sequel dev pick, release match flags, and post-release sales tracking ({@link SalesAnalyticsState#sequelSales}). */
public final class SequelSalesState {

    public static final int SLOT_LOOKUP_GENRE_ID = 25;

    public int projectCount;

    public int sourceGameIndex = -1;

    public int themeMatchKind;

    public int consoleMatchKind;

    public int trackingPhase;

    public int chartSlotIndex;

    public int hypeDecay;
    public int reviewBoost;
    public int baselineUnits;
    public int cooldownWeeks;
    public int revenuePaidMan;
    public int targetUnits;

    public int slotLookupGenreId = SLOT_LOOKUP_GENRE_ID;

    public boolean isSequelDev() {
        return sourceGameIndex != -1;
    }

    public boolean isTrackingActive() {
        return trackingPhase > 0;
    }

    public void readTrackingFieldsFromSave(DataInputStream in) throws IOException {
        trackingPhase = in.readInt();
        chartSlotIndex = in.readInt();
        hypeDecay = in.readInt();
        reviewBoost = in.readInt();
        baselineUnits = in.readInt();
        cooldownWeeks = in.readInt();
        revenuePaidMan = in.readInt();
        targetUnits = in.readInt();
    }

    public void writeTrackingFieldsToSave(DataOutputStream out) throws IOException {
        out.writeInt(trackingPhase);
        out.writeInt(chartSlotIndex);
        out.writeInt(hypeDecay);
        out.writeInt(reviewBoost);
        out.writeInt(baselineUnits);
        out.writeInt(cooldownWeeks);
        out.writeInt(revenuePaidMan);
        out.writeInt(targetUnits);
    }
}
