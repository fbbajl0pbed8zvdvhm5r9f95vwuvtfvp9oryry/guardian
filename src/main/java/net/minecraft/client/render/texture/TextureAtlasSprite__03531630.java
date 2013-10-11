package net.minecraft.client.render.texture;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class TextureAtlasSprite__03531630 implements Callable {
    TextureAtlasSprite__03531630(TextureAtlasSprite var1, int[][] var2) {
        this.sprite = var1;
        this.frames = var2;
    }

    public String call() {
        StringBuilder var1 = new StringBuilder();

        for (int[] var5 : this.frames) {
            if (var1.length() > 0) {
                var1.append(", ");
            }

            var1.append(var5 == null ? "null" : var5.length);
        }

        return var1.toString();
    }
}

