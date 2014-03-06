package net.minecraft.nbt;

public class NbtReadLimiter {
    public static final NbtReadLimiter UNLIMITED = new NbtReadLimiter__83191630(0L);
    private final long limit;
    private long bytesRead;

    public NbtReadLimiter(long var1) {
        this.limit = var1;
    }

    public void read(long var1) {
        this.bytesRead += var1 / 8L;
        if (this.bytesRead > this.limit) {
            throw new RuntimeException(
                "Tried to read NBT tag that was too big; tried to allocate: " + this.bytesRead + "bytes where max allowed: " + this.limit
            );
        }
    }
}

