package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemLike;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class CoralBlock extends Block {
    private final Block deadBlock;

    public CoralBlock(Block block, Block.Properties properties) {
        super(properties);
        this.deadBlock = block;
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        if (!this.canSurvive(blockPlaceContext.getWorld(), blockPlaceContext.getPos())) {
            blockPlaceContext.getWorld()
                .getBlockTicks()
                .scheduleTick(blockPlaceContext.getPos(), this, 60 + blockPlaceContext.getWorld().getRandom().nextInt(40));
        }

        return this.defaultState();
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!this.canSurvive(world, blockPos)) {
            world.setBlockState(blockPos, this.deadBlock.defaultState(), 2);
        }
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (blockState2.getFluidState().getFluid() != Fluids.EMPTY && !this.canSurvive(worldAccess, blockPos)) {
            worldAccess.getBlockTicks().scheduleTick(blockPos, this, 60 + worldAccess.getRandom().nextInt(40));
        }

        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    private boolean canSurvive(BlockView blockView, BlockPos blockPos) {
        for (Direction direction : Direction.values()) {
            BlockState blockState = blockView.getBlockState(blockPos.offset(direction));
            if (blockState.getFluidState().getFluid() == Fluids.EMPTY) {
                return true;
            }
        }

        return false;
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return this.deadBlock;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }
}

