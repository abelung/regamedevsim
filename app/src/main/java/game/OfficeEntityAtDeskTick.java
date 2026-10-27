package game;

import runtime.ScratchBuffers;
import runtime.GameRuntime;

/** Seated desk work, dev bubbles, and body-frame animation. */
final class OfficeEntityAtDeskTick {

    private OfficeEntityAtDeskTick() {
    }

    static void tick(int officeEntityIndex, OfficeEntity entity, OfficeSpriteSlot bodySprite, OfficeSpriteSlot deskBodySprite) {
        if (entity.atDeskFlag == 0
                && entity.deskSlot == OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR
                && isMidFloorBoothBehavior(officeEntityIndex)) {
            tickMidFloor(officeEntityIndex, entity, bodySprite);
            return;
        }
        if (entity.atDeskFlag != 1) {
            return;
        }
        if (entity.deskSlot >= OfficeSpriteState.OFFICE_WALK_NODE_DESK_0 && entity.deskSlot <= OfficeSpriteState.OFFICE_WALK_NODE_DESK_8) {
            tickAtDesk(officeEntityIndex, entity, bodySprite, deskBodySprite);
        } else if (entity.deskSlot == OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR) {
            tickMidFloor(officeEntityIndex, entity, bodySprite);
        }
    }

    private static boolean isMidFloorBoothBehavior(int officeEntityIndex) {
        return GameSimulation.office.entityBehaviorIs(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.BOOTH_MID_FLOOR)
                || GameSimulation.office.entityBehaviorIs(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.BOOTH_PRESENT)
                || GameSimulation.office.entityBehaviorIs(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.BOOTH_TRAINING);
    }

