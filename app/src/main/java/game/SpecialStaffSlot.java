package game;

/**
 * Named indices into {@link OfficeRuntimeState#specialStaffRosterIdBySlot} ({@code int[96]}).
 * Values match staff-definition slot ids from game data; wire format unchanged.
 */
public enum SpecialStaffSlot {
    HOF_SALES_300K(90, PerkCounterSlot.HOF_SALES_300K, 3),
    HOF_SALES_1M(91, PerkCounterSlot.HOF_SALES_1M, 4),
    HOF_SALES_5M(92, PerkCounterSlot.HOF_SALES_5M, 5),
    HOF_SALES_10M(93, PerkCounterSlot.HOF_SALES_10M, 5),
    HOF_SALES_20M(94, PerkCounterSlot.HOF_SALES_20M, 5);

    public static final SpecialStaffSlot[] HOF_JOB_FAIR_BONUSES = {
            HOF_SALES_300K,
            HOF_SALES_1M,
            HOF_SALES_5M,
            HOF_SALES_10M,
            HOF_SALES_20M,
    };

    public final int index;
    public final PerkCounterSlot hofSalesPerk;
    public final int minJobFairRecruitmentIndex;

    SpecialStaffSlot(int index, PerkCounterSlot hofSalesPerk, int minJobFairRecruitmentIndex) {
        this.index = index;
        this.hofSalesPerk = hofSalesPerk;
        this.minJobFairRecruitmentIndex = minJobFairRecruitmentIndex;
    }
}
