package net.minecraft.client.world;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ClientWorld__02347192 implements Callable<String> {
    ClientWorld__02347192(ClientWorld var1) {
        this.f_98560102 = var1;
    }

    public String call() {
        return ClientWorld.m_11534469(this.f_98560102).size() + " total; " + ClientWorld.m_11534469(this.f_98560102).toString();
    }
}

