package game;

/** Walk-graph next-hop routing for office size tier 2. */
final class StaffArrivalRoutingTier2 {

    private StaffArrivalRoutingTier2() {
    }

    static void applyNextHop(int entityIndex, OfficeEntity entity, int walkTargetNodeId) {
        switch (entity.deskSlot) {
        case OfficeSpriteState.OFFICE_WALK_NODE_DESK_0:
            if (walkTargetNodeId == OfficeSpriteState.OFFICE_WALK_NODE_DESK_0) {
                entity.deskSlot = walkTargetNodeId;
            } else {
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_59;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_WP_50:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_50;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_57;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_WP_51:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_8:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_51;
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
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_58;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_60;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_7:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_8:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_64;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_63;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_52;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_56;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_62;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_8:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_61;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_52;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_60;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_63;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_62;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_MEETING_33:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_64;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_MEETING_31:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_58;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_60;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_7:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_8:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_64;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_52;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_56;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_60;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_8:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_61;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_52;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_63;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_56;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_DESK_7:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_WP_54:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_8:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_54;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_55;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_DESK_8:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_WP_53:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_53;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_54;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_57;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_0:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_58;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_63;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
        case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
            entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_61;
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_66;
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_50:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_51;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_57;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_51:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_62;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_50;
                break;
            default:
                if (walkTargetNodeId >= 30 && walkTargetNodeId <= 49) {
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_50;
                } else {
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_52;
                }
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_52:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_0:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_56;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_60;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_61;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_66;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                if (entity.roleType == 0) {
                    GameSimulation.startOfficeEntityAction(entityIndex, GameSimulation.randomInt(4) + 17, 40, 1, 0);
                }
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN;
                break;
            default:
                if (walkTargetNodeId >= 30 && walkTargetNodeId <= 49) {
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_56;
                } else if (walkTargetNodeId >= 7 && walkTargetNodeId <= 8) {
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_53;
                } else {
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_51;
                }
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_53:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_8:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_61;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_52;
                break;
            default:
                if (walkTargetNodeId > OfficeSpriteState.OFFICE_WALK_NODE_DESK_0 && walkTargetNodeId <= 5) {
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_52;
                } else {
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_54;
                }
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_54:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_7:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_8:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_53;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_55;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_55:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_7:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_64;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_8:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN:
            case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_54;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_56;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_56:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_60;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_0:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_58;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_57;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_7:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_8:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_55;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_52;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_57:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_63;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_0:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_58;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_50;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_56;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_58:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_0:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_59;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_57;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_60;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_56;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_59:
            if (walkTargetNodeId == OfficeSpriteState.OFFICE_WALK_NODE_DESK_0) {
                entity.deskSlot = walkTargetNodeId;
            } else {
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_58;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_60:
            if (walkTargetNodeId >= 3 && walkTargetNodeId <= 6) {
                entity.deskSlot = walkTargetNodeId;
            } else {
                switch (walkTargetNodeId) {
                case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_62;
                    break;
                case OfficeSpriteState.OFFICE_WALK_NODE_DESK_8:
                case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
                case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN:
                case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_52;
                    break;
                case OfficeSpriteState.OFFICE_WALK_NODE_DESK_0:
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_58;
                    break;
                case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_63;
                    break;
                case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
                case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_61;
                    break;
                default:
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_56;
                    break;
                }
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_61:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_7:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_8:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_53;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_60;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_52;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_62:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_51;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_61;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_52;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_63:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_MID_FLOOR:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_1:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_2:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_57;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_4:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_6:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_A:
            case OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_B:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_60;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_56;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_64:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_3:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_5:
                entity.deskSlot = walkTargetNodeId;
                break;
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_7:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_8:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_55;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_56;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_65:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_7:
            case OfficeSpriteState.OFFICE_WALK_NODE_DESK_8:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_55;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_64;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_WP_66:
            switch (walkTargetNodeId) {
            case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
                entity.deskSlot = walkTargetNodeId;
                break;
            default:
                entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_52;
                break;
            }
            break;
        case OfficeSpriteState.OFFICE_WALK_NODE_STAFF_SPAWN:
            if (walkTargetNodeId != OfficeSpriteState.OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN) {
                switch (walkTargetNodeId) {
                case OfficeSpriteState.OFFICE_WALK_NODE_BEFORE_RECEPTION:
                case OfficeSpriteState.OFFICE_WALK_NODE_WP_66:
                    if (entity.roleType == 0) {
                        GameSimulation.startOfficeEntityAction(entityIndex, 0, 40, 1, 0);
                    }
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_66;
                    break;
                default:
                    if (entity.roleType == 0) {
                        GameSimulation.startOfficeEntityAction(entityIndex, 0, 40, 1, 0);
                    }
                    entity.deskSlot = OfficeSpriteState.OFFICE_WALK_NODE_WP_52;
                    break;
                }
            }
            break;
        default:
            break;
        }
    }
}
