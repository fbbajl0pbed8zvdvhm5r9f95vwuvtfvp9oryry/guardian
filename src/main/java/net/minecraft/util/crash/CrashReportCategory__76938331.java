package net.minecraft.util.crash;

import java.util.concurrent.Callable;

final class CrashReportCategory__76938331 implements Callable<String> {
    CrashReportCategory__76938331(int var1, int var2, int var3) {
        this.f_45120129 = var1;
        this.f_43303734 = var2;
        this.f_91437305 = var3;
    }

    public String call() {
        return CrashReportCategory.formatPosition(this.f_45120129, this.f_43303734, this.f_91437305);
    }
}

