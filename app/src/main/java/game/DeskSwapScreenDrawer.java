package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarCanvas;

/** Menu screen renderer (SCREEN_DESK_SWAP). */
final class DeskSwapScreenDrawer {

    @FunctionalInterface
    interface StaffPortraitDraw {
        void draw(IkarCanvas canvas, int x, int y, int bodySpriteId, int faceSpriteId, int frameIndex);
    }

    private DeskSwapScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, StaffPortraitDraw staffPortrait) {
        int[][] deskSlotLayoutLeftPx = {new int[]{0, 111, 40, 133, 62, 0, 0, 0, 0}, new int[]{0, 97, 26, 119, 48, 169, 98, 0, 0}, new int[]{0, 71, 0, 93, 22, 147, 76, 169, 98}};
        int[][] deskSlotLayoutTopPx = {new int[]{0, 66, 79, 103, 116, 0, 0, 0, 0}, new int[]{0, 40, 53, 77, 90, 128, 141, 0, 0}, new int[]{0, 26, 39, 63, 76, 114, 127, 151, 164}};
        int officeSizeTier = GameSimulation.sprites.officeSizeTier;
        int selectedDeskSlotIndex = (1 - GameSimulation.menuNav.pickerIndex) + (GameSimulation.menuNav.listRowIndex * 2);
        for (int deskSlotIndex = 1; deskSlotIndex < GameSimulation.office.staffSlotCount; deskSlotIndex++) {
            int deskLeftPx = deskSlotLayoutLeftPx[officeSizeTier][deskSlotIndex];
            int deskTopPx = deskSlotLayoutTopPx[officeSizeTier][deskSlotIndex];
            int deskPanelTopY;
            if (GameSimulation.cutsceneOverlay.animTick == 1 && GameSimulation.deskSwap.primarySlot == deskSlotIndex - 1) {
                deskPanelTopY = deskTopPx - 2;
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
                canvas.drawRectOutline(deskLeftPx, deskPanelTopY, 69.0f, 35.0f);
                canvas.setDrawColor(IkarCanvas.rgbColor(64, 64, 255));
                canvas.drawRectOutline(deskLeftPx + 1, deskPanelTopY + 1, 67.0f, 31.0f);
                canvas.drawRectOutline(deskLeftPx + 1, deskPanelTopY + 1, 67.0f, 32.0f);
                canvas.drawRectOutline(deskLeftPx + 1, deskPanelTopY + 1, 67.0f, 33.0f);
                GameDataArchive.createWidgetWithCell(canvas, 3, deskLeftPx, deskPanelTopY, 70, 36, (((deskSlotIndex - 1) / 2) % ((GameSimulation.office.staffSlotCount - 1) / 2)) | 983040 | ((deskSlotIndex % 2) << 8));
            } else {
                deskPanelTopY = deskTopPx;
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
                canvas.drawRectOutline(deskLeftPx, deskTopPx, 69.0f, 33.0f);
                canvas.setDrawColor(IkarCanvas.rgbColor(64, 64, 255));
                canvas.drawRectOutline(deskLeftPx + 1, deskTopPx + 1, 67.0f, 31.0f);
                GameDataArchive.createWidgetWithCell(canvas, 3, deskLeftPx, deskTopPx, 69, 33, (((deskSlotIndex - 1) / 2) % ((GameSimulation.office.staffSlotCount - 1) / 2)) | 983040 | ((deskSlotIndex % 2) << 8));
            }
            if (selectedDeskSlotIndex == deskSlotIndex - 1) {
                canvas.setDrawColor(IkarCanvas.rgbColor(56, 255, 56));
                canvas.drawRectOutline(deskLeftPx + 1, deskPanelTopY + 1, 67.0f, 31.0f);
            }
            if (GameSimulation.releaseCutscene.releaseParadeIntroFlag == 0) {
                canvas.setDrawColor(IkarCanvas.rgbColor(241, 238, 230));
                canvas.setBlendMode(1, 220, 35);
                canvas.fillRect(deskLeftPx + 2, deskPanelTopY + 2, 66.0f, 30.0f);
                canvas.setBlendMode(0, 255, 0);
            } else {
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
                GameUiDrawUtil.fillUiRect(canvas, deskLeftPx + 2, deskPanelTopY + 2, 66, 30);
            }
            int deskStaffRosterId = GameSimulation.office.deskSlots[deskSlotIndex].staffRosterId;
            if (deskStaffRosterId >= 0) {
                canvas.setClipFromViewportAndDraw(deskLeftPx + 12, deskPanelTopY + 1, 16.0f, 16.0f);
                staffPortrait.draw(canvas, deskLeftPx + 12, deskPanelTopY + 1, GameSimulation.office.staffMembers[deskStaffRosterId].bodySpriteId, GameSimulation.office.staffMembers[deskStaffRosterId].faceSpriteId, 8);
                canvas.setClipFromViewportAndDraw(0.0f, 0.0f, 240.0f, 240.0f);
                canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 255));
                GameUiDrawUtil.drawUiText(canvas, GameSimulation.office.staffMembers[deskStaffRosterId].displayName, ((deskLeftPx + 16) + 21) - 5, deskPanelTopY + 15);
                canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.catalog.jobDefinitions[GameSimulation.office.staffMembers[deskStaffRosterId].jobId].title, deskLeftPx + 2 + 33, deskPanelTopY + 30, -1);
            } else {
                canvas.setDrawColor(IkarCanvas.rgbColor(64, 64, 64));
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1571], deskLeftPx + 2 + 33, deskPanelTopY + 22, -1);
            }
        }
        int deskCursorSlotIndex = selectedDeskSlotIndex + 1;
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, deskSlotLayoutLeftPx[officeSizeTier][deskCursorSlotIndex] + 64 + ((GameSimulation.clock.animTick / 3) % 2), deskSlotLayoutTopPx[officeSizeTier][deskCursorSlotIndex] + 18, 66, 0, 16, 10);
        GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.interfaceBarSpriteSheet, 0, 199, 0, 22, 240, 41);
        if (UiStringTable.isJapaneseLocale()) {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 180, 208, 189, 0, 27, 21);
        } else {
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 190, 208, 189, 0, 27, 21);
        }
        if (GameSimulation.cutsceneOverlay.step > 0) {
            GameSimulation.cutsceneOverlay.step--;
            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 255));
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1185], 108, 226, -1);
        } else {
            canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
            if (GameSimulation.cutsceneOverlay.animTick == 0) {
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1186], 108, 226, -1);
            } else {
                GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.zzData.strings[1187], 108, 226, -1);
                if (GameSimulation.clock.animTick % 2 == 0) {
                    int primaryDeskSlotIndex = GameSimulation.deskSwap.primarySlot + 1;
                    GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, deskSlotLayoutLeftPx[officeSizeTier][primaryDeskSlotIndex] + 64, (deskSlotLayoutTopPx[officeSizeTier][primaryDeskSlotIndex] + 18) - 12, 66, 0, 16, 10);
                }
            }
        }
    }
}
