package net.minecraft.util;

import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;

public class ScheduledTick implements Comparable {
    private static long entries;
    private final Block block;
    public final BlockPos pos;
    public long time;
    public int priority;
    private long id;

    public ScheduledTick(BlockPos var1, Block var2) {
        this.id = entries++;
        this.pos = var1;
        this.block = var2;
    }

    @Override
    public boolean equals(Object var1) {
        if (!(var1 instanceof ScheduledTick)) {
            return false;
        }

        ScheduledTick var2 = (ScheduledTick)var1;
        return this.pos.equals(var2.pos) && Block.areBlocksEqual(this.block, var2.block);
    }

    @Override
    public int hashCode() {
        return this.pos.hashCode();
    }

    public ScheduledTick setTime(long var1) {
        this.time = var1;
        return this;
    }

    public void setPriority(int var1) {
        this.priority = var1;
    }

    public int compareTo(ScheduledTick var1) {
        if (this.time < var1.time) {
            return -1;
        } else if (this.time > var1.time) {
            return 1;
        } else if (this.priority != var1.priority) {
            return this.priority - var1.priority;
        } else if (this.id < var1.id) {
            return -1;
        } else {
            return this.id > var1.id ? 1 : 0;
        }
    }

    @Override
    public String toString() {
        return Block.getIdByBlock(this.block) + ": " + this.pos + ", " + this.time + ", " + this.priority + ", " + this.id;
    }

    public Block getBlock() {
        return this.block;
    }
}

