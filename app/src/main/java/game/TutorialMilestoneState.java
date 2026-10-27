package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Tutorial / intro one-shot flags (save blob: 30 × {@code short}, fixed save order).
 * Each field tracks whether a hint or milestone dialog was already shown.
 */
public final class TutorialMilestoneState {

    public static final int FLAG_COUNT = 30;

    public short introSecretary;

    public short itemShopVendorIntro;

    public short gameExpoInvite;

    /** Save schema padding slot 3. */
    public short reservedMilestoneSlot3;

    public short fullCatalogReleased;

    public short devCompleteSequelHint;

    public short staffLevelUpHint;

    public short marchSalaryPhase;

    public short yearEndForecastHint;

    public short devPoints40Dialog;

    public short projectSalesEndHint;

    public short devProgressStarted;

    public short newGameBudgetHint;

    public short releaseOrWealthDialog;

    public short boothYearStatsNoChange;

    public short money12000Dialog;

    public short jobFairRecruitHint;

    public final short[] reserved = new short[FLAG_COUNT - 17];

    public void writeToSave(DataOutputStream out) throws IOException {
        out.writeShort(introSecretary);
        out.writeShort(itemShopVendorIntro);
        out.writeShort(gameExpoInvite);
        out.writeShort(reservedMilestoneSlot3);
        out.writeShort(fullCatalogReleased);
        out.writeShort(devCompleteSequelHint);
        out.writeShort(staffLevelUpHint);
        out.writeShort(marchSalaryPhase);
        out.writeShort(yearEndForecastHint);
        out.writeShort(devPoints40Dialog);
        out.writeShort(projectSalesEndHint);
        out.writeShort(devProgressStarted);
        out.writeShort(newGameBudgetHint);
        out.writeShort(releaseOrWealthDialog);
        out.writeShort(boothYearStatsNoChange);
        out.writeShort(money12000Dialog);
        out.writeShort(jobFairRecruitHint);
        for (int reservedIndex = 0; reservedIndex < reserved.length; reservedIndex++) {
            out.writeShort(reserved[reservedIndex]);
        }
    }

    public void readFromSave(DataInputStream in) throws IOException {
        introSecretary = in.readShort();
        itemShopVendorIntro = in.readShort();
        gameExpoInvite = in.readShort();
        reservedMilestoneSlot3 = in.readShort();
        fullCatalogReleased = in.readShort();
        devCompleteSequelHint = in.readShort();
        staffLevelUpHint = in.readShort();
        marchSalaryPhase = in.readShort();
        yearEndForecastHint = in.readShort();
        devPoints40Dialog = in.readShort();
        projectSalesEndHint = in.readShort();
        devProgressStarted = in.readShort();
        newGameBudgetHint = in.readShort();
        releaseOrWealthDialog = in.readShort();
        boothYearStatsNoChange = in.readShort();
        money12000Dialog = in.readShort();
        jobFairRecruitHint = in.readShort();
        for (int reservedIndex = 0; reservedIndex < reserved.length; reservedIndex++) {
            reserved[reservedIndex] = in.readShort();
        }
    }
}
