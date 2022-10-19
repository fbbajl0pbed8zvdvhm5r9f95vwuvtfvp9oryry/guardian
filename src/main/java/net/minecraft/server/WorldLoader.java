package net.minecraft.server;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.commands.Commands;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.WorldDataConfiguration;
import org.slf4j.Logger;

public class WorldLoader {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static <D, R> CompletableFuture<R> load(InitConfig initConfig, WorldDataSupplier<D> worldDataSupplier, ResultFactory<D, R> resultFactory, Executor executor, Executor executor2) {
        try {
            Pair<WorldDataConfiguration, CloseableResourceManager> pair = initConfig.packConfig.createResourceManager();
            CloseableResourceManager closeableResourceManager = (CloseableResourceManager)pair.getSecond();
            LayeredRegistryAccess<RegistryLayer> layeredRegistryAccess = RegistryLayer.createRegistryAccess();
            LayeredRegistryAccess<RegistryLayer> layeredRegistryAccess2 = loadAndReplaceLayer(closeableResourceManager, layeredRegistryAccess, RegistryLayer.WORLDGEN, RegistryDataLoader.WORLDGEN_REGISTRIES);
            RegistryAccess.Frozen frozen = layeredRegistryAccess2.getAccessForLoading(RegistryLayer.DIMENSIONS);
            RegistryAccess.Frozen frozen2 = RegistryDataLoader.load(closeableResourceManager, frozen, RegistryDataLoader.DIMENSION_REGISTRIES);
            WorldDataConfiguration worldDataConfiguration = (WorldDataConfiguration)pair.getFirst();
            DataLoadOutput<D> dataLoadOutput = worldDataSupplier.get(new DataLoadContext(closeableResourceManager, worldDataConfiguration, frozen, frozen2));
            LayeredRegistryAccess<RegistryLayer> layeredRegistryAccess3 = layeredRegistryAccess2.replaceFrom(RegistryLayer.DIMENSIONS, (RegistryAccess.Frozen[])(dataLoadOutput.finalDimensions));
            RegistryAccess.Frozen frozen3 = layeredRegistryAccess3.getAccessForLoading(RegistryLayer.RELOADABLE);
            return ReloadableServerResources.loadResources(closeableResourceManager, frozen3, worldDataConfiguration.enabledFeatures(), initConfig.commandSelection(), initConfig.functionCompilationLevel(), executor, executor2).whenComplete((reloadableServerResources, throwable) -> {
                if (throwable != null) {
                    closeableResourceManager.close();
                }

            }).thenApplyAsync((reloadableServerResources) -> {
                reloadableServerResources.updateRegistryTags(frozen3);
                return resultFactory.create(closeableResourceManager, reloadableServerResources, layeredRegistryAccess3, dataLoadOutput.cookie);
            }, executor2);
        } catch (Exception var15) {
            return CompletableFuture.failedFuture(var15);
        }
    }

    private static RegistryAccess.Frozen loadLayer(ResourceManager resourceManager, LayeredRegistryAccess<RegistryLayer> layeredRegistryAccess, RegistryLayer registryLayer, List<RegistryDataLoader.RegistryData<?>> list) {
        RegistryAccess.Frozen frozen = layeredRegistryAccess.getAccessForLoading(registryLayer);
        return RegistryDataLoader.load(resourceManager, frozen, list);
    }

    private static LayeredRegistryAccess<RegistryLayer> loadAndReplaceLayer(ResourceManager resourceManager, LayeredRegistryAccess<RegistryLayer> layeredRegistryAccess, RegistryLayer registryLayer, List<RegistryDataLoader.RegistryData<?>> list) {
        RegistryAccess.Frozen frozen = loadLayer(resourceManager, layeredRegistryAccess, registryLayer, list);
        return layeredRegistryAccess.replaceFrom(registryLayer, (RegistryAccess.Frozen[])(frozen));
    }

