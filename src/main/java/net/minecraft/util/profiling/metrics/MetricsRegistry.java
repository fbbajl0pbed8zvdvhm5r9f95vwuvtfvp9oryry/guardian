package net.minecraft.util.profiling.metrics;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import java.util.stream.Collectors;
import javax.annotation.Nullable;

public class MetricsRegistry {
    public static final MetricsRegistry INSTANCE = new MetricsRegistry();
    private final WeakHashMap<ProfilerMeasured, Void> measuredInstances = new WeakHashMap();

    private MetricsRegistry() {
    }

    public void add(ProfilerMeasured profilerMeasured) {
        this.measuredInstances.put(profilerMeasured, (Object)null);
    }

    public List<MetricSampler> getRegisteredSamplers() {
        Map<String, List<MetricSampler>> map = (Map)this.measuredInstances.keySet().stream().flatMap((profilerMeasured) -> {
            return profilerMeasured.profiledMetrics().stream();
        }).collect(Collectors.groupingBy(MetricSampler::getName));
        return aggregateDuplicates(map);
    }

    private static List<MetricSampler> aggregateDuplicates(Map<String, List<MetricSampler>> map) {
        return (List)map.entrySet().stream().map((entry) -> {
            String string = (String)entry.getKey();
            List<MetricSampler> list = (List)entry.getValue();
            return (MetricSampler)(list.size() > 1 ? new AggregatedMetricSampler(string, list) : (MetricSampler)list.get(0));
        }).collect(Collectors.toList());
    }

    static class AggregatedMetricSampler extends MetricSampler {
        private final List<MetricSampler> delegates;

        AggregatedMetricSampler(String string, List<MetricSampler> list) {
            super(string, ((MetricSampler)list.get(0)).getCategory(), () -> {
                return averageValueFromDelegates(list);
            }, () -> {
                beforeTick(list);
            }, thresholdTest(list));
            this.delegates = list;
        }

        private static MetricSampler.ThresholdTest thresholdTest(List<MetricSampler> list) {
            return (d) -> {
                return list.stream().anyMatch((metricSampler) -> {
                    return metricSampler.thresholdTest != null ? metricSampler.thresholdTest.test(d) : false;
                });
            };
        }

        private static void beforeTick(List<MetricSampler> list) {
            Iterator var1 = list.iterator();

            while(var1.hasNext()) {
                MetricSampler metricSampler = (MetricSampler)var1.next();
                metricSampler.onStartTick();
            }

        }

        private static double averageValueFromDelegates(List<MetricSampler> list) {
            double d = 0.0;

            MetricSampler metricSampler;
            for(Iterator var3 = list.iterator(); var3.hasNext(); d += metricSampler.getSampler().getAsDouble()) {
                metricSampler = (MetricSampler)var3.next();
            }

            return d / (double)list.size();
        }

        public boolean equals(@Nullable Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                if (!super.equals(object)) {
                    return false;
                } else {
                    AggregatedMetricSampler aggregatedMetricSampler = (AggregatedMetricSampler)object;
                    return this.delegates.equals(aggregatedMetricSampler.delegates);
                }
            } else {
                return false;
            }
        }

        public int hashCode() {
            return Objects.hash(new Object[]{super.hashCode(), this.delegates});
        }
    }
}

