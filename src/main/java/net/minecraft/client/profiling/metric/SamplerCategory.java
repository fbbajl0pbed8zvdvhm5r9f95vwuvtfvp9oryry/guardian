package net.minecraft.client.profiling.metric;

import com.google.common.collect.ImmutableList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SamplerCategory {
    private final String name;
    private final MetricSampler[] metricSamplers;

    public SamplerCategory(String string, MetricSampler... metricSamplers) {
        this.name = string;
        this.metricSamplers = metricSamplers;
    }

    public SamplerCategory(String string, List<MetricSampler> list) {
        this.name = string;
        this.metricSamplers = (MetricSampler[])list.toArray(new MetricSampler[0]);
    }

    public void onEndTick() {
        MetricSampler[] var1 = this.metricSamplers;
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            MetricSampler metricSampler = var1[var3];
            metricSampler.onEndTick();
        }

    }

    public void onStartTick() {
        MetricSampler[] var1 = this.metricSamplers;
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            MetricSampler metricSampler = var1[var3];
            metricSampler.onStartTick();
        }

    }

    public void onFinished() {
        MetricSampler[] var1 = this.metricSamplers;
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            MetricSampler metricSampler = var1[var3];
            metricSampler.onFinished();
        }

    }

    public String getName() {
        return this.name;
    }

    public List<MetricSampler> getMetricSamplers() {
        return ImmutableList.copyOf((Object[])this.metricSamplers);
    }
}

