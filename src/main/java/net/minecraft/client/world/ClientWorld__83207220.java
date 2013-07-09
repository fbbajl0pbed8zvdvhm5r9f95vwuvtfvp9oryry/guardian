package net.minecraft.client.world;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ClientWorld__83207220 implements Callable {
    ClientWorld__83207220(ClientWorld var1) {
        this.f_77029529 = var1;
    }

    public String call() {
        return ClientWorld.m_05187487(this.f_77029529).getServer() == null ? "Non-integrated multiplayer server" : "Integrated singleplayer server";
    }
}

