package net.minecraft.nbt;

import com.google.common.annotations.VisibleForTesting;

public class NbtAccounter {
    public static final NbtAccounter UNLIMITED = new NbtAccounter(0L) {
        @Override
        public void accountBytes(long bytes) {
        }
    };
    private final long quota;
    private long usage;

    public NbtAccounter(long quota) {
        this.quota = quota;
    }

    /**
     * Adds the bytes to the current number of read bytes. If the number of bytes is greater than the stored quota, an exception will occur.
     * @throws RuntimeException if the number of {@code usage} bytes exceed the number of {@code quota} bytes
     */
    public void accountBytes(long bytes) {
        this.usage += bytes;
        if (this.usage > this.quota) {
            throw new RuntimeException("Tried to read NBT tag that was too big; tried to allocate: " + this.usage + "bytes where max allowed: " + this.quota);
        }
    }

    @VisibleForTesting
    public long getUsage() {
        return this.usage;
    }
}

