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

    public TickNextTickData(BlockPos blockPos, T object) {
        this(blockPos, object, 0L, TickPriority.NORMAL);
    }

    public TickNextTickData(BlockPos blockPos, T object, long l, TickPriority tickPriority) {
        this.c = (long)(counter++);
        this.pos = blockPos.immutable();
        this.type = object;
        this.triggerTick = l;
        this.priority = tickPriority;
    }

    public boolean equals(Object object) {
        boolean var10000;
        if (object instanceof TickNextTickData<?> tickNextTickData) {
            if (this.pos.equals(tickNextTickData.pos) && this.type == tickNextTickData.type) {
                var10000 = true;
                return var10000;
            }
        }

        var10000 = false;
        return var10000;
    }

    public int hashCode() {
        return this.pos.hashCode();
    }

    public static <T> Comparator<TickNextTickData<T>> createTimeComparator() {
        return Comparator.comparingLong((tickNextTickData) -> {
            return tickNextTickData.triggerTick;
        }).thenComparing((tickNextTickData) -> {
            return tickNextTickData.priority;
        }).thenComparingLong((tickNextTickData) -> {
            return tickNextTickData.c;
        });
    }

    public String toString() {
        return this.type + ": " + this.pos + ", " + this.triggerTick + ", " + this.priority + ", " + this.c;
    }

    public T getType() {
        return this.type;
    }
}

