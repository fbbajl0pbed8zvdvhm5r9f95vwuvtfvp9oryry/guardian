package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import org.apache.commons.lang3.mutable.MutableBoolean;

public record PlacedFeature(Holder<ConfiguredFeature<?, ?>> feature, List<PlacementModifier> placement) {
    public static final Codec<PlacedFeature> DIRECT_CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ConfiguredFeature.CODEC.fieldOf("feature").forGetter((placedFeature) -> {
            return placedFeature.feature;
        }), PlacementModifier.CODEC.listOf().fieldOf("placement").forGetter((placedFeature) -> {
            return placedFeature.placement;
        })).apply(instance, (BiFunction)(PlacedFeature::new));
    });
    public static final Codec<Holder<PlacedFeature>> CODEC;
    public static final Codec<HolderSet<PlacedFeature>> LIST_CODEC;
    public static final Codec<List<HolderSet<PlacedFeature>>> LIST_OF_LISTS_CODEC;

    public PlacedFeature(Holder<ConfiguredFeature<?, ?>> holder, List<PlacementModifier> list) {
        this.feature = holder;
        this.placement = list;
    }

    public boolean place(WorldGenLevel worldGenLevel, ChunkGenerator chunkGenerator, RandomSource randomSource, BlockPos blockPos) {
        return this.placeWithContext(new PlacementContext(worldGenLevel, chunkGenerator, Optional.empty()), randomSource, blockPos);
    }

    public boolean placeWithBiomeCheck(WorldGenLevel worldGenLevel, ChunkGenerator chunkGenerator, RandomSource randomSource, BlockPos blockPos) {
        return this.placeWithContext(new PlacementContext(worldGenLevel, chunkGenerator, Optional.of(this)), randomSource, blockPos);
    }

    private boolean placeWithContext(PlacementContext placementContext, RandomSource randomSource, BlockPos blockPos) {
        Stream<BlockPos> stream = Stream.of(blockPos);

        PlacementModifier placementModifier;
        for(Iterator var5 = this.placement.iterator(); var5.hasNext(); stream = stream.flatMap((blockPosx) -> {
            return placementModifier.getPositions(placementContext, randomSource, blockPosx);
        })) {
            placementModifier = (PlacementModifier)var5.next();
        }

        ConfiguredFeature<?, ?> configuredFeature = (ConfiguredFeature)this.feature.value();
        MutableBoolean mutableBoolean = new MutableBoolean();
        stream.forEach((blockPosx) -> {
            if (configuredFeature.place(placementContext.getLevel(), placementContext.generator(), randomSource, blockPosx)) {
                mutableBoolean.setTrue();
            }

        });
        return mutableBoolean.isTrue();
    }

    public Stream<ConfiguredFeature<?, ?>> getFeatures() {
        return ((ConfiguredFeature)this.feature.value()).getFeatures();
    }

    public String toString() {
        return "Placed " + this.feature;
    }

    public Holder<ConfiguredFeature<?, ?>> feature() {
        return this.feature;
    }

    public List<PlacementModifier> placement() {
        return this.placement;
    }

    static {
        CODEC = RegistryFileCodec.create(Registry.PLACED_FEATURE_REGISTRY, DIRECT_CODEC);
        LIST_CODEC = RegistryCodecs.homogeneousList(Registry.PLACED_FEATURE_REGISTRY, DIRECT_CODEC);
        LIST_OF_LISTS_CODEC = RegistryCodecs.homogeneousList(Registry.PLACED_FEATURE_REGISTRY, DIRECT_CODEC, true).listOf();
    }

    static record test(int a) {
        private test(int i) {
            this.a = i;
        }

        public int a() {
            return this.a;
        }
    }
}

