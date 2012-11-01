package net.minecraft.server.integrated;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class IntegratedServer__0986870 implements Callable {
    IntegratedServer__0986870(IntegratedServer var1) {
        this.f_5502422 = var1;
    }

    public String call() {
        return "Integrated Server (map_client.txt)";
    }
}

