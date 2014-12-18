package net.minecraft.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class MetricsData {
    private final long[] samples = new long[240];
    private int startIndex;
    private int sampleCount;
    private int writeIndex;

    public void pushSample(long var1) {
        this.samples[this.writeIndex] = var1;
        this.writeIndex++;
        if (this.writeIndex == 240) {
            this.writeIndex = 0;
        }

        if (this.sampleCount < 240) {
            this.startIndex = 0;
            this.sampleCount++;
        } else {
            this.startIndex = this.wrapIndex(this.writeIndex + 1);
        }
    }

    public int getFps(long var1, int var3) {
        double var4 = var1 / 1.6666666E7;
        return (int)(var4 * var3);
    }

    public int getStartIndex() {
        return this.startIndex;
    }

    public int getCurrentIndex() {
        return this.writeIndex;
    }

    public int wrapIndex(int var1) {
        return var1 % 240;
    }

    public long[] getSamples() {
        return this.samples;
    }
}

