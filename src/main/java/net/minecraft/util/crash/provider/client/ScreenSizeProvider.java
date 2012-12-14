package net.minecraft.util.crash.provider.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.Window;

@Environment(EnvType.CLIENT)
class ScreenSizeProvider implements Callable {
    ScreenSizeProvider(GameRenderer var1, Window var2) {
        this.gameRenderer = var1;
        this.window = var2;
    }

    public String call() {
        return String.format(
            "Scaled: (%d, %d). Absolute: (%d, %d). Scale factor of %d",
            this.window.getWidth(),
            this.window.getHeight(),
            GameRenderer.method_4299(this.gameRenderer).width,
            GameRenderer.method_4299(this.gameRenderer).height,
            this.window.getScaleFactor()
        );
    }
}

