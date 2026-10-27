package game;

/** Walk-graph next-hop routing for office size tier 1. */
final class StaffArrivalRoutingTier1 {

    private StaffArrivalRoutingTier1() {
    }

    static void applyNextHop(int entityIndex, OfficeEntity entity, int walkTargetNodeId) {
        switch (entity.deskSlot) {
        case OfficeSpriteState.OFFICE_WALK_NODE_DESK_0:
            if (walkTargetNodeId == OfficeSpriteState.OFFICE_WALK_NODE_DESK_0) {
                entity.deskSlot = walkTargetNodeId;
            } else {
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_55;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
                entity.deskSlot = walkTargetNodeId;
                break;
            default:
                if (walkTargetNodeId < OfficeSpriteState.OFFICE_WALK_NODE_DESK_3
                        || walkTargetNodeId > OfficeSpriteState.OFFICE_WALK_NODE_DESK_6) {
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_54;
                } else {
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_53;
                }
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_MEETING_33:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_0:
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_54;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_50;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_0:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_57;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_60;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_0:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_60;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_56;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_0:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_57;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_60;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_58;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_0:
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_60;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_51;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_DESK_8:
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_53;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_54;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
        case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_51;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_58;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_66;
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_50:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_0:
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_54;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                if (entity.roleType == 0) {
                    GameSimulation.startOfficeEntityAction(entityIndex, GameSimulation.randomInt(4) + 17, 40, 1, 0);
                }
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_66;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_58;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_51:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_60;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_0:
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_58;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_50;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_52:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_60;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_53;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_53:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_57;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_54;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_54:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_0:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_55;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_53;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_50;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_61;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_55:
            if (walkTargetNodeId == OfficeSpriteState.OFFICE_WALK_NODE_DESK_0) {
                entity.deskSlot = walkTargetNodeId;
            } else {
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_54;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_56:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_60;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_58;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_58;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_57:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_60;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_53;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_58:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_0:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_61;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_66;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_50;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_51;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_56;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_59:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_0:
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_61;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_50;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_60:
            if (walkTargetNodeId >= 3 && walkTargetNodeId <= 6) {
                entity.deskSlot = walkTargetNodeId;
            } else if (walkTargetNodeId == OfficeSpriteState.OFFICE_WALK_NODE_DESK_0
                    || walkTargetNodeId == OfficeSpriteState.OFFICE_WALK_NODE_DESK_1
                    || walkTargetNodeId == OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR) {
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_57;
            } else {
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_51;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_61:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_50;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_58;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_54;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_66:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                entity.deskSlot = walkTargetNodeId;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_50;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
            if (walkTargetNodeId != OfficeSpriteState.OFFICE_WALK_NODE_DESK_7
                    && walkTargetNodeId != OfficeSpriteState.OFFICE_WALK_NODE_DESK_8
                    && walkTargetNodeId != OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B
                    && walkTargetNodeId != OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN) {
                switch (walkTargetNodeId) {
                case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
                    if (entity.roleType == 0) {
                        GameSimulation.startOfficeEntityAction(entityIndex, 0, 40, 1, 0);
                    }
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_66;
                    break;
                case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
                case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
                case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
                case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
                case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
                    if (entity.roleType == 0) {
                        GameSimulation.startOfficeEntityAction(entityIndex, 0, 40, 1, 0);
                    }
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_58;
                    break;
                default:
                    if (entity.roleType == 0) {
                        GameSimulation.startOfficeEntityAction(entityIndex, 0, 40, 1, 0);
                    }
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_50;
                    break;
                }
            }
            break;
        default:
            break;
        }
    }
}
