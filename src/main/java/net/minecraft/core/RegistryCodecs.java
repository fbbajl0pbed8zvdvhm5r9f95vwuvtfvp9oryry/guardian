package net.minecraft.core;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import net.minecraft.resources.HolderSetCodec;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.ResourceKey;

public class RegistryCodecs {
    private static <T> MapCodec<RegistryCodecs.RegistryEntry<T>> withNameAndId(ResourceKey<? extends Registry<T>> registryKey, MapCodec<T> elementCodec) {
        return RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    ResourceKey.codec(registryKey).fieldOf("name").forGetter(RegistryCodecs.RegistryEntry::key),
                    Codec.INT.fieldOf("id").forGetter(RegistryCodecs.RegistryEntry::id),
                    elementCodec.forGetter(RegistryCodecs.RegistryEntry::value)
                )
                .apply(instance, RegistryCodecs.RegistryEntry::new)
        );
    }

    public static <T> Codec<Registry<T>> networkCodec(ResourceKey<? extends Registry<T>> registryKey, Lifecycle lifecycle, Codec<T> elementCodec) {
        return withNameAndId(registryKey, elementCodec.fieldOf("element")).codec().listOf().xmap(registryEntries -> {
            MappedRegistry<T> mappedRegistry = new MappedRegistry<>(registryKey, lifecycle);

            for (RegistryCodecs.RegistryEntry<T> registryEntry : registryEntries) {
                mappedRegistry.registerMapping(registryEntry.id(), registryEntry.key(), registryEntry.value(), lifecycle);
            }

            return mappedRegistry;
        }, registry -> {
            Builder<RegistryCodecs.RegistryEntry<T>> builder = ImmutableList.builder();

            for (T object : registry) {
                builder.add(new RegistryCodecs.RegistryEntry<>(registry.getResourceKey(object).get(), registry.getId(object), object));
            }

            return builder.build();
        });
    }

    public static <E> Codec<Registry<E>> fullCodec(ResourceKey<? extends Registry<E>> registryKey, Lifecycle lifecycle, Codec<E> elementCodec) {
        Codec<Map<ResourceKey<E>, E>> codec = Codec.unboundedMap(ResourceKey.codec(registryKey), elementCodec);
        return codec.xmap(byResourceKey -> {
            WritableRegistry<E> writableRegistry = new MappedRegistry<>(registryKey, lifecycle);
            byResourceKey.forEach((resourceKey, value) -> writableRegistry.register((ResourceKey<E>)resourceKey, (E)value, lifecycle));
            return writableRegistry.freeze();
        }, registry -> ImmutableMap.copyOf(registry.entrySet()));
    }

    public static <E> Codec<HolderSet<E>> homogeneousList(ResourceKey<? extends Registry<E>> registryKey, Codec<E> elementCodec) {
        return homogeneousList(registryKey, elementCodec, false);
    }

    public static <E> Codec<HolderSet<E>> homogeneousList(ResourceKey<? extends Registry<E>> registryKey, Codec<E> elementCodec, boolean disallowInline) {
        return HolderSetCodec.create(registryKey, RegistryFileCodec.create(registryKey, elementCodec), disallowInline);
    }

    public static <E> Codec<HolderSet<E>> homogeneousList(ResourceKey<? extends Registry<E>> registryKey) {
        return homogeneousList(registryKey, false);
    }

    public static <E> Codec<HolderSet<E>> homogeneousList(ResourceKey<? extends Registry<E>> registryKey, boolean disallowInline) {
        return HolderSetCodec.create(registryKey, RegistryFixedCodec.create(registryKey), disallowInline);
    }

    record RegistryEntry<T>(ResourceKey<T> key, int id, T value) {
    }
}

