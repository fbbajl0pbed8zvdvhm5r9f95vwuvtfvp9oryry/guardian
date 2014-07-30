package net.minecraft.client.resource.pack;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ProgressScreen;

@Environment(EnvType.CLIENT)
class ResourcePacks__0947588 implements Runnable {
    ResourcePacks__0947588(ResourcePacks var1, Minecraft var2, ProgressScreen var3) {
        this.f_6662526 = var1;
        this.f_4146940 = var2;
        this.f_4001806 = var3;
    }

    @Override
    public void run() {
        this.f_4146940.openScreen(this.f_4001806);
    }
}

