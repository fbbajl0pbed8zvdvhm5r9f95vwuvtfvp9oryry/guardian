package net.minecraft.world.level;

import java.util.stream.Stream;
import net.minecraft.core.BlockPos;

public class EmptyTickList<T> implements TickList<T> {
    private static final EmptyTickList<Object> INSTANCE = new EmptyTickList();

    public static <T> EmptyTickList<T> empty() {
        return INSTANCE;
    }

    public boolean hasScheduledTick(BlockPos blockPos, T object) {
        return false;
    }

    public void scheduleTick(BlockPos blockPos, T object, int i) {
    }

    public void scheduleTick(BlockPos blockPos, T object, int i, TickPriority tickPriority) {
    }

    public boolean willTickThisTick(BlockPos blockPos, T object) {
        return false;
    }

    public void addAll(Stream<TickNextTickData<T>> stream) {
    }
}

