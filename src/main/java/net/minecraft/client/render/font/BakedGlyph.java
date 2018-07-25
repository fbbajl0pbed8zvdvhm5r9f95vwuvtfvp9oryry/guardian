package net.minecraft.client.render.font;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class BakedGlyph {
    private final Identifier location;
    private final float uMin;
    private final float uMax;
    private final float vMin;
    private final float vMax;
    private final float left;
    private final float right;
    private final float up;
    private final float down;

    public BakedGlyph(Identifier identifier, float f, float g, float h, float i, float j, float k, float l, float m) {
        this.location = identifier;
        this.uMin = f;
        this.uMax = g;
        this.vMin = h;
        this.vMax = i;
        this.left = j;
        this.right = k;
        this.up = l;
        this.down = m;
    }

    public void render(TextureManager textureManager, boolean bl, float f, float g, BufferBuilder bufferBuilder, float h, float i, float j, float k) {
        int l = 3;
        float m = f + this.left;
        float n = f + this.right;
        float o = this.up - 3.0F;
        float p = this.down - 3.0F;
        float q = g + o;
        float r = g + p;
        float s = bl ? 1.0F - 0.25F * o : 0.0F;
        float t = bl ? 1.0F - 0.25F * p : 0.0F;
        bufferBuilder.vertex(m + s, q, 0.0).texture(this.uMin, this.vMin).color(h, i, j, k).nextVertex();
        bufferBuilder.vertex(m + t, r, 0.0).texture(this.uMin, this.vMax).color(h, i, j, k).nextVertex();
        bufferBuilder.vertex(n + t, r, 0.0).texture(this.uMax, this.vMax).color(h, i, j, k).nextVertex();
        bufferBuilder.vertex(n + s, q, 0.0).texture(this.uMax, this.vMin).color(h, i, j, k).nextVertex();
    }

    @Nullable
    public Identifier getTextureLocation() {
        return this.location;
    }
}

