package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Deferred office/game event queue and dispatch scratch ({@link GameSimulation#processDeferredGameEventQueue}). */
public final class DeferredGameEventState {

    public int pendingEventSlotIndex;

    public int deferredGameEventArg;

    public int tutorialEventPendingCount;

    public final GameEventQueueEntry[] queue = new GameEventQueueEntry[32];

    public DeferredGameEventState() {
        for (int queueIndex = 0; queueIndex < queue.length; queueIndex++) {
            queue[queueIndex] = new GameEventQueueEntry();
        }
    }

    public void enqueueGameEvent(DeferredGameEventKind eventKind, int arg1, int arg2) {
        enqueueGameEvent(eventKind.id, arg1, arg2);
    }

    public void enqueueGameEvent(int eventType, int arg1, int arg2) {
        if (DeferredGameEventKind.fromId(eventType) == DeferredGameEventKind.BOOTH_MID_FLOOR_TRAINING
                && GameSimulation.getPendingDevAssignGamePhaseId() >= 0) {
            return;
        }
        for (int queueSlotIndex = 0; queueSlotIndex < queue.length; queueSlotIndex++) {
            if (queue[queueSlotIndex].isEmpty()) {
                queue[queueSlotIndex].eventType = eventType;
                queue[queueSlotIndex].arg1 = arg1;
                queue[queueSlotIndex].arg2 = arg2;
                return;
            }
        }
    }

    public boolean isQueued(DeferredGameEventKind eventKind) {
        for (int queueSlotIndex = 0; queueSlotIndex < queue.length; queueSlotIndex++) {
            if (queue[queueSlotIndex].isKind(eventKind)) {
                return true;
            }
        }
        return false;
    }

    public void clearQueued(DeferredGameEventKind eventKind) {
        for (int queueSlotIndex = 0; queueSlotIndex < queue.length; queueSlotIndex++) {
            if (queue[queueSlotIndex].isKind(eventKind)) {
                queue[queueSlotIndex].clear();
            }
        }
    }

    public void refreshTutorialPendingCount() {
        tutorialEventPendingCount = 0;
        for (int queueScanIndex = 0; queueScanIndex < queue.length; queueScanIndex++) {
            if (!queue[queueScanIndex].isEmpty()) {
                tutorialEventPendingCount++;
            }
        }
    }

    public void readQueueFromSave(DataInputStream in) throws IOException {
        for (int gameEventIndex = 0; gameEventIndex < queue.length; gameEventIndex++) {
            queue[gameEventIndex].readFromSave(in);
        }
    }

    public void writeQueueToSave(DataOutputStream out) throws IOException {
        for (int gameEventIndex = 0; gameEventIndex < queue.length; gameEventIndex++) {
            queue[gameEventIndex].writeToSave(out);
        }
    }
}
