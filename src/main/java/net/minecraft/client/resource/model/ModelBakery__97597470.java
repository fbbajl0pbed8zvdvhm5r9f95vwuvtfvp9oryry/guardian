package net.minecraft.client.resource.model;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.texture.SpriteSource;

@Environment(EnvType.CLIENT)
class ModelBakery__97597470 implements SpriteSource {
    ModelBakery__97597470(ModelBakery var1, Set var2) {
        this.f_54882101 = var1;
        this.f_63625704 = var2;
    }

    @Override
    public void registerSprites(TextureAtlas var1) {
        for (Identifier var3 : this.f_63625704) {
            TextureAtlasSprite var4 = var1.registerSprite(var3);
            ModelBakery.m_39788913(this.f_54882101).put(var3, var4);
        }
    }
}

