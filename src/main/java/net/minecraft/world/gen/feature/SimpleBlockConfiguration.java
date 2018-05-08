package net.minecraft.world.gen.feature;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class SimpleBlockConfiguration implements Configuration {
    final BlockState state;
    final List<BlockState> placeOn;
    final List<BlockState> placeIn;
    final List<BlockState> placeUnder;

    public SimpleBlockConfiguration(BlockState blockState, BlockState[] blockStates, BlockState[] blockStates2, BlockState[] blockStates3) {
        this.state = blockState;
        this.placeOn = Lists.newArrayList(blockStates);
        this.placeIn = Lists.newArrayList(blockStates2);
        this.placeUnder = Lists.newArrayList(blockStates3);
    }
}

