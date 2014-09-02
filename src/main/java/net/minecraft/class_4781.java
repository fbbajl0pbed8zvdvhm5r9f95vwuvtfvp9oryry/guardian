package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.GameRenderer;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
class class_4781 implements Callable {
    class_4781(GameRenderer var1, int var2, int var3) {
        this.field_5178 = var1;
        this.field_10704 = var2;
        this.field_10705 = var3;
    }

    public String call() {
        return String.format("Scaled: (%d, %d). Absolute: (%d, %d)", this.field_10704, this.field_10705, Mouse.getX(), Mouse.getY());
    }
}

