package net.minecraft.client.render;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
class GameRenderer__01297707 implements Callable<String> {
    GameRenderer__01297707(GameRenderer var1, int var2, int var3) {
        this.f_21395332 = var1;
        this.f_80115266 = var2;
        this.f_33333505 = var3;
    }

    public String call() {
        return String.format("Scaled: (%d, %d). Absolute: (%d, %d)", this.f_80115266, this.f_33333505, Mouse.getX(), Mouse.getY());
    }
}

