package net.minecraft.nbt;

public class NbtReadLimiter {
    public static final NbtReadLimiter UNLIMITED = new NbtReadLimiter(0L) {
        @Override
        public void read(long l) {
        }
    };
    private final long limit;
    private long bytesRead;

    public NbtReadLimiter(long l) {
        this.limit = l;
    }

    public void read(long l) {
        this.bytesRead += l / 8L;
        if (this.bytesRead > this.limit) {
            throw new RuntimeException(
                "Tried to read NBT tag that was too big; tried to allocate: " + this.bytesRead + "bytes where max allowed: " + this.limit
            );
        }
    }
}

