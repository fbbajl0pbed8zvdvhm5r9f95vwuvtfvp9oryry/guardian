package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.integrated.IntegratedServer;

@Environment(EnvType.CLIENT)
class class_4847 implements Callable {
    class_4847(IntegratedServer var1) {
        this.field_2210 = var1;
    }

    public String call() {
        return "Integrated Server (map_client.txt)";
    }
}

