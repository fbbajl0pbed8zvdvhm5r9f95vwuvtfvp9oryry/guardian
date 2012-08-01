package net.minecraft.server;

public class class_739 extends Thread {
    public class_739(MinecraftServer var1, String var2) {
        super(var2);
        this.field_2703 = var1;
    }

    @Override
    public void run() {
        this.field_2703.run();
    }
}

