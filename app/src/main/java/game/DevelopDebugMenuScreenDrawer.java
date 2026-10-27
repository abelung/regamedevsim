package game;

import gameui.GameDataArchive;
import kui.IkarCanvas;

/** Debug action list ({@link ScreenNavigationState#SCREEN_DEVELOP_DEBUG_MENU}). */
final class DevelopDebugMenuScreenDrawer {

    static final int ROWS_PER_PAGE = 7;
    static final int LIST_ROW_TEXT_BASE_Y = 90;
    static final int RETAIL_DEBUG_BUTTON_LABEL_Y = 206;
    static final int RETAIL_DEBUG_BUTTON_TOP_Y = 191;
    private static final String RETAIL_DEBUG_BUTTON_LABEL = "Retail debug window";

    @FunctionalInterface
    interface TitleBarDraw {
        void draw(IkarCanvas canvas, int barWidth, int barHeight, int yOffset, String titleText);
    }

    @FunctionalInterface
    interface PanelDraw {
        void draw(IkarCanvas canvas, int panelLeft, int panelTop, int panelRight, int panelBottom);
    }

    private DevelopDebugMenuScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel) {
        titleBar.draw(canvas, 218, 170, 11, menuTitle());
        panel.draw(canvas, 18, 69, 220, 195);
        if (pageCount() > 1) {
            drawScrollArrows(canvas);
        }
        canvas.setDrawColor(IkarCanvas.rgbColor(159, 189, 255));
        if (isRetailDebugButtonFocused()) {
            GameUiDrawUtil.fillUiRect(canvas, 40, RETAIL_DEBUG_BUTTON_TOP_Y, 160, 14);
        } else {
            GameUiDrawUtil.fillUiRect(
                    canvas,
                    27,
                    ((GameSimulation.menuNav.listRowIndex * 16) + LIST_ROW_TEXT_BASE_Y) - 13,
                    184,
                    14);
        }
        for (int menuRowIndex = 0; menuRowIndex < ROWS_PER_PAGE; menuRowIndex++) {
            int flatRowIndex = flatRowIndexForPageRow(menuRowIndex);
            GameDataArchive.createWidgetWithStyle(
                    canvas,
                    7,
                    27,
                    ((menuRowIndex * 16) + LIST_ROW_TEXT_BASE_Y) - 13,
                    184,
                    14,
                    917504 | menuRowIndex,
                    null);
            if (flatRowIndex >= DevelopDebugMenuRegistry.ROW_COUNT) {
                continue;
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
            String rowLabel = DevelopDebugMenuRegistry.labelForRow(flatRowIndex);
            GameUiDrawUtil.drawUiText(canvas, rowLabel, 31, (menuRowIndex * 16) + LIST_ROW_TEXT_BASE_Y);
        }
        drawRetailDebugButton(canvas);
    }

    static boolean isRetailDebugButtonFocused() {
        return GameSimulation.menuNav.listRowIndex >= rowsOnCurrentPage();
    }

    static int rowsOnCurrentPage() {
        int flatStart = GameSimulation.menuNav.pageIndex * ROWS_PER_PAGE;
        return Math.min(ROWS_PER_PAGE, DevelopDebugMenuRegistry.ROW_COUNT - flatStart);
    }

    static int selectableRowsOnCurrentPage() {
        return rowsOnCurrentPage() + 1;
    }

    private static void drawRetailDebugButton(IkarCanvas canvas) {
        int retailButtonWidgetId = 917504 | rowsOnCurrentPage();
        GameDataArchive.createWidgetWithCell(
                canvas,
                3,
                30,
                RETAIL_DEBUG_BUTTON_TOP_Y,
                185,
                38,
                retailButtonWidgetId);
        GameDataArchive.createWidgetWithCell(
                canvas,
                2,
                40,
                RETAIL_DEBUG_BUTTON_TOP_Y,
                160,
                14,
                retailButtonWidgetId);
        canvas.setDrawColor(IkarCanvas.rgbColor(30, 30, 30));
        GameUiDrawUtil.drawUiTextAligned(canvas, RETAIL_DEBUG_BUTTON_LABEL, 120, RETAIL_DEBUG_BUTTON_LABEL_Y, -1);
        if (isRetailDebugButtonFocused()) {
            GameUiDrawUtil.blitSprite(
                    canvas,
                    GameSimulation.textures.mainUiSpriteSheet,
                    ((GameSimulation.clock.animTick / 3) % 2) + 152,
                    RETAIL_DEBUG_BUTTON_TOP_Y + 5,
                    66,
                    0,
                    16,
                    10);
        }
    }

    static int flatRowIndexForPageRow(int pageRowIndex) {
        return (GameSimulation.menuNav.pageIndex * ROWS_PER_PAGE) + pageRowIndex;
    }

    static int selectedFlatRowIndex() {
        return flatRowIndexForPageRow(GameSimulation.menuNav.listRowIndex);
    }

    static int pageCount() {
        return ((DevelopDebugMenuRegistry.ROW_COUNT - 1) / ROWS_PER_PAGE) + 1;
    }

    private static void drawScrollArrows(IkarCanvas canvas) {
        GameDataArchive.createWidgetWithCell(canvas, 1, 30 - ((GameSimulation.clock.animTick / 2) % 3), 50, 4, 8, 16);
        GameDataArchive.createWidgetWithCell(canvas, 1, ((GameSimulation.clock.animTick / 2) % 3) + 206, 50, 4, 8, 18);
    }

    private static String menuTitle() {
        String title = "Debug";
        if (pageCount() <= 1) {
            return title;
        }
        return title + " " + (GameSimulation.menuNav.pageIndex + 1) + "/" + pageCount();
    }
}
