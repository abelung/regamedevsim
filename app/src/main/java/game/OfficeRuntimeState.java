package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Office staff roster, desk assignments, and entity walk / idle simulation state. */
public final class OfficeRuntimeState {

    public int pendingDeskAssignSlot;

    public int staffRosterSize;

    public int selectedStaffRosterId;

    public int staffSlotCount;

    int officeEntityHighWater;

    int currentOfficeEntityIndex;

    public final DeskSlot[] deskSlots = new DeskSlot[50];

    public final OfficeDeskAssignment[] officeDeskAssignments = new OfficeDeskAssignment[12];

    public final OfficeEntity[] officeEntities = new OfficeEntity[20];

    public final StaffMember[] staffMembers = new StaffMember[96];

    int[] specialStaffRosterIdBySlot = new int[96];

    {
        for (int deskSlotIndex = 0; deskSlotIndex < deskSlots.length; deskSlotIndex++) {
            deskSlots[deskSlotIndex] = new DeskSlot();
        }
        for (int officeDeskAssignmentIndex = 0; officeDeskAssignmentIndex < officeDeskAssignments.length; officeDeskAssignmentIndex++) {
            officeDeskAssignments[officeDeskAssignmentIndex] = new OfficeDeskAssignment();
        }
        for (int officeEntityIndex = 0; officeEntityIndex < officeEntities.length; officeEntityIndex++) {
            officeEntities[officeEntityIndex] = new OfficeEntity();
        }
        for (int staffMemberIndex = 0; staffMemberIndex < staffMembers.length; staffMemberIndex++) {
            staffMembers[staffMemberIndex] = new StaffMember();
        }
    }

    public enum StaffDeskArrivalPhase {
        NONE(0),
        ACTION_STARTED(1),
        SIT_ANIM(2);

        public final int id;

        StaffDeskArrivalPhase(int id) {
            this.id = id;
        }

        public boolean matches(int phase) {
            return this.id == phase;
        }
    }

    public enum StaffIdleAnimKind {
        NONE(0),
        DESK_FIDGET_A(1),
        DESK_FIDGET_B(2),
        SOCIAL_VISIT_OUT(3),
        SOCIAL_VISIT_HOST(4),
        DESK_SIT_DOWN(5),
        BOOTH_PRESENT_A(6),
        BOOTH_PRESENT_B(7),
        VISIT_RETURN(8),
        SOCIAL_VISIT_APPROACH(9),
        BOOTH_PRESENT_C(10);

        public final int id;

        StaffIdleAnimKind(int id) {
            this.id = id;
        }

        public boolean matches(int kind) {
            return this.id == kind;
        }
    }

    public enum StaffActionAnimKind {
        SMALL(0),
        MEDIUM(1),
        MEGA(2);

        public final int id;

        StaffActionAnimKind(int id) {
            this.id = id;
        }

        public boolean matches(int kind) {
            return this.id == kind;
        }

        public static boolean isSmallOrMedium(int kind) {
            return kind <= MEDIUM.id;
        }
    }

    public enum OfficeEntityBehaviorState {
        IDLE(0),
        WALK_TO_ASSIGNED(1),
        WALK_TO_SPAWN(2),
        SOCIAL_VISIT(3),
        BOOTH_MID_FLOOR(5),
        BOOTH_PRESENT(6),
        SOCIAL_VISIT_INCOMING(7),
        BOOTH_TRAINING(8);

        public final int id;

        OfficeEntityBehaviorState(int id) {
            this.id = id;
        }

        public boolean matches(int state) {
            return this.id == state;
        }

        public static boolean isWalkRoute(int state) {
            return WALK_TO_ASSIGNED.matches(state) || WALK_TO_SPAWN.matches(state);
        }

        public static boolean isSocialVisit(int state) {
            return SOCIAL_VISIT.matches(state) || SOCIAL_VISIT_INCOMING.matches(state);
        }
    }

    public boolean hasDirectorOnStaffRoster() {
        for (int deskSlotIndex = 1; deskSlotIndex < staffSlotCount; deskSlotIndex++) {
            int rosterId = officeDeskAssignments[deskSlotIndex].staffRosterId;
            if (rosterId >= 0 && staffMembers[rosterId].jobId == 6) {
                return true;
            }
        }
        return false;
    }

    public boolean entityBehaviorIs(int entityIndex, OfficeEntityBehaviorState state) {
        return state.matches(officeEntities[entityIndex].behaviorState);
    }

    public void setEntityBehavior(int entityIndex, OfficeEntityBehaviorState state) {
        officeEntities[entityIndex].behaviorState = state.id;
    }

