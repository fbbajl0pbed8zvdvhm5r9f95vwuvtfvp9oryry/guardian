package net.minecraft.util.crash;

import java.util.concurrent.Callable;

final class CrashReportCategory__2898326 implements Callable<String> {
    CrashReportCategory__2898326(int var1, int var2, int var3) {
        this.f_2009317 = var1;
        this.f_3495653 = var2;
        this.f_1818586 = var3;
    }

    public String call() {
        return CrashReportCategory.formatPosition(this.f_2009317, this.f_3495653, this.f_1818586);
    }
}

