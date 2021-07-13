package net.minecraft.util.profiling.jfr.sample;

import jdk.jfr.consumer.RecordedEvent;

public class CpuLoadSample {
    public final double jvm;
    public final double userJvm;
    public final double system;

    public CpuLoadSample(RecordedEvent event) {
        this.jvm = event.getFloat("jvmSystem");
        this.userJvm = event.getFloat("jvmUser");
        this.system = event.getFloat("machineTotal");
    }
}

