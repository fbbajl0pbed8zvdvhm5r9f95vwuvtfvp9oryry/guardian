package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class FrameTimeLogger {
    private final long[] frameTimes = new long[240];
    private int startTime;
    private int length;
    private int endTime;

    public void log(long var1) {
        this.frameTimes[this.endTime] = var1;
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

    public int scaleFrameTime(long var1, int var3) {
        double var4 = var1 / 1.6666666E7;
        return (int)(var4 * var3);
    }

    public int getStartTime() {
        return this.startTime;
    }

    public int getEndTime() {
        return this.endTime;
    }

    public int wrapIndex(int var1) {
        return var1 % 240;
    }

    public long[] getFrameTimes() {
        return this.frameTimes;
    }
}

