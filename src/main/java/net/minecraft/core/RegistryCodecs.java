package net.minecraft.core;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.resources.HolderSetCodec;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.ResourceKey;

public class RegistryCodecs {
    private static <T> MapCodec<RegistryEntry<T>> withNameAndId(ResourceKey<? extends Registry<T>> resourceKey, MapCodec<T> mapCodec) {
        return RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(ResourceKey.codec(resourceKey).fieldOf("name").forGetter(RegistryEntry::key), Codec.INT.fieldOf("id").forGetter(RegistryEntry::id), mapCodec.forGetter(RegistryEntry::value)).apply(instance, (Function3)(RegistryEntry::new));
        });
    }

    public static <T> Codec<Registry<T>> networkCodec(ResourceKey<? extends Registry<T>> resourceKey, Lifecycle lifecycle, Codec<T> codec) {
        return withNameAndId(resourceKey, codec.fieldOf("element")).codec().listOf().xmap((list) -> {
            WritableRegistry<T> writableRegistry = new MappedRegistry(resourceKey, lifecycle);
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

    public static <E> Codec<Registry<E>> fullCodec(ResourceKey<? extends Registry<E>> resourceKey, Lifecycle lifecycle, Codec<E> codec) {
        Codec<Map<ResourceKey<E>, E>> codec2 = Codec.unboundedMap(ResourceKey.codec(resourceKey), codec);
        return codec2.xmap((map) -> {
            WritableRegistry<E> writableRegistry = new MappedRegistry(resourceKey, lifecycle);
            map.forEach((resourceKeyx, object) -> {
                writableRegistry.register(resourceKeyx, object, lifecycle);
            });
            return writableRegistry.freeze();
        }, (registry) -> {
            return ImmutableMap.copyOf((Iterable)registry.entrySet());
        });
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

