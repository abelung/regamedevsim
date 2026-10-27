package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Office floor entity runtime state (20 slots). Linked to roster via rosterId. */
public final class OfficeEntity {

    public int active;
    public int facingDeg;
    public int bodySpriteSlot;
    public int deskSlotIndex;
    public int rosterId;
    public int roleType;
    public int boothStaffSlotIndex;
    public int actionTimer;
    public int actionKind;
    public int idleAnimKind;
    public int idleAnimTick;
    public int atDeskFlag;
    public int walkStepCount;
    public int arrivalDeskIndex;
    public int socialBoostPendingFlag;
    public int actionCooldownTick;
    public int deskSlot;
    public int walkTargetDesk;
    public int staminaCurrent;
    public int exhaustedFlag;
    public int behaviorState;
    public int socialVisitTargetRosterId;
    public int socialVisitIncomingCount;
    public int actionAnimFrame;
    public int actionAnimKind;
    public int workingStatIndex;
    public int statBubbleValue;
    public int workAnimTimer;
    public int walkPosX;
    public int walkPosY;
    public int walkTargetX;
    public int walkTargetY;
    public int bodySpriteId;
    public int faceSpriteId;
    public int walkStridePhase;
    public int deskArrivalPhase;
    public final Vec2[] walkHistoryScreen = new Vec2[3];

    public OfficeEntity() {
        for (int trailIndex = 0; trailIndex < walkHistoryScreen.length; trailIndex++) {
            walkHistoryScreen[trailIndex] = new Vec2(0, 0);
        }
    }

    public void readFromSave(DataInputStream in) throws IOException {
        active = in.readInt();
        if (active == 0) {
            return;
        }
        facingDeg = in.readInt();
        bodySpriteSlot = in.readInt();
        deskSlotIndex = in.readInt();
        rosterId = in.readInt();
        roleType = in.readInt();
        boothStaffSlotIndex = in.readInt();
        actionTimer = in.readInt();
        actionKind = in.readInt();
        idleAnimKind = in.readInt();
        idleAnimTick = in.readInt();
        atDeskFlag = in.readInt();
        walkStepCount = in.readInt();
        arrivalDeskIndex = in.readInt();
        socialBoostPendingFlag = in.readInt();
        actionCooldownTick = in.readInt();
        deskSlot = in.readInt();
        walkTargetDesk = in.readInt();
        staminaCurrent = in.readInt();
        exhaustedFlag = in.readInt();
        behaviorState = in.readInt();
        socialVisitIncomingCount = in.readInt();
        socialVisitTargetRosterId = in.readInt();
        actionAnimFrame = in.readInt();
        actionAnimKind = in.readInt();
        workingStatIndex = in.readInt();
        statBubbleValue = in.readInt();
        workAnimTimer = in.readInt();
        walkPosX = in.readInt();
        walkPosY = in.readInt();
        walkTargetX = in.readInt();
        walkTargetY = in.readInt();
        bodySpriteId = in.readInt();
        faceSpriteId = in.readInt();
        walkStridePhase = in.readInt();
        deskArrivalPhase = in.readInt();
        for (int walkHistoryIndex = 0; walkHistoryIndex < walkHistoryScreen.length; walkHistoryIndex++) {
            walkHistoryScreen[walkHistoryIndex] = new Vec2(in.readInt(), in.readInt());
        }
    }

    public void writeToSave(DataOutputStream out) throws IOException {
        out.writeInt(active);
        if (active == 0) {
            return;
        }
        out.writeInt(facingDeg);
        out.writeInt(bodySpriteSlot);
        out.writeInt(deskSlotIndex);
        out.writeInt(rosterId);
        out.writeInt(roleType);
        out.writeInt(boothStaffSlotIndex);
        out.writeInt(actionTimer);
        out.writeInt(actionKind);
        out.writeInt(idleAnimKind);
        out.writeInt(idleAnimTick);
        out.writeInt(atDeskFlag);
        out.writeInt(walkStepCount);
        out.writeInt(arrivalDeskIndex);
        out.writeInt(socialBoostPendingFlag);
        out.writeInt(actionCooldownTick);
        out.writeInt(deskSlot);
        out.writeInt(walkTargetDesk);
        out.writeInt(staminaCurrent);
        out.writeInt(exhaustedFlag);
        out.writeInt(behaviorState);
        out.writeInt(socialVisitIncomingCount);
        out.writeInt(socialVisitTargetRosterId);
        out.writeInt(actionAnimFrame);
        out.writeInt(actionAnimKind);
        out.writeInt(workingStatIndex);
        out.writeInt(statBubbleValue);
        out.writeInt(workAnimTimer);
        out.writeInt(walkPosX);
        out.writeInt(walkPosY);
        out.writeInt(walkTargetX);
        out.writeInt(walkTargetY);
        out.writeInt(bodySpriteId);
        out.writeInt(faceSpriteId);
        out.writeInt(walkStridePhase);
        out.writeInt(deskArrivalPhase);
        for (int walkHistoryIndex = 0; walkHistoryIndex < walkHistoryScreen.length; walkHistoryIndex++) {
            out.writeInt(walkHistoryScreen[walkHistoryIndex].x);
            out.writeInt(walkHistoryScreen[walkHistoryIndex].y);
        }
    }
}
