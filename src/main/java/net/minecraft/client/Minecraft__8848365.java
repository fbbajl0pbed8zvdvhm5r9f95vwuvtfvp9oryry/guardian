package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GLX;

@Environment(EnvType.CLIENT)
class Minecraft__8848365 implements Callable {
    Minecraft__8848365(Minecraft var1) {
        this.f_7466146 = var1;
    }

    public String call() {
        return GLX.getGlCapsInfo();
    }
}

