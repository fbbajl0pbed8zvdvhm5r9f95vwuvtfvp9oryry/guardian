package net.minecraft.util.profiling;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class InactiveProfiler implements ProfileCollector {
    public static final InactiveProfiler INSTANCE = new InactiveProfiler();

    private InactiveProfiler() {
    }

    @Override
    public void startTick() {
    }

    @Override
    public void endTick() {
    }

    /**
     * Start section
     */
    @Override
    public void push(String name) {
    }

    @Override
    public void push(Supplier<String> nameSupplier) {
    }

    /**
     * End section
     */
    @Override
    public void pop() {
    }

    @Override
    public void popPush(String name) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void popPush(Supplier<String> nameSupplier) {
    }

    @Override
    public void incrementCounter(String entryId) {
    }

    @Override
    public void incrementCounter(Supplier<String> entryIdSupplier) {
    }

    @Override
    public ProfileResults getResults() {
        return EmptyProfileResults.EMPTY;
    }
}

