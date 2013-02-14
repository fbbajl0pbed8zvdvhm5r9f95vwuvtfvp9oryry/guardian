package net.minecraft.util.crash;

import java.util.concurrent.Callable;

final class CrashReportCategory__45879514 implements Callable<String> {
    CrashReportCategory__45879514(int var1) {
        this.f_65357373 = var1;
    }

    public String call() {
        if (this.f_65357373 < 0) {
            return "Unknown? (Got " + this.f_65357373 + ")";
        }

        String var1 = String.format("%4s", Integer.toBinaryString(this.f_65357373)).replace(" ", "0");
        return String.format("%1$d / 0x%1$X / 0b%2$s", this.f_65357373, var1);
    }
}

