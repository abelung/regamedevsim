package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Office project-banner carousel and scrolling news banner queue. */
public final class BannerUiState {

    public final ProjectBannerState projectBanner = new ProjectBannerState();

    public final ScrollingBannerState scrollingBanner = new ScrollingBannerState();

    public void refreshProjectBannerPages() {
        int activeSaleSlotCount = GameSimulation.sales.refreshActiveSaleSlotOrder();
        projectBanner.pageCount = 0;
        ProjectBannerPage bannerPage = projectBanner.pages[projectBanner.pageCount];
        bannerPage.entryKind = 2;
        bannerPage.saleSlotIndex = 0;
        projectBanner.pageCount++;
        if (GameSimulation.devProject.progress > 0) {
            bannerPage = projectBanner.pages[projectBanner.pageCount];
            bannerPage.entryKind = 0;
            bannerPage.saleSlotIndex = 0;
            projectBanner.pageCount++;
        }
        for (int saleLoopIndex = 0; saleLoopIndex < activeSaleSlotCount; saleLoopIndex++) {
            bannerPage = projectBanner.pages[projectBanner.pageCount];
            bannerPage.entryKind = 1;
            bannerPage.saleSlotIndex = GameSimulation.gameCatalog.activeSaleSlotOrder[saleLoopIndex];
            projectBanner.pageCount++;
        }
        if (GameSimulation.sequelSales.trackingPhase > 0) {
            bannerPage = projectBanner.pages[projectBanner.pageCount];
            bannerPage.entryKind = 3;
            projectBanner.pageCount++;
        }
    }

    public void tickProjectBannerAnim() {
        if (projectBanner.pageCount > 0 && projectBanner.animTicks > 0) {
            projectBanner.animTicks--;
        }
    }

    public void tickScrollingOffice(GameSimulation sim) {
        scrollingBanner.tickOffice(sim);
    }

    public void enqueueScrolling(String bannerText) {
        scrollingBanner.enqueue(bannerText);
    }

    public void enqueueScrolling(String bannerText, int iconMode) {
        scrollingBanner.enqueue(bannerText, iconMode);
    }

    public void writeSelectedPageToSave(DataOutputStream out) throws IOException {
        out.writeInt(projectBanner.selectedPage);
    }

    public void readSelectedPageFromSave(DataInputStream in) throws IOException {
        projectBanner.selectedPage = in.readInt();
    }
}
