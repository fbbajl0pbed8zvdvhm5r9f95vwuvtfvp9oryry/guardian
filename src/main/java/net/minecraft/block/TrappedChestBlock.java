package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.TrappedChestBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.resource.Identifier;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TrappedChestBlock extends ChestBlock {
    protected TrappedChestBlock() {
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public BlockEntity createBlockEntity(World world) {
        return new TrappedChestBlockEntity();
    }

    @Override
    protected Stat<Identifier> getChestsOpenedStat() {
        return Stats.CUSTOM.get(Stats.TRAPPED_CHESTS_TRIGGERED);
    }

    @Override
    public boolean isSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return MathHelper.clamp(ChestBlockEntity.getViewerCount(worldView, blockPos), 0, 15);
    }

    @Override
    public int getDirectSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return direction == Direction.UP ? blockState.getSignal(worldView, blockPos, direction) : 0;
    }
}

