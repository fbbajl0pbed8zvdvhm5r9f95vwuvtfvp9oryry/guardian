package net.minecraft.client.world.ClientWorld$net.minecraft.client.world;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld;

@Environment(EnvType.CLIENT)
class ClientWorld__1 implements Callable<String> {
    ClientWorld__1(ClientWorld var1) {
        this.f_3910038 = var1;
    }

    public String call() {
        return ClientWorld.m_9603599(this.f_3910038).size() + " total; " + ClientWorld.m_9603599(this.f_3910038).toString();
    }
}

