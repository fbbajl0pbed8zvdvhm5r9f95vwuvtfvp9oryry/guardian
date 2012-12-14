package net.minecraft.util.crash.provider.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public class LaunchedVersionProvider implements Callable {
    public LaunchedVersionProvider(Minecraft var1) {
        this.field_5045 = var1;
    }

    public String call() {
        return this.field_5045.currentScreen.getClass().getCanonicalName();
    }
}

