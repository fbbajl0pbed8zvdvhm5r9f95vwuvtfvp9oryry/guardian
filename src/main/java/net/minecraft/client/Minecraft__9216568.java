package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.Sys;

@Environment(EnvType.CLIENT)
class Minecraft__9216568 implements Callable {
    Minecraft__9216568(Minecraft var1) {
        this.f_5345822 = var1;
    }

    public String call() {
        return Sys.getVersion();
    }
}

