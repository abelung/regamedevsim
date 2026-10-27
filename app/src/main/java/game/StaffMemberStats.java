package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Staff skill profile: 5 axes (program/scenario/graphics/sound + bugs). */
public final class StaffMemberStats {

    public static final int AXIS_COUNT = 5;

    public final StaffStatAxis[] axes = new StaffStatAxis[AXIS_COUNT];

    public StaffMemberStats() {
        for (int axisIndex = 0; axisIndex < axes.length; axisIndex++) {
            axes[axisIndex] = new StaffStatAxis();
        }
    }

    public void readFromSave(DataInputStream in) throws IOException {
        for (int axisIndex = 0; axisIndex < axes.length; axisIndex++) {
            axes[axisIndex].readFromSave(in);
        }
    }

    public void writeToSave(DataOutputStream out) throws IOException {
        for (int axisIndex = 0; axisIndex < axes.length; axisIndex++) {
            axes[axisIndex].writeToSave(out);
        }
    }
}
