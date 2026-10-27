package game;

/** Post-entity-loop desk walking sprite face visibility and social-visit host counters. */
final class OfficeDeskSpriteSync {

    private OfficeDeskSpriteSync() {
    }

    static void syncWalkingFaceVisibility() {
        DeskSlot[] deskSlots = GameSimulation.office.deskSlots;
        OfficeSpriteSlot[] sprites = GameSimulation.sprites.officeSpriteLayer.sprites;
        OfficeEntity[] officeEntities = GameSimulation.office.officeEntities;
        sprites[deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_3].walkingFaceSpriteSlot].faceVisible = 0;
        sprites[deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_4].walkingFaceSpriteSlot].faceVisible = 0;
        sprites[deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_7].walkingFaceSpriteSlot].faceVisible = 0;
        sprites[deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_8].walkingFaceSpriteSlot].faceVisible = 0;
        for (int deskSlotIndex = 0; deskSlotIndex < GameSimulation.office.staffSlotCount; deskSlotIndex++) {
            DeskSlot deskSlot = deskSlots[deskSlotIndex];
            OfficeSpriteSlot deskBodySprite = sprites[deskSlot.walkingBodySpriteSlot];
            if (deskBodySprite.staffIndex >= 0) {
                int spriteEntityIndex = deskBodySprite.staffIndex;
                OfficeEntity spriteEntity = officeEntities[spriteEntityIndex];
                boolean seatedAtDeskFlag = spriteEntity.active == 1
                        && spriteEntity.atDeskFlag == 1
                        && spriteEntity.deskSlot >= OfficeSpriteState.OFFICE_WALK_NODE_DESK_0
                        && spriteEntity.deskSlot <= OfficeSpriteState.OFFICE_WALK_NODE_DESK_8;
                int entityDeskSlot = spriteEntity.deskSlot;
                if (entityDeskSlot == OfficeSpriteState.OFFICE_WALK_NODE_DESK_3
                        || entityDeskSlot == OfficeSpriteState.OFFICE_WALK_NODE_DESK_4
                        || entityDeskSlot == OfficeSpriteState.OFFICE_WALK_NODE_DESK_7
                        || entityDeskSlot == OfficeSpriteState.OFFICE_WALK_NODE_DESK_8) {
                    sprites[deskSlots[entityDeskSlot].walkingFaceSpriteSlot].faceVisible = 1;
                }
                if (!seatedAtDeskFlag) {
                    deskBodySprite.staffIndex = -1;
                }
            }
        }
    }

    static void syncSocialVisitIncomingCounts() {
        OfficeEntity[] officeEntities = GameSimulation.office.officeEntities;
        StaffMember[] staffMembers = GameSimulation.office.staffMembers;
        for (int resetIndex = 0; resetIndex < officeEntities.length; resetIndex++) {
            officeEntities[resetIndex].socialVisitIncomingCount = 0;
        }
        for (int deskSlotIndex = 0; deskSlotIndex < GameSimulation.office.staffSlotCount; deskSlotIndex++) {
            int rosterId = GameSimulation.office.officeDeskAssignments[deskSlotIndex].staffRosterId;
            if (rosterId < 0) {
                continue;
            }
            StaffMember visitorStaff = staffMembers[rosterId];
            int visitorEntityIndex = visitorStaff.officeEntityIndex;
            OfficeEntity visitor = officeEntities[visitorEntityIndex];
            if (!OfficeRuntimeState.OfficeEntityBehaviorState.SOCIAL_VISIT.matches(visitor.behaviorState)) {
                continue;
            }
            StaffMember hostStaff = staffMembers[visitor.socialVisitTargetRosterId];
            OfficeEntity hostEntity = officeEntities[hostStaff.officeEntityIndex];
            hostEntity.socialVisitIncomingCount = hostEntity.socialVisitIncomingCount + 1;
        }
    }
}
