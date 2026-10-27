package game;

/** Softkey/touch input dispatch, repeat timing, and validated text-input mode. */
public final class GameInputState {

    public static final int INPUT_NONE = 0;
    public static final int INPUT_UP = 1;
    public static final int INPUT_DOWN = 2;
    public static final int INPUT_RIGHT = 3;
    public static final int INPUT_LEFT = 4;
    public static final int INPUT_OK = 5;
    public static final int INPUT_CANCEL = 6;
    public static final int INPUT_BACK = 7;
    public static final int INPUT_MENU = 107;

    public static final int HOLD_REPEAT_DISABLED = -999;

    public static final int SOFTKEY_BIT_LEFT = 1 << 16;
    public static final int SOFTKEY_BIT_UP = 1 << 17;
    public static final int SOFTKEY_BIT_DOWN = 1 << 18;
    public static final int SOFTKEY_BIT_RIGHT = 1 << 19;

    public static final int SOFTKEY_BIT_LANDSCAPE_UP = 1 << 2;
    public static final int SOFTKEY_BIT_LANDSCAPE_LEFT = 1 << 4;
    public static final int SOFTKEY_BIT_LANDSCAPE_BACK = 1 << 5;
    public static final int SOFTKEY_BIT_LANDSCAPE_DOWN = 1 << 6;
    public static final int SOFTKEY_BIT_LANDSCAPE_RIGHT = 1 << 8;

    public static final int SOFTKEY_BIT_BACK_KEY = 1 << 20;
    public static final int SOFTKEY_BIT_OK = 1 << 21;
    public static final int SOFTKEY_BIT_CANCEL = 1 << 22;

    public int actionCode;
    public int holdTickCount;
    public int keyDownFlag;
    public int repeatEventsPending;
    public int dispatchEnabled;
    public int textInputMode;
    public int backKeyHandledFlag;

    public int previousKeyBitmask;

    public void clearAction() {
        actionCode = INPUT_NONE;
        holdTickCount = 0;
    }

    public void suppressHoldRepeat() {
        holdTickCount = HOLD_REPEAT_DISABLED;
    }

    public void resetForNewGameSession() {
        dispatchEnabled = 1;
        textInputMode = 0;
        suppressHoldRepeat();
        actionCode = INPUT_NONE;
        keyDownFlag = 0;
        repeatEventsPending = 0;
        backKeyHandledFlag = 0;
        previousKeyBitmask = 0;
    }

    public void tickHoldRepeat(GameSimulation sim) {
        if (actionCode <= INPUT_NONE || actionCode == INPUT_MENU || textInputMode != 0) {
            return;
        }
        holdTickCount++;
        boolean dispatchRepeat = holdTickCount == 1
                || (holdTickCount >= 10
                && actionCode != INPUT_OK
                && actionCode != INPUT_CANCEL
                && actionCode != INPUT_BACK);
        if (dispatchRepeat) {
            repeatEventsPending++;
            sim.dispatchInputAction();
        }
        if (keyDownFlag <= 0 && repeatEventsPending > 0) {
            clearAction();
        }
    }
}
