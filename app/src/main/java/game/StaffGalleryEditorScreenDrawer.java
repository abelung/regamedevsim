package game;

import gameui.GameDataArchive;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;
import kui.IkarCanvas;

/** Menu screen renderer (SCREEN_STAFF_GALLERY_EDITOR). */
final class StaffGalleryEditorScreenDrawer {

    @FunctionalInterface
    interface StaffPortraitDraw {
        void draw(IkarCanvas canvas, int x, int y, int bodySpriteId, int faceSpriteId, int frameIndex);
    }

    private StaffGalleryEditorScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, StaffPortraitDraw staffPortrait) {
        int staffGalleryLayoutMode = GameSimulation.staffGallery.layoutMode;
        canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
        GameUiDrawUtil.fillUiRect(canvas, 10, 10, 220, 220);
        canvas.setDrawColor(IkarCanvas.rgbColor(55, 55, 255));
        GameUiDrawUtil.fillUiRect(canvas, 11, 11, 218, 218);
        canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
        GameUiDrawUtil.fillUiRect(canvas, 12, 12, 216, 216);
        if (staffGalleryLayoutMode == 0) {
            int staffGalleryCursorRow = GameSimulation.staffGallery.cursorRow;
            int galleryCursorRowY = (staffGalleryCursorRow * 15) + 148;
            int galleryCursorArrowY = (staffGalleryCursorRow * 15) + 150;
            canvas.setDrawColor(IkarCanvas.rgbColor(175, 175, 255));
            GameUiDrawUtil.fillUiRect(canvas, 178, galleryCursorRowY, 40, 14);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, 172 - ((GameSimulation.clock.animTick / 2) % 3), galleryCursorArrowY, 20, 0, 4, 8);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.mainUiSpriteSheet, ((GameSimulation.clock.animTick / 2) % 3) + 220, galleryCursorArrowY, 16, 0, 4, 8);
            canvas.setDrawColor(IkarCanvas.rgbColor(0, 0, 0));
            GameUiDrawUtil.drawUiText(canvas, "Face " + GameSimulation.staffGallery.faceSpriteId, 180, 160);
            GameUiDrawUtil.drawUiText(canvas, "Body" + GameSimulation.staffGallery.bodySpriteId, 180, 175);
            GameUiDrawUtil.drawUiText(canvas, "Facing" + GameSimulation.staffGallery.facingIndex, 180, 190);
            if (GameSimulation.staffGallery.animEnabled == 0) {
                GameUiDrawUtil.drawUiText(canvas, "Shadow OFF", 180, 205);
            } else {
                GameUiDrawUtil.drawUiText(canvas, "Shadow ON", 180, 205);
            }
            if (GameSimulation.staffGallery.showBodyGrid == 0) {
                GameUiDrawUtil.drawUiText(canvas, "Num OFF", 180, 220);
            } else {
                GameUiDrawUtil.drawUiText(canvas, "Num ON", 180, 220);
            }
            if (GameSimulation.staffGallery.showExtendedFrames == 0) {
                GameUiDrawUtil.drawUiText(canvas, " Staff", 180, 235);
            } else {
                GameUiDrawUtil.drawUiText(canvas, " Desk", 180, 235);
            }
            for (int galleryPreviewCellIndex = 0; galleryPreviewCellIndex < 16; galleryPreviewCellIndex++) {
                canvas.setDrawColor(IkarCanvas.rgbColor(230, 230, 230));
                GameUiDrawUtil.fillUiRect(canvas, ((galleryPreviewCellIndex % 4) * 18) + 30, ((galleryPreviewCellIndex / 4) * 34) + 20, 16, 32);
            }
            staffPortrait.draw(canvas, 30, 20, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 0);
            staffPortrait.draw(canvas, 48, 20, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 1);
            staffPortrait.draw(canvas, 66, 20, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 2);
            staffPortrait.draw(canvas, 84, 20, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 3);
            staffPortrait.draw(canvas, 30, 54, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 4);
            staffPortrait.draw(canvas, 48, 54, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 5);
            staffPortrait.draw(canvas, 66, 54, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 6);
            staffPortrait.draw(canvas, 84, 54, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 7);
            staffPortrait.draw(canvas, 30, 88, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 8);
            staffPortrait.draw(canvas, 48, 88, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 9);
            staffPortrait.draw(canvas, 66, 88, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 10);
            staffPortrait.draw(canvas, 84, 88, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 11);
            staffPortrait.draw(canvas, 30, 122, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 12);
            staffPortrait.draw(canvas, 48, 122, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 13);
            staffPortrait.draw(canvas, 66, 122, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 14);
            staffPortrait.draw(canvas, 84, 122, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 15);
            if (GameSimulation.staffGallery.showExtendedFrames == 0) {
                staffPortrait.draw(canvas, 106, 20, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 16);
                staffPortrait.draw(canvas, 126, 20, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 17);
                staffPortrait.draw(canvas, 146, 20, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 18);
                staffPortrait.draw(canvas, 166, 20, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 19);
                staffPortrait.draw(canvas, 106, 54, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 20);
                staffPortrait.draw(canvas, 126, 54, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 21);
                staffPortrait.draw(canvas, 146, 54, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 22);
                staffPortrait.draw(canvas, 166, 54, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 23);
                staffPortrait.draw(canvas, 186, 54, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 24);
                staffPortrait.draw(canvas, 106, 82, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 25);
                staffPortrait.draw(canvas, 126, 82, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 26);
                staffPortrait.draw(canvas, 146, 82, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 27);
                staffPortrait.draw(canvas, 166, 82, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 28);
                staffPortrait.draw(canvas, 186, 82, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 29);
                staffPortrait.draw(canvas, 106, 116, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 30);
                staffPortrait.draw(canvas, 126, 116, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 31);
                staffPortrait.draw(canvas, 146, 116, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 32);
                staffPortrait.draw(canvas, 166, 116, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 33);
                staffPortrait.draw(canvas, 76, 170, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, ((GameSimulation.clock.animTick / 6) % 2) + ((GameSimulation.staffGallery.facingIndex % 2) * 5) + 20);
                staffPortrait.draw(canvas, 106, 144, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 34);
                staffPortrait.draw(canvas, 126, 144, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 35);
                staffPortrait.draw(canvas, 106, 166, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 36);
                staffPortrait.draw(canvas, 126, 166, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 37);
                staffPortrait.draw(canvas, 106, 188, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 38);
                staffPortrait.draw(canvas, 126, 188, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 39);
                staffPortrait.draw(canvas, 106, 210, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 40);
                staffPortrait.draw(canvas, 126, 210, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 41);
            } else {
                staffPortrait.draw(canvas, 106, 20, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 16);
                staffPortrait.draw(canvas, 126, 20, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, 17);
            }
            staffPortrait.draw(canvas, 30, 170, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, ((GameSimulation.clock.animTick / 6) % 2) + (GameSimulation.staffGallery.facingIndex * 4));
            if ((GameSimulation.clock.animTick / 2) % 4 == 0) {
                staffPortrait.draw(canvas, 54, 170, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, (GameSimulation.staffGallery.facingIndex * 4) + 0);
            }
            if ((GameSimulation.clock.animTick / 2) % 4 == 1) {
                staffPortrait.draw(canvas, 54, 170, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, (GameSimulation.staffGallery.facingIndex * 4) + 2);
            }
            if ((GameSimulation.clock.animTick / 2) % 4 == 2) {
                staffPortrait.draw(canvas, 54, 170, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, (GameSimulation.staffGallery.facingIndex * 4) + 0);
            }
            if ((GameSimulation.clock.animTick / 2) % 4 == 3) {
                staffPortrait.draw(canvas, 54, 170, GameSimulation.staffGallery.bodySpriteId, GameSimulation.staffGallery.faceSpriteId, (GameSimulation.staffGallery.facingIndex * 4) + 3);
            }
        } else if (staffGalleryLayoutMode == 1) {
            int gallerySheetOffsetX = 30 - (GameSimulation.menuNav.pickerIndex * 18);
            int gallerySheetOffsetY = 20 - (GameSimulation.menuNav.listRowIndex * 34);
            for (int bodySpriteColumnIndex = 0; bodySpriteColumnIndex < 25; bodySpriteColumnIndex++) {
                for (int faceSpriteRowIndex = 0; faceSpriteRowIndex < 48; faceSpriteRowIndex++) {
                    staffPortrait.draw(canvas, gallerySheetOffsetX + (bodySpriteColumnIndex * 18), gallerySheetOffsetY + (faceSpriteRowIndex * 32), faceSpriteRowIndex, bodySpriteColumnIndex, ((GameSimulation.clock.animTick / 6) % 2) + (GameSimulation.staffGallery.facingIndex * 4));
                }
            }
            for (int bodyColumnLabelIndex = 0; bodyColumnLabelIndex < 25; bodyColumnLabelIndex++) {
                int bodyColumnLabelX = (bodyColumnLabelIndex * 18) + gallerySheetOffsetX + 4;
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
                GameUiDrawUtil.drawUiText(canvas, String.valueOf(bodyColumnLabelIndex), bodyColumnLabelX - 1, 14);
                GameUiDrawUtil.drawUiText(canvas, String.valueOf(bodyColumnLabelIndex), bodyColumnLabelX + 1, 14);
                GameUiDrawUtil.drawUiText(canvas, String.valueOf(bodyColumnLabelIndex), bodyColumnLabelX, 13);
                GameUiDrawUtil.drawUiText(canvas, String.valueOf(bodyColumnLabelIndex), bodyColumnLabelX, 15);
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                GameUiDrawUtil.drawUiText(canvas, String.valueOf(bodyColumnLabelIndex), bodyColumnLabelX, 14);
            }
            for (int faceRowLabelIndex = 0; faceRowLabelIndex < 48; faceRowLabelIndex++) {
                int faceRowLabelY = (faceRowLabelIndex * 32) + gallerySheetOffsetY + 12 + 8;
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 255, 255));
                GameUiDrawUtil.drawUiText(canvas, String.valueOf(faceRowLabelIndex), 3, faceRowLabelY);
                GameUiDrawUtil.drawUiText(canvas, String.valueOf(faceRowLabelIndex), 5, faceRowLabelY);
                GameUiDrawUtil.drawUiText(canvas, String.valueOf(faceRowLabelIndex), 4, faceRowLabelY - 1);
                GameUiDrawUtil.drawUiText(canvas, String.valueOf(faceRowLabelIndex), 4, faceRowLabelY + 1);
                canvas.setDrawColor(IkarCanvas.rgbColor(255, 30, 30));
                GameUiDrawUtil.drawUiText(canvas, String.valueOf(faceRowLabelIndex), 4, faceRowLabelY);
            }
        }
    }
}
