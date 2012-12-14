package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Minecraft__86688674 implements Callable {
    public Minecraft__86688674(Minecraft var1) {
        this.f_77459314 = var1;
    }

    public String call() {
        return this.f_77459314.screen.getClass().getCanonicalName();
    }
}

