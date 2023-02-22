package net.minecraft.core;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.codecs.UnboundedMapCodec;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ChatType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.RegistryLayer;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.minecraft.world.item.armortrim.TrimPattern;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.DimensionType;

public class RegistrySynchronization {
    private static final Map<ResourceKey<? extends Registry<?>>, NetworkedRegistryData<?>> NETWORKABLE_REGISTRIES = (Map)Util.make(() -> {
        ImmutableMap.Builder<ResourceKey<? extends Registry<?>>, NetworkedRegistryData<?>> builder = ImmutableMap.builder();
        put(builder, Registries.BIOME, Biome.NETWORK_CODEC);
        put(builder, Registries.CHAT_TYPE, ChatType.CODEC);
        put(builder, Registries.TRIM_PATTERN, TrimPattern.DIRECT_CODEC);
        put(builder, Registries.TRIM_MATERIAL, TrimMaterial.DIRECT_CODEC);
        put(builder, Registries.DIMENSION_TYPE, DimensionType.DIRECT_CODEC);
        put(builder, Registries.DAMAGE_TYPE, DamageType.CODEC);
        return builder.build();
    });
    public static final Codec<RegistryAccess> NETWORK_CODEC = makeNetworkCodec();

    private static <E> void put(ImmutableMap.Builder<ResourceKey<? extends Registry<?>>, NetworkedRegistryData<?>> builder, ResourceKey<? extends Registry<E>> resourceKey, Codec<E> codec) {
        builder.put(resourceKey, new NetworkedRegistryData(resourceKey, codec));
    }

    private static Stream<RegistryAccess.RegistryEntry<?>> ownedNetworkableRegistries(RegistryAccess registryAccess) {
        return registryAccess.registries().filter((registryEntry) -> {
            return NETWORKABLE_REGISTRIES.containsKey(registryEntry.key());
        });
    }

    private static <E> DataResult<? extends Codec<E>> getNetworkCodec(ResourceKey<? extends Registry<E>> resourceKey) {
        return (DataResult)Optional.ofNullable((NetworkedRegistryData)NETWORKABLE_REGISTRIES.get(resourceKey)).map((networkedRegistryData) -> {
            return networkedRegistryData.networkCodec();
        }).map(DataResult::success).orElseGet(() -> {
            return DataResult.error(() -> {
                return "Unknown or not serializable registry: " + resourceKey;
            });
        });
    }

    private static <E> Codec<RegistryAccess> makeNetworkCodec() {
        Codec<ResourceKey<? extends Registry<E>>> codec = ResourceLocation.CODEC.xmap(ResourceKey::createRegistryKey, ResourceKey::location);
        Codec<Registry<E>> codec2 = codec.partialDispatch("type", (registry) -> {
            return DataResult.success(registry.key());
        }, (resourceKey) -> {
            return getNetworkCodec(resourceKey).map((codec) -> {
                return RegistryCodecs.networkCodec(resourceKey, Lifecycle.experimental(), codec);
            });
        });
        UnboundedMapCodec<? extends ResourceKey<? extends Registry<?>>, ? extends Registry<?>> unboundedMapCodec = Codec.unboundedMap(codec, codec2);
        return captureMap(unboundedMapCodec);
    }

    private static <K extends ResourceKey<? extends Registry<?>>, V extends Registry<?>> Codec<RegistryAccess> captureMap(UnboundedMapCodec<K, V> unboundedMapCodec) {
        return unboundedMapCodec.xmap(RegistryAccess.ImmutableRegistryAccess::new, (registryAccess) -> {
            return (Map)ownedNetworkableRegistries(registryAccess).collect(ImmutableMap.toImmutableMap((registryEntry) -> {
                return registryEntry.key();
            }, (registryEntry) -> {
                return registryEntry.value();
            }));
        });
    }

    public static Stream<RegistryAccess.RegistryEntry<?>> networkedRegistries(LayeredRegistryAccess<RegistryLayer> layeredRegistryAccess) {
        return ownedNetworkableRegistries(layeredRegistryAccess.getAccessFrom(RegistryLayer.WORLDGEN));
    }

    public static Stream<RegistryAccess.RegistryEntry<?>> networkSafeRegistries(LayeredRegistryAccess<RegistryLayer> layeredRegistryAccess) {
        Stream<RegistryAccess.RegistryEntry<?>> stream = layeredRegistryAccess.getLayer(RegistryLayer.STATIC).registries();
        Stream<RegistryAccess.RegistryEntry<?>> stream2 = networkedRegistries(layeredRegistryAccess);
        return Stream.concat(stream2, stream);
    }

    static record NetworkedRegistryData<E>(ResourceKey<? extends Registry<E>> key, Codec<E> networkCodec) {
        NetworkedRegistryData(ResourceKey<? extends Registry<E>> resourceKey, Codec<E> codec) {
            this.key = resourceKey;
            this.networkCodec = codec;
        }

        public ResourceKey<? extends Registry<E>> key() {
            return this.key;
        }

        public Codec<E> networkCodec() {
            return this.networkCodec;
        }
    }
}

