package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Minecraft__9830960 implements Callable {
    Minecraft__9830960(Minecraft var1) {
        this.f_3385690 = var1;
    }

    public String call() {
        return Minecraft.m_0606473(this.f_3385690).getLanguage().toString();
    }
}

