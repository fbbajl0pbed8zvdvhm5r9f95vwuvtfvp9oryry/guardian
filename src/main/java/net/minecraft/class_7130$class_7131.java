package net.minecraft;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SculkVeinBlock;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;

class class_7130$class_7131 extends class_7118.class_7119 {
    private final class_7118.class_7123[] field_37635;

    public class_7130$class_7131(SculkVeinBlock var1, class_7118.class_7123... enums) {
        super(var1);
        this.field_37634 = var1;
        this.field_37635 = enums;
    }

    @Override
    public boolean method_41458(BlockView blockView, BlockPos blockPos, BlockPos blockPos2, Direction direction, BlockState blockState) {
        BlockState blockState2 = blockView.getBlockState(blockPos2.offset(direction));
        if (!blockState2.isOf(Blocks.SCULK) && !blockState2.isOf(Blocks.SCULK_CATALYST) && !blockState2.isOf(Blocks.MOVING_PISTON)) {
            if (blockPos.getManhattanDistance(blockPos2) == 2) {
                BlockPos blockPos3 = blockPos.offset(direction.getOpposite());
                if (blockView.getBlockState(blockPos3).isSideSolidFullSquare(blockView, blockPos3, direction)) {
                    return false;
                }
            }

            FluidState fluidState = blockState.getFluidState();
            return !fluidState.isEmpty() && !fluidState.isOf(Fluids.WATER)
                ? false
                : blockState.getMaterial().isReplaceable() || super.method_41458(blockView, blockPos, blockPos2, direction, blockState);
        } else {
            return false;
        }
    }

    @Override
    public class_7118.class_7123[] method_41460() {
        return this.field_37635;
    }

    @Override
    public boolean method_41462(BlockState blockState) {
        return !blockState.isOf(Blocks.SCULK_VEIN);
    }
}

