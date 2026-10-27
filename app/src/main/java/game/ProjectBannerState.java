package game;

import kui.IkarCanvas;

/** Office project-banner carousel ({@link GameSimulation#SCREEN_OFFICE} HUD). */
public final class ProjectBannerState {

    public int selectedPage;
    public int pageCount;
    public int animTicks;
    public int scrollMode;
    public boolean assetReady;

    public final ProjectBannerPage[] pages = new ProjectBannerPage[32];

    private final int[] scrollThumbScratch = new int[2];

    public ProjectBannerState() {
        for (int pageIndex = 0; pageIndex < pages.length; pageIndex++) {
            pages[pageIndex] = new ProjectBannerPage();
        }
    }

    public void adjustPage(int pageDelta) {
        int prevPage = selectedPage;
        int nextPage = selectedPage + pageDelta;
        if (nextPage < 0) {
            nextPage = 0;
        } else if (nextPage > pageCount - 1) {
            nextPage = pageCount - 1;
        }
        selectedPage = nextPage;
        if (prevPage != selectedPage) {
            GameSimulation.booth.staffParadeWalkDirection = pageDelta < 0 ? 1 : 3;
            animTicks = 7;
        }
    }

    void dispatchBackInput(GameSimulation sim) {
        ProjectBannerPage page = pages[selectedPage];
        if (page.entryKind == 0) {
            if (GameSimulation.devProject.isTraining()) {
                GameSimulation.confirm.returnScreenId = ScreenNavigationState.SCREEN_OFFICE;
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_CONFIRM;
                GameSimulation.confirm.dialogKind = 60;
            } else {
                GameSimulation.menuNav.pickerIndex = 1;
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_SETUP;
            }
        } else if (page.entryKind == 1) {
            sim.runGamePhaseAction(2, 0);
            GameSimulation.menuNav.pickerIndex = 0;
            for (int sequelMenuRowIndex = 0; sequelMenuRowIndex < GameSimulation.menuNav.listItemCount; sequelMenuRowIndex++) {
                if (GameSimulation.menuNav.listItemIds[sequelMenuRowIndex]
                        == GameSimulation.gameCatalog.saleSlots[page.saleSlotIndex].gameIndex) {
                    GameSimulation.menuNav.pickerIndex = sequelMenuRowIndex;
                }
            }
            GameSimulation.menuNav.listRowIndex = 0;
            GameSimulation.menuNav.pageIndex = 0;
            GameSimulation.menuNav.scrollOffset = 0;
            GameSimulation.booth.subScreenPhase = 0;
            GameSimulation.confirm.returnScreenId = ScreenNavigationState.SCREEN_OFFICE;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_SEQUEL_PICK;
        } else if (page.entryKind == 2) {
            sim.runGamePhaseAction(4, 0);
        } else if (page.entryKind == 3) {
            GameSimulation.devProject.pickerSlotCount = 0;
            for (int releasedProjectSlotIndex = 0;
                    releasedProjectSlotIndex < GameSimulation.devProject.slotCountMax;
                    releasedProjectSlotIndex++) {
                if (GameSimulation.devProject.slots[releasedProjectSlotIndex].slotState == 2) {
                    GameSimulation.devProject.pickerSlotOrder[GameSimulation.devProject.pickerSlotCount] = releasedProjectSlotIndex;
                    GameSimulation.devProject.pickerSlotCount++;
                }
            }
            for (int devPickerSortOuterIndex = 0;
                    devPickerSortOuterIndex < GameSimulation.devProject.pickerSlotCount;
                    devPickerSortOuterIndex++) {
                for (int devPickerSortInnerIndex = devPickerSortOuterIndex;
                        devPickerSortInnerIndex > 0
                                && GameSimulation.devProject.slots[GameSimulation.devProject.pickerSlotOrder[devPickerSortInnerIndex]].cumulativeSales
                                > GameSimulation.devProject.slots[GameSimulation.devProject.pickerSlotOrder[devPickerSortInnerIndex - 1]].cumulativeSales;
                        devPickerSortInnerIndex--) {
                    int devPickerSwapTemp = GameSimulation.devProject.pickerSlotOrder[devPickerSortInnerIndex - 1];
                    GameSimulation.devProject.pickerSlotOrder[devPickerSortInnerIndex - 1] =
                            GameSimulation.devProject.pickerSlotOrder[devPickerSortInnerIndex];
                    GameSimulation.devProject.pickerSlotOrder[devPickerSortInnerIndex] = devPickerSwapTemp;
                }
            }
            for (int devPickerMatchIndex = 0;
                    devPickerMatchIndex < GameSimulation.devProject.pickerSlotCount;
                    devPickerMatchIndex++) {
                if (GameSimulation.devProject.slots[GameSimulation.devProject.pickerSlotOrder[devPickerMatchIndex]].genreId
                        == GameSimulation.sequelSales.slotLookupGenreId) {
                    GameSimulation.menuNav.pickerIndex = devPickerMatchIndex;
                }
            }
            GameSimulation.booth.subScreenPhase = 3;
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_DEV_SLOT_PICK;
        }
    }

    int[] drawScrollThumb(IkarCanvas canvas, int pageIndex, int pageCount, boolean assetReadyFlag) {
        canvas.setDrawColor(IkarCanvas.rgbColor(216, 230, 255));
        canvas.fillRect(233.0f, 207.0f, 5.0f, 25.0f);
        int maxPageIndex = pageCount - 1;
        if (maxPageIndex < 0) {
            maxPageIndex = 0;
        }
        int thumbY = ((pageIndex * 25) / (maxPageIndex + 1)) + 207;
        int thumbHeight = 25 / (maxPageIndex + 1);
        if (thumbY + thumbHeight > 232) {
            thumbHeight = 25 - thumbY;
        }
        if (thumbHeight <= 0) {
            return null;
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(161, 210, 255));
        canvas.fillRect(233.0f, thumbY, 5.0f, thumbHeight);
        if (assetReadyFlag) {
            canvas.setDrawColor(IkarCanvas.rgbColor(47, 246, 95));
        } else {
            canvas.setDrawColor(IkarCanvas.rgbColor(121, 160, 255));
        }
        canvas.fillRect(234.0f, thumbY, 3.0f, thumbHeight);
        canvas.fillRect(233.0f, thumbY + 1, 5.0f, thumbHeight - 2);
        scrollThumbScratch[0] = thumbY;
        scrollThumbScratch[1] = thumbHeight;
        return scrollThumbScratch;
    }
}
