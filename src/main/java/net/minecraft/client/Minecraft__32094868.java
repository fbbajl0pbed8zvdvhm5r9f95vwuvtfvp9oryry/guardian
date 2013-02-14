package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Minecraft__32094868 implements Callable<String> {
    Minecraft__32094868(Minecraft var1) {
        this.f_38612278 = var1;
    }

    public String call() {
        return this.f_38612278.screen.getClass().getCanonicalName();
    }
}

