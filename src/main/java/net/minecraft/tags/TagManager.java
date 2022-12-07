package net.minecraft.tags;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

public class TagManager implements PreparableReloadListener {
    private static final Map<ResourceKey<? extends Registry<?>>, String> CUSTOM_REGISTRY_DIRECTORIES = Map.of(
        Registries.BLOCK,
        "tags/blocks",
        Registries.ENTITY_TYPE,
        "tags/entity_types",
        Registries.FLUID,
        "tags/fluids",
        Registries.GAME_EVENT,
        "tags/game_events",
        Registries.ITEM,
        "tags/items"
    );
    private final RegistryAccess registryAccess;
    private List<TagManager.LoadResult<?>> results = List.of();

    public TagManager(RegistryAccess registryAccess) {
        this.registryAccess = registryAccess;
    }

    public List<TagManager.LoadResult<?>> getResult() {
        return this.results;
    }

    public static String getTagDir(ResourceKey<? extends Registry<?>> resourceKey) {
        String string = CUSTOM_REGISTRY_DIRECTORIES.get(resourceKey);
        return string != null ? string : "tags/" + resourceKey.location().getPath();
    }

    @Override
    public CompletableFuture<Void> reload(
        PreparableReloadListener.PreparationBarrier stage,
        ResourceManager resourceManager,
        ProfilerFiller preparationsProfiler,
        ProfilerFiller reloadProfiler,
        Executor backgroundExecutor,
        Executor gameExecutor
    ) {
        List<? extends CompletableFuture<? extends TagManager.LoadResult<?>>> list = this.registryAccess
            .registries()
            .map(registryEntry -> this.createLoader(resourceManager, backgroundExecutor, (RegistryAccess.RegistryEntry<?>)registryEntry))
            .toList();
        return CompletableFuture.allOf(list.toArray(CompletableFuture[]::new))
            .thenCompose(stage::wait)
            .thenAcceptAsync(void_ -> this.results = list.stream().map(CompletableFuture::join).collect(Collectors.toUnmodifiableList()), gameExecutor);
    }

    private <T> CompletableFuture<TagManager.LoadResult<T>> createLoader(
        ResourceManager resourceManager, Executor backgroundExecutor, RegistryAccess.RegistryEntry<T> registryEntry
    ) {
        ResourceKey<? extends Registry<T>> resourceKey = registryEntry.key();
        Registry<T> registry = registryEntry.value();
        TagLoader<Holder<T>> tagLoader = new TagLoader<>(
            resourceLocation -> registry.getHolder(ResourceKey.create(resourceKey, resourceLocation)), getTagDir(resourceKey)
        );
        return CompletableFuture.supplyAsync(() -> new TagManager.LoadResult<>(resourceKey, tagLoader.loadAndBuild(resourceManager)), backgroundExecutor);
    }

    public record LoadResult<T>(ResourceKey<? extends Registry<T>> key, Map<ResourceLocation, Collection<Holder<T>>> tags) {
    }
}

