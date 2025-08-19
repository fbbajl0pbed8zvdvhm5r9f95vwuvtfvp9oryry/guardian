package net.minecraft.client.font;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11767;
import net.minecraft.class_11768;
import net.minecraft.class_11769;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.text.Style;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class BakedGlyph implements class_11768, class_11769 {
    public static final float Z_OFFSET = 0.001F;
    private final Glyph field_62142;
    final TextRenderLayerSet textRenderLayers;
    @Nullable
    final GpuTextureView gpuTexture;
    private final float minU;
    private final float maxU;
    private final float minV;
    private final float maxV;
    private final float minX;
    private final float maxX;
    private final float minY;
    private final float maxY;

    public BakedGlyph(
        Glyph glyph,
        TextRenderLayerSet textRenderLayerSet,
        @Nullable GpuTextureView gpuTextureView,
        float f,
        float g,
        float h,
        float i,
        float j,
        float k,
        float l,
        float m
    ) {
        this.field_62142 = glyph;
        this.textRenderLayers = textRenderLayerSet;
        this.gpuTexture = gpuTextureView;
        this.minU = f;
        this.maxU = g;
        this.minV = h;
        this.maxV = i;
        this.minX = j;
        this.maxX = k;
        this.minY = l;
        this.maxY = m;
    }

    float getEffectiveMinX(BakedGlyph.DrawnGlyph glyph) {
        return glyph.x
            + this.minX
            + (glyph.style.isItalic() ? Math.min(this.getItalicOffsetAtMinY(), this.getItalicOffsetAtMaxY()) : 0.0F)
            - getXExpansion(glyph.style.isBold());
    }

    float getEffectiveMinY(BakedGlyph.DrawnGlyph glyph) {
        return glyph.y + this.minY - getXExpansion(glyph.style.isBold());
    }

    float getEffectiveMaxX(BakedGlyph.DrawnGlyph glyph) {
        return glyph.x
            + this.maxX
            + (glyph.hasShadow() ? glyph.shadowOffset : 0.0F)
            + (glyph.style.isItalic() ? Math.max(this.getItalicOffsetAtMinY(), this.getItalicOffsetAtMaxY()) : 0.0F)
            + getXExpansion(glyph.style.isBold());
    }

    float getEffectiveMaxY(BakedGlyph.DrawnGlyph glyph) {
        return glyph.y + this.maxY + (glyph.hasShadow() ? glyph.shadowOffset : 0.0F) + getXExpansion(glyph.style.isBold());
    }

    void draw(BakedGlyph.DrawnGlyph glyph, Matrix4f matrix, VertexConsumer vertexConsumer, int light, boolean fixedZ) {
        Style style = glyph.style();
        boolean bl = style.isItalic();
        float f = glyph.x();
        float g = glyph.y();
        int i = glyph.color();
        boolean bl2 = style.isBold();
        float h = fixedZ ? 0.0F : 0.001F;
        float k;
        if (glyph.hasShadow()) {
            int j = glyph.shadowColor();
            this.draw(bl, f + glyph.shadowOffset(), g + glyph.shadowOffset(), 0.0F, matrix, vertexConsumer, j, bl2, light);
            if (bl2) {
                this.draw(bl, f + glyph.boldOffset() + glyph.shadowOffset(), g + glyph.shadowOffset(), h, matrix, vertexConsumer, j, true, light);
            }

            k = fixedZ ? 0.0F : 0.03F;
        } else {
            k = 0.0F;
        }

        this.draw(bl, f, g, k, matrix, vertexConsumer, i, bl2, light);
        if (bl2) {
            this.draw(bl, f + glyph.boldOffset(), g, k + h, matrix, vertexConsumer, i, true, light);
        }
    }

    private void draw(boolean italic, float x, float y, float z, Matrix4f matrix, VertexConsumer vertexConsumer, int color, boolean bold, int light) {
        float f = x + this.minX;
        float g = x + this.maxX;
        float h = y + this.minY;
        float i = y + this.maxY;
        float j = italic ? this.getItalicOffsetAtMinY() : 0.0F;
        float k = italic ? this.getItalicOffsetAtMaxY() : 0.0F;
        float l = getXExpansion(bold);
        vertexConsumer.vertex(matrix, f + j - l, h - l, z).color(color).texture(this.minU, this.minV).light(light);
        vertexConsumer.vertex(matrix, f + k - l, i + l, z).color(color).texture(this.minU, this.maxV).light(light);
        vertexConsumer.vertex(matrix, g + k + l, i + l, z).color(color).texture(this.maxU, this.maxV).light(light);
        vertexConsumer.vertex(matrix, g + j + l, h - l, z).color(color).texture(this.maxU, this.minV).light(light);
    }

    private static float getXExpansion(boolean bold) {
        return bold ? 0.1F : 0.0F;
    }

    private float getItalicOffsetAtMaxY() {
        return 1.0F - 0.25F * this.maxY;
    }

    private float getItalicOffsetAtMinY() {
        return 1.0F - 0.25F * this.minY;
    }

    void drawRectangle(BakedGlyph.Rectangle rectangle, Matrix4f matrix, VertexConsumer vertexConsumer, int light, boolean fixedZ) {
        float f = fixedZ ? 0.0F : rectangle.zIndex;
        if (rectangle.hasShadow()) {
            this.drawRectangle(rectangle, rectangle.shadowOffset(), f, rectangle.shadowColor(), vertexConsumer, light, matrix);
            f += fixedZ ? 0.0F : 0.03F;
        }

        this.drawRectangle(rectangle, 0.0F, f, rectangle.color, vertexConsumer, light, matrix);
    }

    private void drawRectangle(
        BakedGlyph.Rectangle rectangle, float shadowOffset, float zOffset, int color, VertexConsumer vertexConsumer, int light, Matrix4f matrix
    ) {
        vertexConsumer.vertex(matrix, rectangle.minX + shadowOffset, rectangle.maxY + shadowOffset, zOffset)
            .color(color)
            .texture(this.minU, this.minV)
            .light(light);
        vertexConsumer.vertex(matrix, rectangle.maxX + shadowOffset, rectangle.maxY + shadowOffset, zOffset)
            .color(color)
            .texture(this.minU, this.maxV)
            .light(light);
        vertexConsumer.vertex(matrix, rectangle.maxX + shadowOffset, rectangle.minY + shadowOffset, zOffset)
            .color(color)
            .texture(this.maxU, this.maxV)
            .light(light);
        vertexConsumer.vertex(matrix, rectangle.minX + shadowOffset, rectangle.minY + shadowOffset, zOffset)
            .color(color)
            .texture(this.maxU, this.minV)
            .light(light);
    }

    @Override
    public Glyph method_73398() {
        return this.field_62142;
    }

    @Override
    public class_11767 method_73399(float f, float g, int i, int j, Style style, float h, float k) {
        return new BakedGlyph.DrawnGlyph(f, g, i, j, this, style, h, k);
    }

    @Override
    public class_11767 method_73406(float f, float g, float h, float i, float j, int k, int l, float m) {
        return new BakedGlyph.Rectangle(this, f, g, h, i, j, k, l, m);
    }

    @Environment(EnvType.CLIENT)
    record DrawnGlyph(float x, float y, int color, int shadowColor, BakedGlyph glyph, Style style, float boldOffset, float shadowOffset) implements class_11767 {
        @Override
        public float getEffectiveMinX() {
            return this.glyph.getEffectiveMinX(this);
        }

        @Override
        public float getEffectiveMinY() {
            return this.glyph.getEffectiveMinY(this);
        }

        @Override
        public float getEffectiveMaxX() {
            return this.glyph.getEffectiveMaxX(this);
        }

        @Override
        public float getEffectiveMaxY() {
            return this.glyph.getEffectiveMaxY(this);
        }

        boolean hasShadow() {
            return this.shadowColor() != 0;
        }

        @Override
        public void method_73403(Matrix4f matrix4f, VertexConsumer vertexConsumer, int i, boolean bl) {
            this.glyph.draw(this, matrix4f, vertexConsumer, i, bl);
        }

        @Override
        public RenderLayer method_73401(TextRenderer.TextLayerType textLayerType) {
            return this.glyph.textRenderLayers.getRenderLayer(textLayerType);
        }

        @Nullable
        @Override
        public GpuTextureView textureView() {
            return this.glyph.gpuTexture;
        }

        @Override
        public RenderPipeline method_73400() {
            return this.glyph.textRenderLayers.guiPipeline();
        }
    }

    @Environment(EnvType.CLIENT)
    record Rectangle(BakedGlyph glyph, float minX, float minY, float maxX, float maxY, float zIndex, int color, int shadowColor, float shadowOffset)
        implements class_11767 {
        @Override
        public float getEffectiveMinX() {
            return this.minX;
        }

        @Override
        public float getEffectiveMinY() {
            return this.minY;
        }

        @Override
        public float getEffectiveMaxX() {
            return this.maxX + (this.hasShadow() ? this.shadowOffset : 0.0F);
        }

        @Override
        public float getEffectiveMaxY() {
            return this.maxY + (this.hasShadow() ? this.shadowOffset : 0.0F);
        }

        boolean hasShadow() {
            return this.shadowColor() != 0;
        }

        @Override
        public void method_73403(Matrix4f matrix4f, VertexConsumer vertexConsumer, int i, boolean bl) {
            this.glyph.drawRectangle(this, matrix4f, vertexConsumer, i, false);
        }

        @Override
        public RenderLayer method_73401(TextRenderer.TextLayerType textLayerType) {
            return this.glyph.textRenderLayers.getRenderLayer(textLayerType);
        }

        @Nullable
        @Override
        public GpuTextureView textureView() {
            return this.glyph.gpuTexture;
        }

        @Override
        public RenderPipeline method_73400() {
            return this.glyph.textRenderLayers.guiPipeline();
        }
    }
}

