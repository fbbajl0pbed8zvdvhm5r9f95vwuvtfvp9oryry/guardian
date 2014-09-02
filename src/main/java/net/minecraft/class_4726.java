package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
class class_4726 implements Callable {
    class_4726(MinecraftClient var1) {
        this.field_914 = var1;
    }

    public String call() {
        return this.field_914.currentScreen.getClass().getCanonicalName();
    }
}

