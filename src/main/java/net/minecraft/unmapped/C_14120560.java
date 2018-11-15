package net.minecraft.unmapped;

import java.util.function.Predicate;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.HeightMap;

public interface C_14120560 {
    boolean m_75931367(BlockPos blockPos, Predicate<BlockState> predicate);

    BlockPos getHeight(HeightMap.Type type, BlockPos blockPos);
}

