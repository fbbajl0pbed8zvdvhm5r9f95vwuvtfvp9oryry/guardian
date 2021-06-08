package net.minecraft.server.level;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.TickList;
import net.minecraft.world.level.TickPriority;

public class WorldGenTickList<T> implements TickList<T> {
    private final Function<BlockPos, TickList<T>> index;

    public WorldGenTickList(Function<BlockPos, TickList<T>> function) {
        this.index = function;
    }

    @Override
    public boolean hasScheduledTick(BlockPos pos, T item) {
        return this.index.apply(pos).hasScheduledTick(pos, item);
    }

    @Override
    public void scheduleTick(BlockPos pos, T item, int scheduledTime, TickPriority priority) {
        this.index.apply(pos).scheduleTick(pos, item, scheduledTime, priority);
    }

    /**
     * Checks if this position/item is scheduled to be updated this tick
     */
    @Override
    public boolean willTickThisTick(BlockPos pos, T obj) {
        return false;
    }

    @Override
    public int size() {
        return 0;
    }
}

