package net.minecraft.core;

import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Keyable;
import com.mojang.serialization.Lifecycle;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;

public interface Registry<T> extends Keyable, IdMap<T> {
    ResourceKey<? extends Registry<T>> key();

    default Codec<T> byNameCodec() {
        Codec<T> codec = ResourceLocation.CODEC.flatXmap((resourceLocation) -> {
            return (DataResult)Optional.ofNullable(this.get(resourceLocation)).map(DataResult::success).orElseGet(() -> {
                return DataResult.error(() -> {
                    ResourceKey var10000 = this.key();
                    return "Unknown registry key in " + var10000 + ": " + resourceLocation;
                });
            });
        }, (object) -> {
            return (DataResult)this.getResourceKey(object).map(ResourceKey::location).map(DataResult::success).orElseGet(() -> {
                return DataResult.error(() -> {
                    ResourceKey var10000 = this.key();
                    return "Unknown registry element in " + var10000 + ":" + object;
                });
            });
        });
        Codec<T> codec2 = ExtraCodecs.idResolverCodec((object) -> {
            return this.getResourceKey(object).isPresent() ? this.getId(object) : -1;
        }, this::byId, -1);
        return ExtraCodecs.overrideLifecycle(ExtraCodecs.orCompressed(codec, codec2), this::lifecycle, this::lifecycle);
    }

    default Codec<Holder<T>> holderByNameCodec() {
        Codec<Holder<T>> codec = ResourceLocation.CODEC.flatXmap((resourceLocation) -> {
            return (DataResult)this.getHolder(ResourceKey.create(this.key(), resourceLocation)).map(DataResult::success).orElseGet(() -> {
                return DataResult.error(() -> {
                    ResourceKey var10000 = this.key();
                    return "Unknown registry key in " + var10000 + ": " + resourceLocation;
                });
            });
        }, (holder) -> {
            return (DataResult)holder.unwrapKey().map(ResourceKey::location).map(DataResult::success).orElseGet(() -> {
                return DataResult.error(() -> {
                    ResourceKey var10000 = this.key();
                    return "Unknown registry element in " + var10000 + ":" + holder;
                });
            });
        });
        return ExtraCodecs.overrideLifecycle(codec, (holder) -> {
            return this.lifecycle(holder.value());
        }, (holder) -> {
            return this.lifecycle(holder.value());
        });
    }

    default <U> Stream<U> keys(DynamicOps<U> dynamicOps) {
        return this.keySet().stream().map((resourceLocation) -> {
            return dynamicOps.createString(resourceLocation.toString());
        });
    }

    @Nullable
    ResourceLocation getKey(T var1);

    Optional<ResourceKey<T>> getResourceKey(T var1);

    int getId(@Nullable T var1);

    @Nullable
    T get(@Nullable ResourceKey<T> var1);

    @Nullable
    T get(@Nullable ResourceLocation var1);

    Lifecycle lifecycle(T var1);

    Lifecycle registryLifecycle();

    default Optional<T> getOptional(@Nullable ResourceLocation resourceLocation) {
        return Optional.ofNullable(this.get(resourceLocation));
    }

    default Optional<T> getOptional(@Nullable ResourceKey<T> resourceKey) {
        return Optional.ofNullable(this.get(resourceKey));
    }

    default T getOrThrow(ResourceKey<T> resourceKey) {
        T object = this.get(resourceKey);
        if (object == null) {
            ResourceKey var10002 = this.key();
            throw new IllegalStateException("Missing key in " + var10002 + ": " + resourceKey);
        } else {
            return object;
        }
    }

    Set<ResourceLocation> keySet();

    Set<Map.Entry<ResourceKey<T>, T>> entrySet();

    Set<ResourceKey<T>> registryKeySet();

    Optional<Holder.Reference<T>> getRandom(RandomSource var1);

    default Stream<T> stream() {
        return StreamSupport.stream(this.spliterator(), false);
    }

