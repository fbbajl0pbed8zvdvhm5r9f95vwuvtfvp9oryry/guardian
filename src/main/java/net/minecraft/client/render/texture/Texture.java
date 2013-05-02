package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.pack.TexturePack;

@Environment(EnvType.CLIENT)
public interface Texture {
    void load(TexturePack texturePack);

    int getGlId();
}

