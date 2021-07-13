package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.data.worldgen.SurfaceBuilders;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.carver.CarverConfiguration;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.surfacebuilders.ConfiguredSurfaceBuilder;
import net.minecraft.world.level.levelgen.surfacebuilders.SurfaceBuilderConfiguration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BiomeGenerationSettings {
    public static final Logger LOGGER = LogManager.getLogger();
    public static final BiomeGenerationSettings EMPTY = new BiomeGenerationSettings(() -> {
        return SurfaceBuilders.NOPE;
    }, ImmutableMap.of(), ImmutableList.of(), ImmutableList.of());
    public static final MapCodec<BiomeGenerationSettings> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
        RecordCodecBuilder var10001 = ConfiguredSurfaceBuilder.CODEC.fieldOf("surface_builder").flatXmap(ExtraCodecs.nonNullSupplierCheck(), ExtraCodecs.nonNullSupplierCheck()).forGetter((biomeGenerationSettings) -> {
            return biomeGenerationSettings.surfaceBuilder;
        });
        Codec var10002 = GenerationStep.Carving.CODEC;
        Codec var10003 = ConfiguredWorldCarver.LIST_CODEC;
        Logger var10005 = LOGGER;
        Objects.requireNonNull(var10005);
        RecordCodecBuilder var1 = Codec.simpleMap(var10002, var10003.promotePartial(Util.prefix("Carver: ", var10005::error)).flatXmap(ExtraCodecs.nonNullSupplierListCheck(), ExtraCodecs.nonNullSupplierListCheck()), StringRepresentable.keys(GenerationStep.Carving.values())).fieldOf("carvers").forGetter((biomeGenerationSettings) -> {
            return biomeGenerationSettings.carvers;
        });
        var10003 = ConfiguredFeature.LIST_CODEC;
        var10005 = LOGGER;
        Objects.requireNonNull(var10005);
        RecordCodecBuilder var2 = var10003.promotePartial(Util.prefix("Feature: ", var10005::error)).flatXmap(ExtraCodecs.nonNullSupplierListCheck(), ExtraCodecs.nonNullSupplierListCheck()).listOf().fieldOf("features").forGetter((biomeGenerationSettings) -> {
            return biomeGenerationSettings.features;
        });
        Codec var10004 = ConfiguredStructureFeature.LIST_CODEC;
        Logger var10006 = LOGGER;
        Objects.requireNonNull(var10006);
        return instance.group(var10001, var1, var2, var10004.promotePartial(Util.prefix("Structure start: ", var10006::error)).fieldOf("starts").flatXmap(ExtraCodecs.nonNullSupplierListCheck(), ExtraCodecs.nonNullSupplierListCheck()).forGetter((biomeGenerationSettings) -> {
            return biomeGenerationSettings.structureStarts;
        })).apply(instance, (Function4)(BiomeGenerationSettings::new));
    });
    private final Supplier<ConfiguredSurfaceBuilder<?>> surfaceBuilder;
    private final Map<GenerationStep.Carving, List<Supplier<ConfiguredWorldCarver<?>>>> carvers;
    private final List<List<Supplier<ConfiguredFeature<?, ?>>>> features;
    private final List<Supplier<ConfiguredStructureFeature<?, ?>>> structureStarts;
    private final List<ConfiguredFeature<?, ?>> flowerFeatures;
    private final Set<ConfiguredFeature<?, ?>> featureSet;

    BiomeGenerationSettings(Supplier<ConfiguredSurfaceBuilder<?>> supplier, Map<GenerationStep.Carving, List<Supplier<ConfiguredWorldCarver<?>>>> map, List<List<Supplier<ConfiguredFeature<?, ?>>>> list, List<Supplier<ConfiguredStructureFeature<?, ?>>> list2) {
        this.surfaceBuilder = supplier;
        this.carvers = map;
        this.features = list;
        this.structureStarts = list2;
        this.flowerFeatures = (List)list.stream().flatMap(Collection::stream).map(Supplier::get).flatMap(ConfiguredFeature::getFeatures).filter((configuredFeature) -> {
            return configuredFeature.feature == Feature.FLOWER;
        }).collect(ImmutableList.toImmutableList());
        this.featureSet = (Set)list.stream().flatMap(Collection::stream).map(Supplier::get).collect(Collectors.toSet());
    }

    public List<Supplier<ConfiguredWorldCarver<?>>> getCarvers(GenerationStep.Carving carving) {
        return (List)this.carvers.getOrDefault(carving, ImmutableList.of());
    }

    public boolean isValidStart(StructureFeature<?> structureFeature) {
        return this.structureStarts.stream().anyMatch((supplier) -> {
            return ((ConfiguredStructureFeature)supplier.get()).feature == structureFeature;
        });
    }

    public Collection<Supplier<ConfiguredStructureFeature<?, ?>>> structures() {
        return this.structureStarts;
    }

    public ConfiguredStructureFeature<?, ?> withBiomeConfig(ConfiguredStructureFeature<?, ?> configuredStructureFeature) {
        return (ConfiguredStructureFeature)DataFixUtils.orElse(this.structureStarts.stream().map(Supplier::get).filter((configuredStructureFeature2) -> {
            return configuredStructureFeature2.feature == configuredStructureFeature.feature;
        }).findAny(), configuredStructureFeature);
    }

    public List<ConfiguredFeature<?, ?>> getFlowerFeatures() {
        return this.flowerFeatures;
    }

    public List<List<Supplier<ConfiguredFeature<?, ?>>>> features() {
        return this.features;
    }

    public Supplier<ConfiguredSurfaceBuilder<?>> getSurfaceBuilder() {
        return this.surfaceBuilder;
    }

    public SurfaceBuilderConfiguration getSurfaceBuilderConfig() {
        return ((ConfiguredSurfaceBuilder)this.surfaceBuilder.get()).config();
    }

    public boolean hasFeature(ConfiguredFeature<?, ?> configuredFeature) {
        return this.featureSet.contains(configuredFeature);
    }

    public static class Builder {
        private Optional<Supplier<ConfiguredSurfaceBuilder<?>>> surfaceBuilder = Optional.empty();
        private final Map<GenerationStep.Carving, List<Supplier<ConfiguredWorldCarver<?>>>> carvers = Maps.newLinkedHashMap();
        private final List<List<Supplier<ConfiguredFeature<?, ?>>>> features = Lists.newArrayList();
        private final List<Supplier<ConfiguredStructureFeature<?, ?>>> structureStarts = Lists.newArrayList();

        public Builder surfaceBuilder(ConfiguredSurfaceBuilder<?> configuredSurfaceBuilder) {
            return this.surfaceBuilder(() -> {
                return configuredSurfaceBuilder;
            });
        }

        public Builder surfaceBuilder(Supplier<ConfiguredSurfaceBuilder<?>> supplier) {
            this.surfaceBuilder = Optional.of(supplier);
            return this;
        }

        public Builder addFeature(GenerationStep.Decoration decoration, ConfiguredFeature<?, ?> configuredFeature) {
            return this.addFeature(decoration.ordinal(), () -> {
                return configuredFeature;
            });
        }

        public Builder addFeature(int i, Supplier<ConfiguredFeature<?, ?>> supplier) {
            this.addFeatureStepsUpTo(i);
            ((List)this.features.get(i)).add(supplier);
            return this;
        }

        public <C extends CarverConfiguration> Builder addCarver(GenerationStep.Carving carving, ConfiguredWorldCarver<C> configuredWorldCarver) {
            ((List)this.carvers.computeIfAbsent(carving, (carvingx) -> {
                return Lists.newArrayList();
            })).add(() -> {
                return configuredWorldCarver;
            });
            return this;
        }

        public Builder addStructureStart(ConfiguredStructureFeature<?, ?> configuredStructureFeature) {
            this.structureStarts.add(() -> {
                return configuredStructureFeature;
            });
            return this;
        }

        private void addFeatureStepsUpTo(int i) {
            while(this.features.size() <= i) {
                this.features.add(Lists.newArrayList());
            }

        }

        public BiomeGenerationSettings build() {
            return new BiomeGenerationSettings((Supplier)this.surfaceBuilder.orElseThrow(() -> {
                return new IllegalStateException("Missing surface builder");
            }), (Map)this.carvers.entrySet().stream().collect(ImmutableMap.toImmutableMap(Map.Entry::getKey, (entry) -> {
                return ImmutableList.copyOf((Collection)entry.getValue());
            })), (List)this.features.stream().map(ImmutableList::copyOf).collect(ImmutableList.toImmutableList()), ImmutableList.copyOf((Collection)this.structureStarts));
        }
    }
}

