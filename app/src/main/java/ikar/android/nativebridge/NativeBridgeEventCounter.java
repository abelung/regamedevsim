package ikar.android.nativebridge;

/** Named event tally entry used by {@link NativeBridge} native bridge vectors. */
public final class NativeBridgeEventCounter {

    public String eventName;

    public long eventCount;

    public NativeBridgeEventCounter() {
    }

    public NativeBridgeEventCounter(String eventName) {
        this.eventName = eventName;
        this.eventCount = 0L;
    }

    public final String toString() {
        return this.eventName + (this.eventCount >= 0 ? "+" : "") + this.eventCount;
    }
}
