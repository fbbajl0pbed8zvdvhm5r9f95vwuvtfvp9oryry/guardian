package net.minecraft.util;

import net.minecraft.block.Block;

public class ScheduledTick implements Comparable {
    private static long entries;
    private final Block block;
    public int x;
    public int y;
    public int z;
    public long time;
    public int priority;
    private long id;

    public ScheduledTick(int var1, int var2, int var3, Block var4) {
        this.id = entries++;
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.block = var4;
    }

    @Override
    public boolean equals(Object var1) {
        if (!(var1 instanceof ScheduledTick)) {
            return false;
        }

        ScheduledTick var2 = (ScheduledTick)var1;
        return this.x == var2.x && this.y == var2.y && this.z == var2.z && Block.areBlocksEqual(this.block, var2.block);
    }

    @Override
    public int hashCode() {
        return (this.x * 1024 * 1024 + this.z * 1024 + this.y) * 256;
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
        return Block.getIdByBlock(this.block) + ": (" + this.x + ", " + this.y + ", " + this.z + "), " + this.time + ", " + this.priority + ", " + this.id;
    }

    public Block getBlock() {
        return this.block;
    }
}

