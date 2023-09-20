package net.minecraft.client.gui.screens.worldselection;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.DatapackLoadFailureScreen;
import net.minecraft.client.gui.screens.NoticeWithLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.commands.Commands;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.WorldStem;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.util.MemoryReserve;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.storage.WorldData;
import net.minecraft.world.level.validation.ContentValidationException;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class WorldOpenFlows {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Minecraft minecraft;
    private final LevelStorageSource levelSource;

    public WorldOpenFlows(Minecraft minecraft, LevelStorageSource levelSource) {
        this.minecraft = minecraft;
        this.levelSource = levelSource;
    }

    public void loadLevel(Screen lastScreen, String levelName) {
        try {
            this.doLoadLevel(lastScreen, levelName, false, true);
        } catch (OutOfMemoryError outOfMemoryError) {
            MemoryReserve.release();
            System.gc();
            String string = "Ran out of memory trying to read level data of world folder \"" + levelName + "\"";
            LOGGER.error(LogUtils.FATAL_MARKER, string);
            OutOfMemoryError outOfMemoryError2 = new OutOfMemoryError("Ran out of memory reading level data");
            outOfMemoryError2.initCause(outOfMemoryError);
            CrashReport crashReport = CrashReport.forThrowable(outOfMemoryError2, string);
            CrashReportCategory crashReportCategory = crashReport.addCategory("World details");
            crashReportCategory.setDetail("World folder", levelName);
            throw new ReportedException(crashReport);
        }
    }

    public void createFreshLevel(
        String levelName, LevelSettings levelSettings, WorldOptions worldOptions, Function<RegistryAccess, WorldDimensions> dimensionsGetter
    ) {
        LevelStorageSource.LevelStorageAccess levelStorageAccess = this.createWorldAccess(levelName);
        if (levelStorageAccess != null) {
            PackRepository packRepository = ServerPacksSource.createPackRepository(levelStorageAccess);
            WorldDataConfiguration worldDataConfiguration = levelSettings.getDataConfiguration();

            try {
                WorldLoader.PackConfig packConfig = new WorldLoader.PackConfig(packRepository, worldDataConfiguration, false, false);
                WorldStem worldStem = this.loadWorldDataBlocking(
                    packConfig,
                    dataLoadContext -> {
                        WorldDimensions.Complete complete = dimensionsGetter.apply(dataLoadContext.datapackWorldgen())
                            .bake(dataLoadContext.datapackDimensions().registryOrThrow(Registries.LEVEL_STEM));
                        return new WorldLoader.DataLoadOutput<>(
                            new PrimaryLevelData(levelSettings, worldOptions, complete.specialWorldProperty(), complete.lifecycle()),
                            complete.dimensionsRegistryAccess()
                        );
                    },
                    WorldStem::new
                );
                this.minecraft.doWorldLoad(levelName, levelStorageAccess, packRepository, worldStem, true);
            } catch (Exception exception) {
                LOGGER.warn("Failed to load datapacks, can't proceed with server load", exception);
                safeCloseAccess(levelStorageAccess, levelName);
            }
        }
    }

    @Nullable
    private LevelStorageSource.LevelStorageAccess createWorldAccess(String levelName) {
        try {
            return this.levelSource.validateAndCreateAccess(levelName);
        } catch (IOException iOException) {
            LOGGER.warn("Failed to read level {} data", levelName, iOException);
            SystemToast.onWorldAccessFailure(this.minecraft, levelName);
            this.minecraft.setScreen(null);
            return null;
        } catch (ContentValidationException contentValidationException) {
            LOGGER.warn("{}", contentValidationException.getMessage());
            this.minecraft.setScreen(NoticeWithLinkScreen.createWorldSymlinkWarningScreen(null));
            return null;
        }
    }

    public void createLevelFromExistingSettings(
        LevelStorageSource.LevelStorageAccess levelStorage,
        ReloadableServerResources resources,
        LayeredRegistryAccess<RegistryLayer> registries,
        WorldData worldData
    ) {
        PackRepository packRepository = ServerPacksSource.createPackRepository(levelStorage);
        CloseableResourceManager closeableResourceManager = new WorldLoader.PackConfig(packRepository, worldData.getDataConfiguration(), false, false)
            .createResourceManager()
            .getSecond();
        this.minecraft
            .doWorldLoad(
                levelStorage.getLevelId(), levelStorage, packRepository, new WorldStem(closeableResourceManager, resources, registries, worldData), true
            );
    }

    private WorldStem loadWorldStem(LevelStorageSource.LevelStorageAccess levelStorage, boolean safeMode, PackRepository packRepository) throws Exception {
        WorldLoader.PackConfig packConfig = this.getPackConfigFromLevelData(levelStorage, safeMode, packRepository);
        return this.loadWorldDataBlocking(
            packConfig,
            dataLoadContext -> {
                DynamicOps<Tag> dynamicOps = RegistryOps.create(NbtOps.INSTANCE, dataLoadContext.datapackWorldgen());
                Registry<LevelStem> registry = dataLoadContext.datapackDimensions().registryOrThrow(Registries.LEVEL_STEM);
                Pair<WorldData, WorldDimensions.Complete> pair = levelStorage.getDataTag(
                    dynamicOps, dataLoadContext.dataConfiguration(), registry, dataLoadContext.datapackWorldgen().allRegistriesLifecycle()
                );
                if (pair == null) {
                    throw new IllegalStateException("Failed to load world");
                } else {
                    return new WorldLoader.DataLoadOutput<>(pair.getFirst(), pair.getSecond().dimensionsRegistryAccess());
                }
            },
            WorldStem::new
        );
    }

    public Pair<LevelSettings, WorldCreationContext> recreateWorldData(LevelStorageSource.LevelStorageAccess levelStorage) throws Exception {
        PackRepository packRepository = ServerPacksSource.createPackRepository(levelStorage);
        WorldLoader.PackConfig packConfig = this.getPackConfigFromLevelData(levelStorage, false, packRepository);

        @Environment(EnvType.CLIENT)
        record Data(LevelSettings levelSettings, WorldOptions options, Registry<LevelStem> existingDimensions) {
        }

        return this.loadWorldDataBlocking(
            packConfig,
            dataLoadContext -> {
                DynamicOps<Tag> dynamicOps = RegistryOps.create(NbtOps.INSTANCE, dataLoadContext.datapackWorldgen());
                Registry<LevelStem> registry = new MappedRegistry<>(Registries.LEVEL_STEM, Lifecycle.stable()).freeze();
                Pair<WorldData, WorldDimensions.Complete> pair = levelStorage.getDataTag(
                    dynamicOps, dataLoadContext.dataConfiguration(), registry, dataLoadContext.datapackWorldgen().allRegistriesLifecycle()
                );
                if (pair == null) {
                    throw new IllegalStateException("Failed to load world");
                } else {
                    return new WorldLoader.DataLoadOutput<>(
                        new Data(pair.getFirst().getLevelSettings(), pair.getFirst().worldGenOptions(), pair.getSecond().dimensions()),
                        dataLoadContext.datapackDimensions()
                    );
                }
            },
            (closeableResourceManager, reloadableServerResources, layeredRegistryAccess, data) -> {
                closeableResourceManager.close();
                return Pair.of(
                    data.levelSettings,
                    new WorldCreationContext(
                        data.options,
                        new WorldDimensions(data.existingDimensions),
                        layeredRegistryAccess,
                        reloadableServerResources,
                        data.levelSettings.getDataConfiguration()
                    )
                );
            }
        );
    }

    private WorldLoader.PackConfig getPackConfigFromLevelData(
        LevelStorageSource.LevelStorageAccess levelStorage, boolean functionCompilationLevel, PackRepository packConfig
    ) {
        WorldDataConfiguration worldDataConfiguration = levelStorage.getDataConfiguration();
        if (worldDataConfiguration == null) {
            throw new IllegalStateException("Failed to load data pack config");
        } else {
            return new WorldLoader.PackConfig(packConfig, worldDataConfiguration, functionCompilationLevel, false);
        }
    }

    public WorldStem loadWorldStem(LevelStorageSource.LevelStorageAccess levelStorage, boolean safeMode) throws Exception {
        PackRepository packRepository = ServerPacksSource.createPackRepository(levelStorage);
        return this.loadWorldStem(levelStorage, safeMode, packRepository);
    }

    private <D, R> R loadWorldDataBlocking(
        WorldLoader.PackConfig packConfig, WorldLoader.WorldDataSupplier<D> worldDataSupplier, WorldLoader.ResultFactory<D, R> resultFactory
    ) throws Exception {
        WorldLoader.InitConfig initConfig = new WorldLoader.InitConfig(packConfig, Commands.CommandSelection.INTEGRATED, 2);
        CompletableFuture<R> completableFuture = WorldLoader.load(initConfig, worldDataSupplier, resultFactory, Util.backgroundExecutor(), this.minecraft);
        this.minecraft.managedBlock(completableFuture::isDone);
        return completableFuture.get();
    }

    private void doLoadLevel(Screen lastScreen, String levelName, boolean safeMode, boolean checkAskForBackup) {
        LevelStorageSource.LevelStorageAccess levelStorageAccess = this.createWorldAccess(levelName);
        if (levelStorageAccess != null) {
            PackRepository packRepository = ServerPacksSource.createPackRepository(levelStorageAccess);

            WorldStem worldStem;
            try {
                worldStem = this.loadWorldStem(levelStorageAccess, safeMode, packRepository);
            } catch (Exception exception) {
                LOGGER.warn("Failed to load level data or datapacks, can't proceed with server load", exception);
                if (!safeMode) {
                    this.minecraft.setScreen(new DatapackLoadFailureScreen(() -> this.doLoadLevel(lastScreen, levelName, true, checkAskForBackup)));
                } else {
                    this.minecraft
                        .setScreen(
                            new AlertScreen(
                                () -> this.minecraft.setScreen(null),
                                Component.translatable("datapackFailure.safeMode.failed.title"),
                                Component.translatable("datapackFailure.safeMode.failed.description"),
                                CommonComponents.GUI_TO_TITLE,
                                true
                            )
                        );
                }

                safeCloseAccess(levelStorageAccess, levelName);
                return;
            }

            WorldData worldData = worldStem.worldData();
            boolean bl = worldData.worldGenOptions().isOldCustomizedWorld();
            boolean bl2 = worldData.worldGenSettingsLifecycle() != Lifecycle.stable();
            if (!checkAskForBackup || !bl && !bl2) {
                this.minecraft
                    .getDownloadedPackSource()
                    .loadBundledResourcePack(levelStorageAccess)
                    .thenApply(void_ -> true)
                    .exceptionallyComposeAsync(throwable -> {
                        LOGGER.warn("Failed to load pack: ", throwable);
                        return this.promptBundledPackLoadFailure();
                    }, this.minecraft)
                    .thenAcceptAsync(boolean_ -> {
                        if (boolean_) {
                            this.minecraft.doWorldLoad(levelName, levelStorageAccess, packRepository, worldStem, false);
                        } else {
                            worldStem.close();
                            safeCloseAccess(levelStorageAccess, levelName);
                            this.minecraft.getDownloadedPackSource().clearServerPack().thenRunAsync(() -> this.minecraft.setScreen(lastScreen), this.minecraft);
                        }
                    }, this.minecraft)
                    .exceptionally(throwable -> {
                        this.minecraft.delayCrash(CrashReport.forThrowable(throwable, "Load world"));
                        return null;
                    });
            } else {
                this.askForBackup(lastScreen, levelName, bl, () -> this.doLoadLevel(lastScreen, levelName, safeMode, false));
                worldStem.close();
                safeCloseAccess(levelStorageAccess, levelName);
            }
        }
    }

    private CompletableFuture<Boolean> promptBundledPackLoadFailure() {
        CompletableFuture<Boolean> completableFuture = new CompletableFuture<>();
        this.minecraft
            .setScreen(
                new ConfirmScreen(
                    completableFuture::complete,
                    Component.translatable("multiplayer.texturePrompt.failure.line1"),
                    Component.translatable("multiplayer.texturePrompt.failure.line2"),
                    CommonComponents.GUI_PROCEED,
                    CommonComponents.GUI_CANCEL
                )
            );
        return completableFuture;
    }

    private static void safeCloseAccess(LevelStorageSource.LevelStorageAccess levelStorage, String levelName) {
        try {
            levelStorage.close();
        } catch (IOException iOException) {
            LOGGER.warn("Failed to unlock access to level {}", levelName, iOException);
        }
    }

    private void askForBackup(Screen lastScreen, String levelName, boolean customized, Runnable loadLevel) {
        Component component;
        Component component2;
        if (customized) {
            component = Component.translatable("selectWorld.backupQuestion.customized");
            component2 = Component.translatable("selectWorld.backupWarning.customized");
        } else {
            component = Component.translatable("selectWorld.backupQuestion.experimental");
            component2 = Component.translatable("selectWorld.backupWarning.experimental");
        }

        this.minecraft.setScreen(new BackupConfirmScreen(lastScreen, (bl, bl2) -> {
            if (bl) {
                EditWorldScreen.makeBackupAndShowToast(this.levelSource, levelName);
            }

            loadLevel.run();
        }, component, component2, false));
    }

    public static void confirmWorldCreation(Minecraft minecraft, CreateWorldScreen screen, Lifecycle lifecycle, Runnable loadWorld, boolean skipWarnings) {
        BooleanConsumer booleanConsumer = bl -> {
            if (bl) {
                loadWorld.run();
            } else {
                minecraft.setScreen(screen);
            }
        };
        if (skipWarnings || lifecycle == Lifecycle.stable()) {
            loadWorld.run();
        } else if (lifecycle == Lifecycle.experimental()) {
            minecraft.setScreen(
                new ConfirmScreen(
                    booleanConsumer,
                    Component.translatable("selectWorld.warning.experimental.title"),
                    Component.translatable("selectWorld.warning.experimental.question")
                )
            );
        } else {
            minecraft.setScreen(
                new ConfirmScreen(
                    booleanConsumer,
                    Component.translatable("selectWorld.warning.deprecated.title"),
                    Component.translatable("selectWorld.warning.deprecated.question")
                )
            );
        }
    }
}

