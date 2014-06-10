package net.minecraft.client.gui;

import com.mojang.blaze3d.platform.GLX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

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
            int var10 = var1;
            var1 = var3;
            var3 = var10;
        }

        float var11 = (var4 >> 24 & 0xFF) / 255.0F;
        float var6 = (var4 >> 16 & 0xFF) / 255.0F;
        float var7 = (var4 >> 8 & 0xFF) / 255.0F;
        float var8 = (var4 & 0xFF) / 255.0F;
        Tessellator var9 = Tessellator.INSTANCE;
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        GLX.glBlendFuncSeparate(770, 771, 1, 0);
        GL11.glColor4f(var6, var7, var8, var11);
        var9.begin();
        var9.vertex(var0, var3, 0.0);
        var9.vertex(var2, var3, 0.0);
        var9.vertex(var2, var1, 0.0);
        var9.vertex(var0, var1, 0.0);
        var9.end();
        GL11.glEnable(3553);
        GL11.glDisable(3042);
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
        GL11.glDisable(3553);
        GL11.glEnable(3042);
        GL11.glDisable(3008);
        GLX.glBlendFuncSeparate(770, 771, 1, 0);
        GL11.glShadeModel(7425);
        Tessellator var15 = Tessellator.INSTANCE;
        var15.begin();
        var15.color(var8, var9, var10, var7);
        var15.vertex(var3, var2, this.zOffset);
        var15.vertex(var1, var2, this.zOffset);
        var15.color(var12, var13, var14, var11);
        var15.vertex(var1, var4, this.zOffset);
        var15.vertex(var3, var4, this.zOffset);
        var15.end();
        GL11.glShadeModel(7424);
        GL11.glDisable(3042);
        GL11.glEnable(3008);
        GL11.glEnable(3553);
    }

    public void drawCenteredString(TextRenderer var1, String var2, int var3, int var4, int var5) {
        var1.method_956(var2, var3 - var1.getStringWidth(var2) / 2, var4, var5);
    }

    public void drawWithShadow(TextRenderer var1, String var2, int var3, int var4, int var5) {
        var1.method_956(var2, var3, var4, var5);
    }

    public void drawTexture(int var1, int var2, int var3, int var4, int var5, int var6) {
        float var7 = 0.00390625F;
        float var8 = 0.00390625F;
        Tessellator var9 = Tessellator.INSTANCE;
        var9.begin();
        var9.vertex(var1 + 0, var2 + var6, this.zOffset, (var3 + 0) * var7, (var4 + var6) * var8);
        var9.vertex(var1 + var5, var2 + var6, this.zOffset, (var3 + var5) * var7, (var4 + var6) * var8);
        var9.vertex(var1 + var5, var2 + 0, this.zOffset, (var3 + var5) * var7, (var4 + 0) * var8);
        var9.vertex(var1 + 0, var2 + 0, this.zOffset, (var3 + 0) * var7, (var4 + 0) * var8);
        var9.end();
    }

    public void method_4944(int var1, int var2, Texture var3, int var4, int var5) {
        Tessellator var6 = Tessellator.INSTANCE;
        var6.begin();
        var6.vertex(var1 + 0, var2 + var5, this.zOffset, var3.getMinU(), var3.getMaxV());
        var6.vertex(var1 + var4, var2 + var5, this.zOffset, var3.getMaxU(), var3.getMaxV());
        var6.vertex(var1 + var4, var2 + 0, this.zOffset, var3.getMaxU(), var3.getMinV());
        var6.vertex(var1 + 0, var2 + 0, this.zOffset, var3.getMinU(), var3.getMinV());
        var6.end();
    }

    public static void drawTexture(int var0, int var1, float var2, float var3, int var4, int var5, float var6, float var7) {
        float var8 = 1.0F / var6;
        float var9 = 1.0F / var7;
        Tessellator var10 = Tessellator.INSTANCE;
        var10.begin();
        var10.vertex(var0, var1 + var5, 0.0, var2 * var8, (var3 + var5) * var9);
        var10.vertex(var0 + var4, var1 + var5, 0.0, (var2 + var4) * var8, (var3 + var5) * var9);
        var10.vertex(var0 + var4, var1, 0.0, (var2 + var4) * var8, var3 * var9);
        var10.vertex(var0, var1, 0.0, var2 * var8, var3 * var9);
        var10.end();
    }

    public static void drawTexture(int var0, int var1, float var2, float var3, int var4, int var5, int var6, int var7, float var8, float var9) {
        float var10 = 1.0F / var8;
        float var11 = 1.0F / var9;
        Tessellator var12 = Tessellator.INSTANCE;
        var12.begin();
        var12.vertex(var0, var1 + var7, 0.0, var2 * var10, (var3 + var5) * var11);
        var12.vertex(var0 + var6, var1 + var7, 0.0, (var2 + var4) * var10, (var3 + var5) * var11);
        var12.vertex(var0 + var6, var1, 0.0, (var2 + var4) * var10, var3 * var11);
        var12.vertex(var0, var1, 0.0, var2 * var10, var3 * var11);
        var12.end();
    }
}

