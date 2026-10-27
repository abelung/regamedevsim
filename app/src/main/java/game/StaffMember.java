package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Staff roster member core profile (96 roster ids). */
public final class StaffMember {

    public int specialStaffSlot;
    public String defaultName = "";
    public String displayName = "";
    public String bioLine = "";
    public int employmentStatus;
    public int deskSlotIndex;
    public int hireRoleCategory;
    public byte bodySpriteId;
    public byte faceSpriteId;
    public int trainingStaminaRemaining;
    public int jobTitleIndex;
    public int weeklyStatGain;
    public int staminaMax;
    public int jobId;
    public int ageYears;
    public int hireFeeMan;
    public int officeEntityIndex;
    public int jobUnlockTier;
    public int assignedDeskSlot;
    public int deskPresenceFlag;
    public final StaffMemberStats stats = new StaffMemberStats();
    public int promotionCostMan;
    public final int[] jobLevelByJobId = new int[8];
    public int outsourceJobGenreId;
    public String outsourceJobName = "";
    public int outsourceJobCost;
    public int outsourceJobWeeks;
    public int outsourceJobStatGain;
    public String outsourceJobDesc = "";

    public boolean isSaveableRosterEntry() {
        return hireRoleCategory <= 2;
    }

    public void readFromSave(DataInputStream in) throws IOException {
        employmentStatus = in.readInt();
        deskSlotIndex = in.readInt();
        jobTitleIndex = in.readInt();
        trainingStaminaRemaining = in.readInt();
        jobId = in.readInt();
        officeEntityIndex = in.readInt();
        assignedDeskSlot = in.readInt();
        for (int jobLevelIndex = 0; jobLevelIndex < jobLevelByJobId.length; jobLevelIndex++) {
            jobLevelByJobId[jobLevelIndex] = in.readInt();
        }
        deskPresenceFlag = in.readInt();
        stats.readFromSave(in);
    }

    public void writeToSave(DataOutputStream out) throws IOException {
        out.writeInt(employmentStatus);
        out.writeInt(deskSlotIndex);
        out.writeInt(jobTitleIndex);
        out.writeInt(trainingStaminaRemaining);
        out.writeInt(jobId);
        out.writeInt(officeEntityIndex);
        out.writeInt(assignedDeskSlot);
        for (int jobLevelIndex = 0; jobLevelIndex < jobLevelByJobId.length; jobLevelIndex++) {
            out.writeInt(jobLevelByJobId[jobLevelIndex]);
        }
        out.writeInt(deskPresenceFlag);
        stats.writeToSave(out);
    }

    public void readBoothPortraitFromSave(DataInputStream in) throws IOException {
        defaultName = in.readUTF();
        bodySpriteId = in.readByte();
        faceSpriteId = in.readByte();
    }

    public void writeBoothPortraitToSave(DataOutputStream out) throws IOException {
        out.writeUTF(defaultName);
        out.writeByte(bodySpriteId);
        out.writeByte(faceSpriteId);
    }
}
