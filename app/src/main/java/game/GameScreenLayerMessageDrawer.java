package game;

import gameui.GameDataArchive;
import kui.IkarCanvas;
import kui.IkarFontContext;
import kui.RichTextLayout;

/** Message / confirm dialog renderer for uiLayerMode 0 and 2. */
final class GameScreenLayerMessageDrawer {

    @FunctionalInterface
    interface TitleBarDraw {
        void draw(IkarCanvas canvas, int barWidth, int barHeight, int yOffset, String titleText);
    }

    @FunctionalInterface
    interface PanelDraw {
        void draw(IkarCanvas canvas, int panelLeft, int panelTop, int panelRight, int panelBottom);
    }

    static final class DrawContext {
        final String messageText;
        final String[] buttonLabels;
        final int selectedButtonIndex;
        final TitleBarDraw titleBar;
        final PanelDraw panel;

        DrawContext(
                String messageText,
                String[] buttonLabels,
                int selectedButtonIndex,
                TitleBarDraw titleBar,
                PanelDraw panel) {
            this.messageText = messageText;
            this.buttonLabels = buttonLabels;
            this.selectedButtonIndex = selectedButtonIndex;
            this.titleBar = titleBar;
            this.panel = panel;
        }
    }

    private GameScreenLayerMessageDrawer() {
    }

    static void draw(IkarCanvas canvas, DrawContext ctx) {
        ctx.titleBar.draw(canvas, 210, 110, 0, "Message");
        ctx.panel.draw(canvas, 26, 90, 213, 148);
        RichTextLayout.drawCachedStyledText(canvas, ctx.messageText, IkarCanvas.rgbColor(37, 35, 54));
        IkarFontContext messageButtonFontContext = canvas.copyFontContext();
        float messageButtonMaxWidth = 0.0f;
        for (int messageButtonMeasureIndex = 0; messageButtonMeasureIndex < ctx.buttonLabels.length; messageButtonMeasureIndex++) {
            float messageButtonWidth = messageButtonFontContext.measureTextWidthFloat(ctx.buttonLabels[messageButtonMeasureIndex]);
            if (messageButtonMaxWidth < messageButtonWidth) {
                messageButtonMaxWidth = messageButtonWidth;
            }
        }
        float messageButtonLayoutWidth = messageButtonMaxWidth + 2.0f;
        for (int messageButtonIndex = 0; messageButtonIndex < ctx.buttonLabels.length; messageButtonIndex++) {
            int messageButtonCenterX = (120 - (((ctx.buttonLabels.length - 1) * 65) / 2)) + (messageButtonIndex * 65);
            if (messageButtonIndex == ctx.selectedButtonIndex) {
                canvas.setDrawColorRgb(159, 189, 255);
                canvas.fillRect(((messageButtonCenterX - (messageButtonLayoutWidth / 2.0f)) - 5.0f) - 4.0f, 153.0f, 10.0f + messageButtonLayoutWidth + 8.0f, 16.0f);
            }
            canvas.setDrawColor(IkarCanvas.rgbColor(37, 35, 54));
            canvas.drawTextAligned(ctx.buttonLabels[messageButtonIndex], messageButtonCenterX, 155.0f, 2);
            if (ctx.buttonLabels.length == 1) {
                GameDataArchive.createFullscreenOverlay();
            } else {
                GameDataArchive.createWidgetWithCell(canvas, 2, (int) ((messageButtonCenterX - (messageButtonLayoutWidth / 2.0f)) - 5.0f), 154, (int) (10.0f + messageButtonLayoutWidth), 14, 131072 | messageButtonIndex);
            }
        }
    }
}
