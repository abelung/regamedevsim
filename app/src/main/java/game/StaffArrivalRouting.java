package game;

import ikar.android.util.RdgsLog;

/** Office walk-graph routing when a staff entity reaches its current node. */
final class StaffArrivalRouting {

    private StaffArrivalRouting() {
    }

    static void onStaffArrivedAtTarget(int entityIndex) {
        OfficeEntity entity = GameSimulation.office.officeEntities[entityIndex];
        int walkTargetNodeId = entity.walkTargetDesk;
        int routeEntryNodeId = entity.deskSlot;
        if (entity.deskSlot == walkTargetNodeId) {
            handleArrivedAtDestinationNode(entityIndex, entity);
        } else if (GameSimulation.sprites.officeSizeTier == 0) {
            StaffArrivalRoutingTier0.applyNextHop(entityIndex, entity, walkTargetNodeId);
        } else if (GameSimulation.sprites.officeSizeTier == 1) {
            StaffArrivalRoutingTier1.applyNextHop(entityIndex, entity, walkTargetNodeId);
        } else if (GameSimulation.sprites.officeSizeTier == 2) {
            StaffArrivalRoutingTier2.applyNextHop(entityIndex, entity, walkTargetNodeId);
        }
        applyRoutingDeadEndFallback(entityIndex, entity, routeEntryNodeId, walkTargetNodeId);
        GameSimulation.assignStaffTargetCoords(resolveSocialVisitCoordNodeId(
                entityIndex, entity, walkTargetNodeId, routeEntryNodeId), entityIndex, 1);
    }

    private static void handleArrivedAtDestinationNode(int entityIndex, OfficeEntity entity) {
        if (GameSimulation.manhattanDistance(
                entity.walkPosX, entity.walkPosY, entity.walkTargetX, entity.walkTargetY) > 40) {
            return;
        }
        if (GameSimulation.office.entityBehaviorIsWalkRoute(entityIndex)) {
            GameSimulation.office.setEntityBehavior(entityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.IDLE);
        }
        if (entity.roleType == 2
                && entity.deskSlot == OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN
                && entity.walkTargetDesk == OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN) {
            entity.atDeskFlag = 0;
            OfficeWalkCoordHelper.assignStaffTargetCoords(
                    OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN, entityIndex, 0);
        }
        if (entity.deskSlot >= OfficeSpriteState.OFFICE_WALK_NODE_DESK_0
                && entity.deskSlot <= OfficeSpriteState.OFFICE_WALK_NODE_DESK_8
                && !GameSimulation.office.entityBehaviorIsSocialVisit(entityIndex)) {
            entity.atDeskFlag = 1;
        }
        if (entity.deskSlot == OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN && entity.roleType == 2) {
            entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN;
            entity.walkTargetDesk = OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN;
        }
    }

    private static void applyRoutingDeadEndFallback(
            int entityIndex,
            OfficeEntity entity,
            int routeEntryNodeId,
            int walkTargetNodeId) {
        if (entity.roleType == 2) {
            if (entity.deskSlot == OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN
                    && walkTargetNodeId == OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN) {
                entity.walkTargetDesk = OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN;
                return;
            }
            if (GameSimulation.office.entityBehaviorIs(entityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_SPAWN)
                    && entity.deskSlot == routeEntryNodeId
                    && routeEntryNodeId != walkTargetNodeId
                    && entity.atDeskFlag == 0) {
                RdgsLog.w("GameSim: booth vendor leave dead-end entity=" + entityIndex
                        + " node=" + routeEntryNodeId + " target=" + walkTargetNodeId
                        + " tier=" + GameSimulation.sprites.officeSizeTier + " -> snap target");
                entity.deskSlot = walkTargetNodeId;
                return;
            }
            if (GameSimulation.office.entityBehaviorIs(entityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_SPAWN)) {
                return;
            }
        }
        if (entity.deskSlot == routeEntryNodeId
                && routeEntryNodeId != walkTargetNodeId
                && entity.atDeskFlag == 0) {
            int fallbackNodeId = (routeEntryNodeId == OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR)
                    ? walkTargetNodeId : OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR;
            RdgsLog.w("GameSim: walk routing dead-end entity=" + entityIndex
                    + " node=" + routeEntryNodeId + " target=" + walkTargetNodeId
                    + " tier=" + GameSimulation.sprites.officeSizeTier + " -> fallback " + fallbackNodeId);
            entity.deskSlot = fallbackNodeId;
        }
    }

    private static int resolveSocialVisitCoordNodeId(
            int entityIndex,
            OfficeEntity entity,
            int walkTargetNodeId,
            int routeEntryNodeId) {
        if (!GameSimulation.office.entityBehaviorIsSocialVisit(entityIndex)
                || walkTargetNodeId < OfficeSpriteState.OFFICE_WALK_NODE_DESK_0
                || walkTargetNodeId > OfficeSpriteState.OFFICE_WALK_NODE_DESK_8
                || entity.deskSlot != walkTargetNodeId
                || routeEntryNodeId == entity.deskSlot
                || routeEntryNodeId < 0) {
            return entity.deskSlot;
        }
        OfficeWalkNode approachNode = GameSimulation.sprites.officeSpriteLayer.walkNodes[routeEntryNodeId];
        OfficeWalkNode deskNode = GameSimulation.sprites.officeSpriteLayer.walkNodes[entity.deskSlot];
        if (approachNode.virtualX == deskNode.virtualX && approachNode.virtualY == deskNode.virtualY) {
            return entity.deskSlot;
        }
        return routeEntryNodeId;
    }
}
