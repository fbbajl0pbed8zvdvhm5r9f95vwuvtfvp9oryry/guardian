package net.minecraft.util.crash;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;

final class CrashReportCategory__4176750 implements Callable<String> {
    CrashReportCategory__4176750(int var1) {
        this.f_1448012 = var1;
    }

    public String call() {
        try {
            return String.format(
                "ID #%d (%s // %s)", this.f_1448012, Block.BY_ID[this.f_1448012].getTranslationKey(), Block.BY_ID[this.f_1448012].getClass().getCanonicalName()
            );
        } catch (Throwable var2) {
            return "ID #" + this.f_1448012;
        }
    }
}

