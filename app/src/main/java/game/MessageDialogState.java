package game;

import java.util.Vector;
import ikar.android.util.IkarStringUtil;
import ikar.android.util.UiStringTable;

/** Message / announcement dialog state ({@link DialogUiState#message}). */
public final class MessageDialogState {

    public static final int STANDARD_LINES_PER_PAGE = 4;

    public static final int RELEASE_LINES_PER_PAGE = 3;

    public int dialogPortraitSlotIndex;
    public int dialogPortraitSlotWriteIndex;

    public int messageLineCount;
    public int messageWrapWidthChars;
    public int messageScrollPageIndex;
    public int messagePortraitBodyId;
    public int messagePortraitFaceId;
    public int messageReturnScreenId;
    public int pendingMessageActionId;
    public int messageMoneyRewardMan;
    public int messageMoneyReasonCode;
    public String messageOkButtonLabel;
    public int messageScrollSavedPageIndex;
    public int messagePortraitCompactLayout;
    public int messageAdvanceBlinkTick;

    public int messagePortraitPickIndex = -1;

    public String[] messageLineBuffer = new String[64];

    public final DialogPortraitSlot[] dialogPortraitSlots = new DialogPortraitSlot[16];

    public MessageDialogState() {
        for (int slotIndex = 0; slotIndex < dialogPortraitSlots.length; slotIndex++) {
            dialogPortraitSlots[slotIndex] = new DialogPortraitSlot();
        }
    }

    public void showDialog(GameSimulation sim, String messageText, int returnScreenId) {
        open(sim, messageText, returnScreenId, 1, 14, 4, "-2", -2, -2);
    }

    public void showAnnouncement(GameSimulation sim, String announcementText, int wrapColumnCount, int linesPerPage) {
        open(sim, announcementText, 0, 0, wrapColumnCount, linesPerPage, "", -1, -1);
    }

    public synchronized void open(GameSimulation sim, String messageText, int returnScreenId,
            int openMessageScreenFlag, int wrapColumnCount, int linesPerPage, String okButtonLabel,
            int portraitBodyId, int portraitFaceId) {
        int messageLineWidthPx;
        boolean messageParseDone = false;
        messageLineCount = 0;
        GameSimulation.input.keyDownFlag = 0;
        GameSimulation.devProject.staffPickerDismissFlag = -1;
        messageOkButtonLabel = okButtonLabel;
        if (okButtonLabel.equals("-2")) {
            messageOkButtonLabel = GameSimulation.zzData.str(ZzDataStringId.SECRETARY);
        }
        messagePortraitBodyId = portraitBodyId;
        messagePortraitFaceId = portraitFaceId;
        messageLineBuffer = new String[80];
        if (UiStringTable.isJapaneseLocale()) {
            int messageCharIndex = 0;
            int lineStartIndex = 0;
            while (!messageParseDone) {
                if (messageCharIndex >= messageText.length()) {
                    messageLineBuffer[messageLineCount++] = messageText.substring(lineStartIndex, messageCharIndex);
                    messageParseDone = true;
                } else if (messageText.substring(messageCharIndex, messageCharIndex + 1).equals("|")) {
                    messageLineBuffer[messageLineCount++] = messageText.substring(lineStartIndex, messageCharIndex);
                    lineStartIndex = messageCharIndex + 1;
                } else if (messageText.substring(messageCharIndex, messageCharIndex + 1).equals("/")) {
                    messageLineBuffer[messageLineCount++] = messageText.substring(lineStartIndex, messageCharIndex);
                    if (messageLineCount % linesPerPage != 0) {
                        int pagePadLineCount = linesPerPage - (messageLineCount % linesPerPage);
                        for (int pagePadLineIndex = 0; pagePadLineIndex < pagePadLineCount; pagePadLineIndex++) {
                            messageLineBuffer[messageLineCount++] = "";
                        }
                    }
                    lineStartIndex = messageCharIndex + 1;
                } else if (GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(
                        messageText.substring(lineStartIndex, messageCharIndex)) >= wrapColumnCount * 12) {
                    if (GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(
                            messageText.substring(lineStartIndex, messageCharIndex)) > wrapColumnCount * 12) {
                        messageLineBuffer[messageLineCount++] =
                                messageText.substring(lineStartIndex, messageCharIndex - 1);
                        lineStartIndex = messageCharIndex - 1;
                    } else {
                        messageLineBuffer[messageLineCount++] =
                                messageText.substring(lineStartIndex, messageCharIndex);
                        lineStartIndex = messageCharIndex;
                    }
                }
                messageCharIndex++;
            }
        } else {
            int savedFontSizeTierIndex = GameSimulation.viewport.uiFontRenderer.getFontSizeTierIndex();
            GameSimulation.viewport.uiFontRenderer.setFontSizeTier(10);
            String[] tabSplitParagraphs =
                    IkarStringUtil.splitString(messageText.replace(" ", "\t"), "\t", true);
            Vector pipeSplitTokenQueue = new Vector();
            for (String paragraphToken : tabSplitParagraphs) {
                String[] pipeSplitLines = IkarStringUtil.splitAndTrim(paragraphToken, "|");
                for (String pipeSplitLine : pipeSplitLines) {
                    pipeSplitTokenQueue.addElement(pipeSplitLine);
                    pipeSplitTokenQueue.addElement("|");
                }
                if (pipeSplitTokenQueue.size() > 0) {
                    pipeSplitTokenQueue.removeElementAt(pipeSplitTokenQueue.size() - 1);
                }
            }
            Vector layoutTokenQueue = new Vector();
            for (int pipeQueueScanIndex = 0; pipeQueueScanIndex < pipeSplitTokenQueue.size(); pipeQueueScanIndex++) {
                for (String slashSplitSegment : IkarStringUtil.splitAndTrim(
                        (String) pipeSplitTokenQueue.elementAt(pipeQueueScanIndex), "/")) {
                    layoutTokenQueue.addElement(slashSplitSegment);
                    layoutTokenQueue.addElement("/");
                }
                if (layoutTokenQueue.size() > 0) {
                    layoutTokenQueue.removeElementAt(layoutTokenQueue.size() - 1);
                }
            }
            int currentLineWidthPx = 0;
            int layoutTokenIndex = 0;
            while (layoutTokenIndex < layoutTokenQueue.size()) {
                String layoutToken = (String) layoutTokenQueue.elementAt(layoutTokenIndex);
                if (layoutToken.equals("|")) {
                    messageLineCount++;
                    messageLineWidthPx = 0;
                } else if (layoutToken.equals("/")) {
                    messageLineCount++;
                    if (messageLineCount % linesPerPage != 0) {
                        int pagePadLineCount = linesPerPage - (messageLineCount % linesPerPage);
                        for (int pagePadLineIndex = 0; pagePadLineIndex < pagePadLineCount; pagePadLineIndex++) {
                            messageLineBuffer[messageLineCount++] = "";
                        }
                    }
                    messageLineWidthPx = 0;
                } else {
                    int lineWidthWithToken =
                            currentLineWidthPx + GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(layoutToken);
                    if (lineWidthWithToken > wrapColumnCount * 12) {
                        messageLineCount++;
                        messageLineBuffer[messageLineCount] = layoutToken + " ";
                        messageLineWidthPx =
                                GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(layoutToken + " ");
                    } else {
                        if (messageLineBuffer[messageLineCount] == null) {
                            messageLineBuffer[messageLineCount] = "";
                        }
                        StringBuilder lineAppendBuilder = new StringBuilder();
                        lineAppendBuilder.append(messageLineBuffer[messageLineCount]).append(layoutToken).append(" ");
                        messageLineBuffer[messageLineCount] = lineAppendBuilder.toString();
                        messageLineWidthPx =
                                GameSimulation.viewport.uiFontRenderer.measureTextWidthPx(" ") + lineWidthWithToken;
                    }
                }
                layoutTokenIndex++;
                currentLineWidthPx = messageLineWidthPx;
            }
            messageLineCount++;
            GameSimulation.viewport.uiFontRenderer.setFontSizeTier(savedFontSizeTierIndex);
        }
        for (int trailingPadLineIndex = 0; trailingPadLineIndex < linesPerPage; trailingPadLineIndex++) {
            messageLineBuffer[messageLineCount + trailingPadLineIndex] = "";
        }
        messageScrollPageIndex = 0;
        messageWrapWidthChars = 0;
        messageReturnScreenId = returnScreenId;
        if (openMessageScreenFlag == 1) {
            GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_MESSAGE;
        }
    }

