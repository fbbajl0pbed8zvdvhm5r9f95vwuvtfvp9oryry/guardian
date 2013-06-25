package net.minecraft.client.render.texture;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class TextureManager__4421876 implements Callable {
    TextureManager__4421876(TextureManager var1, Texture var2) {
        this.f_7962290 = var1;
        this.f_4854499 = var2;
    }

    public String call() {
        return this.f_4854499.getClass().getName();
    }
}

