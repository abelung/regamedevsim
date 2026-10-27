package game;

/** Message and yes/no confirm overlay state ({@link ScreenNavigationState#SCREEN_MESSAGE}, {@link ScreenNavigationState#SCREEN_CONFIRM}). */
public final class DialogUiState {

    public final MessageDialogState message = new MessageDialogState();

    public final ConfirmDialogState confirm = new ConfirmDialogState();

    public void resetForNewGame() {
        message.resetForNewGame();
    }

    public void resetConfirm() {
        confirm.dialogKind = 0;
        confirm.dialogChoiceIndex = 0;
        confirm.returnScreenId = ScreenNavigationState.SCREEN_OFFICE;
    }
}
