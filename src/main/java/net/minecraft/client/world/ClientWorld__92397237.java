package net.minecraft.client.world;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ClientWorld__92397237 implements Callable {
    ClientWorld__92397237(ClientWorld var1) {
        this.f_42145001 = var1;
    }

    public String call() {
        return ClientWorld.m_05187487(this.f_42145001).player.getServerBrand();
    }
}

