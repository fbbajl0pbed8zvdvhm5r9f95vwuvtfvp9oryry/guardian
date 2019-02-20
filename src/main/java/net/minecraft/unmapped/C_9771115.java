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
public class C_9771115 extends C_8764643 {
    public C_9771115(TextureManager textureManager) {
        super(textureManager, TextureAtlas.f_5891195, "textures/mob_effect");
    }

    @Override
    protected Iterable<Identifier> m_3011828() {
        return Registry.STATUS_EFFECT.keySet();
    }

    public TextureAtlasSprite m_4135379(StatusEffect statusEffect) {
        return this.m_1380731(Registry.STATUS_EFFECT.getKey(statusEffect));
    }
}

