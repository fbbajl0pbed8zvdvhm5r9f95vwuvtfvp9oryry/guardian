package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

public class DoubleStoneSlabBlock extends StoneSlabBlock {
    @Override
    public boolean isDouble() {
        return true;
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.SOLID;
    }
}

