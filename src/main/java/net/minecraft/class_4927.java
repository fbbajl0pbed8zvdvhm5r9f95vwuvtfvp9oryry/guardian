package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.server.MinecraftServer;

public class class_4927 implements Callable {
    public class_4927(MinecraftServer var1) {
        this.field_2703 = var1;
    }

    public String call() {
        return this.field_2703.profiler.enabled ? this.field_2703.profiler.getCurrentLocation() : "N/A (disabled)";
    }
}

