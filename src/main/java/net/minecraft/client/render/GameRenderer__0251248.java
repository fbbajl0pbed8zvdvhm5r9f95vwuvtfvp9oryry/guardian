package net.minecraft.client.render;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class GameRenderer__0251248 implements Callable {
    GameRenderer__0251248(GameRenderer var1, Window var2) {
        this.f_2806723 = var1;
        this.f_0079649 = var2;
    }

    public String call() {
        return String.format(
            "Scaled: (%d, %d). Absolute: (%d, %d). Scale factor of %d",
            this.f_0079649.getWidth(),
            this.f_0079649.getHeight(),
            GameRenderer.m_4610196(this.f_2806723).width,
            GameRenderer.m_4610196(this.f_2806723).height,
            this.f_0079649.getScale()
        );
    }
}

