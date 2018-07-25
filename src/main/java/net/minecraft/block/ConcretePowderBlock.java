package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.tag.FluidTags;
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
        if (canHardenConcrete(blockState2)) {
            world.setBlockState(blockPos, this.concrete, 3);
        }
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockView blockView = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        return !canHardenConcrete(blockView.getBlockState(blockPos)) && !isNextToLiquid(blockView, blockPos)
            ? super.getPlacementState(blockPlaceContext)
            : this.concrete;
    }

    private static boolean isNextToLiquid(BlockView blockView, BlockPos blockPos) {
        boolean bl = false;
        BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos);

        for (Direction direction : Direction.values()) {
            BlockState blockState = blockView.getBlockState(mutable);
            if (direction != Direction.DOWN || canHardenConcrete(blockState)) {
                mutable.set(blockPos).move(direction);
                blockState = blockView.getBlockState(mutable);
                if (canHardenConcrete(blockState) && !Block.isFaceFull(blockState.getCollisionShape(blockView, blockPos), direction.getOpposite())) {
                    bl = true;
                    break;
                }
            }
        }

        return bl;
    }

    private static boolean canHardenConcrete(BlockState blockState) {
        return blockState.getFluidState().is(FluidTags.WATER);
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return isNextToLiquid(worldAccess, blockPos) ? this.concrete : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }
}

