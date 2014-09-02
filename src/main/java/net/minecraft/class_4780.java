package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.GameRenderer;

@Environment(EnvType.CLIENT)
class class_4780 implements Callable {
    class_4780(GameRenderer var1) {
        this.field_5176 = var1;
    }

    public String call() {
        return GameRenderer.method_4299(this.field_5176).currentScreen.getClass().getCanonicalName();
    }
}