    boolean containsKey(ResourceLocation var1);

    boolean containsKey(ResourceKey<T> var1);

    static <T> T register(Registry<? super T> registry, String string, T object) {
        return register(registry, new ResourceLocation(string), object);
    }

    static <V, T extends V> T register(Registry<V> registry, ResourceLocation resourceLocation, T object) {
        return register(registry, ResourceKey.create(registry.key(), resourceLocation), object);
    }

    static <V, T extends V> T register(Registry<V> registry, ResourceKey<V> resourceKey, T object) {
        ((WritableRegistry)registry).register(resourceKey, object, Lifecycle.stable());
        return object;
    }

    static <T> Holder.Reference<T> registerForHolder(Registry<T> registry, ResourceKey<T> resourceKey, T object) {
        return ((WritableRegistry)registry).register(resourceKey, object, Lifecycle.stable());
    }

    static <T> Holder.Reference<T> registerForHolder(Registry<T> registry, ResourceLocation resourceLocation, T object) {
        return registerForHolder(registry, ResourceKey.create(registry.key(), resourceLocation), object);
    }

    static <V, T extends V> T registerMapping(Registry<V> registry, int i, String string, T object) {
        ((WritableRegistry)registry).registerMapping(i, ResourceKey.create(registry.key(), new ResourceLocation(string)), object, Lifecycle.stable());
        return object;
    }

    Registry<T> freeze();

    Holder.Reference<T> createIntrusiveHolder(T var1);

    Optional<Holder.Reference<T>> getHolder(int var1);

    Optional<Holder.Reference<T>> getHolder(ResourceKey<T> var1);

    Holder<T> wrapAsHolder(T var1);

    default Holder.Reference<T> getHolderOrThrow(ResourceKey<T> resourceKey) {
        return (Holder.Reference)this.getHolder(resourceKey).orElseThrow(() -> {
            ResourceKey var10002 = this.key();
            return new IllegalStateException("Missing key in " + var10002 + ": " + resourceKey);
        });
    }

    Stream<Holder.Reference<T>> holders();

    Optional<HolderSet.Named<T>> getTag(TagKey<T> var1);

    default Iterable<Holder<T>> getTagOrEmpty(TagKey<T> tagKey) {
        return (Iterable)DataFixUtils.orElse(this.getTag(tagKey), List.of());
    }

    HolderSet.Named<T> getOrCreateTag(TagKey<T> var1);

    Stream<Pair<TagKey<T>, HolderSet.Named<T>>> getTags();

    Stream<TagKey<T>> getTagNames();

    void resetTags();

    void bindTags(Map<TagKey<T>, List<Holder<T>>> var1);

    default IdMap<Holder<T>> asHolderIdMap() {
        return new IdMap<Holder<T>>() {
            public int getId(Holder<T> holder) {
                return Registry.this.getId(holder.value());
            }

            @Nullable
            public Holder<T> byId(int i) {
                return (Holder)Registry.this.getHolder(i).orElse((Object)null);
            }

            public int size() {
                return Registry.this.size();
            }

            public Iterator<Holder<T>> iterator() {
                return Registry.this.holders().map((reference) -> {
                    return reference;
                }).iterator();
            }
        };
    }

    HolderOwner<T> holderOwner();

    HolderLookup.RegistryLookup<T> asLookup();

    default HolderLookup.RegistryLookup<T> asTagAddingLookup() {
        return new HolderLookup.RegistryLookup.Delegate<T>() {
            protected HolderLookup.RegistryLookup<T> parent() {
                return Registry.this.asLookup();
            }

            public Optional<HolderSet.Named<T>> get(TagKey<T> tagKey) {
                return Optional.of(this.getOrThrow(tagKey));
            }

            public HolderSet.Named<T> getOrThrow(TagKey<T> tagKey) {
                return Registry.this.getOrCreateTag(tagKey);
            }
        };
    }
}

