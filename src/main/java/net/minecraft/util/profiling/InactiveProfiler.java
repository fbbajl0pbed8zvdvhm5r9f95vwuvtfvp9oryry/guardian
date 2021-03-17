package net.minecraft.util.profiling;

import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class InactiveProfiler implements ProfileCollector {
    public static final InactiveProfiler INSTANCE = new InactiveProfiler();

    private InactiveProfiler() {
    }

    public void startTick() {
    }

    public void endTick() {
    }

    public void push(String string) {
    }

    public void push(Supplier<String> supplier) {
    }

    public void pop() {
    }

    public void popPush(String string) {
    }

    @Environment(EnvType.CLIENT)
    public void popPush(Supplier<String> supplier) {
    }

    public void incrementCounter(String string) {
    }

    public void incrementCounter(Supplier<String> supplier) {
    }

    public ProfileResults getResults() {
        return EmptyProfileResults.EMPTY;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public ActiveProfiler.PathEntry getEntry(String string) {
        return null;
    }
}

