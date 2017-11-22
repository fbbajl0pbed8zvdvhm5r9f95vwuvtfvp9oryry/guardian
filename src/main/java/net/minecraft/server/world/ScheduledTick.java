package net.minecraft.server.world;

import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;

public class ScheduledTick implements Comparable<ScheduledTick> {
    private static long idCounter;
    private final Block block;
    public final BlockPos pos;
    public final long time;
    public final int priority;
    private final long id;

    public ScheduledTick(BlockPos blockPos, Block block) {
        this(blockPos, block, 0L, 0);
    }

    public ScheduledTick(BlockPos blockPos, Block block, long l, int i) {
        this.id = idCounter++;
        this.pos = blockPos.immutable();
        this.block = block;
        this.time = l;
        this.priority = i;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof ScheduledTick)) {
            return false;
        }

        ScheduledTick scheduledTick = (ScheduledTick)object;
        return this.pos.equals(scheduledTick.pos) && Block.areEqual(this.block, scheduledTick.block);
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
        } else if (this.priority != scheduledTick.priority) {
            return this.priority - scheduledTick.priority;
        } else if (this.id < scheduledTick.id) {
            return -1;
        } else {
            return this.id > scheduledTick.id ? 1 : 0;
        }
    }

    @Override
    public String toString() {
        return Block.REGISTRY.getKey(this.block) + ": " + this.pos + ", " + this.time + ", " + this.priority + ", " + this.id;
    }

    public Block getBlock() {
        return this.block;
    }
}