    private static void tickAtDesk(int officeEntityIndex, OfficeEntity entity, OfficeSpriteSlot bodySprite, OfficeSpriteSlot deskBodySprite) {
        StaffMember staff = GameSimulation.office.staffMembers[entity.rosterId];
        int deskRosterId = GameSimulation.office.officeDeskAssignments[entity.deskSlotIndex].staffRosterId;
        StaffMember deskStaff = GameSimulation.office.staffMembers[deskRosterId];
        entity.arrivalDeskIndex = entity.deskSlot;
        GameSimulation.onStaffArrivedAtTarget(officeEntityIndex);
        entity.walkPosX = entity.walkTargetX;
        entity.walkPosY = entity.walkTargetY;
        if (GameSimulation.office.deskArrivalIs(officeEntityIndex, OfficeRuntimeState.StaffDeskArrivalPhase.NONE)) {
            GameSimulation.office.setDeskArrival(officeEntityIndex, OfficeRuntimeState.StaffDeskArrivalPhase.ACTION_STARTED);
            GameSimulation.startOfficeEntityAction(officeEntityIndex, 6, 40, 0, 1);
        }
        if (GameSimulation.office.deskArrivalIs(officeEntityIndex, OfficeRuntimeState.StaffDeskArrivalPhase.ACTION_STARTED)) {
            GameSimulation.office.setDeskArrival(officeEntityIndex, OfficeRuntimeState.StaffDeskArrivalPhase.SIT_ANIM);
            if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE)) {
                GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.DESK_SIT_DOWN);
            }
        }
        if (entity.deskSlot != OfficeSpriteState.OFFICE_WALK_NODE_DESK_0) {
            entity.facingDeg = (((entity.deskSlot - 1) / 2) % 2) * 180;
        } else if (GameSimulation.sprites.officeSizeTier == 2) {
            entity.facingDeg = 270;
        } else {
            entity.facingDeg = 0;
        }
        deskBodySprite.staffIndex = officeEntityIndex;
        boolean deskWorkTickHandled = tickDeskStaffWork(officeEntityIndex, entity, staff, deskRosterId, deskStaff);
        tickDeskActionAnim(officeEntityIndex, entity, deskRosterId);
        int workStrideFrameIndex = updateDeskWorkStride(officeEntityIndex, entity, deskWorkTickHandled);
        updateDeskBodySprite(officeEntityIndex, entity, bodySprite, workStrideFrameIndex);
    }

    private static boolean tickDeskStaffWork(int officeEntityIndex, OfficeEntity entity, StaffMember staff, int deskRosterId, StaffMember deskStaff) {
        if (deskStaff.specialStaffSlot <= 0 || entity.deskSlot != deskStaff.assignedDeskSlot || GameSimulation.devProject.milestoneTimer != 0) {
            return false;
        }
        tickDeskIdleRoll(officeEntityIndex, entity);
        if (GameSimulation.devProject.progress > 0 && GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE)) {
            if (tryDirectorMidFloorDevEvent(officeEntityIndex, entity)) {
                return false;
            }
            tickActiveDevWork(officeEntityIndex, entity, staff, deskRosterId);
            return true;
        }
        if (GameSimulation.devProject.progress == 0) {
            entity.workAnimTimer = 0;
            entity.staminaCurrent = entity.staminaCurrent + GameSimulation.randomInt(2);
            if (entity.staminaCurrent > staff.staminaMax) {
                entity.staminaCurrent = staff.staminaMax;
            }
            if (entity.staminaCurrent <= 10 && entity.actionCooldownTick == 0) {
                entity.exhaustedFlag = 1;
            }
        }
        return false;
    }

    private static void tickDeskIdleRoll(int officeEntityIndex, OfficeEntity entity) {
        if (!GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE) || GameSimulation.randomInt(100) != 0 || entity.actionAnimFrame != 0) {
            return;
        }
        entity.idleAnimTick = 0;
        int deskIdleActionRoll = GameSimulation.randomInt(100);
        if (deskIdleActionRoll <= 10) {
            tryStartDeskSocialVisit(officeEntityIndex, entity);
        } else if (deskIdleActionRoll <= 30) {
            GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.DESK_FIDGET_A);
            if (GameSimulation.devProject.progress == 0 && GameSimulation.randomInt(3) <= 0) {
                GameSimulation.startOfficeEntityAction(officeEntityIndex, 15, 40, 0, 1);
            }
        } else {
            GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.DESK_FIDGET_B);
        }
    }

    private static void tryStartDeskSocialVisit(int officeEntityIndex, OfficeEntity entity) {
        if (entity.socialVisitIncomingCount != 0) {
            return;
        }
        int randomDeskStaffPoolCount = 0;
        if (ScratchBuffers.randomDeskStaffPool == null || ScratchBuffers.randomDeskStaffPool.length != GameSimulation.office.staffSlotCount) {
            ScratchBuffers.randomDeskStaffPool = new int[GameSimulation.office.staffSlotCount];
        } else {
            ScratchBuffers.clearIntArray(ScratchBuffers.randomDeskStaffPool);
        }
        for (int deskSlotScanIndex = 1; deskSlotScanIndex < GameSimulation.office.staffSlotCount; deskSlotScanIndex++) {
            if (GameSimulation.office.officeDeskAssignments[deskSlotScanIndex].staffRosterId >= 0 && entity.deskSlotIndex != deskSlotScanIndex) {
                ScratchBuffers.randomDeskStaffPool[randomDeskStaffPoolCount] = deskSlotScanIndex;
                randomDeskStaffPoolCount++;
            }
        }
        if (randomDeskStaffPoolCount <= 0) {
            return;
        }
        int visitTargetRosterId = GameSimulation.office.officeDeskAssignments[ScratchBuffers.randomDeskStaffPool[GameSimulation.randomInt(randomDeskStaffPoolCount)]].staffRosterId;
        StaffMember visitTargetStaff = GameSimulation.office.staffMembers[visitTargetRosterId];
        int visitTargetEntityIndex = visitTargetStaff.officeEntityIndex;
        OfficeEntity visitTargetEntity = GameSimulation.office.officeEntities[visitTargetEntityIndex];
        if (visitTargetEntity.atDeskFlag != 1
                || visitTargetEntity.deskSlot < OfficeSpriteState.OFFICE_WALK_NODE_DESK_0
                || visitTargetEntity.deskSlot > OfficeSpriteState.OFFICE_WALK_NODE_DESK_8
                || visitTargetEntity.socialVisitIncomingCount != 0) {
            return;
        }
        entity.walkStepCount = 0;
        entity.atDeskFlag = 0;
        entity.actionTimer = 0;
        entity.socialVisitTargetRosterId = visitTargetRosterId;
        entity.walkTargetDesk = visitTargetEntity.deskSlot;
        GameSimulation.office.setEntityBehavior(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.SOCIAL_VISIT);
        visitTargetEntity.socialVisitIncomingCount = visitTargetEntity.socialVisitIncomingCount + 1;
        GameSimulation.onStaffArrivedAtTarget(officeEntityIndex);
    }

    private static boolean tryDirectorMidFloorDevEvent(int officeEntityIndex, OfficeEntity entity) {
        if (GameSimulation.getPendingDevAssignGamePhaseId() >= 0 || GameSimulation.gameCatalog.gamesReleasedCount <= 0) {
            return false;
        }
        boolean devProgressInRange = GameSimulation.devProject.isGame()
                && (GameSimulation.devProject.progress * 100) / GameSimulation.devProject.progressTarget <= 95
                && (GameSimulation.devProject.progress * 100) / GameSimulation.devProject.progressTarget >= 20;
        if ((!devProgressInRange && !GameSimulation.devProject.isEngineUpgrade())
                || entity.actionAnimFrame != 0
                || GameSimulation.staffDevStats.devRandomEventCooldowns[0] <= GameSimulation.clock.ticksPerWeek * 8
                || GameSimulation.randomInt(100) >= 4) {
            return false;
        }
        int midFloorDevEventEntityCount = 0;
        for (int officeEntityScanIndex = 0; officeEntityScanIndex < GameSimulation.office.officeEntityHighWater; officeEntityScanIndex++) {
            OfficeEntity scanEntity = GameSimulation.office.officeEntities[officeEntityScanIndex];
            if (scanEntity.active == 1 && GameSimulation.office.entityBehaviorIs(officeEntityScanIndex, OfficeRuntimeState.OfficeEntityBehaviorState.BOOTH_MID_FLOOR)) {
                midFloorDevEventEntityCount++;
            }
        }
        if (midFloorDevEventEntityCount != 0) {
            return false;
        }
        GameSimulation.staffDevStats.devRandomEventCooldowns[0] = 0;
        if (GameSimulation.catalog.selectedDirectorIndex == 3 && GameSimulation.randomInt(10) > 3) {
            return false;
        }
        entity.walkTargetDesk = OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR;
        GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE);
        GameSimulation.office.setEntityBehavior(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.BOOTH_MID_FLOOR);
        entity.walkStepCount = 0;
        entity.idleAnimTick = 0;
        entity.atDeskFlag = 0;
        return true;
    }

    private static void tickActiveDevWork(int officeEntityIndex, OfficeEntity entity, StaffMember staff, int deskRosterId) {
        if (GameSimulation.randomInt(6) == 0) {
            entity.staminaCurrent = entity.staminaCurrent - 1;
        }
        if (entity.staminaCurrent < 0) {
            entity.staminaCurrent = 0;
        }
        if (entity.staminaCurrent == 20 && (entity.actionAnimFrame <= 0 || !GameSimulation.office.staffActionAnimIs(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.MEGA))) {
            GameSimulation.startOfficeEntityAction(officeEntityIndex, 2, 40, 0, 1);
        }
        if ((entity.staminaCurrent * 100) / staff.staminaMax <= 5 && entity.workAnimTimer == 0 && entity.actionCooldownTick == 0) {
            entity.exhaustedFlag = 1;
        }
        GameSimulation.devProject.statGainStreakCount++;
        if (entity.actionAnimFrame != 0) {
            return;
        }
        if (GameSimulation.devProject.usesStatBubble()) {
            tickStatBubbleDevWork(officeEntityIndex, entity, staff, deskRosterId);
        } else if (GameSimulation.devProject.isSequel()) {
            tickSequelBugFixWork(officeEntityIndex, entity, staff);
        }
    }

    private static void tickStatBubbleDevWork(int officeEntityIndex, OfficeEntity entity, StaffMember staff, int deskRosterId) {
        boolean staffWorkingStatAnimReady = false;
        entity.workAnimTimer = entity.workAnimTimer + staff.weeklyStatGain;
        if (entity.workAnimTimer < 1000) {
            return;
        }
        entity.workAnimTimer = 0;
        entity.actionAnimFrame = 1;
        if (GameSimulation.devProject.isGame()) {
            staffWorkingStatAnimReady = spawnGameDevBubble(officeEntityIndex, entity, deskRosterId);
        } else if (GameSimulation.devProject.isEngineUpgrade()) {
            staffWorkingStatAnimReady = spawnEngineDevBubble(officeEntityIndex, entity, deskRosterId);
        } else if (GameSimulation.devProject.isTraining()) {
            staffWorkingStatAnimReady = spawnTrainingDevBubble(officeEntityIndex, entity);
        }
        if (staffWorkingStatAnimReady) {
            applyCreativityBubbleModifiers(officeEntityIndex, entity, staff);
        }
    }

    private static boolean spawnGameDevBubble(int officeEntityIndex, OfficeEntity entity, int deskRosterId) {
        entity.workingStatIndex = GameSimulation.randomInt(StaffDevStatsState.StaffCoreStat.COUNT);
        if (GameSimulation.perks.playerPerkFlags.focusStat >= 0 && GameSimulation.randomInt(8) == 0) {
            entity.workingStatIndex = GameSimulation.perks.playerPerkFlags.focusStat;
        }
        int workingStatBubbleRoll = GameSimulation.randomInt(100);
        int workingStatWeight = GameSimulation.calcStaffWorkingStatWeight(deskRosterId, entity.workingStatIndex);
        if (workingStatWeight <= 15) {
            GameSimulation.office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.SMALL);
            entity.statBubbleValue = 1;
            if (workingStatBubbleRoll <= 20) {
                entity.statBubbleValue = 2;
            }
        } else if (workingStatWeight <= 25) {
            if (workingStatBubbleRoll <= 50) {
                GameSimulation.office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.SMALL);
                entity.statBubbleValue = 1;
            } else if (workingStatBubbleRoll <= 93) {
                GameSimulation.office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.MEDIUM);
                entity.statBubbleValue = 2;
            } else {
                GameSimulation.office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.MEGA);
                entity.statBubbleValue = 0;
            }
        } else if (workingStatWeight <= 70) {
            if (workingStatBubbleRoll <= 20) {
                GameSimulation.office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.SMALL);
                entity.statBubbleValue = GameSimulation.randomInt(2) + 1;
            } else if (workingStatBubbleRoll <= 85) {
                GameSimulation.office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.MEDIUM);
                entity.statBubbleValue = GameSimulation.randomInt(((workingStatWeight - 25) / 8) + 1) + 2;
            } else {
                GameSimulation.office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.MEGA);
                entity.statBubbleValue = 0;
            }
        } else if (workingStatBubbleRoll <= 20) {
            GameSimulation.office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.SMALL);
            entity.statBubbleValue = GameSimulation.randomInt(3) + 1;
        } else if (workingStatBubbleRoll <= 80) {
            GameSimulation.office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.MEDIUM);
            entity.statBubbleValue = GameSimulation.randomInt(((workingStatWeight - 70) / 10) + 1) + 5;
        } else {
            GameSimulation.office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.MEGA);
            entity.statBubbleValue = 0;
        }
        if (GameSimulation.staffDevStats.devRandomEventCooldowns[1] >= 400 || GameSimulation.office.officeDeskAssignments[entity.deskSlotIndex].statBoostUsedFlag == 1) {
            GameSimulation.office.officeDeskAssignments[entity.deskSlotIndex].statBoostUsedFlag = 0;
            GameSimulation.office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.MEGA);
            entity.statBubbleValue = 0;
        }
        return true;
    }

    private static boolean spawnEngineDevBubble(int officeEntityIndex, OfficeEntity entity, int deskRosterId) {
        int engineStatGapCount = 0;
        int[] engineStatGapIndices = new int[StaffDevStatsState.StaffCoreStat.COUNT];
        for (int engineStatScanIndex = 0; engineStatScanIndex < StaffDevStatsState.StaffCoreStat.COUNT; engineStatScanIndex++) {
            if (GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].upgradeStatTargets[engineStatScanIndex] - GameSimulation.staffDevStats.stats.get(engineStatScanIndex) > 0) {
                engineStatGapIndices[engineStatGapCount] = engineStatScanIndex;
                engineStatGapCount++;
            }
        }
        if (engineStatGapCount <= 0) {
            return false;
        }
        entity.workingStatIndex = engineStatGapIndices[GameSimulation.randomInt(engineStatGapCount)];
        int engineWorkingStatWeight = GameSimulation.calcStaffWorkingStatWeight(deskRosterId, entity.workingStatIndex);
        int engineBubbleRoll = GameSimulation.randomInt(100);
        if (engineWorkingStatWeight <= 25) {
            GameSimulation.office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.SMALL);
            entity.statBubbleValue = engineBubbleRoll <= 20 ? 2 : 1;
        } else if (engineWorkingStatWeight <= 70) {
            if (engineBubbleRoll <= 50) {
                GameSimulation.office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.SMALL);
                entity.statBubbleValue = GameSimulation.randomInt(2) + 1;
            } else {
                GameSimulation.office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.MEDIUM);
                entity.statBubbleValue = GameSimulation.randomInt(((engineWorkingStatWeight - 25) / 8) + 1) + 2;
            }
        } else if (engineBubbleRoll <= 20) {
            GameSimulation.office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.SMALL);
            entity.statBubbleValue = GameSimulation.randomInt(3) + 1;
        } else {
            GameSimulation.office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.MEDIUM);
            entity.statBubbleValue = GameSimulation.randomInt(((engineWorkingStatWeight - 70) / 10) + 1) + 5;
        }
        return true;
    }

    private static boolean spawnTrainingDevBubble(int officeEntityIndex, OfficeEntity entity) {
        int devStatGapCount = 0;
        if (ScratchBuffers.devStaffStatPickPool == null) {
            ScratchBuffers.devStaffStatPickPool = new int[StaffDevStatsState.StaffCoreStat.COUNT];
        } else {
            ScratchBuffers.clearIntArray(ScratchBuffers.devStaffStatPickPool);
        }
        for (int devStatGapScanIndex = 0; devStatGapScanIndex < StaffDevStatsState.StaffCoreStat.COUNT; devStatGapScanIndex++) {
            if (GameSimulation.devProject.statTargets[devStatGapScanIndex] - GameSimulation.staffDevStats.stats.get(devStatGapScanIndex) > 0) {
                ScratchBuffers.devStaffStatPickPool[devStatGapCount] = devStatGapScanIndex;
                devStatGapCount++;
            }
        }
        if (devStatGapCount <= 0) {
            return false;
        }
        entity.workingStatIndex = ScratchBuffers.devStaffStatPickPool[GameSimulation.randomInt(devStatGapCount)];
        GameSimulation.office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.SMALL);
        entity.statBubbleValue = GameSimulation.randomInt(2) + 1;
        return true;
    }

    private static void applyCreativityBubbleModifiers(int officeEntityIndex, OfficeEntity entity, StaffMember staff) {
        int creativityBubbleRoll = GameSimulation.randomInt(100);
        int baseCreativity = staff.stats.axes[0].basePoints;
        int creativityBubbleWeightThreshold = baseCreativity <= 25 ? 15 : baseCreativity <= 50 ? 13 : baseCreativity <= 100 ? 10 : baseCreativity <= 250 ? 8 : 7;
        if (entity.staminaCurrent < 60) {
            creativityBubbleWeightThreshold += (60 - entity.staminaCurrent) / 4;
        }
        if (creativityBubbleRoll < creativityBubbleWeightThreshold && GameSimulation.devProject.isGame()) {
            if (entity.statBubbleValue > 6) {
                entity.statBubbleValue = 6;
            }
            entity.workingStatIndex = 4;
        }
        if (GameSimulation.randomInt(100) < 10 && entity.workingStatIndex <= 3) {
            boolean forceCreativityStatBubble = false;
            if (GameSimulation.getStaffStatPoints(entity.rosterId, 0) > GameSimulation.economy.totalDevPoints) {
                forceCreativityStatBubble = true;
            } else if ((GameSimulation.getStaffStatPoints(entity.rosterId, 0) * 120) / 100 > GameSimulation.economy.totalDevPoints && GameSimulation.randomInt(2) == 1) {
                forceCreativityStatBubble = true;
            }
            if (GameSimulation.office.staffActionAnimIs(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.MEGA)) {
                forceCreativityStatBubble = true;
            }
            if (forceCreativityStatBubble) {
                entity.workingStatIndex = 6;
                if (!GameSimulation.office.staffActionAnimIs(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.MEGA)) {
                    entity.statBubbleValue = GameSimulation.randomInt(3) + 1;
                    if (GameSimulation.getStaffStatPoints(entity.rosterId, 1) >= 120) {
                        entity.statBubbleValue = entity.statBubbleValue + GameSimulation.randomInt(6) + 5;
                    } else if (GameSimulation.getStaffStatPoints(entity.rosterId, 1) >= 60) {
                        entity.statBubbleValue = entity.statBubbleValue + GameSimulation.randomInt(4) + 3;
                    } else if (GameSimulation.getStaffStatPoints(entity.rosterId, 1) >= 30) {
                        entity.statBubbleValue = entity.statBubbleValue + GameSimulation.randomInt(4) + 2;
                    }
                    if (GameSimulation.catalog.selectedDirectorIndex == 3 || GameSimulation.catalog.selectedDirectorIndex == 4) {
                        entity.statBubbleValue = entity.statBubbleValue + GameSimulation.randomInt(3) + 2;
                    }
                    if ((GameSimulation.catalog.jobDefinitions[staff.jobId].unlockOfficeTier == 0 || GameSimulation.catalog.jobDefinitions[staff.jobId].unlockOfficeTier == 5) && GameSimulation.randomInt(4) <= 1) {
                        entity.statBubbleValue = (entity.statBubbleValue * 150) / 100;
                    }
                    if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.STAFF_MORALE_BOOST.index] > 0) {
                        GameSimulation.perks.perkCounterFlags[PerkCounterSlot.STAFF_MORALE_BOOST.index] = GameSimulation.perks.perkCounterFlags[PerkCounterSlot.STAFF_MORALE_BOOST.index] - 1;
                        GameSimulation.economy.totalDevPoints += 2;
                    }
                }
            }
        }
        if (GameSimulation.office.staffActionAnimIs(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.MEGA)) {
            GameRuntime audioRuntime = GameRuntime.getRuntime();
            if (audioRuntime != null && audioRuntime.gameSim != null) {
                audioRuntime.gameSim.playAudioTrack(1, 7);
            }
            GameSimulation.staffDevStats.devRandomEventCooldowns[1] = 0;
        }
    }

    private static void tickSequelBugFixWork(int officeEntityIndex, OfficeEntity entity, StaffMember staff) {
        if (GameSimulation.staffDevStats.stats.creativity + 5 >= Math.abs(GameSimulation.gameRandom.nextInt() % 50)
                || GameSimulation.staffDevStats.stats.creativity >= 15) {
            entity.workAnimTimer = entity.workAnimTimer + (staff.weeklyStatGain * 2);
        }
        if (entity.workAnimTimer >= 1000) {
            entity.workAnimTimer = 0;
            entity.actionAnimFrame = 1;
            entity.workingStatIndex = 5;
            GameSimulation.office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.SMALL);
            entity.statBubbleValue = 1;
        }
    }

    private static void tickDeskActionAnim(int officeEntityIndex, OfficeEntity entity, int deskRosterId) {
        if (entity.actionAnimFrame <= 0) {
            return;
        }
        entity.actionAnimFrame = entity.actionAnimFrame + 1;
        if (GameSimulation.office.staffActionAnimIs(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.MEGA)) {
            GameSimulation.devProject.trainingChairStatActive[entity.workingStatIndex] = 1;
            if (entity.actionAnimFrame >= 25 && entity.actionAnimFrame <= 75) {
                int bubbleApplyWeight = GameSimulation.calcStaffWorkingStatWeight(deskRosterId, entity.workingStatIndex);
                if (GameSimulation.office.staffSlotCount == 4) {
                    bubbleApplyWeight += 10;
                }
                if (entity.statBubbleValue <= 2) {
                    bubbleApplyWeight += 30;
                } else if (entity.statBubbleValue <= 5) {
                    bubbleApplyWeight += 15;
                }
                int bubbleApplyRoll = GameSimulation.randomInt(100);
                if (bubbleApplyWeight <= 20) {
                    if (bubbleApplyRoll < (bubbleApplyWeight / 5) + 5) {
                        entity.statBubbleValue = entity.statBubbleValue + 1;
                    }
                } else if (bubbleApplyWeight <= 45) {
                    if (bubbleApplyRoll < (((bubbleApplyWeight - 20) * 6) / 25) + 10) {
                        entity.statBubbleValue = entity.statBubbleValue + 1;
                    }
                } else if (bubbleApplyWeight <= 100) {
                    if (bubbleApplyRoll < (((bubbleApplyWeight - 45) * 7) / 55) + 16) {
                        entity.statBubbleValue = entity.statBubbleValue + 1;
                    }
                } else if (bubbleApplyWeight <= 150) {
                    if (bubbleApplyRoll < (((bubbleApplyWeight - 100) * 6) / 50) + 23) {
                        entity.statBubbleValue = entity.statBubbleValue + 1;
                    }
                } else if (bubbleApplyWeight <= 230) {
                    if (bubbleApplyRoll < (((bubbleApplyWeight - 150) * 10) / 80) + 29) {
                        entity.statBubbleValue = entity.statBubbleValue + 1;
                    }
                } else if (bubbleApplyRoll < 40) {
                    entity.statBubbleValue = entity.statBubbleValue + 1;
                }
                if (entity.statBubbleValue > 50) {
                    entity.statBubbleValue = 50;
                }
            }
        }
        if ((GameSimulation.office.staffActionAnimIsSmallOrMedium(officeEntityIndex) && entity.actionAnimFrame == 15)
                || (GameSimulation.office.staffActionAnimIs(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.MEGA) && entity.actionAnimFrame == 105)) {
            GameSimulation.flushStaffDevBubble(officeEntityIndex, 0);
        }
        if ((GameSimulation.office.staffActionAnimIsSmallOrMedium(officeEntityIndex) && entity.actionAnimFrame > 25)
                || (GameSimulation.office.staffActionAnimIs(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.MEGA) && entity.actionAnimFrame > 110)) {
            if (GameSimulation.office.staffActionAnimIs(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.MEGA)) {
                if (entity.workingStatIndex <= 3) {
                    if (GameSimulation.randomInt(2) == 0) {
                        GameSimulation.startOfficeEntityAction(officeEntityIndex, 40, 40, 0, 1);
                    } else {
                        GameSimulation.startOfficeEntityAction(officeEntityIndex, 42, 40, 0, 1);
                    }
                }
                entity.actionCooldownTick = 40;
            }
            GameSimulation.flushStaffDevBubble(officeEntityIndex, 1);
            if (GameSimulation.devProject.isSequel()) {
                if (GameSimulation.staffDevStats.stats.creativity == 30) {
                    GameSimulation.startOfficeEntityAction(officeEntityIndex, 41, 40, 0, 1);
                }
                if (GameSimulation.staffDevStats.stats.creativity == 20) {
                    GameSimulation.startOfficeEntityAction(officeEntityIndex, 41, 40, 0, 1);
                }
                if (GameSimulation.staffDevStats.stats.creativity == 3) {
                    GameSimulation.startOfficeEntityAction(officeEntityIndex, GameSimulation.randomInt(2) + 38, 40, 0, 1);
                    entity.actionCooldownTick = 40;
                }
            }
            if (GameSimulation.devProject.isGame() && GameSimulation.devProject.progress > 0 && GameSimulation.tutorialMilestones.devProgressStarted == 0) {
                GameSimulation.tutorialMilestones.devProgressStarted = 1;
                GameSimulation.events.enqueueGameEvent(DeferredGameEventKind.RANDOM_MILESTONE_DIALOG, 11, 0);
            }
        }
    }

    private static int updateDeskWorkStride(int officeEntityIndex, OfficeEntity entity, boolean deskWorkTickHandled) {
        if (!deskWorkTickHandled) {
            return 0;
        }
        entity.walkStridePhase = entity.walkStridePhase + 1;
        if (GameSimulation.office.staffActionAnimIsSmallOrMedium(officeEntityIndex)) {
            if (entity.walkStridePhase >= 10) {
                entity.walkStridePhase = 0;
            }
            return entity.walkStridePhase / 5;
        }
        if (entity.statBubbleValue < 20) {
            if (entity.walkStridePhase >= 4) {
                entity.walkStridePhase = 0;
            }
            return entity.walkStridePhase / 2;
        }
        if (entity.walkStridePhase >= 2) {
            entity.walkStridePhase = 0;
        }
        return entity.walkStridePhase;
    }

    private static void updateDeskBodySprite(int officeEntityIndex, OfficeEntity entity, OfficeSpriteSlot bodySprite, int workStrideFrameIndex) {
        OfficeEntity socialGuestEntity = null;
        if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.SOCIAL_VISIT_HOST)) {
            StaffMember guestStaff = GameSimulation.office.staffMembers[entity.socialVisitTargetRosterId];
            socialGuestEntity = GameSimulation.office.officeEntities[guestStaff.officeEntityIndex];
        }
        if (entity.facingDeg == 0) {
            updateDeskBodySpriteFacing0(officeEntityIndex, entity, bodySprite, workStrideFrameIndex, socialGuestEntity);
        } else if (entity.facingDeg == 180) {
            updateDeskBodySpriteFacing180(officeEntityIndex, entity, bodySprite, workStrideFrameIndex, socialGuestEntity);
        } else if (entity.facingDeg == 270) {
            updateDeskBodySpriteFacing270(officeEntityIndex, entity, bodySprite, socialGuestEntity);
        }
    }

    private static void updateDeskBodySpriteFacing0(int officeEntityIndex, OfficeEntity entity, OfficeSpriteSlot bodySprite, int workStrideFrameIndex, OfficeEntity socialGuestEntity) {
        if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.DESK_FIDGET_A) && entity.idleAnimTick >= 10 && entity.idleAnimTick <= 40) {
            bodySprite.bodyFrameIndex = 24;
            bodySprite.flipFlag = 36;
        } else if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.DESK_FIDGET_B)) {
            if (entity.idleAnimTick <= 15) {
                bodySprite.bodyFrameIndex = 22;
            } else if (entity.idleAnimTick <= 30) {
                bodySprite.bodyFrameIndex = 20;
            } else if (entity.idleAnimTick <= 45) {
                bodySprite.bodyFrameIndex = 23;
            }
        } else if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.SOCIAL_VISIT_HOST)) {
            if (GameSimulation.calcWalkAngleDeg(entity.walkPosX, entity.walkPosY, socialGuestEntity.walkPosX, socialGuestEntity.walkPosY) < 180) {
                bodySprite.bodyFrameIndex = 23;
            } else {
                bodySprite.bodyFrameIndex = 22;
            }
            bodySprite.flipFlag = 40;
        } else {
            bodySprite.bodyFrameIndex = workStrideFrameIndex + 20;
            bodySprite.flipFlag = 40;
        }
    }

    private static void updateDeskBodySpriteFacing180(int officeEntityIndex, OfficeEntity entity, OfficeSpriteSlot bodySprite, int workStrideFrameIndex, OfficeEntity socialGuestEntity) {
        if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.DESK_FIDGET_A) && entity.idleAnimTick >= 10 && entity.idleAnimTick <= 40) {
            bodySprite.bodyFrameIndex = 29;
            bodySprite.flipFlag = 36;
        } else if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.DESK_FIDGET_B)) {
            if (entity.idleAnimTick <= 15) {
                bodySprite.bodyFrameIndex = 27;
            } else if (entity.idleAnimTick <= 30) {
                bodySprite.bodyFrameIndex = 25;
            } else if (entity.idleAnimTick <= 45) {
                bodySprite.bodyFrameIndex = 28;
            }
        } else if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.SOCIAL_VISIT_HOST)) {
            if (GameSimulation.calcWalkAngleDeg(entity.walkPosX, entity.walkPosY, socialGuestEntity.walkPosX, socialGuestEntity.walkPosY) < 180) {
                bodySprite.bodyFrameIndex = 28;
            } else {
                bodySprite.bodyFrameIndex = 27;
            }
            bodySprite.flipFlag = 36;
        } else {
            bodySprite.bodyFrameIndex = workStrideFrameIndex + 25;
            bodySprite.flipFlag = 36;
        }
    }

    private static void updateDeskBodySpriteFacing270(int officeEntityIndex, OfficeEntity entity, OfficeSpriteSlot bodySprite, OfficeEntity socialGuestEntity) {
        if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.SOCIAL_VISIT_HOST)) {
            if (GameSimulation.calcWalkAngleDeg(entity.walkPosX, entity.walkPosY, socialGuestEntity.walkPosX, socialGuestEntity.walkPosY) > 180) {
                bodySprite.bodyFrameIndex = 32;
            } else {
                bodySprite.bodyFrameIndex = 33;
            }
            bodySprite.flipFlag = 36;
        } else {
            bodySprite.bodyFrameIndex = 30;
            bodySprite.flipFlag = 30;
        }
    }

    private static void tickMidFloor(int officeEntityIndex, OfficeEntity entity, OfficeSpriteSlot bodySprite) {
        GameSimulation.onStaffArrivedAtTarget(officeEntityIndex);
        entity.walkPosX = entity.walkTargetX;
        entity.walkPosY = entity.walkTargetY;
        if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE)) {
            if (GameSimulation.sprites.officeSizeTier == 2) {
                entity.facingDeg = 90;
                bodySprite.bodyFrameIndex = ((GameSimulation.clock.animTick / 8) % 2) + 0;
            } else {
                entity.facingDeg = 180;
                bodySprite.bodyFrameIndex = ((GameSimulation.clock.animTick / 8) % 2) + 12;
            }
        }
        if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE) && GameSimulation.office.entityBehaviorIs(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.BOOTH_MID_FLOOR)) {
            GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.BOOTH_PRESENT_A);
            entity.idleAnimTick = 0;
        }
        if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE) && GameSimulation.office.entityBehaviorIs(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.BOOTH_PRESENT)) {
            GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.BOOTH_PRESENT_B);
            entity.idleAnimTick = 0;
        }
        if (GameSimulation.office.staffIdleIs(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.NONE) && GameSimulation.office.entityBehaviorIs(officeEntityIndex, OfficeRuntimeState.OfficeEntityBehaviorState.BOOTH_TRAINING)) {
            GameSimulation.office.setStaffIdle(officeEntityIndex, OfficeRuntimeState.StaffIdleAnimKind.BOOTH_PRESENT_C);
            entity.idleAnimTick = 0;
        }
    }
}
