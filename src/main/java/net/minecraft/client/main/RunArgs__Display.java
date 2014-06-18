package net.minecraft.client.main;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RunArgs__Display {
    public final int width;
    public final int height;
    public final boolean fullscreen;
    public final boolean checkGlErrors;

    public RunArgs__Display(int var1, int var2, boolean var3, boolean var4) {
        this.width = var1;
        this.height = var2;
        this.fullscreen = var3;
        this.checkGlErrors = var4;
    }
}

