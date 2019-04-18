package net.minecraft.world.tick;

import java.util.stream.Stream;
import net.minecraft.server.world.tick.ScheduledTick;
import net.minecraft.util.math.BlockPos;

public interface TickList<T> {
    boolean hasScheduledTick(BlockPos blockPos, T object);

    default void scheduleTick(BlockPos blockPos, T object, int i) {
        this.scheduleTick(blockPos, object, i, TickPriority.NORMAL);
    }

    void scheduleTick(BlockPos blockPos, T object, int i, TickPriority tickPriority);

    boolean willTickThisTick(BlockPos blockPos, T object);

    void m_27960277(Stream<ScheduledTick<T>> stream);
}