    public static record InitConfig(PackConfig packConfig, Commands.CommandSelection commandSelection, int functionCompilationLevel) {
        public InitConfig(PackConfig packConfig, Commands.CommandSelection commandSelection, int i) {
            this.packConfig = packConfig;
            this.commandSelection = commandSelection;
            this.functionCompilationLevel = i;
        }

        public PackConfig packConfig() {
            return this.packConfig;
        }

        public Commands.CommandSelection commandSelection() {
            return this.commandSelection;
        }

        public int functionCompilationLevel() {
            return this.functionCompilationLevel;
        }
    }

    public static record PackConfig(PackRepository packRepository, WorldDataConfiguration initialDataConfig, boolean safeMode, boolean initMode) {
        public PackConfig(PackRepository packRepository, WorldDataConfiguration worldDataConfiguration, boolean bl, boolean bl2) {
            this.packRepository = packRepository;
            this.initialDataConfig = worldDataConfiguration;
            this.safeMode = bl;
            this.initMode = bl2;
        }

        public Pair<WorldDataConfiguration, CloseableResourceManager> createResourceManager() {
            FeatureFlagSet featureFlagSet = this.initMode ? FeatureFlags.REGISTRY.allFlags() : this.initialDataConfig.enabledFeatures();
            WorldDataConfiguration worldDataConfiguration = MinecraftServer.configurePackRepository(this.packRepository, this.initialDataConfig.dataPacks(), this.safeMode, featureFlagSet);
            if (!this.initMode) {
                worldDataConfiguration = worldDataConfiguration.expandFeatures(this.initialDataConfig.enabledFeatures());
            }

            List<PackResources> list = this.packRepository.openAllSelected();
            CloseableResourceManager closeableResourceManager = new MultiPackResourceManager(PackType.SERVER_DATA, list);
            return Pair.of(worldDataConfiguration, closeableResourceManager);
        }

        public PackRepository packRepository() {
            return this.packRepository;
        }

        public WorldDataConfiguration initialDataConfig() {
            return this.initialDataConfig;
        }

        public boolean safeMode() {
            return this.safeMode;
        }

        public boolean initMode() {
            return this.initMode;
        }
    }

    public static record DataLoadContext(ResourceManager resources, WorldDataConfiguration dataConfiguration, RegistryAccess.Frozen datapackWorldgen, RegistryAccess.Frozen datapackDimensions) {
        public DataLoadContext(ResourceManager resourceManager, WorldDataConfiguration worldDataConfiguration, RegistryAccess.Frozen frozen, RegistryAccess.Frozen frozen2) {
            this.resources = resourceManager;
            this.dataConfiguration = worldDataConfiguration;
            this.datapackWorldgen = frozen;
            this.datapackDimensions = frozen2;
        }

        public ResourceManager resources() {
            return this.resources;
        }

        public WorldDataConfiguration dataConfiguration() {
            return this.dataConfiguration;
        }

        public RegistryAccess.Frozen datapackWorldgen() {
            return this.datapackWorldgen;
        }

        public RegistryAccess.Frozen datapackDimensions() {
            return this.datapackDimensions;
        }
    }

    @FunctionalInterface
    public interface WorldDataSupplier<D> {
        DataLoadOutput<D> get(DataLoadContext var1);
    }

    public static record DataLoadOutput<D>(D cookie, RegistryAccess.Frozen finalDimensions) {
        public DataLoadOutput(D object, RegistryAccess.Frozen frozen) {
            this.cookie = object;
            this.finalDimensions = frozen;
        }

        public D cookie() {
            return this.cookie;
        }

        public RegistryAccess.Frozen finalDimensions() {
            return this.finalDimensions;
        }
    }

    @FunctionalInterface
    public interface ResultFactory<D, R> {
        R create(CloseableResourceManager var1, ReloadableServerResources var2, LayeredRegistryAccess<RegistryLayer> var3, D var4);
    }
}

