package net.minecraft.server;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.commands.Commands;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.DataPackConfig;

public class WorldLoader {
    public static <D, R> CompletableFuture<R> load(InitConfig initConfig, WorldDataSupplier<D> worldDataSupplier, ResultFactory<D, R> resultFactory, Executor executor, Executor executor2) {
        try {
            Pair<DataPackConfig, CloseableResourceManager> pair = initConfig.packConfig.createResourceManager();
            CloseableResourceManager closeableResourceManager = (CloseableResourceManager)pair.getSecond();
            Pair<D, RegistryAccess.Frozen> pair2 = worldDataSupplier.get(closeableResourceManager, (DataPackConfig)pair.getFirst());
            D object = pair2.getFirst();
            RegistryAccess.Frozen frozen = (RegistryAccess.Frozen)pair2.getSecond();
            return ReloadableServerResources.loadResources(closeableResourceManager, frozen, initConfig.commandSelection(), initConfig.functionCompilationLevel(), executor, executor2).whenComplete((reloadableServerResources, throwable) -> {
                if (throwable != null) {
                    closeableResourceManager.close();
                }

            }).thenApplyAsync((reloadableServerResources) -> {
                reloadableServerResources.updateRegistryTags(frozen);
                return resultFactory.create(closeableResourceManager, reloadableServerResources, frozen, object);
            }, executor2);
        } catch (Exception var10) {
            return CompletableFuture.failedFuture(var10);
        }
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

    public static record PackConfig(PackRepository packRepository, DataPackConfig initialDataPacks, boolean safeMode) {
        public PackConfig(PackRepository packRepository, DataPackConfig dataPackConfig, boolean bl) {
            this.packRepository = packRepository;
            this.initialDataPacks = dataPackConfig;
            this.safeMode = bl;
        }

        public Pair<DataPackConfig, CloseableResourceManager> createResourceManager() {
            DataPackConfig dataPackConfig = MinecraftServer.configurePackRepository(this.packRepository, this.initialDataPacks, this.safeMode);
            List<PackResources> list = this.packRepository.openAllSelected();
            CloseableResourceManager closeableResourceManager = new MultiPackResourceManager(PackType.SERVER_DATA, list);
            return Pair.of(dataPackConfig, closeableResourceManager);
        }

        public PackRepository packRepository() {
            return this.packRepository;
        }

        public DataPackConfig initialDataPacks() {
            return this.initialDataPacks;
        }

        public boolean safeMode() {
            return this.safeMode;
        }
    }

    @FunctionalInterface
    public interface WorldDataSupplier<D> {
        Pair<D, RegistryAccess.Frozen> get(ResourceManager var1, DataPackConfig var2);
    }

    @FunctionalInterface
    public interface ResultFactory<D, R> {
        R create(CloseableResourceManager var1, ReloadableServerResources var2, RegistryAccess.Frozen var3, D var4);
    }
}

