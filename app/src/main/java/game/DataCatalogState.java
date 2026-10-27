package game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Static zz_data catalog tables, picker options, and unlock-progress scratch indices. */
public final class DataCatalogState {

    public int jobTypeCount;

    int jobLevelStatDeltaEntryCount;

    int outsourceJobCount;

    int directorEntryCount;

    int trainingCourseTier0Count;

    int trainingCourseTier1Count;

    int trainingCourseTier2Count;

    int devContractBlueprintCount;

    public int selectedDirectorIndex;

    public int selectedItemCatalogIndex;

    int marketingCampaignCount;

    int selectedMarketingCampaignIndex;

    int educationCourseCount;

    public int selectedEducationCourseIndex;

    int itemCatalogCount;

    public int internalThemeCount;

    int parseThemeRowScratchIndex;

    int companyProfileNameCount;

    public int internalConsoleCount;

    int parseConsoleRowScratchIndex;

    public int[] peakThemeSalesPoints = new int[24];

    public int[] peakConsoleSalesPoints = new int[96];

    public final PlatformReleaseHistoryState platformReleaseHistory = new PlatformReleaseHistoryState();

    public final JobDefinition[] jobDefinitions = new JobDefinition[10];

    public final DirectorDefinition[] directorDefinitions = new DirectorDefinition[6];

    public final DevContractBlueprint[] devContractBlueprints =
            new DevContractBlueprint[64];

    public final DevProjectPickerOption[] genrePickerOptions = new DevProjectPickerOption[6];

    public final DevProjectPickerOption[] themePickerOptions = new DevProjectPickerOption[6];

    public final DevProjectPickerOption[] consolePickerOptions = new DevProjectPickerOption[6];

    public final MarketingCampaignDefinition[] marketingCampaignDefinitions =
            new MarketingCampaignDefinition[16];

    public final EducationCourseDefinition[] educationCourseDefinitions =
            new EducationCourseDefinition[16];

    public final ItemCatalogEntry[] itemCatalogEntries = new ItemCatalogEntry[16];

    public final ReviewCategoryEntry[] reviewCategories = new ReviewCategoryEntry[4];

    public final ThemeConsoleCompatCell[][] themeConsoleCompatGrid =
            new ThemeConsoleCompatCell[32][128];

    public final ThemeDefinition[] themeDefinitions = new ThemeDefinition[24];

    public final ConsoleDefinition[] consoleDefinitions = new ConsoleDefinition[96];

    public final JobLevelStatDelta[][] jobLevelStatDeltas = new JobLevelStatDelta[8][4];

    public static final int[] themeSalesMilestoneThresholds = {0, 4, 12, 20, 38};

    public static final int[] consoleSalesMilestoneThresholds = {0, 3, 10, 16, 32};

    public int[] themeInternalIndexById = new int[24];

    public int[] consoleInternalIndexById = new int[96];

    public String[] companyProfileNameByIndex = new String[16];

