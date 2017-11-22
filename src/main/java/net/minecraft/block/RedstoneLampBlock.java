package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class RedstoneLampBlock extends Block {
    public static final BooleanProperty LIT = RedstoneTorchBlock.LIT;

    public RedstoneLampBlock() {
        super(Material.REDSTONE_LAMP);
        this.setDefaultState(this.defaultState().set(LIT, false));
    }

    @Override
    public int getLight(BlockState blockState) {
        return blockState.get(LIT) ? super.getLight(blockState) : 0;
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        super.onAdded(blockState, world, blockPos, blockState2);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(LIT, blockPlaceContext.getWorld().hasNeighborSignal(blockPlaceContext.getPos()));
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!world.isClient) {
            boolean bl = blockState.get(LIT);
            if (bl != world.hasNeighborSignal(blockPos)) {
                if (bl) {
                    world.scheduleTick(blockPos, this, 4);
                } else {
                    world.setBlockState(blockPos, blockState.next(LIT), 2);
                }
            }
        }
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!world.isClient) {
            if (blockState.get(LIT) && !world.hasNeighborSignal(blockPos)) {
                world.setBlockState(blockPos, blockState.next(LIT), 2);
            }
        }
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, LIT);
    }
}

