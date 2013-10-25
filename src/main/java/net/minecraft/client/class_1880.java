package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;

@Environment(EnvType.CLIENT)
class class_1880 implements Callable {
    class_1880(SpriteAtlasTexture var1, Sprite var2) {
        this.field_8093 = var1;
        this.field_8092 = var2;
    }

    public String call() {
        return this.field_8092.getWidth() + " x " + this.field_8092.getHeight();
    }
}

