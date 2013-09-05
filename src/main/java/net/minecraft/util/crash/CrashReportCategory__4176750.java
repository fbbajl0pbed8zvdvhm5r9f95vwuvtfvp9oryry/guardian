package net.minecraft.util.crash;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;

final class CrashReportCategory__4176750 implements Callable {
    CrashReportCategory__4176750(int var1, Block var2) {
        this.f_1448012 = var1;
        this.block = var2;
    }

    public String call() {
        try {
            return String.format("ID #%d (%s // %s)", this.f_1448012, this.block.getTranslationKey(), this.block.getClass().getCanonicalName());
        } catch (Throwable var2) {
            return "ID #" + this.f_1448012;
        }
    }
}

