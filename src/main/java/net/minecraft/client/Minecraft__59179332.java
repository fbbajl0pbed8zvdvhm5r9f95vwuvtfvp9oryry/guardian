package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Minecraft__59179332 implements Callable {
    Minecraft__59179332(Minecraft var1) {
        this.f_11632833 = var1;
    }

    public String call() {
        return Minecraft.m_09159371(this.f_11632833).getLanguage().toString();
    }
}

