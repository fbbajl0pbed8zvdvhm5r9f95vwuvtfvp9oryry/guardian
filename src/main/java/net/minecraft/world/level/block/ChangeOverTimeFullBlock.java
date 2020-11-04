package net.minecraft.world.level.block;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class ChangeOverTimeFullBlock extends Block implements ChangeOverTimeBlock {
    private final Block changeTo;

    protected ChangeOverTimeFullBlock(BlockBehaviour.Properties properties, Block block) {
        super(properties);
        this.changeTo = block;
    }

    public void onPlace(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        super.onPlace(blockState, level, blockPos, blockState2, bl);
        this.scheduleChange(level, this, blockPos);
    }

    public void tick(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, Random random) {
        super.tick(blockState, serverLevel, blockPos, random);
        this.change(serverLevel, serverLevel.getBlockState(blockPos), blockPos);
    }

    public BlockState getChangeTo(BlockState blockState) {
        return this.changeTo.defaultBlockState();
    }
}

