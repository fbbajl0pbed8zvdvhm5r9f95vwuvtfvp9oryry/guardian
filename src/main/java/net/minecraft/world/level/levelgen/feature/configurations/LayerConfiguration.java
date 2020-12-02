package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;

public class LayerConfiguration implements FeatureConfiguration {
    public static final Codec<LayerConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.intRange(DimensionType.MIN_Y, DimensionType.MAX_Y).fieldOf("height").forGetter((layerConfiguration) -> {
            return layerConfiguration.height;
        }), BlockState.CODEC.fieldOf("state").forGetter((layerConfiguration) -> {
            return layerConfiguration.state;
        })).apply(instance, (BiFunction)(LayerConfiguration::new));
    });
    public final int height;
    public final BlockState state;

    public LayerConfiguration(int i, BlockState blockState) {
        this.height = i;
        this.state = blockState;
    }
}

