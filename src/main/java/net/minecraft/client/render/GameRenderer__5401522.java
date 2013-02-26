package net.minecraft.client.render;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class GameRenderer__5401522 implements Callable {
    GameRenderer__5401522(GameRenderer var1) {
        this.f_7180151 = var1;
    }

    public String call() {
        return GameRenderer.m_4610196(this.f_7180151).screen.getClass().getCanonicalName();
    }
}

