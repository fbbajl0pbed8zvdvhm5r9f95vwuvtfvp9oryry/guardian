package net.minecraft.client.render.font;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class EmptyGlyph implements GlyphInfo {
    private final int f_36394231;

    public EmptyGlyph(int i) {
        this.f_36394231 = i;
    }

    @Override
    public float m_21097816() {
        return this.f_36394231;
    }

    @Override
    public void render(TextureManager textureManager, boolean bl, float f, float g, BufferBuilder bufferBuilder, float h, float i, float j, float k) {
    }

    @Nullable
    @Override
    public Identifier getTextureLocation() {
        return null;
    }
}

