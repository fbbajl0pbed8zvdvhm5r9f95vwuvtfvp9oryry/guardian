package net.minecraft.server;

public class MinecraftServer__98761130 extends Thread {
    public MinecraftServer__98761130(MinecraftServer var1, String var2) {
        super(var2);
        this.f_42442871 = var1;
    }

    @Override
    public void run() {
        this.f_42442871.run();
    }
}

