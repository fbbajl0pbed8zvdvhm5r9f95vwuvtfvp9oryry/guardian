package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.Texture;
import net.minecraft.client.texture.TextureManager;

@Environment(EnvType.CLIENT)
class class_4834 implements Callable {
    class_4834(TextureManager var1, Texture var2) {
        this.field_6581 = var1;
        this.field_6580 = var2;
    }

    public String call() {
        return this.field_6580.getClass().getName();
    }
}

