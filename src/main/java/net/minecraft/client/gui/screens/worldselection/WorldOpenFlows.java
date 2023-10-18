package net.minecraft.client.gui.screens.worldselection;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.Lifecycle;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.DatapackLoadFailureScreen;
import net.minecraft.client.gui.screens.GenericDirtMessageScreen;
import net.minecraft.client.gui.screens.NoticeWithLinkScreen;
import net.minecraft.client.gui.screens.RecoverWorldDataScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.commands.Commands;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.ReportedNbtException;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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
import net.minecraft.world.level.storage.LevelDataAndDimensions;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.storage.WorldData;
import net.minecraft.world.level.validation.ContentValidationException;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class WorldOpenFlows {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Minecraft minecraft;
    private final LevelStorageSource levelSource;

    public WorldOpenFlows(Minecraft minecraft, LevelStorageSource levelStorageSource) {
        this.minecraft = minecraft;
        this.levelSource = levelStorageSource;
    }

    public void createFreshLevel(String string, LevelSettings levelSettings, WorldOptions worldOptions, Function<RegistryAccess, WorldDimensions> function, Screen screen) {
        this.minecraft.forceSetScreen(new GenericDirtMessageScreen(Component.translatable("selectWorld.data_read")));
        LevelStorageSource.LevelStorageAccess levelStorageAccess = this.createWorldAccess(string);
        if (levelStorageAccess != null) {
            PackRepository packRepository = ServerPacksSource.createPackRepository(levelStorageAccess);
            WorldDataConfiguration worldDataConfiguration = levelSettings.getDataConfiguration();

            try {
                WorldLoader.PackConfig packConfig = new WorldLoader.PackConfig(packRepository, worldDataConfiguration, false, false);
                WorldStem worldStem = (WorldStem)this.loadWorldDataBlocking(packConfig, (dataLoadContext) -> {
                    WorldDimensions.Complete complete = ((WorldDimensions)function.apply(dataLoadContext.datapackWorldgen())).bake(dataLoadContext.datapackDimensions().registryOrThrow(Registries.LEVEL_STEM));
                    return new WorldLoader.DataLoadOutput(new PrimaryLevelData(levelSettings, worldOptions, complete.specialWorldProperty(), complete.lifecycle()), complete.dimensionsRegistryAccess());
                }, WorldStem::new);
                this.minecraft.doWorldLoad(levelStorageAccess, packRepository, worldStem, true);
            } catch (Exception var11) {
                LOGGER.warn((String)"Failed to load datapacks, can't proceed with server load", (Throwable)var11);
                levelStorageAccess.safeClose();
                this.minecraft.setScreen(screen);
            }

        }
    }

    @Nullable
    private LevelStorageSource.LevelStorageAccess createWorldAccess(String string) {
        try {
            return this.levelSource.validateAndCreateAccess(string);
        } catch (IOException var3) {
            LOGGER.warn((String)"Failed to read level {} data", (Object)string, (Object)var3);
            SystemToast.onWorldAccessFailure(this.minecraft, string);
            this.minecraft.setScreen((Screen)null);
            return null;
        } catch (ContentValidationException var4) {
            LOGGER.warn((String)"{}", (Object)var4.getMessage());
            this.minecraft.setScreen(NoticeWithLinkScreen.createWorldSymlinkWarningScreen(() -> {
                this.minecraft.setScreen((Screen)null);
            }));
            return null;
        }
    }

    public void createLevelFromExistingSettings(LevelStorageSource.LevelStorageAccess levelStorageAccess, ReloadableServerResources reloadableServerResources, LayeredRegistryAccess<RegistryLayer> layeredRegistryAccess, WorldData worldData) {
        PackRepository packRepository = ServerPacksSource.createPackRepository(levelStorageAccess);
        CloseableResourceManager closeableResourceManager = (CloseableResourceManager)(new WorldLoader.PackConfig(packRepository, worldData.getDataConfiguration(), false, false)).createResourceManager().getSecond();
        this.minecraft.doWorldLoad(levelStorageAccess, packRepository, new WorldStem(closeableResourceManager, reloadableServerResources, layeredRegistryAccess, worldData), true);
    }

    public WorldStem loadWorldStem(Dynamic<?> dynamic, boolean bl, PackRepository packRepository) throws Exception {
        WorldLoader.PackConfig packConfig = LevelStorageSource.getPackConfig(dynamic, packRepository, bl);
        return (WorldStem)this.loadWorldDataBlocking(packConfig, (dataLoadContext) -> {
            Registry<LevelStem> registry = dataLoadContext.datapackDimensions().registryOrThrow(Registries.LEVEL_STEM);
            LevelDataAndDimensions levelDataAndDimensions = LevelStorageSource.getLevelDataAndDimensions(dynamic, dataLoadContext.dataConfiguration(), registry, dataLoadContext.datapackWorldgen());
            return new WorldLoader.DataLoadOutput(levelDataAndDimensions.worldData(), levelDataAndDimensions.dimensions().dimensionsRegistryAccess());
        }, WorldStem::new);
    }

    public Pair<LevelSettings, WorldCreationContext> recreateWorldData(LevelStorageSource.LevelStorageAccess levelStorageAccess) throws Exception {
        PackRepository packRepository = ServerPacksSource.createPackRepository(levelStorageAccess);
        Dynamic<?> dynamic = levelStorageAccess.getDataTag();
        WorldLoader.PackConfig packConfig = LevelStorageSource.getPackConfig(dynamic, packRepository, false);
        return (Pair)this.loadWorldDataBlocking(packConfig, (dataLoadContext) -> {
            Registry<LevelStem> registry = (new MappedRegistry(Registries.LEVEL_STEM, Lifecycle.stable())).freeze();
            LevelDataAndDimensions levelDataAndDimensions = LevelStorageSource.getLevelDataAndDimensions(dynamic, dataLoadContext.dataConfiguration(), registry, dataLoadContext.datapackWorldgen());

            @Environment(EnvType.CLIENT)
            record Data(LevelSettings levelSettings, WorldOptions options, Registry<LevelStem> existingDimensions) {
                Data(LevelSettings levelSettings, WorldOptions worldOptions, Registry<LevelStem> registry) {
                    this.levelSettings = levelSettings;
                    this.options = worldOptions;
                    this.existingDimensions = registry;
                }

                public LevelSettings levelSettings() {
                    return this.levelSettings;
                }

                public WorldOptions options() {
                    return this.options;
                }

                public Registry<LevelStem> existingDimensions() {
                    return this.existingDimensions;
                }
            }

            return new WorldLoader.DataLoadOutput(new Data(levelDataAndDimensions.worldData().getLevelSettings(), levelDataAndDimensions.worldData().worldGenOptions(), levelDataAndDimensions.dimensions().dimensions()), dataLoadContext.datapackDimensions());
        }, (closeableResourceManager, reloadableServerResources, layeredRegistryAccess, lvt3) -> {
            closeableResourceManager.close();
            return Pair.of(lvt3.levelSettings, new WorldCreationContext(lvt3.options, new WorldDimensions(lvt3.existingDimensions), layeredRegistryAccess, reloadableServerResources, lvt3.levelSettings.getDataConfiguration()));
        });
    }

    private <D, R> R loadWorldDataBlocking(WorldLoader.PackConfig packConfig, WorldLoader.WorldDataSupplier<D> worldDataSupplier, WorldLoader.ResultFactory<D, R> resultFactory) throws Exception {
        WorldLoader.InitConfig initConfig = new WorldLoader.InitConfig(packConfig, Commands.CommandSelection.INTEGRATED, 2);
        CompletableFuture<R> completableFuture = WorldLoader.load(initConfig, worldDataSupplier, resultFactory, Util.backgroundExecutor(), this.minecraft);
        Minecraft var10000 = this.minecraft;
        Objects.requireNonNull(completableFuture);
        var10000.managedBlock(completableFuture::isDone);
        return completableFuture.get();
    }

    private void askForBackup(LevelStorageSource.LevelStorageAccess levelStorageAccess, boolean bl, Runnable runnable, Runnable runnable2) {
        MutableComponent component3;
        MutableComponent component4;
        if (bl) {
            component3 = Component.translatable("selectWorld.backupQuestion.customized");
            component4 = Component.translatable("selectWorld.backupWarning.customized");
        } else {
            component3 = Component.translatable("selectWorld.backupQuestion.experimental");
            component4 = Component.translatable("selectWorld.backupWarning.experimental");
        }

        this.minecraft.setScreen(new BackupConfirmScreen(runnable2, (blx, bl2) -> {
            if (blx) {
                EditWorldScreen.makeBackupAndShowToast(levelStorageAccess);
            }

            runnable.run();
        }, component3, component4, false));
    }

    public static void confirmWorldCreation(Minecraft minecraft, CreateWorldScreen createWorldScreen, Lifecycle lifecycle, Runnable runnable, boolean bl) {
        BooleanConsumer booleanConsumer = (blx) -> {
            if (blx) {
                runnable.run();
            } else {
                minecraft.setScreen(createWorldScreen);
            }

        };
        if (!bl && lifecycle != Lifecycle.stable()) {
            if (lifecycle == Lifecycle.experimental()) {
                minecraft.setScreen(new ConfirmScreen(booleanConsumer, Component.translatable("selectWorld.warning.experimental.title"), Component.translatable("selectWorld.warning.experimental.question")));
            } else {
                minecraft.setScreen(new ConfirmScreen(booleanConsumer, Component.translatable("selectWorld.warning.deprecated.title"), Component.translatable("selectWorld.warning.deprecated.question")));
            }
        } else {
            runnable.run();
        }

    }

    public void checkForBackupAndLoad(String string, Runnable runnable) {
        this.minecraft.forceSetScreen(new GenericDirtMessageScreen(Component.translatable("selectWorld.data_read")));
        LevelStorageSource.LevelStorageAccess levelStorageAccess = this.createWorldAccess(string);
        if (levelStorageAccess != null) {
            this.checkForBackupAndLoad(levelStorageAccess, runnable);
        }
    }

    private void checkForBackupAndLoad(LevelStorageSource.LevelStorageAccess levelStorageAccess, Runnable runnable) {
        this.minecraft.forceSetScreen(new GenericDirtMessageScreen(Component.translatable("selectWorld.data_read")));

        Dynamic dynamic2;
        LevelSummary levelSummary2;
        String string2;
        try {
            dynamic2 = levelStorageAccess.getDataTag();
            levelSummary2 = levelStorageAccess.getSummary(dynamic2);
        } catch (NbtException | ReportedNbtException | IOException var10) {
            this.minecraft.setScreen(new RecoverWorldDataScreen(this.minecraft, (bl) -> {
                if (bl) {
                    this.checkForBackupAndLoad(levelStorageAccess, runnable);
                } else {
                    levelStorageAccess.safeClose();
                    runnable.run();
                }

            }, levelStorageAccess));
            return;
        } catch (OutOfMemoryError var11) {
            MemoryReserve.release();
            System.gc();
            string2 = "Ran out of memory trying to read level data of world folder \"" + levelStorageAccess.getLevelId() + "\"";
            LOGGER.error(LogUtils.FATAL_MARKER, string2);
            OutOfMemoryError outOfMemoryError2 = new OutOfMemoryError("Ran out of memory reading level data");
            outOfMemoryError2.initCause(var11);
            CrashReport crashReport = CrashReport.forThrowable(outOfMemoryError2, string2);
            CrashReportCategory crashReportCategory = crashReport.addCategory("World details");
            crashReportCategory.setDetail("World folder", (Object)levelStorageAccess.getLevelId());
            throw new ReportedException(crashReport);
        }

        if (!levelSummary2.isCompatible()) {
            levelStorageAccess.safeClose();
            this.minecraft.setScreen(new AlertScreen(runnable, Component.translatable("selectWorld.incompatible.title").withColor(-65536), Component.translatable("selectWorld.incompatible.description", levelSummary2.getWorldVersionName())));
        } else {
            LevelSummary.BackupStatus backupStatus = levelSummary2.backupStatus();
            if (backupStatus.shouldBackup()) {
                string2 = "selectWorld.backupQuestion." + backupStatus.getTranslationKey();
                String string3 = "selectWorld.backupWarning." + backupStatus.getTranslationKey();
                MutableComponent mutableComponent = Component.translatable(string2);
                if (backupStatus.isSevere()) {
                    mutableComponent.withColor(-2142128);
                }

                Component component = Component.translatable(string3, levelSummary2.getWorldVersionName(), SharedConstants.getCurrentVersion().getName());
                this.minecraft.setScreen(new BackupConfirmScreen(() -> {
                    levelStorageAccess.safeClose();
                    runnable.run();
                }, (bl, bl2) -> {
                    if (bl) {
                        EditWorldScreen.makeBackupAndShowToast(levelStorageAccess);
                    }

                    this.loadLevel(levelStorageAccess, dynamic2, false, true, runnable);
                }, mutableComponent, component, false));
            } else {
                this.loadLevel(levelStorageAccess, dynamic2, false, true, runnable);
            }

        }
    }

    private void loadLevel(LevelStorageSource.LevelStorageAccess levelStorageAccess, Dynamic<?> dynamic, boolean bl, boolean bl2, Runnable runnable) {
        this.minecraft.forceSetScreen(new GenericDirtMessageScreen(Component.translatable("selectWorld.resource_load")));
        PackRepository packRepository = ServerPacksSource.createPackRepository(levelStorageAccess);

        WorldStem worldStem2;
        try {
            worldStem2 = this.loadWorldStem(dynamic, bl, packRepository);
        } catch (Exception var11) {
            LOGGER.warn((String)"Failed to load level data or datapacks, can't proceed with server load", (Throwable)var11);
            if (!bl) {
                this.minecraft.setScreen(new DatapackLoadFailureScreen(() -> {
                    levelStorageAccess.safeClose();
                    runnable.run();
                }, () -> {
                    this.loadLevel(levelStorageAccess, dynamic, true, bl2, runnable);
                }));
            } else {
                levelStorageAccess.safeClose();
                this.minecraft.setScreen(new AlertScreen(runnable, Component.translatable("datapackFailure.safeMode.failed.title"), Component.translatable("datapackFailure.safeMode.failed.description"), CommonComponents.GUI_BACK, true));
            }

            return;
        }

        WorldData worldData = worldStem2.worldData();
        boolean bl3 = worldData.worldGenOptions().isOldCustomizedWorld();
        boolean bl4 = worldData.worldGenSettingsLifecycle() != Lifecycle.stable();
        if (!bl2 || !bl3 && !bl4) {
            this.minecraft.getDownloadedPackSource().loadBundledResourcePack(levelStorageAccess).thenApply((void_) -> {
                return true;
            }).exceptionallyComposeAsync((throwable) -> {
                LOGGER.warn("Failed to load pack: ", throwable);
                return this.promptBundledPackLoadFailure();
            }, this.minecraft).thenAcceptAsync((boolean_) -> {
                if (boolean_) {
                    this.minecraft.doWorldLoad(levelStorageAccess, packRepository, worldStem2, false);
                } else {
                    worldStem2.close();
                    levelStorageAccess.safeClose();
                    this.minecraft.getDownloadedPackSource().clearServerPack().thenRunAsync(runnable, this.minecraft);
                }

            }, this.minecraft).exceptionally((throwable) -> {
                this.minecraft.delayCrash(CrashReport.forThrowable(throwable, "Load world"));
                return null;
            });
        } else {
            this.askForBackup(levelStorageAccess, bl3, () -> {
                this.loadLevel(levelStorageAccess, dynamic, bl, false, runnable);
            }, () -> {
                levelStorageAccess.safeClose();
                runnable.run();
            });
            worldStem2.close();
        }
    }

    private CompletableFuture<Boolean> promptBundledPackLoadFailure() {
        CompletableFuture<Boolean> completableFuture = new CompletableFuture();
        Minecraft var10000 = this.minecraft;
        Objects.requireNonNull(completableFuture);
        var10000.setScreen(new ConfirmScreen(completableFuture::complete, Component.translatable("multiplayer.texturePrompt.failure.line1"), Component.translatable("multiplayer.texturePrompt.failure.line2"), CommonComponents.GUI_PROCEED, CommonComponents.GUI_CANCEL));
        return completableFuture;
    }
}

