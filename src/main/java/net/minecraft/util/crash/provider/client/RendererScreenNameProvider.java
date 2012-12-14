package net.minecraft.util.crash.provider.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.GameRenderer;

@Environment(EnvType.CLIENT)
class RendererScreenNameProvider implements Callable {
    RendererScreenNameProvider(GameRenderer var1) {
        this.gameRenderer = var1;
    }

    public String call() {
        return GameRenderer.method_4299(this.gameRenderer).currentScreen.getClass().getCanonicalName();
    }
}

