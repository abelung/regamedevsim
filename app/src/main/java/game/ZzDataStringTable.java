package game;

/** Localized UI copy loaded from {@link #TEXT_FILE_NAME} inside {@code zz_data.jar}. */
public final class ZzDataStringTable {

    public static final String TEXT_FILE_NAME = "z_text0.txt";

    public static final int CAPACITY = 3250;

    public static final int DEFAULT_NO_GAMES_LABEL_INDEX = 2;

    public static final int DEFAULT_COMPANY_NAME_INDEX = 3;

    public static final int ITEM_SHOP_VENDOR_NAME_INDEX = 4;

    public static final int MONTHLY_BUDGET_CATEGORY_BASE = 10;

    public static final int REVIEW_STAT_CATEGORY_BASE = 20;

    public static final int REVIEW_STAT_CATEGORY_COUNT = 5;

    public static final int COMPANY_PROFILE_NAME_BASE = 650;

    public static final int COMPANY_PROFILE_NAME_COUNT = 7;

    public static final int WALK_HEADING_DELTA_X_BASE = 2501;

    public static final int WALK_HEADING_DELTA_Y_BASE = 2741;

    public static final int WALK_COORD_ANGLE_GRID_BASE = 2981;

    public static final int THEME_CONSOLE_COMPAT_SPEC_INDEX = 3240;

    public final String[] strings = new String[CAPACITY];

    public String str(ZzDataStringId stringId) {
        return strings[stringId.id];
    }

    public String strAt(int stringId) {
        return strings[stringId];
    }

    public String strOffset(ZzDataStringId baseId, int offset) {
        return strings[baseId.id + offset];
    }

    public void loadFromTextBlob(String textBlob) {
        int lineWriteIndex = 1;
        for (int scanIndex = 0; textBlob.indexOf("\r\n", scanIndex) != -1; scanIndex = textBlob.indexOf("\r\n", scanIndex) + 2) {
            strings[lineWriteIndex] = textBlob.substring(scanIndex, textBlob.indexOf("\r\n", scanIndex));
            lineWriteIndex++;
        }
    }

    public void applyRdgsPatches() {
        strings[ZzDataStringId.INFO_MENU_MARKET_RELEASES.id] = "Releases";
        strings[ZzDataStringId.INFO_MENU_MARKET_RELEASES_EMPTY.id] = "No games released this year.";
        strings[ZzDataStringId.COMPETITOR_GAME_RELEASE_BANNER.id] = "\"<0>\" released by <1>.";
    }

    public void applyWalkMotionLut(OfficeWalkMotionLut walkMotionLut) {
        for (int headingIndex = 0; headingIndex < walkMotionLut.headingSteps.length; headingIndex++) {
            HeadingStepDelta headingStep = walkMotionLut.headingSteps[headingIndex];
            headingStep.deltaX = Integer.parseInt(strings[headingIndex + WALK_HEADING_DELTA_X_BASE]);
            headingStep.deltaY = Integer.parseInt(strings[headingIndex + WALK_HEADING_DELTA_Y_BASE]);
        }
        for (int gridRowIndex = 0; gridRowIndex < walkMotionLut.coordDeltaAngleGrid.length; gridRowIndex++) {
            for (int gridColIndex = 0; gridColIndex < walkMotionLut.coordDeltaAngleGrid[0].length; gridColIndex++) {
                walkMotionLut.coordDeltaAngleGrid[gridRowIndex][gridColIndex] = Integer.parseInt(
                        strings[(gridRowIndex * OfficeWalkMotionLut.COORD_GRID_SIZE) + WALK_COORD_ANGLE_GRID_BASE + gridColIndex]);
            }
        }
    }

    public void applyThemeConsoleCompatGrid(DataCatalogState catalog) {
        String compatMatrixSpec = strings[THEME_CONSOLE_COMPAT_SPEC_INDEX];
        int firstUnderscore = compatMatrixSpec.indexOf("_");
        int compatMatrixColCount = Integer.parseInt(compatMatrixSpec.substring(0, firstUnderscore));
        int secondUnderscore = compatMatrixSpec.indexOf("_", firstUnderscore + 1);
        String compatRatingDigits = compatMatrixSpec.substring(secondUnderscore + 1);
        for (int charIndex = 0; charIndex < compatRatingDigits.length(); charIndex++) {
            catalog.themeConsoleCompatGrid[charIndex % compatMatrixColCount][charIndex / compatMatrixColCount].compatRating =
                    Byte.parseByte(compatRatingDigits.substring(charIndex, charIndex + 1));
        }
    }

