package game;

import java.io.InputStream;

import ikar.android.boot.IkarBootConfig;
import ikar.android.util.BinaryStreamUtil;
import ikar.android.util.JarInflater;
import ikar.android.content.SaveDataStore;

/** Loads and parses office layout CSV from the save-slot jar. */
final class DataFileLoader {

    private DataFileLoader() {
    }

    static void loadAndParseDataFile(int officeSizeTierParam) {
        IkarBootConfig.dataFileLoadPhase = 0;
        if (officeSizeTierParam < 0) {
            resetCatalogParseCounters();
        }
        int dataFileNameIndex = officeSizeTierParam >= 0 ? officeSizeTierParam + 100 : 99;
        IkarBootConfig.dataFileLoadPhase = 1;
        byte[] saveJarBytes = SaveDataStore.openStore(1).readSlot(0);
        SaveDataStore.releaseStore();
        byte[] dataFileBytes = null;
        try {
            JarInflater jarInflater = new JarInflater(saveJarBytes);
            InputStream inputStream = null;
            try {
                inputStream = jarInflater.openEntryStream(GameSimulation.dataFileNames[dataFileNameIndex - 98]);
                dataFileBytes = BinaryStreamUtil.readAllBytes(inputStream);
            } finally {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (Exception closeException) {
                        closeException.printStackTrace();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        IkarBootConfig.dataFileLoadPhase = 2;
        String dataFileText = new String(dataFileBytes);
        IkarBootConfig.dataFileLoadPhase = 3;
        int lineScanOffset = 0;
        String csvLine;
        while (dataFileText.indexOf("\r\n", lineScanOffset) != -1) {
            String rawCsvLine = dataFileText.substring(lineScanOffset, dataFileText.indexOf("\r\n", lineScanOffset));
            if (rawCsvLine.indexOf("//") >= 0) {
                rawCsvLine = rawCsvLine.substring(0, rawCsvLine.indexOf("//"));
            }
            int nextLineOffset = dataFileText.indexOf("\r\n", lineScanOffset) + 2;
            String tabStrippedLine = rawCsvLine.replace('(', ',').replace(')', '\t').replace('\"', '\t');
            while (tabStrippedLine.indexOf("\u3000") >= 0) {
                tabStrippedLine = tabStrippedLine.substring(0, tabStrippedLine.indexOf("\u3000")) + tabStrippedLine.substring(tabStrippedLine.indexOf("\u3000") + 1, tabStrippedLine.length());
            }
            while (true) {
                csvLine = tabStrippedLine;
                if (csvLine.indexOf("\t") < 0) {
                    break;
                } else {
                    tabStrippedLine = csvLine.substring(0, csvLine.indexOf("\t")) + csvLine.substring(csvLine.indexOf("\t") + 1, csvLine.length());
                }
            }
            if (csvLine.length() > 0) {
                String[] dataRowFields = new String[32];
                int csvFieldIndex = 0;
                int csvFieldStart = 0;
                while (csvLine.indexOf(",", csvFieldStart) >= 0) {
                    dataRowFields[csvFieldIndex] = csvLine.substring(csvFieldStart, csvLine.indexOf(",", csvFieldStart)).replace("&sbquo;", ",");
                    csvFieldStart = csvLine.indexOf(",", csvFieldStart) + 1;
                    csvFieldIndex++;
                }
                dataRowFields[csvFieldIndex] = csvLine.substring(csvFieldStart, csvLine.length()).replace("&sbquo;", ",");
                boolean skipNonTargetRow = officeSizeTierParam >= 0 && !dataRowFields[0].equals("AddTarget");
                if (!skipNonTargetRow) {
                if (dataRowFields[0].equals("AddHard")) {
                    GameSimulation.registerReleasedGameProject(Integer.parseInt(dataRowFields[1]), Integer.parseInt(dataRowFields[2]), dataRowFields[3], Integer.parseInt(dataRowFields[4]), Integer.parseInt(dataRowFields[5]), Integer.parseInt(dataRowFields[6]), Integer.parseInt(dataRowFields[7]), Integer.parseInt(dataRowFields[8]), Integer.parseInt(dataRowFields[9]), Integer.parseInt(dataRowFields[10]), Integer.parseInt(dataRowFields[11]), Integer.parseInt(dataRowFields[12]), Integer.parseInt(dataRowFields[13]), Integer.parseInt(dataRowFields[14]), Integer.parseInt(dataRowFields[15]), Integer.parseInt(dataRowFields[16]), Integer.parseInt(dataRowFields[17]), Integer.parseInt(dataRowFields[18]));
                }
                if (dataRowFields[0].equals("AddHousin")) {
                    String directorName = dataRowFields[1];
                    int directorCostPercent = Integer.parseInt(dataRowFields[2]);
                    String directorDesc = dataRowFields[3];
                    GameSimulation.catalog.directorDefinitions[GameSimulation.catalog.directorEntryCount].name = directorName;
                    GameSimulation.catalog.directorDefinitions[GameSimulation.catalog.directorEntryCount].costMultiplierPercent = directorCostPercent;
                    GameSimulation.catalog.directorDefinitions[GameSimulation.catalog.directorEntryCount].description = directorDesc;
                    GameSimulation.catalog.directorEntryCount++;
                }
                if (dataRowFields[0].equals("AddTarget")) {
                    GameSimulation.sprites.officeSpriteLayer.walkNodes[Integer.parseInt(dataRowFields[1])].virtualX = Integer.parseInt(dataRowFields[2]);
                    GameSimulation.sprites.officeSpriteLayer.walkNodes[Integer.parseInt(dataRowFields[1])].virtualY = Integer.parseInt(dataRowFields[3]);
                }
                if (dataRowFields[0].equals("AddJobType")) {
                    int jobUnlockTier = Integer.parseInt(dataRowFields[1]);
                    Integer.parseInt(dataRowFields[2]);
                    String jobTitle = dataRowFields[3];
                    int jobTrainingCostLevel0 = Integer.parseInt(dataRowFields[4]);
                    int jobTrainingCostLevel1 = Integer.parseInt(dataRowFields[5]);
                    int jobTrainingCostLevel2 = Integer.parseInt(dataRowFields[6]);
                    int jobTrainingCostLevel3 = Integer.parseInt(dataRowFields[7]);
                    int jobTrainingCostLevel4 = Integer.parseInt(dataRowFields[8]);
                    int jobTrainingCostLevel5 = Integer.parseInt(dataRowFields[9]);
                    int jobTrainingFanGainLevel0 = Integer.parseInt(dataRowFields[10]);
                    int jobTrainingFanGainLevel1 = Integer.parseInt(dataRowFields[11]);
                    int jobTrainingFanGainLevel2 = Integer.parseInt(dataRowFields[12]);
                    int jobTrainingFanGainLevel3 = Integer.parseInt(dataRowFields[13]);
                    JobDefinition jobDefinition = GameSimulation.catalog.jobDefinitions[GameSimulation.catalog.jobTypeCount];
                    jobDefinition.unlockOfficeTier = jobUnlockTier;
                    jobDefinition.title = jobTitle;
                    jobDefinition.trainingCostByLevel[0] = jobTrainingCostLevel0;
                    jobDefinition.trainingCostByLevel[1] = jobTrainingCostLevel1;
                    jobDefinition.trainingCostByLevel[2] = jobTrainingCostLevel2;
                    jobDefinition.trainingCostByLevel[3] = jobTrainingCostLevel3;
                    jobDefinition.trainingCostByLevel[4] = jobTrainingCostLevel4;
                    jobDefinition.trainingCostByLevel[5] = jobTrainingCostLevel5;
                    jobDefinition.trainingFanGainByLevel[0] = jobTrainingFanGainLevel0;
                    jobDefinition.trainingFanGainByLevel[1] = jobTrainingFanGainLevel1;
                    jobDefinition.trainingFanGainByLevel[2] = jobTrainingFanGainLevel2;
                    jobDefinition.trainingFanGainByLevel[3] = jobTrainingFanGainLevel3;
                    GameSimulation.catalog.jobTypeCount++;
                }
                if (dataRowFields[0].equals("AddSyain")) {
                    GameSimulation.registerStaffDefinition(Integer.parseInt(dataRowFields[1]), Integer.parseInt(dataRowFields[2]), dataRowFields[3], dataRowFields[4], Integer.parseInt(dataRowFields[5]), Integer.parseInt(dataRowFields[6]), Integer.parseInt(dataRowFields[7]), Integer.parseInt(dataRowFields[8]), Integer.parseInt(dataRowFields[9]), Integer.parseInt(dataRowFields[10]), Integer.parseInt(dataRowFields[11]), Integer.parseInt(dataRowFields[12]), Integer.parseInt(dataRowFields[13]), Integer.parseInt(dataRowFields[14]), Integer.parseInt(dataRowFields[15]), Integer.parseInt(dataRowFields[16]), Integer.parseInt(dataRowFields[17]), Integer.parseInt(dataRowFields[18]), Integer.parseInt(dataRowFields[19]), Integer.parseInt(dataRowFields[20]), Integer.parseInt(dataRowFields[21]), Integer.parseInt(dataRowFields[22]), Integer.parseInt(dataRowFields[23]), Integer.parseInt(dataRowFields[24]), Integer.parseInt(dataRowFields[25]), Integer.parseInt(dataRowFields[26]), dataRowFields[27]);
                }
                if (dataRowFields[0].equals("AddEdu")) {
                    int educationCourseExternalId = Integer.parseInt(dataRowFields[1]);
                    int courseMinOfficeTier = Integer.parseInt(dataRowFields[2]);
                    String educationCourseName = dataRowFields[3];
                    int courseIconIndex = Integer.parseInt(dataRowFields[4]);
                    int courseCostMan = Integer.parseInt(dataRowFields[5]);
                    int courseSuccessRollMax = Integer.parseInt(dataRowFields[6]);
                    int educationStatDelta0 = Integer.parseInt(dataRowFields[7]);
                    int educationStatCap0 = Integer.parseInt(dataRowFields[8]);
                    int educationStatDelta1 = Integer.parseInt(dataRowFields[9]);
                    int educationStatCap1 = Integer.parseInt(dataRowFields[10]);
                    int educationStatDelta2 = Integer.parseInt(dataRowFields[11]);
                    int educationStatCap2 = Integer.parseInt(dataRowFields[12]);
                    int educationStatDelta3 = Integer.parseInt(dataRowFields[13]);
                    int educationStatCap3 = Integer.parseInt(dataRowFields[14]);
                    int educationStatDelta4 = Integer.parseInt(dataRowFields[15]);
                    int educationStatCap4 = Integer.parseInt(dataRowFields[16]);
                    EducationCourseDefinition educationCourse = GameSimulation.catalog.educationCourseDefinitions[GameSimulation.catalog.educationCourseCount];
                    educationCourse.externalId = educationCourseExternalId;
                    educationCourse.minOfficeTier = courseMinOfficeTier;
                    educationCourse.name = educationCourseName;
                    educationCourse.iconIndex = courseIconIndex;
                    educationCourse.costMan = courseCostMan;
                    educationCourse.successRollMax = courseSuccessRollMax;
                    educationCourse.statEffects[0].delta = educationStatDelta0;
                    educationCourse.statEffects[0].cap = educationStatCap0;
                    educationCourse.statEffects[1].delta = educationStatDelta1;
                    educationCourse.statEffects[1].cap = educationStatCap1;
                    educationCourse.statEffects[2].delta = educationStatDelta2;
                    educationCourse.statEffects[2].cap = educationStatCap2;
                    educationCourse.statEffects[3].delta = educationStatDelta3;
                    educationCourse.statEffects[3].cap = educationStatCap3;
                    educationCourse.statEffects[4].delta = educationStatDelta4;
                    educationCourse.statEffects[4].cap = educationStatCap4;
                    GameSimulation.catalog.educationCourseCount++;
                }
                if (dataRowFields[0].equals("AddJobLevel")) {
                    int jobLevelStatDelta0 = Integer.parseInt(dataRowFields[1]);
                    int jobLevelStatDelta1 = Integer.parseInt(dataRowFields[2]);
                    int jobLevelStatDelta2 = Integer.parseInt(dataRowFields[3]);
                    int jobLevelStatDelta3 = Integer.parseInt(dataRowFields[4]);
                    GameSimulation.catalog.jobLevelStatDeltas[GameSimulation.catalog.jobLevelStatDeltaEntryCount / 4][GameSimulation.catalog.jobLevelStatDeltaEntryCount % 4].statDelta[0] = jobLevelStatDelta0;
                    GameSimulation.catalog.jobLevelStatDeltas[GameSimulation.catalog.jobLevelStatDeltaEntryCount / 4][GameSimulation.catalog.jobLevelStatDeltaEntryCount % 4].statDelta[1] = jobLevelStatDelta1;
                    GameSimulation.catalog.jobLevelStatDeltas[GameSimulation.catalog.jobLevelStatDeltaEntryCount / 4][GameSimulation.catalog.jobLevelStatDeltaEntryCount % 4].statDelta[2] = jobLevelStatDelta2;
                    GameSimulation.catalog.jobLevelStatDeltas[GameSimulation.catalog.jobLevelStatDeltaEntryCount / 4][GameSimulation.catalog.jobLevelStatDeltaEntryCount % 4].statDelta[3] = jobLevelStatDelta3;
                    GameSimulation.catalog.jobLevelStatDeltaEntryCount++;
                }
                if (dataRowFields[0].equals("AddSenden")) {
                    int marketingCampaignTypeIdRow = Integer.parseInt(dataRowFields[1]);
                    int marketingCampaignMinOfficeTierRow = Integer.parseInt(dataRowFields[2]);
                    String marketingCampaignName = dataRowFields[3];
                    int marketingCampaignCostManRow = Integer.parseInt(dataRowFields[4]);
                    int marketingCampaignHypeGainRow = Integer.parseInt(dataRowFields[5]);
                    int marketingCampaignFanGainRow = Integer.parseInt(dataRowFields[6]);
                    int marketingCampaignMinFanLevelRow = Integer.parseInt(dataRowFields[7]);
                    GameSimulation.catalog.marketingCampaignDefinitions[GameSimulation.catalog.marketingCampaignCount].typeId = marketingCampaignTypeIdRow;
                    GameSimulation.catalog.marketingCampaignDefinitions[GameSimulation.catalog.marketingCampaignCount].minOfficeTier = marketingCampaignMinOfficeTierRow;
                    GameSimulation.catalog.marketingCampaignDefinitions[GameSimulation.catalog.marketingCampaignCount].name = marketingCampaignName;
                    GameSimulation.catalog.marketingCampaignDefinitions[GameSimulation.catalog.marketingCampaignCount].costMan = marketingCampaignCostManRow;
                    GameSimulation.catalog.marketingCampaignDefinitions[GameSimulation.catalog.marketingCampaignCount].hypeGain = marketingCampaignHypeGainRow;
                    GameSimulation.catalog.marketingCampaignDefinitions[GameSimulation.catalog.marketingCampaignCount].fanGain = marketingCampaignFanGainRow;
                    GameSimulation.catalog.marketingCampaignDefinitions[GameSimulation.catalog.marketingCampaignCount].minFanLevel = marketingCampaignMinFanLevelRow;
                    GameSimulation.catalog.marketingCampaignCount++;
                }
                if (dataRowFields[0].equals("AddSdKouka")) {
                    int marketingEffectCampaignTypeId = Integer.parseInt(dataRowFields[1]);
                    int marketingEffectStatDelta00 = Integer.parseInt(dataRowFields[2]);
                    int marketingEffectStatThreshold00 = Integer.parseInt(dataRowFields[3]);
                    int marketingEffectStatDelta01 = Integer.parseInt(dataRowFields[4]);
                    int marketingEffectStatThreshold01 = Integer.parseInt(dataRowFields[5]);
                    int marketingEffectStatDelta10 = Integer.parseInt(dataRowFields[6]);
                    int marketingEffectStatThreshold10 = Integer.parseInt(dataRowFields[7]);
                    int marketingEffectStatDelta11 = Integer.parseInt(dataRowFields[8]);
                    int marketingEffectStatThreshold11 = Integer.parseInt(dataRowFields[9]);
                    int marketingEffectStatDelta20 = Integer.parseInt(dataRowFields[10]);
                    int marketingEffectStatThreshold20 = Integer.parseInt(dataRowFields[11]);
                    int marketingEffectStatDelta21 = Integer.parseInt(dataRowFields[12]);
                    int marketingEffectStatThreshold21 = Integer.parseInt(dataRowFields[13]);
                    int marketingEffectStatDelta30 = Integer.parseInt(dataRowFields[14]);
                    int marketingEffectStatThreshold30 = Integer.parseInt(dataRowFields[15]);
                    int marketingEffectStatDelta31 = Integer.parseInt(dataRowFields[16]);
                    int marketingEffectStatThreshold31 = Integer.parseInt(dataRowFields[17]);
                    int marketingEffectStatDelta40 = Integer.parseInt(dataRowFields[18]);
                    int marketingEffectStatThreshold40 = Integer.parseInt(dataRowFields[19]);
                    int marketingEffectStatDelta41 = Integer.parseInt(dataRowFields[20]);
                    int marketingEffectStatThreshold41 = Integer.parseInt(dataRowFields[21]);
                    MarketingCampaignDefinition marketingCampaign = GameSimulation.catalog.marketingCampaignDefinitions[marketingEffectCampaignTypeId];
                    marketingCampaign.statEffects[0][0].delta = marketingEffectStatDelta00;
                    marketingCampaign.statEffects[0][0].threshold = marketingEffectStatThreshold00;
                    marketingCampaign.statEffects[0][1].delta = marketingEffectStatDelta01;
                    marketingCampaign.statEffects[0][1].threshold = marketingEffectStatThreshold01;
                    marketingCampaign.statEffects[1][0].delta = marketingEffectStatDelta10;
                    marketingCampaign.statEffects[1][0].threshold = marketingEffectStatThreshold10;
                    marketingCampaign.statEffects[1][1].delta = marketingEffectStatDelta11;
                    marketingCampaign.statEffects[1][1].threshold = marketingEffectStatThreshold11;
                    marketingCampaign.statEffects[2][0].delta = marketingEffectStatDelta20;
                    marketingCampaign.statEffects[2][0].threshold = marketingEffectStatThreshold20;
                    marketingCampaign.statEffects[2][1].delta = marketingEffectStatDelta21;
                    marketingCampaign.statEffects[2][1].threshold = marketingEffectStatThreshold21;
                    marketingCampaign.statEffects[3][0].delta = marketingEffectStatDelta30;
                    marketingCampaign.statEffects[3][0].threshold = marketingEffectStatThreshold30;
                    marketingCampaign.statEffects[3][1].delta = marketingEffectStatDelta31;
                    marketingCampaign.statEffects[3][1].threshold = marketingEffectStatThreshold31;
                    marketingCampaign.statEffects[4][0].delta = marketingEffectStatDelta40;
                    marketingCampaign.statEffects[4][0].threshold = marketingEffectStatThreshold40;
                    marketingCampaign.statEffects[4][1].delta = marketingEffectStatDelta41;
                    marketingCampaign.statEffects[4][1].threshold = marketingEffectStatThreshold41;
                }
                if (dataRowFields[0].equals("AddZyanru")) {
                    int themeExternalId = Integer.parseInt(dataRowFields[1]);
                    int themeUnlockStateRow = Integer.parseInt(dataRowFields[2]);
                    String themeName = dataRowFields[3];
                    int themeDevCostPointsRow = Integer.parseInt(dataRowFields[4]);
                    int themeStatPointsRow = Integer.parseInt(dataRowFields[5]);
                    int themeGenrePointsBonusRow = Integer.parseInt(dataRowFields[6]);
                    int themeUnlockRequiredJobIndexRow = Integer.parseInt(dataRowFields[7]);
                    int themeUnlockRequiredJobLevelRow = Integer.parseInt(dataRowFields[8]);
                    int themeBudgetTier0 = Integer.parseInt(dataRowFields[9]);
                    int themeBudgetTier1 = Integer.parseInt(dataRowFields[10]);
                    int themeBudgetTier2 = Integer.parseInt(dataRowFields[11]);
                    GameSimulation.catalog.parseThemeRowScratchIndex = GameSimulation.catalog.internalThemeCount;
                    ThemeDefinition themeDefinition = GameSimulation.catalog.themeDefinitions[GameSimulation.catalog.parseThemeRowScratchIndex];
                    themeDefinition.externalId = themeExternalId;
                    GameSimulation.catalog.themeInternalIndexById[themeExternalId] = GameSimulation.catalog.parseThemeRowScratchIndex;
                    themeDefinition.name = themeName;
                    themeDefinition.unlockState = themeUnlockStateRow;
                    themeDefinition.devCostPoints = themeDevCostPointsRow;
                    themeDefinition.statPoints = themeStatPointsRow;
                    themeDefinition.genrePointsBonus = themeGenrePointsBonusRow;
                    themeDefinition.unlockRequiredJobIndex = themeUnlockRequiredJobIndexRow;
                    themeDefinition.unlockRequiredJobLevel = themeUnlockRequiredJobLevelRow;
                    themeDefinition.budgetCategoryByTier[0] = themeBudgetTier0;
                    themeDefinition.budgetCategoryByTier[1] = themeBudgetTier1;
                    themeDefinition.budgetCategoryByTier[2] = themeBudgetTier2;
                    GameSimulation.catalog.internalThemeCount++;
                }
                if (dataRowFields[0].equals("AddNaiyo")) {
                    int consoleExternalId = Integer.parseInt(dataRowFields[1]);
                    int consoleUnlockStateRow = Integer.parseInt(dataRowFields[2]);
                    String consoleDisplayName = dataRowFields[3];
                    int consoleDevCostPointsRow = Integer.parseInt(dataRowFields[4]);
                    int consoleStatPointsRow = Integer.parseInt(dataRowFields[5]);
                    int consoleFanRequirementRow = Integer.parseInt(dataRowFields[6]);
                    int consoleEducationUnlockReq0 = Integer.parseInt(dataRowFields[7]);
                    int consoleEducationUnlockReq1 = Integer.parseInt(dataRowFields[8]);
                    int consoleEducationUnlockReq2 = Integer.parseInt(dataRowFields[9]);
                    int consoleBudgetTier0 = Integer.parseInt(dataRowFields[10]);
                    int consoleBudgetTier1 = Integer.parseInt(dataRowFields[11]);
                    int consoleBudgetTier2 = Integer.parseInt(dataRowFields[12]);
                    GameSimulation.catalog.parseConsoleRowScratchIndex = GameSimulation.catalog.internalConsoleCount;
                    ConsoleDefinition consoleDefinition = GameSimulation.catalog.consoleDefinitions[GameSimulation.catalog.parseConsoleRowScratchIndex];
                    consoleDefinition.externalId = consoleExternalId;
                    GameSimulation.catalog.consoleInternalIndexById[consoleExternalId] = GameSimulation.catalog.parseConsoleRowScratchIndex;
                    consoleDefinition.displayName = consoleDisplayName;
                    consoleDefinition.unlockState = consoleUnlockStateRow;
                    consoleDefinition.devCostPoints = consoleDevCostPointsRow;
                    consoleDefinition.statPoints = consoleStatPointsRow;
                    consoleDefinition.fanRequirement = consoleFanRequirementRow;
                    consoleDefinition.educationUnlockReq[0] = consoleEducationUnlockReq0;
                    consoleDefinition.educationUnlockReq[1] = consoleEducationUnlockReq1;
                    consoleDefinition.educationUnlockReq[2] = consoleEducationUnlockReq2;
                    consoleDefinition.budgetCategoryByTier[0] = consoleBudgetTier0;
                    consoleDefinition.budgetCategoryByTier[1] = consoleBudgetTier1;
                    consoleDefinition.budgetCategoryByTier[2] = consoleBudgetTier2;
                    GameSimulation.catalog.internalConsoleCount++;
                }
                if (dataRowFields[0].equals("AddAnken")) {
                    int engineBlueprintExternalId = Integer.parseInt(dataRowFields[1]);
                    String engineBlueprintName = dataRowFields[2];
                    int engineContractBasePayManRow = Integer.parseInt(dataRowFields[3]);
                    int engineCutsceneDurationWeeksRow = Integer.parseInt(dataRowFields[4]);
                    int engineContractDevWeeksRow = Integer.parseInt(dataRowFields[5]);
                    int engineContractOfferExpiryWeeksRow = Integer.parseInt(dataRowFields[6]);
                    int engineContractFunStatWeightRow = Integer.parseInt(dataRowFields[7]);
                    int engineCutscenePortraitBodyIdRow = Integer.parseInt(dataRowFields[8]);
                    int engineCutscenePortraitFaceIdRow = Integer.parseInt(dataRowFields[9]);
                    int engineContractStatTarget0 = Integer.parseInt(dataRowFields[10]);
                    int engineContractStatTarget1 = Integer.parseInt(dataRowFields[11]);
                    int engineContractStatTarget2 = Integer.parseInt(dataRowFields[12]);
                    int engineContractStatTarget3 = Integer.parseInt(dataRowFields[13]);
                    int engineContractMinOfficeTierRow = Integer.parseInt(dataRowFields[14]);
                    String engineBlueprintDesc = dataRowFields[15];
                    DevContractBlueprint engineBlueprint = GameSimulation.catalog.devContractBlueprints[GameSimulation.catalog.devContractBlueprintCount];
                    engineBlueprint.externalId = engineBlueprintExternalId;
                    engineBlueprint.name = engineBlueprintName;
                    engineBlueprint.contractBasePayMan = engineContractBasePayManRow;
                    engineBlueprint.cutsceneDurationWeeks = engineCutsceneDurationWeeksRow;
                    engineBlueprint.devWeeks = engineContractDevWeeksRow;
                    engineBlueprint.offerExpiryWeeks = engineContractOfferExpiryWeeksRow;
                    engineBlueprint.funStatWeight = engineContractFunStatWeightRow;
                    engineBlueprint.cutscenePortraitBodyId = engineCutscenePortraitBodyIdRow;
                    engineBlueprint.cutscenePortraitFaceId = engineCutscenePortraitFaceIdRow;
                    engineBlueprint.statTargets[0] = engineContractStatTarget0;
                    engineBlueprint.statTargets[1] = engineContractStatTarget1;
                    engineBlueprint.statTargets[2] = engineContractStatTarget2;
                    engineBlueprint.statTargets[3] = engineContractStatTarget3;
                    engineBlueprint.minOfficeTier = engineContractMinOfficeTierRow;
                    engineBlueprint.description = engineBlueprintDesc;
                    GameSimulation.catalog.devContractBlueprintCount++;
                }
                if (dataRowFields[0].equals("AddBodyFace")) {
                    int[] bodyFacePreset = GameSimulation.staffGallery.presetTable[GameSimulation.staffGallery.presetCount];
                    for (BodyFacePresetField field : BodyFacePresetField.values()) {
                        bodyFacePreset[field.id] = Integer.parseInt(dataRowFields[field.id + 1]);
                    }
                    GameSimulation.staffGallery.presetCount++;
                }
                if (dataRowFields[0].equals("AddFuki")) {
                    GameSimulation.speechBubbles.presets[GameSimulation.speechBubbles.presetCount].srcX = Integer.parseInt(dataRowFields[1]);
                    GameSimulation.speechBubbles.presets[GameSimulation.speechBubbles.presetCount].srcY = Integer.parseInt(dataRowFields[2]);
                    GameSimulation.speechBubbles.presets[GameSimulation.speechBubbles.presetCount].srcWidth = Integer.parseInt(dataRowFields[3]);
                    GameSimulation.speechBubbles.presetCount++;
                }
                if (dataRowFields[0].equals("AddBosyu")) {
                    int jobFairActiveFlag = Integer.parseInt(dataRowFields[1]);
                    String jobFairEntryNameRow = dataRowFields[2];
                    int jobFairCostMan = Integer.parseInt(dataRowFields[3]);
                    int jobFairVisitorGain = Integer.parseInt(dataRowFields[4]);
                    String jobFairIcon = dataRowFields[5];
                    GameSimulation.jobFair.entries[GameSimulation.jobFair.entryCount].name = jobFairEntryNameRow;
                    GameSimulation.jobFair.entries[GameSimulation.jobFair.entryCount].activeFlag = jobFairActiveFlag;
                    GameSimulation.jobFair.entries[GameSimulation.jobFair.entryCount].costMan = jobFairCostMan;
                    GameSimulation.jobFair.entries[GameSimulation.jobFair.entryCount].visitorGain = jobFairVisitorGain;
                    GameSimulation.jobFair.entries[GameSimulation.jobFair.entryCount].icon = jobFairIcon;
                    GameSimulation.jobFair.entryCount++;
                }
                if (dataRowFields[0].equals("AddTaisyoCorp")) {
                    GameSimulation.appendMagazineQuote(dataRowFields[1], dataRowFields[2]);
                }
                if (dataRowFields[0].equals("AddGaichu")) {
                    Integer.parseInt(dataRowFields[1]);
                    int outsourceJobGenreIdRow = Integer.parseInt(dataRowFields[2]);
                    String outsourceJobName = dataRowFields[3];
                    int outsourceJobCost = Integer.parseInt(dataRowFields[4]);
                    int outsourceJobWeeksRow = Integer.parseInt(dataRowFields[5]);
                    int outsourceJobStatGainRow = Integer.parseInt(dataRowFields[6]);
                    String outsourceJobDesc = dataRowFields[7];
                    StaffMember outsourceJob = GameSimulation.office.staffMembers[GameSimulation.catalog.outsourceJobCount];
                    outsourceJob.outsourceJobGenreId = outsourceJobGenreIdRow;
                    outsourceJob.outsourceJobName = outsourceJobName;
                    outsourceJob.outsourceJobCost = outsourceJobCost;
                    outsourceJob.outsourceJobWeeks = outsourceJobWeeksRow;
                    outsourceJob.outsourceJobStatGain = outsourceJobStatGainRow;
                    outsourceJob.outsourceJobDesc = outsourceJobDesc;
                    GameSimulation.catalog.outsourceJobCount++;
                }
                if (dataRowFields[0].equals("AddItem")) {
                    int itemTypeId = Integer.parseInt(dataRowFields[1]);
                    int itemCatalogUseKindRow = Integer.parseInt(dataRowFields[2]);
                    int itemUnlockStateRow = Integer.parseInt(dataRowFields[3]);
                    int itemCatalogUnlockCostManRow = Integer.parseInt(dataRowFields[4]);
                    int itemCatalogEffectTypeIdRow = Integer.parseInt(dataRowFields[5]);
                    String itemName = dataRowFields[6];
                    String itemDesc = dataRowFields[7];
                    GameSimulation.itemInventory.typeToCatalogIndex[itemTypeId] = GameSimulation.catalog.itemCatalogCount;
                    ItemCatalogEntry catalogEntry = GameSimulation.catalog.itemCatalogEntries[GameSimulation.catalog.itemCatalogCount];
                    catalogEntry.typeId = itemTypeId;
                    catalogEntry.useKind = itemCatalogUseKindRow;
                    catalogEntry.unlockState = itemUnlockStateRow;
                    catalogEntry.unlockCostMan = itemCatalogUnlockCostManRow;
                    catalogEntry.effectTypeId = itemCatalogEffectTypeIdRow;
                    catalogEntry.name = itemName;
                    catalogEntry.description = itemDesc;
                    GameSimulation.catalog.itemCatalogCount++;
                }
                }
            }
            lineScanOffset = nextLineOffset;
        }
        IkarBootConfig.dataFileLoadPhase = 4;
    }

    private static void resetCatalogParseCounters() {
        GameSimulation.catalog.internalThemeCount = 0;
        GameSimulation.catalog.internalConsoleCount = 0;
        GameSimulation.catalog.devContractBlueprintCount = 0;
        GameSimulation.catalog.itemCatalogCount = 0;
    }

    static void reloadThemeAndConsoleUnlockFromZzData() {
        byte[] saveJarBytes = SaveDataStore.openStore(1).readSlot(0);
        SaveDataStore.releaseStore();
        byte[] dataFileBytes = null;
        try {
            JarInflater jarInflater = new JarInflater(saveJarBytes);
            InputStream inputStream = null;
            try {
                inputStream = jarInflater.openEntryStream(GameSimulation.dataFileNames[1]);
                dataFileBytes = BinaryStreamUtil.readAllBytes(inputStream);
            } finally {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (Exception closeException) {
                        closeException.printStackTrace();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }
        String dataFileText = new String(dataFileBytes);
        int themeWriteIndex = 0;
        int consoleWriteIndex = 0;
        int lineScanOffset = 0;
        while (dataFileText.indexOf("\r\n", lineScanOffset) != -1) {
            String rawCsvLine = dataFileText.substring(lineScanOffset, dataFileText.indexOf("\r\n", lineScanOffset));
            int nextLineOffset = dataFileText.indexOf("\r\n", lineScanOffset) + 2;
            String csvLine = normalizeDataCsvLine(rawCsvLine);
            if (csvLine.length() > 0) {
                String[] dataRowFields = splitDataCsvFields(csvLine);
                if (dataRowFields[0].equals("AddZyanru") && themeWriteIndex < GameSimulation.catalog.internalThemeCount) {
                    GameSimulation.catalog.themeDefinitions[themeWriteIndex].unlockState = Integer.parseInt(dataRowFields[2]);
                    themeWriteIndex++;
                } else if (dataRowFields[0].equals("AddNaiyo") && consoleWriteIndex < GameSimulation.catalog.internalConsoleCount) {
                    GameSimulation.catalog.consoleDefinitions[consoleWriteIndex].unlockState = Integer.parseInt(dataRowFields[2]);
                    consoleWriteIndex++;
                }
            }
            lineScanOffset = nextLineOffset;
        }
    }

    private static String normalizeDataCsvLine(String rawCsvLine) {
        if (rawCsvLine.indexOf("//") >= 0) {
            rawCsvLine = rawCsvLine.substring(0, rawCsvLine.indexOf("//"));
        }
        String tabStrippedLine = rawCsvLine.replace('(', ',').replace(')', '\t').replace('\"', '\t');
        while (tabStrippedLine.indexOf("\u3000") >= 0) {
            tabStrippedLine = tabStrippedLine.substring(0, tabStrippedLine.indexOf("\u3000"))
                    + tabStrippedLine.substring(tabStrippedLine.indexOf("\u3000") + 1, tabStrippedLine.length());
        }
        while (true) {
            if (tabStrippedLine.indexOf("\t") < 0) {
                return tabStrippedLine;
            }
            tabStrippedLine = tabStrippedLine.substring(0, tabStrippedLine.indexOf("\t"))
                    + tabStrippedLine.substring(tabStrippedLine.indexOf("\t") + 1, tabStrippedLine.length());
        }
    }

    private static String[] splitDataCsvFields(String csvLine) {
        String[] dataRowFields = new String[32];
        int csvFieldIndex = 0;
        int csvFieldStart = 0;
        while (csvLine.indexOf(",", csvFieldStart) >= 0) {
            dataRowFields[csvFieldIndex] = csvLine.substring(csvFieldStart, csvLine.indexOf(",", csvFieldStart))
                    .replace("&sbquo;", ",");
            csvFieldStart = csvLine.indexOf(",", csvFieldStart) + 1;
            csvFieldIndex++;
        }
        dataRowFields[csvFieldIndex] = csvLine.substring(csvFieldStart, csvLine.length()).replace("&sbquo;", ",");
        return dataRowFields;
    }
}
