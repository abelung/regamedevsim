package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import ikar.android.util.IkarStringUtil;

/** Job fair recruitment state ({@link ExpoRecruitmentState#jobFair}, {@link ScreenNavigationState#SCREEN_JOB_FAIR_RECRUIT}, {@link ScreenNavigationState#SCREEN_BOOTH}). */
public final class JobFairState {

    public int recruitAnimPhase;
    public int recruitCountdown;
    public int hireViaJobFairFlag;
    public int targetStaffRosterId;
    public int entryCount;
    public int selectedEntryIndex;
    public int activeRecruitmentIndex;
    public int visitorCountdown;

    public final JobFairEntry[] entries = new JobFairEntry[10];

    public JobFairState() {
        for (int entryIndex = 0; entryIndex < entries.length; entryIndex++) {
            entries[entryIndex] = new JobFairEntry();
        }
    }

    public void applyOfficeTierUnlocks(int officeSizeTier) {
        if (officeSizeTier == 0) {
            entries[0].activeFlag = 1;
            entries[1].activeFlag = 1;
            entries[2].activeFlag = 1;
            entries[3].activeFlag = 0;
            entries[4].activeFlag = 0;
            entries[5].activeFlag = 0;
        } else if (officeSizeTier == 1) {
            entries[0].activeFlag = 1;
            entries[1].activeFlag = 1;
            entries[2].activeFlag = 1;
            entries[3].activeFlag = 1;
            entries[4].activeFlag = 1;
            entries[5].activeFlag = 0;
        } else if (officeSizeTier == 2) {
            entries[0].activeFlag = 1;
            entries[1].activeFlag = 1;
            entries[2].activeFlag = 1;
            entries[3].activeFlag = 1;
            entries[4].activeFlag = 1;
            entries[5].activeFlag = 1;
        }
    }

