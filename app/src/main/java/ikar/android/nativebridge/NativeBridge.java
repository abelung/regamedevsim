package ikar.android.nativebridge;

import java.util.Vector;

public abstract class NativeBridge {

    protected static NativeBridge nativeBridgeInstance;

    public int pendingNativeEventCount;

    public boolean nativeBridgeErrorFlag;

    protected boolean nativeBridgeSuspended;

    protected Vector primaryEventCounterVector;

    protected Vector secondaryEventCounterVector;

    public static NativeBridge getInstance() {
        return nativeBridgeInstance;
    }

    private void tallyNamedEvent(int vectorIndex, String eventName) {
        Vector eventCounterVector = vectorIndex == 0 ? this.primaryEventCounterVector : this.secondaryEventCounterVector;
        NativeBridgeEventCounter matchedEventCounter = null;
        int eventScanIndex = 0;
        while (eventScanIndex < eventCounterVector.size() && matchedEventCounter == null) {
            NativeBridgeEventCounter eventCounter = (NativeBridgeEventCounter) eventCounterVector.elementAt(eventScanIndex);
            if (eventName.equals(eventCounter.eventName)) {
                matchedEventCounter = eventCounter;
            }
            eventScanIndex++;
        }
        if (matchedEventCounter == null) {
            matchedEventCounter = new NativeBridgeEventCounter(eventName);
            eventCounterVector.addElement(matchedEventCounter);
        }
        matchedEventCounter.eventCount++;
    }

    public final void suspendNativeBridge() {
        this.nativeBridgeSuspended = false;
    }

    /** Per-tick idle hook invoked by the scene runner. */
    public final void onSceneTickIdle() {
    }
}
