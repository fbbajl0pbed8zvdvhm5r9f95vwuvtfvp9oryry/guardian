package net.minecraft.server.integrated.IntegratedServer$net.minecraft.server.integrated;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.integrated.IntegratedServer;

@Environment(EnvType.CLIENT)
class IntegratedServer__1 implements Callable<String> {
    IntegratedServer__1(IntegratedServer var1) {
        this.f_5502422 = var1;
    }

    public String call() {
        return "Integrated Server (map_client.txt)";
    }
}

