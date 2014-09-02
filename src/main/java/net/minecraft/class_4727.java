package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
class class_4727 implements Callable {
    class_4727(MinecraftClient var1) {
        this.field_5042 = var1;
    }

    public String call() {
        return this.field_5042.currentScreen.getClass().getCanonicalName();
    }
}

