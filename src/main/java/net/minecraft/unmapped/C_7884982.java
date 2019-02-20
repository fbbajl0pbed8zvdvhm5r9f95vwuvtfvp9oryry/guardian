package net.minecraft.unmapped;

import com.google.common.collect.Iterables;
import java.util.Collections;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.entity.decoration.Motive;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

@Environment(EnvType.CLIENT)
public class C_7884982 extends C_8764643 {
    private static final Identifier f_2617881 = new Identifier("back");

    public C_7884982(TextureManager textureManager) {
        super(textureManager, TextureAtlas.f_2300071, "textures/painting");
    }

    @Override
    protected Iterable<Identifier> m_3011828() {
        return Iterables.concat(Registry.MOTIVE.keySet(), Collections.singleton(f_2617881));
    }

    public TextureAtlasSprite m_7800145(Motive motive) {
        return this.m_1380731(Registry.MOTIVE.getKey(motive));
    }

    public TextureAtlasSprite m_5913155() {
        return this.m_1380731(f_2617881);
    }
}

