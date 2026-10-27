package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import kui.IkarBitmap;

/** Office sprite pool, prop layers, desk layout crops, and walk-graph node ids. */
public final class OfficeSpriteState {

    public int spritePoolHighWater;

    public int spritePoolDirty;

    public int officeSpriteDepthSortDirty;

    public int lastAllocatedSpriteSlot;

    public int officePropSpriteCount;

    public int officeSizeTier;

    public int furnitureCropRow;

    public int seatedBodyCropRow;

    public int walkingBodyCropRow;

    public final OfficeSpriteLayer officeSpriteLayer = new OfficeSpriteLayer();

    public int[] officePropSpriteSlotIds = new int[64];

    public final Vec2[][] deskSlotBaseCoords = {
            new Vec2[]{new Vec2(46, 68), new Vec2(113, 92), new Vec2(77, 110), new Vec2(129, 100), new Vec2(93, 118), new Vec2(1450, 108), new Vec2(1090, 126), new Vec2(1610, 116), new Vec2(1250, 134)},
            new Vec2[]{new Vec2(82, 45), new Vec2(121, 82), new Vec2(85, 100), new Vec2(137, 90), new Vec2(101, 108), new Vec2(199, 121), new Vec2(163, 139), new Vec2(1610, 1160), new Vec2(1250, 1340)},
            new Vec2[]{new Vec2(113, 36), new Vec2(53, 62), new Vec2(17, 80), new Vec2(69, 70), new Vec2(33, 88), new Vec2(145, 108), new Vec2(109, 126), new Vec2(161, 116), new Vec2(125, 134)},
    };

    public final FurnitureCropPreset[] furnitureCropPresets = {
            new FurnitureCropPreset(56, 0, 30, 27, 26, 9, -7, 11, -7, 38, 32, 11, 6, 11, 0, 11, 12),
            new FurnitureCropPreset(0, 0, 28, 28, 23, 9, -4, 11, -9, 34, 38, 4, 5, 0, 0, 11, 12),
            new FurnitureCropPreset(28, 0, 28, 28, 23, 9, -4, 11, -9, 34, 38, 4, 5, 0, 0, 11, 12),
    };

    public final SeatedBodyCropPreset[] seatedBodyCropPresets = {
            new SeatedBodyCropPreset(0, 50, 46, 50, 50, 0, 0, 0, 0, 0, 0, 37, 30, 0),
            new SeatedBodyCropPreset(46, 48, 48, 46, 48, 0, 0, 0, 0, 0, 0, 39, 34, 0),
            new SeatedBodyCropPreset(94, 50, 49, 50, 50, 0, 0, 0, 0, 0, 0, 39, 34, 0),
    };

    public final WalkingBodyCropPreset[] walkingBodyCropPresets = {
            new WalkingBodyCropPreset(0, 14, 27, 15, 9, 15, 5, 4, 35, -7, 4, -10, 29, 11),
            new WalkingBodyCropPreset(27, 19, 25, 17, 12, 16, 7, 2, 37, -6, 1, -7, 29, 12),
            new WalkingBodyCropPreset(52, 21, 27, 20, 16, 20, 5, 2, 35, -6, 1, -7, 29, 12),
    };

    public final int[] walkStrideFrameLut = {0, 2, 0, 3};

    public IkarBitmap[] officeSpriteSheets = new IkarBitmap[3];

    public IkarBitmap[] faceSpriteTextures = null;

    public IkarBitmap[] bodySpriteTextures = new IkarBitmap[26];

    public IkarBitmap[] hardSpriteTextures = new IkarBitmap[29];

    public static final int[] DESK_SLOT_DEFAULT_FACING = {2, 1, 1, 0, 0, 1, 1, 0, 0};

    public static final int OFFICE_BODY_TEXTURE_ID_OFFSET = 5;

    public static final int REBUILD_OFFICE_RELOCATE_STAFF = 1;

