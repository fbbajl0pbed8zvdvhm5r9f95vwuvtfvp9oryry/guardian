package net.minecraft.util.profiling;

import java.util.function.Supplier;
import net.minecraft.util.profiling.metrics.MetricCategory;

public interface ProfilerFiller {
    String ROOT = "root";

    void startTick();

    void endTick();

    void push(String var1);

    void push(Supplier<String> var1);

    void pop();

    void popPush(String var1);

    void popPush(Supplier<String> var1);

    void markForCharting(MetricCategory var1);

    default void incrementCounter(String string) {
        this.incrementCounter((String)string, 1);
    }

    void incrementCounter(String var1, int var2);

    default void incrementCounter(Supplier<String> supplier) {
        this.incrementCounter((Supplier)supplier, 1);
    }

    void incrementCounter(Supplier<String> var1, int var2);

    static ProfilerFiller tee(final ProfilerFiller profilerFiller, final ProfilerFiller profilerFiller2) {
        if (profilerFiller == InactiveProfiler.INSTANCE) {
            return profilerFiller2;
        } else {
            return profilerFiller2 == InactiveProfiler.INSTANCE ? profilerFiller : new ProfilerFiller() {
                public void startTick() {
                    profilerFiller.startTick();
                    profilerFiller2.startTick();
                }

                public void endTick() {
                    profilerFiller.endTick();
                    profilerFiller2.endTick();
                }

                public void push(String string) {
                    profilerFiller.push(string);
                    profilerFiller2.push(string);
                }

                public void push(Supplier<String> supplier) {
                    profilerFiller.push(supplier);
                    profilerFiller2.push(supplier);
                }

                public void markForCharting(MetricCategory metricCategory) {
                    profilerFiller.markForCharting(metricCategory);
                    profilerFiller2.markForCharting(metricCategory);
                }

                public void pop() {
                    profilerFiller.pop();
                    profilerFiller2.pop();
                }

                public void popPush(String string) {
                    profilerFiller.popPush(string);
                    profilerFiller2.popPush(string);
                }

                public void popPush(Supplier<String> supplier) {
                    profilerFiller.popPush(supplier);
                    profilerFiller2.popPush(supplier);
                }

                public void incrementCounter(String string, int i) {
                    profilerFiller.incrementCounter(string, i);
                    profilerFiller2.incrementCounter(string, i);
                }

                public void incrementCounter(Supplier<String> supplier, int i) {
                    profilerFiller.incrementCounter(supplier, i);
                    profilerFiller2.incrementCounter(supplier, i);
                }
            };
        }
    }
}

