package game;

/** Walk-graph virtual coords, screen projection, and desk-node sprite lookup. */
final class OfficeWalkCoordHelper {

    private OfficeWalkCoordHelper() {
    }

    static int walkVirtualToScreenX(int virtualX, int virtualY) {
        return ((((virtualX * 60) / 12) / 100) - (((virtualY * 60) / 12) / 100)) - 8;
    }

    static int walkVirtualToScreenY(int virtualX, int virtualY) {
        return ((((virtualX * 30) / 12) / 100) + (((virtualY * 30) / 12) / 100)) - 30;
    }

    static void assignStaffTargetCoords(int pathNodeId, int entityIndex, int syncCurrentPosFlag) {
        OfficeWalkNode walkNode = GameSimulation.sprites.officeSpriteLayer.walkNodes[pathNodeId];
        OfficeEntity entity = GameSimulation.office.officeEntities[entityIndex];
        int targetX = walkNode.virtualX;
        int targetY = walkNode.virtualY;
        if (GameSimulation.office.entityBehaviorIsSocialVisit(entityIndex)
                && pathNodeId == entity.walkTargetDesk
                && pathNodeId >= OfficeSpriteState.OFFICE_WALK_NODE_DESK_0
                && pathNodeId <= OfficeSpriteState.OFFICE_WALK_NODE_DESK_8) {
            int[] standCoords = resolveSocialVisitStandCoords(entity);
            targetX = standCoords[0];
            targetY = standCoords[1];
        }
        if (syncCurrentPosFlag == 0) {
            entity.walkPosX = targetX;
            entity.walkPosY = targetY;
            OfficeWalkPathDebug.recordTeleport(entityIndex, entity, "assignTarget node=" + pathNodeId);
        }
        entity.walkTargetX = targetX;
        entity.walkTargetY = targetY;
    }

    static void refreshSocialVisitWalkTargetIfNeeded(int entityIndex) {
        OfficeEntity visitor = GameSimulation.office.officeEntities[entityIndex];
        if (!GameSimulation.office.entityBehaviorIsSocialVisit(entityIndex)) {
            return;
        }
        if (visitor.walkTargetDesk < OfficeSpriteState.OFFICE_WALK_NODE_DESK_0
                || visitor.walkTargetDesk > OfficeSpriteState.OFFICE_WALK_NODE_DESK_8) {
            return;
        }
        OfficeEntity hostEntity = resolveSocialVisitHostEntity(visitor);
        if (hostEntity == null) {
            return;
        }
        int hostX = hostEntity.walkPosX;
        int hostY = hostEntity.walkPosY;
        int guestHostDist = GameSimulation.manhattanDistance(
                visitor.walkPosX, visitor.walkPosY, hostX, hostY);
        if (visitor.deskSlot != visitor.walkTargetDesk && guestHostDist > 400) {
            return;
        }
        int[] standCoords = computeStandBesideHost(hostX, hostY, visitor);
        visitor.walkTargetX = standCoords[0];
        visitor.walkTargetY = standCoords[1];
    }

    private static int[] resolveSocialVisitStandCoords(OfficeEntity entity) {
        OfficeEntity hostEntity = resolveSocialVisitHostEntity(entity);
        if (hostEntity == null) {
            OfficeWalkNode hostDeskNode = GameSimulation.sprites.officeSpriteLayer.walkNodes[entity.walkTargetDesk];
            return computeStandBesideHost(hostDeskNode.virtualX, hostDeskNode.virtualY, entity);
        }
        return computeStandBesideHost(hostEntity.walkPosX, hostEntity.walkPosY, entity);
    }

    private static OfficeEntity resolveSocialVisitHostEntity(OfficeEntity visitor) {
        int hostRosterId = visitor.socialVisitTargetRosterId;
        if (hostRosterId < 0 || hostRosterId >= GameSimulation.office.staffMembers.length) {
            return null;
        }
        StaffMember hostStaff = GameSimulation.office.staffMembers[hostRosterId];
        int hostEntityIndex = hostStaff.officeEntityIndex;
        if (hostEntityIndex < 0 || hostEntityIndex >= GameSimulation.office.officeEntityHighWater) {
            return null;
        }
        OfficeEntity hostEntity = GameSimulation.office.officeEntities[hostEntityIndex];
        if (hostEntity.active <= 0) {
            return null;
        }
        return hostEntity;
    }

