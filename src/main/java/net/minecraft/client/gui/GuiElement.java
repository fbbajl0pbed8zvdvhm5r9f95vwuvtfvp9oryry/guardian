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
    protected int drawOffset;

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

    public static void drawSprite(int i, int j, int k, int l, int m, TextureAtlasSprite textureAtlasSprite) {
        m_81638430(
            i, i + l, j, j + m, k, textureAtlasSprite.getUMin(), textureAtlasSprite.getUMax(), textureAtlasSprite.getVMin(), textureAtlasSprite.getVMax()
        );
    }

    public void drawTexture(int i, int j, int k, int l, int m, int n) {
        drawTexture(i, j, this.drawOffset, k, l, m, n, 256, 256);
    }

    public static void drawTexture(int i, int j, int k, float f, float g, int l, int m, int n, int o) {
        m_78994239(i, i + l, j, j + m, k, l, m, f, g, o, n);
    }

    public static void drawTexture(int i, int j, int k, int l, float f, float g, int m, int n, int o, int p) {
        m_78994239(i, i + k, j, j + l, 0, m, n, f, g, o, p);
    }

    public static void drawTexture(int i, int j, float f, float g, int k, int l, int m, int n) {
        drawTexture(i, j, k, l, f, g, k, l, m, n);
    }

    private static void m_78994239(int i, int j, int k, int l, int m, int n, int o, float f, float g, int p, int q) {
        m_81638430(i, j, k, l, m, (f + 0.0F) / p, (f + n) / p, (g + 0.0F) / q, (g + o) / q);
    }

    protected static void m_81638430(int i, int j, int k, int l, int m, float f, float g, float h, float n) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(i, l, m).texture(f, n).nextVertex();
        bufferBuilder.vertex(j, l, m).texture(g, n).nextVertex();
        bufferBuilder.vertex(j, k, m).texture(g, h).nextVertex();
        bufferBuilder.vertex(i, k, m).texture(f, h).nextVertex();
        tessellator.end();
    }
}

