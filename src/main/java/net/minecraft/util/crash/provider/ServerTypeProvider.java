package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld;

@Environment(EnvType.CLIENT)
class ServerTypeProvider implements Callable {
    ServerTypeProvider(ClientWorld var1) {
        this.world = var1;
    }

    public String call() {
        return ClientWorld.method_5708(this.world).getServer() == null ? "Non-integrated multiplayer server" : "Integrated singleplayer server";
    }
}

