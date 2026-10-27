package game;

import gameui.GameDataArchive;
import ikar.android.util.UiStringTable;
import kui.IkarCanvas;

/** Draw and input for job-fair recruit result ({@link GameSimulation#SCREEN_JOB_FAIR_RECRUIT}). */
final class JobFairRecruitScreenDrawer {

    @FunctionalInterface
    interface TitleBarDraw {
        void draw(IkarCanvas canvas, int barWidth, int barHeight, int yOffset, String titleText);
    }

    @FunctionalInterface
    interface PanelDraw {
        void draw(IkarCanvas canvas, int panelLeft, int panelTop, int panelRight, int panelBottom);
    }

    @FunctionalInterface
    interface AfterDismiss {
        void run();
    }

    private JobFairRecruitScreenDrawer() {
    }

    static void draw(IkarCanvas canvas, TitleBarDraw titleBar, PanelDraw panel) {
        int messagePageCount = GameSimulation.jobFair.recruitMessageLastPageIndex() + 1;
        String titleSuffix = (GameSimulation.message.messageScrollPageIndex + 1) + "/" + messagePageCount;
        if (GameSimulation.events.pendingEventSlotIndex < 40) {
            titleBar.draw(canvas, 192, 186, 11, GameSimulation.zzData.strings[2056] + titleSuffix);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.pcSpriteSheet, 31, 61, 0, 193, 178, 25);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.pcSpriteSheet, 178, 60, 139, 137, 29, 23);
        } else {
            titleBar.draw(canvas, 192, 186, 11, GameSimulation.zzData.strings[2055] + titleSuffix);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.pcSpriteSheet, 31, 61, 0, 193, 178, 25);
            GameUiDrawUtil.blitSprite(canvas, GameSimulation.textures.pcSpriteSheet, 178, 60, 168, 137, 29, 23);
        }
        GameDataArchive.createWidgetWithCell(canvas, 1, 34 - ((GameSimulation.clock.animTick / 2) % 3), 44, 4, 8, 16);
        GameDataArchive.createWidgetWithCell(canvas, 1, ((GameSimulation.clock.animTick / 2) % 3) + 202, 44, 4, 8, 18);
        canvas.setDrawColor(IkarCanvas.rgbColor(60, 100, 200));
        if (UiStringTable.isJapaneseLocale()) {
            GameUiDrawUtil.drawUiTextAligned(canvas, GameSimulation.scrollingBanner.randomEventBannerText, 108, 80, -1);
        } else {
            GameUiDrawUtil.drawSmallUiTextAligned(canvas, GameSimulation.scrollingBanner.randomEventBannerText, 108, 80, -1);
        }
        panel.draw(canvas, 31, 90, 209, 216);
        canvas.setDrawColor(IkarCanvas.rgbColor(0, 0, 60));
        drawMessagePage(canvas);
        GameDataArchive.createWidgetWithCell(canvas, 4, 0, 90, 240, 126, 20);
    }

    static void handleInput(AfterDismiss afterDismiss) {
        if (GameSimulation.input.actionCode == GameInputState.INPUT_DOWN
                || GameSimulation.input.actionCode == GameInputState.INPUT_BACK) {
            GameSimulation.jobFair.advanceRecruitMessagePage(GameSimulation.input.actionCode);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_LEFT) {
            GameSimulation.jobFair.scrollRecruitMessagePage(-1);
        }
        if (GameSimulation.input.actionCode == GameInputState.INPUT_CANCEL) {
            GameSimulation.jobFair.dismissRecruitScreen();
            afterDismiss.run();
        }
    }

    private static void drawMessagePage(IkarCanvas canvas) {
        int linesPerPage = JobFairState.RECRUIT_MESSAGE_LINES_PER_PAGE;
        int pageStartLine = GameSimulation.message.messageScrollPageIndex * linesPerPage;
        if (UiStringTable.isJapaneseLocale()) {
            for (int messageLineRowIndex = 0; messageLineRowIndex < linesPerPage; messageLineRowIndex++) {
                if (GameSimulation.message.messageLineCount > pageStartLine + messageLineRowIndex) {
                    GameUiDrawUtil.drawUiText(
                            canvas,
                            GameSimulation.message.messageLineBuffer[pageStartLine + messageLineRowIndex],
                            42,
                            (messageLineRowIndex * 18) + 114);
                }
            }
        } else {
            for (int messageLineRowIndex = 0; messageLineRowIndex < linesPerPage; messageLineRowIndex++) {
                if (GameSimulation.message.messageLineCount > pageStartLine + messageLineRowIndex) {
                    GameUiDrawUtil.drawSmallUiText(
                            canvas,
                            GameSimulation.message.messageLineBuffer[pageStartLine + messageLineRowIndex],
                            42,
                            (messageLineRowIndex * 18) + 114);
                }
            }
        }
    }
}
