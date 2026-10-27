package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** GOTY / Game Expo winners per platform slot (5 slots × 5 recent titles). */
public final class PlatformReleaseHistoryState {

    public static final int RECENT_RELEASE_COUNT = 5;

    private final PlatformReleaseHistoryEntry[][] byPlatformSlot =
            new PlatformReleaseHistoryEntry[ReleaseCutsceneState.RELEASE_CUTSCENE_PLATFORM_SLOT_COUNT][RECENT_RELEASE_COUNT];

    public PlatformReleaseHistoryState() {
        for (int platformSlotIndex = 0; platformSlotIndex < byPlatformSlot.length; platformSlotIndex++) {
            for (int recentReleaseIndex = 0; recentReleaseIndex < byPlatformSlot[platformSlotIndex].length; recentReleaseIndex++) {
                byPlatformSlot[platformSlotIndex][recentReleaseIndex] = new PlatformReleaseHistoryEntry();
            }
        }
    }

    public PlatformReleaseHistoryEntry entry(int platformSlotIndex, int recentReleaseIndex) {
        return byPlatformSlot[platformSlotIndex][recentReleaseIndex];
    }

    public void prependRelease(int platformSlotIndex, String title, int releaseYear) {
        PlatformReleaseHistoryEntry[] recentReleases = byPlatformSlot[platformSlotIndex];
        for (int shiftIndex = 0; shiftIndex < RECENT_RELEASE_COUNT - 1; shiftIndex++) {
            int destIndex = (RECENT_RELEASE_COUNT - shiftIndex) - 1;
            int sourceIndex = destIndex - 1;
            recentReleases[destIndex].releaseYear = recentReleases[sourceIndex].releaseYear;
            recentReleases[destIndex].title = recentReleases[sourceIndex].title;
        }
        recentReleases[0].releaseYear = releaseYear;
        recentReleases[0].title = title;
    }

    public void clearAllTitles() {
        for (int platformSlotIndex = 0; platformSlotIndex < byPlatformSlot.length; platformSlotIndex++) {
            for (int recentReleaseIndex = 0; recentReleaseIndex < RECENT_RELEASE_COUNT; recentReleaseIndex++) {
                byPlatformSlot[platformSlotIndex][recentReleaseIndex].title = "";
            }
        }
    }

    public void readFromSave(DataInputStream in, int[] ownedEngineLevelBySlot) throws IOException {
        for (int platformSlotIndex = 0; platformSlotIndex < byPlatformSlot.length; platformSlotIndex++) {
            for (int recentReleaseIndex = 0; recentReleaseIndex < RECENT_RELEASE_COUNT; recentReleaseIndex++) {
                PlatformReleaseHistoryEntry entry = byPlatformSlot[platformSlotIndex][recentReleaseIndex];
                entry.title = in.readUTF();
                entry.releaseYear = in.readInt();
            }
            ownedEngineLevelBySlot[platformSlotIndex] = in.readInt();
        }
    }

    public void writeToSave(DataOutputStream out, int[] ownedEngineLevelBySlot) throws IOException {
        for (int platformSlotIndex = 0; platformSlotIndex < byPlatformSlot.length; platformSlotIndex++) {
            for (int recentReleaseIndex = 0; recentReleaseIndex < RECENT_RELEASE_COUNT; recentReleaseIndex++) {
                PlatformReleaseHistoryEntry entry = byPlatformSlot[platformSlotIndex][recentReleaseIndex];
                out.writeUTF(entry.title);
                out.writeInt(entry.releaseYear);
            }
            out.writeInt(ownedEngineLevelBySlot[platformSlotIndex]);
        }
    }
}
