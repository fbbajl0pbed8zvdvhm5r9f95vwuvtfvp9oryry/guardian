package net.minecraft.world.level;

import net.minecraft.core.BlockPos;

public interface TickList<T> {
    boolean hasScheduledTick(BlockPos pos, T item);

    default void scheduleTick(BlockPos pos, T item, int scheduledTime) {
        this.scheduleTick(pos, item, scheduledTime, TickPriority.NORMAL);
    }

    void scheduleTick(BlockPos pos, T object, int scheduledTime, TickPriority priority);

    /**
     * Checks if this position/item is scheduled to be updated this tick
     */
    boolean willTickThisTick(BlockPos pos, T object);

    int size();
}

