package net.minecraft.util.profiler;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Profiler {
    private static final Logger LOGGER = LogManager.getLogger();
    private final List<String> locations = Lists.newArrayList();
    private final List<Long> times = Lists.newArrayList();
    private boolean profiling;
    private String currentLocation = "";
    private final Map<String, Long> timesByLocation = Maps.newHashMap();
    private long lastResetTimeNanos;
    private int lastResetTicks;

    public boolean isProfiling() {
        return this.profiling;
    }

    public void stop() {
        this.profiling = false;
    }

    public long getLastResetTimeNanos() {
        return this.lastResetTimeNanos;
    }

    public int getLastResetTicks() {
        return this.lastResetTicks;
    }

    public void reset(int i) {
        if (!this.profiling) {
            this.profiling = true;
            this.timesByLocation.clear();
            this.currentLocation = "";
            this.locations.clear();
            this.lastResetTicks = i;
            this.lastResetTimeNanos = System.nanoTime();
        }
    }

    public void push(String string) {
        if (this.profiling) {
            if (!this.currentLocation.isEmpty()) {
                this.currentLocation = this.currentLocation + ".";
            }

            this.currentLocation = this.currentLocation + string;
            this.locations.add(this.currentLocation);
            this.times.add(System.nanoTime());
        }
    }

    public void push(Supplier<String> supplier) {
        if (this.profiling) {
            this.push(supplier.get());
        }
    }

    public void pop() {
        if (this.profiling) {
            long l = System.nanoTime();
            long m = this.times.remove(this.times.size() - 1);
            this.locations.remove(this.locations.size() - 1);
            long n = l - m;
            if (this.timesByLocation.containsKey(this.currentLocation)) {
                this.timesByLocation.put(this.currentLocation, this.timesByLocation.get(this.currentLocation) + n);
            } else {
                this.timesByLocation.put(this.currentLocation, n);
            }

            if (n > 100000000L) {
                LOGGER.warn("Something's taking too long! '{}' took aprox {} ms", this.currentLocation, n / 1000000.0);
            }

            this.currentLocation = this.locations.isEmpty() ? "" : this.locations.get(this.locations.size() - 1);
        }
    }

    public List<Profiler.Result> getResults(String string) {
        if (!this.profiling) {
            return Collections.emptyList();
        }

        String string2 = string;
        long l = this.timesByLocation.containsKey("root") ? this.timesByLocation.get("root") : 0L;
        long m = this.timesByLocation.containsKey(string) ? this.timesByLocation.get(string) : -1L;
        List<Profiler.Result> list = Lists.newArrayList();
        if (!string.isEmpty()) {
            string = string + ".";
        }

        long n = 0L;

        for (String string3 : this.timesByLocation.keySet()) {
            if (string3.length() > string.length() && string3.startsWith(string) && string3.indexOf(".", string.length() + 1) < 0) {
                n += this.timesByLocation.get(string3);
            }
        }

        float f = (float)n;
        if (n < m) {
            n = m;
        }

        if (l < n) {
            l = n;
        }

        for (String string4 : this.timesByLocation.keySet()) {
            if (string4.length() > string.length() && string4.startsWith(string) && string4.indexOf(".", string.length() + 1) < 0) {
                long o = this.timesByLocation.get(string4);
                double d = o * 100.0 / n;
                double e = o * 100.0 / l;
                String string5 = string4.substring(string.length());
                list.add(new Profiler.Result(string5, d, e));
            }
        }

        for (String string6 : this.timesByLocation.keySet()) {
            this.timesByLocation.put(string6, this.timesByLocation.get(string6) * 999L / 1000L);
        }

        if ((float)n > f) {
            list.add(new Profiler.Result("unspecified", ((float)n - f) * 100.0 / n, ((float)n - f) * 100.0 / l));
        }

        Collections.sort(list);
        list.add(0, new Profiler.Result(string2, 100.0, n * 100.0 / l));
        return list;
    }

    public void swap(String string) {
        this.pop();
        this.push(string);
    }

    @Environment(EnvType.CLIENT)
    public void swap(Supplier<String> supplier) {
        this.pop();
        this.push(supplier);
    }

    public String getCurrentLocation() {
        return this.locations.isEmpty() ? "[UNKNOWN]" : this.locations.get(this.locations.size() - 1);
    }

    public static final class Result implements Comparable<Profiler.Result> {
        public double percentageOfParent;
        public double percentageOfTotal;
        public String location;

        public Result(String string, double d, double e) {
            this.location = string;
            this.percentageOfParent = d;
            this.percentageOfTotal = e;
        }

        public int compareTo(Profiler.Result result) {
            if (result.percentageOfParent < this.percentageOfParent) {
                return -1;
            } else {
                return result.percentageOfParent > this.percentageOfParent ? 1 : result.location.compareTo(this.location);
            }
        }

        @Environment(EnvType.CLIENT)
        public int getColor() {
            return (this.location.hashCode() & 11184810) + 4473924;
        }
    }
}

