package net.minecraft.world;

import net.minecraft.util.TaskPriority;
import net.minecraft.util.math.BlockPos;

public class ScheduledTick<T> implements Comparable<ScheduledTick<?>> {
    private static long idCounter;
    private final T object;
    public final BlockPos pos;
    public final long time;
    public final TaskPriority priority;
    private final long id;

    public ScheduledTick(BlockPos blockPos, T object) {
        this(blockPos, object, 0L, TaskPriority.field_9314);
    }

    public ScheduledTick(BlockPos blockPos, T object, long l, TaskPriority taskPriority) {
        this.id = idCounter++;
        this.pos = blockPos.toImmutable();
        this.object = object;
        this.time = l;
        this.priority = taskPriority;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof ScheduledTick)) {
            return false;
        }

        ScheduledTick<?> scheduledTick = (ScheduledTick<?>)object;
        return this.pos.equals(scheduledTick.pos) && this.object == scheduledTick.object;
    }

    @Override
    public int hashCode() {
        return this.pos.hashCode();
    }

    public int method_8682(ScheduledTick<?> scheduledTick) {
        int i = Long.compare(this.time, scheduledTick.time);
        if (i != 0) {
            return i;
        }

        i = Integer.compare(this.priority.ordinal(), scheduledTick.priority.ordinal());
        return i != 0 ? i : Long.compare(this.id, scheduledTick.id);
    }

    @Override
    public String toString() {
        return this.object + ": " + this.pos + ", " + this.time + ", " + this.priority + ", " + this.id;
    }

    public T getObject() {
        return this.object;
    }
}

