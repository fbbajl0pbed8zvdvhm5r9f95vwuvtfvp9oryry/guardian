package net.minecraft.client.gui;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public abstract class DrawableHelper {
    /**
     * The texture used by options for background.
     */
    public static final Identifier OPTIONS_BACKGROUND_TEXTURE = new Identifier("textures/gui/options_background.png");
    /**
     * The texture of icons used in the stats screen.
     */
    public static final Identifier STATS_ICON_TEXTURE = new Identifier("textures/gui/container/stats_icons.png");
    /**
     * The texture of various icons and widgets used for rendering ingame indicators.
     */
    public static final Identifier GUI_ICONS_TEXTURE = new Identifier("textures/gui/icons.png");
    protected float zOffset;

    protected void drawHorizontalLine(int x1, int x2, int y, int color) {
        if (x2 < x1) {
            int i = x1;
            x1 = x2;
            x2 = i;
        }

        fill(x1, y, x2 + 1, y + 1, color);
    }

    protected void drawVerticalLine(int x, int y1, int y2, int color) {
        if (y2 < y1) {
            int i = y1;
            y1 = y2;
            y2 = i;
        }

        fill(x, y1 + 1, x + 1, y2, color);
    }

    public static void fill(int x1, int y1, int x2, int y2, int color) {
        if (x1 < x2) {
            int i = x1;
            x1 = x2;
            x2 = i;
        }

        if (y1 < y2) {
            int j = y1;
            y1 = y2;
            y2 = j;
        }

        float f = (color >> 24 & 0xFF) / 255.0F;
        float g = (color >> 16 & 0xFF) / 255.0F;
        float h = (color >> 8 & 0xFF) / 255.0F;
        float k = (color & 0xFF) / 255.0F;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture();
        GlStateManager.method_12288(
            GlStateManager.class_2870.SRC_ALPHA, GlStateManager.class_2866.ONE_MINUS_SRC_ALPHA, GlStateManager.class_2870.ONE, GlStateManager.class_2866.ZERO
        );
        GlStateManager.color(g, h, k, f);
        bufferBuilder.begin(7, VertexFormats.POSITION);
        bufferBuilder.vertex(x1, y2, 0.0).next();
        bufferBuilder.vertex(x2, y2, 0.0).next();
        bufferBuilder.vertex(x2, y1, 0.0).next();
        bufferBuilder.vertex(x1, y1, 0.0).next();
        tessellator.draw();
        GlStateManager.enableTexture();
        GlStateManager.disableBlend();
    }

    protected void fillGradient(int x1, int y1, int x2, int y2, int color1, int color2) {
        float f = (color1 >> 24 & 0xFF) / 255.0F;
        float g = (color1 >> 16 & 0xFF) / 255.0F;
        float h = (color1 >> 8 & 0xFF) / 255.0F;
        float i = (color1 & 0xFF) / 255.0F;
        float j = (color2 >> 24 & 0xFF) / 255.0F;
        float k = (color2 >> 16 & 0xFF) / 255.0F;
        float l = (color2 >> 8 & 0xFF) / 255.0F;
        float m = (color2 & 0xFF) / 255.0F;
        GlStateManager.disableTexture();
        GlStateManager.enableBlend();
        GlStateManager.disableAlphaTest();
        GlStateManager.method_12288(
            GlStateManager.class_2870.SRC_ALPHA, GlStateManager.class_2866.ONE_MINUS_SRC_ALPHA, GlStateManager.class_2870.ONE, GlStateManager.class_2866.ZERO
        );
        GlStateManager.shadeModel(7425);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, VertexFormats.POSITION_COLOR);
        bufferBuilder.vertex(x2, y1, this.zOffset).color(g, h, i, f).next();
        bufferBuilder.vertex(x1, y1, this.zOffset).color(g, h, i, f).next();
        bufferBuilder.vertex(x1, y2, this.zOffset).color(k, l, m, j).next();
        bufferBuilder.vertex(x2, y2, this.zOffset).color(k, l, m, j).next();
        tessellator.draw();
        GlStateManager.shadeModel(7424);
        GlStateManager.disableBlend();
        GlStateManager.enableAlphaTest();
        GlStateManager.enableTexture();
    }

    public void drawCenteredString(TextRenderer textRenderer, String text, int centerX, int y, int color) {
        textRenderer.drawWithShadow(text, centerX - textRenderer.getStringWidth(text) / 2, y, color);
    }

    public void drawWithShadow(TextRenderer textRenderer, String text, int x, int y, int color) {
        textRenderer.drawWithShadow(text, x, y, color);
    }

    public void drawTexture(int x, int y, int u, int v, int width, int height) {
        float f = 0.00390625F;
        float g = 0.00390625F;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, VertexFormats.POSITION_TEXTURE);
        bufferBuilder.vertex(x + 0, y + height, this.zOffset).texture((u + 0) * 0.00390625F, (v + height) * 0.00390625F).next();
        bufferBuilder.vertex(x + width, y + height, this.zOffset).texture((u + width) * 0.00390625F, (v + height) * 0.00390625F).next();
        bufferBuilder.vertex(x + width, y + 0, this.zOffset).texture((u + width) * 0.00390625F, (v + 0) * 0.00390625F).next();
        bufferBuilder.vertex(x + 0, y + 0, this.zOffset).texture((u + 0) * 0.00390625F, (v + 0) * 0.00390625F).next();
        tessellator.draw();
    }

    public void drawTexture(float x, float y, int u, int v, int width, int height) {
        float f = 0.00390625F;
        float g = 0.00390625F;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, VertexFormats.POSITION_TEXTURE);
        bufferBuilder.vertex(x + 0.0F, y + height, this.zOffset).texture((u + 0) * 0.00390625F, (v + height) * 0.00390625F).next();
        bufferBuilder.vertex(x + width, y + height, this.zOffset).texture((u + width) * 0.00390625F, (v + height) * 0.00390625F).next();
        bufferBuilder.vertex(x + width, y + 0.0F, this.zOffset).texture((u + width) * 0.00390625F, (v + 0) * 0.00390625F).next();
        bufferBuilder.vertex(x + 0.0F, y + 0.0F, this.zOffset).texture((u + 0) * 0.00390625F, (v + 0) * 0.00390625F).next();
        tessellator.draw();
    }

    public void drawSprite(int x, int y, Sprite sprite, int width, int height) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, VertexFormats.POSITION_TEXTURE);
        bufferBuilder.vertex(x + 0, y + height, this.zOffset).texture(sprite.getMinU(), sprite.getMaxV()).next();
        bufferBuilder.vertex(x + width, y + height, this.zOffset).texture(sprite.getMaxU(), sprite.getMaxV()).next();
        bufferBuilder.vertex(x + width, y + 0, this.zOffset).texture(sprite.getMaxU(), sprite.getMinV()).next();
        bufferBuilder.vertex(x + 0, y + 0, this.zOffset).texture(sprite.getMinU(), sprite.getMinV()).next();
        tessellator.draw();
    }

    public static void drawTexture(int x, int y, float u, float v, int width, int height, float textureWidth, float textureHeight) {
        float f = 1.0F / textureWidth;
        float g = 1.0F / textureHeight;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, VertexFormats.POSITION_TEXTURE);
        bufferBuilder.vertex(x, y + height, 0.0).texture(u * f, (v + height) * g).next();
        bufferBuilder.vertex(x + width, y + height, 0.0).texture((u + width) * f, (v + height) * g).next();
        bufferBuilder.vertex(x + width, y, 0.0).texture((u + width) * f, v * g).next();
        bufferBuilder.vertex(x, y, 0.0).texture(u * f, v * g).next();
        tessellator.draw();
    }

    public static void drawTexture(
        int x, int y, float u, float v, int regionWidth, int regionHeight, int width, int height, float textureWidth, float textureHeight
    ) {
        float f = 1.0F / textureWidth;
        float g = 1.0F / textureHeight;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, VertexFormats.POSITION_TEXTURE);
        bufferBuilder.vertex(x, y + height, 0.0).texture(u * f, (v + regionHeight) * g).next();
        bufferBuilder.vertex(x + width, y + height, 0.0).texture((u + regionWidth) * f, (v + regionHeight) * g).next();
        bufferBuilder.vertex(x + width, y, 0.0).texture((u + regionWidth) * f, v * g).next();
        bufferBuilder.vertex(x, y, 0.0).texture(u * f, v * g).next();
        tessellator.draw();
    }
}

