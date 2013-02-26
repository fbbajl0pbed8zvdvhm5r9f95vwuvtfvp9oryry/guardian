package net.minecraft.client.world;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ClientWorld__9901323 implements Callable {
    ClientWorld__9901323(ClientWorld var1) {
        this.f_4405024 = var1;
    }

    public String call() {
        return ClientWorld.m_1964285(this.f_4405024).size() + " total; " + ClientWorld.m_1964285(this.f_4405024).toString();
    }
}

