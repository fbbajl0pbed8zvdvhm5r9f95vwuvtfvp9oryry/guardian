package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Minecraft__51136794 implements Callable {
    Minecraft__51136794(Minecraft var1) {
        this.f_82866742 = var1;
    }

    public String call() {
        return this.f_82866742.options.useVbo ? "Yes" : "No";
    }
}

