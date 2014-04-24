package net.minecraft.client.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlas;

@Environment(EnvType.CLIENT)
public interface SpriteSource {
    void registerSprites(TextureAtlas textureAtlas);
}

