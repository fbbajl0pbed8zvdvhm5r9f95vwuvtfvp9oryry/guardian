package net.minecraft.nbt;

import net.minecraft.class_4881;

public class PositionTracker {
    public static final PositionTracker DEFAULT = new class_4881(0L);
    private final long max;
    private long pos;

    public PositionTracker(long var1) {
        this.max = var1;
    }

    public void add(long var1) {
        this.pos += var1 / 8L;
        if (this.pos > this.max) {
            throw new RuntimeException("Tried to read NBT tag that was too big; tried to allocate: " + this.pos + "bytes where max allowed: " + this.max);
        }
    }
}

