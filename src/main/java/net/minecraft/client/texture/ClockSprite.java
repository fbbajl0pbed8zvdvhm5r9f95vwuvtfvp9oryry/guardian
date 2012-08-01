package net.minecraft.client.texture;

import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Sprite;
import net.minecraft.item.Item;

@Environment(EnvType.CLIENT)
public class ClockSprite extends Sprite {
    private Minecraft field_2143;
    private int[] field_2144 = new int[256];
    private int[] field_2145 = new int[256];
    private double field_2146;
    private double field_2147;

    public ClockSprite(Minecraft var1) {
        super(Item.CLOCK.method_3343(0));
        this.field_2143 = var1;
        this.type = 1;

        try {
            BufferedImage var2 = ImageIO.read(Minecraft.class.getResource("/gui/items.png"));
            int var3 = this.field_2153 % 16 * 16;
            int var4 = this.field_2153 / 16 * 16;
            var2.getRGB(var3, var4, 16, 16, this.field_2144, 0, 16);
            var2 = ImageIO.read(Minecraft.class.getResource("/misc/dial.png"));
            var2.getRGB(0, 0, 16, 16, this.field_2145, 0, 16);
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    @Override
    public void method_1613() {
        double var1 = 0.0;
        if (this.field_2143.world != null && this.field_2143.playerEntity != null) {
            float var3 = this.field_2143.world.getSkyAngle(1.0F);
            var1 = -var3 * (float) Math.PI * 2.0F;
            if (!this.field_2143.world.dimension.canPlayersSleep()) {
                var1 = Math.random() * (float) Math.PI * 2.0;
            }
        }

        double var22 = var1 - this.field_2146;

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

        this.field_2147 += var22 * 0.1;
        this.field_2147 *= 0.8;
        this.field_2146 = this.field_2146 + this.field_2147;
        double var5 = Math.sin(this.field_2146);
        double var7 = Math.cos(this.field_2146);

        for (int var9 = 0; var9 < 256; var9++) {
            int var10 = this.field_2144[var9] >> 24 & 0xFF;
            int var11 = this.field_2144[var9] >> 16 & 0xFF;
            int var12 = this.field_2144[var9] >> 8 & 0xFF;
            int var13 = this.field_2144[var9] >> 0 & 0xFF;
            if (var11 == var13 && var12 == 0 && var13 > 0) {
                double var14 = -(var9 % 16 / 15.0 - 0.5);
                double var16 = var9 / 16 / 15.0 - 0.5;
                int var18 = var11;
                int var19 = (int)((var14 * var7 + var16 * var5 + 0.5) * 16.0);
                int var20 = (int)((var16 * var7 - var14 * var5 + 0.5) * 16.0);
                int var21 = (var19 & 15) + (var20 & 15) * 16;
                var10 = this.field_2145[var21] >> 24 & 0xFF;
                var11 = (this.field_2145[var21] >> 16 & 0xFF) * var18 / 255;
                var12 = (this.field_2145[var21] >> 8 & 0xFF) * var18 / 255;
                var13 = (this.field_2145[var21] >> 0 & 0xFF) * var18 / 255;
            }

            if (this.field_2154) {
                int var23 = (var11 * 30 + var12 * 59 + var13 * 11) / 100;
                int var15 = (var11 * 30 + var12 * 70) / 100;
                int var24 = (var11 * 30 + var13 * 70) / 100;
                var11 = var23;
                var12 = var15;
                var13 = var24;
            }

            this.field_2152[var9 * 4 + 0] = (byte)var11;
            this.field_2152[var9 * 4 + 1] = (byte)var12;
            this.field_2152[var9 * 4 + 2] = (byte)var13;
            this.field_2152[var9 * 4 + 3] = (byte)var10;
        }
    }
}

