package net.minecraft.util.profiling.jfr.stats;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.util.profiling.jfr.Percentiles;

public record TimedStatSummary<T extends TimedStat>(T fastest, T slowest, @Nullable T secondSlowest, int count, Map<Integer, Double> percentilesNanos, Duration totalDuration) {
    public TimedStatSummary(T timedStat, T timedStat2, @Nullable T timedStat3, int i, Map<Integer, Double> map, Duration duration) {
        this.fastest = timedStat;
        this.slowest = timedStat2;
        this.secondSlowest = timedStat3;
        this.count = i;
        this.percentilesNanos = map;
        this.totalDuration = duration;
    }

    public static <T extends TimedStat> TimedStatSummary<T> summary(List<T> list) {
        if (list.isEmpty()) {
            throw new IllegalArgumentException("No values");
        } else {
            List<T> list2 = list.stream().sorted(Comparator.comparing(TimedStat::duration)).toList();
            Duration duration = (Duration)list2.stream().map(TimedStat::duration).reduce(Duration::plus).orElse(Duration.ZERO);
            T timedStat = (TimedStat)list2.get(0);
            T timedStat2 = (TimedStat)list2.get(list2.size() - 1);
            T timedStat3 = list2.size() > 1 ? (TimedStat)list2.get(list2.size() - 2) : null;
            int i = list2.size();
            Map<Integer, Double> map = Percentiles.evaluate(list2.stream().mapToLong((timedStatx) -> {
                return timedStatx.duration().toNanos();
            }).toArray());
            return new TimedStatSummary(timedStat, timedStat2, timedStat3, i, map, duration);
        }
    }

    public T fastest() {
        return this.fastest;
    }

    public T slowest() {
        return this.slowest;
    }

    @Nullable
    public T secondSlowest() {
        return this.secondSlowest;
    }

    public int count() {
        return this.count;
    }

    public Map<Integer, Double> percentilesNanos() {
        return this.percentilesNanos;
    }

    public Duration totalDuration() {
        return this.totalDuration;
    }
}

