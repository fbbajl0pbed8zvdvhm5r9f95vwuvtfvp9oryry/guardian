package net.minecraft.util.profiler;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.stream.Collectors;
import net.minecraft.class_5950$class_6399;
import net.minecraft.client.util.profiler.SamplingRecorder;

public class MetricSuppliers {
    public static final MetricSuppliers INSTANCE = new MetricSuppliers();
    private final WeakHashMap<MetricSamplerSupplier, Void> samplers = new WeakHashMap<>();

    private MetricSuppliers() {
    }

    public void add(MetricSamplerSupplier supplier) {
        this.samplers.put(supplier, null);
    }

    public List<SamplingRecorder> method_37178() {
        Map<String, List<SamplingRecorder>> map = this.samplers
            .keySet()
            .stream()
            .flatMap(metricSamplerSupplier -> metricSamplerSupplier.getSamplers().stream())
            .collect(Collectors.groupingBy(SamplingRecorder::method_37171));
        return method_37180(map);
    }

    private static List<SamplingRecorder> method_37180(Map<String, List<SamplingRecorder>> map) {
        return map.entrySet().stream().map(entry -> {
            String string = entry.getKey();
            List<SamplingRecorder> list = entry.getValue();
            return list.size() > 1 ? new class_5950$class_6399(string, list) : list.get(0);
        }).collect(Collectors.toList());
    }
}

