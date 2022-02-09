package net.minecraft.core;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.resources.HolderSetCodec;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.RegistryLoader;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public class RegistryCodecs {
    private static <T> MapCodec<RegistryEntry<T>> withNameAndId(ResourceKey<? extends Registry<T>> resourceKey, MapCodec<T> mapCodec) {
        return RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(ResourceLocation.CODEC.xmap(ResourceKey.elementKey(resourceKey), ResourceKey::location).fieldOf("name").forGetter(RegistryEntry::key), Codec.INT.fieldOf("id").forGetter(RegistryEntry::id), mapCodec.forGetter(RegistryEntry::value)).apply(instance, (Function3)(RegistryEntry::new));
        });
    }

    public static <T> Codec<Registry<T>> networkCodec(ResourceKey<? extends Registry<T>> resourceKey, Lifecycle lifecycle, Codec<T> codec) {
        return withNameAndId(resourceKey, codec.fieldOf("element")).codec().listOf().xmap((list) -> {
            WritableRegistry<T> writableRegistry = new MappedRegistry(resourceKey, lifecycle, (Function)null);
            Iterator var4 = list.iterator();

            while(var4.hasNext()) {
                RegistryEntry<T> registryEntry = (RegistryEntry)var4.next();
                writableRegistry.registerMapping(registryEntry.id(), registryEntry.key(), registryEntry.value(), lifecycle);
            }

            return writableRegistry;
        }, (registry) -> {
            ImmutableList.Builder<RegistryEntry<T>> builder = ImmutableList.builder();
            Iterator var2 = registry.iterator();

            while(var2.hasNext()) {
                T object = var2.next();
                builder.add((Object)(new RegistryEntry((ResourceKey)registry.getResourceKey(object).get(), registry.getId(object), object)));
            }

            return builder.build();
        });
    }

    public static <E> Codec<Registry<E>> dataPackAwareCodec(ResourceKey<? extends Registry<E>> resourceKey, Lifecycle lifecycle, Codec<E> codec) {
        Codec<Map<ResourceKey<E>, E>> codec2 = directCodec(resourceKey, codec);
        Encoder<Registry<E>> encoder = codec2.comap((registry) -> {
            return ImmutableMap.copyOf((Iterable)registry.entrySet());
        });
        return Codec.of(encoder, dataPackAwareDecoder(resourceKey, codec, codec2, lifecycle), "DataPackRegistryCodec for " + resourceKey);
    }

    private static <E> Decoder<Registry<E>> dataPackAwareDecoder(final ResourceKey<? extends Registry<E>> resourceKey, final Codec<E> codec, Decoder<Map<ResourceKey<E>, E>> decoder, Lifecycle lifecycle) {
        final Decoder<WritableRegistry<E>> decoder2 = decoder.map((map) -> {
            WritableRegistry<E> writableRegistry = new MappedRegistry(resourceKey, lifecycle, (Function)null);
            map.forEach((resourceKeyx, object) -> {
                writableRegistry.register(resourceKeyx, object, lifecycle);
            });
            return writableRegistry;
        });
        return new Decoder<Registry<E>>() {
            public <T> DataResult<Pair<Registry<E>, T>> decode(DynamicOps<T> dynamicOps, T object) {
                DataResult<Pair<WritableRegistry<E>, T>> dataResult = decoder2.decode(dynamicOps, object);
                if (dynamicOps instanceof RegistryOps<?> registryOps) {
                    return (DataResult)registryOps.registryLoader().map((bound) -> {
                        return this.overrideFromResources(dataResult, registryOps, bound.loader());
                    }).orElseGet(() -> {
                        return DataResult.error("Can't load registry with this ops");
                    });
                } else {
                    return dataResult.map((pair) -> {
                        return pair.mapFirst((writableRegistry) -> {
                            return writableRegistry;
                        });
                    });
                }
            }

            private <T> DataResult<Pair<Registry<E>, T>> overrideFromResources(DataResult<Pair<WritableRegistry<E>, T>> dataResult, RegistryOps<?> registryOps, RegistryLoader registryLoader) {
                return dataResult.flatMap((pair) -> {
                    return registryLoader.overrideRegistryFromResources((WritableRegistry)pair.getFirst(), resourceKey, codec, registryOps.getAsJson()).map((registry) -> {
                        return Pair.of(registry, pair.getSecond());
                    });
                });
            }
        };
    }

    private static <T> Codec<Map<ResourceKey<T>, T>> directCodec(ResourceKey<? extends Registry<T>> resourceKey, Codec<T> codec) {
        return Codec.unboundedMap(ResourceLocation.CODEC.xmap(ResourceKey.elementKey(resourceKey), ResourceKey::location), codec);
    }

    public static <E> Codec<HolderSet<E>> homogeneousList(ResourceKey<? extends Registry<E>> resourceKey, Codec<E> codec) {
        return homogeneousList(resourceKey, codec, false);
    }

    public static <E> Codec<HolderSet<E>> homogeneousList(ResourceKey<? extends Registry<E>> resourceKey, Codec<E> codec, boolean bl) {
        return HolderSetCodec.create(resourceKey, RegistryFileCodec.create(resourceKey, codec), bl);
    }

    public static <E> Codec<HolderSet<E>> homogeneousList(ResourceKey<? extends Registry<E>> resourceKey) {
        return homogeneousList(resourceKey, false);
    }

    public static <E> Codec<HolderSet<E>> homogeneousList(ResourceKey<? extends Registry<E>> resourceKey, boolean bl) {
        return HolderSetCodec.create(resourceKey, RegistryFixedCodec.create(resourceKey), bl);
    }

    static record RegistryEntry<T>(ResourceKey<T> key, int id, T value) {
        RegistryEntry(ResourceKey<T> resourceKey, int i, T object) {
            this.key = resourceKey;
            this.id = i;
            this.value = object;
        }

        public ResourceKey<T> key() {
            return this.key;
        }

        public int id() {
            return this.id;
        }

        public T value() {
            return this.value;
        }
    }
}

