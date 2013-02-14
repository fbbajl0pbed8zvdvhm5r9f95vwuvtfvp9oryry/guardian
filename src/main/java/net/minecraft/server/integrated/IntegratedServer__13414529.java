package net.minecraft.server.integrated;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class IntegratedServer__13414529 implements Callable<String> {
    IntegratedServer__13414529(IntegratedServer var1) {
        this.f_07142909 = var1;
    }

    public String call() {
        return "Integrated Server (map_client.txt)";
    }
}

