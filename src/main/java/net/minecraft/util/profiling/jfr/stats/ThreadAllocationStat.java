package net.minecraft.util.profiling.jfr.stats;

import com.google.common.base.MoreObjects;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordedThread;

public record ThreadAllocationStat(Instant timestamp, String threadName, long totalBytes) {
    private static final String UNKNOWN_THREAD = "unknown";

    public ThreadAllocationStat(Instant instant, String string, long l) {
        this.timestamp = instant;
        this.threadName = string;
        this.totalBytes = l;
    }

    public static ThreadAllocationStat from(RecordedEvent recordedEvent) {
        RecordedThread recordedThread = recordedEvent.getThread("thread");
        String string = recordedThread == null ? "unknown" : (String)MoreObjects.firstNonNull(recordedThread.getJavaName(), "unknown");
        return new ThreadAllocationStat(recordedEvent.getStartTime(), string, recordedEvent.getLong("allocated"));
    }

    public static Summary summary(List<ThreadAllocationStat> list) {
        Map<String, Double> map = new TreeMap();
        Map<String, List<ThreadAllocationStat>> map2 = (Map)list.stream().collect(Collectors.groupingBy((threadAllocationStat) -> {
            return threadAllocationStat.threadName;
        }));
        map2.forEach((string, listx) -> {
            if (listx.size() >= 2) {
                ThreadAllocationStat threadAllocationStat = (ThreadAllocationStat)listx.get(0);
                ThreadAllocationStat threadAllocationStat2 = (ThreadAllocationStat)listx.get(listx.size() - 1);
                long l = Duration.between(threadAllocationStat.timestamp, threadAllocationStat2.timestamp).getSeconds();
                long m = threadAllocationStat2.totalBytes - threadAllocationStat.totalBytes;
                map.put(string, (double)m / (double)l);
            }
        });
        return new Summary(map);
    }

    public Instant timestamp() {
        return this.timestamp;
    }

    public String threadName() {
        return this.threadName;
    }

    public long totalBytes() {
        return this.totalBytes;
    }

    public static record Summary(Map<String, Double> allocationsPerSecondByThread) {
        public Summary(Map<String, Double> map) {
            this.allocationsPerSecondByThread = map;
        }

        public Map<String, Double> allocationsPerSecondByThread() {
            return this.allocationsPerSecondByThread;
        }
    }
}

