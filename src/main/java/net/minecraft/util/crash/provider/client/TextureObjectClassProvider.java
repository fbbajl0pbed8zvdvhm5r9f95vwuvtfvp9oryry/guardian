package net.minecraft.util.crash.provider.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.Texture;
import net.minecraft.client.texture.TextureManager;

@Environment(EnvType.CLIENT)
class TextureObjectClassProvider implements Callable {
    TextureObjectClassProvider(TextureManager var1, Texture var2) {
        this.textureManager = var1;
        this.texture = var2;
    }

    public String call() {
        return this.texture.getClass().getName();
    }
}

