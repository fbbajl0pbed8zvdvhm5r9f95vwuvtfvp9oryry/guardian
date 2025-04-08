package net.minecraft.client.font;

import com.mojang.blaze3d.textures.GpuTexture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.render.state.GlyphGuiElementRenderState;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.TextGuiElementRenderState;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.text.Style;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class BakedGlyph {
    public static final float field_55098 = 0.001F;
    private final TextRenderLayerSet textRenderLayers;
    @Nullable
    private final GpuTexture gpuTexture;
    private final float minU;
    private final float maxU;
    private final float minV;
    private final float maxV;
    private final float minX;
    private final float maxX;
    private final float minY;
    private final float maxY;

    public BakedGlyph(
        TextRenderLayerSet textRenderLayers,
        @Nullable GpuTexture gpuTexture,
        float minU,
        float maxU,
        float minV,
        float maxV,
        float minX,
        float maxX,
        float minY,
        float maxY
    ) {
        this.textRenderLayers = textRenderLayers;
        this.gpuTexture = gpuTexture;
        this.minU = minU;
        this.maxU = maxU;
        this.minV = minV;
        this.maxV = maxV;
        this.minX = minX;
        this.maxX = maxX;
        this.minY = minY;
        this.maxY = maxY;
    }

    public void draw(BakedGlyph.DrawnGlyph glyph, Matrix4f matrix, VertexConsumer vertexConsumer, int light) {
        Style style = glyph.style();
        boolean bl = style.isItalic();
        float f = glyph.x();
        float g = glyph.y();
        int i = glyph.color();
        int j = glyph.shadowColor();
        boolean bl2 = style.isBold();
        if (glyph.hasShadow()) {
            this.draw(bl, f + glyph.shadowOffset(), g + glyph.shadowOffset(), matrix, vertexConsumer, j, bl2, light);
            this.draw(bl, f, g, 0.003F, matrix, vertexConsumer, i, bl2, light);
        } else {
            this.draw(bl, f, g, matrix, vertexConsumer, i, bl2, light);
        }

        if (bl2) {
            if (glyph.hasShadow()) {
                this.draw(bl, f + glyph.boldOffset() + glyph.shadowOffset(), g + glyph.shadowOffset(), 0.001F, matrix, vertexConsumer, j, true, light);
                this.draw(bl, f + glyph.boldOffset(), g, 0.003F, matrix, vertexConsumer, i, true, light);
            } else {
                this.draw(bl, f + glyph.boldOffset(), g, matrix, vertexConsumer, i, true, light);
            }
        }
    }

    private void draw(boolean italic, float x, float y, Matrix4f matrix, VertexConsumer vertexConsumer, int color, boolean bold, int light) {
        this.draw(italic, x, y, 0.0F, matrix, vertexConsumer, color, bold, light);
    }

    private void draw(boolean italic, float x, float y, float z, Matrix4f matrix, VertexConsumer vertexConsumer, int color, boolean bold, int light) {
        float f = x + this.minX;
        float g = x + this.maxX;
        float h = y + this.minY;
        float i = y + this.maxY;
        float j = italic ? 1.0F - 0.25F * this.minY : 0.0F;
        float k = italic ? 1.0F - 0.25F * this.maxY : 0.0F;
        float l = bold ? 0.1F : 0.0F;
        vertexConsumer.vertex(matrix, f + j - l, h - l, z).color(color).texture(this.minU, this.minV).light(light);
        vertexConsumer.vertex(matrix, f + k - l, i + l, z).color(color).texture(this.minU, this.maxV).light(light);
        vertexConsumer.vertex(matrix, g + k + l, i + l, z).color(color).texture(this.maxU, this.maxV).light(light);
        vertexConsumer.vertex(matrix, g + j + l, h - l, z).color(color).texture(this.maxU, this.minV).light(light);
    }

    public void drawRectangle(BakedGlyph.Rectangle rectangle, Matrix4f matrix, VertexConsumer vertexConsumer, int light) {
        if (rectangle.hasShadow()) {
            this.drawRectangle(rectangle, rectangle.shadowOffset(), 0.0F, rectangle.shadowColor(), vertexConsumer, light, matrix);
            this.drawRectangle(rectangle, 0.0F, 0.003F, rectangle.color, vertexConsumer, light, matrix);
        } else {
            this.drawRectangle(rectangle, 0.0F, 0.0F, rectangle.color, vertexConsumer, light, matrix);
        }
    }

    private void drawRectangle(
        BakedGlyph.Rectangle rectangle, float shadowOffset, float zOffset, int color, VertexConsumer vertexConsumer, int light, Matrix4f matrix
    ) {
        vertexConsumer.vertex(matrix, rectangle.minX + shadowOffset, rectangle.maxY + shadowOffset, rectangle.zIndex + zOffset)
            .color(color)
            .texture(this.minU, this.minV)
            .light(light);
        vertexConsumer.vertex(matrix, rectangle.maxX + shadowOffset, rectangle.maxY + shadowOffset, rectangle.zIndex + zOffset)
            .color(color)
            .texture(this.minU, this.maxV)
            .light(light);
        vertexConsumer.vertex(matrix, rectangle.maxX + shadowOffset, rectangle.minY + shadowOffset, rectangle.zIndex + zOffset)
            .color(color)
            .texture(this.maxU, this.maxV)
            .light(light);
        vertexConsumer.vertex(matrix, rectangle.minX + shadowOffset, rectangle.minY + shadowOffset, rectangle.zIndex + zOffset)
            .color(color)
            .texture(this.maxU, this.minV)
            .light(light);
    }

    public void addGlyphToGui(
        GuiRenderState guiState, RenderLayer layer, BakedGlyph.DrawnGlyph drawnGlyph, boolean shadow, TextGuiElementRenderState textElementState
    ) {
        Style style = drawnGlyph.style();
        boolean bl = style.isItalic();
        float f = drawnGlyph.x() + (shadow ? drawnGlyph.shadowOffset() : 0.0F);
        float g = drawnGlyph.y() + (shadow ? drawnGlyph.shadowOffset() : 0.0F);
        int i = shadow ? drawnGlyph.shadowColor() : drawnGlyph.color();
        boolean bl2 = style.isBold();
        this.addGlyphToGui(guiState, layer, bl, f, g, i, shadow, bl2, textElementState);
        if (bl2) {
            this.addGlyphToGui(guiState, layer, bl, f + drawnGlyph.boldOffset(), g, i, shadow, true, textElementState);
        }
    }

    private void addGlyphToGui(
        GuiRenderState guiState,
        RenderLayer layer,
        boolean italic,
        float x,
        float y,
        int color,
        boolean shadow,
        boolean bold,
        TextGuiElementRenderState textElementState
    ) {
        float f = x + this.minX;
        float g = x + this.maxX;
        float h = y + this.minY;
        float i = y + this.maxY;
        float j = italic ? 1.0F - 0.25F * this.minY : 0.0F;
        float k = italic ? 1.0F - 0.25F * this.maxY : 0.0F;
        float l = bold ? 0.1F : 0.0F;
        guiState.addSimpleElement(
            new GlyphGuiElementRenderState(
                layer.getPipeline(),
                TextureSetup.of(this.gpuTexture),
                textElementState.pose(),
                f - l,
                h - l,
                g + l,
                i + l,
                j,
                k,
                shadow ? textElementState.textShadowZ() : textElementState.textZ(),
                this.minU,
                this.maxU,
                this.minV,
                this.maxV,
                color,
                textElementState.textRenderState().packedLightCoords(),
                textElementState.layer(),
                textElementState.scissorArea()
            )
        );
    }

    public void addEffectToGui(
        GuiRenderState guiState, RenderLayer layer, BakedGlyph.Rectangle rect, boolean shadow, TextGuiElementRenderState textElementState
    ) {
        float f = shadow ? rect.shadowOffset() : 0.0F;
        guiState.addSimpleElement(
            new GlyphGuiElementRenderState(
                layer.getPipeline(),
                TextureSetup.of(this.gpuTexture),
                textElementState.pose(),
                rect.minX + f,
                rect.minY + f,
                rect.maxX + f,
                rect.maxY + f,
                0.0F,
                0.0F,
                shadow ? textElementState.effectShadowZ() : textElementState.effectZ(),
                this.minU,
                this.maxU,
                this.minV,
                this.maxV,
                shadow ? rect.shadowColor() : rect.color(),
                textElementState.textRenderState().packedLightCoords(),
                textElementState.layer(),
                textElementState.scissorArea()
            )
        );
    }

    public void addBackgroundToGui(GuiRenderState guiState, RenderLayer layer, BakedGlyph.Rectangle rect, TextGuiElementRenderState textElementState) {
        guiState.addSimpleElement(
            new GlyphGuiElementRenderState(
                layer.getPipeline(),
                TextureSetup.of(this.gpuTexture),
                textElementState.pose(),
                rect.minX,
                rect.minY,
                rect.maxX,
                rect.maxY,
                0.0F,
                0.0F,
                textElementState.backgroundZ(),
                this.minU,
                this.maxU,
                this.minV,
                this.maxV,
                rect.color,
                textElementState.textRenderState().packedLightCoords(),
                textElementState.layer(),
                textElementState.scissorArea()
            )
        );
    }

    public RenderLayer getLayer(TextRenderer.TextLayerType layerType) {
        return this.textRenderLayers.getRenderLayer(layerType);
    }

    @Environment(EnvType.CLIENT)
    public record DrawnGlyph(float x, float y, int color, int shadowColor, BakedGlyph glyph, Style style, float boldOffset, float shadowOffset) {
        boolean hasShadow() {
            return this.shadowColor() != 0;
        }
    }

    @Environment(EnvType.CLIENT)
    public record Rectangle(float minX, float minY, float maxX, float maxY, float zIndex, int color, int shadowColor, float shadowOffset) {
        public Rectangle(float minX, float minY, float maxX, float maxY, float zIndex, int color) {
            this(minX, minY, maxX, maxY, zIndex, color, 0, 0.0F);
        }

        boolean hasShadow() {
            return this.shadowColor() != 0;
        }
    }
}

