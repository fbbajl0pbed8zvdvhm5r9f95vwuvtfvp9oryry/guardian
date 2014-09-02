package net.minecraft.client;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.gui.MapRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.item.map.MapIcon;
import net.minecraft.item.map.MapState;
import net.minecraft.util.Identifier;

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
        Tessellator var4 = Tessellator.getInstance();
        BufferBuilder var5 = var4.getBuffer();
        float var6 = 0.0F;
        MapRenderer.method_6679(this.field_7709).bindTexture(this.field_7712);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(1, 771, 0, 1);
        GlStateManager.disableAlphaTest();
        var5.method_21806();
        var5.method_9728(var2 + 0 + var6, var3 + 128 - var6, -0.01F, 0.0, 1.0);
        var5.method_9728(var2 + 128 - var6, var3 + 128 - var6, -0.01F, 1.0, 1.0);
        var5.method_9728(var2 + 128 - var6, var3 + 0 + var6, -0.01F, 1.0, 0.0);
        var5.method_9728(var2 + 0 + var6, var3 + 0 + var6, -0.01F, 0.0, 0.0);
        var4.method_9927();
        GlStateManager.enableAlphaTest();
        GlStateManager.disableBlend();
        MapRenderer.method_6679(this.field_7709).bindTexture(MapRenderer.method_6680());
        int var7 = 0;

        for (MapIcon var9 : this.field_7710.icons.values()) {
            if (!var1 || var9.getTypeId() == 1) {
                GlStateManager.pushMatrix();
                GlStateManager.translate(var2 + var9.getX() / 2.0F + 64.0F, var3 + var9.getY() / 2.0F + 64.0F, -0.02F);
                GlStateManager.rotate(var9.getRotation() * 360 / 16.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.scale(4.0F, 4.0F, 3.0F);
                GlStateManager.translate(-0.125F, 0.125F, 0.0F);
                byte var10 = var9.getTypeId();
                float var11 = (var10 % 4 + 0) / 4.0F;
                float var12 = (var10 / 4 + 0) / 4.0F;
                float var13 = (var10 % 4 + 1) / 4.0F;
                float var14 = (var10 / 4 + 1) / 4.0F;
                var5.method_21806();
                var5.method_9728(-1.0, 1.0, var7 * 0.001F, var11, var12);
                var5.method_9728(1.0, 1.0, var7 * 0.001F, var13, var12);
                var5.method_9728(1.0, -1.0, var7 * 0.001F, var13, var14);
                var5.method_9728(-1.0, -1.0, var7 * 0.001F, var11, var14);
                var4.method_9927();
                GlStateManager.popMatrix();
                var7++;
            }
        }

        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, 0.0F, -0.04F);
        GlStateManager.scale(1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }
}

