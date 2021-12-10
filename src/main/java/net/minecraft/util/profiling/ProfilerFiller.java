package net.minecraft.util.profiling;

import java.util.function.Supplier;
import net.minecraft.util.profiling.metrics.MetricCategory;

public interface ProfilerFiller {
    String ROOT = "root";

    void startTick();

    void endTick();

    /**
     * Start section
     */
    void push(String name);

    void push(Supplier<String> nameSupplier);

    /**
     * End section
     */
    void pop();

    void popPush(String name);

    void popPush(Supplier<String> nameSupplier);

    void markForCharting(MetricCategory category);

    default void incrementCounter(String entryId) {
        this.incrementCounter(entryId, 1);
    }

    void incrementCounter(String string, int i);

    default void incrementCounter(Supplier<String> entryIdSupplier) {
        this.incrementCounter(entryIdSupplier, 1);
    }

    void incrementCounter(Supplier<String> supplier, int i);

    static ProfilerFiller tee(final ProfilerFiller profilerFiller, final ProfilerFiller profilerFiller2) {
        if (profilerFiller == InactiveProfiler.INSTANCE) {
            return profilerFiller2;
        } else {
            return profilerFiller2 == InactiveProfiler.INSTANCE ? profilerFiller : new ProfilerFiller() {
                @Override
                public void startTick() {
                    profilerFiller.startTick();
                    profilerFiller2.startTick();
                }

                @Override
                public void endTick() {
                    profilerFiller.endTick();
                    profilerFiller2.endTick();
                }

                /**
                 * Start section
                 */
                @Override
                public void push(String name) {
                    profilerFiller.push(name);
                    profilerFiller2.push(name);
                }

                @Override
                public void push(Supplier<String> nameSupplier) {
                    profilerFiller.push(nameSupplier);
                    profilerFiller2.push(nameSupplier);
                }

                @Override
                public void markForCharting(MetricCategory category) {
                    profilerFiller.markForCharting(category);
                    profilerFiller2.markForCharting(category);
                }

                /**
                 * End section
                 */
                @Override
                public void pop() {
                    profilerFiller.pop();
                    profilerFiller2.pop();
                }

                @Override
                public void popPush(String name) {
                    profilerFiller.popPush(name);
                    profilerFiller2.popPush(name);
                }

                @Override
                public void popPush(Supplier<String> nameSupplier) {
                    profilerFiller.popPush(nameSupplier);
                    profilerFiller2.popPush(nameSupplier);
                }

                @Override
                public void incrementCounter(String string, int i) {
                    profilerFiller.incrementCounter(string, i);
                    profilerFiller2.incrementCounter(string, i);
                }

                @Override
                public void incrementCounter(Supplier<String> supplier, int i) {
                    profilerFiller.incrementCounter(supplier, i);
                    profilerFiller2.incrementCounter(supplier, i);
                }
            };
        }
    }
}

