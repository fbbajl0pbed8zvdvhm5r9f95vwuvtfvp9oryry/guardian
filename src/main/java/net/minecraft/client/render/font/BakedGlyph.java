package net.minecraft.client.render.font;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BakedGlyph implements GlyphInfo {
    private final Identifier location;
    private final float uMin;
    private final float uMax;
    private final float vMin;
    private final float vMax;
    private final float left;
    private final float right;
    private final float up;
    private final float down;
    private final float f_37346042;

    public BakedGlyph(Identifier identifier, float f, float g, float h, float i, float j, float k, float l, float m, float n) {
        this.location = identifier;
        this.uMin = f;
        this.uMax = g;
        this.vMin = h;
        this.vMax = i;
        this.left = j;
        this.right = k;
        this.up = l;
        this.down = m;
        this.f_37346042 = n;
    }

    @Override
    public float m_21097816() {
        return this.f_37346042;
    }

    @Override
    public void render(TextureManager textureManager, boolean bl, float f, float g, BufferBuilder bufferBuilder, float h, float i, float j, float k) {
        int l = bl ? 1 : 0;
        float m = MathHelper.floor(f + this.left);
        float n = f + this.left - m;
        float o = f + this.right - n;
        float p = MathHelper.floor(g + this.up);
        float q = g + this.up - p;
        float r = g + this.down - q;
        bufferBuilder.vertex(m + l, p, 0.0).texture(this.uMin, this.vMin).color(h, i, j, k).nextVertex();
        bufferBuilder.vertex(m - l, r, 0.0).texture(this.uMin, this.vMax).color(h, i, j, k).nextVertex();
        bufferBuilder.vertex(o - l, r, 0.0).texture(this.uMax, this.vMax).color(h, i, j, k).nextVertex();
        bufferBuilder.vertex(o + l, p, 0.0).texture(this.uMax, this.vMin).color(h, i, j, k).nextVertex();
    }

    @Override
    public Identifier getTextureLocation() {
        return this.location;
    }
}

