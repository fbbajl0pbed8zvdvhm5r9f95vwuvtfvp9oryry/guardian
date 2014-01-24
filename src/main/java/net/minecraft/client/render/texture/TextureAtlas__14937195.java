package net.minecraft.client.render.texture;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class TextureAtlas__14937195 implements Callable {
    TextureAtlas__14937195(TextureAtlas var1, TextureAtlasSprite var2) {
        this.texture = var1;
        this.sprite = var2;
    }

    public String call() {
        return this.sprite.getFrameCount() + " frames";
    }
}