    public boolean isOpen() {
        return GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_MESSAGE;
    }

    public void resetForNewGame() {
        messageScrollPageIndex = 0;
        messageWrapWidthChars = 0;
        pendingMessageActionId = 0;
    }

    public void clearPendingAction() {
        pendingMessageActionId = 0;
    }

    public void clearPortraitPicker() {
        messagePortraitCompactLayout = 0;
        messagePortraitPickIndex = -1;
    }

    public void applyMoneyReward(GameSimulation sim) {
        if (messageMoneyRewardMan != 0) {
            sim.economy.addMoney(messageMoneyRewardMan, messageMoneyReasonCode);
            messageMoneyRewardMan = 0;
        }
    }

    public int currentPageLineLength(int linesPerPage) {
        int pageBase = messageScrollPageIndex * linesPerPage;
        int lineLength = 0;
        for (int lineIndex = 0; lineIndex < linesPerPage; lineIndex++) {
            String line = messageLineBuffer[pageBase + lineIndex];
            if (line != null) {
                lineLength += line.length();
            }
        }
        return lineLength;
    }

    public boolean advanceScrollPageIfNeeded(int linesPerPage) {
        int lineLength = currentPageLineLength(linesPerPage);
        if (lineLength > messageWrapWidthChars) {
            messageWrapWidthChars = lineLength;
            return true;
        }
        messageWrapWidthChars = 0;
        if (messageScrollPageIndex < (messageLineCount - 1) / linesPerPage) {
            messageScrollPageIndex++;
            return true;
        }
        return false;
    }

    public void forceCloseWithoutPendingAction(GameSimulation sim) {
        if (!isOpen()) {
            return;
        }
        messageScrollPageIndex = 0;
        messageWrapWidthChars = 0;
        GameSimulation.screenNav.screenId = messageReturnScreenId;
        clearPendingAction();
        applyMoneyReward(sim);
    }

    public void finishStandardDismissal(GameSimulation sim) {
        messageScrollPageIndex = 0;
        GameSimulation.screenNav.screenId = messageReturnScreenId;
        applyMoneyReward(sim);
    }
}
