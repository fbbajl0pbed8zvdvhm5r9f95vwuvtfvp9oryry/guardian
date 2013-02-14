package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Minecraft__35945227 implements Callable<String> {
    Minecraft__35945227(Minecraft var1) {
        this.f_68036748 = var1;
    }

    public String call() {
        return this.f_68036748.screen.getClass().getCanonicalName();
    }
}

