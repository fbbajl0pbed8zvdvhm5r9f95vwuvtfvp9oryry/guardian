package net.minecraft.client.texture;

import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Sprite;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public class CompassSprite extends Sprite {
    private Minecraft field_2148;
    private int[] field_2149 = new int[256];
    private double field_2150;
    private double field_2151;

    public CompassSprite(Minecraft var1) {
        super(Item.COMPASS.method_3343(0));
        this.field_2148 = var1;
        this.type = 1;

        try {
            BufferedImage var2 = ImageIO.read(Minecraft.class.getResource("/gui/items.png"));
            int var3 = this.field_2153 % 16 * 16;
            int var4 = this.field_2153 / 16 * 16;
            var2.getRGB(var3, var4, 16, 16, this.field_2149, 0, 16);
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    @Override
    public void method_1613() {
        for (int var1 = 0; var1 < 256; var1++) {
            int var2 = this.field_2149[var1] >> 24 & 0xFF;
            int var3 = this.field_2149[var1] >> 16 & 0xFF;
            int var4 = this.field_2149[var1] >> 8 & 0xFF;
            int var5 = this.field_2149[var1] >> 0 & 0xFF;
            if (this.field_2154) {
                int var6 = (var3 * 30 + var4 * 59 + var5 * 11) / 100;
                int var7 = (var3 * 30 + var4 * 70) / 100;
                int var8 = (var3 * 30 + var5 * 70) / 100;
                var3 = var6;
                var4 = var7;
                var5 = var8;
            }

            this.field_2152[var1 * 4 + 0] = (byte)var3;
            this.field_2152[var1 * 4 + 1] = (byte)var4;
            this.field_2152[var1 * 4 + 2] = (byte)var5;
            this.field_2152[var1 * 4 + 3] = (byte)var2;
        }

        double var20 = 0.0;
        if (this.field_2148.world != null && this.field_2148.playerEntity != null) {
            BlockPos var21 = this.field_2148.world.getWorldSpawnPos();
            double var23 = var21.x - this.field_2148.playerEntity.x;
            double var25 = var21.z - this.field_2148.playerEntity.z;
            var20 = (this.field_2148.playerEntity.yaw - 90.0F) * Math.PI / 180.0 - Math.atan2(var25, var23);
            if (!this.field_2148.world.dimension.canPlayersSleep()) {
                var20 = Math.random() * (float) Math.PI * 2.0;
            }
        }

        double var22 = var20 - this.field_2150;

        while (var22 < -Math.PI) {
            var22 += Math.PI * 2;
        }

        while (var22 >= Math.PI) {
            var22 -= Math.PI * 2;
        }

        if (var22 < -1.0) {
            var22 = -1.0;
        }

        if (var22 > 1.0) {
            var22 = 1.0;
        }

        this.field_2151 += var22 * 0.1;
        this.field_2151 *= 0.8;
        this.field_2150 = this.field_2150 + this.field_2151;
        double var24 = Math.sin(this.field_2150);
        double var26 = Math.cos(this.field_2150);

        for (int var9 = -4; var9 <= 4; var9++) {
            int var10 = (int)(8.5 + var26 * var9 * 0.3);
            int var11 = (int)(7.5 - var24 * var9 * 0.3 * 0.5);
            int var12 = var11 * 16 + var10;
            int var13 = 100;
            int var14 = 100;
            int var15 = 100;
            short var16 = 255;
            if (this.field_2154) {
                int var17 = (var13 * 30 + var14 * 59 + var15 * 11) / 100;
                int var18 = (var13 * 30 + var14 * 70) / 100;
                int var19 = (var13 * 30 + var15 * 70) / 100;
                var13 = var17;
                var14 = var18;
                var15 = var19;
            }

            this.field_2152[var12 * 4 + 0] = (byte)var13;
            this.field_2152[var12 * 4 + 1] = (byte)var14;
            this.field_2152[var12 * 4 + 2] = (byte)var15;
            this.field_2152[var12 * 4 + 3] = (byte)var16;
        }

        for (int var27 = -8; var27 <= 16; var27++) {
            int var28 = (int)(8.5 + var24 * var27 * 0.3);
            int var29 = (int)(7.5 + var26 * var27 * 0.3 * 0.5);
            int var30 = var29 * 16 + var28;
            int var31 = var27 >= 0 ? 255 : 100;
            int var32 = var27 >= 0 ? 20 : 100;
            int var33 = var27 >= 0 ? 20 : 100;
            short var34 = 255;
            if (this.field_2154) {
                int var35 = (var31 * 30 + var32 * 59 + var33 * 11) / 100;
                int var36 = (var31 * 30 + var32 * 70) / 100;
                int var37 = (var31 * 30 + var33 * 70) / 100;
                var31 = var35;
                var32 = var36;
                var33 = var37;
            }

            this.field_2152[var30 * 4 + 0] = (byte)var31;
            this.field_2152[var30 * 4 + 1] = (byte)var32;
            this.field_2152[var30 * 4 + 2] = (byte)var33;
            this.field_2152[var30 * 4 + 3] = (byte)var34;
        }
    }
}

