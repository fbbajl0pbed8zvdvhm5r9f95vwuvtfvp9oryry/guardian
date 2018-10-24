package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class BushConfiguration implements Configuration {
    public final BlockState bush;

    public BushConfiguration(BlockState blockState) {
        this.bush = blockState;
    }

    public static <T> BushConfiguration m_24116224(Dynamic<T> dynamic) {
        BlockState blockState = dynamic.get("state").map(BlockState::m_49083147).orElse(Blocks.AIR.defaultState());
        return new BushConfiguration(blockState);
    }
}