    public DataCatalogState() {
        for (int jobDefinitionIndex = 0; jobDefinitionIndex < jobDefinitions.length; jobDefinitionIndex++) {
            jobDefinitions[jobDefinitionIndex] = new JobDefinition();
        }
        for (int directorDefinitionIndex = 0;
                directorDefinitionIndex < directorDefinitions.length;
                directorDefinitionIndex++) {
            directorDefinitions[directorDefinitionIndex] = new DirectorDefinition();
        }
        for (int devContractBlueprintIndex = 0;
                devContractBlueprintIndex < devContractBlueprints.length;
                devContractBlueprintIndex++) {
            devContractBlueprints[devContractBlueprintIndex] = new DevContractBlueprint();
        }
        for (int genrePickerOptionIndex = 0;
                genrePickerOptionIndex < genrePickerOptions.length;
                genrePickerOptionIndex++) {
            genrePickerOptions[genrePickerOptionIndex] = new DevProjectPickerOption();
            themePickerOptions[genrePickerOptionIndex] = new DevProjectPickerOption();
            consolePickerOptions[genrePickerOptionIndex] = new DevProjectPickerOption();
        }
        for (int marketingCampaignDefinitionIndex = 0;
                marketingCampaignDefinitionIndex < marketingCampaignDefinitions.length;
                marketingCampaignDefinitionIndex++) {
            marketingCampaignDefinitions[marketingCampaignDefinitionIndex] =
                    new MarketingCampaignDefinition();
        }
        for (int educationCourseDefinitionIndex = 0;
                educationCourseDefinitionIndex < educationCourseDefinitions.length;
                educationCourseDefinitionIndex++) {
            educationCourseDefinitions[educationCourseDefinitionIndex] = new EducationCourseDefinition();
        }
        for (int itemCatalogEntryIndex = 0; itemCatalogEntryIndex < itemCatalogEntries.length; itemCatalogEntryIndex++) {
            itemCatalogEntries[itemCatalogEntryIndex] = new ItemCatalogEntry();
        }
        for (int reviewCategoryIndex = 0; reviewCategoryIndex < reviewCategories.length; reviewCategoryIndex++) {
            reviewCategories[reviewCategoryIndex] = new ReviewCategoryEntry();
        }
        for (int themeCompatRowIndex = 0; themeCompatRowIndex < themeConsoleCompatGrid.length; themeCompatRowIndex++) {
            for (int themeCompatColIndex = 0;
                    themeCompatColIndex < themeConsoleCompatGrid[themeCompatRowIndex].length;
                    themeCompatColIndex++) {
                themeConsoleCompatGrid[themeCompatRowIndex][themeCompatColIndex] =
                        new ThemeConsoleCompatCell();
            }
        }
        for (int themeDefinitionIndex = 0; themeDefinitionIndex < themeDefinitions.length; themeDefinitionIndex++) {
            themeDefinitions[themeDefinitionIndex] = new ThemeDefinition();
        }
        for (int consoleDefinitionIndex = 0;
                consoleDefinitionIndex < consoleDefinitions.length;
                consoleDefinitionIndex++) {
            consoleDefinitions[consoleDefinitionIndex] = new ConsoleDefinition();
        }
        for (int jobLevelTierIndex = 0; jobLevelTierIndex < jobLevelStatDeltas.length; jobLevelTierIndex++) {
            for (int jobLevelIndex = 0; jobLevelIndex < jobLevelStatDeltas[jobLevelTierIndex].length; jobLevelIndex++) {
                jobLevelStatDeltas[jobLevelTierIndex][jobLevelIndex] = new JobLevelStatDelta();
            }
        }
    }

    public void readDevContractBlueprintSaveCountersFromSave(DataInputStream in) throws IOException {
        devContractBlueprintCount = in.readInt();
        for (int blueprintIndex = 0; blueprintIndex < devContractBlueprintCount; blueprintIndex++) {
            devContractBlueprints[blueprintIndex].saveCounter = in.readInt();
        }
    }

    public void writeDevContractBlueprintSaveCountersToSave(DataOutputStream out) throws IOException {
        out.writeInt(devContractBlueprintCount);
        for (int blueprintIndex = 0; blueprintIndex < devContractBlueprintCount; blueprintIndex++) {
            out.writeInt(devContractBlueprints[blueprintIndex].saveCounter);
        }
    }

    public void readThemeAndConsoleProgressFromSave(DataInputStream in) throws IOException {
        for (int themeCompatIndex = 0; themeCompatIndex < internalThemeCount; themeCompatIndex++) {
            for (int consoleCompatIndex = 0; consoleCompatIndex < internalConsoleCount; consoleCompatIndex++) {
                themeConsoleCompatGrid[themeCompatIndex][consoleCompatIndex].readUnlockedFromSave(in);
            }
        }
        for (int themeProgressIndex = 0; themeProgressIndex < themeDefinitions.length; themeProgressIndex++) {
            themeDefinitions[themeProgressIndex].readProgressFromSave(in);
        }
        for (int consoleProgressIndex = 0; consoleProgressIndex < consoleDefinitions.length; consoleProgressIndex++) {
            consoleDefinitions[consoleProgressIndex].readProgressFromSave(in);
        }
    }

    public void writeThemeAndConsoleProgressToSave(DataOutputStream out) throws IOException {
        for (int themeCompatIndex = 0; themeCompatIndex < internalThemeCount; themeCompatIndex++) {
            for (int consoleCompatIndex = 0; consoleCompatIndex < internalConsoleCount; consoleCompatIndex++) {
                themeConsoleCompatGrid[themeCompatIndex][consoleCompatIndex].writeUnlockedToSave(out);
            }
        }
        for (int themeProgressIndex = 0; themeProgressIndex < themeDefinitions.length; themeProgressIndex++) {
            themeDefinitions[themeProgressIndex].writeProgressToSave(out);
        }
        for (int consoleProgressIndex = 0; consoleProgressIndex < consoleDefinitions.length; consoleProgressIndex++) {
            consoleDefinitions[consoleProgressIndex].writeProgressToSave(out);
        }
    }
}
