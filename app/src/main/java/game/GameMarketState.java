package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Global game market: genre trends, expo platform slots, and release-list queries ({@link SalesAnalyticsState#market}). */
public final class GameMarketState {

    public int[] genrePopularityPoints = new int[8];

    public final PlatformAwardSlotState[] platformAwardSlots =
            new PlatformAwardSlotState[ReleaseCutsceneState.RELEASE_CUTSCENE_PLATFORM_SLOT_COUNT];

    public final MarketListState list = new MarketListState();

    public GameMarketState() {
        for (int platformAwardSlotIndex = 0; platformAwardSlotIndex < platformAwardSlots.length; platformAwardSlotIndex++) {
            platformAwardSlots[platformAwardSlotIndex] = new PlatformAwardSlotState();
        }
    }

    public void readGenrePopularityPointsFromSave(DataInputStream in) throws IOException {
        for (int genreIndex = 0; genreIndex < genrePopularityPoints.length; genreIndex++) {
            genrePopularityPoints[genreIndex] = in.readInt();
        }
    }

    public void writeGenrePopularityPointsToSave(DataOutputStream out) throws IOException {
        for (int genreIndex = 0; genreIndex < genrePopularityPoints.length; genreIndex++) {
            out.writeInt(genrePopularityPoints[genreIndex]);
        }
    }

    public void readPlatformAwardSlotsFromSave(DataInputStream in) throws IOException {
        for (int platformSlotIndex = 0; platformSlotIndex < platformAwardSlots.length; platformSlotIndex++) {
            platformAwardSlots[platformSlotIndex].readFromSave(in);
        }
    }

    public void writePlatformAwardSlotsToSave(DataOutputStream out) throws IOException {
        for (int platformSlotIndex = 0; platformSlotIndex < platformAwardSlots.length; platformSlotIndex++) {
            platformAwardSlots[platformSlotIndex].writeToSave(out);
        }
    }
}
