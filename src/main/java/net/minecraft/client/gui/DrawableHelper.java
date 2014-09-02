package net.minecraft.client.gui;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class DrawableHelper {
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
        Tessellator var9 = Tessellator.getInstance();
        BufferBuilder var10 = var9.getBuffer();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(var6, var7, var8, var12);
        var10.method_21806();
        var10.method_9742(var0, var3, 0.0);
        var10.method_9742(var2, var3, 0.0);
        var10.method_9742(var2, var1, 0.0);
        var10.method_9742(var0, var1, 0.0);
        var9.method_9927();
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
        Tessellator var15 = Tessellator.getInstance();
        BufferBuilder var16 = var15.getBuffer();
        var16.method_21806();
        var16.method_9731(var8, var9, var10, var7);
        var16.method_9742(var3, var2, this.zOffset);
        var16.method_9742(var1, var2, this.zOffset);
        var16.method_9731(var12, var13, var14, var11);
        var16.method_9742(var1, var4, this.zOffset);
        var16.method_9742(var3, var4, this.zOffset);
        var15.method_9927();
        GlStateManager.shadeModel(7424);
        GlStateManager.disableBlend();
        GlStateManager.enableAlphaTest();
        GlStateManager.enableTexture();
    }

    public void drawCenteredString(TextRenderer var1, String var2, int var3, int var4, int var5) {
        var1.drawWithShadow(var2, var3 - var1.getStringWidth(var2) / 2, var4, var5);
    }

    public void drawWithShadow(TextRenderer var1, String var2, int var3, int var4, int var5) {
        var1.drawWithShadow(var2, var3, var4, var5);
    }

    public void drawTexture(int var1, int var2, int var3, int var4, int var5, int var6) {
        float var7 = 0.00390625F;
        float var8 = 0.00390625F;
        Tessellator var9 = Tessellator.getInstance();
        BufferBuilder var10 = var9.getBuffer();
        var10.method_21806();
        var10.method_9728(var1 + 0, var2 + var6, this.zOffset, (var3 + 0) * var7, (var4 + var6) * var8);
        var10.method_9728(var1 + var5, var2 + var6, this.zOffset, (var3 + var5) * var7, (var4 + var6) * var8);
        var10.method_9728(var1 + var5, var2 + 0, this.zOffset, (var3 + var5) * var7, (var4 + 0) * var8);
        var10.method_9728(var1 + 0, var2 + 0, this.zOffset, (var3 + 0) * var7, (var4 + 0) * var8);
        var9.method_9927();
    }

    public void drawTexture(float var1, float var2, int var3, int var4, int var5, int var6) {
        float var7 = 0.00390625F;
        float var8 = 0.00390625F;
        Tessellator var9 = Tessellator.getInstance();
        BufferBuilder var10 = var9.getBuffer();
        var10.method_21806();
        var10.method_9728(var1 + 0.0F, var2 + var6, this.zOffset, (var3 + 0) * var7, (var4 + var6) * var8);
        var10.method_9728(var1 + var5, var2 + var6, this.zOffset, (var3 + var5) * var7, (var4 + var6) * var8);
        var10.method_9728(var1 + var5, var2 + 0.0F, this.zOffset, (var3 + var5) * var7, (var4 + 0) * var8);
        var10.method_9728(var1 + 0.0F, var2 + 0.0F, this.zOffset, (var3 + 0) * var7, (var4 + 0) * var8);
        var9.method_9927();
    }

    public void drawSprite(int var1, int var2, Sprite var3, int var4, int var5) {
        Tessellator var6 = Tessellator.getInstance();
        BufferBuilder var7 = var6.getBuffer();
        var7.method_21806();
        var7.method_9728(var1 + 0, var2 + var5, this.zOffset, var3.getMinU(), var3.getMaxV());
        var7.method_9728(var1 + var4, var2 + var5, this.zOffset, var3.getMaxU(), var3.getMaxV());
        var7.method_9728(var1 + var4, var2 + 0, this.zOffset, var3.getMaxU(), var3.getMinV());
        var7.method_9728(var1 + 0, var2 + 0, this.zOffset, var3.getMinU(), var3.getMinV());
        var6.method_9927();
    }

    public static void drawTexture(int var0, int var1, float var2, float var3, int var4, int var5, float var6, float var7) {
        float var8 = 1.0F / var6;
        float var9 = 1.0F / var7;
        Tessellator var10 = Tessellator.getInstance();
        BufferBuilder var11 = var10.getBuffer();
        var11.method_21806();
        var11.method_9728(var0, var1 + var5, 0.0, var2 * var8, (var3 + var5) * var9);
        var11.method_9728(var0 + var4, var1 + var5, 0.0, (var2 + var4) * var8, (var3 + var5) * var9);
        var11.method_9728(var0 + var4, var1, 0.0, (var2 + var4) * var8, var3 * var9);
        var11.method_9728(var0, var1, 0.0, var2 * var8, var3 * var9);
        var10.method_9927();
    }

    public static void drawTexture(int var0, int var1, float var2, float var3, int var4, int var5, int var6, int var7, float var8, float var9) {
        float var10 = 1.0F / var8;
        float var11 = 1.0F / var9;
        Tessellator var12 = Tessellator.getInstance();
        BufferBuilder var13 = var12.getBuffer();
        var13.method_21806();
        var13.method_9728(var0, var1 + var7, 0.0, var2 * var10, (var3 + var5) * var11);
        var13.method_9728(var0 + var6, var1 + var7, 0.0, (var2 + var4) * var10, (var3 + var5) * var11);
        var13.method_9728(var0 + var6, var1, 0.0, (var2 + var4) * var10, var3 * var11);
        var13.method_9728(var0, var1, 0.0, var2 * var10, var3 * var11);
        var12.method_9927();
    }
}

