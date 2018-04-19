package net.minecraft.server.world.tick;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.tick.TickPriority;

public class ScheduledTick<T> implements Comparable<ScheduledTick<T>> {
    private static long idCounter;
    private final T type;
    public final BlockPos pos;
    public final long time;
    public final TickPriority priority;
    private final long id;

    public ScheduledTick(BlockPos blockPos, T object) {
        this(blockPos, object, 0L, TickPriority.NORMAL);
    }

    public ScheduledTick(BlockPos blockPos, T object, long l, TickPriority tickPriority) {
        this.id = idCounter++;
        this.pos = blockPos.immutable();
        this.type = object;
        this.time = l;
        this.priority = tickPriority;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof ScheduledTick)) {
            return false;
        }

        ScheduledTick scheduledTick = (ScheduledTick)object;
        return this.pos.equals(scheduledTick.pos) && this.type == scheduledTick.type;
    }

    @Override
    public int hashCode() {
        return this.pos.hashCode();
    }

    public int compareTo(ScheduledTick scheduledTick) {
        if (this.time < scheduledTick.time) {
            return -1;
        } else if (this.time > scheduledTick.time) {
            return 1;
        } else if (this.priority.ordinal() < scheduledTick.priority.ordinal()) {
            return -1;
        } else if (this.priority.ordinal() > scheduledTick.priority.ordinal()) {
            return 1;
        } else if (this.id < scheduledTick.id) {
            return -1;
        } else {
            return this.id > scheduledTick.id ? 1 : 0;
        }
    }

    @Override
    public String toString() {
        return this.type + ": " + this.pos + ", " + this.time + ", " + this.priority + ", " + this.id;
    }

    public T getType() {
        return this.type;
    }
}

