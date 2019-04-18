package net.minecraft.world.tick;

import java.util.stream.Stream;
import net.minecraft.server.world.tick.ScheduledTick;
import net.minecraft.util.math.BlockPos;

public class EmptyTickList<T> implements TickList<T> {
    private static final EmptyTickList<Object> INSTANCE = new EmptyTickList<>();

    public static <T> EmptyTickList<T> getInstance() {
        return (EmptyTickList<T>)INSTANCE;
    }

    @Override
    public boolean hasScheduledTick(BlockPos blockPos, T object) {
        return false;
    }

    @Override
    public void scheduleTick(BlockPos blockPos, T object, int i) {
    }

    @Override
    public void scheduleTick(BlockPos blockPos, T object, int i, TickPriority tickPriority) {
    }

    @Override
    public boolean willTickThisTick(BlockPos blockPos, T object) {
        return false;
    }

    @Override
    public void m_27960277(Stream<ScheduledTick<T>> stream) {
    }
}

