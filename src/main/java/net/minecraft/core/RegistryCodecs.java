package net.minecraft.core;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import net.minecraft.resources.HolderSetCodec;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.RegistryLoader;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public class RegistryCodecs {
    private static <T> MapCodec<RegistryCodecs.RegistryEntry<T>> withNameAndId(ResourceKey<? extends Registry<T>> registryKey, MapCodec<T> elementCodec) {
        return RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    ResourceLocation.CODEC
                        .xmap(ResourceKey.elementKey(registryKey), ResourceKey::location)
                        .fieldOf("name")
                        .forGetter(RegistryCodecs.RegistryEntry::key),
                    Codec.INT.fieldOf("id").forGetter(RegistryCodecs.RegistryEntry::id),
                    elementCodec.forGetter(RegistryCodecs.RegistryEntry::value)
                )
                .apply(instance, RegistryCodecs.RegistryEntry::new)
        );
    }

    public static <T> Codec<Registry<T>> networkCodec(ResourceKey<? extends Registry<T>> registryKey, Lifecycle lifecycle, Codec<T> elementCodec) {
        return withNameAndId(registryKey, elementCodec.fieldOf("element")).codec().listOf().xmap(list -> {
            WritableRegistry<T> writableRegistry = new MappedRegistry<>(registryKey, lifecycle, null);

            for (RegistryCodecs.RegistryEntry<T> registryEntry : list) {
                writableRegistry.registerMapping(registryEntry.id(), registryEntry.key(), registryEntry.value(), lifecycle);
            }

            return writableRegistry;
        }, registry -> {
            Builder<RegistryCodecs.RegistryEntry<T>> builder = ImmutableList.builder();

            for (T object : registry) {
                builder.add(new RegistryCodecs.RegistryEntry<>(registry.getResourceKey(object).get(), registry.getId(object), object));
            }

            return builder.build();
        });
    }

    public static <E> Codec<Registry<E>> dataPackAwareCodec(ResourceKey<? extends Registry<E>> registryKey, Lifecycle lifecycle, Codec<E> elementCodec) {
        Codec<Map<ResourceKey<E>, E>> codec = directCodec(registryKey, elementCodec);
        Encoder<Registry<E>> encoder = codec.comap(registry -> ImmutableMap.copyOf(registry.entrySet()));
        return Codec.of(encoder, dataPackAwareDecoder(registryKey, elementCodec, codec, lifecycle), "DataPackRegistryCodec for " + registryKey);
    }

    private static <E> Decoder<Registry<E>> dataPackAwareDecoder(
        final ResourceKey<? extends Registry<E>> registryKey, final Codec<E> elementCodec, Decoder<Map<ResourceKey<E>, E>> directDecoder, Lifecycle lifecycle
    ) {
        final Decoder<WritableRegistry<E>> decoder = directDecoder.map(map -> {
            WritableRegistry<E> writableRegistry = new MappedRegistry<>(registryKey, lifecycle, null);
            map.forEach((resourceKey, object) -> writableRegistry.register((ResourceKey<E>)resourceKey, (E)object, lifecycle));
            return writableRegistry;
        });
        return new Decoder<Registry<E>>() {
            @Override
            public <T> DataResult<Pair<Registry<E>, T>> decode(DynamicOps<T> dynamicOps, T object) {
                DataResult<Pair<WritableRegistry<E>, T>> dataResult = decoder.decode(dynamicOps, object);
                return dynamicOps instanceof RegistryOps<?> registryOps
                    ? registryOps.registryLoader()
                        .map(bound -> this.overrideFromResources(dataResult, registryOps, bound.loader()))
                        .orElseGet(() -> DataResult.error("Can't load registry with this ops"))
                    : dataResult.map(pair -> pair.mapFirst(writableRegistry -> (Registry<E>)writableRegistry));
            }

            private <T> DataResult<Pair<Registry<E>, T>> overrideFromResources(
                DataResult<Pair<WritableRegistry<E>, T>> dataResult, RegistryOps<?> registryOps, RegistryLoader registryLoader
            ) {
                return dataResult.flatMap(
                    pair -> registryLoader.overrideRegistryFromResources(pair.getFirst(), registryKey, elementCodec, registryOps.getAsJson())
                        .map(registry -> Pair.of((Registry<E>)registry, (T)pair.getSecond()))
                );
            }
        };
    }

    private static <T> Codec<Map<ResourceKey<T>, T>> directCodec(ResourceKey<? extends Registry<T>> registryKey, Codec<T> elementCodec) {
        return Codec.unboundedMap(ResourceLocation.CODEC.xmap(ResourceKey.elementKey(registryKey), ResourceKey::location), elementCodec);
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

