package net.minecraft.util.crash;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;

final class CrashReportCategory__08854236 implements Callable<String> {
    CrashReportCategory__08854236(int var1) {
        this.f_23871083 = var1;
    }

    public String call() {
        try {
            return String.format(
                "ID #%d (%s // %s)",
                this.f_23871083,
                Block.BY_ID[this.f_23871083].getTranslationKey(),
                Block.BY_ID[this.f_23871083].getClass().getCanonicalName()
            );
        } catch (Throwable var2) {
            return "ID #" + this.f_23871083;
        }
    }
}

