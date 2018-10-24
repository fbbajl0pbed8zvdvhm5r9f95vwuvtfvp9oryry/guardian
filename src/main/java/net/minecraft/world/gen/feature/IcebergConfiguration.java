package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class IcebergConfiguration implements Configuration {
    public final BlockState ice;

    public IcebergConfiguration(BlockState blockState) {
        this.ice = blockState;
    }

    public static <T> IcebergConfiguration m_32390919(Dynamic<T> dynamic) {
        BlockState blockState = dynamic.get("state").map(BlockState::m_49083147).orElse(Blocks.AIR.defaultState());
        return new IcebergConfiguration(blockState);
    }
}

