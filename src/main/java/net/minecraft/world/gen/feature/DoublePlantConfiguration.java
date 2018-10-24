package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class DoublePlantConfiguration implements Configuration {
    public final BlockState plant;

    public DoublePlantConfiguration(BlockState blockState) {
        this.plant = blockState;
    }

    public static <T> DoublePlantConfiguration m_99798422(Dynamic<T> dynamic) {
        BlockState blockState = dynamic.get("state").map(BlockState::m_49083147).orElse(Blocks.AIR.defaultState());
        return new DoublePlantConfiguration(blockState);
    }
}

