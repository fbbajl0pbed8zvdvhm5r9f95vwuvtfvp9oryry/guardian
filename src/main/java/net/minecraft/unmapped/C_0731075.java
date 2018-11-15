package net.minecraft.unmapped;

import java.util.function.Predicate;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.HeightMap;

public interface C_0731075 {
    boolean m_6871537(BlockPos blockPos, Predicate<BlockState> predicate);

    BlockPos getHeight(HeightMap.Type type, BlockPos blockPos);
}

