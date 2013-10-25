package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld;

@Environment(EnvType.CLIENT)
class ServerBrandProvider implements Callable {
    ServerBrandProvider(ClientWorld var1) {
        this.world = var1;
    }

    public String call() {
        return ClientWorld.method_5708(this.world).field_3805.method_5713();
    }
}

