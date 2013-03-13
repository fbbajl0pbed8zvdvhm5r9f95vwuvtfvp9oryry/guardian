package net.minecraft.client.gui;

import java.awt.image.BufferedImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.TextureManager;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.render.Tessellator;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.map.MapState;
import net.minecraft.item.map.class_91;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class MapRenderer {
    private int[] field_1211 = new int[16384];
    private int field_1212;
    private GameOptions field_1213;
    private TextRenderer field_1214;

    public MapRenderer(TextRenderer var1, GameOptions var2, TextureManager var3) {
        this.field_1213 = var2;
        this.field_1214 = var1;
        this.field_1212 = var3.bind(new BufferedImage(128, 128, 2));

        for (int var4 = 0; var4 < 16384; var4++) {
            this.field_1211[var4] = 0;
        }
    }

    public void method_1023(PlayerEntity var1, TextureManager var2, MapState var3) {
        for (int var4 = 0; var4 < 16384; var4++) {
            byte var5 = var3.colors[var4];
            if (var5 / 4 == 0) {
                this.field_1211[var4] = (var4 + var4 / 128 & 1) * 8 + 16 << 24;
            } else {
                int var6 = MaterialColor.COLORS[var5 / 4].color;
                int var7 = var5 & 3;
                short var8 = 220;
                if (var7 == 2) {
                    var8 = 255;
                }

                if (var7 == 0) {
                    var8 = 180;
                }

                int var9 = (var6 >> 16 & 0xFF) * var8 / 255;
                int var10 = (var6 >> 8 & 0xFF) * var8 / 255;
                int var11 = (var6 & 0xFF) * var8 / 255;
                if (this.field_1213.anaglyph3d) {
                    int var12 = (var9 * 30 + var10 * 59 + var11 * 11) / 100;
                    int var13 = (var9 * 30 + var10 * 70) / 100;
                    int var14 = (var9 * 30 + var11 * 70) / 100;
                    var9 = var12;
                    var10 = var13;
                    var11 = var14;
                }

                this.field_1211[var4] = 0xFF000000 | var9 << 16 | var10 << 8 | var11;
            }
        }

        var2.method_1424(this.field_1211, 128, 128, this.field_1212);
        byte var15 = 0;
        byte var16 = 0;
        Tessellator var17 = Tessellator.INSTANCE;
        float var18 = 0.0F;
        GL11.glBindTexture(3553, this.field_1212);
        GL11.glEnable(3042);
        GL11.glBlendFunc(1, 771);
        GL11.glDisable(3008);
        var17.begin();
        var17.vertex(var15 + 0 + var18, var16 + 128 - var18, -0.01F, 0.0, 1.0);
        var17.vertex(var15 + 128 - var18, var16 + 128 - var18, -0.01F, 1.0, 1.0);
        var17.vertex(var15 + 128 - var18, var16 + 0 + var18, -0.01F, 1.0, 0.0);
        var17.vertex(var15 + 0 + var18, var16 + 0 + var18, -0.01F, 0.0, 0.0);
        var17.end();
        GL11.glEnable(3008);
        GL11.glDisable(3042);
        var2.method_5142();
        var2.method_5146("/misc/mapicons.png");
        int var19 = 0;

        for (class_91 var21 : var3.icons.values()) {
            GL11.glPushMatrix();
            GL11.glTranslatef(var15 + var21.field_218 / 2.0F + 64.0F, var16 + var21.field_219 / 2.0F + 64.0F, -0.02F);
            GL11.glRotatef(var21.field_220 * 360 / 16.0F, 0.0F, 0.0F, 1.0F);
            GL11.glScalef(4.0F, 4.0F, 3.0F);
            GL11.glTranslatef(-0.125F, 0.125F, 0.0F);
            float var22 = (var21.field_217 % 4 + 0) / 4.0F;
            float var23 = (var21.field_217 / 4 + 0) / 4.0F;
            float var24 = (var21.field_217 % 4 + 1) / 4.0F;
            float var25 = (var21.field_217 / 4 + 1) / 4.0F;
            var17.begin();
            var17.vertex(-1.0, 1.0, var19 * 0.001F, var22, var23);
            var17.vertex(1.0, 1.0, var19 * 0.001F, var24, var23);
            var17.vertex(1.0, -1.0, var19 * 0.001F, var24, var25);
            var17.vertex(-1.0, -1.0, var19 * 0.001F, var22, var25);
            var17.end();
            GL11.glPopMatrix();
            var19++;
        }

        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 0.0F, -0.04F);
        GL11.glScalef(1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }
}

