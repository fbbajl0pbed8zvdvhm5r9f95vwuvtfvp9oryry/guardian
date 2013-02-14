package net.minecraft.server.dedicated;

import java.util.concurrent.Callable;

class DedicatedServer__0695783 implements Callable<String> {
    DedicatedServer__0695783(DedicatedServer var1) {
        this.f_9792703 = var1;
    }

    public String call() {
        return "Dedicated Server (map_server.txt)";
    }
}

