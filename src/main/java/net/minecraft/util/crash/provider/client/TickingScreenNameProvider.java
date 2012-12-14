package net.minecraft.util.crash.provider.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public class TickingScreenNameProvider implements Callable {
    public TickingScreenNameProvider(Minecraft var1) {
        this.field_5044 = var1;
    }

    public String call() {
        return this.field_5044.currentScreen.getClass().getCanonicalName();
    }
}

