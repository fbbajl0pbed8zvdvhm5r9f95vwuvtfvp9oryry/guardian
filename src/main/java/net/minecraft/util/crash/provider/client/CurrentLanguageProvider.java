package net.minecraft.util.crash.provider.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public class CurrentLanguageProvider implements Callable {
    public CurrentLanguageProvider(Minecraft var1) {
        this.field_914 = var1;
    }

    public String call() {
        return this.field_914.profiler.enabled ? this.field_914.profiler.getCurrentLocation() : "N/A (disabled)";
    }
}

