package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Minecraft__4563671 implements Callable {
    Minecraft__4563671(Minecraft var1) {
        this.f_9081964 = var1;
    }

    public String call() {
        return this.f_9081964.screen.getClass().getCanonicalName();
    }
}

