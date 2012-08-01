package net.minecraft.server.dedicated;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

class class_772 extends Thread {
    class_772(MinecraftDedicatedServer var1) {
        this.field_2740 = var1;
    }

    @Override
    public void run() {
        BufferedReader var1 = new BufferedReader(new InputStreamReader(System.in));

        String var2;
        try {
            while (!this.field_2740.isStopped() && this.field_2740.isRunning() && (var2 = var1.readLine()) != null) {
                this.field_2740.enqueueCommand(var2, this.field_2740);
            }
        } catch (IOException var4) {
            var4.printStackTrace();
        }
    }
}

