package net.minecraft.client.render.texture;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class TextureManager__99496992 implements Callable {
    TextureManager__99496992(TextureManager var1, Texture var2) {
        this.f_55431722 = var1;
        this.f_31178276 = var2;
    }

    public String call() {
        return this.f_31178276.getClass().getName();
    }
}

