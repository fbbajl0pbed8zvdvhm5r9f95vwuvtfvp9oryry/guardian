package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.state.BlockState;

public class DiskConfiguration implements FeatureConfiguration {
    public static final Codec<DiskConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BlockState.CODEC.fieldOf("state").forGetter((diskConfiguration) -> {
            return diskConfiguration.state;
        }), IntProvider.codec(0, 8).fieldOf("radius").forGetter((diskConfiguration) -> {
            return diskConfiguration.radius;
        }), Codec.intRange(0, 4).fieldOf("half_height").forGetter((diskConfiguration) -> {
            return diskConfiguration.halfHeight;
        }), BlockState.CODEC.listOf().fieldOf("targets").forGetter((diskConfiguration) -> {
            return diskConfiguration.targets;
        })).apply(instance, (Function4)(DiskConfiguration::new));
    });
    public final BlockState state;
    public final IntProvider radius;
    public final int halfHeight;
    public final List<BlockState> targets;

    public DiskConfiguration(BlockState blockState, IntProvider intProvider, int i, List<BlockState> list) {
        this.state = blockState;
        this.radius = intProvider;
        this.halfHeight = i;
        this.targets = list;
    }
}

