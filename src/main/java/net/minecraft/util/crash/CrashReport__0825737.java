package net.minecraft.util.crash;

import java.util.concurrent.Callable;

class CrashReport__0825737 implements Callable<String> {
    CrashReport__0825737(CrashReport var1) {
        this.f_0213056 = var1;
    }

    public String call() {
        return System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version");
    }
}

