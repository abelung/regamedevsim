package game;

/** Screen navigation, menu list/picker cursors, and softkey bar labels. */
public final class MenuUiState {

    public final MenuNavigationState menuNav = new MenuNavigationState();

    public final ScreenNavigationState screenNav = new ScreenNavigationState();

    public final SoftkeyBarState softkeyBar = new SoftkeyBarState();

    public void resetToOfficeIdle() {
        screenNav.tutorialPhase = 0;
        screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
        screenNav.pauseOverlayFlag = 0;
    }

    public void resetForReturnToTitle(boolean titleContinueRowSelected) {
        screenNav.closePauseOverlay();
        screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
        screenNav.tutorialPhase = 0;
        menuNav.listRowIndex = titleContinueRowSelected ? 1 : 0;
    }

    public void openPauseOverlay() {
        softkeyBar.pauseMenu.resetPanelScale();
        screenNav.pauseOverlayFlag = 1;
        screenNav.pauseMenuCursorIndex = ScreenNavigationState.PAUSE_MENU_DEVELOP;
        menuNav.listRowIndex = 0;
    }
}
