package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class StandingSignBlock extends SignBlock {
    public static final IntegerProperty ROTATION = IntegerProperty.of("rotation", 0, 15);

    public StandingSignBlock() {
        this.setDefaultState(this.stateDefinition.any().set(ROTATION, 0));
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (!world.getBlockState(blockPos.down()).getBlock().getMaterial().isSolid()) {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);
        }

        super.neighborChanged(world, blockPos, blockState, block);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(ROTATION, i);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(ROTATION);
    }

    @Override
    public BlockState rotate(BlockState blockState, Block.Rotation rotation) {
        return blockState.getBlock() != this ? blockState : blockState.set(ROTATION, rotation.apply(blockState.get(ROTATION), 16));
    }

    @Override
    public BlockState mirror(BlockState blockState, Block.Mirror mirror) {
        return blockState.getBlock() != this ? blockState : blockState.set(ROTATION, mirror.apply(blockState.get(ROTATION), 16));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, ROTATION);
    }
}

