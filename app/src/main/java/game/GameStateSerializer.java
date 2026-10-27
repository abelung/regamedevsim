package game;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import ikar.android.util.SaveSlotBundle;
import runtime.GameRuntime;

/** Serializes in-memory sim state into the save-slot blob. */
final class GameStateSerializer {

    private GameStateSerializer() {
    }

    static void serializeGameStateBlob(GameSimulation sim, int activeSaveSlot) {
        try (ByteArrayOutputStream saveBlobByteBuffer = new ByteArrayOutputStream();
             DataOutputStream dataOutputStream = new DataOutputStream(saveBlobByteBuffer)) {
            dataOutputStream.writeInt(GameSimulation.speechBubbles.presetWriteIndex);
            GameSimulation.simPerf.writeOfficeSpeedToSave(dataOutputStream);
            dataOutputStream.writeInt(GameSimulation.clock.weekIndex);
            dataOutputStream.writeInt(GameSimulation.clock.weekTick);
            GameSimulation.sprites.writeSpritePoolToSave(dataOutputStream);
            GameSimulation.sprites.writeOfficePropSpritesToSave(dataOutputStream);
            GameSimulation.monthlyBudget.writeToSave(dataOutputStream);
            GameSimulation.office.writeDeskSlotsToSave(dataOutputStream);
            GameSimulation.booth.writeToSave(dataOutputStream);
            GameSimulation.banners.writeSelectedPageToSave(dataOutputStream);
            GameSimulation.jobFair.writeToSave(dataOutputStream);
            GameSimulation.office.writeStaffRosterSizeToSave(dataOutputStream);
            GameSimulation.office.writeStaffMembersToSave(dataOutputStream);
            GameSimulation.office.writeDeskAssignmentsToSave(dataOutputStream);
            GameSimulation.booth.writeStaffSlotsToSave(dataOutputStream);
            GameSimulation.yearEndStats.writeToSave(dataOutputStream);
            dataOutputStream.writeUTF(GameSimulation.economy.activeCompanyName);
            dataOutputStream.writeInt(GameSimulation.office.staffSlotCount);
            dataOutputStream.writeInt(GameSimulation.devProject.assignedStaffCount);
            dataOutputStream.writeInt(GameSimulation.economy.themePopularity);
            dataOutputStream.writeInt(GameSimulation.sprites.officeSizeTier);
            dataOutputStream.writeInt(GameSimulation.sprites.furnitureCropRow);
            dataOutputStream.writeInt(GameSimulation.sprites.seatedBodyCropRow);
            dataOutputStream.writeInt(GameSimulation.sprites.walkingBodyCropRow);
            dataOutputStream.writeInt(GameSimulation.economy.totalDevPoints);
            dataOutputStream.writeInt(GameSimulation.sequelSales.projectCount);
            dataOutputStream.writeLong(GameSimulation.sales.totalRevenueMan);
            GameSimulation.gameMarket.writeGenrePopularityPointsToSave(dataOutputStream);
            dataOutputStream.writeInt(GameSimulation.economy.legacySaveIntBeforeMasterpiece);
            dataOutputStream.writeInt(GameSimulation.economy.masterpieceGameCount);
            dataOutputStream.writeUTF(GameSimulation.gameCatalog.defaultNoReleaseGamesLabel);
            dataOutputStream.writeInt(GameSimulation.sales.saveBestSellerUnits);
            GameSimulation.hallOfFame.writeRankEntriesToSave(dataOutputStream);
            GameSimulation.devProject.writeActiveProjectFieldsToSave(dataOutputStream);
            dataOutputStream.writeInt(GameSimulation.sequelSales.sourceGameIndex);
            dataOutputStream.writeInt(GameSimulation.devContracts.activeContractSlotIndex);
            dataOutputStream.writeInt(GameSimulation.devContracts.legacySaveIntBeforeDirector);
            dataOutputStream.writeInt(GameSimulation.catalog.selectedDirectorIndex);
            GameSimulation.devProject.writeMilestoneTimerAndStatTargetsToSave(dataOutputStream);
            GameSimulation.perks.playerPerkFlags.writeTo(dataOutputStream);
            GameSimulation.staffDevStats.writeTo(dataOutputStream);
            GameSimulation.booth.writeStaffAssignGridToSave(dataOutputStream);
            dataOutputStream.writeInt(GameSimulation.sequelSales.themeMatchKind);
            dataOutputStream.writeInt(GameSimulation.sequelSales.consoleMatchKind);
            GameSimulation.items.writeSaveBeforeDevContractBlueprints(dataOutputStream);
            GameSimulation.catalog.writeDevContractBlueprintSaveCountersToSave(dataOutputStream);
            GameSimulation.items.writeSaveAfterDevContractBlueprints(dataOutputStream);
            GameSimulation.devContracts.writeContractSlotsToSave(dataOutputStream);
            GameSimulation.catalog.platformReleaseHistory.writeToSave(
                    dataOutputStream, GameSimulation.devContracts.ownedEngineLevelBySlot);
            GameSimulation.sequelSales.writeTrackingFieldsToSave(dataOutputStream);
            dataOutputStream.writeInt(GameSimulation.gameCatalog.gamesReleasedCount);
            GameSimulation.gameCatalog.writeGamesToSave(dataOutputStream);
            GameSimulation.gameCatalog.writeSaleSlotsToSave(dataOutputStream);
            GameSimulation.catalog.writeThemeAndConsoleProgressToSave(dataOutputStream);
            GameSimulation.gameMarket.writePlatformAwardSlotsToSave(dataOutputStream);
            GameSimulation.devProject.writeProjectSlotsToSave(dataOutputStream);
            int sequelProjectSlotIndex = GameSimulation.devProject.slotByReleaseIndex[GameSimulation.sequelSales.slotLookupGenreId];
            DevProjectSlot sequelProjectSlot = GameSimulation.devProject.slots[sequelProjectSlotIndex];
            dataOutputStream.writeUTF(sequelProjectSlot.title);
            dataOutputStream.writeInt(sequelProjectSlot.hardSpriteIndex);
            dataOutputStream.writeInt(GameSimulation.office.officeEntityHighWater);
            dataOutputStream.writeInt(GameSimulation.clock.newGameCutsceneTick);
            GameSimulation.office.writeOfficeEntitiesToSave(dataOutputStream);
            GameSimulation.tutorialMilestones.writeToSave(dataOutputStream);
            GameSimulation.perks.writeSimFlagArraysToSave(dataOutputStream);
            dataOutputStream.writeInt(GameSimulation.events.tutorialEventPendingCount);
            GameSimulation.events.writeQueueToSave(dataOutputStream);
            dataOutputStream.writeInt(GameSimulation.economy.moneyYenMan);
            GameSimulation.economy.moneyLedger.writeToSave(dataOutputStream);
            GameSimulation.gameCatalog.writeRecentGameTitleSlotRingToSave(dataOutputStream);
            GameSimulation.booth.writeStaffPortraitPairsToSave(dataOutputStream, GameSimulation.office);
            dataOutputStream.flush();
            if (sim.runtime.lastSaveError == null) {
                sim.runtime.lastSaveError = new SaveSlotBundle(
                        GameRuntime.backupSaveSlotTemplates,
                        GameRuntime.backupSaveSlotInts,
                        GameRuntime.backupSaveSlotLongs,
                        GameRuntime.backupSaveSlotStrings,
                        GameRuntime.backupSaveSlotBytes);
            }
            sim.runtime.lastSaveError.saveBlobChunks[0] = saveBlobByteBuffer.toByteArray();
            sim.runtime.writeBackupSaveSlot(activeSaveSlot == 2);
        } catch (IOException ioError) {
            throw new RuntimeException(ioError);
        }
    }
}
