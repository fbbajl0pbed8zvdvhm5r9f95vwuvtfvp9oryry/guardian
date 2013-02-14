package net.minecraft.client.render;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class GameRenderer__41283809 implements Callable<String> {
    GameRenderer__41283809(GameRenderer var1) {
        this.f_79874988 = var1;
    }

    public String call() {
        return GameRenderer.m_40837575(this.f_79874988).screen.getClass().getCanonicalName();
    }
}

