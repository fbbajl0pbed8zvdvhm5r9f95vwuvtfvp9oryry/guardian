package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Minecraft__9361497 implements Callable {
    public Minecraft__9361497(Minecraft var1) {
        this.f_3182187 = var1;
    }

    public String call() {
        int var1 = this.f_3182187.world.getVec3dPool().getSize();
        int var2 = 56 * var1;
        int var3 = var2 / 1024 / 1024;
        int var4 = this.f_3182187.world.getVec3dPool().getSizeThisTick();
        int var5 = 56 * var4;
        int var6 = var5 / 1024 / 1024;
        return var1 + " (" + var2 + " bytes; " + var3 + " MB) allocated, " + var4 + " (" + var5 + " bytes; " + var6 + " MB) used";
    }
}

