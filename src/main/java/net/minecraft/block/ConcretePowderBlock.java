package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class ConcretePowderBlock extends FallingBlock {
    private final BlockState concrete;

    public ConcretePowderBlock(Block block, Block.Properties properties) {
        super(properties);
        this.concrete = block.defaultState();
    }

    @Override
    public void land(World world, BlockPos blockPos, BlockState blockState, BlockState blockState2) {
        if (blockState2.getMaterial().isLiquid()) {
            world.setBlockState(blockPos, this.concrete, 3);
        }
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockView blockView = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        return !blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos()).getMaterial().isLiquid() && !isNextToLiquid(blockView, blockPos)
            ? super.getPlacementState(blockPlaceContext)
            : this.concrete;
    }

    private static boolean isNextToLiquid(BlockView blockView, BlockPos blockPos) {
        boolean bl = false;
        BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos);

        for (Direction direction : Direction.values()) {
            if (direction != Direction.DOWN) {
                mutable.set(blockPos).move(direction);
                if (blockView.getBlockState(mutable).getMaterial().isLiquid()) {
                    bl = true;
                    break;
                }
            }
        }

        return bl;
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return isNextToLiquid(worldAccess, blockPos) ? this.concrete : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }
}

