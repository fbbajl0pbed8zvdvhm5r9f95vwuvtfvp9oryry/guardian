package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.util.Function8;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class NoiseThresholdProvider extends NoiseBasedStateProvider {
    public static final Codec<NoiseThresholdProvider> CODEC = RecordCodecBuilder.create((instance) -> {
        return noiseCodec(instance).and(instance.group(Codec.floatRange(-1.0F, 1.0F).fieldOf("threshold").forGetter((noiseThresholdProvider) -> {
            return noiseThresholdProvider.threshold;
        }), Codec.floatRange(0.0F, 1.0F).fieldOf("high_chance").forGetter((noiseThresholdProvider) -> {
            return noiseThresholdProvider.highChance;
        }), BlockState.CODEC.fieldOf("default_state").forGetter((noiseThresholdProvider) -> {
            return noiseThresholdProvider.defaultState;
        }), Codec.list(BlockState.CODEC).fieldOf("low_states").forGetter((noiseThresholdProvider) -> {
            return noiseThresholdProvider.lowStates;
        }), Codec.list(BlockState.CODEC).fieldOf("high_states").forGetter((noiseThresholdProvider) -> {
            return noiseThresholdProvider.highStates;
        }))).apply(instance, (Function8)(NoiseThresholdProvider::new));
    });
    private final float threshold;
    private final float highChance;
    private final BlockState defaultState;
    private final List<BlockState> lowStates;
    private final List<BlockState> highStates;

    public NoiseThresholdProvider(long l, NormalNoise.NoiseParameters noiseParameters, float f, float g, float h, BlockState blockState, List<BlockState> list, List<BlockState> list2) {
        super(l, noiseParameters, f);
        this.threshold = g;
        this.highChance = h;
        this.defaultState = blockState;
        this.lowStates = list;
        this.highStates = list2;
    }

    protected BlockStateProviderType<?> type() {
        return BlockStateProviderType.NOISE_THRESHOLD_PROVIDER;
    }

    public BlockState getState(RandomSource randomSource, BlockPos blockPos) {
        double d = this.getNoiseValue(blockPos, (double)this.scale);
        if (d < (double)this.threshold) {
            return (BlockState)Util.getRandom(this.lowStates, randomSource);
        } else {
            return randomSource.nextFloat() < this.highChance ? (BlockState)Util.getRandom(this.highStates, randomSource) : this.defaultState;
        }
    }
}

