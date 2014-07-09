package net.minecraft.client.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class GuiElement {
    public static final Identifier BACKGROUND_LOCATION = new Identifier("textures/gui/options_background.png");
    public static final Identifier STATS_ICONS_LOCATION = new Identifier("textures/gui/container/stats_icons.png");
    public static final Identifier ICONS_LOCATION = new Identifier("textures/gui/icons.png");
    protected float drawOffset;

    protected void drawHorizontalLine(int var1, int var2, int var3, int var4) {
        if (var2 < var1) {
            int var5 = var1;
            var1 = var2;
            var2 = var5;
        }

        fill(var1, var3, var2 + 1, var3 + 1, var4);
    }

    protected void drawVerticalLine(int var1, int var2, int var3, int var4) {
        if (var3 < var2) {
            int var5 = var2;
            var2 = var3;
            var3 = var5;
        }

        fill(var1, var2 + 1, var1 + 1, var3, var4);
    }

    public static void fill(int var0, int var1, int var2, int var3, int var4) {
        if (var0 < var2) {
            int var5 = var0;
            var0 = var2;
            var2 = var5;
        }

        if (var1 < var3) {
            int var11 = var1;
            var1 = var3;
            var3 = var11;
        }

        float var12 = (var4 >> 24 & 0xFF) / 255.0F;
        float var6 = (var4 >> 16 & 0xFF) / 255.0F;
        float var7 = (var4 >> 8 & 0xFF) / 255.0F;
        float var8 = (var4 & 0xFF) / 255.0F;
        Tesselator var9 = Tesselator.getInstance();
        BufferBuilder var10 = var9.getBuffer();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color4f(var6, var7, var8, var12);
        var10.begin();
        var10.vertex(var0, var3, 0.0);
        var10.vertex(var2, var3, 0.0);
        var10.vertex(var2, var1, 0.0);
        var10.vertex(var0, var1, 0.0);
        var9.end();
        GlStateManager.enableTexture();
        GlStateManager.disableBlend();
    }

    protected void fillGradient(int var1, int var2, int var3, int var4, int var5, int var6) {
        float var7 = (var5 >> 24 & 0xFF) / 255.0F;
        float var8 = (var5 >> 16 & 0xFF) / 255.0F;
        float var9 = (var5 >> 8 & 0xFF) / 255.0F;
        float var10 = (var5 & 0xFF) / 255.0F;
        float var11 = (var6 >> 24 & 0xFF) / 255.0F;
        float var12 = (var6 >> 16 & 0xFF) / 255.0F;
        float var13 = (var6 >> 8 & 0xFF) / 255.0F;
        float var14 = (var6 & 0xFF) / 255.0F;
        GlStateManager.disableTexture();
        GlStateManager.enableBlend();
        GlStateManager.disableAlphaTest();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        GlStateManager.shadeModel(7425);
        Tesselator var15 = Tesselator.getInstance();
        BufferBuilder var16 = var15.getBuffer();
        var16.begin();
        var16.color(var8, var9, var10, var7);
        var16.vertex(var3, var2, this.drawOffset);
        var16.vertex(var1, var2, this.drawOffset);
        var16.color(var12, var13, var14, var11);
        var16.vertex(var1, var4, this.drawOffset);
        var16.vertex(var3, var4, this.drawOffset);
        var15.end();
        GlStateManager.shadeModel(7424);
        GlStateManager.disableBlend();
        GlStateManager.enableAlphaTest();
        GlStateManager.enableTexture();
    }

    public void drawCenteredString(TextRenderer var1, String var2, int var3, int var4, int var5) {
        var1.drawWithShadow(var2, var3 - var1.getWidth(var2) / 2, var4, var5);
    }

    public void drawString(TextRenderer var1, String var2, int var3, int var4, int var5) {
        var1.drawWithShadow(var2, var3, var4, var5);
    }

    public void drawTexture(int var1, int var2, int var3, int var4, int var5, int var6) {
        float var7 = 0.00390625F;
        float var8 = 0.00390625F;
        Tesselator var9 = Tesselator.getInstance();
        BufferBuilder var10 = var9.getBuffer();
        var10.begin();
        var10.vertex(var1 + 0, var2 + var6, this.drawOffset, (var3 + 0) * var7, (var4 + var6) * var8);
        var10.vertex(var1 + var5, var2 + var6, this.drawOffset, (var3 + var5) * var7, (var4 + var6) * var8);
        var10.vertex(var1 + var5, var2 + 0, this.drawOffset, (var3 + var5) * var7, (var4 + 0) * var8);
        var10.vertex(var1 + 0, var2 + 0, this.drawOffset, (var3 + 0) * var7, (var4 + 0) * var8);
        var9.end();
    }

    public void drawTexture(float var1, float var2, int var3, int var4, int var5, int var6) {
        float var7 = 0.00390625F;
        float var8 = 0.00390625F;
        Tesselator var9 = Tesselator.getInstance();
        BufferBuilder var10 = var9.getBuffer();
        var10.begin();
        var10.vertex(var1 + 0.0F, var2 + var6, this.drawOffset, (var3 + 0) * var7, (var4 + var6) * var8);
        var10.vertex(var1 + var5, var2 + var6, this.drawOffset, (var3 + var5) * var7, (var4 + var6) * var8);
        var10.vertex(var1 + var5, var2 + 0.0F, this.drawOffset, (var3 + var5) * var7, (var4 + 0) * var8);
        var10.vertex(var1 + 0.0F, var2 + 0.0F, this.drawOffset, (var3 + 0) * var7, (var4 + 0) * var8);
        var9.end();
    }

    public void drawSprite(int var1, int var2, TextureAtlasSprite var3, int var4, int var5) {
        Tesselator var6 = Tesselator.getInstance();
        BufferBuilder var7 = var6.getBuffer();
        var7.begin();
        var7.vertex(var1 + 0, var2 + var5, this.drawOffset, var3.getUMin(), var3.getVMax());
        var7.vertex(var1 + var4, var2 + var5, this.drawOffset, var3.getUMax(), var3.getVMax());
        var7.vertex(var1 + var4, var2 + 0, this.drawOffset, var3.getUMax(), var3.getVMin());
        var7.vertex(var1 + 0, var2 + 0, this.drawOffset, var3.getUMin(), var3.getVMin());
        var6.end();
    }

    public static void drawTexture(int var0, int var1, float var2, float var3, int var4, int var5, float var6, float var7) {
        float var8 = 1.0F / var6;
        float var9 = 1.0F / var7;
        Tesselator var10 = Tesselator.getInstance();
        BufferBuilder var11 = var10.getBuffer();
        var11.begin();
        var11.vertex(var0, var1 + var5, 0.0, var2 * var8, (var3 + var5) * var9);
        var11.vertex(var0 + var4, var1 + var5, 0.0, (var2 + var4) * var8, (var3 + var5) * var9);
        var11.vertex(var0 + var4, var1, 0.0, (var2 + var4) * var8, var3 * var9);
        var11.vertex(var0, var1, 0.0, var2 * var8, var3 * var9);
        var10.end();
    }

    public static void drawTexture(int var0, int var1, float var2, float var3, int var4, int var5, int var6, int var7, float var8, float var9) {
        float var10 = 1.0F / var8;
        float var11 = 1.0F / var9;
        Tesselator var12 = Tesselator.getInstance();
        BufferBuilder var13 = var12.getBuffer();
        var13.begin();
        var13.vertex(var0, var1 + var7, 0.0, var2 * var10, (var3 + var5) * var11);
        var13.vertex(var0 + var6, var1 + var7, 0.0, (var2 + var4) * var10, (var3 + var5) * var11);
        var13.vertex(var0 + var6, var1, 0.0, (var2 + var4) * var10, var3 * var11);
        var13.vertex(var0, var1, 0.0, var2 * var10, var3 * var11);
        var12.end();
    }
}

