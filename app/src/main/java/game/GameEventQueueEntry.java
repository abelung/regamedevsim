package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Deferred game event queue slot (32 entries). Empty when eventType == 0. */
public final class GameEventQueueEntry {

    public int eventType;
    public int arg1;
    public int arg2;

    public boolean isEmpty() {
        return eventType == 0;
    }

    public boolean isKind(DeferredGameEventKind kind) {
        return kind.matches(eventType);
    }

    public void setKind(DeferredGameEventKind kind) {
        eventType = kind.id;
    }

    public void clear() {
        eventType = 0;
    }

    public void readFromSave(DataInputStream in) throws IOException {
        eventType = in.readInt();
        arg1 = in.readInt();
        arg2 = in.readInt();
    }

    public void writeToSave(DataOutputStream out) throws IOException {
        out.writeInt(eventType);
        out.writeInt(arg1);
        out.writeInt(arg2);
    }
}
