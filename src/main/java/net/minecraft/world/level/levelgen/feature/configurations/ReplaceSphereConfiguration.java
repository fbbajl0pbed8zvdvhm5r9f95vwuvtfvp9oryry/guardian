package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.state.BlockState;

public class ReplaceSphereConfiguration implements FeatureConfiguration {
    public static final Codec<ReplaceSphereConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BlockState.CODEC.fieldOf("target").forGetter((replaceSphereConfiguration) -> {
            return replaceSphereConfiguration.targetState;
        }), BlockState.CODEC.fieldOf("state").forGetter((replaceSphereConfiguration) -> {
            return replaceSphereConfiguration.replaceState;
        }), IntProvider.codec(0, 12).fieldOf("radius").forGetter((replaceSphereConfiguration) -> {
            return replaceSphereConfiguration.radius;
        })).apply(instance, (Function3)(ReplaceSphereConfiguration::new));
    });
    public final BlockState targetState;
    public final BlockState replaceState;
    private final IntProvider radius;

    public ReplaceSphereConfiguration(BlockState blockState, BlockState blockState2, IntProvider intProvider) {
        this.targetState = blockState;
        this.replaceState = blockState2;
        this.radius = intProvider;
    }

    public IntProvider radius() {
        return this.radius;
    }
}

