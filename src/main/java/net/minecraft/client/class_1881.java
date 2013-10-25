package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;

@Environment(EnvType.CLIENT)
class class_1881 implements Callable {
    class_1881(SpriteAtlasTexture var1, Sprite var2) {
        this.field_8095 = var1;
        this.field_8094 = var2;
    }

    public String call() {
        return this.field_8094.getSize() + " frames";
    }
}

