package net.minecraft.server.dedicated;

import java.util.concurrent.Callable;

class DedicatedServer__77014452 implements Callable<String> {
    DedicatedServer__77014452(DedicatedServer var1) {
        this.f_70340643 = var1;
    }

    public String call() {
        String var1 = this.f_70340643.getServerModName();
        return !var1.equals("vanilla") ? "Definitely; Server brand changed to '" + var1 + "'" : "Unknown (can't tell)";
    }
}