    public static final int OFFICE_WALK_NODE_DESK_0 = 0;
    public static final int OFFICE_WALK_NODE_DESK_1 = 1;
    public static final int OFFICE_WALK_NODE_DESK_2 = 2;
    public static final int OFFICE_WALK_NODE_DESK_3 = 3;
    public static final int OFFICE_WALK_NODE_DESK_4 = 4;
    public static final int OFFICE_WALK_NODE_DESK_5 = 5;
    public static final int OFFICE_WALK_NODE_DESK_6 = 6;
    public static final int OFFICE_WALK_NODE_DESK_7 = 7;
    public static final int OFFICE_WALK_NODE_DESK_8 = 8;
    public static final int OFFICE_WALK_NODE_MID_FLOOR = 10;
    public static final int OFFICE_WALK_NODE_BOOTH_A = 11;
    public static final int OFFICE_WALK_NODE_BOOTH_B = 12;
    public static final int OFFICE_WALK_NODE_BEFORE_RECEPTION = 15;
    public static final int OFFICE_WALK_NODE_MEETING_30 = 30;
    public static final int OFFICE_WALK_NODE_MEETING_31 = 31;
    public static final int OFFICE_WALK_NODE_MEETING_32 = 32;
    public static final int OFFICE_WALK_NODE_MEETING_33 = 33;
    public static final int OFFICE_WALK_NODE_INTERIOR_MAX = 49;
    public static final int OFFICE_WALK_NODE_WP_50 = 50;
    public static final int OFFICE_WALK_NODE_WP_51 = 51;
    public static final int OFFICE_WALK_NODE_WP_52 = 52;
    public static final int OFFICE_WALK_NODE_WP_53 = 53;
    public static final int OFFICE_WALK_NODE_WP_54 = 54;
    public static final int OFFICE_WALK_NODE_WP_55 = 55;
    public static final int OFFICE_WALK_NODE_WP_56 = 56;
    public static final int OFFICE_WALK_NODE_WP_57 = 57;
    public static final int OFFICE_WALK_NODE_WP_58 = 58;
    public static final int OFFICE_WALK_NODE_WP_59 = 59;
    public static final int OFFICE_WALK_NODE_WP_60 = 60;
    public static final int OFFICE_WALK_NODE_WP_61 = 61;
    public static final int OFFICE_WALK_NODE_WP_62 = 62;
    public static final int OFFICE_WALK_NODE_WP_63 = 63;
    public static final int OFFICE_WALK_NODE_WP_64 = 64;
    public static final int OFFICE_WALK_NODE_WP_65 = 65;
    public static final int OFFICE_WALK_NODE_WP_66 = 66;
    public static final int OFFICE_WALK_NODE_STAFF_SPAWN = 100;
    public static final int OFFICE_WALK_NODE_BOOTH_STAFF_SPAWN = 101;

    public static final int STAFF_BODY_SPRITE_IkarBOT = 32;

    public static final int STAFF_BODY_SPRITE_CHIMPAN = 33;

    public static final int STAFF_BODY_SPRITE_GRIZZLY = 40;

    public static final int STAFF_BODY_SPRITE_MISTER_X = 41;

    public static final int FACE_TEXTURE_SLOT_GRIZZLY = 34;

    public static final int BOOTH_VISITOR_BODY_TEXTURE_INDEX = 25;

    public void readSpritePoolFromSave(DataInputStream in) throws IOException {
        spritePoolHighWater = in.readInt();
        for (int spriteSlotIndex = 0; spriteSlotIndex < spritePoolHighWater; spriteSlotIndex++) {
            OfficeSpriteSlot sprite = officeSpriteLayer.sprites[spriteSlotIndex];
            sprite.inUse = in.readInt();
            if (sprite.inUse != 0) {
                sprite.readSavePayload(in, officeSpriteLayer.depthSortOrder, spriteSlotIndex);
            }
        }
    }

    public void writeSpritePoolToSave(DataOutputStream out) throws IOException {
        out.writeInt(spritePoolHighWater);
        for (int spriteSlotIndex = 0; spriteSlotIndex < spritePoolHighWater; spriteSlotIndex++) {
            OfficeSpriteSlot sprite = officeSpriteLayer.sprites[spriteSlotIndex];
            out.writeInt(sprite.inUse);
            if (sprite.inUse != 0) {
                sprite.writeSavePayload(out, officeSpriteLayer.depthSortOrder[spriteSlotIndex]);
            }
        }
    }

    public void readOfficePropSpritesFromSave(DataInputStream in) throws IOException {
        officePropSpriteCount = in.readInt();
        for (int officePropIndex = 0; officePropIndex < officePropSpriteCount; officePropIndex++) {
            officePropSpriteSlotIds[officePropIndex] = in.readInt();
        }
    }

    public void writeOfficePropSpritesToSave(DataOutputStream out) throws IOException {
        out.writeInt(officePropSpriteCount);
        for (int officePropIndex = 0; officePropIndex < officePropSpriteCount; officePropIndex++) {
            out.writeInt(officePropSpriteSlotIds[officePropIndex]);
        }
    }

