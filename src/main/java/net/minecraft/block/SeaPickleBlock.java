package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class SeaPickleBlock extends PlantBlock implements Fertilizable, Bucketable, LiquidBlockContainer {
    public static final IntegerProperty PICKLES = net.minecraft.state.property.Properties.PICKLES;
    public static final BooleanProperty WATERLOGGED = net.minecraft.state.property.Properties.WATERLOGGED;
    protected static final VoxelShape ONE_SHAPE = Block.block(6.0, 0.0, 6.0, 10.0, 6.0, 10.0);
    protected static final VoxelShape TWO_SHAPE = Block.block(3.0, 0.0, 3.0, 13.0, 6.0, 13.0);
    protected static final VoxelShape THREE_SHAPE = Block.block(2.0, 0.0, 2.0, 14.0, 6.0, 14.0);
    protected static final VoxelShape FOUR_SHAPE = Block.block(2.0, 0.0, 2.0, 14.0, 7.0, 14.0);

    protected SeaPickleBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(PICKLES, 1).set(WATERLOGGED, true));
    }

    @Override
    public int getLight(BlockState blockState) {
        return this.isDead(blockState) ? 0 : super.getLight(blockState) + 3 * blockState.get(PICKLES);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos());
        if (blockState.getBlock() == this) {
            return blockState.set(PICKLES, Math.min(4, blockState.get(PICKLES) + 1));
        }

        FluidState fluidState = blockPlaceContext.getWorld().getFluidState(blockPlaceContext.getPos());
        boolean bl = fluidState.is(FluidTags.WATER) && fluidState.getLevel() == 8;
        return super.getPlacementState(blockPlaceContext).set(WATERLOGGED, bl);
    }

    private boolean isDead(BlockState blockState) {
        return !blockState.get(WATERLOGGED);
    }

    @Override
    protected boolean canBePlacedOn(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return !VoxelShapes.m_34236037(blockState.getCollisionShape(blockView, blockPos), Direction.UP).isEmpty();
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        return this.canBePlacedOn(worldView.getBlockState(blockPos2), worldView, blockPos2);
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (!blockState.canSurvive(worldAccess, blockPos)) {
            return Blocks.AIR.defaultState();
        }

        if (blockState.get(WATERLOGGED)) {
            worldAccess.getFluidTicks().scheduleTick(blockPos, Fluids.WATER, Fluids.WATER.getTickRate(worldAccess));
        }

        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public boolean canBeReplaced(BlockState blockState, BlockPlaceContext blockPlaceContext) {
        return blockPlaceContext.getItem().getItem() == this.asItem() && blockState.get(PICKLES) < 4
            ? true
            : super.canBeReplaced(blockState, blockPlaceContext);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        switch (blockState.get(PICKLES)) {
            case 1:
            default:
                return ONE_SHAPE;
            case 2:
                return TWO_SHAPE;
            case 3:
                return THREE_SHAPE;
            case 4:
                return FOUR_SHAPE;
        }
    }

    @Override
    public Fluid takeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        if (blockState.get(WATERLOGGED)) {
            worldAccess.setBlockState(blockPos, blockState.set(WATERLOGGED, false), 3);
            return Fluids.WATER;
        } else {
            return Fluids.EMPTY;
        }
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return blockState.get(WATERLOGGED) ? Fluids.WATER.asSource(false) : super.getFluidState(blockState);
    }

    @Override
    public boolean canPlaceLiquid(BlockView blockView, BlockPos blockPos, BlockState blockState, Fluid fluid) {
        return !blockState.get(WATERLOGGED) && fluid == Fluids.WATER;
    }

    @Override
    public boolean placeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        if (!blockState.get(WATERLOGGED) && fluidState.getFluid() == Fluids.WATER) {
            if (!worldAccess.isClient()) {
                worldAccess.setBlockState(blockPos, blockState.set(WATERLOGGED, true), 3);
                worldAccess.getFluidTicks().scheduleTick(blockPos, fluidState.getFluid(), fluidState.getFluid().getTickRate(worldAccess));
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PICKLES, WATERLOGGED);
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return blockState.get(PICKLES);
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
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        if (!this.isDead(blockState) && world.getBlockState(blockPos.down()).is(BlockTags.CORAL_BLOCKS)) {
            int i = 5;
            int j = 1;
            int k = 2;
            int l = 0;
            int m = blockPos.getX() - 2;
            int n = 0;

            for (int o = 0; o < 5; o++) {
                for (int p = 0; p < j; p++) {
                    int q = 2 + blockPos.getY() - 1;

                    for (int r = q - 2; r < q; r++) {
                        BlockPos blockPos2 = new BlockPos(m + o, r, blockPos.getZ() - n + p);
                        if (blockPos2 != blockPos && random.nextInt(6) == 0 && world.getBlockState(blockPos2).getBlock() == Blocks.WATER) {
                            BlockState blockState2 = world.getBlockState(blockPos2.down());
                            if (blockState2.is(BlockTags.CORAL_BLOCKS)) {
                                world.setBlockState(blockPos2, Blocks.SEA_PICKLE.defaultState().set(PICKLES, random.nextInt(4) + 1), 3);
                            }
                        }
                    }
                }

                if (l < 2) {
                    j += 2;
                    n++;
                } else {
                    j -= 2;
                    n--;
                }

                l++;
            }

            world.setBlockState(blockPos, blockState.set(PICKLES, 4), 2);
        }
    }
}

