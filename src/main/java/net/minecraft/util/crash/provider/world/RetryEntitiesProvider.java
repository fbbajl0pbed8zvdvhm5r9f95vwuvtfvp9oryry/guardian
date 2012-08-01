package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld;

@Environment(EnvType.CLIENT)
class RetryEntitiesProvider implements Callable {
    RetryEntitiesProvider(ClientWorld var1) {
        this.world = var1;
    }

    public String call() {
        return ClientWorld.method_1256(this.world).size() + " total; " + ClientWorld.method_1256(this.world).toString();
    }
}

