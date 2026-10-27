package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Active dev-project stat bars and dev random-event cooldown timers ({@link DevPipelineState#staffDevStats}). */
public final class StaffDevStatsState {
    public static final int RANDOM_EVENT_COOLDOWN_COUNT = 20;

    @Deprecated
    public static final int STAFF_STAT_CREATIVITY = StaffProjectStat.CREATIVITY.id;

    public final ProjectStats stats = new ProjectStats();

    public final int[] devRandomEventCooldowns = new int[RANDOM_EVENT_COOLDOWN_COUNT];

    public static final class ProjectStats {

        public static final int SAVE_SLOT_COUNT = 16;

        public int prog;
        public int scenario;
        public int graph;
        public int sound;
        public int creativity;
        public int fun;
        public int fans;

        private final int[] reserved = new int[SAVE_SLOT_COUNT - 7];

        public int get(int index) {
            switch (index) {
                case 0:
                    return prog;
                case 1:
                    return scenario;
                case 2:
                    return graph;
                case 3:
                    return sound;
                case 4:
                    return creativity;
                case 5:
                    return fun;
                case 6:
                    return fans;
                default:
                    if (index >= 7 && index < SAVE_SLOT_COUNT) {
                        return reserved[index - 7];
                    }
                    return 0;
            }
        }

        public void set(int index, int value) {
            switch (index) {
                case 0:
                    prog = value;
                    return;
                case 1:
                    scenario = value;
                    return;
                case 2:
                    graph = value;
                    return;
                case 3:
                    sound = value;
                    return;
                case 4:
                    creativity = value;
                    return;
                case 5:
                    fun = value;
                    return;
                case 6:
                    fans = value;
                    return;
                default:
                    if (index >= 7 && index < SAVE_SLOT_COUNT) {
                        reserved[index - 7] = value;
                    }
            }
        }

        public void add(int index, int delta) {
            set(index, get(index) + delta);
        }

        public void resetAll() {
            prog = 0;
            scenario = 0;
            graph = 0;
            sound = 0;
            creativity = 0;
            fun = 0;
            fans = 0;
            for (int reservedIndex = 0; reservedIndex < reserved.length; reservedIndex++) {
                reserved[reservedIndex] = 0;
            }
        }

        void writeTo(DataOutputStream out) throws IOException {
            for (int saveSlotIndex = 0; saveSlotIndex < SAVE_SLOT_COUNT; saveSlotIndex++) {
                out.writeInt(get(saveSlotIndex));
            }
        }

        void readFrom(DataInputStream in) throws IOException {
            for (int saveSlotIndex = 0; saveSlotIndex < SAVE_SLOT_COUNT; saveSlotIndex++) {
                set(saveSlotIndex, in.readInt());
            }
        }
    }
    public enum StaffCoreStat {
        PROG(0),
        SCENARIO(1),
        GRAPH(2),
        SOUND(3);

        public static final int COUNT = 4;

        public final int id;

        StaffCoreStat(int id) {
            this.id = id;
        }

        public boolean matches(int statIndex) {
            return this.id == statIndex;
        }

        public int get() {
            switch (this) {
                case PROG:
                    return GameSimulation.staffDevStats.stats.prog;
                case SCENARIO:
                    return GameSimulation.staffDevStats.stats.scenario;
                case GRAPH:
                    return GameSimulation.staffDevStats.stats.graph;
                case SOUND:
                    return GameSimulation.staffDevStats.stats.sound;
                default:
                    return 0;
            }
        }

        public void set(int value) {
            switch (this) {
                case PROG:
                    GameSimulation.staffDevStats.stats.prog = value;
                    return;
                case SCENARIO:
                    GameSimulation.staffDevStats.stats.scenario = value;
                    return;
                case GRAPH:
                    GameSimulation.staffDevStats.stats.graph = value;
                    return;
                case SOUND:
                    GameSimulation.staffDevStats.stats.sound = value;
                    return;
                default:
            }
        }

        public void addClamped(int delta, int min, int max) {
            int value = get() + delta;
            if (value > max) {
                value = max;
            }
            if (value < min) {
                value = min;
            }
            set(value);
        }

        public void addClamped(int delta) {
            addClamped(delta, 0, 100);
        }
    }

    public enum StaffProjectStat {
        CREATIVITY(4),
        FUN(5),
        FANS(6);

        public final int id;

        StaffProjectStat(int id) {
            this.id = id;
        }

        public int get() {
            switch (this) {
                case CREATIVITY:
                    return GameSimulation.staffDevStats.stats.creativity;
                case FUN:
                    return GameSimulation.staffDevStats.stats.fun;
                case FANS:
                    return GameSimulation.staffDevStats.stats.fans;
                default:
                    return 0;
            }
        }

        public void set(int value) {
            switch (this) {
                case CREATIVITY:
                    GameSimulation.staffDevStats.stats.creativity = value;
                    return;
                case FUN:
                    GameSimulation.staffDevStats.stats.fun = value;
                    return;
                case FANS:
                    GameSimulation.staffDevStats.stats.fans = value;
                    return;
                default:
            }
        }

        public void addClamped(int delta, int min, int max) {
            int value = get() + delta;
            if (value > max) {
                value = max;
            }
            if (value < min) {
                value = min;
            }
            set(value);
        }

        public void addClamped(int delta) {
            addClamped(delta, 0, 100);
        }
    }

    public void resetAll() {
        stats.resetAll();
    }

    public void writeTo(DataOutputStream out) throws IOException {
        for (int devEventCooldownIndex = 0; devEventCooldownIndex < devRandomEventCooldowns.length;
                devEventCooldownIndex++) {
            out.writeInt(devRandomEventCooldowns[devEventCooldownIndex]);
        }
        stats.writeTo(out);
    }

    public void readFrom(DataInputStream in) throws IOException {
        for (int devEventCooldownIndex = 0; devEventCooldownIndex < devRandomEventCooldowns.length;
                devEventCooldownIndex++) {
            devRandomEventCooldowns[devEventCooldownIndex] = in.readInt();
        }
        stats.readFrom(in);
    }

    public int getEngineUpgradeStaffStatSum() {
        if (!GameSimulation.devProject.isEngineUpgrade()
                || GameSimulation.devContracts.activeContractSlotIndex < 0
                || GameSimulation.devContracts.activeContractSlotIndex >= GameSimulation.devContracts.contractSlots.length) {
            return 0;
        }
        int engineUpgradeStaffStatSum = 0;
        for (int engineUpgradeSummaryStatIndex = 0; engineUpgradeSummaryStatIndex < StaffCoreStat.COUNT;
                engineUpgradeSummaryStatIndex++) {
            if (GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex]
                    .upgradeStatTargets[engineUpgradeSummaryStatIndex] > 0) {
                engineUpgradeStaffStatSum += stats.get(engineUpgradeSummaryStatIndex);
            }
        }
        return engineUpgradeStaffStatSum;
    }

    public int getEngineUpgradeProgressPercent() {
        if (!GameSimulation.devProject.isEngineUpgrade()
                || GameSimulation.devContracts.activeContractSlotIndex < 0
                || GameSimulation.devContracts.activeContractSlotIndex >= GameSimulation.devContracts.contractSlots.length) {
            return 0;
        }
        int engineUpgradeStatTargetSum = 0;
        int engineUpgradeStaffStatSum = 0;
        for (int engineUpgradeSummaryStatIndex = 0; engineUpgradeSummaryStatIndex < StaffCoreStat.COUNT;
                engineUpgradeSummaryStatIndex++) {
            if (GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex]
                    .upgradeStatTargets[engineUpgradeSummaryStatIndex] > 0) {
                engineUpgradeStatTargetSum += GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex]
                        .upgradeStatTargets[engineUpgradeSummaryStatIndex];
                engineUpgradeStaffStatSum += stats.get(engineUpgradeSummaryStatIndex);
            }
        }
        if (engineUpgradeStatTargetSum <= 0) {
            return 0;
        }
        return (engineUpgradeStaffStatSum * 100) / engineUpgradeStatTargetSum;
    }

    public void clampToActiveDevTargets() {
        if (GameSimulation.devProject.isEngineUpgrade()) {
            capCoreStatsToTargets(
                    GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].upgradeStatTargets);
            return;
        }
        if (GameSimulation.devProject.isTraining()) {
            capCoreStatsToTargets(GameSimulation.devProject.statTargets);
        }
    }

    public void meetEngineUpgradeStatTargets(DevContractSlot contractSlot) {
        for (StaffCoreStat stat : StaffCoreStat.values()) {
            int target = contractSlot.upgradeStatTargets[stat.id];
            if (target > stat.get()) {
                stat.set(target);
            }
        }
    }

    private void capCoreStatsToTargets(int[] statTargets) {
        for (int statIndex = 0; statIndex < StaffCoreStat.COUNT; statIndex++) {
            if (stats.get(statIndex) > statTargets[statIndex]) {
                stats.set(statIndex, statTargets[statIndex]);
            }
        }
    }

    public int clampItemEffectDurationWeeks(int statIndex, int trainingResultOutcomeKind, int effectWeeks) {
        if (GameSimulation.devProject.isEngineUpgrade()) {
            return clampItemEffectDurationWeeksForTargets(statIndex, trainingResultOutcomeKind, effectWeeks,
                    GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex].upgradeStatTargets);
        }
        if (GameSimulation.devProject.isTraining()) {
            return clampItemEffectDurationWeeksForTargets(statIndex, trainingResultOutcomeKind, effectWeeks,
                    GameSimulation.devProject.statTargets);
        }
        if (trainingResultOutcomeKind == 1) {
            int currentStat = stats.get(statIndex);
            if (currentStat + effectWeeks > 999) {
                return 999 - currentStat;
            }
        }
        return effectWeeks;
    }

    private int clampItemEffectDurationWeeksForTargets(
            int statIndex, int trainingResultOutcomeKind, int effectWeeks, int[] statTargets) {
        int currentStat = stats.get(statIndex);
        if (trainingResultOutcomeKind == 1) {
            if (currentStat + effectWeeks > statTargets[statIndex]) {
                return statTargets[statIndex] - currentStat;
            }
        } else if (currentStat - effectWeeks < 0) {
            return currentStat;
        }
        return effectWeeks;
    }

    public void flushStaffDevBubble(int officeEntityIndex, int flushMode) {
        OfficeEntity entity = GameSimulation.office.officeEntities[officeEntityIndex];
        if ((flushMode == 0 || flushMode == 2) && entity.actionAnimFrame > 0) {
            if (entity.workingStatIndex == 5) {
                stats.creativity = stats.creativity - entity.statBubbleValue;
                if (stats.creativity < 0) {
                    stats.creativity = 0;
                }
                GameSimulation.economy.totalDevPoints++;
                if (GameSimulation.perks.perkCounterFlags[PerkCounterSlot.STAFF_MORALE_BOOST.index] > 0) {
                    GameSimulation.perks.perkCounterFlags[PerkCounterSlot.STAFF_MORALE_BOOST.index] =
                            GameSimulation.perks.perkCounterFlags[PerkCounterSlot.STAFF_MORALE_BOOST.index] - 1;
                    GameSimulation.economy.totalDevPoints++;
                }
                GameSimulation.devProject.trainingChairStatLinks[6][0] = 1;
            } else if (entity.workingStatIndex == 6) {
                GameSimulation.economy.totalDevPoints += entity.statBubbleValue;
                GameSimulation.devProject.trainingChairStatLinks[6][0] = 1;
            } else {
                int statIndex = entity.workingStatIndex;
                stats.set(statIndex, stats.get(statIndex) + entity.statBubbleValue);
                GameSimulation.devProject.trainingChairStatLinks[entity.workingStatIndex][0] = 1;
                if (stats.get(entity.workingStatIndex) > 999) {
                    stats.set(entity.workingStatIndex, 999);
                }
                if (GameSimulation.devProject.isEngineUpgrade()) {
                    if (stats.get(entity.workingStatIndex)
                            > GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex]
                                    .upgradeStatTargets[entity.workingStatIndex]) {
                        stats.set(entity.workingStatIndex,
                                GameSimulation.devContracts.contractSlots[GameSimulation.devContracts.activeContractSlotIndex]
                                        .upgradeStatTargets[entity.workingStatIndex]);
                    }
                } else if (GameSimulation.devProject.isTraining()
                        && stats.get(entity.workingStatIndex)
                                > GameSimulation.devProject.statTargets[entity.workingStatIndex]) {
                    stats.set(entity.workingStatIndex,
                            GameSimulation.devProject.statTargets[entity.workingStatIndex]);
                }
            }
        }
        if (flushMode == 2) {
            for (int chairRowIndex = 0; chairRowIndex < GameSimulation.devProject.trainingChairStatLinks.length;
                    chairRowIndex++) {
                for (int chairColIndex = 0; chairColIndex < GameSimulation.devProject.trainingChairStatLinks[0].length;
                        chairColIndex++) {
                    GameSimulation.devProject.trainingChairStatLinks[chairRowIndex][chairColIndex] = 0;
                }
            }
        }
        if (GameSimulation.economy.totalDevPoints > 999) {
            GameSimulation.economy.totalDevPoints = 999;
        }
        if (flushMode == 1 || flushMode == 2) {
            entity.actionAnimFrame = 0;
            GameSimulation.office.setStaffActionAnim(officeEntityIndex, OfficeRuntimeState.StaffActionAnimKind.SMALL);
        }
    }
}
