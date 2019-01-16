package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Half;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class SeaGrassBlock extends PlantBlock implements Fertilizable, LiquidBlockContainer {
    protected static final VoxelShape SHAPE = Block.block(2.0, 0.0, 2.0, 14.0, 12.0, 14.0);

    protected SeaGrassBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return SHAPE;
    }

    @Override
    protected boolean canBePlacedOn(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return Block.isFaceFull(blockState.getCollisionShape(blockView, blockPos), Direction.UP) && blockState.getBlock() != Blocks.MAGMA;
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        FluidState fluidState = blockPlaceContext.getWorld().getFluidState(blockPlaceContext.getPos());
        return fluidState.is(FluidTags.WATER) && fluidState.getLevel() == 8 ? super.getPlacementState(blockPlaceContext) : null;
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        BlockState blockState3 = super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
        if (!blockState3.isAir()) {
            worldAccess.getFluidTicks().scheduleTick(blockPos, Fluids.WATER, Fluids.WATER.getTickRate(worldAccess));
        }

        return blockState3;
    }

    @Override
    public boolean canGrow(BlockView blockView, BlockPos blockPos, BlockState blockState, boolean bl) {
        return true;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return Fluids.WATER.asSource(false);
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        BlockState blockState2 = Blocks.TALL_SEAGRASS.defaultState();
        BlockState blockState3 = blockState2.set(TallSeaGrassBlock.HALF, Half.UPPER);
        BlockPos blockPos2 = blockPos.up();
        if (world.getBlockState(blockPos2).getBlock() == Blocks.WATER) {
            world.setBlockState(blockPos, blockState2, 2);
            world.setBlockState(blockPos2, blockState3, 2);
        }
    }

    @Override
    public boolean canPlaceLiquid(BlockView blockView, BlockPos blockPos, BlockState blockState, Fluid fluid) {
        return false;
    }

    @Override
    public boolean placeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        return false;
    }
}

