package net.minecraft.network;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.util.SampleLogger;

public class BandwidthDebugMonitor {
    private final AtomicInteger bytesReceived = new AtomicInteger();
    private final SampleLogger bandwidthLogger;

    public BandwidthDebugMonitor(SampleLogger bandwithLogger) {
        this.bandwidthLogger = bandwithLogger;
    }

    public void onReceive(int amount) {
        this.bytesReceived.getAndAdd(amount);
    }

    public void tick() {
        this.bandwidthLogger.logSample(this.bytesReceived.getAndSet(0));
    }
}

