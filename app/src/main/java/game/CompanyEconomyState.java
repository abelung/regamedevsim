package game;

/** Company cash, ledger, fans, dev points, and profile save metadata. */
public final class CompanyEconomyState {

    public int moneyYenMan = 5000;

    public final MoneyLedger moneyLedger = new MoneyLedger();

    public int fanCount;

    public int totalDevPoints;

    public int themePopularity;

    public String companyName = "";

    public String secondaryCompanyName = "";

    public String activeCompanyName;

    public int companyStartWeek;

    public long companyRecordMoneyMan;

    int companySaveActive;

    public int secondaryStartWeek;

    public long secondaryRecordMoneyMan;

    int secondarySessionFlag;

    int legacySaveIntBeforeMasterpiece;

    public int masterpieceGameCount;

    public static final int[] monthSalesMultiplier =
            {120, 110, 100, 90, 90, 80, 130, 110, 90, 80, 70, 120};

    public static final int[] themeSalesPointThresholds = {0, 1500, 6000, 25000, 70000};

    static final int[] randomEventMoneyRewardMan = {1000, 1000, -3000, 5000, 10000};

    public void addMoney(long amountManDelta, int ledgerCategoryIndex) {
        moneyLedger.applyDelta(ledgerCategoryIndex, amountManDelta);
        moneyYenMan = (int) (moneyYenMan + amountManDelta);
    }

    public void snapshotPrimaryProfile(int weekIndex) {
        companyName = activeCompanyName;
        companyRecordMoneyMan = moneyYenMan;
        companyStartWeek = weekIndex;
    }

    public void snapshotSecondaryProfile(int weekIndex) {
        secondaryCompanyName = activeCompanyName;
        secondaryRecordMoneyMan = moneyYenMan;
        secondaryStartWeek = weekIndex;
    }
}
