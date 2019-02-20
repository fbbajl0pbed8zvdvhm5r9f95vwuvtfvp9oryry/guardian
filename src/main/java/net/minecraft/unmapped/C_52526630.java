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
public class C_52526630 extends C_66318806 {
    private static final Identifier f_45146120 = new Identifier("back");

    public C_52526630(TextureManager textureManager) {
        super(textureManager, TextureAtlas.f_54509511, "textures/painting");
    }

    @Override
    protected Iterable<Identifier> m_71220021() {
        return Iterables.concat(Registry.MOTIVE.keySet(), Collections.singleton(f_45146120));
    }

    public TextureAtlasSprite m_61574738(Motive motive) {
        return this.m_12551835(Registry.MOTIVE.getKey(motive));
    }

    public TextureAtlasSprite m_63092098() {
        return this.m_12551835(f_45146120);
    }
}

