package net.minecraft.data;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.mojang.serialization.Lifecycle;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.data.worldgen.Carvers;
import net.minecraft.data.worldgen.Features;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.data.worldgen.ProcessorLists;
import net.minecraft.data.worldgen.StructureFeatures;
import net.minecraft.data.worldgen.SurfaceBuilders;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.feature.structures.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.surfacebuilders.ConfiguredSurfaceBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BuiltinRegistries {
    protected static final Logger LOGGER = LogManager.getLogger();
    private static final Map<ResourceLocation, Supplier<?>> LOADERS = Maps.newLinkedHashMap();
    private static final WritableRegistry<WritableRegistry<?>> WRITABLE_REGISTRY = new MappedRegistry(ResourceKey.createRegistryKey(new ResourceLocation("root")), Lifecycle.experimental());
    public static final Registry<? extends Registry<?>> REGISTRY;
    public static final Registry<ConfiguredSurfaceBuilder<?>> CONFIGURED_SURFACE_BUILDER;
    public static final Registry<ConfiguredWorldCarver<?>> CONFIGURED_CARVER;
    public static final Registry<ConfiguredFeature<?, ?>> CONFIGURED_FEATURE;
    public static final Registry<ConfiguredStructureFeature<?, ?>> CONFIGURED_STRUCTURE_FEATURE;
    public static final Registry<ImmutableList<StructureProcessor>> PROCESSOR_LIST;
    public static final Registry<StructureTemplatePool> TEMPLATE_POOL;
    public static final Registry<Biome> BIOME;
    public static final Registry<NoiseGeneratorSettings> NOISE_GENERATOR_SETTINGS;

    private static <T> Registry<T> registerSimple(ResourceKey<? extends Registry<T>> resourceKey, Supplier<T> supplier) {
        return registerSimple(resourceKey, Lifecycle.experimental(), supplier);
    }

    private static <T> Registry<T> registerSimple(ResourceKey<? extends Registry<T>> resourceKey, Lifecycle lifecycle, Supplier<T> supplier) {
        return internalRegister(resourceKey, new MappedRegistry(resourceKey, lifecycle), supplier);
    }

    private static <T, R extends WritableRegistry<T>> R internalRegister(ResourceKey<? extends Registry<T>> resourceKey, R writableRegistry, Supplier<T> supplier) {
        ResourceLocation resourceLocation = resourceKey.location();
        LOADERS.put(resourceLocation, supplier);
        WritableRegistry<R> writableRegistry2 = WRITABLE_REGISTRY;
        return (WritableRegistry)writableRegistry2.register(resourceKey, writableRegistry);
    }

    public static <T> T register(Registry<? super T> registry, String string, T object) {
        return register(registry, new ResourceLocation(string), object);
    }

    public static <V, T extends V> T register(Registry<V> registry, ResourceLocation resourceLocation, T object) {
        return ((WritableRegistry)registry).register(ResourceKey.create(registry.key(), resourceLocation), object);
    }

    public static <V, T extends V> T registerMapping(Registry<V> registry, int i, String string, T object) {
        return ((WritableRegistry)registry).registerMapping(i, ResourceKey.create(registry.key(), new ResourceLocation(string)), object);
    }

    public static void bootstrap() {
    }

    static {
        REGISTRY = WRITABLE_REGISTRY;
        CONFIGURED_SURFACE_BUILDER = registerSimple(Registry.CONFIGURED_SURFACE_BUILDER_REGISTRY, () -> {
            return SurfaceBuilders.NOPE;
        });
        CONFIGURED_CARVER = registerSimple(Registry.CONFIGURED_CARVER_REGISTRY, () -> {
            return Carvers.CAVE;
        });
        CONFIGURED_FEATURE = registerSimple(Registry.CONFIGURED_FEATURE_REGISTRY, () -> {
            return Features.NOPE;
        });
        CONFIGURED_STRUCTURE_FEATURE = registerSimple(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY, () -> {
            return StructureFeatures.MINESHAFT;
        });
        PROCESSOR_LIST = registerSimple(Registry.PROCESSOR_LIST_REGISTRY, () -> {
            return ProcessorLists.ZOMBIE_PLAINS;
        });
        TEMPLATE_POOL = registerSimple(Registry.TEMPLATE_POOL_REGISTRY, () -> {
            return Pools.EMPTY;
        });
        BIOME = registerSimple(Registry.BIOME_REGISTRY, () -> {
            return Biomes.DEFAULT;
        });
        NOISE_GENERATOR_SETTINGS = registerSimple(Registry.NOISE_GENERATOR_SETTINGS_REGISTRY, () -> {
            return NoiseGeneratorSettings.OVERWORLD;
        });
        LOADERS.forEach((resourceLocation, supplier) -> {
            if (supplier.get() == null) {
                LOGGER.error((String)"Unable to bootstrap registry '{}'", (Object)resourceLocation);
            }

        });
        Registry.checkRegistry(WRITABLE_REGISTRY);
    }
}

