package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;

@Environment(EnvType.CLIENT)
class class_1879 implements Callable {
    class_1879(SpriteAtlasTexture var1, Sprite var2) {
        this.field_8091 = var1;
        this.field_8090 = var2;
    }

    public String call() {
        return this.field_8090.getName();
    }
}

