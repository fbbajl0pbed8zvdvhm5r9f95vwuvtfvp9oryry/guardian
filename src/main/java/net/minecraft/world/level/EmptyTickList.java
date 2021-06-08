package net.minecraft.world.level;

import net.minecraft.core.BlockPos;

public class EmptyTickList<T> implements TickList<T> {
    private static final EmptyTickList<Object> INSTANCE = new EmptyTickList<>();

    public static <T> EmptyTickList<T> empty() {
        return (EmptyTickList<T>)INSTANCE;
    }

    @Override
    public boolean hasScheduledTick(BlockPos pos, T item) {
        return false;
    }

    @Override
    public void scheduleTick(BlockPos pos, T item, int scheduledTime) {
    }

    @Override
    public void scheduleTick(BlockPos pos, T item, int scheduledTime, TickPriority priority) {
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

