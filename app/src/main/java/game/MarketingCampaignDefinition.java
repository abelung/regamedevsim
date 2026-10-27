package game;

/** Marketing campaign catalog entry (16 slots, {@code AddSenden} / {@code AddSdKouka}). */
public final class MarketingCampaignDefinition {

    public String name = "";
    public int typeId;
    public int minOfficeTier;
    public int costMan;
    public int hypeGain;
    public int fanGain;
    public int minFanLevel;
    public final MarketingCampaignStatEffect[][] statEffects = new MarketingCampaignStatEffect[5][2];

    public MarketingCampaignDefinition() {
        for (int statCategoryIndex = 0; statCategoryIndex < statEffects.length; statCategoryIndex++) {
            for (int statAxisIndex = 0; statAxisIndex < statEffects[statCategoryIndex].length; statAxisIndex++) {
                statEffects[statCategoryIndex][statAxisIndex] = new MarketingCampaignStatEffect();
            }
        }
    }
}
