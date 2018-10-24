package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class BlockVeinConfiguration implements Configuration {
    public final BlockState block;
    public final int size;

    public BlockVeinConfiguration(BlockState blockState, int i) {
        this.block = blockState;
        this.size = i;
    }

    public static <T> BlockVeinConfiguration m_18974468(Dynamic<T> dynamic) {
        BlockState blockState = dynamic.get("state").map(BlockState::m_49083147).orElse(Blocks.AIR.defaultState());
        int i = dynamic.getInt("start_radius", 0);
        return new BlockVeinConfiguration(blockState, i);
    }
}

