package net.minecraft.data.tags;

import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagFile;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagManager;
import org.slf4j.Logger;

public abstract class TagsProvider<T> implements DataProvider {
    private static final Logger LOGGER = LogUtils.getLogger();
    protected final PackOutput.PathProvider pathProvider;
    protected final CompletableFuture<HolderLookup.Provider> lookupProvider;
    protected final ResourceKey<? extends Registry<T>> registryKey;
    private final Map<ResourceLocation, TagBuilder> builders = Maps.newLinkedHashMap();

    protected TagsProvider(PackOutput packOutput, ResourceKey<? extends Registry<T>> resourceKey, CompletableFuture<HolderLookup.Provider> completableFuture) {
        this.pathProvider = packOutput.createPathProvider(PackOutput.Target.DATA_PACK, TagManager.getTagDir(resourceKey));
        this.lookupProvider = completableFuture;
        this.registryKey = resourceKey;
    }

    public final String getName() {
        return "Tags for " + this.registryKey.location();
    }

    protected abstract void addTags(HolderLookup.Provider var1);

    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return this.lookupProvider.thenCompose((provider) -> {
            this.builders.clear();
            this.addTags(provider);
            HolderLookup.RegistryLookup<T> registryLookup = provider.lookupOrThrow(this.registryKey);
            Predicate<ResourceLocation> predicate = (resourceLocation) -> {
                return registryLookup.get(ResourceKey.create(this.registryKey, resourceLocation)).isPresent();
            };
            return CompletableFuture.allOf((CompletableFuture[])this.builders.entrySet().stream().map((entry) -> {
                ResourceLocation resourceLocation = (ResourceLocation)entry.getKey();
                TagBuilder tagBuilder = (TagBuilder)entry.getValue();
                List<TagEntry> list = tagBuilder.build();
                List<TagEntry> list2 = list.stream().filter((tagEntry) -> {
                    Map var10002 = this.builders;
                    Objects.requireNonNull(var10002);
                    return !tagEntry.verifyIfPresent(predicate, var10002::containsKey);
                }).toList();
                if (!list2.isEmpty()) {
                    throw new IllegalArgumentException(String.format(Locale.ROOT, "Couldn't define tag %s as it is missing following references: %s", resourceLocation, list2.stream().map(Objects::toString).collect(Collectors.joining(","))));
                } else {
                    DataResult var10000 = TagFile.CODEC.encodeStart(JsonOps.INSTANCE, new TagFile(list, false));
                    Logger var10002 = LOGGER;
                    Objects.requireNonNull(var10002);
                    JsonElement jsonElement = (JsonElement)var10000.getOrThrow(false, var10002::error);
                    Path path = this.pathProvider.json(resourceLocation);
                    return DataProvider.saveStable(cachedOutput, jsonElement, path);
                }
            }).toArray((i) -> {
                return new CompletableFuture[i];
            }));
        });
    }

    protected TagAppender<T> tag(TagKey<T> tagKey) {
        TagBuilder tagBuilder = this.getOrCreateRawBuilder(tagKey);
        return new TagAppender(tagBuilder);
    }

    protected TagBuilder getOrCreateRawBuilder(TagKey<T> tagKey) {
        return (TagBuilder)this.builders.computeIfAbsent(tagKey.location(), (resourceLocation) -> {
            return TagBuilder.create();
        });
    }

    protected static class TagAppender<T> {
        private final TagBuilder builder;

        protected TagAppender(TagBuilder tagBuilder) {
            this.builder = tagBuilder;
        }

        public final TagAppender<T> add(ResourceKey<T> resourceKey) {
            this.builder.addElement(resourceKey.location());
            return this;
        }

        @SafeVarargs
        public final TagAppender<T> add(ResourceKey<T>... resourceKeys) {
            ResourceKey[] var2 = resourceKeys;
            int var3 = resourceKeys.length;

            for(int var4 = 0; var4 < var3; ++var4) {
                ResourceKey<T> resourceKey = var2[var4];
                this.builder.addElement(resourceKey.location());
            }

            return this;
        }

        public TagAppender<T> addOptional(ResourceLocation resourceLocation) {
            this.builder.addOptionalElement(resourceLocation);
            return this;
        }

        public TagAppender<T> addTag(TagKey<T> tagKey) {
            this.builder.addTag(tagKey.location());
            return this;
        }

        public TagAppender<T> addOptionalTag(ResourceLocation resourceLocation) {
            this.builder.addOptionalTag(resourceLocation);
            return this;
        }
    }
}

