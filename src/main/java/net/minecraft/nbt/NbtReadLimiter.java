package net.minecraft.nbt;

public class NbtReadLimiter {
    public static final NbtReadLimiter UNLIMITED = new NbtReadLimiter__83191630(0);
    private int limit;
    private int bytesRead;

    public NbtReadLimiter(int var1) {
        this.limit = var1;
    }

    public void read(int var1) {
        this.bytesRead += var1 / 8;
        if (this.bytesRead > this.limit) {
            throw new RuntimeException(
                "Tried to read NBT tag that was too big; tried to allocate: " + this.bytesRead + "bytes where max allowed: " + this.limit
            );
        }
    }
}

