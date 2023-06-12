package net.minecraft.util;

public class FrameTimer {
    public static final int LOGGING_LENGTH = 240;
    /**
     * An array with the last 240 frames
     */
    private final long[] loggedTimes = new long[240];
    /**
     * The last index used when 240 frames have been set
     */
    private int logStart;
    /**
     * A counter
     */
    private int logLength;
    /**
     * The next index to use in the array
     */
    private int logEnd;

    /**
     * Add a frame at the next index in the array frames
     */
    public void logFrameDuration(long runningTime) {
        this.loggedTimes[this.logEnd] = runningTime;
        this.logEnd++;
        if (this.logEnd == 240) {
            this.logEnd = 0;
        }

        if (this.logLength < 240) {
            this.logStart = 0;
            this.logLength++;
        } else {
            this.logStart = this.wrapIndex(this.logEnd + 1);
        }
    }

    public long getAverageDuration(int i) {
        int j = (this.logStart + i) % 240;
        int k = this.logStart;
        long l = 0L;

        while (k != j) {
            l += this.loggedTimes[k];
            k++;
        }

        return l / i;
    }

    public int scaleAverageDurationTo(int i, int scale) {
        return this.scaleSampleTo(this.getAverageDuration(i), scale, 60);
    }

    public int scaleSampleTo(long value, int scale, int divisor) {
        double d = (double)value / (1000000000L / divisor);
        return (int)(d * scale);
    }

    /**
     * Return the last index used when 240 frames have been set
     */
    public int getLogStart() {
        return this.logStart;
    }

    /**
     * Return the index of the next frame in the array
     */
    public int getLogEnd() {
        return this.logEnd;
    }

    /**
     * Change 240 to 0
     */
    public int wrapIndex(int rawIndex) {
        return rawIndex % 240;
    }

    /**
     * Return the array of frames
     */
    public long[] getLog() {
        return this.loggedTimes;
    }
}

