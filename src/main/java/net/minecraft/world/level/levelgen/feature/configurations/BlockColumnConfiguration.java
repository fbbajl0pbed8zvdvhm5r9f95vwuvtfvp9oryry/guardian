package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.core.Direction;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record BlockColumnConfiguration(List<Layer> layers, Direction direction, boolean allowWater, boolean prioritizeTip) implements FeatureConfiguration {
    public static final Codec<BlockColumnConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BlockColumnConfiguration.Layer.CODEC.listOf().fieldOf("layers").forGetter(BlockColumnConfiguration::layers), Direction.CODEC.fieldOf("direction").forGetter(BlockColumnConfiguration::direction), Codec.BOOL.fieldOf("allow_water").forGetter(BlockColumnConfiguration::allowWater), Codec.BOOL.fieldOf("prioritize_tip").forGetter(BlockColumnConfiguration::prioritizeTip)).apply(instance, (Function4)(BlockColumnConfiguration::new));
    });

    public BlockColumnConfiguration(List<Layer> list, Direction direction, boolean bl, boolean bl2) {
        this.layers = list;
        this.direction = direction;
        this.allowWater = bl;
        this.prioritizeTip = bl2;
    }

    public static Layer layer(IntProvider intProvider, BlockStateProvider blockStateProvider) {
        return new Layer(intProvider, blockStateProvider);
    }

    public static BlockColumnConfiguration simple(IntProvider intProvider, BlockStateProvider blockStateProvider) {
        return new BlockColumnConfiguration(List.of(layer(intProvider, blockStateProvider)), Direction.UP, false, false);
    }

    public List<Layer> layers() {
        return this.layers;
    }

    public Direction direction() {
        return this.direction;
    }

    public boolean allowWater() {
        return this.allowWater;
    }

    public boolean prioritizeTip() {
        return this.prioritizeTip;
    }

    public static record Layer(IntProvider height, BlockStateProvider state) {
        public static final Codec<Layer> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(IntProvider.NON_NEGATIVE_CODEC.fieldOf("height").forGetter(Layer::height), BlockStateProvider.CODEC.fieldOf("provider").forGetter(Layer::state)).apply(instance, (BiFunction)(Layer::new));
        });

        public Layer(IntProvider intProvider, BlockStateProvider blockStateProvider) {
            this.height = intProvider;
            this.state = blockStateProvider;
        }

        public IntProvider height() {
            return this.height;
        }

        public BlockStateProvider state() {
            return this.state;
        }
    }
}

