package net.minecraft.util.crash;

import java.util.concurrent.Callable;
import net.minecraft.util.math.Box;

class CrashReport__07062836 implements Callable<String> {
    CrashReport__07062836(CrashReport var1) {
        this.f_07140932 = var1;
    }

    public String call() {
        int var1 = Box.getPool().getSize();
        int var2 = 56 * var1;
        int var3 = var2 / 1024 / 1024;
        int var4 = Box.getPool().getSizeThisTick();
        int var5 = 56 * var4;
        int var6 = var5 / 1024 / 1024;
        return var1 + " (" + var2 + " bytes; " + var3 + " MB) allocated, " + var4 + " (" + var5 + " bytes; " + var6 + " MB) used";
    }
}

