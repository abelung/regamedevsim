package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Office sim speed, device compat flags, and per-frame tick budget ({@link GameSimulation#simPerf}). */
public final class SimulationPerfState {

    public int officeSpeedMode;

    public int simTickBudgetPercent;

    public int inputLayoutProfile;

    public int tickBudgetThrottle;

    public final int[] reservedCompatFlags = new int[3];

    public boolean fastForwardSimFlag;

    int minFrameTimeBudgetMs = Integer.MAX_VALUE;

    int maxFrameTimeBudgetMs = Integer.MAX_VALUE;

    public enum OfficeSpeedMode {
        NORMAL(0),
        FAST(1);

        public final int id;

        OfficeSpeedMode(int id) {
            this.id = id;
        }

        public boolean matches(int mode) {
            return this.id == mode;
        }
    }

    public enum InputLayoutProfile {
        PORTRAIT(0),
        DEVICE_COMPAT(1);

        public final int id;

        InputLayoutProfile(int id) {
            this.id = id;
        }

        public boolean matches(int profile) {
            return this.id == profile;
        }
    }

    public enum TickBudgetThrottle {
        NORMAL(0),
        BOOST(1),
        DISABLE(2);

        public final int id;

        TickBudgetThrottle(int id) {
            this.id = id;
        }

        public boolean matches(int throttle) {
            return this.id == throttle;
        }
    }

    public boolean isOfficeSpeedFast() {
        return OfficeSpeedMode.FAST.matches(officeSpeedMode);
    }

    public boolean isOfficeSpeedNormal() {
        return OfficeSpeedMode.NORMAL.matches(officeSpeedMode);
    }

    public boolean isPortraitInputLayout() {
        return InputLayoutProfile.PORTRAIT.matches(inputLayoutProfile);
    }

    public boolean isDeviceCompatInputLayout() {
        return inputLayoutProfile > InputLayoutProfile.PORTRAIT.id;
    }

    public boolean isDeviceCompatQaProfile() {
        return InputLayoutProfile.DEVICE_COMPAT.matches(inputLayoutProfile);
    }

    public void updateTickBudgetPercent() {
        simTickBudgetPercent = 50;
        if (isOfficeSpeedFast()
                && GameSimulation.screenNav.screenId == ScreenNavigationState.SCREEN_OFFICE
                && GameSimulation.screenNav.isTutorialIdle()
                && GameSimulation.screenNav.isPauseOverlayClosed()) {
            simTickBudgetPercent = 30;
        }
        if (TickBudgetThrottle.BOOST.matches(tickBudgetThrottle)) {
            simTickBudgetPercent = (simTickBudgetPercent * 500) / 100;
        } else if (TickBudgetThrottle.DISABLE.matches(tickBudgetThrottle) && simTickBudgetPercent <= 50) {
            simTickBudgetPercent = 0;
        }
    }

    public void resetFrameTimeBudget() {
        maxFrameTimeBudgetMs = Integer.MAX_VALUE;
        minFrameTimeBudgetMs = Integer.MAX_VALUE;
    }

    public void writeOfficeSpeedToSave(DataOutputStream out) throws IOException {
        out.writeInt(officeSpeedMode);
    }

    public void readOfficeSpeedFromSave(DataInputStream in) throws IOException {
        officeSpeedMode = in.readInt();
    }
}
