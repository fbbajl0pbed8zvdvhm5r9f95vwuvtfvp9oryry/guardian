package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Half;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class TallSeaGrassBlock extends DoublePlantBlock implements LiquidBlockContainer {
    public static final EnumProperty<Half> HALF = DoublePlantBlock.HALF;
    protected static final VoxelShape SHAPE = Block.block(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);

    public TallSeaGrassBlock(Block block, Block.Properties properties) {
        super(block, properties);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    protected boolean canBePlacedOn(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return Block.isFaceFull(blockState.getCollisionShape(blockView, blockPos), Direction.UP) && blockState.getBlock() != Blocks.MAGMA;
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.AIR;
    }

    @Override
    public ItemStack getPickItem(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Blocks.SEA_GRASS);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = super.getPlacementState(blockPlaceContext);
        if (blockState != null) {
            FluidState fluidState = blockPlaceContext.getWorld().getFluidState(blockPlaceContext.getPos().up());
            if (fluidState.is(FluidTags.WATER) && fluidState.getLevel() == 8) {
                return blockState;
            }
        }

        return null;
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        if (blockState.get(HALF) == Half.UPPER) {
            BlockState blockState2 = worldView.getBlockState(blockPos.down());
            return blockState2.getBlock() == this && blockState2.get(HALF) == Half.LOWER;
        } else {
            FluidState fluidState = worldView.getFluidState(blockPos);
            return super.canBePlaced(blockState, worldView, blockPos) && fluidState.is(FluidTags.WATER) && fluidState.getLevel() == 8;
        }
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return Fluids.WATER.asSource(false);
    }

    @Override
    public boolean canPlaceLiquid(BlockView blockView, BlockPos blockPos, BlockState blockState, Fluid fluid) {
        return false;
    }

    @Override
    public boolean placeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        return false;
    }

    @Override
    public int getOpacity(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return Blocks.WATER.defaultState().getOpacity(blockView, blockPos);
    }
}

