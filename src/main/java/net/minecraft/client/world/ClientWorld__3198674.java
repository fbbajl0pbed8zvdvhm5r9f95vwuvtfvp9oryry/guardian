package net.minecraft.client.world;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ClientWorld__3198674 implements Callable {
    ClientWorld__3198674(ClientWorld var1) {
        this.f_3193901 = var1;
    }

    public String call() {
        return ClientWorld.m_4433986(this.f_3193901).getServer() == null ? "Non-integrated multiplayer server" : "Integrated singleplayer server";
    }
}

