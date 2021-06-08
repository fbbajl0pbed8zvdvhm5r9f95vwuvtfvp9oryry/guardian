package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.Supplier;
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
    public static final BiomeGenerationSettings EMPTY = new BiomeGenerationSettings(
        () -> SurfaceBuilders.NOPE, ImmutableMap.of(), ImmutableList.of(), ImmutableList.of()
    );
    public static final MapCodec<BiomeGenerationSettings> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                ConfiguredSurfaceBuilder.CODEC
                    .fieldOf("surface_builder")
                    .flatXmap(ExtraCodecs.nonNullSupplierCheck(), ExtraCodecs.nonNullSupplierCheck())
                    .forGetter(biomeGenerationSettings -> biomeGenerationSettings.surfaceBuilder),
                Codec.simpleMap(
                        GenerationStep.Carving.CODEC,
                        ConfiguredWorldCarver.LIST_CODEC
                            .promotePartial(Util.prefix("Carver: ", LOGGER::error))
                            .flatXmap(ExtraCodecs.nonNullSupplierListCheck(), ExtraCodecs.nonNullSupplierListCheck()),
                        StringRepresentable.keys(GenerationStep.Carving.values())
                    )
                    .fieldOf("carvers")
                    .forGetter(biomeGenerationSettings -> biomeGenerationSettings.carvers),
                ConfiguredFeature.LIST_CODEC
                    .promotePartial(Util.prefix("Feature: ", LOGGER::error))
                    .flatXmap(ExtraCodecs.nonNullSupplierListCheck(), ExtraCodecs.nonNullSupplierListCheck())
                    .listOf()
                    .fieldOf("features")
                    .forGetter(biomeGenerationSettings -> biomeGenerationSettings.features),
                ConfiguredStructureFeature.LIST_CODEC
                    .promotePartial(Util.prefix("Structure start: ", LOGGER::error))
                    .fieldOf("starts")
                    .flatXmap(ExtraCodecs.nonNullSupplierListCheck(), ExtraCodecs.nonNullSupplierListCheck())
                    .forGetter(biomeGenerationSettings -> biomeGenerationSettings.structureStarts)
            )
            .apply(instance, BiomeGenerationSettings::new)
    );
    private final Supplier<ConfiguredSurfaceBuilder<?>> surfaceBuilder;
    private final Map<GenerationStep.Carving, List<Supplier<ConfiguredWorldCarver<?>>>> carvers;
    private final List<List<Supplier<ConfiguredFeature<?, ?>>>> features;
    private final List<Supplier<ConfiguredStructureFeature<?, ?>>> structureStarts;
    private final List<ConfiguredFeature<?, ?>> flowerFeatures;

    BiomeGenerationSettings(
        Supplier<ConfiguredSurfaceBuilder<?>> surfaceBuilder,
        Map<GenerationStep.Carving, List<Supplier<ConfiguredWorldCarver<?>>>> carvers,
        List<List<Supplier<ConfiguredFeature<?, ?>>>> features,
        List<Supplier<ConfiguredStructureFeature<?, ?>>> structureStarts
    ) {
        this.surfaceBuilder = surfaceBuilder;
        this.carvers = carvers;
        this.features = features;
        this.structureStarts = structureStarts;
        this.flowerFeatures = features.stream()
            .flatMap(Collection::stream)
            .map(Supplier::get)
            .flatMap(ConfiguredFeature::getFeatures)
            .filter(configuredFeature -> configuredFeature.feature == Feature.FLOWER)
            .collect(ImmutableList.toImmutableList());
    }

    public List<Supplier<ConfiguredWorldCarver<?>>> getCarvers(GenerationStep.Carving carvingType) {
        return this.carvers.getOrDefault(carvingType, ImmutableList.of());
    }

    public boolean isValidStart(StructureFeature<?> structure) {
        return this.structureStarts.stream().anyMatch(supplier -> supplier.get().feature == structure);
    }

    public Collection<Supplier<ConfiguredStructureFeature<?, ?>>> structures() {
        return this.structureStarts;
    }

    public ConfiguredStructureFeature<?, ?> withBiomeConfig(ConfiguredStructureFeature<?, ?> structure) {
        return DataFixUtils.orElse(
            this.structureStarts
                .stream()
                .map(Supplier::get)
                .filter(configuredStructureFeature2 -> configuredStructureFeature2.feature == structure.feature)
                .findAny(),
            structure
        );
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
        return this.surfaceBuilder.get().config();
    }

    public static class Builder {
        private Optional<Supplier<ConfiguredSurfaceBuilder<?>>> surfaceBuilder = Optional.empty();
        private final Map<GenerationStep.Carving, List<Supplier<ConfiguredWorldCarver<?>>>> carvers = Maps.newLinkedHashMap();
        private final List<List<Supplier<ConfiguredFeature<?, ?>>>> features = Lists.newArrayList();
        private final List<Supplier<ConfiguredStructureFeature<?, ?>>> structureStarts = Lists.newArrayList();

        public BiomeGenerationSettings.Builder surfaceBuilder(ConfiguredSurfaceBuilder<?> configuredSurfaceBuilder) {
            return this.surfaceBuilder(() -> configuredSurfaceBuilder);
        }

        public BiomeGenerationSettings.Builder surfaceBuilder(Supplier<ConfiguredSurfaceBuilder<?>> configuredSurfaceBuilderSupplier) {
            this.surfaceBuilder = Optional.of(configuredSurfaceBuilderSupplier);
            return this;
        }

        public BiomeGenerationSettings.Builder addFeature(GenerationStep.Decoration decorationStage, ConfiguredFeature<?, ?> feature) {
            return this.addFeature(decorationStage.ordinal(), () -> feature);
        }

        public BiomeGenerationSettings.Builder addFeature(int stage, Supplier<ConfiguredFeature<?, ?>> features) {
            this.addFeatureStepsUpTo(stage);
            this.features.get(stage).add(features);
            return this;
        }

        public <C extends CarverConfiguration> BiomeGenerationSettings.Builder addCarver(GenerationStep.Carving carvingStage, ConfiguredWorldCarver<C> carver) {
            this.carvers.computeIfAbsent(carvingStage, carving -> Lists.newArrayList()).add(() -> carver);
            return this;
        }

        public BiomeGenerationSettings.Builder addStructureStart(ConfiguredStructureFeature<?, ?> structure) {
            this.structureStarts.add(() -> structure);
            return this;
        }

        private void addFeatureStepsUpTo(int stage) {
            while (this.features.size() <= stage) {
                this.features.add(Lists.newArrayList());
            }
        }

        public BiomeGenerationSettings build() {
            return new BiomeGenerationSettings(
                this.surfaceBuilder.orElseThrow(() -> new IllegalStateException("Missing surface builder")),
                this.carvers.entrySet().stream().collect(ImmutableMap.toImmutableMap(Entry::getKey, entry -> ImmutableList.copyOf(entry.getValue()))),
                this.features.stream().map(ImmutableList::copyOf).collect(ImmutableList.toImmutableList()),
                ImmutableList.copyOf(this.structureStarts)
            );
        }
    }
}

