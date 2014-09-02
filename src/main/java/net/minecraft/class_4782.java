package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.Window;

@Environment(EnvType.CLIENT)
class class_4782 implements Callable {
    class_4782(GameRenderer var1, Window var2) {
        this.field_10707 = var1;
        this.field_10706 = var2;
    }

    public String call() {
        return String.format(
            "Scaled: (%d, %d). Absolute: (%d, %d). Scale factor of %d",
            this.field_10706.getWidth(),
            this.field_10706.getHeight(),
            GameRenderer.method_4299(this.field_10707).width,
            GameRenderer.method_4299(this.field_10707).height,
            this.field_10706.getScaleFactor()
        );
    }
}

