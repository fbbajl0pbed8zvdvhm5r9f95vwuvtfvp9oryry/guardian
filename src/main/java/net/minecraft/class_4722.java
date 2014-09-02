package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
class class_4722 implements Runnable {
    class_4722(MinecraftClient var1) {
        this.field_7635 = var1;
    }

    @Override
    public void run() {
        this.field_7635.reloadResources();
    }
}

