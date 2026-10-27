package game;

/** Staff job type catalog entry (10 jobs). */
public final class JobDefinition {

    public String title = "";
    public int unlockOfficeTier;
    public final int[] trainingCostByLevel = new int[6];
    public final int[] trainingFanGainByLevel = new int[4];
}