    public void bindNewGameCatalogLabels() {
        GameSimulation.economy.activeCompanyName = strings[DEFAULT_COMPANY_NAME_INDEX];
        GameSimulation.gameCatalog.defaultNoReleaseGamesLabel = strings[DEFAULT_NO_GAMES_LABEL_INDEX];
        GameSimulation.monthlyBudget.loadCategoryNamesFromZzData(strings);
        for (int reviewCategoryIndex = 0; reviewCategoryIndex < REVIEW_STAT_CATEGORY_COUNT; reviewCategoryIndex++) {
            GameSimulation.trainingPoints.reviewStatCategoryNames[reviewCategoryIndex] =
                    strings[reviewCategoryIndex + REVIEW_STAT_CATEGORY_BASE];
        }
    }

    public String defaultCompanyName() {
        return strings[DEFAULT_COMPANY_NAME_INDEX];
    }

    public void registerItemShopVendorPortrait(MessageDialogState message) {
        DialogPortraitSlot dialogPortraitSlot = message.dialogPortraitSlots[message.dialogPortraitSlotWriteIndex];
        dialogPortraitSlot.name = strings[ITEM_SHOP_VENDOR_NAME_INDEX];
        dialogPortraitSlot.bodySpriteId = 22;
        dialogPortraitSlot.faceSpriteId = 9;
        message.dialogPortraitSlotWriteIndex++;
    }

    public void registerCompanyProfileNames() {
        DataCatalogState catalog = GameSimulation.catalog;
        for (int profileNameOffset = 0; profileNameOffset < COMPANY_PROFILE_NAME_COUNT; profileNameOffset++) {
            catalog.companyProfileNameByIndex[catalog.companyProfileNameCount] =
                    strings[COMPANY_PROFILE_NAME_BASE + profileNameOffset];
            catalog.companyProfileNameCount++;
        }
    }

    public void registerTrainingCoursePickers() {
        DataCatalogState catalog = GameSimulation.catalog;
        registerGenrePickerOption(catalog, strOffset(ZzDataStringId.TRAINING_COURSE_TIER0_BASE, 0), 10000, 50);
        registerGenrePickerOption(catalog, strOffset(ZzDataStringId.TRAINING_COURSE_TIER0_BASE, 1), 100000, 100);
        registerGenrePickerOption(catalog, strOffset(ZzDataStringId.TRAINING_COURSE_TIER0_BASE, 2), 500000, 200);
        registerGenrePickerOption(catalog, strOffset(ZzDataStringId.TRAINING_COURSE_TIER0_BASE, 3), 900000, 249);
        registerThemePickerOption(catalog, strOffset(ZzDataStringId.TRAINING_COURSE_TIER1_BASE, 0), 30000, 50);
        registerThemePickerOption(catalog, strOffset(ZzDataStringId.TRAINING_COURSE_TIER1_BASE, 1), 50000, 100);
        registerThemePickerOption(catalog, strOffset(ZzDataStringId.TRAINING_COURSE_TIER1_BASE, 2), 150000, 150);
        registerThemePickerOption(catalog, strOffset(ZzDataStringId.TRAINING_COURSE_TIER1_BASE, 3), 350000, 250);
        registerThemePickerOption(catalog, strOffset(ZzDataStringId.TRAINING_COURSE_TIER1_BASE, 4), 939999, 350);
        registerConsolePickerOption(catalog, strOffset(ZzDataStringId.TRAINING_COURSE_TIER2_BASE, 0), 60000, 200);
        registerConsolePickerOption(catalog, strOffset(ZzDataStringId.TRAINING_COURSE_TIER2_BASE, 1), 40000, 100);
    }

    private static void registerGenrePickerOption(DataCatalogState catalog, String name, int costMan, int devStatPoints) {
        catalog.genrePickerOptions[catalog.trainingCourseTier0Count].name = name;
        catalog.genrePickerOptions[catalog.trainingCourseTier0Count].costMan = costMan;
        catalog.genrePickerOptions[catalog.trainingCourseTier0Count].devStatPoints = devStatPoints;
        catalog.trainingCourseTier0Count++;
    }

    private static void registerThemePickerOption(DataCatalogState catalog, String name, int costMan, int devStatPoints) {
        catalog.themePickerOptions[catalog.trainingCourseTier1Count].name = name;
        catalog.themePickerOptions[catalog.trainingCourseTier1Count].costMan = costMan;
        catalog.themePickerOptions[catalog.trainingCourseTier1Count].devStatPoints = devStatPoints;
        catalog.trainingCourseTier1Count++;
    }

    private static void registerConsolePickerOption(DataCatalogState catalog, String name, int costMan, int devStatPoints) {
        catalog.consolePickerOptions[catalog.trainingCourseTier2Count].name = name;
        catalog.consolePickerOptions[catalog.trainingCourseTier2Count].costMan = costMan;
        catalog.consolePickerOptions[catalog.trainingCourseTier2Count].devStatPoints = devStatPoints;
        catalog.trainingCourseTier2Count++;
    }
}
