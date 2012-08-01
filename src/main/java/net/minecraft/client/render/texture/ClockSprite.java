package net.minecraft.client.render.texture;

import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.item.Item;

@Environment(EnvType.CLIENT)
public class ClockSprite extends DynamicTexture {
    private Minecraft minecraft;
    private int[] clock = new int[256];
    private int[] dial = new int[256];
    private double angle;
    private double angleDelta;

    public ClockSprite(Minecraft var1) {
        super(Item.CLOCK.getSprite(0));
        this.minecraft = var1;
        this.atlas = 1;

        try {
            BufferedImage var2 = ImageIO.read(Minecraft.class.getResource("/gui/items.png"));
            int var3 = this.sprite % 16 * 16;
            int var4 = this.sprite / 16 * 16;
            var2.getRGB(var3, var4, 16, 16, this.clock, 0, 16);
            var2 = ImageIO.read(Minecraft.class.getResource("/misc/dial.png"));
            var2.getRGB(0, 0, 16, 16, this.dial, 0, 16);
        } catch (IOException var5) {
            var5.printStackTrace();
        }
    }

    @Override
    public void tick() {
        double var1 = 0.0;
        if (this.minecraft.world != null && this.minecraft.player != null) {
            float var3 = this.minecraft.world.getTimeOfDay(1.0F);
            var1 = -var3 * (float) Math.PI * 2.0F;
            if (!this.minecraft.world.dimension.isNatural()) {
                var1 = Math.random() * (float) Math.PI * 2.0;
            }
        }

        double var22 = var1 - this.angle;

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

        this.angleDelta += var22 * 0.1;
        this.angleDelta *= 0.8;
        this.angle = this.angle + this.angleDelta;
        double var5 = Math.sin(this.angle);
        double var7 = Math.cos(this.angle);

        for (int var9 = 0; var9 < 256; var9++) {
            int var10 = this.clock[var9] >> 24 & 0xFF;
            int var11 = this.clock[var9] >> 16 & 0xFF;
            int var12 = this.clock[var9] >> 8 & 0xFF;
            int var13 = this.clock[var9] >> 0 & 0xFF;
            if (var11 == var13 && var12 == 0 && var13 > 0) {
                double var14 = -(var9 % 16 / 15.0 - 0.5);
                double var16 = var9 / 16 / 15.0 - 0.5;
                int var18 = var11;
                int var19 = (int)((var14 * var7 + var16 * var5 + 0.5) * 16.0);
                int var20 = (int)((var16 * var7 - var14 * var5 + 0.5) * 16.0);
                int var21 = (var19 & 15) + (var20 & 15) * 16;
                var10 = this.dial[var21] >> 24 & 0xFF;
                var11 = (this.dial[var21] >> 16 & 0xFF) * var18 / 255;
                var12 = (this.dial[var21] >> 8 & 0xFF) * var18 / 255;
                var13 = (this.dial[var21] >> 0 & 0xFF) * var18 / 255;
            }

            if (this.anaglyph) {
                int var23 = (var11 * 30 + var12 * 59 + var13 * 11) / 100;
                int var15 = (var11 * 30 + var12 * 70) / 100;
                int var24 = (var11 * 30 + var13 * 70) / 100;
                var11 = var23;
                var12 = var15;
                var13 = var24;
            }

            this.pixels[var9 * 4 + 0] = (byte)var11;
            this.pixels[var9 * 4 + 1] = (byte)var12;
            this.pixels[var9 * 4 + 2] = (byte)var13;
            this.pixels[var9 * 4 + 3] = (byte)var10;
        }
    }
}

