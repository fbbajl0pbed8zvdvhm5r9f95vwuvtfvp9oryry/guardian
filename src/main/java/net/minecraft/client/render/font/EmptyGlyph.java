package net.minecraft.client.render.font;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class EmptyGlyph extends BakedGlyph {
    public EmptyGlyph() {
        super(new Identifier(""), 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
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

