package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Weekly dev-contract offer or accepted contract in progress ({@link DevContractState#contractSlots}, 32 entries).
 * Loaded from zz_data {@code AddAnken} (案件) blueprints — a side dev job, not a game-engine product.
 */
public final class DevContractSlot {

    public int slotState;
    public int blueprintId;
    public int contractPayMan;
    public int upgradeWeeksRemaining;
    public int contractSaveReservedInt;
    public int contractOfferCountdownWeeks;
    public final int[] upgradeStatTargets = new int[5];

    public void readFromSave(DataInputStream in) throws IOException {
        slotState = in.readInt();
        if (slotState == 0) {
            return;
        }
        blueprintId = in.readInt();
        contractPayMan = in.readInt();
        upgradeWeeksRemaining = in.readInt();
        contractSaveReservedInt = in.readInt();
        contractOfferCountdownWeeks = in.readInt();
        for (int statTargetIndex = 0; statTargetIndex < upgradeStatTargets.length; statTargetIndex++) {
            upgradeStatTargets[statTargetIndex] = in.readInt();
        }
    }

    public void writeToSave(DataOutputStream out) throws IOException {
        out.writeInt(slotState);
        if (slotState == 0) {
            return;
        }
        out.writeInt(blueprintId);
        out.writeInt(contractPayMan);
        out.writeInt(upgradeWeeksRemaining);
        out.writeInt(contractSaveReservedInt);
        out.writeInt(contractOfferCountdownWeeks);
        for (int statTargetIndex = 0; statTargetIndex < upgradeStatTargets.length; statTargetIndex++) {
            out.writeInt(upgradeStatTargets[statTargetIndex]);
        }
    }
}