    public void tickVisitorCountdown() {
        if (visitorCountdown <= 0) {
            return;
        }
        int countdownNext = visitorCountdown - 1;
        visitorCountdown = countdownNext;
        if (countdownNext == 0) {
            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.JOB_FAIR_RECRUIT, 0, 0);
        }
    }

    public void populateActiveEntryPicker() {
        GameSimulation.menuNav.listItemCount = 0;
        for (int entryIndex = 0; entryIndex < entryCount; entryIndex++) {
            if (entries[entryIndex].activeFlag == 1) {
                int writeIndex = GameSimulation.menuNav.listItemCount;
                GameSimulation.menuNav.listItemCount = writeIndex + 1;
                GameSimulation.menuNav.listItemIds[writeIndex] = entryIndex;
            }
        }
    }

    public void confirmBoothEntry(GameSimulation sim, int entryIndex) {
        JobFairEntry entry = entries[entryIndex];
        selectedEntryIndex = entryIndex;
        GameSimulation.economy.addMoney(-entry.costMan, 5);
        activeRecruitmentIndex = entryIndex;
        visitorCountdown = entry.visitorGain;
        sim.showMessageDialog(GameSimulation.zzData.strings[activeRecruitmentIndex + 1300], 0);
    }

    public void resetRecruitScreenState() {
        recruitAnimPhase = 0;
        recruitCountdown = 0;
        GameSimulation.message.messageScrollPageIndex = 0;
        GameSimulation.input.holdTickCount = -999;
    }

    public static final int RECRUIT_MESSAGE_LINES_PER_PAGE = 6;

    public int recruitMessageLastPageIndex() {
        return (GameSimulation.message.messageLineCount - 1) / RECRUIT_MESSAGE_LINES_PER_PAGE;
    }

    public void scrollRecruitMessagePage(int delta) {
        int nextPage = GameSimulation.message.messageScrollPageIndex + delta;
        int lastPage = recruitMessageLastPageIndex();
        if (nextPage < 0) {
            GameSimulation.message.messageScrollPageIndex = lastPage;
        } else if (nextPage > lastPage) {
            GameSimulation.message.messageScrollPageIndex = 0;
        } else {
            GameSimulation.message.messageScrollPageIndex = nextPage;
        }
    }

    public void advanceRecruitMessagePage(int inputCode) {
        int nextPage = GameSimulation.message.messageScrollPageIndex + 1;
        if (nextPage > recruitMessageLastPageIndex()) {
            GameSimulation.message.messageScrollPageIndex = 0;
            if (inputCode == GameInputState.INPUT_BACK) {
                GameSimulation.input.actionCode = GameInputState.INPUT_CANCEL;
            }
        } else {
            GameSimulation.message.messageScrollPageIndex = nextPage;
        }
    }

    public void dismissRecruitScreen() {
        if (visitorCountdown <= 0) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
        }
        resetRecruitScreenState();
    }

    public int fillDebugHireCandidates(int recruitAttemptCount) {
        GameSimulation.trainingStaffRoster.listCount = 0;
        if (recruitAttemptCount < 1) {
            return 0;
        }
        int[] pickedFlagByRosterId = new int[GameSimulation.office.staffRosterSize];
        for (int attemptIndex = 0; attemptIndex < recruitAttemptCount; attemptIndex++) {
            int eligibleWriteIndex = 0;
            int[] eligibleRosterIds = new int[GameSimulation.office.staffRosterSize];
            for (int scanIndex = 0; scanIndex < GameSimulation.office.staffRosterSize; scanIndex++) {
                StaffMember member = GameSimulation.office.staffMembers[scanIndex];
                if (pickedFlagByRosterId[scanIndex] == 0
                        && member.employmentStatus == 1
                        && member.hireRoleCategory == 0
                        && member.hireFeeMan <= GameSimulation.maxAffordableHireFeeMan()) {
                    eligibleRosterIds[eligibleWriteIndex++] = scanIndex;
                }
            }
            if (eligibleWriteIndex == 0) {
                break;
            }
            int pickedRosterId = eligibleRosterIds[GameSimulation.randomInt(eligibleWriteIndex)];
            GameSimulation.trainingStaffRoster.rosterIds[GameSimulation.trainingStaffRoster.listCount++] = pickedRosterId;
            pickedFlagByRosterId[pickedRosterId] = 1;
        }
        return GameSimulation.trainingStaffRoster.listCount;
    }

    void dispatchDeferredRecruit(GameSimulation sim) {
        int deferredEventDialogKind;
        String jobFairResultMessageText;
        int[] jobFairEligibleRosterIds = new int[GameSimulation.office.staffRosterSize];
        int[] jobFairPickedFlagByRosterId = new int[GameSimulation.office.staffRosterSize];
        int jobFairRecruitAttemptCount = 0;
        int jobFairTargetAgeYears = 0;
        if (activeRecruitmentIndex == 0) {
            jobFairRecruitAttemptCount = GameSimulation.randomInt(2) + 2;
            jobFairTargetAgeYears = 0;
        } else if (activeRecruitmentIndex == 1) {
            jobFairRecruitAttemptCount = GameSimulation.randomInt(2) + 4;
            jobFairTargetAgeYears = 0;
        } else if (activeRecruitmentIndex == 2) {
            jobFairRecruitAttemptCount = GameSimulation.randomInt(2) + 4;
            jobFairTargetAgeYears = 1;
        } else if (activeRecruitmentIndex == 3) {
            jobFairRecruitAttemptCount = GameSimulation.randomInt(2) + 5;
            jobFairTargetAgeYears = GameSimulation.randomInt(2) + 2;
        } else if (activeRecruitmentIndex == 4) {
            jobFairRecruitAttemptCount = GameSimulation.randomInt(3) + 6;
            jobFairTargetAgeYears = GameSimulation.randomInt(2) + 3;
        } else if (activeRecruitmentIndex == 5) {
            jobFairRecruitAttemptCount = GameSimulation.randomInt(3) + 7;
            jobFairTargetAgeYears = GameSimulation.randomInt(2) + 4;
        }
        GameSimulation.trainingStaffRoster.listCount = 0;
        for (int jobFairAttemptIndex = 0; jobFairAttemptIndex < jobFairRecruitAttemptCount; jobFairAttemptIndex++) {
            int jobFairEligibleWriteIndex = 0;
            for (int jobFairStaffScanIndex = 0; jobFairStaffScanIndex < GameSimulation.office.staffRosterSize; jobFairStaffScanIndex++) {
                StaffMember jobFairStaffMember = GameSimulation.office.staffMembers[jobFairStaffScanIndex];
                if (jobFairPickedFlagByRosterId[jobFairStaffScanIndex] == 0
                        && jobFairStaffMember.employmentStatus == 1
                        && jobFairStaffMember.hireRoleCategory == 0
                        && jobFairStaffMember.hireFeeMan <= GameSimulation.maxAffordableHireFeeMan()) {
                    boolean jobFairAgeMatchesTier = false;
                    if (jobFairStaffMember.ageYears <= 5 && (((jobFairStaffMember.ageYears <= jobFairTargetAgeYears
                            && jobFairStaffMember.ageYears >= jobFairTargetAgeYears - 1)
                            || (jobFairStaffMember.ageYears == jobFairTargetAgeYears + 1
                            && GameSimulation.randomInt(10) == 0))
                            && ((GameSimulation.sprites.officeSizeTier == 0 && jobFairStaffMember.ageYears <= 1)
                            || ((GameSimulation.sprites.officeSizeTier == 1 && jobFairStaffMember.ageYears <= 3)
                            || (GameSimulation.sprites.officeSizeTier == 2 && jobFairStaffMember.ageYears <= 5))))) {
                        jobFairAgeMatchesTier = true;
                    }
                    if (jobFairAgeMatchesTier) {
                        jobFairEligibleRosterIds[jobFairEligibleWriteIndex] = jobFairStaffScanIndex;
                        jobFairEligibleWriteIndex++;
                    }
                }
            }
            if (jobFairEligibleWriteIndex > 0) {
                int pickedJobFairRosterId = jobFairEligibleRosterIds[GameSimulation.randomInt(jobFairEligibleWriteIndex)];
                int trainingStaffSlotIndex = GameSimulation.trainingStaffRoster.listCount;
                GameSimulation.trainingStaffRoster.rosterIds[trainingStaffSlotIndex] = pickedJobFairRosterId;
                GameSimulation.trainingStaffRoster.listCount++;
                jobFairPickedFlagByRosterId[pickedJobFairRosterId] = 1;
            }
        }
        for (int hofBonusIndex = 0; hofBonusIndex < SpecialStaffSlot.HOF_JOB_FAIR_BONUSES.length; hofBonusIndex++) {
            SpecialStaffSlot hofBonusSlot = SpecialStaffSlot.HOF_JOB_FAIR_BONUSES[hofBonusIndex];
            if (GameSimulation.perks.perkCounterFlags[hofBonusSlot.hofSalesPerk.index] == PerkCounterSlot.UnlockState.ACTIVATED.value
                    && activeRecruitmentIndex >= hofBonusSlot.minJobFairRecruitmentIndex) {
                StaffMember hofBonusStaff = GameSimulation.office.specialStaffMember(hofBonusSlot);
                if (hofBonusStaff.employmentStatus == 1 && hofBonusStaff.hireFeeMan <= GameSimulation.maxAffordableHireFeeMan()) {
                    GameSimulation.trainingStaffRoster.rosterIds[GameSimulation.trainingStaffRoster.listCount++] =
                            GameSimulation.office.specialStaffRosterId(hofBonusSlot);
                }
            }
        }
        if (GameSimulation.trainingStaffRoster.listCount > 0) {
            GameSimulation.expo.openHireStaffListSubmenu();
            deferredEventDialogKind = 19;
        } else {
            deferredEventDialogKind = 0;
        }
        String jobFairRecruitIntroText = IkarStringUtil.formatIndexedPlaceholders(
                GameSimulation.zzData.strings[1441], entries[activeRecruitmentIndex].name);
        if (GameSimulation.trainingStaffRoster.listCount == 0) {
            jobFairResultMessageText = jobFairRecruitIntroText + GameSimulation.zzData.strings[1442];
        } else {
            jobFairResultMessageText = jobFairRecruitIntroText + IkarStringUtil.formatIndexedPlaceholders(
                    GameSimulation.zzData.strings[1443], String.valueOf(GameSimulation.trainingStaffRoster.listCount));
            if (GameSimulation.tutorialMilestones.jobFairRecruitHint == 0) {
                GameSimulation.tutorialMilestones.jobFairRecruitHint = 1;
                jobFairResultMessageText = jobFairResultMessageText + GameSimulation.zzData.strings[1444];
            }
        }
        sim.showMessageDialog(jobFairResultMessageText, deferredEventDialogKind);
    }

    public void readFromSave(DataInputStream in) throws IOException {
        entryCount = in.readInt();
        activeRecruitmentIndex = in.readInt();
        visitorCountdown = in.readInt();
    }

    public void writeToSave(DataOutputStream out) throws IOException {
        out.writeInt(entryCount);
        out.writeInt(activeRecruitmentIndex);
        out.writeInt(visitorCountdown);
    }
}
