package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Player perk unlock flags, year-event short flags, and sim counter slots ({@link PerkCounterSlot}). */
public final class PerkProgressState {

    public final PlayerPerkFlags playerPerkFlags = new PlayerPerkFlags();

    public final short[] perkShortFlags = new short[80];

    public final int[] perkCounterFlags = new int[200];

    boolean isDevBurnoutInactive() {
        return playerPerkFlags.devBurnout == 0;
    }

    void armDevBurnout() {
        playerPerkFlags.devBurnout = 1;
    }

    boolean isDevBurnoutEventDelayActive() {
        return perkCounterFlags[PerkCounterSlot.DEV_BURNOUT_EVENT_DELAY.index] > 0;
    }

    public void readSimFlagArraysFromSave(DataInputStream in) throws IOException {
        for (int perkShortIndex = 0; perkShortIndex < perkShortFlags.length; perkShortIndex++) {
            perkShortFlags[perkShortIndex] = in.readShort();
        }
        for (int perkCounterIndex = 0; perkCounterIndex < perkCounterFlags.length; perkCounterIndex++) {
            perkCounterFlags[perkCounterIndex] = in.readInt();
        }
    }

    public void writeSimFlagArraysToSave(DataOutputStream out) throws IOException {
        for (int perkShortIndex = 0; perkShortIndex < perkShortFlags.length; perkShortIndex++) {
            out.writeShort(perkShortFlags[perkShortIndex]);
        }
        for (int perkCounterIndex = 0; perkCounterIndex < perkCounterFlags.length; perkCounterIndex++) {
            out.writeInt(perkCounterFlags[perkCounterIndex]);
        }
    }
}
