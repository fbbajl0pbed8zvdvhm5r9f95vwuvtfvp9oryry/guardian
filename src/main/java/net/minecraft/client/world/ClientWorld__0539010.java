package net.minecraft.client.world;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ClientWorld__0539010 implements Callable {
    ClientWorld__0539010(ClientWorld var1) {
        this.f_3910038 = var1;
    }

    public String call() {
        return ClientWorld.m_9603599(this.f_3910038).size() + " total; " + ClientWorld.m_9603599(this.f_3910038).toString();
    }
}

