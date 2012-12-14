package net.minecraft.util.crash.provider.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.GameRenderer;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
class MouseLocationProvider implements Callable {
    MouseLocationProvider(GameRenderer var1, int var2, int var3) {
        this.gameRenderer = var1;
        this.x = var2;
        this.y = var3;
    }

    public String call() {
        return String.format("Scaled: (%d, %d). Absolute: (%d, %d)", this.x, this.y, Mouse.getX(), Mouse.getY());
    }
}

