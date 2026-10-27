package game;


/** Per-tick office staff walk step, stride animation, trail, and portrait placement. */
final class OfficeEntityWalkMotionTick {

    private OfficeEntityWalkMotionTick() {
    }

    static void tickWalkingStaff(
            int officeEntityIndex,
            OfficeEntity entity,
            OfficeSpriteSlot bodySprite,
            OfficeSpriteSlot visitTargetBodySprite) {
        if (entity.atDeskFlag != 0) {
            if (entity.roleType == 2
                    && GameSimulation.office.entityBehaviorIsWalkRoute(officeEntityIndex)
                    && (entity.deskSlot < OfficeSpriteState.OFFICE_WALK_NODE_DESK_0
                    || entity.deskSlot > OfficeSpriteState.OFFICE_WALK_NODE_DESK_8)) {
                entity.atDeskFlag = 0;
            } else {
                updateWalkTrailAndPortrait(officeEntityIndex, entity, bodySprite);
                return;
            }
        }
        OfficeWalkCoordHelper.refreshSocialVisitWalkTargetIfNeeded(officeEntityIndex);
        if (GameSimulation.office.deskArrivalIs(officeEntityIndex, OfficeRuntimeState.StaffDeskArrivalPhase.SIT_ANIM)) {
            if (entity.arrivalDeskIndex >= OfficeSpriteState.OFFICE_WALK_NODE_DESK_0
                    && GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE)) {
                GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.DESK_SIT_DOWN);
            }
            GameSimulation.office.setDeskArrival(officeEntityIndex, OfficeRuntimeState.StaffDeskArrivalPhase.ACTION_STARTED);
        }
        boolean shouldWalkStep = false;
        boolean entityMovedThisTick = false;
        int walkDistRemaining = GameSimulation.manhattanDistance(
                entity.walkPosX, entity.walkPosY, entity.walkTargetX, entity.walkTargetY);
        if (walkDistRemaining <= 40) {
            entity.walkPosX = entity.walkTargetX;
            entity.walkPosY = entity.walkTargetY;
        } else {
            if (walkDistRemaining > 500) {
                shouldWalkStep = true;
            } else if (entity.deskSlot != entity.walkTargetDesk) {
                shouldWalkStep = true;
            } else if (entity.walkTargetDesk < OfficeSpriteState.OFFICE_WALK_NODE_DESK_0
                    || entity.walkTargetDesk > OfficeSpriteState.OFFICE_WALK_NODE_DESK_8) {
                shouldWalkStep = true;
            } else if (entity.deskSlot == entity.walkTargetDesk) {
                if (!GameSimulation.office.entityBehaviorIsSocialVisit(officeEntityIndex)) {
                    shouldWalkStep = true;
                } else if (walkDistRemaining > 40) {
                    shouldWalkStep = true;
                }
            } else if (visitTargetBodySprite.staffIndex >= 0 || isSocialVisitHostAtDesk(officeEntityIndex, entity)) {
                if (entity.atDeskFlag == 0) {
                    shouldWalkStep = true;
                }
            } else {
                shouldWalkStep = true;
            }
            if (shouldWalkStep) {
                int walkAngleDeg = GameSimulation.calcWalkAngleDeg(
                        entity.walkPosX, entity.walkPosY, entity.walkTargetX, entity.walkTargetY);
                entity.walkStepCount = entity.walkStepCount + 1;
                if (entity.walkStepCount == 1) {
                    entity.facingDeg = walkAngleDeg;
                }
                int currentFacingDeg = (entity.facingDeg + 360) % 360;
                int targetWalkDeg = (walkAngleDeg + 360) % 360;
                int facingDeltaDeg;
                int facingCompareDeg;
                if (currentFacingDeg < targetWalkDeg) {
                    int currentFacingWrapped = currentFacingDeg + 360;
                    facingDeltaDeg = currentFacingWrapped - targetWalkDeg;
                    facingCompareDeg = currentFacingWrapped;
                } else {
                    facingDeltaDeg = 0;
                    facingCompareDeg = currentFacingDeg;
                }
                if (facingCompareDeg > targetWalkDeg) {
                    facingDeltaDeg = (targetWalkDeg + 360) - facingCompareDeg;
                }
                int prevFacingDeg = entity.facingDeg;
                int turnStepDeg;
                int newFacingDeg;
                if (facingDeltaDeg < 180) {
                    turnStepDeg = facingDeltaDeg / 3;
                    if (turnStepDeg >= 65) {
                        turnStepDeg = 65;
                    }
                    newFacingDeg = turnStepDeg + prevFacingDeg;
                } else {
                    turnStepDeg = (360 - facingDeltaDeg) / 3;
                    if (turnStepDeg >= 65) {
                        turnStepDeg = 65;
                    }
                    newFacingDeg = prevFacingDeg - turnStepDeg;
                }
                if (newFacingDeg < -90) {
                    newFacingDeg += 360;
                } else if (newFacingDeg >= 270) {
                    newFacingDeg -= 360;
                }
                entity.facingDeg = newFacingDeg;
                entity.facingDeg = entity.facingDeg % 360;
                entity.walkPosX = entity.walkPosX + GameSimulation.walkMotionLut.deltaXForHeading(entity.facingDeg, 15);
                entity.walkPosY = entity.walkPosY + GameSimulation.walkMotionLut.deltaYForHeading(entity.facingDeg, 15);
                entityMovedThisTick = true;
            }
        }
        if (entity.actionAnimFrame > 0) {
            entity.actionAnimFrame = 0;
        }
        bodySprite.width = 16;
        bodySprite.height = 32;
        bodySprite.flipFlag = 30;
        if (entityMovedThisTick) {
            entity.walkStridePhase = entity.walkStridePhase + 1;
        } else if (walkDistRemaining <= 40) {
            entity.walkStridePhase = 0;
        } else if (walkDistRemaining > 40 && shouldWalkStep) {
            entity.walkStridePhase = entity.walkStridePhase + 1;
        }
        int walkFacingFrameBase = ((((((360 - entity.facingDeg) + 90) + 45) % 360) / 90) * 4);
        int walkCycleIndex = (entity.walkStridePhase / 4) % 4;
        if (shouldWalkStep) {
            bodySprite.bodyFrameIndex = GameSimulation.sprites.walkStrideFrameLut[walkCycleIndex] + walkFacingFrameBase;
        } else if (walkDistRemaining <= 40) {
            bodySprite.bodyFrameIndex = ((GameSimulation.clock.animTick / 8) % 2) + walkFacingFrameBase;
        } else {
            bodySprite.bodyFrameIndex = walkFacingFrameBase;
        }
        bodySprite.srcX = GameSimulation.sprites.walkStrideFrameLut[walkCycleIndex] * 16;
        bodySprite.srcY = walkFacingFrameBase * 32;
        updateWalkTrailAndPortrait(officeEntityIndex, entity, bodySprite);
        if (walkDistRemaining <= 40) {
            GameSimulation.onStaffArrivedAtTarget(officeEntityIndex);
            tryStartSocialVisitBesideHost(officeEntityIndex, entity);
        }
    }

    private static void updateWalkTrailAndPortrait(
            int officeEntityIndex,
            OfficeEntity entity,
            OfficeSpriteSlot bodySprite) {
        int walkHistoryLength = GameSimulation.office.officeEntities[0].walkHistoryScreen.length;
        int trailScreenX = OfficeWalkCoordHelper.walkVirtualToScreenX(entity.walkPosX, entity.walkPosY);
        int trailScreenY = OfficeWalkCoordHelper.walkVirtualToScreenY(entity.walkPosX, entity.walkPosY);
        for (int trailShiftIndex = 0; trailShiftIndex < walkHistoryLength - 1; trailShiftIndex++) {
            Vec2 nextTrailPoint = entity.walkHistoryScreen[trailShiftIndex + 1];
            entity.walkHistoryScreen[trailShiftIndex] = new Vec2(nextTrailPoint.x, nextTrailPoint.y);
        }
        entity.walkHistoryScreen[walkHistoryLength - 1] = new Vec2(trailScreenX, trailScreenY);
        Vec2 lastWalkTrailScreen = entity.walkHistoryScreen[walkHistoryLength - 1];
        Vec2 prevWalkTrailScreen = entity.walkHistoryScreen[walkHistoryLength - 2];
        if (lastWalkTrailScreen.x - 50 > prevWalkTrailScreen.x
                || lastWalkTrailScreen.x + 50 < prevWalkTrailScreen.x
                || lastWalkTrailScreen.y - 50 > prevWalkTrailScreen.y
                || lastWalkTrailScreen.y + 50 < prevWalkTrailScreen.y) {
            for (int trailResetIndex = 0; trailResetIndex < walkHistoryLength - 1; trailResetIndex++) {
                entity.walkHistoryScreen[trailResetIndex] = new Vec2(trailScreenX, trailScreenY);
            }
        }
        bodySprite.screenX = trailScreenX;
        bodySprite.screenY = trailScreenY;
        if (entity.atDeskFlag == 0) {
            GameSimulation.sprites.officeSpriteDepthSortDirty = 1;
        }
        OfficeWalkPathDebug.recordEntity(officeEntityIndex, entity);
    }

    private static boolean isSocialVisitHostAtDesk(int visitorEntityIndex, OfficeEntity visitor) {
        if (!GameSimulation.office.entityBehaviorIsSocialVisit(visitorEntityIndex)) {
            return false;
        }
        int hostRosterId = visitor.socialVisitTargetRosterId;
        if (hostRosterId < 0 || hostRosterId >= GameSimulation.office.staffMembers.length) {
            return false;
        }
        StaffMember hostStaff = GameSimulation.office.staffMembers[hostRosterId];
        int hostEntityIndex = hostStaff.officeEntityIndex;
        if (hostEntityIndex < 0 || hostEntityIndex >= GameSimulation.office.officeEntityHighWater) {
            return false;
        }
        OfficeEntity host = GameSimulation.office.officeEntities[hostEntityIndex];
        return host.active > 0
                && host.atDeskFlag == 1
                && host.deskSlot >= OfficeSpriteState.OFFICE_WALK_NODE_DESK_0
                && host.deskSlot <= OfficeSpriteState.OFFICE_WALK_NODE_DESK_8;
    }

    private static void tryStartSocialVisitBesideHost(int officeEntityIndex, OfficeEntity entity) {
        if (!GameSimulation.office.entityBehaviorIsSocialVisit(officeEntityIndex)) {
            return;
        }
        if (!GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE)) {
            return;
        }
        if (!isSocialVisitHostAtDesk(officeEntityIndex, entity)) {
            return;
        }
        if (GameSimulation.office.entityBehaviorIs(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.SOCIAL_VISIT)) {
            GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.SOCIAL_VISIT_OUT);
            entity.idleAnimTick = 0;
            GameSimulation.startOfficeEntityAction(officeEntityIndex, 4, 25, 0, 1);
        } else if (GameSimulation.office.entityBehaviorIs(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.SOCIAL_VISIT_INCOMING)) {
            GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.SOCIAL_VISIT_APPROACH);
            entity.idleAnimTick = 0;
            GameSimulation.startOfficeEntityAction(officeEntityIndex, 24, 25, 0, 1);
        }
    }
}
