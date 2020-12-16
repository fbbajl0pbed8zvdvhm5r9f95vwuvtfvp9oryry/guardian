package net.minecraft.tag;

import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.class_3505$class_5751;
import net.minecraft.class_5415$class_5749;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceReloadListener;
import net.minecraft.util.Identifier;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.util.registry.DynamicRegistryManager;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryKey;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TagManagerLoader implements ResourceReloadListener {
    private static final Logger field_28311 = LogManager.getLogger();
    private final DynamicRegistryManager field_28312;
    private TagManager tagManager = TagManager.EMPTY;

    public TagManagerLoader(DynamicRegistryManager dynamicRegistryManager) {
        this.field_28312 = dynamicRegistryManager;
    }

    public TagManager getTagManager() {
        return this.tagManager;
    }

    @Override
    public CompletableFuture<Void> reload(
        ResourceReloadListener.Synchronizer synchronizer,
        ResourceManager manager,
        Profiler prepareProfiler,
        Profiler applyProfiler,
        Executor prepareExecutor,
        Executor applyExecutor
    ) {
        List<class_3505$class_5751<?>> list = Lists.newArrayList();
        RequiredTagListRegistry.forEach(requiredTagList -> {
            class_3505$class_5751<?> lvt5 = this.method_33178(manager, prepareExecutor, requiredTagList);
            if (lvt5 != null) {
                list.add(lvt5);
            }
        });
        return CompletableFuture.allOf(list.stream().map(lvt0 -> class_3505$class_5751.method_33184(lvt0)).toArray(CompletableFuture[]::new))
            .thenCompose(synchronizer::whenPrepared)
            .thenAcceptAsync(
                void_ -> {
                    class_5415$class_5749 lvt3 = new class_5415$class_5749();
                    list.forEach(lvt1 -> lvt1.method_33183(lvt3));
                    TagManager tagManager = lvt3.method_33171();
                    Multimap<RegistryKey<? extends Registry<?>>, Identifier> multimap = RequiredTagListRegistry.getMissingTags(tagManager);
                    if (!multimap.isEmpty()) {
                        throw new IllegalStateException(
                            "Missing required tags: "
                                + multimap.entries().stream().map(entry -> entry.getKey() + ":" + entry.getValue()).sorted().collect(Collectors.joining(","))
                        );
                    }

                    ServerTagManagerHolder.setTagManager(tagManager);
                    this.tagManager = tagManager;
                },
                applyExecutor
            );
    }

    @Nullable
    private <T> class_3505$class_5751<T> method_33178(ResourceManager resourceManager, Executor executor, RequiredTagList<T> requiredTagList) {
        Optional<? extends Registry<T>> optional = this.field_28312.getOptional(requiredTagList.getRegistryKey());
        if (optional.isPresent()) {
            Registry<T> registry = (Registry<T>)optional.get();
            TagGroupLoader<T> tagGroupLoader = new TagGroupLoader<>(registry::getOrEmpty, requiredTagList.method_33149());
            CompletableFuture<? extends TagGroup<T>> completableFuture = CompletableFuture.supplyAsync(
                () -> tagGroupLoader.method_33176(resourceManager), executor
            );
            return new class_3505$class_5751<>(requiredTagList, completableFuture);
        } else {
            field_28311.warn("Can't find registry for {}", requiredTagList.getRegistryKey());
            return null;
        }
    }
}

