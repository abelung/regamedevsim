package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Weekly dev-contract board ({@code AddAnken}), active contract index, and owned platform levels. */
public final class DevContractState {

    public int activeContractSlotIndex;

    int legacySaveIntBeforeDirector;

    int activeContractSlotCount;

    int completedContractSlotIndex;

    public final DevContractSlot[] contractSlots = new DevContractSlot[32];

    public int[] ownedEngineLevelBySlot = new int[5];

    public DevContractState() {
        for (int contractSlotIndex = 0; contractSlotIndex < contractSlots.length; contractSlotIndex++) {
            contractSlots[contractSlotIndex] = new DevContractSlot();
        }
    }

    public void readContractSlotsFromSave(DataInputStream in) throws IOException {
        activeContractSlotCount = in.readInt();
        for (int contractSlotIndex = 0; contractSlotIndex < contractSlots.length; contractSlotIndex++) {
            contractSlots[contractSlotIndex].readFromSave(in);
        }
    }

    public void writeContractSlotsToSave(DataOutputStream out) throws IOException {
        out.writeInt(activeContractSlotCount);
        for (int contractSlotIndex = 0; contractSlotIndex < contractSlots.length; contractSlotIndex++) {
            contractSlots[contractSlotIndex].writeToSave(out);
        }
    }
}
