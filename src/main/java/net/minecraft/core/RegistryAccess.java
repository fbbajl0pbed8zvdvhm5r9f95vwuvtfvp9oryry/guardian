package net.minecraft.core;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.UnboundedMapCodec;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.resources.RegistryReadOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.feature.structures.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.surfacebuilders.ConfiguredSurfaceBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public interface RegistryAccess {
    Logger LOGGER = LogManager.getLogger();
    Map<ResourceKey<? extends Registry<?>>, RegistryData<?>> REGISTRIES = (Map)Util.make(() -> {
        ImmutableMap.Builder<ResourceKey<? extends Registry<?>>, RegistryData<?>> builder = ImmutableMap.builder();
        put(builder, Registry.DIMENSION_TYPE_REGISTRY, DimensionType.DIRECT_CODEC, true);
        put(builder, Registry.BIOME_REGISTRY, Biome.DIRECT_CODEC, true);
        put(builder, Registry.CONFIGURED_SURFACE_BUILDER_REGISTRY, ConfiguredSurfaceBuilder.DIRECT_CODEC, false);
        put(builder, Registry.CONFIGURED_CARVER_REGISTRY, ConfiguredWorldCarver.DIRECT_CODEC, false);
        put(builder, Registry.CONFIGURED_FEATURE_REGISTRY, ConfiguredFeature.DIRECT_CODEC, false);
        put(builder, Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY, ConfiguredStructureFeature.DIRECT_CODEC, false);
        put(builder, Registry.PROCESSOR_LIST_REGISTRY, StructureProcessorType.DIRECT_CODEC, false);
        put(builder, Registry.TEMPLATE_POOL_REGISTRY, StructureTemplatePool.DIRECT_CODEC, false);
        put(builder, Registry.NOISE_GENERATOR_SETTINGS_REGISTRY, NoiseGeneratorSettings.DIRECT_CODEC, false);
        return builder.build();
    });

    <E> Optional<WritableRegistry<E>> registry(ResourceKey<? extends Registry<E>> var1);

    default <E> WritableRegistry<E> registryOrThrow(ResourceKey<? extends Registry<E>> resourceKey) {
        return (WritableRegistry)this.registry(resourceKey).orElseThrow(() -> {
            return new IllegalStateException("Missing registry: " + resourceKey);
        });
    }

    default Registry<DimensionType> dimensionTypes() {
        return this.registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY);
    }

    static <E> ImmutableMap.Builder<ResourceKey<? extends Registry<?>>, RegistryData<?>> put(ImmutableMap.Builder<ResourceKey<? extends Registry<?>>, RegistryData<?>> builder, ResourceKey<? extends Registry<E>> resourceKey, MapCodec<E> mapCodec, boolean bl) {
        return builder.put(resourceKey, new RegistryData(resourceKey, mapCodec, bl));
    }

    static RegistryHolder builtin() {
        RegistryHolder registryHolder = new RegistryHolder();
        DimensionType.registerBuiltin(registryHolder);
        REGISTRIES.keySet().stream().filter((resourceKey) -> {
            return !resourceKey.equals(Registry.DIMENSION_TYPE_REGISTRY);
        }).forEach((resourceKey) -> {
            copyBuiltin(registryHolder, resourceKey);
        });
        return registryHolder;
    }

    static <R extends Registry<?>> void copyBuiltin(RegistryHolder registryHolder, ResourceKey<R> resourceKey) {
        Registry<R> registry = BuiltinRegistries.REGISTRY;
        Registry<?> registry2 = (Registry)registry.get(resourceKey);
        if (registry2 == null) {
            throw new IllegalStateException("Missing builtin registry: " + resourceKey);
        } else {
            copy(registryHolder, registry2);
        }
    }

    static <E> void copy(RegistryHolder registryHolder, Registry<E> registry) {
        WritableRegistry<E> writableRegistry = (WritableRegistry)registryHolder.registry(registry.key()).orElseThrow(() -> {
            return new IllegalStateException("Missing registry: " + registry.key());
        });
        Iterator var3 = registry.entrySet().iterator();

        while(var3.hasNext()) {
            Map.Entry<ResourceKey<E>, E> entry = (Map.Entry)var3.next();
            writableRegistry.registerMapping(registry.getId(entry.getValue()), (ResourceKey)entry.getKey(), entry.getValue());
        }

    }

    @Environment(EnvType.CLIENT)
    static RegistryHolder load(ResourceManager resourceManager) {
        RegistryHolder registryHolder = builtin();
        RegistryReadOps<JsonElement> registryReadOps = RegistryReadOps.create(JsonOps.INSTANCE, resourceManager, registryHolder);
        Iterator var3 = REGISTRIES.values().iterator();

        while(var3.hasNext()) {
            RegistryData<?> registryData = (RegistryData)var3.next();
            readRegistry(registryReadOps, registryHolder, registryData);
        }

        return registryHolder;
    }

    @Environment(EnvType.CLIENT)
    static <E> void readRegistry(RegistryReadOps<JsonElement> registryReadOps, RegistryHolder registryHolder, RegistryData<E> registryData) {
        ResourceKey<? extends Registry<E>> resourceKey = registryData.key();
        MappedRegistry<E> mappedRegistry = (MappedRegistry)Optional.ofNullable(registryHolder.registries.get(resourceKey)).map((mappedRegistryx) -> {
            return mappedRegistryx;
        }).orElseThrow(() -> {
            return new IllegalStateException("Missing registry: " + resourceKey);
        });
        DataResult<MappedRegistry<E>> dataResult = registryReadOps.decodeElements(mappedRegistry, registryData.key(), registryData.codec());
        dataResult.error().ifPresent((partialResult) -> {
            LOGGER.error((String)"Error loading registry data: {}", (Object)partialResult.message());
        });
    }

    public static final class RegistryHolder implements RegistryAccess {
        public static final Codec<RegistryHolder> NETWORK_CODEC = makeDirectCodec();
        private final Map<? extends ResourceKey<? extends Registry<?>>, ? extends MappedRegistry<?>> registries;

        private static <E> Codec<RegistryHolder> makeDirectCodec() {
            Codec<ResourceKey<? extends Registry<E>>> codec = ResourceLocation.CODEC.xmap(ResourceKey::createRegistryKey, ResourceKey::location);
            Codec<MappedRegistry<E>> codec2 = codec.partialDispatch("type", (mappedRegistry) -> {
                return DataResult.success(mappedRegistry.key());
            }, (resourceKey) -> {
                return getCodec(resourceKey).map((mapCodec) -> {
                    return MappedRegistry.networkCodec(resourceKey, Lifecycle.experimental(), mapCodec);
                });
            });
            UnboundedMapCodec<? extends ResourceKey<? extends Registry<?>>, ? extends MappedRegistry<?>> unboundedMapCodec = Codec.unboundedMap(codec, codec2);
            return captureMap(unboundedMapCodec);
        }

        private static <K extends ResourceKey<? extends Registry<?>>, V extends MappedRegistry<?>> Codec<RegistryHolder> captureMap(UnboundedMapCodec<K, V> unboundedMapCodec) {
            return unboundedMapCodec.xmap(RegistryHolder::new, (registryHolder) -> {
                return (ImmutableMap)registryHolder.registries.entrySet().stream().filter((entry) -> {
                    return ((RegistryData)REGISTRIES.get(entry.getKey())).sendToClient();
                }).collect(ImmutableMap.toImmutableMap(Map.Entry::getKey, Map.Entry::getValue));
            });
        }

        private static <E> DataResult<? extends MapCodec<E>> getCodec(ResourceKey<? extends Registry<E>> resourceKey) {
            return (DataResult)Optional.ofNullable(REGISTRIES.get(resourceKey)).map((registryData) -> {
                return DataResult.success(registryData.codec());
            }).orElseGet(() -> {
                return DataResult.error("Unknown registry: " + resourceKey);
            });
        }

        public RegistryHolder() {
            this((Map)REGISTRIES.keySet().stream().collect(Collectors.toMap(Function.identity(), RegistryHolder::createRegistry)));
        }

        private RegistryHolder(Map<? extends ResourceKey<? extends Registry<?>>, ? extends MappedRegistry<?>> map) {
            this.registries = map;
        }

        private static <E> MappedRegistry<?> createRegistry(ResourceKey<? extends Registry<?>> resourceKey) {
            return new MappedRegistry(resourceKey, Lifecycle.experimental());
        }

        public <E> Optional<WritableRegistry<E>> registry(ResourceKey<? extends Registry<E>> resourceKey) {
            return Optional.ofNullable(this.registries.get(resourceKey)).map((mappedRegistry) -> {
                return mappedRegistry;
            });
        }
    }

    public static final class RegistryData<E> {
        private final ResourceKey<? extends Registry<E>> key;
        private final MapCodec<E> codec;
        private final boolean sendToClient;

        public RegistryData(ResourceKey<? extends Registry<E>> resourceKey, MapCodec<E> mapCodec, boolean bl) {
            this.key = resourceKey;
            this.codec = mapCodec;
            this.sendToClient = bl;
        }

        @Environment(EnvType.CLIENT)
        public ResourceKey<? extends Registry<E>> key() {
            return this.key;
        }

        public MapCodec<E> codec() {
            return this.codec;
        }

        public boolean sendToClient() {
            return this.sendToClient;
        }
    }
}

