package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TextureOffset {
    public final int x;
    public final int y;

    public TextureOffset(int var1, int var2) {
        this.x = var1;
        this.y = var2;
    }
}

