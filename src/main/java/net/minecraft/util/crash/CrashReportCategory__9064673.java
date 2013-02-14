package net.minecraft.util.crash;

import java.util.concurrent.Callable;

final class CrashReportCategory__9064673 implements Callable<String> {
    CrashReportCategory__9064673(int var1) {
        this.f_1697749 = var1;
    }

    public String call() {
        if (this.f_1697749 < 0) {
            return "Unknown? (Got " + this.f_1697749 + ")";
        }

        String var1 = String.format("%4s", Integer.toBinaryString(this.f_1697749)).replace(" ", "0");
        return String.format("%1$d / 0x%1$X / 0b%2$s", this.f_1697749, var1);
    }
}

