package net.minecraft.client.render.font;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public interface GlyphInfo {
    float m_21097816();

    default float m_68971395() {
        return 1.0F;
    }

    default float m_30993084() {
        return 1.0F;
    }

    void render(TextureManager textureManager, boolean bl, float f, float g, BufferBuilder bufferBuilder, float h, float i, float j, float k);

    @Nullable
    Identifier getTextureLocation();
}

