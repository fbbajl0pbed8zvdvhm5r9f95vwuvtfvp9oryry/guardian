package net.minecraft.world.level.biome;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.slf4j.Logger;

public class BiomeGenerationSettings {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final BiomeGenerationSettings EMPTY = new BiomeGenerationSettings(ImmutableMap.of(), ImmutableList.of());
    public static final MapCodec<BiomeGenerationSettings> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
        Codec var10001 = GenerationStep.Carving.CODEC;
        Codec var10002 = ConfiguredWorldCarver.LIST_CODEC;
        Logger var10004 = LOGGER;
        Objects.requireNonNull(var10004);
        RecordCodecBuilder var1 = Codec.simpleMap(var10001, var10002.promotePartial(Util.prefix("Carver: ", var10004::error)), StringRepresentable.keys(GenerationStep.Carving.values())).fieldOf("carvers").forGetter((biomeGenerationSettings) -> {
            return biomeGenerationSettings.carvers;
        });
        var10002 = PlacedFeature.LIST_OF_LISTS_CODEC;
        var10004 = LOGGER;
        Objects.requireNonNull(var10004);
        return instance.group(var1, var10002.promotePartial(Util.prefix("Features: ", var10004::error)).fieldOf("features").forGetter((biomeGenerationSettings) -> {
            return biomeGenerationSettings.features;
        })).apply(instance, (BiFunction)(BiomeGenerationSettings::new));
    });
    private final Map<GenerationStep.Carving, HolderSet<ConfiguredWorldCarver<?>>> carvers;
    private final List<HolderSet<PlacedFeature>> features;
    private final Supplier<List<ConfiguredFeature<?, ?>>> flowerFeatures;
    private final Supplier<Set<PlacedFeature>> featureSet;

    BiomeGenerationSettings(Map<GenerationStep.Carving, HolderSet<ConfiguredWorldCarver<?>>> map, List<HolderSet<PlacedFeature>> list) {
        this.carvers = map;
        this.features = list;
        this.flowerFeatures = Suppliers.memoize(() -> {
            return (List)list.stream().flatMap(HolderSet::stream).map(Holder::value).flatMap(PlacedFeature::getFeatures).filter((configuredFeature) -> {
                return configuredFeature.feature() == Feature.FLOWER;
            }).collect(ImmutableList.toImmutableList());
        });
        this.featureSet = Suppliers.memoize(() -> {
            return (Set)list.stream().flatMap(HolderSet::stream).map(Holder::value).collect(Collectors.toSet());
        });
    }

    public Iterable<Holder<ConfiguredWorldCarver<?>>> getCarvers(GenerationStep.Carving carving) {
        return (Iterable)Objects.requireNonNullElseGet((Iterable)this.carvers.get(carving), List::of);
    }

    public List<ConfiguredFeature<?, ?>> getFlowerFeatures() {
        return (List)this.flowerFeatures.get();
    }

    public List<HolderSet<PlacedFeature>> features() {
        return this.features;
    }

    public boolean hasFeature(PlacedFeature placedFeature) {
        return ((Set)this.featureSet.get()).contains(placedFeature);
    }

    public static class Builder extends PlainBuilder {
        private final HolderGetter<PlacedFeature> placedFeatures;
        private final HolderGetter<ConfiguredWorldCarver<?>> worldCarvers;

        public Builder(HolderGetter<PlacedFeature> holderGetter, HolderGetter<ConfiguredWorldCarver<?>> holderGetter2) {
            this.placedFeatures = holderGetter;
            this.worldCarvers = holderGetter2;
        }

        public Builder addFeature(GenerationStep.Decoration decoration, ResourceKey<PlacedFeature> resourceKey) {
            this.addFeature(decoration.ordinal(), this.placedFeatures.getOrThrow(resourceKey));
            return this;
        }

        public Builder addCarver(GenerationStep.Carving carving, ResourceKey<ConfiguredWorldCarver<?>> resourceKey) {
            this.addCarver(carving, this.worldCarvers.getOrThrow(resourceKey));
            return this;
        }
    }

    public static class PlainBuilder {
        private final Map<GenerationStep.Carving, List<Holder<ConfiguredWorldCarver<?>>>> carvers = Maps.newLinkedHashMap();
        private final List<List<Holder<PlacedFeature>>> features = Lists.newArrayList();

        public PlainBuilder addFeature(GenerationStep.Decoration decoration, Holder<PlacedFeature> holder) {
            return this.addFeature(decoration.ordinal(), holder);
        }

        public PlainBuilder addFeature(int i, Holder<PlacedFeature> holder) {
            this.addFeatureStepsUpTo(i);
            ((List)this.features.get(i)).add(holder);
            return this;
        }

        public PlainBuilder addCarver(GenerationStep.Carving carving, Holder<ConfiguredWorldCarver<?>> holder) {
            ((List)this.carvers.computeIfAbsent(carving, (carvingx) -> {
                return Lists.newArrayList();
            })).add(holder);
            return this;
        }

        private void addFeatureStepsUpTo(int i) {
            while(this.features.size() <= i) {
                this.features.add(Lists.newArrayList());
            }

        }

        public BiomeGenerationSettings build() {
            return new BiomeGenerationSettings((Map)this.carvers.entrySet().stream().collect(ImmutableMap.toImmutableMap(Map.Entry::getKey, (entry) -> {
                return HolderSet.direct((List)entry.getValue());
            })), (List)this.features.stream().map(HolderSet::direct).collect(ImmutableList.toImmutableList()));
        }
    }
}

