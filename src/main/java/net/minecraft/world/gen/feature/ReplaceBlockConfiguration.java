package net.minecraft.world.gen.feature;

import java.util.function.Predicate;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class ReplaceBlockConfiguration implements Configuration {
    public final Predicate<BlockState> replacePredicate;
    public final BlockState state;

    public ReplaceBlockConfiguration(Predicate<BlockState> predicate, BlockState blockState) {
        this.replacePredicate = predicate;
        this.state = blockState;
    }
}

