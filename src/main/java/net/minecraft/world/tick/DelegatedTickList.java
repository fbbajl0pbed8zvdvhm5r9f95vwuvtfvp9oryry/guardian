package net.minecraft.world.tick;

import java.util.function.Function;
import net.minecraft.util.math.BlockPos;

public class DelegatedTickList<T> implements TickList<T> {
    private final Function<BlockPos, TickList<T>> delegates;

    public DelegatedTickList(Function<BlockPos, TickList<T>> function) {
        this.delegates = function;
    }

    @Override
    public boolean hasScheduledTick(BlockPos blockPos, T object) {
        return this.delegates.apply(blockPos).hasScheduledTick(blockPos, object);
    }

    @Override
    public void scheduleTick(BlockPos blockPos, T object, int i, TickPriority tickPriority) {
        this.delegates.apply(blockPos).scheduleTick(blockPos, object, i, tickPriority);
    }

    @Override
    public boolean willTickThisTick(BlockPos blockPos, T object) {
        return false;
    }
}

