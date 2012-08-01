package net.minecraft.server.dedicated;

class class_771 extends Thread {
    class_771(MinecraftDedicatedServer var1) {
        this.field_2739 = var1;
        this.setDaemon(true);
        this.start();
    }

    @Override
    public void run() {
        while (true) {
            try {
                Thread.sleep(2147483647L);
            } catch (InterruptedException var2) {
            }
        }
    }
}

