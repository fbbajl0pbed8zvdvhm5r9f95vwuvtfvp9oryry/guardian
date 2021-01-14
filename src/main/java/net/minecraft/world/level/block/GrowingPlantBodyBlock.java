package net.minecraft.world.level.block;

import java.util.Optional;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class GrowingPlantBodyBlock extends GrowingPlantBlock implements BonemealableBlock {
    protected GrowingPlantBodyBlock(BlockBehaviour.Properties properties, Direction direction, VoxelShape voxelShape, boolean bl) {
        super(properties, direction, voxelShape, bl);
    }

    /**
     * Update the provided state given the provided neighbor facing and neighbor state, returning a new state.
     * For example, fences make their connections to the passed in state if possible, and wet concrete powder immediately returns its solidified counterpart.
     * Note that this method should ideally consider only the specific face passed in.
     */
    @Override
    public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        if (facing == this.growthDirection.getOpposite() && !state.canSurvive(level, currentPos)) {
            level.getBlockTicks().scheduleTick(currentPos, this, 1);
        }

        GrowingPlantHeadBlock growingPlantHeadBlock = this.getHeadBlock();
        if (facing == this.growthDirection) {
            Block block = facingState.getBlock();
            if (block != this && block != growingPlantHeadBlock) {
                return growingPlantHeadBlock.getStateForPlacement(level);
            }
        }

        if (this.scheduleFluidTicks) {
            level.getLiquidTicks().scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return new ItemStack(this.getHeadBlock());
    }

    /**
     * Whether this IGrowable can grow
     */
    @Override
    public boolean isValidBonemealTarget(BlockGetter level, BlockPos pos, BlockState state, boolean isClient) {
        Optional<BlockPos> optional = this.getHeadPos(level, pos, state);
        return optional.isPresent() && this.getHeadBlock().canGrowInto(level.getBlockState(optional.get().relative(this.growthDirection)));
    }

    @Override
    public boolean isBonemealSuccess(Level level, Random random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, Random random, BlockPos pos, BlockState state) {
        Optional<BlockPos> optional = this.getHeadPos(level, pos, state);
        if (optional.isPresent()) {
            BlockState blockState = level.getBlockState(optional.get());
            ((GrowingPlantHeadBlock)blockState.getBlock()).performBonemeal(level, random, optional.get(), blockState);
        }
    }

    private Optional<BlockPos> getHeadPos(BlockGetter blockGetter, BlockPos blockPos, BlockState blockState) {
        BlockPos blockPos2 = blockPos;

        Block block;
        do {
            blockPos2 = blockPos2.relative(this.growthDirection);
            block = blockGetter.getBlockState(blockPos2).getBlock();
        } while (block == blockState.getBlock());

        return block == this.getHeadBlock() ? Optional.of(blockPos2) : Optional.empty();
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext useContext) {
        boolean bl = super.canBeReplaced(state, useContext);
        return bl && useContext.getItemInHand().getItem() == this.getHeadBlock().asItem() ? false : bl;
    }

    @Override
    protected Block getBodyBlock() {
        return this;
    }
}

