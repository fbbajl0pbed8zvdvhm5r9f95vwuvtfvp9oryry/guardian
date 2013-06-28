package net.minecraft.util.crash.provider.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
class HandlingScreenNameProvider implements Callable {
    HandlingScreenNameProvider(MinecraftClient var1) {
        this.client = var1;
    }

    public String call() {
        return this.client.currentScreen.getClass().getCanonicalName();
    }
}

