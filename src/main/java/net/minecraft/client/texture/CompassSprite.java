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
    public double field_2150;
    public double field_2151;
    public static CompassSprite field_5222;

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

        field_5222 = this;
    }

    @Override
    public void method_1613() {
        if (this.field_2148.world != null && this.field_2148.playerEntity != null) {
            method_4361(this.field_2148.playerEntity.x, this.field_2148.playerEntity.z, this.field_2148.playerEntity.yaw, false, false);
        } else {
            method_4361(0.0, 0.0, 0.0, true, false);
        }
    }

    public static void method_4361(double var0, double var2, double var4, boolean var6, boolean var7) {
        int[] var8 = field_5222.field_2149;
        byte[] var9 = field_5222.field_2152;

        for (int var10 = 0; var10 < 256; var10++) {
            int var11 = var8[var10] >> 24 & 0xFF;
            int var12 = var8[var10] >> 16 & 0xFF;
            int var13 = var8[var10] >> 8 & 0xFF;
            int var14 = var8[var10] >> 0 & 0xFF;
            if (field_5222.field_2154) {
                int var15 = (var12 * 30 + var13 * 59 + var14 * 11) / 100;
                int var16 = (var12 * 30 + var13 * 70) / 100;
                int var17 = (var12 * 30 + var14 * 70) / 100;
                var12 = var15;
                var13 = var16;
                var14 = var17;
            }

            var9[var10 * 4 + 0] = (byte)var12;
            var9[var10 * 4 + 1] = (byte)var13;
            var9[var10 * 4 + 2] = (byte)var14;
            var9[var10 * 4 + 3] = (byte)var11;
        }

        double var27 = 0.0;
        if (field_5222.field_2148.world != null && !var6) {
            BlockPos var28 = field_5222.field_2148.world.getWorldSpawnPos();
            double var31 = var28.x - var0;
            double var33 = var28.z - var2;
            var27 = (var4 - 90.0) * Math.PI / 180.0 - Math.atan2(var33, var31);
            if (!field_5222.field_2148.world.dimension.canPlayersSleep()) {
                var27 = Math.random() * (float) Math.PI * 2.0;
            }
        }

        if (var7) {
            field_5222.field_2150 = var27;
        } else {
            double var29 = var27 - field_5222.field_2150;

            while (var29 < -Math.PI) {
                var29 += Math.PI * 2;
            }

            while (var29 >= Math.PI) {
                var29 -= Math.PI * 2;
            }

            if (var29 < -1.0) {
                var29 = -1.0;
            }

            if (var29 > 1.0) {
                var29 = 1.0;
            }

            field_5222.field_2151 += var29 * 0.1;
            field_5222.field_2151 *= 0.8;
            field_5222.field_2150 = field_5222.field_2150 + field_5222.field_2151;
        }

        double var30 = Math.sin(field_5222.field_2150);
        double var32 = Math.cos(field_5222.field_2150);

        for (int var34 = -4; var34 <= 4; var34++) {
            int var36 = (int)(8.5 + var32 * var34 * 0.3);
            int var18 = (int)(7.5 - var30 * var34 * 0.3 * 0.5);
            int var19 = var18 * 16 + var36;
            int var20 = 100;
            int var21 = 100;
            int var22 = 100;
            short var23 = 255;
            if (field_5222.field_2154) {
                int var24 = (var20 * 30 + var21 * 59 + var22 * 11) / 100;
                int var25 = (var20 * 30 + var21 * 70) / 100;
                int var26 = (var20 * 30 + var22 * 70) / 100;
                var20 = var24;
                var21 = var25;
                var22 = var26;
            }

            var9[var19 * 4 + 0] = (byte)var20;
            var9[var19 * 4 + 1] = (byte)var21;
            var9[var19 * 4 + 2] = (byte)var22;
            var9[var19 * 4 + 3] = (byte)var23;
        }

        for (int var35 = -8; var35 <= 16; var35++) {
            int var37 = (int)(8.5 + var30 * var35 * 0.3);
            int var38 = (int)(7.5 + var32 * var35 * 0.3 * 0.5);
            int var39 = var38 * 16 + var37;
            int var40 = var35 >= 0 ? 255 : 100;
            int var41 = var35 >= 0 ? 20 : 100;
            int var42 = var35 >= 0 ? 20 : 100;
            short var43 = 255;
            if (field_5222.field_2154) {
                int var44 = (var40 * 30 + var41 * 59 + var42 * 11) / 100;
                int var45 = (var40 * 30 + var41 * 70) / 100;
                int var46 = (var40 * 30 + var42 * 70) / 100;
                var40 = var44;
                var41 = var45;
                var42 = var46;
            }

            var9[var39 * 4 + 0] = (byte)var40;
            var9[var39 * 4 + 1] = (byte)var41;
            var9[var39 * 4 + 2] = (byte)var42;
            var9[var39 * 4 + 3] = (byte)var43;
        }
    }
}

