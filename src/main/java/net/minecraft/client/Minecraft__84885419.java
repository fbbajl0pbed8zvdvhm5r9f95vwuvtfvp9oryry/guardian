package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GLX;

@Environment(EnvType.CLIENT)
class Minecraft__84885419 implements Callable {
    Minecraft__84885419(Minecraft var1) {
        this.f_29182087 = var1;
    }

    public String call() {
        return GLX.getGlCapsInfo();
    }
}

