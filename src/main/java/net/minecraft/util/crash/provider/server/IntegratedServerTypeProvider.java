package net.minecraft.util.crash.provider.server;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.integrated.IntegratedServer;

@Environment(EnvType.CLIENT)
class IntegratedServerTypeProvider implements Callable {
    IntegratedServerTypeProvider(IntegratedServer var1) {
        this.integratedServer = var1;
    }

    public String call() {
        return "Integrated Server (map_client.txt)";
    }
}

