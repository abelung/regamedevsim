package game;

import runtime.ScratchBuffers;
import runtime.GameRuntime;


/** Spawn recovery, desk fidgets, social visit, booth, and sit-down idle animations. */
final class OfficeEntityIdleAnimTick {

    private static final int DESK_FIDGET_DURATION = 50;
    private static final int SOCIAL_VISIT_END_TICK = 60;

    private OfficeEntityIdleAnimTick() {
    }

    static void tick(int officeEntityIndex, OfficeEntity entity, OfficeSpriteSlot bodySprite, OfficeSpriteSlot visitTargetBodySprite, int[] boothSocialVisitTargetEntityIndexOut) {
        tickSpawnRecovery(officeEntityIndex, entity);
        if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.DESK_FIDGET_A)
                || GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.DESK_FIDGET_B)) {
            tickTimedIdleReset(officeEntityIndex, entity, DESK_FIDGET_DURATION);
        } else if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.SOCIAL_VISIT_OUT)) {
            tickSocialVisitGuest(officeEntityIndex, entity, visitTargetBodySprite.staffIndex, true);
        } else if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.SOCIAL_VISIT_HOST)) {
            tickSocialVisitHost(officeEntityIndex, entity);
        } else if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.DESK_SIT_DOWN)) {
            tickDeskSitDown(officeEntityIndex, entity);
        } else if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.BOOTH_PRESENT_A)
                || GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.BOOTH_PRESENT_B)
                || GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.BOOTH_PRESENT_C)) {
            tickBoothPresent(officeEntityIndex, entity, bodySprite);
        } else if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.VISIT_RETURN)) {
            tickVisitReturn(officeEntityIndex, entity, boothSocialVisitTargetEntityIndexOut);
        } else if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.SOCIAL_VISIT_APPROACH)) {
            tickSocialVisitGuest(officeEntityIndex, entity, visitTargetBodySprite.staffIndex, false);
        }
    }

    private static void tickSpawnRecovery(int officeEntityIndex, OfficeEntity entity) {
        if (entity.deskSlot != OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN) {
            return;
        }
        entity.staminaCurrent = entity.staminaCurrent + 2;
        StaffMember staff = GameSimulation.office.staffMembers[entity.rosterId];
        if (entity.staminaCurrent < staff.staminaMax) {
            return;
        }
        entity.staminaCurrent = staff.staminaMax;
        if (GameSimulation.clock.newGameCutsceneTick != 0 || GameSimulation.tutorialMilestones.introSecretary < 2) {
            return;
        }
        if (entity.roleType == 2) {
            return;
        }
        GameSimulation.clock.newGameCutsceneTick = 1;
        if (entity.rosterId == 0) {
        }
        entity.atDeskFlag = 0;
        entity.walkStepCount = 0;
        entity.idleAnimTick = 0;
        GameSimulation.office.setEntityBehavior(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_ASSIGNED);
        entity.walkTargetDesk = staff.assignedDeskSlot;
        GameSimulation.onStaffArrivedAtTarget(officeEntityIndex);
    }

    private static void tickTimedIdleReset(int officeEntityIndex, OfficeEntity entity, int durationTicks) {
        entity.idleAnimTick = entity.idleAnimTick + 1;
        if (entity.idleAnimTick >= durationTicks) {
            GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE);
            entity.idleAnimTick = 0;
        }
    }

    private static void tickSocialVisitGuest(int officeEntityIndex, OfficeEntity entity, int hostEntityIndex, boolean walkAwayOnComplete) {
        OfficeEntity hostEntity = GameSimulation.office.officeEntities[hostEntityIndex];
        entity.idleAnimTick = entity.idleAnimTick + 1;
        if (entity.idleAnimTick == 1) {
            hostEntity.idleAnimKind = OfficeRuntimeState.StaffIdleAnimKind.SOCIAL_VISIT_HOST.id;
            hostEntity.idleAnimTick = 0;
            hostEntity.socialVisitTargetRosterId = entity.rosterId;
        } else if (entity.idleAnimTick == 30) {
            if (GameSimulation.randomInt(3) == 0) {
                hostEntity.socialBoostPendingFlag = 0;
                GameSimulation.startOfficeEntityAction(hostEntityIndex, 5, 25, 0, 1);
            } else {
                hostEntity.socialBoostPendingFlag = 1;
                GameSimulation.startOfficeEntityAction(hostEntityIndex, 9, 25, 0, 1);
            }
        } else if (entity.idleAnimTick == 55 && hostEntity.socialBoostPendingFlag == 1 && hostEntity.actionAnimFrame == 0) {
            applySocialVisitStatBoost(hostEntityIndex, hostEntity, entity, walkAwayOnComplete);
        } else if (entity.idleAnimTick == SOCIAL_VISIT_END_TICK) {
            if (walkAwayOnComplete) {
                finishSocialVisitWalkAway(officeEntityIndex, entity);
            } else {
                GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.VISIT_RETURN);
            }
        }
    }

    private static void applySocialVisitStatBoost(int hostEntityIndex, OfficeEntity hostEntity, OfficeEntity guestEntity, boolean scaledBoost) {
        GameRuntime audioRuntime = GameRuntime.getRuntime();
        if (audioRuntime != null && audioRuntime.gameSim != null) {
            audioRuntime.gameSim.playAudioTrack(1, 0);
        }
        hostEntity.actionAnimFrame = 1;
        hostEntity.workingStatIndex = 6;
        GameSimulation.office.setStaffActionAnim(hostEntityIndex, OfficeRuntimeState.StaffActionAnimKind.SMALL);
        if (scaledBoost) {
            hostEntity.statBubbleValue = calcSocialVisitStatBoost(guestEntity.rosterId, hostEntity.rosterId);
        } else {
            hostEntity.statBubbleValue = 5;
        }
    }

    private static int calcSocialVisitStatBoost(int guestRosterId, int hostRosterId) {
        int combinedScenarioStatSum = GameSimulation.getStaffStatPoints(guestRosterId, 1)
                + GameSimulation.getStaffStatPoints(hostRosterId, 1);
        int socialBoostStatDelta = combinedScenarioStatSum > 200 ? GameSimulation.randomInt(9) + 14
                : combinedScenarioStatSum > 100 ? GameSimulation.randomInt(5) + 12
                : combinedScenarioStatSum > 50 ? GameSimulation.randomInt(5) + 8
                : GameSimulation.randomInt(3) + 4;
        if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.STAFF_MORALE_BOOST.index] > 0) {
            GameSimulation.perks.perkCounterFlags[PerkCounterSlot.STAFF_MORALE_BOOST.index] =
                    GameSimulation.perks.perkCounterFlags[PerkCounterSlot.STAFF_MORALE_BOOST.index] - 1;
            socialBoostStatDelta += 3;
        }
        if (GameSimulation.economy.totalDevPoints > 100) {
            socialBoostStatDelta = (socialBoostStatDelta * 50) / 100;
        } else if (GameSimulation.economy.totalDevPoints > 75) {
            socialBoostStatDelta = (socialBoostStatDelta * 70) / 100;
        } else if (GameSimulation.economy.totalDevPoints > 50) {
            socialBoostStatDelta = (socialBoostStatDelta * 85) / 100;
        }
        if (socialBoostStatDelta <= 0) {
            socialBoostStatDelta = 1;
        }
        return socialBoostStatDelta;
    }

    private static void finishSocialVisitWalkAway(int officeEntityIndex, OfficeEntity entity) {
        StaffMember staff = GameSimulation.office.staffMembers[entity.rosterId];
        GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE);
        entity.walkTargetDesk = staff.assignedDeskSlot;
        GameSimulation.office.setEntityBehavior(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_ASSIGNED);
        entity.walkStepCount = 0;
        entity.idleAnimTick = 0;
        entity.atDeskFlag = 0;
        GameSimulation.onStaffArrivedAtTarget(officeEntityIndex);
    }

    private static void tickSocialVisitHost(int officeEntityIndex, OfficeEntity entity) {
        entity.idleAnimTick = entity.idleAnimTick + 1;
        StaffMember guestStaff = GameSimulation.office.staffMembers[entity.socialVisitTargetRosterId];
        OfficeEntity guestEntity = GameSimulation.office.officeEntities[guestStaff.officeEntityIndex];
        if (guestEntity.idleAnimKind != 3 && guestEntity.idleAnimKind != 9) {
            GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE);
            entity.idleAnimTick = 0;
        }
    }

    private static void tickDeskSitDown(int officeEntityIndex, OfficeEntity entity) {
        entity.idleAnimTick = entity.idleAnimTick + 1;
        if (entity.arrivalDeskIndex >= OfficeSpriteState.OFFICE_WALK_NODE_DESK_0
                && entity.arrivalDeskIndex <= OfficeSpriteState.OFFICE_WALK_NODE_DESK_8) {
            DeskSlot arrivalDeskSlot = GameSimulation.office.deskSlots[entity.arrivalDeskIndex];
            OfficeSpriteSlot[] sprites = GameSimulation.sprites.officeSpriteLayer.sprites;
            OfficeSpriteSlot arrivalBodySprite = sprites[arrivalDeskSlot.walkingBodySpriteSlot];
            OfficeSpriteSlot arrivalFaceSprite = sprites[arrivalDeskSlot.walkingFaceSpriteSlot];
            int arrivalFacingKind = resolveArrivalFacingKind(entity.arrivalDeskIndex);
            applyDeskSitDownOffset(entity.idleAnimTick, arrivalFacingKind, arrivalBodySprite, arrivalFaceSprite);
        }
        if (entity.idleAnimTick >= 5) {
            GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE);
            entity.idleAnimTick = 0;
        }
    }

    private static int resolveArrivalFacingKind(int arrivalDeskIndex) {
        if (ScratchBuffers.staffArrivalFacingByDesk == null) {
            ScratchBuffers.staffArrivalFacingByDesk = new int[]{2, 1, 1, 0, 0, 1, 1, 0, 0};
        }
        int arrivalFacingKind = ScratchBuffers.staffArrivalFacingByDesk[arrivalDeskIndex];
        if ((GameSimulation.sprites.officeSizeTier == 0 || GameSimulation.sprites.officeSizeTier == 1)
                && arrivalDeskIndex == OfficeSpriteState.OFFICE_WALK_NODE_DESK_0) {
            return 1;
        }
        return arrivalFacingKind;
    }

    private static void applyDeskSitDownOffset(int idleAnimTick, int arrivalFacingKind, OfficeSpriteSlot bodySprite, OfficeSpriteSlot faceSprite) {
        if (arrivalFacingKind == 0) {
            if (idleAnimTick == 1) {
                bodySprite.walkOffsetX = 3;
                bodySprite.walkOffsetY = 1;
                faceSprite.walkOffsetX = 3;
                faceSprite.walkOffsetY = 1;
            } else if (idleAnimTick == 2) {
                bodySprite.walkOffsetX = 2;
                bodySprite.walkOffsetY = 1;
                faceSprite.walkOffsetX = 2;
                faceSprite.walkOffsetY = 1;
            } else if (idleAnimTick == 3) {
                bodySprite.walkOffsetX = 1;
                bodySprite.walkOffsetY = 1;
                faceSprite.walkOffsetX = 1;
                faceSprite.walkOffsetY = 1;
            } else if (idleAnimTick == 4) {
                bodySprite.walkOffsetX = 0;
                bodySprite.walkOffsetY = 0;
                faceSprite.walkOffsetX = 0;
                faceSprite.walkOffsetY = 0;
            }
        } else if (arrivalFacingKind == 1) {
            if (idleAnimTick == 1) {
                bodySprite.walkOffsetX = -3;
                bodySprite.walkOffsetY = -1;
            } else if (idleAnimTick == 2) {
                bodySprite.walkOffsetX = -2;
                bodySprite.walkOffsetY = -1;
            } else if (idleAnimTick == 3) {
                bodySprite.walkOffsetX = -1;
                bodySprite.walkOffsetY = -1;
            } else if (idleAnimTick == 4) {
                bodySprite.walkOffsetX = 0;
                bodySprite.walkOffsetY = 0;
            }
        } else if (arrivalFacingKind == 2) {
            if (idleAnimTick == 1) {
                bodySprite.walkOffsetX = 3;
                bodySprite.walkOffsetY = -1;
            } else if (idleAnimTick == 2) {
                bodySprite.walkOffsetX = 2;
                bodySprite.walkOffsetY = -1;
            } else if (idleAnimTick == 3) {
                bodySprite.walkOffsetX = 1;
                bodySprite.walkOffsetY = -1;
            } else if (idleAnimTick == 4) {
                bodySprite.walkOffsetX = 0;
                bodySprite.walkOffsetY = 0;
            }
        }
    }

    private static void tickBoothPresent(int officeEntityIndex, OfficeEntity entity, OfficeSpriteSlot bodySprite) {
        entity.idleAnimTick = entity.idleAnimTick + 1;
        if (entity.idleAnimTick < 15) {
            return;
        }
        boolean midFloorEventDispatched = false;
        if (GameSimulation.sprites.officeSpriteLayer.sprites[GameSimulation.office.deskSlots[OfficeSpriteState.OFFICE_WALK_NODE_DESK_0].walkingBodySpriteSlot].staffIndex >= 0) {
            midFloorEventDispatched = dispatchBoothPresentEvent(officeEntityIndex, entity);
            if (midFloorEventDispatched) {
                resetWalkAfterBoothEvent(officeEntityIndex, entity);
            }
        }
        if (!midFloorEventDispatched) {
            updateBoothPresentBodyFrame(entity, bodySprite);
            if (entity.idleAnimTick >= 55) {
                if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.BOOTH_PRESENT_A)) {
                    StaffMember boothStaff = GameSimulation.office.staffMembers[
                            GameSimulation.office.officeDeskAssignments[entity.deskSlotIndex].staffRosterId];
                    entity.walkTargetDesk = boothStaff.assignedDeskSlot;
                    GameSimulation.office.setEntityBehavior(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_ASSIGNED);
                } else {
                    ItemShopState.dispatchLeaveToBooth(officeEntityIndex);
                }
                GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE);
                entity.walkStepCount = 0;
                entity.idleAnimTick = 0;
                entity.atDeskFlag = 0;
            }
        }
    }

    private static boolean dispatchBoothPresentEvent(int officeEntityIndex, OfficeEntity entity) {
        if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.BOOTH_PRESENT_A)) {
            if (GameSimulation.devProject.progress <= 0) {
                return false;
            }
            if (GameSimulation.getPendingDevAssignGamePhaseId() >= 0) {
                StaffMember boothStaff = GameSimulation.office.staffMembers[
                        GameSimulation.office.officeDeskAssignments[entity.deskSlotIndex].staffRosterId];
                entity.walkTargetDesk = boothStaff.assignedDeskSlot;
                GameSimulation.office.setEntityBehavior(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_ASSIGNED);
                return true;
            }
            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.BOOTH_MID_FLOOR_TRAINING, officeEntityIndex, 0);
            StaffMember boothStaff = GameSimulation.office.staffMembers[
                    GameSimulation.office.officeDeskAssignments[entity.deskSlotIndex].staffRosterId];
            entity.walkTargetDesk = boothStaff.assignedDeskSlot;
            GameSimulation.office.setEntityBehavior(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_ASSIGNED);
            return true;
        }
        if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.BOOTH_PRESENT_B)) {
            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.BOOTH_PRESENT_B_LEAVE, officeEntityIndex, 0);
            ItemShopState.dispatchLeaveToBooth(officeEntityIndex);
            return true;
        }
        if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.BOOTH_PRESENT_C)) {
            GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.ITEM_SHOP_INTRO, 0, 0);
            ItemShopState.dispatchLeaveToBooth(officeEntityIndex);
            return true;
        }
        return false;
    }

    private static void resetWalkAfterBoothEvent(int officeEntityIndex, OfficeEntity entity) {
        GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE);
        entity.idleAnimTick = 0;
        entity.walkStepCount = 0;
        entity.atDeskFlag = 0;
    }

    private static void updateBoothPresentBodyFrame(OfficeEntity entity, OfficeSpriteSlot bodySprite) {
        int facingFrameBase = (((((360 - entity.facingDeg) + 90) + 45) % 360) / 90) * 4;
        int tick = entity.idleAnimTick;
        if (tick >= 15 && tick < 25) {
            bodySprite.bodyFrameIndex = (((((360 - entity.facingDeg) + 90) + 45) % 360) / 90) * 2 + 34;
        } else if (tick >= 25 && tick < 35) {
            bodySprite.bodyFrameIndex = facingFrameBase;
        } else if (tick >= 35 && tick < 45) {
            bodySprite.bodyFrameIndex = (((((360 - entity.facingDeg) + 90) + 45) % 360) / 90) * 2 + 34 + 1;
        } else if (tick >= 45) {
            bodySprite.bodyFrameIndex = facingFrameBase;
        }
    }

    private static void tickVisitReturn(int officeEntityIndex, OfficeEntity entity, int[] boothSocialVisitTargetEntityIndexOut) {
        int paradeBoothSlotIndex = entity.boothStaffSlotIndex;
        GameSimulation.booth.staffSlots[paradeBoothSlotIndex].socialActionCount =
                GameSimulation.booth.staffSlots[paradeBoothSlotIndex].socialActionCount + 1;
        if (GameSimulation.booth.staffSlots[paradeBoothSlotIndex].socialActionCount <= 2) {
            int eligibleDeskSlotCount = collectEligibleSocialVisitDesks(entity);
            if (eligibleDeskSlotCount > 0) {
                int targetDeskSlotIndex = ScratchBuffers.randomDeskSlotPool[GameSimulation.randomInt(eligibleDeskSlotCount)];
                StaffMember targetStaff = GameSimulation.office.staffMembers[
                        GameSimulation.office.officeDeskAssignments[targetDeskSlotIndex].staffRosterId];
                boothSocialVisitTargetEntityIndexOut[0] = targetStaff.officeEntityIndex;
                if (boothSocialVisitTargetEntityIndexOut[0] <= 0) {
                    OfficeEntity boothTargetEntity = GameSimulation.office.officeEntities[boothSocialVisitTargetEntityIndexOut[0]];
                    StaffMember boothTargetStaff = GameSimulation.office.staffMembers[boothTargetEntity.rosterId];
                    entity.walkTargetDesk = boothTargetStaff.assignedDeskSlot;
                    entity.socialVisitTargetRosterId = boothTargetEntity.rosterId;
                    GameSimulation.office.setEntityBehavior(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.SOCIAL_VISIT_INCOMING);
                } else {
                    entity.walkTargetDesk = ItemShopState.resolveExitWalkNode(entity);
                    GameSimulation.office.setEntityBehavior(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.WALK_TO_SPAWN);
                }
                GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE);
                entity.idleAnimTick = 0;
                entity.walkStepCount = 0;
                entity.atDeskFlag = 0;
                GameSimulation.onStaffArrivedAtTarget(officeEntityIndex);
            }
        }
        boothSocialVisitTargetEntityIndexOut[0] = -1;
        GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE);
        entity.idleAnimTick = 0;
        entity.walkStepCount = 0;
        entity.atDeskFlag = 0;
        GameSimulation.onStaffArrivedAtTarget(officeEntityIndex);
    }

    private static int collectEligibleSocialVisitDesks(OfficeEntity entity) {
        if (ScratchBuffers.randomDeskSlotPool == null) {
            ScratchBuffers.randomDeskSlotPool = new int[10];
        } else {
            ScratchBuffers.clearIntArray(ScratchBuffers.randomDeskSlotPool);
        }
        int eligibleDeskSlotCount = 0;
        for (int deskSlotScanIndex = 1; deskSlotScanIndex < GameSimulation.office.staffSlotCount; deskSlotScanIndex++) {
            int candidateRosterId = GameSimulation.office.officeDeskAssignments[deskSlotScanIndex].staffRosterId;
            if (candidateRosterId < 0) {
                continue;
            }
            StaffMember candidateStaff = GameSimulation.office.staffMembers[candidateRosterId];
            OfficeEntity candidateEntity = GameSimulation.office.officeEntities[candidateStaff.officeEntityIndex];
            if (candidateEntity.atDeskFlag == 1 && entity.walkTargetDesk != candidateStaff.assignedDeskSlot
                    && candidateEntity.deskSlot >= 0 && candidateEntity.deskSlot <= 8) {
                ScratchBuffers.randomDeskSlotPool[eligibleDeskSlotCount] = deskSlotScanIndex;
                eligibleDeskSlotCount++;
            }
        }
        return eligibleDeskSlotCount;
    }
}
