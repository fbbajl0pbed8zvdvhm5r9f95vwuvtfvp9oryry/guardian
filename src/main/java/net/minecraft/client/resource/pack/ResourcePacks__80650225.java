package net.minecraft.client.resource.pack;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ProgressScreen;

@Environment(EnvType.CLIENT)
class ResourcePacks__80650225 implements Runnable {
    ResourcePacks__80650225(ResourcePacks var1, Minecraft var2, ProgressScreen var3) {
        this.f_68803680 = var1;
        this.f_92378423 = var2;
        this.f_71297769 = var3;
    }

    @Override
    public void run() {
        this.f_92378423.openScreen(this.f_71297769);
    }
}

