package net.minecraft.client.gui.font.glyphs;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.RenderType;

@Environment(EnvType.CLIENT)
public class BakedGlyph {
    private final RenderType normalType;
    private final RenderType seeThroughType;
    private final RenderType polygonOffsetType;
    private final float u0;
    private final float u1;
    private final float v0;
    private final float v1;
    private final float left;
    private final float right;
    private final float up;
    private final float down;

    public BakedGlyph(
        RenderType renderType, RenderType renderType2, RenderType renderType3, float f, float g, float h, float i, float j, float k, float l, float m
    ) {
        this.normalType = renderType;
        this.seeThroughType = renderType2;
        this.polygonOffsetType = renderType3;
        this.u0 = f;
        this.u1 = g;
        this.v0 = h;
        this.v1 = i;
        this.left = j;
        this.right = k;
        this.up = l;
        this.down = m;
    }

    public void render(
        boolean italic, float x, float y, Matrix4f matrix, VertexConsumer buffer, float red, float green, float blue, float alpha, int packedLight
    ) {
        int i = 3;
        float f = x + this.left;
        float g = x + this.right;
        float h = this.up - 3.0F;
        float j = this.down - 3.0F;
        float k = y + h;
        float l = y + j;
        float m = italic ? 1.0F - 0.25F * h : 0.0F;
        float n = italic ? 1.0F - 0.25F * j : 0.0F;
        buffer.vertex(matrix, f + m, k, 0.0F).color(red, green, blue, alpha).uv(this.u0, this.v0).uv2(packedLight).endVertex();
        buffer.vertex(matrix, f + n, l, 0.0F).color(red, green, blue, alpha).uv(this.u0, this.v1).uv2(packedLight).endVertex();
        buffer.vertex(matrix, g + n, l, 0.0F).color(red, green, blue, alpha).uv(this.u1, this.v1).uv2(packedLight).endVertex();
        buffer.vertex(matrix, g + m, k, 0.0F).color(red, green, blue, alpha).uv(this.u1, this.v0).uv2(packedLight).endVertex();
    }

    public void renderEffect(BakedGlyph.Effect effect, Matrix4f matrix, VertexConsumer buffer, int packedLight) {
        buffer.vertex(matrix, effect.x0, effect.y0, effect.depth)
            .color(effect.r, effect.g, effect.b, effect.a)
            .uv(this.u0, this.v0)
            .uv2(packedLight)
            .endVertex();
        buffer.vertex(matrix, effect.x1, effect.y0, effect.depth)
            .color(effect.r, effect.g, effect.b, effect.a)
            .uv(this.u0, this.v1)
            .uv2(packedLight)
            .endVertex();
        buffer.vertex(matrix, effect.x1, effect.y1, effect.depth)
            .color(effect.r, effect.g, effect.b, effect.a)
            .uv(this.u1, this.v1)
            .uv2(packedLight)
            .endVertex();
        buffer.vertex(matrix, effect.x0, effect.y1, effect.depth)
            .color(effect.r, effect.g, effect.b, effect.a)
            .uv(this.u1, this.v0)
            .uv2(packedLight)
            .endVertex();
    }

    public RenderType renderType(Font.DisplayMode displayMode) {
        switch (displayMode) {
            case NORMAL:
            default:
                return this.normalType;
            case SEE_THROUGH:
                return this.seeThroughType;
            case POLYGON_OFFSET:
                return this.polygonOffsetType;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Effect {
        protected final float x0;
        protected final float y0;
        protected final float x1;
        protected final float y1;
        protected final float depth;
        protected final float r;
        protected final float g;
        protected final float b;
        protected final float a;

        public Effect(float f, float g, float h, float i, float j, float k, float l, float m, float n) {
            this.x0 = f;
            this.y0 = g;
            this.x1 = h;
            this.y1 = i;
            this.depth = j;
            this.r = k;
            this.g = l;
            this.b = m;
            this.a = n;
        }
    }
}

