package game;

/** Static dev-contract template from zz_data {@code AddAnken} (案件). */
public final class DevContractBlueprint {

    public String name = "";
    public String description = "";
    public int externalId;
    public int contractBasePayMan;
    public int minOfficeTier;
    public int devWeeks;
    public int offerExpiryWeeks;
    public int cutsceneDurationWeeks;
    public int cutscenePortraitBodyId;
    public int cutscenePortraitFaceId;
    public int saveCounter;
    public final int[] statTargets = new int[4];
    public int funStatWeight;
}
