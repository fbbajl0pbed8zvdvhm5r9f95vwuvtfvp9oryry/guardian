package net.minecraft.client.render.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TexturePos {
    public final int u;
    public final int v;

    public TexturePos(int var1, int var2) {
        this.u = var1;
        this.v = var2;
    }
}

