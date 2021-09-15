package net.minecraft.util.profiling.jfr.stats;

import com.mojang.datafixers.util.Pair;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import jdk.jfr.consumer.RecordedEvent;

public record PacketStat(Instant timestamp, String packetName, int bytes) implements TimeStamped {
    public PacketStat(Instant instant, String string, int i) {
        this.timestamp = instant;
        this.packetName = string;
        this.bytes = i;
    }

    public static PacketStat from(RecordedEvent recordedEvent) {
        return new PacketStat(recordedEvent.getStartTime(), recordedEvent.getString("packetName"), recordedEvent.getInt("bytes"));
    }

    public static Summary summary(Duration duration, List<PacketStat> list) {
        IntSummaryStatistics intSummaryStatistics = list.stream().mapToInt((packetStat) -> {
            return packetStat.bytes;
        }).summaryStatistics();
        long l = (long)list.size();
        long m = intSummaryStatistics.getSum();
        List<Pair<String, Long>> list2 = ((Map)list.stream().collect(Collectors.groupingBy((packetStat) -> {
            return packetStat.packetName;
        }, Collectors.summingLong((packetStat) -> {
            return (long)packetStat.bytes;
        })))).entrySet().stream().sorted(Entry.comparingByValue(Comparator.reverseOrder())).limit(5L).map((entry) -> {
            return Pair.of((String)entry.getKey(), (Long)entry.getValue());
        }).toList();
        return new Summary(l, m, list2, duration);
    }

    public Instant getTimestamp() {
        return this.timestamp;
    }

    public Instant timestamp() {
        return this.timestamp;
    }

    public String packetName() {
        return this.packetName;
    }

    public int bytes() {
        return this.bytes;
    }

    public static record Summary(long totalCount, long totalSize, List<Pair<String, Long>> largestSizeContributors, Duration recordingDuration) {
        public Summary(long l, long m, List<Pair<String, Long>> list, Duration duration) {
            this.totalCount = l;
            this.totalSize = m;
            this.largestSizeContributors = list;
            this.recordingDuration = duration;
        }

        public double countsPerSecond() {
            return (double)this.totalCount / (double)this.recordingDuration.getSeconds();
        }

        public double sizePerSecond() {
            return (double)this.totalSize / (double)this.recordingDuration.getSeconds();
        }

        public long totalCount() {
            return this.totalCount;
        }

        public long totalSize() {
            return this.totalSize;
        }

        public List<Pair<String, Long>> largestSizeContributors() {
            return this.largestSizeContributors;
        }

        public Duration recordingDuration() {
            return this.recordingDuration;
        }
    }
}

