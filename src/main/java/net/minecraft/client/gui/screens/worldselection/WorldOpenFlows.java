package net.minecraft.client.gui.screens.worldselection;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.DatapackLoadFailureScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.commands.Commands;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.WorldStem;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.storage.WorldData;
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
        this.doLoadLevel(lastScreen, levelName, false, true);
    }

    public void createFreshLevel(String levelName, LevelSettings levelSettings, RegistryAccess registryAccess, WorldGenSettings worldGenSettings) {
        LevelStorageSource.LevelStorageAccess levelStorageAccess = this.createWorldAccess(levelName);
        if (levelStorageAccess != null) {
            PackRepository packRepository = createPackRepository(levelStorageAccess);
            DataPackConfig dataPackConfig = levelSettings.getDataPackConfig();

            try {
                WorldLoader.PackConfig packConfig = new WorldLoader.PackConfig(packRepository, dataPackConfig, false);
                WorldStem worldStem = this.loadWorldStem(
                    packConfig,
                    (resourceManager, dataPackConfigx) -> Pair.of(
                        new PrimaryLevelData(levelSettings, worldGenSettings, Lifecycle.stable()), registryAccess.freeze()
                    )
                );
                this.minecraft.doWorldLoad(levelName, levelStorageAccess, packRepository, worldStem);
            } catch (Exception exception) {
                LOGGER.warn("Failed to load datapacks, can't proceed with server load", exception);
                safeCloseAccess(levelStorageAccess, levelName);
            }
        }
    }

    @Nullable
    private LevelStorageSource.LevelStorageAccess createWorldAccess(String levelName) {
        try {
            return this.levelSource.createAccess(levelName);
        } catch (IOException iOException) {
            LOGGER.warn("Failed to read level {} data", levelName, iOException);
            SystemToast.onWorldAccessFailure(this.minecraft, levelName);
            this.minecraft.setScreen(null);
            return null;
        }
    }

    public void createLevelFromExistingSettings(
        LevelStorageSource.LevelStorageAccess levelStorage, ReloadableServerResources resources, RegistryAccess.Frozen frozen, WorldData worldData
    ) {
        PackRepository packRepository = createPackRepository(levelStorage);
        CloseableResourceManager closeableResourceManager = new WorldLoader.PackConfig(packRepository, worldData.getDataPackConfig(), false)
            .createResourceManager()
            .getSecond();
        this.minecraft
            .doWorldLoad(levelStorage.getLevelId(), levelStorage, packRepository, new WorldStem(closeableResourceManager, resources, frozen, worldData));
    }

    private static PackRepository createPackRepository(LevelStorageSource.LevelStorageAccess levelStorageAccess) {
        return new PackRepository(
            PackType.SERVER_DATA,
            new ServerPacksSource(),
            new FolderRepositorySource(levelStorageAccess.getLevelPath(LevelResource.DATAPACK_DIR).toFile(), PackSource.WORLD)
        );
    }

    private WorldStem loadWorldStem(LevelStorageSource.LevelStorageAccess levelStorage, boolean safeMode, PackRepository packRepository) throws Exception {
        DataPackConfig dataPackConfig = levelStorage.getDataPacks();
        if (dataPackConfig == null) {
            throw new IllegalStateException("Failed to load data pack config");
        }

        WorldLoader.PackConfig packConfig = new WorldLoader.PackConfig(packRepository, dataPackConfig, safeMode);
        return this.loadWorldStem(packConfig, (resourceManager, dataPackConfigx) -> {
            RegistryAccess.Writable writable = RegistryAccess.builtinCopy();
            DynamicOps<Tag> dynamicOps = RegistryOps.createAndLoad(NbtOps.INSTANCE, writable, resourceManager);
            WorldData worldData = levelStorage.getDataTag(dynamicOps, dataPackConfigx, writable.allElementsLifecycle());
            if (worldData == null) {
                throw new IllegalStateException("Failed to load world");
            } else {
                return Pair.of(worldData, writable.freeze());
            }
        });
    }

    public WorldStem loadWorldStem(LevelStorageSource.LevelStorageAccess levelStorage, boolean safeMode) throws Exception {
        PackRepository packRepository = createPackRepository(levelStorage);
        return this.loadWorldStem(levelStorage, safeMode, packRepository);
    }

    private WorldStem loadWorldStem(WorldLoader.PackConfig packConfig, WorldLoader.WorldDataSupplier<WorldData> worldDataSupplier) throws Exception {
        WorldLoader.InitConfig initConfig = new WorldLoader.InitConfig(packConfig, Commands.CommandSelection.INTEGRATED, 2);
        CompletableFuture<WorldStem> completableFuture = WorldStem.load(initConfig, worldDataSupplier, Util.backgroundExecutor(), this.minecraft);
        this.minecraft.managedBlock(completableFuture::isDone);
        return completableFuture.get();
    }

    private void doLoadLevel(Screen lastScreen, String levelName, boolean safeMode, boolean checkAskForBackup) {
        LevelStorageSource.LevelStorageAccess levelStorageAccess = this.createWorldAccess(levelName);
        if (levelStorageAccess != null) {
            PackRepository packRepository = createPackRepository(levelStorageAccess);

            WorldStem worldStem;
            try {
                worldStem = this.loadWorldStem(levelStorageAccess, safeMode, packRepository);
            } catch (Exception exception) {
                LOGGER.warn("Failed to load datapacks, can't proceed with server load", exception);
                this.minecraft.setScreen(new DatapackLoadFailureScreen(() -> this.doLoadLevel(lastScreen, levelName, true, checkAskForBackup)));
                safeCloseAccess(levelStorageAccess, levelName);
                return;
            }

            WorldData worldData = worldStem.worldData();
            boolean bl = worldData.worldGenSettings().isOldCustomizedWorld();
            boolean bl2 = worldData.worldGenSettingsLifecycle() != Lifecycle.stable();
            if (!checkAskForBackup || !bl && !bl2) {
                this.minecraft
                    .getClientPackSource()
                    .loadBundledResourcePack(levelStorageAccess)
                    .thenApply(void_ -> true)
                    .exceptionallyComposeAsync(throwable -> {
                        LOGGER.warn("Failed to load pack: ", throwable);
                        return this.promptBundledPackLoadFailure();
                    }, this.minecraft)
                    .thenAcceptAsync(boolean_ -> {
                        if (boolean_) {
                            this.minecraft.doWorldLoad(levelName, levelStorageAccess, packRepository, worldStem);
                        } else {
                            worldStem.close();
                            safeCloseAccess(levelStorageAccess, levelName);
                            this.minecraft.getClientPackSource().clearServerPack().thenRunAsync(() -> this.minecraft.setScreen(lastScreen), this.minecraft);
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

    private void askForBackup(Screen lastScreen, String levelName, boolean customized, Runnable runnable) {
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

            runnable.run();
        }, component, component2, false));
    }

    public static void confirmWorldCreation(Minecraft minecraft, CreateWorldScreen createWorldScreen, Lifecycle lifecycle, Runnable runnable) {
        BooleanConsumer booleanConsumer = bl -> {
            if (bl) {
                runnable.run();
            } else {
                minecraft.setScreen(createWorldScreen);
            }
        };
        if (lifecycle == Lifecycle.stable()) {
            runnable.run();
        } else if (lifecycle == Lifecycle.experimental()) {
            minecraft.setScreen(
                new ConfirmScreen(
                    booleanConsumer,
                    Component.translatable("selectWorld.import_worldgen_settings.experimental.title"),
                    Component.translatable("selectWorld.import_worldgen_settings.experimental.question")
                )
            );
        } else {
            minecraft.setScreen(
                new ConfirmScreen(
                    booleanConsumer,
                    Component.translatable("selectWorld.import_worldgen_settings.deprecated.title"),
                    Component.translatable("selectWorld.import_worldgen_settings.deprecated.question")
                )
            );
        }
    }
}

