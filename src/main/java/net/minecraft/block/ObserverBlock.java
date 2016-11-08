package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class ObserverBlock extends FacingBlock {
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");

    public ObserverBlock() {
        super(Material.STONE);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.SOUTH).set(POWERED, false));
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, POWERED);
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (blockState.get(POWERED)) {
            world.setBlockState(blockPos, blockState.set(POWERED, false), 2);
        } else {
            world.setBlockState(blockPos, blockState.set(POWERED, true), 2);
            world.scheduleTick(blockPos, this, 2);
        }

        this.updateNeighbors(world, blockPos, blockState);
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
    }

    public void neighborStateChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!world.isClient && blockPos.offset(blockState.get(FACING)).equals(blockPos2)) {
            this.update(blockState, world, blockPos);
        }
    }

    private void update(BlockState blockState, World world, BlockPos blockPos) {
        if (!blockState.get(POWERED)) {
            if (!world.hasScheduledTick(blockPos, this)) {
                world.scheduleTick(blockPos, this, 2);
            }
        }
    }

    protected void updateNeighbors(World world, BlockPos blockPos, BlockState blockState) {
        Direction direction = blockState.get(FACING);
        BlockPos blockPos2 = blockPos.offset(direction.getOpposite());
        world.neighborChanged(blockPos2, this, blockPos);
        world.updateNeighborsExcept(blockPos2, this, direction);
    }

    @Override
    public boolean isSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getDirectSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return blockState.getSignal(worldView, blockPos, direction);
    }

    @Override
    public int getSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return blockState.get(POWERED) && blockState.get(FACING) == direction ? 15 : 0;
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        if (!world.isClient) {
            if (blockState.get(POWERED)) {
                this.tick(world, blockPos, blockState, world.random);
            }

            this.update(blockState, world, blockPos);
        }
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        if (blockState.get(POWERED) && world.hasScheduledTick(blockPos, this)) {
            this.updateNeighbors(world, blockPos, blockState.set(POWERED, false));
        }
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(FACING, Direction.nearest(blockPos, livingEntity).getOpposite());
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getId();
        if (blockState.get(POWERED)) {
            i |= 8;
        }

        return i;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(FACING, Direction.byId(i & 7));
    }
}

