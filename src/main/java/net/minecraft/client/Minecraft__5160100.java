package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Minecraft__5160100 implements Callable {
    public Minecraft__5160100(Minecraft var1) {
        this.f_5393104 = var1;
    }

    public String call() {
        return this.f_5393104.screen.getClass().getCanonicalName();
    }
}