    public void setEntityBehaviorForRosterDeskSlot(int deskSlotIndex, OfficeEntityBehaviorState state) {
        int rosterId = officeDeskAssignments[deskSlotIndex].staffRosterId;
        if (rosterId < 0) {
            return;
        }
        setEntityBehavior(staffMembers[rosterId].officeEntityIndex, state);
    }

    public boolean entityBehaviorIsWalkRoute(int entityIndex) {
        return OfficeEntityBehaviorState.isWalkRoute(officeEntities[entityIndex].behaviorState);
    }

    public boolean entityBehaviorIsSocialVisit(int entityIndex) {
        return OfficeEntityBehaviorState.isSocialVisit(officeEntities[entityIndex].behaviorState);
    }

    public boolean staffIdleIs(int entityIndex, StaffIdleAnimKind kind) {
        return kind.matches(officeEntities[entityIndex].idleAnimKind);
    }

    public void setStaffIdle(int entityIndex, StaffIdleAnimKind kind) {
        officeEntities[entityIndex].idleAnimKind = kind.id;
    }

    public boolean staffActionAnimIs(int entityIndex, StaffActionAnimKind kind) {
        return kind.matches(officeEntities[entityIndex].actionAnimKind);
    }

    public boolean staffActionAnimIsSmallOrMedium(int entityIndex) {
        return StaffActionAnimKind.isSmallOrMedium(officeEntities[entityIndex].actionAnimKind);
    }

    public void setStaffActionAnim(int entityIndex, StaffActionAnimKind kind) {
        officeEntities[entityIndex].actionAnimKind = kind.id;
    }

    public boolean deskArrivalIs(int entityIndex, StaffDeskArrivalPhase phase) {
        return phase.matches(officeEntities[entityIndex].deskArrivalPhase);
    }

    public void setDeskArrival(int entityIndex, StaffDeskArrivalPhase phase) {
        officeEntities[entityIndex].deskArrivalPhase = phase.id;
    }

    int specialStaffRosterId(SpecialStaffSlot slot) {
        return specialStaffRosterIdBySlot[slot.index];
    }

    StaffMember specialStaffMember(SpecialStaffSlot slot) {
        return staffMembers[specialStaffRosterId(slot)];
    }

    public void readStaffRosterSizeFromSave(DataInputStream in) throws IOException {
        staffRosterSize = in.readInt();
    }

    public void writeStaffRosterSizeToSave(DataOutputStream out) throws IOException {
        out.writeInt(staffRosterSize);
    }

    public void readStaffMembersFromSave(DataInputStream in) throws IOException {
        for (int rosterIndex = 0; rosterIndex < staffRosterSize; rosterIndex++) {
            StaffMember staffMember = staffMembers[rosterIndex];
            if (staffMember.isSaveableRosterEntry()) {
                staffMember.readFromSave(in);
            }
        }
    }

    public void writeStaffMembersToSave(DataOutputStream out) throws IOException {
        for (int rosterIndex = 0; rosterIndex < staffRosterSize; rosterIndex++) {
            StaffMember staffMember = staffMembers[rosterIndex];
            if (staffMember.isSaveableRosterEntry()) {
                staffMember.writeToSave(out);
            }
        }
    }

    public void readDeskSlotsFromSave(DataInputStream in) throws IOException {
        for (int deskSlotIndex = 0; deskSlotIndex < deskSlots.length; deskSlotIndex++) {
            deskSlots[deskSlotIndex].readFromSave(in);
        }
    }

    public void writeDeskSlotsToSave(DataOutputStream out) throws IOException {
        for (int deskSlotIndex = 0; deskSlotIndex < deskSlots.length; deskSlotIndex++) {
            deskSlots[deskSlotIndex].writeToSave(out);
        }
    }

    public void readDeskAssignmentsFromSave(DataInputStream in) throws IOException {
        for (int deskAssignmentIndex = 0; deskAssignmentIndex < officeDeskAssignments.length; deskAssignmentIndex++) {
            officeDeskAssignments[deskAssignmentIndex].readFromSave(in);
        }
    }

    public void writeDeskAssignmentsToSave(DataOutputStream out) throws IOException {
        for (int deskAssignmentIndex = 0; deskAssignmentIndex < officeDeskAssignments.length; deskAssignmentIndex++) {
            officeDeskAssignments[deskAssignmentIndex].writeToSave(out);
        }
    }

    public void readOfficeEntitiesFromSave(DataInputStream in) throws IOException {
        for (int officeEntityIndex = 0; officeEntityIndex < officeEntities.length; officeEntityIndex++) {
            officeEntities[officeEntityIndex].readFromSave(in);
        }
    }

    public void writeOfficeEntitiesToSave(DataOutputStream out) throws IOException {
        for (int officeEntityIndex = 0; officeEntityIndex < officeEntities.length; officeEntityIndex++) {
            officeEntities[officeEntityIndex].writeToSave(out);
        }
    }
}
