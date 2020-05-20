package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.world.level.block.state.BlockState;

public class BlockBlobConfiguration implements FeatureConfiguration {
    public static final Codec<BlockBlobConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BlockState.CODEC.fieldOf("state").forGetter((blockBlobConfiguration) -> {
            return blockBlobConfiguration.state;
        }), Codec.INT.fieldOf("start_radius").withDefault((int)0).forGetter((blockBlobConfiguration) -> {
            return blockBlobConfiguration.startRadius;
        })).apply(instance, (BiFunction)(BlockBlobConfiguration::new));
    });
    public final BlockState state;
    public final int startRadius;

    public BlockBlobConfiguration(BlockState blockState, int i) {
        this.state = blockState;
        this.startRadius = i;
    }
}

