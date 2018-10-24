package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class ReplaceBlockConfiguration implements Configuration {
    public final BlockState replacePredicate;
    public final BlockState state;

    public ReplaceBlockConfiguration(BlockState blockState, BlockState blockState2) {
        this.replacePredicate = blockState;
        this.state = blockState2;
    }

    public static <T> ReplaceBlockConfiguration m_43782931(Dynamic<T> dynamic) {
        BlockState blockState = dynamic.get("target").map(BlockState::m_49083147).orElse(Blocks.AIR.defaultState());
        BlockState blockState2 = dynamic.get("state").map(BlockState::m_49083147).orElse(Blocks.AIR.defaultState());
        return new ReplaceBlockConfiguration(blockState, blockState2);
    }
}

