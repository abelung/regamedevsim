package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Dev monthly budget pool and per-theme-attribute allocation ({@link GameSimulation#SCREEN_EDUCATION_SHOP}). */
public final class MonthlyBudgetState {

    public static final int CATEGORY_COUNT = 8;
    public static final int DEFAULT_WEEKS_TOTAL = 12;
    public static final int MAX_WEEKS_TOTAL = 80;
    public static final int WEEKS_BONUS_ON_THEME_SALES_MILESTONE = 2;

    public static final int CAT_CUTENESS = 0;
    public static final int CAT_FAMILIARITY = 1;
    public static final int CAT_ACCESSIBILITY = 2;
    public static final int CAT_WORLD_VIEW = 3;
    public static final int CAT_REALISM = 4;
    public static final int CAT_UNIQUE = 5;
    public static final int CAT_NOVELTY = 6;
    public static final int CAT_POLISH = 7;

    public static final int EDUCATION_SHOP_ROW_COUNT = 9;
    public static final int CONFIRM_ROW = 8;
    public static final int LAST_CATEGORY_ROW = CONFIRM_ROW - 1;
    public static final int MAX_POINTS_PER_CATEGORY = 10;

    public int remaining;

    public int weeksTotal = DEFAULT_WEEKS_TOTAL;

    public int peakWeeksTotal;

    public final int[] byCategory = new int[CATEGORY_COUNT];

    public final String[] categoryNames = {
            "Cuteness", "Familiarity", "Accessibility", "World view",
            "Realism", "Unique", "Novelty", "Polish"
    };

    public void loadCategoryNamesFromZzData(String[] zzDataStrings) {
        for (int categoryIndex = 0; categoryIndex < CATEGORY_COUNT; categoryIndex++) {
            categoryNames[categoryIndex] = zzDataStrings[categoryIndex + 10];
        }
    }

    public void readFromSave(DataInputStream in) throws IOException {
        weeksTotal = in.readInt();
        for (int categoryIndex = 0; categoryIndex < byCategory.length; categoryIndex++) {
            byCategory[categoryIndex] = in.readInt();
        }
    }

    public void writeToSave(DataOutputStream out) throws IOException {
        out.writeInt(weeksTotal);
        for (int categoryIndex = 0; categoryIndex < byCategory.length; categoryIndex++) {
            out.writeInt(byCategory[categoryIndex]);
        }
    }

    public void applyNewGameCategoryDefaults() {
        byCategory[CAT_FAMILIARITY] = 4;
        byCategory[CAT_ACCESSIBILITY] = 2;
        byCategory[CAT_NOVELTY] = 3;
        byCategory[CAT_POLISH] = 1;
    }

    public void refreshRemainingFromWeeksTotal() {
        remaining = weeksTotal;
        for (int categoryIndex = 0; categoryIndex < byCategory.length; categoryIndex++) {
            remaining -= byCategory[categoryIndex];
        }
    }

    public void restoreWeeksTotalFromPeak() {
        if (weeksTotal < peakWeeksTotal) {
            weeksTotal = peakWeeksTotal;
        }
    }

    public void syncPeakFromWeeksTotal() {
        if (peakWeeksTotal < weeksTotal) {
            peakWeeksTotal = weeksTotal;
        }
    }

    public boolean tryAddWeeksBonusOnThemeSalesMilestone(int salesTenths) {
        if (weeksTotal < MAX_WEEKS_TOTAL && (salesTenths == 2 || salesTenths == 5)) {
            weeksTotal += WEEKS_BONUS_ON_THEME_SALES_MILESTONE;
            return true;
        }
        return false;
    }

    public boolean isFullyAllocated() {
        return remaining == 0;
    }

    public boolean isReadyToConfirm(int menuRowIndex) {
        return menuRowIndex == CONFIRM_ROW && isFullyAllocated();
    }

    public boolean isCategoryMenuRow(int menuRowIndex) {
        return menuRowIndex >= 0 && menuRowIndex <= LAST_CATEGORY_ROW;
    }

    public boolean canIncrease(int categoryIndex) {
        return categoryIndex >= 0
                && categoryIndex < CATEGORY_COUNT
                && byCategory[categoryIndex] < MAX_POINTS_PER_CATEGORY
                && remaining > 0;
    }

    public boolean canDecrease(int categoryIndex) {
        return categoryIndex >= 0
                && categoryIndex < CATEGORY_COUNT
                && byCategory[categoryIndex] > 0;
    }

    public boolean shouldRejectOkOnCategory(int menuRowIndex) {
        return menuRowIndex > LAST_CATEGORY_ROW || !canIncrease(menuRowIndex);
    }

    public boolean increaseCategory(int categoryIndex) {
        if (!canIncrease(categoryIndex)) {
            return false;
        }
        remaining--;
        byCategory[categoryIndex]++;
        return isFullyAllocated();
    }

    public boolean decreaseCategory(int categoryIndex) {
        if (!canDecrease(categoryIndex)) {
            return false;
        }
        byCategory[categoryIndex]--;
        remaining++;
        return true;
    }
}
