package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.lang.reflect.Array;

/** Booth / convention / expo visitor state ({@link ExpoRecruitmentState#booth}, {@link ScreenNavigationState#SCREEN_BOOTH}, {@link ScreenNavigationState#SCREEN_CONVENTION}). */
public final class BoothState {

    public int consoleTierIndex;
    public int paradeVisitorBonusTier;
    public int peakVisitorRecordAnimTick;
    public int visitorCount;
    public int visitorGainFromGame;
    public int visitorGainFromFans;
    public int peakVisitorCount;
    public int subScreenPhase;
    public int staffParadeWalkDirection;

    public static final BodyFacePreset[] VISITOR_PORTRAIT_PRESETS = {
            new BodyFacePreset(-1, 11, 48, 0, 17, 16, 0, 0, 0, 0, 16, 15, 0, 0),
            new BodyFacePreset(1, 7, 48, 16, 17, 18, 0, 0, 64, 0, 16, 15, 0, 0),
    };

    public static final int[] VISITOR_BODY_TYPE_POOL = {0, 1, 0, 2};

    public final BoothStaffSlot[] staffSlots = new BoothStaffSlot[2];
    public final int[][] staffAssignGrid = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 3, 3);

    public BoothState() {
        for (int staffSlotIndex = 0; staffSlotIndex < staffSlots.length; staffSlotIndex++) {
            staffSlots[staffSlotIndex] = new BoothStaffSlot();
        }
    }

    public void readFromSave(DataInputStream in) throws IOException {
        visitorCount = in.readInt();
        peakVisitorCount = in.readInt();
    }

    public void writeToSave(DataOutputStream out) throws IOException {
        out.writeInt(visitorCount);
        out.writeInt(peakVisitorCount);
    }

    public void readStaffSlotsFromSave(DataInputStream in) throws IOException {
        for (int staffSlotIndex = 0; staffSlotIndex < staffSlots.length; staffSlotIndex++) {
            staffSlots[staffSlotIndex].readFromSave(in);
        }
    }

    public void writeStaffSlotsToSave(DataOutputStream out) throws IOException {
        for (int staffSlotIndex = 0; staffSlotIndex < staffSlots.length; staffSlotIndex++) {
            staffSlots[staffSlotIndex].writeToSave(out);
        }
    }

    public void readStaffAssignGridFromSave(DataInputStream in) throws IOException {
        for (int rowIndex = 0; rowIndex < staffAssignGrid.length; rowIndex++) {
            staffAssignGrid[rowIndex][0] = in.readInt();
            staffAssignGrid[rowIndex][1] = in.readInt();
            staffAssignGrid[rowIndex][2] = in.readInt();
        }
    }

    public void writeStaffAssignGridToSave(DataOutputStream out) throws IOException {
        for (int rowIndex = 0; rowIndex < staffAssignGrid.length; rowIndex++) {
            out.writeInt(staffAssignGrid[rowIndex][0]);
            out.writeInt(staffAssignGrid[rowIndex][1]);
            out.writeInt(staffAssignGrid[rowIndex][2]);
        }
    }

    public void readStaffPortraitPairsFromSave(DataInputStream in, OfficeRuntimeState office) throws IOException {
        for (int boothStaffSavePairIndex = 0; boothStaffSavePairIndex < staffSlots.length; boothStaffSavePairIndex++) {
            BoothStaffSlot boothStaffSlot = staffSlots[boothStaffSavePairIndex];
            OfficeEntity officeEntity = office.officeEntities[boothStaffSlot.officeEntityIndex];
            office.staffMembers[officeEntity.rosterId].readBoothPortraitFromSave(in);
        }
    }

    public void writeStaffPortraitPairsToSave(DataOutputStream out, OfficeRuntimeState office) throws IOException {
        for (int boothStaffSavePairIndex = 0; boothStaffSavePairIndex < staffSlots.length; boothStaffSavePairIndex++) {
            BoothStaffSlot boothStaffSlot = staffSlots[boothStaffSavePairIndex];
            OfficeEntity officeEntity = office.officeEntities[boothStaffSlot.officeEntityIndex];
            office.staffMembers[officeEntity.rosterId].writeBoothPortraitToSave(out);
        }
    }
}
