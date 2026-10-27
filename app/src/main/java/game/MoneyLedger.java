package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Income/expense ledger by category and rolling year/month/week totals. */
public final class MoneyLedger {

    public static final int CATEGORY_COUNT = 7;

    public static final int PERIOD_YEAR = 0;
    public static final int PERIOD_MONTH = 1;
    public static final int PERIOD_WEEK = 2;
    public static final int PERIOD_COUNT = 3;

    public static final int SIDE_INCOME = 0;
    public static final int SIDE_EXPENSE = 1;
    public static final int SIDE_COUNT = 2;

    public enum Category {
        SALES(0),
        ENGINE_CONTRACT(1),
        DEV_PROJECT(2),
        ITEM_SHOP(3),
        MARKETING(4),
        STAFF(5),
        OFFICE(6);

        public final int id;

        Category(int id) {
            this.id = id;
        }
    }

    public static final class CategoryTotals {
        public final int[] incomeMan = new int[PERIOD_COUNT];
        public final int[] expenseMan = new int[PERIOD_COUNT];
    }

    public final CategoryTotals[] categories = new CategoryTotals[CATEGORY_COUNT];

    public MoneyLedger() {
        for (int categoryIndex = 0; categoryIndex < categories.length; categoryIndex++) {
            categories[categoryIndex] = new CategoryTotals();
        }
    }

    public int income(int categoryIndex, int periodIndex) {
        return categories[categoryIndex].incomeMan[periodIndex];
    }

    public int expense(int categoryIndex, int periodIndex) {
        return categories[categoryIndex].expenseMan[periodIndex];
    }

    public int get(int categoryIndex, int sideIndex, int periodIndex) {
        CategoryTotals row = categories[categoryIndex];
        return sideIndex == SIDE_INCOME ? row.incomeMan[periodIndex] : row.expenseMan[periodIndex];
    }

    public void set(int categoryIndex, int sideIndex, int periodIndex, int valueMan) {
        CategoryTotals row = categories[categoryIndex];
        if (sideIndex == SIDE_INCOME) {
            row.incomeMan[periodIndex] = valueMan;
        } else {
            row.expenseMan[periodIndex] = valueMan;
        }
    }

    public void applyDelta(int categoryIndex, long amountManDelta) {
        CategoryTotals row = categories[categoryIndex];
        if (amountManDelta >= 0) {
            row.incomeMan[PERIOD_YEAR] = (int) (row.incomeMan[PERIOD_YEAR] + amountManDelta);
            row.incomeMan[PERIOD_MONTH] = (int) (row.incomeMan[PERIOD_MONTH] + amountManDelta);
            row.incomeMan[PERIOD_WEEK] = (int) (row.incomeMan[PERIOD_WEEK] + amountManDelta);
        } else {
            long expenseDelta = -amountManDelta;
            row.expenseMan[PERIOD_YEAR] = (int) (row.expenseMan[PERIOD_YEAR] + expenseDelta);
            row.expenseMan[PERIOD_MONTH] = (int) (row.expenseMan[PERIOD_MONTH] + expenseDelta);
            row.expenseMan[PERIOD_WEEK] = (int) (row.expenseMan[PERIOD_WEEK] + expenseDelta);
        }
    }

    public void resetPeriodForAllCategories(int periodIndex) {
        for (CategoryTotals row : categories) {
            row.incomeMan[periodIndex] = 0;
            row.expenseMan[periodIndex] = 0;
        }
    }

    public void readFromSave(DataInputStream in) throws IOException {
        for (int categoryIndex = 0; categoryIndex < CATEGORY_COUNT; categoryIndex++) {
            for (int sideIndex = 0; sideIndex < SIDE_COUNT; sideIndex++) {
                for (int periodIndex = 0; periodIndex < PERIOD_COUNT; periodIndex++) {
                    set(categoryIndex, sideIndex, periodIndex, in.readInt());
                }
            }
        }
    }

    public void writeToSave(DataOutputStream out) throws IOException {
        for (int categoryIndex = 0; categoryIndex < CATEGORY_COUNT; categoryIndex++) {
            for (int sideIndex = 0; sideIndex < SIDE_COUNT; sideIndex++) {
                for (int periodIndex = 0; periodIndex < PERIOD_COUNT; periodIndex++) {
                    out.writeInt(get(categoryIndex, sideIndex, periodIndex));
                }
            }
        }
    }
}
