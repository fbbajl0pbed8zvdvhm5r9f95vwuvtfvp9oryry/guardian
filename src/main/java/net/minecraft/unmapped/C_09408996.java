package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

@Environment(EnvType.CLIENT)
public class C_09408996 extends C_66318806 {
    public C_09408996(TextureManager textureManager) {
        super(textureManager, TextureAtlas.f_90616538, "textures/mob_effect");
    }

    @Override
    protected Iterable<Identifier> m_71220021() {
        return Registry.STATUS_EFFECT.keySet();
    }

    public TextureAtlasSprite m_16495231(StatusEffect statusEffect) {
        return this.m_12551835(Registry.STATUS_EFFECT.getKey(statusEffect));
    }
}

