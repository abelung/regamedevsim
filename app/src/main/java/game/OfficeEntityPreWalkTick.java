package game;

/** Pre-walk entity state: exhaustion, route correction, social-visit setup. */
final class OfficeEntityPreWalkTick {

    private OfficeEntityPreWalkTick() {
    }

    static void tick(int officeEntityIndex, OfficeEntity entity, OfficeSpriteSlot visitTargetBodySprite) {
        if (entity.exhaustedFlag == 1 && entity.actionAnimFrame == 0) {
            entity.exhaustedFlag = 0;
            entity.atDeskFlag = 0;
            entity.walkTargetDesk = OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN;
            GameSimulation.office.setEntityBehavior(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_SPAWN);
            entity.walkStepCount = 0;
            entity.idleAnimTick = 0;
        }
        if (entity.roleType == 2
                && entity.deskSlot == OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR
                && entity.walkTargetDesk == OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR
                && GameSimulation.office.entityBehaviorIs(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.IDLE)
                && GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE)
                && !GameSimulation.office.entityBehaviorIs(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.BOOTH_TRAINING)
                && !GameSimulation.office.entityBehaviorIs(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.BOOTH_MID_FLOOR)
                && !GameSimulation.office.entityBehaviorIs(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.BOOTH_PRESENT)) {
            ItemShopState.dispatchLeaveToBooth(officeEntityIndex);
        }
        if (entity.roleType == 2
                && GameSimulation.office.entityBehaviorIs(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_ASSIGNED)
                && entity.walkTargetDesk == OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR
                && !GameSimulation.office.entityBehaviorIs(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.BOOTH_TRAINING)
                && GameSimulation.itemShop.visitPendingFlag != 1) {
            ItemShopState.dispatchLeaveToBooth(officeEntityIndex);
        }
        int deskRosterId = GameSimulation.office.officeDeskAssignments[entity.deskSlotIndex].staffRosterId;
        StaffMember deskStaff = GameSimulation.office.staffMembers[deskRosterId];
        int assignedDeskSlot = deskStaff.assignedDeskSlot;
        if (entity.roleType == 0
                && ((GameSimulation.office.entityBehaviorIs(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_ASSIGNED)
                || (entity.atDeskFlag == 1
                && entity.deskSlot >= OfficeSpriteState.OFFICE_WALK_NODE_DESK_0
                && entity.deskSlot <= OfficeSpriteState.OFFICE_WALK_NODE_DESK_8
                && entity.actionAnimFrame == 0))
                && entity.walkTargetDesk != assignedDeskSlot)) {
            entity.walkTargetDesk = assignedDeskSlot;
            GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE);
            GameSimulation.office.setEntityBehavior(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_ASSIGNED);
            entity.walkStepCount = 0;
            entity.idleAnimTick = 0;
            entity.atDeskFlag = 0;
        }
        if (GameSimulation.office.entityBehaviorIsSocialVisit(officeEntityIndex)) {
            StaffMember visitTargetStaff = GameSimulation.office.staffMembers[entity.socialVisitTargetRosterId];
            if (visitTargetBodySprite.staffIndex != visitTargetStaff.officeEntityIndex) {
                entity.walkStepCount = 0;
                entity.atDeskFlag = 0;
                entity.actionTimer = 0;
                if (GameSimulation.office.entityBehaviorIs(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.SOCIAL_VISIT)) {
                    entity.walkTargetDesk = assignedDeskSlot;
                    GameSimulation.office.setEntityBehavior(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_ASSIGNED);
                } else {
                    entity.walkTargetDesk = OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN;
                    GameSimulation.office.setEntityBehavior(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_SPAWN);
                }
                GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE);
                entity.idleAnimTick = 0;
                if (GameSimulation.manhattanDistance(
                        entity.walkPosX, entity.walkPosY, entity.walkTargetX, entity.walkTargetY) <= 40) {
                    GameSimulation.onStaffArrivedAtTarget(officeEntityIndex);
                }
            }
        }
        if (GameSimulation.office.entityBehaviorIsSocialVisit(officeEntityIndex)
                && entity.atDeskFlag == 1
                && GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE)) {
            entity.atDeskFlag = 0;
        }
        if (GameSimulation.office.entityBehaviorIs(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.SOCIAL_VISIT)
                && entity.deskSlot == entity.walkTargetDesk
                && entity.walkTargetDesk >= OfficeSpriteState.OFFICE_WALK_NODE_DESK_0
                && entity.walkTargetDesk <= OfficeSpriteState.OFFICE_WALK_NODE_DESK_8
                && GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE)
                && GameSimulation.manhattanDistance(
                entity.walkPosX, entity.walkPosY, entity.walkTargetX, entity.walkTargetY) <= 40) {
            GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.SOCIAL_VISIT_OUT);
            entity.idleAnimTick = 0;
            GameSimulation.startOfficeEntityAction(officeEntityIndex, 4, 25, 0, 1);
        } else if (GameSimulation.office.entityBehaviorIs(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.SOCIAL_VISIT_INCOMING)
                && entity.deskSlot == entity.walkTargetDesk
                && entity.walkTargetDesk >= OfficeSpriteState.OFFICE_WALK_NODE_DESK_0
                && entity.walkTargetDesk <= OfficeSpriteState.OFFICE_WALK_NODE_DESK_8
                && GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE)
                && GameSimulation.manhattanDistance(
                entity.walkPosX, entity.walkPosY, entity.walkTargetX, entity.walkTargetY) <= 40) {
            GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.SOCIAL_VISIT_APPROACH);
            entity.idleAnimTick = 0;
            GameSimulation.startOfficeEntityAction(officeEntityIndex, 24, 25, 0, 1);
        }
    }
}
