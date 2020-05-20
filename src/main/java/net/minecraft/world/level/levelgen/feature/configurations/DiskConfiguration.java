package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;

public class DiskConfiguration implements FeatureConfiguration {
    public static final Codec<DiskConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BlockState.CODEC.fieldOf("state").forGetter((diskConfiguration) -> {
            return diskConfiguration.state;
        }), Codec.INT.fieldOf("radius").withDefault((int)0).forGetter((diskConfiguration) -> {
            return diskConfiguration.radius;
        }), Codec.INT.fieldOf("y_size").withDefault((int)0).forGetter((diskConfiguration) -> {
            return diskConfiguration.ySize;
        }), BlockState.CODEC.listOf().fieldOf("targets").forGetter((diskConfiguration) -> {
            return diskConfiguration.targets;
        })).apply(instance, (Function4)(DiskConfiguration::new));
    });
    public final BlockState state;
    public final int radius;
    public final int ySize;
    public final List<BlockState> targets;

    public DiskConfiguration(BlockState blockState, int i, int j, List<BlockState> list) {
        this.state = blockState;
        this.radius = i;
        this.ySize = j;
        this.targets = list;
    }
}

