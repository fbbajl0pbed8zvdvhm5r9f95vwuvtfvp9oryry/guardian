package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class RedstoneLampBlock extends Block {
    public static final BooleanProperty LIT = RedstoneTorchBlock.LIT;

    public RedstoneLampBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.defaultState().set(LIT, false));
    }

    @Override
    public int getLight(BlockState blockState) {
        return blockState.get(LIT) ? super.getLight(blockState) : 0;
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        super.onAdded(blockState, world, blockPos, blockState2, bl);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(LIT, blockPlaceContext.getWorld().hasNeighborSignal(blockPlaceContext.getPos()));
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2, boolean bl) {
        if (!world.isClient) {
            boolean bl2 = blockState.get(LIT);
            if (bl2 != world.hasNeighborSignal(blockPos)) {
                if (bl2) {
                    world.getBlockTicks().scheduleTick(blockPos, this, 4);
                } else {
                    world.setBlockState(blockPos, blockState.m_70434050(LIT), 2);
                }
            }
        }
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!world.isClient) {
            if (blockState.get(LIT) && !world.hasNeighborSignal(blockPos)) {
                world.setBlockState(blockPos, blockState.m_70434050(LIT), 2);
            }
        }
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }
}