    int allocateSpriteSlot(int imageId, int screenX, int screenY, int srcX, int srcY, int drawWidth, int drawHeight, int flipFlag) {
        lastAllocatedSpriteSlot = -1;
        int freeSlotScanIndex = 0;
        while (true) {
            if (freeSlotScanIndex >= officeSpriteLayer.sprites.length) {
                break;
            }
            if (officeSpriteLayer.sprites[freeSlotScanIndex].inUse == 0) {
                lastAllocatedSpriteSlot = freeSlotScanIndex;
                break;
            }
            freeSlotScanIndex++;
        }
        int allocatedSlotIndex = lastAllocatedSpriteSlot;
        if (lastAllocatedSpriteSlot >= 0 && imageId >= 0) {
            OfficeSpriteSlot allocatedSprite = officeSpriteLayer.sprites[lastAllocatedSpriteSlot];
            allocatedSprite.imageId = imageId;
            allocatedSprite.inUse = 1;
            allocatedSprite.faceVisible = 1;
            allocatedSprite.screenX = screenX;
            allocatedSprite.screenY = screenY;
            allocatedSprite.srcX = srcX;
            allocatedSprite.srcY = srcY;
            allocatedSprite.width = drawWidth;
            allocatedSprite.height = drawHeight;
            allocatedSprite.walkOffsetX = 0;
            allocatedSprite.walkOffsetY = 0;
            allocatedSprite.flipFlag = flipFlag;
            if (lastAllocatedSpriteSlot + 1 > spritePoolHighWater) {
                spritePoolHighWater = lastAllocatedSpriteSlot + 1;
            }
        }
        spritePoolDirty = 1;
        return allocatedSlotIndex;
    }

    void layoutFurnitureSprites(int officeSizeTierParam, int furnitureCropRowParam) {
        FurnitureCropPreset furnitureCrop = furnitureCropPresets[furnitureCropRowParam];
        for (int deskSlotIndex = 1; deskSlotIndex < 9; deskSlotIndex++) {
            int deskFacing = DESK_SLOT_DEFAULT_FACING[deskSlotIndex];
            int chairSpriteSlot = GameSimulation.office.deskSlots[deskSlotIndex].chairSpriteSlot;
            OfficeSpriteSlot chairSprite = officeSpriteLayer.sprites[chairSpriteSlot];
            chairSprite.screenX = deskSlotBaseCoords[officeSizeTierParam][deskSlotIndex].x + furnitureCrop.offsetXForFacing(deskFacing);
            chairSprite.screenY = deskSlotBaseCoords[officeSizeTierParam][deskSlotIndex].y + furnitureCrop.offsetYForFacing(deskFacing);
            chairSprite.flipFlag = furnitureCrop.flipFlagForFacing(deskFacing);
            chairSprite.srcX = furnitureCrop.srcX;
            chairSprite.srcY = furnitureCrop.srcYForFacing(deskFacing);
            chairSprite.height = furnitureCrop.heightForFacing(deskFacing);
            chairSprite.width = furnitureCrop.width;
        }
    }

    void layoutSeatedStaffSprites(int officeSizeTierParam, int seatedCropRow) {
        SeatedBodyCropPreset seatedCrop = seatedBodyCropPresets[seatedCropRow];
        for (int deskSlotIndex = 1; deskSlotIndex < 9; deskSlotIndex++) {
            int deskFacing = DESK_SLOT_DEFAULT_FACING[deskSlotIndex];
            int seatedBodySlot = GameSimulation.office.deskSlots[deskSlotIndex].seatedBodySpriteSlot;
            OfficeSpriteSlot seatedBodySprite = officeSpriteLayer.sprites[seatedBodySlot];
            Vec2 deskBase = deskSlotBaseCoords[officeSizeTierParam][deskSlotIndex];
            seatedCrop.layoutSprite(seatedBodySprite, deskBase.x, deskBase.y, deskFacing, officeSizeTierParam);
        }
    }

    void layoutWalkingStaffSprites(int officeSizeTierParam, int walkingCropRow) {
        WalkingBodyCropPreset walkingCrop = walkingBodyCropPresets[walkingCropRow];
        for (int deskSlotIndex = 0; deskSlotIndex < 9; deskSlotIndex++) {
            int deskFacing = DESK_SLOT_DEFAULT_FACING[deskSlotIndex];
            int walkingBodySlot = GameSimulation.office.deskSlots[deskSlotIndex].walkingBodySpriteSlot;
            int walkingFaceSlot = GameSimulation.office.deskSlots[deskSlotIndex].walkingFaceSpriteSlot;
            OfficeSpriteSlot walkingBodySprite = officeSpriteLayer.sprites[walkingBodySlot];
            OfficeSpriteSlot walkingFaceSprite = officeSpriteLayer.sprites[walkingFaceSlot];
            Vec2 deskBase = deskSlotBaseCoords[officeSizeTierParam][deskSlotIndex];
            walkingCrop.layoutSprites(walkingBodySprite, walkingFaceSprite, deskBase.x, deskBase.y, deskFacing);
        }
    }
}
