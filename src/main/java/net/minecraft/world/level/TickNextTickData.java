package net.minecraft.world.level;

import java.util.Comparator;
import net.minecraft.core.BlockPos;

public class TickNextTickData<T> {
    private static long counter;
    private final T type;
    public final BlockPos pos;
    public final long triggerTick;
    public final TickPriority priority;
    private final long c;

    public TickNextTickData(BlockPos pos, T type) {
        this(pos, type, 0L, TickPriority.NORMAL);
    }

    public TickNextTickData(BlockPos pos, T type, long triggerTick, TickPriority priority) {
        this.c = counter++;
        this.pos = pos.immutable();
        this.type = type;
        this.triggerTick = triggerTick;
        this.priority = priority;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof TickNextTickData)) {
            return false;
        }

        TickNextTickData<?> tickNextTickData = (TickNextTickData<?>)other;
        return this.pos.equals(tickNextTickData.pos) && this.type == tickNextTickData.type;
    }

    @Override
    public int hashCode() {
        return this.pos.hashCode();
    }

    public static <T> Comparator<TickNextTickData<T>> createTimeComparator() {
        return Comparator.<TickNextTickData<T>>comparingLong(tickNextTickData -> tickNextTickData.triggerTick)
            .thenComparing(tickNextTickData -> tickNextTickData.priority)
            .thenComparingLong(tickNextTickData -> tickNextTickData.c);
    }

    @Override
    public String toString() {
        return this.type + ": " + this.pos + ", " + this.triggerTick + ", " + this.priority + ", " + this.c;
    }

    public T getType() {
        return this.type;
    }
}

