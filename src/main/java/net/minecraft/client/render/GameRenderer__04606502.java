package net.minecraft.client.render;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class GameRenderer__04606502 implements Callable<String> {
    GameRenderer__04606502(GameRenderer var1, Window var2) {
        this.f_52948850 = var1;
        this.f_94097268 = var2;
    }

    public String call() {
        return String.format(
            "Scaled: (%d, %d). Absolute: (%d, %d). Scale factor of %d",
            this.f_94097268.getWidth(),
            this.f_94097268.getHeight(),
            GameRenderer.m_40837575(this.f_52948850).width,
            GameRenderer.m_40837575(this.f_52948850).height,
            this.f_94097268.getScale()
        );
    }
}

