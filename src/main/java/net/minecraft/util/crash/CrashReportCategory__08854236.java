package net.minecraft.util.crash;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;

final class CrashReportCategory__08854236 implements Callable {
    CrashReportCategory__08854236(int var1, Block var2) {
        this.f_23871083 = var1;
        this.block = var2;
    }

    public String call() {
        try {
            return String.format("ID #%d (%s // %s)", this.f_23871083, this.block.getTranslationKey(), this.block.getClass().getCanonicalName());
        } catch (Throwable var2) {
            return "ID #" + this.f_23871083;
        }
    }
}

