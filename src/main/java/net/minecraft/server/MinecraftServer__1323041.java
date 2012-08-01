package net.minecraft.server;

public class MinecraftServer__1323041 extends Thread {
    public MinecraftServer__1323041(MinecraftServer var1, String var2) {
        super(var2);
        this.f_6276576 = var1;
    }

    @Override
    public void run() {
        this.f_6276576.run();
    }
}

