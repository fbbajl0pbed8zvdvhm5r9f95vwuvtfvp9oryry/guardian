package net.minecraft.util.profiling;

import java.time.Duration;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GameProfiler implements ProfilerFiller {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final long MAXIMUM_TICK_TIME_NANOS = Duration.ofMillis(300L).toNanos();
    private final IntSupplier getTickTime;
    private final ProfilerImpl continuous = new ProfilerImpl();
    private final ProfilerImpl perTick = new ProfilerImpl();

    public GameProfiler(IntSupplier intSupplier) {
        this.getTickTime = intSupplier;
    }

    public Profiler continuous() {
        return this.continuous;
    }

    public void startTick() {
        this.continuous.collector.startTick();
        this.perTick.collector.startTick();
    }

    public void endTick() {
        this.continuous.collector.endTick();
        this.perTick.collector.endTick();
    }

    public void push(String string) {
        this.continuous.collector.push(string);
        this.perTick.collector.push(string);
    }

    public void push(Supplier<String> supplier) {
        this.continuous.collector.push(supplier);
        this.perTick.collector.push(supplier);
    }

    public void pop() {
        this.continuous.collector.pop();
        this.perTick.collector.pop();
    }

    public void popPush(String string) {
        this.continuous.collector.popPush(string);
        this.perTick.collector.popPush(string);
    }

    @Environment(EnvType.CLIENT)
    public void popPush(Supplier<String> supplier) {
        this.continuous.collector.popPush(supplier);
        this.perTick.collector.popPush(supplier);
    }

    public void incrementCounter(String string) {
        this.continuous.collector.incrementCounter(string);
        this.perTick.collector.incrementCounter(string);
    }

    public void incrementCounter(Supplier<String> supplier) {
        this.continuous.collector.incrementCounter(supplier);
        this.perTick.collector.incrementCounter(supplier);
    }

    class ProfilerImpl implements Profiler {
        protected ProfileCollector collector;

        private ProfilerImpl() {
            this.collector = InactiveProfiler.INACTIVE;
        }

        public boolean isEnabled() {
            return this.collector != InactiveProfiler.INACTIVE;
        }

        public ProfileResults disable() {
            ProfileResults profileResults = this.collector.getResults();
            this.collector = InactiveProfiler.INACTIVE;
            return profileResults;
        }

        @Environment(EnvType.CLIENT)
        public ProfileResults getResults() {
            return this.collector.getResults();
        }

        public void enable() {
            if (this.collector == InactiveProfiler.INACTIVE) {
                this.collector = new ActiveProfiler(Util.getNanos(), GameProfiler.this.getTickTime, true);
            }

        }
    }

    public interface Profiler {
        boolean isEnabled();

        ProfileResults disable();

        @Environment(EnvType.CLIENT)
        ProfileResults getResults();

        void enable();
    }
}

