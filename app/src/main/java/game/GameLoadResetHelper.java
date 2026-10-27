package game;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;

import ikar.android.util.RdgsLog;

/** Save-slot load and new-game reset orchestration. */
final class GameLoadResetHelper {

    private GameLoadResetHelper() {
    }

    static void loadOrResetGame(GameSimulation sim, int gameLoadMode, int saveSlotIndex) {
        GameSimulation.boot.lastLoadPhase = "start";
        sim.wipePrimarySaveSlot();
        if (gameLoadMode == 0) {
            sim.loadCompanyProfileFromSlot();
        }
        if (gameLoadMode == 1) {
            GameSimulation.boot.pendingLoadFromSlot = 1;
            GameSimulation.boot.lastLoadPhase = "loadSaveFromSlot";
            sim.runtime.loadSaveFromSlot(saveSlotIndex == 2);
            byte[] loadBlob = sim.runtime.lastSaveError != null ? sim.runtime.lastSaveError.saveBlobChunks[0] : null;
            if (loadBlob == null || loadBlob.length <= 8) {
                RdgsLog.e("GameSim: loadOrResetGame empty blob slot=" + saveSlotIndex
                        + " auto=" + (saveSlotIndex == 2)
                        + " bytes=" + (loadBlob == null ? "null" : loadBlob.length));
                throw new RuntimeException("Save slot " + saveSlotIndex + " is empty or corrupt");
            }
            try (ByteArrayInputStream saveBlobByteStream = new ByteArrayInputStream(loadBlob);
                 DataInputStream saveBlobInputStream = new DataInputStream(saveBlobByteStream)) {
                GameSimulation.boot.lastLoadPhase = "blob-header";
                GameSimulation.speechBubbles.presetWriteIndex = saveBlobInputStream.readInt();
                GameSimulation.simPerf.readOfficeSpeedFromSave(saveBlobInputStream);
                GameSimulation.clock.weekIndex = saveBlobInputStream.readInt();
                GameSimulation.clock.weekTick = saveBlobInputStream.readInt();
                GameSimulation.sprites.readSpritePoolFromSave(saveBlobInputStream);
                GameSimulation.sprites.readOfficePropSpritesFromSave(saveBlobInputStream);
                GameSimulation.boot.lastLoadPhase = "sprites";
                GameSimulation.monthlyBudget.readFromSave(saveBlobInputStream);
                GameSimulation.office.readDeskSlotsFromSave(saveBlobInputStream);
                GameSimulation.booth.readFromSave(saveBlobInputStream);
                GameSimulation.banners.readSelectedPageFromSave(saveBlobInputStream);
                GameSimulation.jobFair.readFromSave(saveBlobInputStream);
                GameSimulation.office.readStaffRosterSizeFromSave(saveBlobInputStream);
                GameSimulation.office.readStaffMembersFromSave(saveBlobInputStream);
                GameSimulation.office.readDeskAssignmentsFromSave(saveBlobInputStream);
                GameSimulation.boot.lastLoadPhase = "staff-roster";
                GameSimulation.booth.readStaffSlotsFromSave(saveBlobInputStream);
                GameSimulation.yearEndStats.readFromSave(saveBlobInputStream);
                GameSimulation.economy.activeCompanyName = saveBlobInputStream.readUTF();
                GameSimulation.office.staffSlotCount = saveBlobInputStream.readInt();
                GameSimulation.devProject.assignedStaffCount = saveBlobInputStream.readInt();
                GameSimulation.economy.themePopularity = saveBlobInputStream.readInt();
                GameSimulation.sprites.officeSizeTier = saveBlobInputStream.readInt();
                GameSimulation.sprites.furnitureCropRow = saveBlobInputStream.readInt();
                GameSimulation.sprites.seatedBodyCropRow = saveBlobInputStream.readInt();
                GameSimulation.sprites.walkingBodyCropRow = saveBlobInputStream.readInt();
                GameSimulation.economy.totalDevPoints = saveBlobInputStream.readInt();
                GameSimulation.sequelSales.projectCount = saveBlobInputStream.readInt();
                GameSimulation.sales.totalRevenueMan = saveBlobInputStream.readLong();
                GameSimulation.gameMarket.readGenrePopularityPointsFromSave(saveBlobInputStream);
                GameSimulation.economy.legacySaveIntBeforeMasterpiece = saveBlobInputStream.readInt();
                GameSimulation.economy.masterpieceGameCount = saveBlobInputStream.readInt();
                GameSimulation.gameCatalog.defaultNoReleaseGamesLabel = saveBlobInputStream.readUTF();
                GameSimulation.sales.saveBestSellerUnits = saveBlobInputStream.readInt();
                GameSimulation.hallOfFame.readRankEntriesFromSave(saveBlobInputStream);
                GameSimulation.devProject.readActiveProjectFieldsFromSave(saveBlobInputStream);
                GameSimulation.sequelSales.sourceGameIndex = saveBlobInputStream.readInt();
                GameSimulation.devContracts.activeContractSlotIndex = saveBlobInputStream.readInt();
                GameSimulation.devContracts.legacySaveIntBeforeDirector = saveBlobInputStream.readInt();
                GameSimulation.catalog.selectedDirectorIndex = saveBlobInputStream.readInt();
                GameSimulation.devProject.readMilestoneTimerAndStatTargetsFromSave(saveBlobInputStream);
                GameSimulation.perks.playerPerkFlags.readFrom(saveBlobInputStream);
                GameSimulation.staffDevStats.readFrom(saveBlobInputStream);
                GameSimulation.booth.readStaffAssignGridFromSave(saveBlobInputStream);
                GameSimulation.sequelSales.themeMatchKind = saveBlobInputStream.readInt();
                GameSimulation.sequelSales.consoleMatchKind = saveBlobInputStream.readInt();
                GameSimulation.items.readSaveBeforeDevContractBlueprints(saveBlobInputStream);
                GameSimulation.catalog.readDevContractBlueprintSaveCountersFromSave(saveBlobInputStream);
                GameSimulation.items.readSaveAfterDevContractBlueprints(saveBlobInputStream);
                GameSimulation.devContracts.readContractSlotsFromSave(saveBlobInputStream);
                GameSimulation.catalog.platformReleaseHistory.readFromSave(
                        saveBlobInputStream, GameSimulation.devContracts.ownedEngineLevelBySlot);
                GameSimulation.sequelSales.readTrackingFieldsFromSave(saveBlobInputStream);
                GameSimulation.gameCatalog.gamesReleasedCount = saveBlobInputStream.readInt();
                GameSimulation.boot.lastLoadPhase = "GameSimulation.gameCatalog.games";
                GameSimulation.gameCatalog.readGamesFromSave(saveBlobInputStream);
                GameSimulation.boot.lastLoadPhase = "sales-slots";
                GameSimulation.gameCatalog.readSaleSlotsFromSave(saveBlobInputStream);
                GameSimulation.catalog.readThemeAndConsoleProgressFromSave(saveBlobInputStream);
                if (GameSimulation.clock.weekIndex == 0 && GameSimulation.gameCatalog.gamesReleasedCount == 0) {
                    GameSimulation.reloadThemeAndConsoleUnlockFromZzData();
                }
                GameSimulation.gameMarket.readPlatformAwardSlotsFromSave(saveBlobInputStream);
                GameSimulation.devProject.readProjectSlotsFromSave(saveBlobInputStream);
                int sequelProjectSlotIndex = GameSimulation.devProject.slotByReleaseIndex[GameSimulation.sequelSales.slotLookupGenreId];
                DevProjectSlot sequelProjectSlot = GameSimulation.devProject.slots[sequelProjectSlotIndex];
                sequelProjectSlot.title = saveBlobInputStream.readUTF();
                sequelProjectSlot.hardSpriteIndex = saveBlobInputStream.readInt();
                GameSimulation.office.officeEntityHighWater = saveBlobInputStream.readInt();
                GameSimulation.clock.newGameCutsceneTick = saveBlobInputStream.readInt();
                GameSimulation.boot.lastLoadPhase = "office-entities";
                GameSimulation.office.readOfficeEntitiesFromSave(saveBlobInputStream);
                GameSimulation.tutorialMilestones.readFromSave(saveBlobInputStream);
                GameSimulation.perks.readSimFlagArraysFromSave(saveBlobInputStream);
                GameSimulation.events.tutorialEventPendingCount = saveBlobInputStream.readInt();
                GameSimulation.events.readQueueFromSave(saveBlobInputStream);
                GameSimulation.economy.moneyYenMan = saveBlobInputStream.readInt();
                GameSimulation.boot.lastLoadPhase = "money-ledger";
                GameSimulation.economy.moneyLedger.readFromSave(saveBlobInputStream);
                GameSimulation.gameCatalog.readRecentGameTitleSlotRingFromSave(saveBlobInputStream);
                GameSimulation.booth.readStaffPortraitPairsFromSave(saveBlobInputStream, GameSimulation.office);
                GameSimulation.events.tutorialEventPendingCount = 0;
                for (int gameEventClearIndex = 0; gameEventClearIndex < GameSimulation.events.queue.length; gameEventClearIndex++) {
                    GameSimulation.events.queue[gameEventClearIndex].clear();
                }
                GameSimulation.boot.lastLoadPhase = "finalize";
                sim.loadOfficeFloorAndOverlay(GameSimulation.sprites.officeSizeTier);
                sim.rebuildOfficeSpritePool(GameSimulation.sprites.officeSizeTier, 0);
                sim.playAudioTrack(0, -1);
                GameSimulation.screenNav.screenId = ScreenNavigationState.SCREEN_OFFICE;
                GameSimulation.screenNav.tutorialPhase = 0;
                GameSimulation.boot.pendingLoadFromSlot = 0;
                GameSimulation.boot.simulationRunning = 1;
                GameSimulation.input.dispatchEnabled = 1;
                sim.tickLoop.resetToScene(sim.runtime.gameSim);
                GameSimulation.boot.lastLoadPhase = "done";
            } catch (IOException ioError) {
                RdgsLog.e("GameSim: loadOrResetGame FAILED phase=" + GameSimulation.boot.lastLoadPhase
                        + " slot=" + saveSlotIndex + " auto=" + (saveSlotIndex == 2)
                        + " blobBytes=" + loadBlob.length, ioError);
                throw new RuntimeException(ioError);
            } catch (RuntimeException runtimeError) {
                RdgsLog.e("GameSim: loadOrResetGame FAILED phase=" + GameSimulation.boot.lastLoadPhase
                        + " slot=" + saveSlotIndex + " auto=" + (saveSlotIndex == 2)
                        + " blobBytes=" + loadBlob.length, runtimeError);
                throw runtimeError;
            }
        }
    }
}
