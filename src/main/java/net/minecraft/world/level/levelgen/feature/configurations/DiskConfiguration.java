package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.util.UniformInt;
import net.minecraft.world.level.block.state.BlockState;

public class DiskConfiguration implements FeatureConfiguration {
    public static final Codec<DiskConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BlockState.CODEC.fieldOf("state").forGetter((diskConfiguration) -> {
            return diskConfiguration.state;
        }), UniformInt.codec(0, 4, 4).fieldOf("radius").forGetter((diskConfiguration) -> {
            return diskConfiguration.radius;
        }), Codec.intRange(0, 4).fieldOf("half_height").forGetter((diskConfiguration) -> {
            return diskConfiguration.halfHeight;
        }), BlockState.CODEC.listOf().fieldOf("targets").forGetter((diskConfiguration) -> {
            return diskConfiguration.targets;
        })).apply(instance, (Function4)(DiskConfiguration::new));
    });
    public final BlockState state;
    public final UniformInt radius;
    public final int halfHeight;
    public final List<BlockState> targets;

    public DiskConfiguration(BlockState blockState, UniformInt uniformInt, int i, List<BlockState> list) {
        this.state = blockState;
        this.radius = uniformInt;
        this.halfHeight = i;
        this.targets = list;
    }
}

