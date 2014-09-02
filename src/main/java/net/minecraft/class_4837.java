package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.resource.ResourcePackLoader;

@Environment(EnvType.CLIENT)
class class_4837 implements Runnable {
    class_4837(ResourcePackLoader var1, MinecraftClient var2, ProgressScreen var3) {
        this.field_8112 = var1;
        this.field_11265 = var2;
        this.field_11266 = var3;
    }

    @Override
    public void run() {
        this.field_11265.setScreen(this.field_11266);
    }
}

