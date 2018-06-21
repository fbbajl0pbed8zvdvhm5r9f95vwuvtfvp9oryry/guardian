package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class KelpBlock extends Block implements LiquidBlockContainer {
    public static final IntegerProperty AGE = net.minecraft.state.property.Properties.AGE_25;
    protected static final VoxelShape SHAPE = Block.block(0.0, 0.0, 0.0, 16.0, 9.0, 16.0);

    protected KelpBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0));
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.getPlacementState(blockPlaceContext.getWorld());
    }

    public BlockState getPlacementState(WorldAccess worldAccess) {
        return this.defaultState().set(AGE, worldAccess.getRandom().nextInt(25));
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return Fluids.WATER.asSource(false);
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!blockState.canSurvive(world, blockPos)) {
            world.breakBlock(blockPos, true);
        } else {
            BlockPos blockPos2 = blockPos.up();
            BlockState blockState2 = world.getBlockState(blockPos2);
            if (blockState2.getBlock() == Blocks.WATER && blockState.get(AGE) < 25 && random.nextDouble() < 0.14) {
                world.setBlockState(blockPos2, this.defaultState().next(AGE));
            }
        }
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        FluidState fluidState = worldView.getFluidState(blockPos);
        return this.m_96308059(worldView, blockPos) && fluidState.getFluid().is(FluidTags.WATER) && fluidState.getLevel() == 8;
    }

    private boolean m_96308059(WorldView worldView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        BlockState blockState = worldView.getBlockState(blockPos2);
        Block block = blockState.getBlock();
        return block == Blocks.MAGMA
            ? false
            : block == this || block == Blocks.KELP_PLANT || Block.isFaceFull(blockState.getCollisionShape(worldView, blockPos2), Direction.UP);
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (!blockState.canSurvive(worldAccess, blockPos)) {
            if (direction == Direction.DOWN) {
                return Blocks.AIR.defaultState();
            }

            worldAccess.getBlockTicks().scheduleTick(blockPos, this, 1);
        }

        if (direction == Direction.UP && blockState2.getBlock() == this) {
            return Blocks.KELP_PLANT.defaultState();
        }

        worldAccess.getFluidTicks().scheduleTick(blockPos, Fluids.WATER, Fluids.WATER.getTickRate(worldAccess));
        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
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

