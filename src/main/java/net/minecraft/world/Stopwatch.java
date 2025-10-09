package net.minecraft.world;

public record Stopwatch(long creationTime, long accumulatedElapsedTime) {
    public Stopwatch(long l) {
        this(l, 0L);
    }

    public long elapsedTime(long l) {
        long m = l - this.creationTime;
        return this.accumulatedElapsedTime + m;
    }

    public double elapsedSeconds(long l) {
        return this.elapsedTime(l) / 1000.0;
    }
}

