package game;

import kui.IkarCanvas;
import runtime.ScratchBuffers;

/** Depth-sorted office sprite pass (walking staff, bubbles, portraits). */
final class OfficeDepthSpriteDrawer {

    private OfficeDepthSpriteDrawer() {
    }

    static void draw(IkarCanvas canvas, GameSimulation sim) {
        boolean resortDepthOrder = GameSimulation.sprites.spritePoolDirty != 0;
        if (resortDepthOrder) {
            for (int spriteSlotInitIndex = 0; spriteSlotInitIndex < GameSimulation.sprites.spritePoolHighWater; spriteSlotInitIndex++) {
                GameSimulation.sprites.officeSpriteLayer.depthSortOrder[spriteSlotInitIndex] = (short) spriteSlotInitIndex;
            }
            GameSimulation.sprites.spritePoolDirty = 0;
        }
        if (resortDepthOrder || GameSimulation.sprites.officeSpriteDepthSortDirty != 0) {
            for (int spriteSortOuterIndex = 0; spriteSortOuterIndex < GameSimulation.sprites.spritePoolHighWater; spriteSortOuterIndex++) {
                for (int spriteSortInnerIndex = spriteSortOuterIndex; spriteSortInnerIndex > 0 && GameSimulation.sprites.officeSpriteLayer.sprites[GameSimulation.sprites.officeSpriteLayer.depthSortOrder[spriteSortInnerIndex]].screenY + GameSimulation.sprites.officeSpriteLayer.sprites[GameSimulation.sprites.officeSpriteLayer.depthSortOrder[spriteSortInnerIndex]].flipFlag < GameSimulation.sprites.officeSpriteLayer.sprites[GameSimulation.sprites.officeSpriteLayer.depthSortOrder[spriteSortInnerIndex - 1]].screenY + GameSimulation.sprites.officeSpriteLayer.sprites[GameSimulation.sprites.officeSpriteLayer.depthSortOrder[spriteSortInnerIndex - 1]].flipFlag; spriteSortInnerIndex--) {
                    int spriteSortSwapTemp = GameSimulation.sprites.officeSpriteLayer.depthSortOrder[spriteSortInnerIndex - 1];
                    GameSimulation.sprites.officeSpriteLayer.depthSortOrder[spriteSortInnerIndex - 1] = GameSimulation.sprites.officeSpriteLayer.depthSortOrder[spriteSortInnerIndex];
                    GameSimulation.sprites.officeSpriteLayer.depthSortOrder[spriteSortInnerIndex] = (short) spriteSortSwapTemp;
                }
            }
            GameSimulation.sprites.officeSpriteDepthSortDirty = 0;
        }
        GameSimulation.viewport.resetUiDrawScratchCounter();
        for (int spriteDrawIndex = 0; spriteDrawIndex < GameSimulation.sprites.spritePoolHighWater; spriteDrawIndex++) {
            int spriteSlotIndex = GameSimulation.sprites.officeSpriteLayer.depthSortOrder[spriteDrawIndex];
            OfficeSpriteSlot sprite = GameSimulation.sprites.officeSpriteLayer.sprites[spriteSlotIndex];
            if (sprite.inUse == 1 && sprite.faceVisible == 1 && sprite.screenX + sprite.walkOffsetX + sprite.width > 0 && sprite.screenX + sprite.walkOffsetX < 240 && sprite.screenY + sprite.walkOffsetY + sprite.height > 0 && sprite.screenY + sprite.walkOffsetY < 240) {
                if (sprite.imageId == 0 || sprite.imageId == 3 || sprite.imageId == 4 || sprite.imageId == 5 || sprite.imageId == 6) {
                    if (sprite.imageId == 4 && sprite.staffIndex >= 0) {
                        int staffActionBubbleStaffIndex = sprite.staffIndex;
                        if (GameSimulation.office.staffActionAnimIs(staffActionBubbleStaffIndex, OfficeRuntimeState.StaffActionAnimKind.MEGA) && GameSimulation.office.officeEntities[staffActionBubbleStaffIndex].actionAnimFrame > 0 && GameSimulation.office.officeEntities[staffActionBubbleStaffIndex].actionAnimFrame <= 95) {
                            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((sprite.screenX + sprite.walkOffsetX) + 6) - 17, (sprite.screenY + sprite.walkOffsetY) - 36, (((GameSimulation.office.officeEntities[staffActionBubbleStaffIndex].actionAnimFrame / 2) % 4) * 33) + 108, 175, 33, 65);
                            GameSimulation.viewport.incrementUiDrawScratchCounter();
                        }
                    }
                    if (sprite.imageId < 3 || sprite.imageId > 5) {
                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.titleMascotTexture, sprite.walkOffsetX + sprite.screenX, sprite.walkOffsetY + sprite.screenY, sprite.srcX, sprite.srcY, sprite.width, sprite.height);
                        GameSimulation.viewport.incrementUiDrawScratchCounter();
                    } else if (sprite.imageId >= 4) {
                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.sprites.officeSpriteSheets[sprite.imageId - 3], sprite.walkOffsetX + sprite.screenX, sprite.walkOffsetY + sprite.screenY, sprite.srcX, sprite.srcY, sprite.width, sprite.height);
                        GameSimulation.viewport.incrementUiDrawScratchCounter();
                    }
                    if (sprite.imageId == 3) {
                        OfficeSpriteSlot seatedBodySprite = GameSimulation.sprites.officeSpriteLayer.sprites[GameSimulation.office.deskSlots[sprite.staffIndex].walkingBodySpriteSlot];
                        if (seatedBodySprite.staffIndex >= 0) {
                        int walkingStaffRosterId = seatedBodySprite.staffIndex;
                        FurnitureCropPreset furnitureCrop = GameSimulation.sprites.furnitureCropPresets[GameSimulation.sprites.furnitureCropRow];
                        if (GameSimulation.office.officeEntities[walkingStaffRosterId].atDeskFlag == 1 && ((GameSimulation.office.officeEntities[walkingStaffRosterId].deskSlot == OfficeSpriteState.OFFICE_WALK_NODE_DESK_3 || GameSimulation.office.officeEntities[walkingStaffRosterId].deskSlot == OfficeSpriteState.OFFICE_WALK_NODE_DESK_4 || GameSimulation.office.officeEntities[walkingStaffRosterId].deskSlot == OfficeSpriteState.OFFICE_WALK_NODE_DESK_7 || GameSimulation.office.officeEntities[walkingStaffRosterId].deskSlot == OfficeSpriteState.OFFICE_WALK_NODE_DESK_8) && GameSimulation.office.officeEntities[walkingStaffRosterId].workAnimTimer / 200 > 0 && furnitureCrop.workOverlayOffsetX > 0 && furnitureCrop.workOverlayOffsetY > 0)) {
                            GameUiDrawUtil.blitSprite(canvas, GameSimulation.sprites.officeSpriteSheets[0], furnitureCrop.workOverlayOffsetX + GameSimulation.sprites.officeSpriteLayer.sprites[GameSimulation.office.deskSlots[GameSimulation.office.officeEntities[walkingStaffRosterId].deskSlot].chairSpriteSlot].screenX + GameSimulation.sprites.officeSpriteLayer.sprites[GameSimulation.office.deskSlots[GameSimulation.office.officeEntities[walkingStaffRosterId].deskSlot].chairSpriteSlot].walkOffsetX, furnitureCrop.workOverlayOffsetY + GameSimulation.sprites.officeSpriteLayer.sprites[GameSimulation.office.deskSlots[GameSimulation.office.officeEntities[walkingStaffRosterId].deskSlot].chairSpriteSlot].screenY + GameSimulation.sprites.officeSpriteLayer.sprites[GameSimulation.office.deskSlots[GameSimulation.office.officeEntities[walkingStaffRosterId].deskSlot].chairSpriteSlot].walkOffsetY, furnitureCrop.workOverlaySrcX, (((GameSimulation.office.officeEntities[walkingStaffRosterId].workAnimTimer / 200) - 1) * furnitureCrop.workOverlayFrameHeight) + furnitureCrop.workOverlaySrcYBase, furnitureCrop.workOverlayWidth, furnitureCrop.workOverlayFrameHeight);
                            GameSimulation.viewport.incrementUiDrawScratchCounter();
                        }
                        if (GameSimulation.office.officeEntities[walkingStaffRosterId].actionAnimFrame > 0) {
                            int statBubbleAnchorX;
                            int statBubbleAnchorY;
                            int walkSpriteDrawX = sprite.walkOffsetX + sprite.screenX;
                            int walkSpriteDrawY = (sprite.screenY + sprite.walkOffsetY) - 12;
                            if (GameSimulation.office.officeEntities[walkingStaffRosterId].deskSlot < OfficeSpriteState.OFFICE_WALK_NODE_DESK_0 || GameSimulation.office.officeEntities[walkingStaffRosterId].deskSlot > OfficeSpriteState.OFFICE_WALK_NODE_DESK_8) {
                                statBubbleAnchorY = walkSpriteDrawY;
                                statBubbleAnchorX = walkSpriteDrawX;
                            } else {
                                int[] deskBubbleAnchorModeBySlot = {2, 1, 1, 0, 0, 1, 1, 0, 0};
                                if (GameSimulation.sprites.officeSizeTier == 0 || GameSimulation.sprites.officeSizeTier == 1) {
                                    deskBubbleAnchorModeBySlot[0] = 1;
                                }
                                if (deskBubbleAnchorModeBySlot[GameSimulation.office.officeEntities[walkingStaffRosterId].deskSlot] == 1) {
                                    statBubbleAnchorX = GameSimulation.sprites.deskSlotBaseCoords[GameSimulation.sprites.officeSizeTier][GameSimulation.office.officeEntities[walkingStaffRosterId].deskSlot].x + 15;
                                    statBubbleAnchorY = GameSimulation.sprites.deskSlotBaseCoords[GameSimulation.sprites.officeSizeTier][GameSimulation.office.officeEntities[walkingStaffRosterId].deskSlot].y - 10;
                                } else {
                                    statBubbleAnchorX = GameSimulation.sprites.deskSlotBaseCoords[GameSimulation.sprites.officeSizeTier][GameSimulation.office.officeEntities[walkingStaffRosterId].deskSlot].x + 20;
                                    statBubbleAnchorY = GameSimulation.sprites.deskSlotBaseCoords[GameSimulation.sprites.officeSizeTier][GameSimulation.office.officeEntities[walkingStaffRosterId].deskSlot].y - 8;
                                }
                            }
                            int statBubbleDigitSheetRow = GameSimulation.office.officeEntities[walkingStaffRosterId].workingStatIndex == StaffDevStatsState.STAFF_STAT_CREATIVITY ? 1 : 0;
                            if (ScratchBuffers.devProgressBarWidthLut == null) {
                                ScratchBuffers.devProgressBarWidthLut = new int[]{0, 4, 8, 12, 16, 18, 20, 22, 23, 24, 24, 23, 22, 21, 20, 19};
                            }
                            int bubbleDigitOffsetX = (GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(new StringBuilder().append(GameSimulation.office.officeEntities[walkingStaffRosterId].statBubbleValue).toString()) / 6) * 7;
                            int statBubbleClampOffsetX = 0;
                            if (GameSimulation.office.officeEntities[walkingStaffRosterId].statBubbleValue > 1 && GameSimulation.office.staffActionAnimIsSmallOrMedium(walkingStaffRosterId)) {
                                statBubbleClampOffsetX = -10;
                            }
                            int statBubbleDrawOffsetX = (((((statBubbleAnchorX + 2) + 2) + 15) + bubbleDigitOffsetX) + statBubbleClampOffsetX) + 7 >= 240 ? statBubbleClampOffsetX - (((((((statBubbleAnchorX + 2) + 2) + 15) + bubbleDigitOffsetX) + statBubbleClampOffsetX) + 7) - 240) : statBubbleClampOffsetX;
                            if (GameSimulation.office.staffActionAnimIsSmallOrMedium(walkingStaffRosterId)) {
                                int statBubbleBarOffsetY = GameSimulation.office.officeEntities[walkingStaffRosterId].actionAnimFrame < ScratchBuffers.devProgressBarWidthLut.length ? -ScratchBuffers.devProgressBarWidthLut[GameSimulation.office.officeEntities[walkingStaffRosterId].actionAnimFrame] : -ScratchBuffers.devProgressBarWidthLut[ScratchBuffers.devProgressBarWidthLut.length - 1];
                                if (GameSimulation.office.officeEntities[walkingStaffRosterId].workingStatIndex == 5) {
                                    if (GameSimulation.office.officeEntities[walkingStaffRosterId].actionAnimFrame <= 8) {
                                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, statBubbleAnchorX + 2 + statBubbleDrawOffsetX, statBubbleBarOffsetY + statBubbleAnchorY + 2, 204, 111, 18, 18);
                                    } else if (GameSimulation.office.officeEntities[walkingStaffRosterId].actionAnimFrame <= 12) {
                                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, statBubbleAnchorX + 2 + statBubbleDrawOffsetX, statBubbleBarOffsetY + statBubbleAnchorY + 2, 222, 111, 18, 18);
                                    } else if (GameSimulation.office.officeEntities[walkingStaffRosterId].actionAnimFrame <= 15) {
                                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.speechBubbles.bugBubbleTexture, ((statBubbleAnchorX + 2) - 7) + statBubbleDrawOffsetX, (statBubbleBarOffsetY + statBubbleAnchorY) - 2, 0, 0, 33, 26);
                                    } else if (GameSimulation.office.officeEntities[walkingStaffRosterId].actionAnimFrame <= 18) {
                                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.speechBubbles.bugBubbleTexture, ((statBubbleAnchorX + 2) - 7) + statBubbleDrawOffsetX, (statBubbleBarOffsetY + statBubbleAnchorY) - 2, 33, 0, 33, 26);
                                    } else if (GameSimulation.office.officeEntities[walkingStaffRosterId].actionAnimFrame <= 21) {
                                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.speechBubbles.bugBubbleTexture, ((statBubbleAnchorX + 2) - 7) + statBubbleDrawOffsetX, (statBubbleBarOffsetY + statBubbleAnchorY) - 2, 66, 0, 33, 26);
                                    }
                                    GameSimulation.viewport.incrementUiDrawScratchCounter();
                                } else {
                                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, statBubbleAnchorX + 2 + statBubbleDrawOffsetX, statBubbleBarOffsetY + statBubbleAnchorY + 2, ((GameSimulation.office.officeEntities[walkingStaffRosterId].workingStatIndex % 6) * 18) + 132, ((GameSimulation.office.officeEntities[walkingStaffRosterId].workingStatIndex / 6) * 18) + 111, 18, 18);
                                    GameSimulation.viewport.incrementUiDrawScratchCounter();
                                }
                                int statBubbleIconOffsetY = GameSimulation.office.officeEntities[walkingStaffRosterId].actionAnimFrame + (-1) < ScratchBuffers.devProgressBarWidthLut.length ? GameSimulation.office.officeEntities[walkingStaffRosterId].actionAnimFrame + (-1) < 0 ? -ScratchBuffers.devProgressBarWidthLut[0] : -ScratchBuffers.devProgressBarWidthLut[GameSimulation.office.officeEntities[walkingStaffRosterId].actionAnimFrame - 1] : -ScratchBuffers.devProgressBarWidthLut[ScratchBuffers.devProgressBarWidthLut.length - 1];
                                if (GameSimulation.office.officeEntities[walkingStaffRosterId].statBubbleValue > 1) {
                                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, statBubbleAnchorX + 2 + 17 + statBubbleDrawOffsetX, statBubbleIconOffsetY + statBubbleAnchorY + 2 + 4 + 2, (statBubbleDigitSheetRow * 14) + 89, 87, 7, 7);
                                    GameSimulation.viewport.incrementUiDrawScratchCounter();
                                    int statBubbleDigitOffsetY = GameSimulation.office.officeEntities[walkingStaffRosterId].actionAnimFrame + (-2) < ScratchBuffers.devProgressBarWidthLut.length ? GameSimulation.office.officeEntities[walkingStaffRosterId].actionAnimFrame + (-2) < 0 ? -ScratchBuffers.devProgressBarWidthLut[0] : -ScratchBuffers.devProgressBarWidthLut[GameSimulation.office.officeEntities[walkingStaffRosterId].actionAnimFrame - 2] : -ScratchBuffers.devProgressBarWidthLut[ScratchBuffers.devProgressBarWidthLut.length - 1];
                                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, statBubbleAnchorX + 2 + 2 + 15 + bubbleDigitOffsetX + statBubbleDrawOffsetX, statBubbleAnchorY + statBubbleDigitOffsetY + 2 + 4, ((GameSimulation.office.officeEntities[walkingStaffRosterId].statBubbleValue % 10) * 7) + 168, (statBubbleDigitSheetRow * 10) + 91, 7, 10);
                                    GameSimulation.viewport.incrementUiDrawScratchCounter();
                                    if (GameSimulation.office.officeEntities[walkingStaffRosterId].statBubbleValue >= 10) {
                                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((((statBubbleAnchorX + 2) + 2) + 15) - 7) + bubbleDigitOffsetX + statBubbleDrawOffsetX, statBubbleAnchorY + statBubbleDigitOffsetY + 2 + 4, (((GameSimulation.office.officeEntities[walkingStaffRosterId].statBubbleValue / 10) % 10) * 7) + 168, (statBubbleDigitSheetRow * 10) + 91, 7, 10);
                                        GameSimulation.viewport.incrementUiDrawScratchCounter();
                                    }
                                }
                            } else {
                                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((statBubbleAnchorX + 2) + statBubbleDrawOffsetX) - 2, (GameSimulation.office.officeEntities[walkingStaffRosterId].actionAnimFrame < ScratchBuffers.devProgressBarWidthLut.length ? -ScratchBuffers.devProgressBarWidthLut[GameSimulation.office.officeEntities[walkingStaffRosterId].actionAnimFrame] : -ScratchBuffers.devProgressBarWidthLut[ScratchBuffers.devProgressBarWidthLut.length - 1]) + statBubbleAnchorY + 2, ((GameSimulation.office.officeEntities[walkingStaffRosterId].workingStatIndex % 6) * 18) + 132, ((GameSimulation.office.officeEntities[walkingStaffRosterId].workingStatIndex / 6) * 18) + 111, 18, 18);
                                GameSimulation.viewport.incrementUiDrawScratchCounter();
                                int statBubbleDigitOffsetY = GameSimulation.office.officeEntities[walkingStaffRosterId].actionAnimFrame + (-2) < ScratchBuffers.devProgressBarWidthLut.length ? GameSimulation.office.officeEntities[walkingStaffRosterId].actionAnimFrame + (-2) < 0 ? -ScratchBuffers.devProgressBarWidthLut[0] : -ScratchBuffers.devProgressBarWidthLut[GameSimulation.office.officeEntities[walkingStaffRosterId].actionAnimFrame - 2] : -ScratchBuffers.devProgressBarWidthLut[ScratchBuffers.devProgressBarWidthLut.length - 1];
                                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, statBubbleAnchorX + 2 + 17 + statBubbleDrawOffsetX, statBubbleAnchorY + statBubbleDigitOffsetY + 2 + 4 + 2, (statBubbleDigitSheetRow * 14) + 89, 87, 7, 7);
                                GameSimulation.viewport.incrementUiDrawScratchCounter();
                                GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, statBubbleAnchorX + 2 + 2 + 15 + bubbleDigitOffsetX + statBubbleDrawOffsetX, statBubbleAnchorY + statBubbleDigitOffsetY + 2 + 4, ((GameSimulation.office.officeEntities[walkingStaffRosterId].statBubbleValue % 10) * 7) + 168, (statBubbleDigitSheetRow * 10) + 91, 7, 10);
                                GameSimulation.viewport.incrementUiDrawScratchCounter();
                                if (GameSimulation.office.officeEntities[walkingStaffRosterId].statBubbleValue >= 10) {
                                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((((statBubbleAnchorX + 2) + 2) + 15) - 7) + bubbleDigitOffsetX + statBubbleDrawOffsetX, statBubbleAnchorY + statBubbleDigitOffsetY + 2 + 4, (((GameSimulation.office.officeEntities[walkingStaffRosterId].statBubbleValue / 10) % 10) * 7) + 168, (statBubbleDigitSheetRow * 10) + 91, 7, 10);
                                    GameSimulation.viewport.incrementUiDrawScratchCounter();
                                }
                            }
                        }
                        }
                    }
                } else if (sprite.imageId == 1) {
                    int officeEntityStaffIndex = sprite.staffIndex;
                    if (GameSimulation.office.officeEntities[officeEntityStaffIndex].actionTimer > 0) {
                        int officeEntitySpeechBubbleKind = GameSimulation.office.officeEntities[officeEntityStaffIndex].actionKind;
                        int officeEntityDrawX = sprite.screenX + sprite.walkOffsetX;
                        int officeEntityDrawY = sprite.screenY + sprite.walkOffsetY;
                        int officeEntitySpeechBubbleX = (officeEntityDrawX + (sprite.width / 2)) - ((GameSimulation.speechBubbles.presets[officeEntitySpeechBubbleKind].srcWidth + 24) / 2);
                        int officeEntitySpeechBubbleY = officeEntityDrawY - 21;
                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, officeEntitySpeechBubbleX, officeEntitySpeechBubbleY, 0, 195, ((GameSimulation.speechBubbles.presets[officeEntitySpeechBubbleKind].srcWidth + 24) / 2) + 1, 18);
                        GameSimulation.viewport.incrementUiDrawScratchCounter();
                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((officeEntitySpeechBubbleX + (GameSimulation.speechBubbles.presets[officeEntitySpeechBubbleKind].srcWidth + 24)) - ((GameSimulation.speechBubbles.presets[officeEntitySpeechBubbleKind].srcWidth + 24) / 2)), officeEntitySpeechBubbleY, 72 - ((GameSimulation.speechBubbles.presets[officeEntitySpeechBubbleKind].srcWidth + 24) / 2), 195, (GameSimulation.speechBubbles.presets[officeEntitySpeechBubbleKind].srcWidth + 24) / 2, 18);
                        GameSimulation.viewport.incrementUiDrawScratchCounter();
                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.speechBubbles.spriteSheet, officeEntitySpeechBubbleX + 12, officeEntitySpeechBubbleY + 4, GameSimulation.speechBubbles.presets[officeEntitySpeechBubbleKind].srcX, GameSimulation.speechBubbles.presets[officeEntitySpeechBubbleKind].srcY, GameSimulation.speechBubbles.presets[officeEntitySpeechBubbleKind].srcWidth, 10);
                        GameSimulation.viewport.incrementUiDrawScratchCounter();
                        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, (officeEntityDrawX + (sprite.width / 2)) - 2, officeEntitySpeechBubbleY + 16, 95, 0, 5, 4);
                        GameSimulation.viewport.incrementUiDrawScratchCounter();
                    }
                    int portraitDrawX = sprite.screenX + sprite.walkOffsetX;
                    int portraitDrawY = sprite.screenY + sprite.walkOffsetY;
                    sim.drawStaffPortraitSprite(canvas, portraitDrawX, portraitDrawY, GameSimulation.office.officeEntities[officeEntityStaffIndex].bodySpriteId, GameSimulation.office.officeEntities[officeEntityStaffIndex].faceSpriteId, sprite.bodyFrameIndex);
                }
            }
        }
    }
}
