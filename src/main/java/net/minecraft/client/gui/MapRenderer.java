package net.minecraft.client.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.map.MapState;
import net.minecraft.item.map.class_91;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class MapRenderer {
    private static final Identifier MAP_ICONS_TEXTURE = new Identifier("textures/map/map_icons.png");
    private final NativeImageBackedTexture field_6297;
    private int[] field_1211 = new int[16384];
    private GameOptions field_1213;
    private final Identifier field_6298;

    public MapRenderer(GameOptions var1, TextureManager var2) {
        this.field_1213 = var1;
        this.field_6297 = new NativeImageBackedTexture(128, 128);
        this.field_6298 = var2.registerDynamicTexture("map", this.field_6297);
        this.field_1211 = this.field_6297.getPixels();

        for (int var4 = 0; var4 < this.field_1211.length; var4++) {
            this.field_1211[var4] = 0;
        }
    }

    public void method_5591(PlayerEntity var1, TextureManager var2, MapState var3) {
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
                this.field_1211[var4] = 0xFF000000 | var9 << 16 | var10 << 8 | var11;
            }
        }

        this.field_6297.upload();
        byte var15 = 0;
        byte var16 = 0;
        Tessellator var17 = Tessellator.INSTANCE;
        float var18 = 0.0F;
        var2.bindTexture(this.field_6298);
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
        var2.bindTexture(MAP_ICONS_TEXTURE);
        int var19 = 0;

        for (class_91 var21 : var3.icons.values()) {
            GL11.glPushMatrix();
            GL11.glTranslatef(var15 + var21.field_218 / 2.0F + 64.0F, var16 + var21.field_219 / 2.0F + 64.0F, -0.02F);
            GL11.glRotatef(var21.field_220 * 360 / 16.0F, 0.0F, 0.0F, 1.0F);
            GL11.glScalef(4.0F, 4.0F, 3.0F);
            GL11.glTranslatef(-0.125F, 0.125F, 0.0F);
            float var22 = (var21.field_217 % 4 + 0) / 4.0F;
            float var12 = (var21.field_217 / 4 + 0) / 4.0F;
            float var13 = (var21.field_217 % 4 + 1) / 4.0F;
            float var14 = (var21.field_217 / 4 + 1) / 4.0F;
            var17.begin();
            var17.vertex(-1.0, 1.0, var19 * 0.001F, var22, var12);
            var17.vertex(1.0, 1.0, var19 * 0.001F, var13, var12);
            var17.vertex(1.0, -1.0, var19 * 0.001F, var13, var14);
            var17.vertex(-1.0, -1.0, var19 * 0.001F, var22, var14);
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