    private static int[] computeStandBesideHost(int hostX, int hostY, OfficeEntity visitor) {
        int distToHost = GameSimulation.manhattanDistance(
                visitor.walkPosX, visitor.walkPosY, hostX, hostY);
        if (distToHost > 40 && distToHost <= 300) {
            return new int[] { visitor.walkPosX, visitor.walkPosY };
        }
        int fromX = visitor.walkPosX;
        int fromY = visitor.walkPosY;
        if (distToHost <= 40) {
            StaffMember visitorStaff = GameSimulation.office.staffMembers[visitor.rosterId];
            int originDesk = visitorStaff.assignedDeskSlot;
            if (originDesk >= OfficeSpriteState.OFFICE_WALK_NODE_DESK_0
                    && originDesk <= OfficeSpriteState.OFFICE_WALK_NODE_DESK_8
                    && originDesk != visitor.walkTargetDesk) {
                OfficeWalkNode originNode = GameSimulation.sprites.officeSpriteLayer.walkNodes[originDesk];
                fromX = originNode.virtualX;
                fromY = originNode.virtualY;
            }
        }
        int dx = fromX - hostX;
        int dy = fromY - hostY;
        if (dx == 0 && dy == 0) {
            dx = 60;
            dy = 30;
        }
        int manhattan = Math.abs(dx) + Math.abs(dy);
        int standOffset = 60;
        int standX = hostX + (dx * standOffset) / manhattan;
        int standY = hostY + (dy * standOffset) / manhattan;
        while (GameSimulation.manhattanDistance(standX, standY, hostX, hostY) <= 40 && standOffset < 240) {
            standOffset += 20;
            standX = hostX + (dx * standOffset) / manhattan;
            standY = hostY + (dy * standOffset) / manhattan;
        }
        return new int[] { standX, standY };
    }

    static void syncWalkingPortraitSpritePositions() {
        OfficeWalkPathDebug.beginDrawFrame();
        for (int entityIndex = 0; entityIndex < GameSimulation.office.officeEntityHighWater; entityIndex++) {
            OfficeEntity entity = GameSimulation.office.officeEntities[entityIndex];
            if (entity.active <= 0 || entity.atDeskFlag != 0) {
                continue;
            }
            int bodySlot = entity.bodySpriteSlot;
            OfficeSpriteSlot bodySprite = GameSimulation.sprites.officeSpriteLayer.sprites[bodySlot];
            if (bodySlot < 0 || bodySprite.inUse != 1) {
                continue;
            }
            bodySprite.screenX = walkVirtualToScreenX(entity.walkPosX, entity.walkPosY);
            bodySprite.screenY = walkVirtualToScreenY(entity.walkPosX, entity.walkPosY);
            int walkDistRemaining = GameSimulation.manhattanDistance(
                    entity.walkPosX, entity.walkPosY, entity.walkTargetX, entity.walkTargetY);
            if (walkDistRemaining > 40) {
                int walkFacingFrameBase = ((((((360 - entity.facingDeg) + 90) + 45) % 360) / 90) * 4);
                bodySprite.bodyFrameIndex = GameSimulation.sprites.walkStrideFrameLut[(GameSimulation.clock.animTick / 2) % 4]
                        + walkFacingFrameBase;
            }
            OfficeWalkPathDebug.recordDraw(entityIndex, entity, bodySprite.screenX, bodySprite.screenY,
                    bodySprite.bodyFrameIndex);
        }
    }

    static OfficeSpriteSlot resolveVisitTargetBodySprite(OfficeEntity entity) {
        OfficeSpriteSlot sprite = walkingBodySpriteAtWalkNode(entity.walkTargetDesk);
        if (sprite != null) {
            return sprite;
        }
        StaffMember staff = GameSimulation.office.staffMembers[entity.rosterId];
        int assignedDeskSlot = staff.assignedDeskSlot;
        sprite = walkingBodySpriteAtWalkNode(assignedDeskSlot);
        if (sprite != null) {
            return sprite;
        }
        return GameSimulation.sprites.officeSpriteLayer.sprites[entity.bodySpriteSlot];
    }

    static OfficeSpriteSlot resolveDeskNodeBodySprite(OfficeEntity entity) {
        OfficeSpriteSlot sprite = walkingBodySpriteAtWalkNode(entity.deskSlot);
        if (sprite != null) {
            return sprite;
        }
        StaffMember staff = GameSimulation.office.staffMembers[entity.rosterId];
        sprite = walkingBodySpriteAtWalkNode(staff.assignedDeskSlot);
        if (sprite != null) {
            return sprite;
        }
        return GameSimulation.sprites.officeSpriteLayer.sprites[entity.bodySpriteSlot];
    }

    private static OfficeSpriteSlot walkingBodySpriteAtWalkNode(int walkNodeId) {
        if (walkNodeId < 0 || walkNodeId >= GameSimulation.office.deskSlots.length) {
            return null;
        }
        DeskSlot deskSlot = GameSimulation.office.deskSlots[walkNodeId];
        return GameSimulation.sprites.officeSpriteLayer.sprites[deskSlot.walkingBodySpriteSlot];
    }
}
