package net.minecraft.client.gui;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public abstract class GuiElement {
    public static final Identifier BACKGROUND_LOCATION = new Identifier("textures/gui/options_background.png");
    public static final Identifier STATS_ICONS_LOCATION = new Identifier("textures/gui/container/stats_icons.png");
    public static final Identifier ICONS_LOCATION = new Identifier("textures/gui/icons.png");
    protected float drawOffset;

    protected void drawHorizontalLine(int i, int j, int k, int l) {
        if (j < i) {
            int m = i;
            i = j;
            j = m;
        }

        fill(i, k, j + 1, k + 1, l);
    }

    protected void drawVerticalLine(int i, int j, int k, int l) {
        if (k < j) {
            int m = j;
            j = k;
            k = m;
        }

        fill(i, j + 1, i + 1, k, l);
    }

    public static void fill(int i, int j, int k, int l, int m) {
        if (i < k) {
            int n = i;
            i = k;
            k = n;
        }

        if (j < l) {
            int o = j;
            j = l;
            l = o;
        }

        float f = (m >> 24 & 0xFF) / 255.0F;
        float g = (m >> 16 & 0xFF) / 255.0F;
        float h = (m >> 8 & 0xFF) / 255.0F;
        float p = (m & 0xFF) / 255.0F;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        GlStateManager.enableBlend();
        GlStateManager.disableBoundTexture();
        GlStateManager.blendFunc(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.color(g, h, p, f);
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION);
        bufferBuilder.vertex(i, l, 0.0).nextVertex();
        bufferBuilder.vertex(k, l, 0.0).nextVertex();
        bufferBuilder.vertex(k, j, 0.0).nextVertex();
        bufferBuilder.vertex(i, j, 0.0).nextVertex();
        tessellator.end();
        GlStateManager.enableBoundTexture();
        GlStateManager.disableBlend();
    }

    protected void fillGradient(int i, int j, int k, int l, int m, int n) {
        float f = (m >> 24 & 0xFF) / 255.0F;
        float g = (m >> 16 & 0xFF) / 255.0F;
        float h = (m >> 8 & 0xFF) / 255.0F;
        float o = (m & 0xFF) / 255.0F;
        float p = (n >> 24 & 0xFF) / 255.0F;
        float q = (n >> 16 & 0xFF) / 255.0F;
        float r = (n >> 8 & 0xFF) / 255.0F;
        float s = (n & 0xFF) / 255.0F;
        GlStateManager.disableBoundTexture();
        GlStateManager.enableBlend();
        GlStateManager.disableAlphaFunc();
        GlStateManager.blendFunc(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.shadeModel(7425);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_COLOR);
        bufferBuilder.vertex(k, j, this.drawOffset).color(g, h, o, f).nextVertex();
        bufferBuilder.vertex(i, j, this.drawOffset).color(g, h, o, f).nextVertex();
        bufferBuilder.vertex(i, l, this.drawOffset).color(q, r, s, p).nextVertex();
        bufferBuilder.vertex(k, l, this.drawOffset).color(q, r, s, p).nextVertex();
        tessellator.end();
        GlStateManager.shadeModel(7424);
        GlStateManager.disableBlend();
        GlStateManager.enableAlphaFunc();
        GlStateManager.enableBoundTexture();
    }

    public void drawCenteredString(TextRenderer textRenderer, String string, int i, int j, int k) {
        textRenderer.drawWithShadow(string, i - textRenderer.getWidth(string) / 2, j, k);
    }

    public void drawRightAlignedString(TextRenderer textRenderer, String string, int i, int j, int k) {
        textRenderer.drawWithShadow(string, i - textRenderer.getWidth(string), j, k);
    }

    public void drawString(TextRenderer textRenderer, String string, int i, int j, int k) {
        textRenderer.drawWithShadow(string, i, j, k);
    }

    public void drawTexture(int i, int j, int k, int l, int m, int n) {
        float f = 0.00390625F;
        float g = 0.00390625F;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(i + 0, j + n, this.drawOffset).texture((k + 0) * 0.00390625F, (l + n) * 0.00390625F).nextVertex();
        bufferBuilder.vertex(i + m, j + n, this.drawOffset).texture((k + m) * 0.00390625F, (l + n) * 0.00390625F).nextVertex();
        bufferBuilder.vertex(i + m, j + 0, this.drawOffset).texture((k + m) * 0.00390625F, (l + 0) * 0.00390625F).nextVertex();
        bufferBuilder.vertex(i + 0, j + 0, this.drawOffset).texture((k + 0) * 0.00390625F, (l + 0) * 0.00390625F).nextVertex();
        tessellator.end();
    }

    public void m_81638430(int i, int j, int k, int l, int m, int n, float f) {
        float g = 1.0F / f;
        float h = 0.00390625F;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(i + 0, j + n, this.drawOffset).texture((k + 0) * g, (l + n) * 0.00390625F).nextVertex();
        bufferBuilder.vertex(i + m, j + n, this.drawOffset).texture((k + m) * g, (l + n) * 0.00390625F).nextVertex();
        bufferBuilder.vertex(i + m, j + 0, this.drawOffset).texture((k + m) * g, (l + 0) * 0.00390625F).nextVertex();
        bufferBuilder.vertex(i + 0, j + 0, this.drawOffset).texture((k + 0) * g, (l + 0) * 0.00390625F).nextVertex();
        tessellator.end();
    }

    public void drawTexture(float f, float g, int i, int j, int k, int l) {
        float h = 0.00390625F;
        float m = 0.00390625F;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(f + 0.0F, g + l, this.drawOffset).texture((i + 0) * 0.00390625F, (j + l) * 0.00390625F).nextVertex();
        bufferBuilder.vertex(f + k, g + l, this.drawOffset).texture((i + k) * 0.00390625F, (j + l) * 0.00390625F).nextVertex();
        bufferBuilder.vertex(f + k, g + 0.0F, this.drawOffset).texture((i + k) * 0.00390625F, (j + 0) * 0.00390625F).nextVertex();
        bufferBuilder.vertex(f + 0.0F, g + 0.0F, this.drawOffset).texture((i + 0) * 0.00390625F, (j + 0) * 0.00390625F).nextVertex();
        tessellator.end();
    }

    public void drawSprite(int i, int j, TextureAtlasSprite textureAtlasSprite, int k, int l) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(i + 0, j + l, this.drawOffset).texture(textureAtlasSprite.getUMin(), textureAtlasSprite.getVMax()).nextVertex();
        bufferBuilder.vertex(i + k, j + l, this.drawOffset).texture(textureAtlasSprite.getUMax(), textureAtlasSprite.getVMax()).nextVertex();
        bufferBuilder.vertex(i + k, j + 0, this.drawOffset).texture(textureAtlasSprite.getUMax(), textureAtlasSprite.getVMin()).nextVertex();
        bufferBuilder.vertex(i + 0, j + 0, this.drawOffset).texture(textureAtlasSprite.getUMin(), textureAtlasSprite.getVMin()).nextVertex();
        tessellator.end();
    }

    public static void drawTexture(int i, int j, float f, float g, int k, int l, float h, float m) {
        float n = 1.0F / h;
        float o = 1.0F / m;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(i, j + l, 0.0).texture(f * n, (g + l) * o).nextVertex();
        bufferBuilder.vertex(i + k, j + l, 0.0).texture((f + k) * n, (g + l) * o).nextVertex();
        bufferBuilder.vertex(i + k, j, 0.0).texture((f + k) * n, g * o).nextVertex();
        bufferBuilder.vertex(i, j, 0.0).texture(f * n, g * o).nextVertex();
        tessellator.end();
    }

    public static void drawTexture(int i, int j, float f, float g, int k, int l, int m, int n, float h, float o) {
        float p = 1.0F / h;
        float q = 1.0F / o;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(i, j + n, 0.0).texture(f * p, (g + l) * q).nextVertex();
        bufferBuilder.vertex(i + m, j + n, 0.0).texture((f + k) * p, (g + l) * q).nextVertex();
        bufferBuilder.vertex(i + m, j, 0.0).texture((f + k) * p, g * q).nextVertex();
        bufferBuilder.vertex(i, j, 0.0).texture(f * p, g * q).nextVertex();
        tessellator.end();
    }
}

