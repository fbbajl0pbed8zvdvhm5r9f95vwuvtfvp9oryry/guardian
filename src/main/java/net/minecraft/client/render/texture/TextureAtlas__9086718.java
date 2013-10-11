package net.minecraft.client.render.texture;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class TextureAtlas__9086718 implements Callable {
    TextureAtlas__9086718(TextureAtlas var1, TextureAtlasSprite var2) {
        this.texture = var1;
        this.sprite = var2;
    }

    public String call() {
        return this.sprite.getName();
    }
}

