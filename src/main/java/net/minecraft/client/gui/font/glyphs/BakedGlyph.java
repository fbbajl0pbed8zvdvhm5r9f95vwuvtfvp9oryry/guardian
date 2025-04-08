package net.minecraft.client.gui.font.glyphs;

import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GlyphRenderState;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.GuiTextRenderState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Style;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class BakedGlyph {
    public static final float Z_FIGHTER = 0.001F;
    private final GlyphRenderTypes renderTypes;
    @Nullable
    private final GpuTexture texture;
    private final float u0;
    private final float u1;
    private final float v0;
    private final float v1;
    private final float left;
    private final float right;
    private final float up;
    private final float down;

    public BakedGlyph(
        GlyphRenderTypes glyphRenderTypes, @Nullable GpuTexture gpuTexture, float f, float g, float h, float i, float j, float k, float l, float m
    ) {
        this.renderTypes = glyphRenderTypes;
        this.texture = gpuTexture;
        this.u0 = f;
        this.u1 = g;
        this.v0 = h;
        this.v1 = i;
        this.left = j;
        this.right = k;
        this.up = l;
        this.down = m;
    }

    public void renderChar(BakedGlyph.GlyphInstance glyphInstance, Matrix4f matrix4f, VertexConsumer vertexConsumer, int i) {
        Style style = glyphInstance.style();
        boolean bl = style.isItalic();
        float f = glyphInstance.x();
        float g = glyphInstance.y();
        int j = glyphInstance.color();
        int k = glyphInstance.shadowColor();
        boolean bl2 = style.isBold();
        if (glyphInstance.hasShadow()) {
            this.render(bl, f + glyphInstance.shadowOffset(), g + glyphInstance.shadowOffset(), matrix4f, vertexConsumer, k, bl2, i);
            this.render(bl, f, g, 0.003F, matrix4f, vertexConsumer, j, bl2, i);
        } else {
            this.render(bl, f, g, matrix4f, vertexConsumer, j, bl2, i);
        }

        if (bl2) {
            if (glyphInstance.hasShadow()) {
                this.render(
                    bl,
                    f + glyphInstance.boldOffset() + glyphInstance.shadowOffset(),
                    g + glyphInstance.shadowOffset(),
                    0.001F,
                    matrix4f,
                    vertexConsumer,
                    k,
                    true,
                    i
                );
                this.render(bl, f + glyphInstance.boldOffset(), g, 0.003F, matrix4f, vertexConsumer, j, true, i);
            } else {
                this.render(bl, f + glyphInstance.boldOffset(), g, matrix4f, vertexConsumer, j, true, i);
            }
        }
    }

    private void render(boolean bl, float f, float g, Matrix4f matrix4f, VertexConsumer vertexConsumer, int i, boolean bl2, int j) {
        this.render(bl, f, g, 0.0F, matrix4f, vertexConsumer, i, bl2, j);
    }

    private void render(boolean bl, float f, float g, float h, Matrix4f matrix4f, VertexConsumer vertexConsumer, int i, boolean bl2, int j) {
        float k = f + this.left;
        float l = f + this.right;
        float m = g + this.up;
        float n = g + this.down;
        float o = bl ? 1.0F - 0.25F * this.up : 0.0F;
        float p = bl ? 1.0F - 0.25F * this.down : 0.0F;
        float q = bl2 ? 0.1F : 0.0F;
        vertexConsumer.addVertex(matrix4f, k + o - q, m - q, h).setColor(i).setUv(this.u0, this.v0).setLight(j);
        vertexConsumer.addVertex(matrix4f, k + p - q, n + q, h).setColor(i).setUv(this.u0, this.v1).setLight(j);
        vertexConsumer.addVertex(matrix4f, l + p + q, n + q, h).setColor(i).setUv(this.u1, this.v1).setLight(j);
        vertexConsumer.addVertex(matrix4f, l + o + q, m - q, h).setColor(i).setUv(this.u1, this.v0).setLight(j);
    }

    public void renderEffect(BakedGlyph.Effect effect, Matrix4f matrix4f, VertexConsumer vertexConsumer, int i) {
        if (effect.hasShadow()) {
            this.buildEffect(effect, effect.shadowOffset(), 0.0F, effect.shadowColor(), vertexConsumer, i, matrix4f);
            this.buildEffect(effect, 0.0F, 0.003F, effect.color, vertexConsumer, i, matrix4f);
        } else {
            this.buildEffect(effect, 0.0F, 0.0F, effect.color, vertexConsumer, i, matrix4f);
        }
    }

    private void buildEffect(BakedGlyph.Effect effect, float f, float g, int i, VertexConsumer vertexConsumer, int j, Matrix4f matrix4f) {
        vertexConsumer.addVertex(matrix4f, effect.x0 + f, effect.y1 + f, effect.depth + g).setColor(i).setUv(this.u0, this.v0).setLight(j);
        vertexConsumer.addVertex(matrix4f, effect.x1 + f, effect.y1 + f, effect.depth + g).setColor(i).setUv(this.u0, this.v1).setLight(j);
        vertexConsumer.addVertex(matrix4f, effect.x1 + f, effect.y0 + f, effect.depth + g).setColor(i).setUv(this.u1, this.v1).setLight(j);
        vertexConsumer.addVertex(matrix4f, effect.x0 + f, effect.y0 + f, effect.depth + g).setColor(i).setUv(this.u1, this.v0).setLight(j);
    }

    public void extractChar(
        GuiRenderState guiRenderState, RenderType renderType, BakedGlyph.GlyphInstance glyphInstance, boolean bl, GuiTextRenderState guiTextRenderState
    ) {
        Style style = glyphInstance.style();
        boolean bl2 = style.isItalic();
        float f = glyphInstance.x() + (bl ? glyphInstance.shadowOffset() : 0.0F);
        float g = glyphInstance.y() + (bl ? glyphInstance.shadowOffset() : 0.0F);
        int i = bl ? glyphInstance.shadowColor() : glyphInstance.color();
        boolean bl3 = style.isBold();
        this.extract(guiRenderState, renderType, bl2, f, g, i, bl, bl3, guiTextRenderState);
        if (bl3) {
            this.extract(guiRenderState, renderType, bl2, f + glyphInstance.boldOffset(), g, i, bl, true, guiTextRenderState);
        }
    }

    private void extract(
        GuiRenderState guiRenderState,
        RenderType renderType,
        boolean bl,
        float f,
        float g,
        int i,
        boolean bl2,
        boolean bl3,
        GuiTextRenderState guiTextRenderState
    ) {
        float h = f + this.left;
        float j = f + this.right;
        float k = g + this.up;
        float l = g + this.down;
        float m = bl ? 1.0F - 0.25F * this.up : 0.0F;
        float n = bl ? 1.0F - 0.25F * this.down : 0.0F;
        float o = bl3 ? 0.1F : 0.0F;
        guiRenderState.submitGuiElement(
            new GlyphRenderState(
                renderType.getRenderPipeline(),
                TextureSetup.singleTextureWithLightmap(this.texture),
                guiTextRenderState.pose(),
                h - o,
                k - o,
                j + o,
                l + o,
                m,
                n,
                bl2 ? guiTextRenderState.textShadowZ() : guiTextRenderState.textZ(),
                this.u0,
                this.u1,
                this.v0,
                this.v1,
                i,
                guiTextRenderState.textRenderState().packedLightCoords(),
                guiTextRenderState.layer(),
                guiTextRenderState.scissorArea()
            )
        );
    }

    public void extractEffect(GuiRenderState guiRenderState, RenderType renderType, BakedGlyph.Effect effect, boolean bl, GuiTextRenderState guiTextRenderState) {
        float f = bl ? effect.shadowOffset() : 0.0F;
        guiRenderState.submitGuiElement(
            new GlyphRenderState(
                renderType.getRenderPipeline(),
                TextureSetup.singleTextureWithLightmap(this.texture),
                guiTextRenderState.pose(),
                effect.x0 + f,
                effect.y0 + f,
                effect.x1 + f,
                effect.y1 + f,
                0.0F,
                0.0F,
                bl ? guiTextRenderState.effectShadowZ() : guiTextRenderState.effectZ(),
                this.u0,
                this.u1,
                this.v0,
                this.v1,
                bl ? effect.shadowColor() : effect.color(),
                guiTextRenderState.textRenderState().packedLightCoords(),
                guiTextRenderState.layer(),
                guiTextRenderState.scissorArea()
            )
        );
    }

    public void extractBackground(GuiRenderState guiRenderState, RenderType renderType, BakedGlyph.Effect effect, GuiTextRenderState guiTextRenderState) {
        guiRenderState.submitGuiElement(
            new GlyphRenderState(
                renderType.getRenderPipeline(),
                TextureSetup.singleTextureWithLightmap(this.texture),
                guiTextRenderState.pose(),
                effect.x0,
                effect.y0,
                effect.x1,
                effect.y1,
                0.0F,
                0.0F,
                guiTextRenderState.backgroundZ(),
                this.u0,
                this.u1,
                this.v0,
                this.v1,
                effect.color,
                guiTextRenderState.textRenderState().packedLightCoords(),
                guiTextRenderState.layer(),
                guiTextRenderState.scissorArea()
            )
        );
    }

    public RenderType renderType(Font.DisplayMode displayMode) {
        return this.renderTypes.select(displayMode);
    }

    @Environment(EnvType.CLIENT)
    public record Effect(float x0, float y0, float x1, float y1, float depth, int color, int shadowColor, float shadowOffset) {
        public Effect(float f, float g, float h, float i, float j, int k) {
            this(f, g, h, i, j, k, 0, 0.0F);
        }

        boolean hasShadow() {
            return this.shadowColor() != 0;
        }
    }

    @Environment(EnvType.CLIENT)
    public record GlyphInstance(float x, float y, int color, int shadowColor, BakedGlyph glyph, Style style, float boldOffset, float shadowOffset) {
        boolean hasShadow() {
            return this.shadowColor() != 0;
        }
    }
}

