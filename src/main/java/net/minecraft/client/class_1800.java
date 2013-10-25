package net.minecraft.client;

import com.mojang.blaze3d.platform.GLX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.gui.MapRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.item.map.MapState;
import net.minecraft.item.map.class_91;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class class_1800 {
    private final MapState field_7710;
    private final NativeImageBackedTexture field_7711;
    private final Identifier field_7712;
    private final int[] field_7713;

    private class_1800(MapRenderer var1, MapState var2) {
        this.field_7709 = var1;
        this.field_7710 = var2;
        this.field_7711 = new NativeImageBackedTexture(128, 128);
        this.field_7713 = this.field_7711.getPixels();
        this.field_7712 = MapRenderer.method_6679(var1).registerDynamicTexture("map/" + var2.id, this.field_7711);

        for (int var3 = 0; var3 < this.field_7713.length; var3++) {
            this.field_7713[var3] = 0;
        }
    }

    private void method_6682() {
        for (int var1 = 0; var1 < 16384; var1++) {
            int var2 = this.field_7710.colors[var1] & 255;
            if (var2 / 4 == 0) {
                this.field_7713[var1] = (var1 + var1 / 128 & 1) * 8 + 16 << 24;
            } else {
                this.field_7713[var1] = MaterialColor.COLORS[var2 / 4].getRenderColor(var2 & 3);
            }
        }

        this.field_7711.upload();
    }

    private void method_6685(boolean var1) {
        byte var2 = 0;
        byte var3 = 0;
        Tessellator var4 = Tessellator.INSTANCE;
        float var5 = 0.0F;
        MapRenderer.method_6679(this.field_7709).bindTexture(this.field_7712);
        GL11.glEnable(3042);
        GLX.glBlendFuncSeparate(1, 771, 0, 1);
        GL11.glDisable(3008);
        var4.begin();
        var4.vertex(var2 + 0 + var5, var3 + 128 - var5, -0.01F, 0.0, 1.0);
        var4.vertex(var2 + 128 - var5, var3 + 128 - var5, -0.01F, 1.0, 1.0);
        var4.vertex(var2 + 128 - var5, var3 + 0 + var5, -0.01F, 1.0, 0.0);
        var4.vertex(var2 + 0 + var5, var3 + 0 + var5, -0.01F, 0.0, 0.0);
        var4.end();
        GL11.glEnable(3008);
        GL11.glDisable(3042);
        MapRenderer.method_6679(this.field_7709).bindTexture(MapRenderer.method_6680());
        int var6 = 0;

        for (class_91 var8 : this.field_7710.icons.values()) {
            if (!var1 || var8.field_217 == 1) {
                GL11.glPushMatrix();
                GL11.glTranslatef(var2 + var8.field_218 / 2.0F + 64.0F, var3 + var8.field_219 / 2.0F + 64.0F, -0.02F);
                GL11.glRotatef(var8.field_220 * 360 / 16.0F, 0.0F, 0.0F, 1.0F);
                GL11.glScalef(4.0F, 4.0F, 3.0F);
                GL11.glTranslatef(-0.125F, 0.125F, 0.0F);
                float var9 = (var8.field_217 % 4 + 0) / 4.0F;
                float var10 = (var8.field_217 / 4 + 0) / 4.0F;
                float var11 = (var8.field_217 % 4 + 1) / 4.0F;
                float var12 = (var8.field_217 / 4 + 1) / 4.0F;
                var4.begin();
                var4.vertex(-1.0, 1.0, var6 * 0.001F, var9, var10);
                var4.vertex(1.0, 1.0, var6 * 0.001F, var11, var10);
                var4.vertex(1.0, -1.0, var6 * 0.001F, var11, var12);
                var4.vertex(-1.0, -1.0, var6 * 0.001F, var9, var12);
                var4.end();
                GL11.glPopMatrix();
                var6++;
            }
        }

        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 0.0F, -0.04F);
        GL11.glScalef(1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }
}

