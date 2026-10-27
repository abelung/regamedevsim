package game;

import kui.IkarCanvas;

/** Staff portrait body/face blit with per-pose alignment offsets. */
final class StaffPortraitSpriteDrawer {
    private StaffPortraitSpriteDrawer() {}

    static void draw(GameSimulation sim, IkarCanvas canvas, int x, int y, int bodySpriteId, int faceSpriteId, int poseFrameIndex, int galleryOverlayFlag) {
        boolean isVisitorBodyPreset = faceSpriteId == OfficeSpriteState.BOOTH_VISITOR_BODY_TEXTURE_INDEX;
        if (GameSimulation.staffGallery.animEnabled == 1 && galleryOverlayFlag == 1) {
            if ((!isVisitorBodyPreset || poseFrameIndex < 16) && !(GameSimulation.staffGallery.presetTable[poseFrameIndex][BodyFacePresetField.GALLERY_BADGE_OFFSET_X.id] == 0 && GameSimulation.staffGallery.presetTable[poseFrameIndex][BodyFacePresetField.GALLERY_BADGE_OFFSET_Y.id] == 0)) {
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, x + GameSimulation.staffGallery.presetTable[poseFrameIndex][BodyFacePresetField.GALLERY_BADGE_OFFSET_X.id], y + GameSimulation.staffGallery.presetTable[poseFrameIndex][BodyFacePresetField.GALLERY_BADGE_OFFSET_Y.id], 101, 0, 14, 4);
            } else if (isVisitorBodyPreset && poseFrameIndex >= 16 && BoothState.VISITOR_PORTRAIT_PRESETS.length > poseFrameIndex - 16 && BoothState.VISITOR_PORTRAIT_PRESETS[poseFrameIndex - 16].hasGalleryBadge()) {
                BodyFacePreset visitorPreset = BoothState.VISITOR_PORTRAIT_PRESETS[poseFrameIndex - 16];
                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, x + visitorPreset.galleryBadgeOffsetX, y + visitorPreset.galleryBadgeOffsetY, 101, 0, 14, 4);
            }
        }
        int faceOffsetX = 0;
        int faceOffsetY = 0;
        if (bodySpriteId == OfficeSpriteState.STAFF_BODY_SPRITE_IkarBOT) {
            if (poseFrameIndex >= 0 && poseFrameIndex <= 7) {
                faceOffsetX = -1;
            }
            if (poseFrameIndex >= 8 && poseFrameIndex <= 15) {
                faceOffsetX = 1;
            }
            if (poseFrameIndex >= 0 && poseFrameIndex <= 15) {
                faceOffsetY = 1;
            }
            if (poseFrameIndex >= 25 && poseFrameIndex <= 31) {
                faceOffsetY = 1;
            }
            if (poseFrameIndex == 16 || poseFrameIndex == 17) {
                faceOffsetX = 1;
                faceOffsetY = 1;
            }
            if (poseFrameIndex == 18) {
                faceOffsetX = 1;
            }
            if (poseFrameIndex == 19) {
                faceOffsetX = 1;
                faceOffsetY -= 5;
            }
            if (poseFrameIndex == 22 || poseFrameIndex == 37) {
                faceOffsetX = 1;
            }
            if (poseFrameIndex == 28 || poseFrameIndex == 36) {
                faceOffsetX = -1;
            }
            if (poseFrameIndex == 30 || poseFrameIndex == 32 || poseFrameIndex == 33) {
                faceOffsetY = 2;
            }
            if (poseFrameIndex >= 34 && poseFrameIndex <= 37) {
                faceOffsetY = 1;
            }
            if (poseFrameIndex == 34) {
                faceOffsetX = 2;
            }
            if (poseFrameIndex == 24) {
                faceOffsetX = -1;
            }
        }
        if (bodySpriteId == OfficeSpriteState.STAFF_BODY_SPRITE_CHIMPAN) {
            if (poseFrameIndex >= 0 && poseFrameIndex <= 15) {
                faceOffsetY = 4;
            }
            if (poseFrameIndex >= 16 && poseFrameIndex <= 17) {
                faceOffsetY = 4;
            }
            if (poseFrameIndex >= 20 && poseFrameIndex <= 24) {
                faceOffsetY = 1;
            }
            if (poseFrameIndex == 18) {
                faceOffsetX = 1;
                faceOffsetY = 4;
            }
            if (poseFrameIndex == 24) {
                faceOffsetX = -1;
            }
            if (poseFrameIndex >= 25 && poseFrameIndex <= 28) {
                faceOffsetX = -1;
                faceOffsetY = 1;
            }
            if (poseFrameIndex == 29) {
                faceOffsetX = 0;
                faceOffsetY = 1;
            }
            if (poseFrameIndex == 30 || poseFrameIndex == 32 || poseFrameIndex == 33) {
                faceOffsetY = 1;
            }
            if (poseFrameIndex == 31) {
                faceOffsetX = 1;
                faceOffsetY = 1;
            }
            if (poseFrameIndex >= 34 && poseFrameIndex <= 41) {
                faceOffsetY = 4;
            }
        }
        int resolvedFaceOffsetY;
        int resolvedFaceOffsetX;
        int resolvedFaceTexIndex;
        if (bodySpriteId == OfficeSpriteState.STAFF_BODY_SPRITE_GRIZZLY) {
            if (poseFrameIndex >= 0 && poseFrameIndex <= 15) {
                faceOffsetY = 3;
            }
            if (poseFrameIndex >= 0 && poseFrameIndex <= 7) {
                faceOffsetX = 0;
            }
            if (poseFrameIndex >= 8 && poseFrameIndex <= 15) {
                faceOffsetX = 0;
            }
            if (poseFrameIndex >= 16 && poseFrameIndex <= 17) {
                faceOffsetY = 3;
            }
            if (poseFrameIndex == 18) {
                faceOffsetY = 2;
            }
            if (poseFrameIndex == 24) {
                faceOffsetY = 1;
            }
            if (poseFrameIndex >= 25 && poseFrameIndex <= 28) {
                faceOffsetX = -1;
                faceOffsetY = 1;
            }
            if (poseFrameIndex == 29) {
                faceOffsetX = 1;
                faceOffsetY = 1;
            }
            if (poseFrameIndex >= 30 && poseFrameIndex <= 33) {
                faceOffsetY = 1;
            }
            if (poseFrameIndex >= 34 && poseFrameIndex <= 41) {
                faceOffsetY = 3;
            }
            resolvedFaceOffsetY = faceOffsetY;
            resolvedFaceOffsetX = faceOffsetX;
            resolvedFaceTexIndex = OfficeSpriteState.FACE_TEXTURE_SLOT_GRIZZLY;
        } else {
            resolvedFaceOffsetY = faceOffsetY;
            resolvedFaceOffsetX = faceOffsetX;
            resolvedFaceTexIndex = bodySpriteId;
        }
        int faceTextureSlotIndex = resolvedFaceTexIndex == OfficeSpriteState.STAFF_BODY_SPRITE_MISTER_X ? 35 : resolvedFaceTexIndex;
        int[] bodyFacePreset = GameSimulation.staffGallery.presetTable[poseFrameIndex];
        if (poseFrameIndex < 16 && poseFrameIndex % 4 == 1) {
            int[] prevBodyFacePreset = GameSimulation.staffGallery.presetTable[poseFrameIndex - 1];
            int bodyHeight = bodyFacePreset[BodyFacePresetField.BODY_HEIGHT.id];
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.sprites.bodySpriteTextures[faceSpriteId], x + bodyFacePreset[BodyFacePresetField.BODY_DEST_OFFSET_X.id], bodyFacePreset[BodyFacePresetField.BODY_DEST_OFFSET_Y.id] + y + 1, bodyFacePreset[BodyFacePresetField.BODY_SRC_X.id], bodyFacePreset[BodyFacePresetField.BODY_SRC_Y.id], bodyFacePreset[BodyFacePresetField.BODY_WIDTH.id], bodyHeight);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.sprites.bodySpriteTextures[faceSpriteId], x + prevBodyFacePreset[BodyFacePresetField.BODY_DEST_OFFSET_X.id], bodyHeight + prevBodyFacePreset[BodyFacePresetField.BODY_DEST_OFFSET_Y.id] + y, prevBodyFacePreset[BodyFacePresetField.BODY_SRC_X.id], bodyHeight + prevBodyFacePreset[BodyFacePresetField.BODY_SRC_Y.id], prevBodyFacePreset[BodyFacePresetField.BODY_WIDTH.id], prevBodyFacePreset[BodyFacePresetField.BODY_HEIGHT.id] - bodyHeight);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.sprites.faceSpriteTextures[faceTextureSlotIndex], bodyFacePreset[BodyFacePresetField.FACE_DEST_OFFSET_X.id] + x + resolvedFaceOffsetX, bodyFacePreset[BodyFacePresetField.FACE_DEST_OFFSET_Y.id] + y + 1 + resolvedFaceOffsetY, bodyFacePreset[BodyFacePresetField.FACE_SRC_X.id], bodyFacePreset[BodyFacePresetField.FACE_SRC_Y.id], bodyFacePreset[BodyFacePresetField.FACE_WIDTH.id], bodyFacePreset[BodyFacePresetField.FACE_HEIGHT.id]);
        } else if (poseFrameIndex < 16 || !isVisitorBodyPreset) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.sprites.bodySpriteTextures[faceSpriteId], x + bodyFacePreset[BodyFacePresetField.BODY_DEST_OFFSET_X.id], y + bodyFacePreset[BodyFacePresetField.BODY_DEST_OFFSET_Y.id], bodyFacePreset[BodyFacePresetField.BODY_SRC_X.id], bodyFacePreset[BodyFacePresetField.BODY_SRC_Y.id], bodyFacePreset[BodyFacePresetField.BODY_WIDTH.id], bodyFacePreset[BodyFacePresetField.BODY_HEIGHT.id]);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.sprites.faceSpriteTextures[faceTextureSlotIndex], bodyFacePreset[BodyFacePresetField.FACE_DEST_OFFSET_X.id] + x + resolvedFaceOffsetX, bodyFacePreset[BodyFacePresetField.FACE_DEST_OFFSET_Y.id] + y + resolvedFaceOffsetY, bodyFacePreset[BodyFacePresetField.FACE_SRC_X.id], bodyFacePreset[BodyFacePresetField.FACE_SRC_Y.id], bodyFacePreset[BodyFacePresetField.FACE_WIDTH.id], bodyFacePreset[BodyFacePresetField.FACE_HEIGHT.id]);
        } else if (poseFrameIndex - 16 < BoothState.VISITOR_PORTRAIT_PRESETS.length) {
            BodyFacePreset visitorPreset = BoothState.VISITOR_PORTRAIT_PRESETS[poseFrameIndex - 16];
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.sprites.bodySpriteTextures[faceSpriteId], x + visitorPreset.bodyDestOffsetX, y + visitorPreset.bodyDestOffsetY, visitorPreset.bodySrcX, visitorPreset.bodySrcY, visitorPreset.bodyWidth, visitorPreset.bodyHeight);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.sprites.faceSpriteTextures[faceTextureSlotIndex], visitorPreset.faceDestOffsetX + x + resolvedFaceOffsetX, visitorPreset.faceDestOffsetY + y + resolvedFaceOffsetY, visitorPreset.faceSrcX, visitorPreset.faceSrcY, visitorPreset.faceWidth, visitorPreset.faceHeight);
        }
        if (GameSimulation.staffGallery.showBodyGrid == 1) {
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
            GameUiDrawUtil.drawUiText(canvas, new StringBuilder().append(poseFrameIndex).toString(), x - 1, y + 12);
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
            GameUiDrawUtil.drawUiText(canvas, new StringBuilder().append(poseFrameIndex).toString(), x + 1, y + 12);
            canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
            GameUiDrawUtil.drawUiText(canvas, new StringBuilder().append(poseFrameIndex).toString(), x, y + 12);
        }
    }
}
