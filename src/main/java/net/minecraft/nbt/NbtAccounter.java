package net.minecraft.nbt;

public class NbtAccounter {
    public static final NbtAccounter UNLIMITED = new NbtAccounter(0L) {
        /**
         * Adds the bits to the current number of read bytes. If the number of bytes is greater than the stored quota, an exception will occur.
         * @throws RuntimeException if the number of {@code usage} bytes exceed the number of {@code quota} bytes
         */
        @Override
        public void accountBits(long bits) {
        }
    };
    private final long quota;
    private long usage;

    public NbtAccounter(long quota) {
        this.quota = quota;
    }

    /**
     * Adds the bits to the current number of read bytes. If the number of bytes is greater than the stored quota, an exception will occur.
     * @throws RuntimeException if the number of {@code usage} bytes exceed the number of {@code quota} bytes
     */
    public void accountBits(long bits) {
        this.usage += bits / 8L;
        if (this.usage > this.quota) {
            throw new RuntimeException("Tried to read NBT tag that was too big; tried to allocate: " + this.usage + "bytes where max allowed: " + this.quota);
        }
    }
}

