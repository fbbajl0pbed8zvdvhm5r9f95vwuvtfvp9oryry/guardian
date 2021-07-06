package net.minecraft.tags;

import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TagManager implements PreparableReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private final RegistryAccess registryAccess;
    private TagContainer tags = TagContainer.EMPTY;

    public TagManager(RegistryAccess registryAccess) {
        this.registryAccess = registryAccess;
    }

    public TagContainer getTags() {
        return this.tags;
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
        List<TagManager.LoaderInfo<?>> list = Lists.newArrayList();
        StaticTags.visitHelpers(helper -> {
            TagManager.LoaderInfo<?> loaderInfo = this.createLoader(resourceManager, backgroundExecutor, helper);
            if (loaderInfo != null) {
                list.add(loaderInfo);
            }
        });
        return CompletableFuture.allOf(list.stream().map(loaderInfo -> loaderInfo.pendingLoad).toArray(CompletableFuture[]::new))
            .thenCompose(stage::wait)
            .thenAcceptAsync(
                v -> {
                    TagContainer.Builder builder = new TagContainer.Builder();
                    list.forEach(loaderInfo -> loaderInfo.addToBuilder(builder));
                    TagContainer tagContainer = builder.build();
                    Multimap<ResourceKey<? extends Registry<?>>, ResourceLocation> multimap = StaticTags.getAllMissingTags(tagContainer);
                    if (!multimap.isEmpty()) {
                        throw new IllegalStateException(
                            "Missing required tags: "
                                + multimap.entries()
                                    .stream()
                                    .map(missingTag -> missingTag.getKey() + ":" + missingTag.getValue())
                                    .sorted()
                                    .collect(Collectors.joining(","))
                        );
                    }

                    SerializationTags.bind(tagContainer);
                    this.tags = tagContainer;
                },
                gameExecutor
            );
    }

    @Nullable
    private <T> TagManager.LoaderInfo<T> createLoader(ResourceManager resourceManager, Executor backgroundExecutor, StaticTagHelper<T> helper) {
        Optional<? extends Registry<T>> optional = this.registryAccess.registry(helper.getKey());
        if (optional.isPresent()) {
            Registry<T> registry = (Registry<T>)optional.get();
            TagLoader<T> tagLoader = new TagLoader<>(registry::getOptional, helper.getDirectory());
            CompletableFuture<? extends TagCollection<T>> completableFuture = CompletableFuture.supplyAsync(
                () -> tagLoader.loadAndBuild(resourceManager), backgroundExecutor
            );
            return new TagManager.LoaderInfo<>(helper, completableFuture);
        } else {
            LOGGER.warn("Can't find registry for {}", helper.getKey());
            return null;
        }
    }

    static class LoaderInfo<T> {
        private final StaticTagHelper<T> helper;
        final CompletableFuture<? extends TagCollection<T>> pendingLoad;

        LoaderInfo(StaticTagHelper<T> helper, CompletableFuture<? extends TagCollection<T>> pendingLoad) {
            this.helper = helper;
            this.pendingLoad = pendingLoad;
        }

        public void addToBuilder(TagContainer.Builder builder) {
            builder.add(this.helper.getKey(), (TagCollection<T>)this.pendingLoad.join());
        }
    }
}

