package net.minecraft.client.world;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ClientWorld__93727647 implements Callable<String> {
    ClientWorld__93727647(ClientWorld var1) {
        this.f_65273226 = var1;
    }

    public String call() {
        return ClientWorld.m_09200654(this.f_65273226).size() + " total; " + ClientWorld.m_09200654(this.f_65273226).toString();
    }
}

