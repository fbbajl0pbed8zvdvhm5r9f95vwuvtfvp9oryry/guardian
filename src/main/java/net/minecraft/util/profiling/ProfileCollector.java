package net.minecraft.util.profiling;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface ProfileCollector extends ProfilerFiller {
    void push(String var1);

    void push(Supplier<String> var1);

    void pop();

    void popPush(String var1);

    @Environment(EnvType.CLIENT)
    void popPush(Supplier<String> var1);

    ProfileResults getResults();
}

