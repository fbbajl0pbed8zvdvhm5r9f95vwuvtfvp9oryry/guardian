package net.minecraft.client.profiling;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.profiling.InactiveProfiler;
import net.minecraft.util.profiling.ProfilerFiller;

@Environment(EnvType.CLIENT)
public class InactiveClientMetricsLogger implements ClientMetricsLogger {
    public static final ClientMetricsLogger INSTANCE = new InactiveClientMetricsLogger();

    public void end() {
    }

    public void startTick() {
    }

    public boolean isRecording() {
        return false;
    }

    public ProfilerFiller getProfiler() {
        return InactiveProfiler.INSTANCE;
    }

    public void endTick() {
    }
}

