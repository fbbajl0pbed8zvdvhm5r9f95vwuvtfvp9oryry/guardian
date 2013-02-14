package net.minecraft.server;

import java.util.concurrent.Callable;

public class MinecraftServer__7989828 implements Callable<String> {
    public MinecraftServer__7989828(MinecraftServer var1) {
        this.f_4771580 = var1;
    }

    public String call() {
        int var1 = this.f_4771580.worlds[0].getVec3dPool().getSize();
        int var2 = 56 * var1;
        int var3 = var2 / 1024 / 1024;
        int var4 = this.f_4771580.worlds[0].getVec3dPool().getSizeThisTick();
        int var5 = 56 * var4;
        int var6 = var5 / 1024 / 1024;
        return var1 + " (" + var2 + " bytes; " + var3 + " MB) allocated, " + var4 + " (" + var5 + " bytes; " + var6 + " MB) used";
    }
}

