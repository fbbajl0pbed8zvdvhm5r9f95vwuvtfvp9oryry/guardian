package net.minecraft.client.render.GameRenderer$net.minecraft.client.render;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.GameRenderer;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
class GameRenderer__2 implements Callable<String> {
    GameRenderer__2(GameRenderer var1, int var2, int var3) {
        this.f_1719448 = var1;
        this.f_8631231 = var2;
        this.f_0277770 = var3;
    }

    public String call() {
        return String.format("Scaled: (%d, %d). Absolute: (%d, %d)", this.f_8631231, this.f_0277770, Mouse.getX(), Mouse.getY());
    }
}

