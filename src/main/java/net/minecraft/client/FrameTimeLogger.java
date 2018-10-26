package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class FrameTimeLogger {
    private final long[] frameTimes = new long[240];
    private int startTime;
    private int length;
    private int endTime;

    public void log(long l) {
        this.frameTimes[this.endTime] = l;
        this.endTime++;
        if (this.endTime == 240) {
            this.endTime = 0;
        }

        if (this.length < 240) {
            this.startTime = 0;
            this.length++;
        } else {
            this.startTime = this.wrapIndex(this.endTime + 1);
        }
    }

    @Environment(EnvType.CLIENT)
    public int scaleFrameTime(long l, int i, int j) {
        double d = (double)l / (1000000000L / j);
        return (int)(d * i);
    }

    @Environment(EnvType.CLIENT)
    public int getStartTime() {
        return this.startTime;
    }

    @Environment(EnvType.CLIENT)
    public int getEndTime() {
        return this.endTime;
    }

    public int wrapIndex(int i) {
        return i % 240;
    }

    @Environment(EnvType.CLIENT)
    public long[] getFrameTimes() {
        return this.frameTimes;
    }
}

