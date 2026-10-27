package game;

/** Shared list/picker navigation for menu screens ({@link MenuUiState#menuNav}). */
public final class MenuNavigationState {

    public int pageIndex;
    public int scrollOffset;
    public int pickerIndex;
    public int listRowIndex;
    public int listItemCount;
    public int retrainJobCount;
    public final int[] listItemIds = new int[256];
    public final ScreenMenuState[] screenStates = new ScreenMenuState[64];

    public MenuNavigationState() {
        for (int screenMenuStateIndex = 0; screenMenuStateIndex < screenStates.length; screenMenuStateIndex++) {
            screenStates[screenMenuStateIndex] = new ScreenMenuState();
        }
    }
}
