package net.minecraft.client.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Sprite;
import net.minecraft.client.class_1528;

@Environment(EnvType.CLIENT)
public class ClockSprite extends class_1528 {
    private double field_2146;
    private double field_2147;

    public ClockSprite() {
        super("compass");
    }

    @Override
    public void method_5196() {
        Minecraft var1 = Minecraft.getMinecraft();
        double var2 = 0.0;
        if (var1.world != null && var1.playerEntity != null) {
            float var4 = var1.world.getSkyAngle(1.0F);
            var2 = var4;
            if (!var1.world.dimension.canPlayersSleep()) {
                var2 = Math.random();
            }
        }

        double var7 = var2 - this.field_2146;

        while (var7 < -0.5) {
            var7++;
        }

        while (var7 >= 0.5) {
            var7--;
        }

        if (var7 < -1.0) {
            var7 = -1.0;
        }

        if (var7 > 1.0) {
            var7 = 1.0;
        }

        this.field_2147 += var7 * 0.1;
        this.field_2147 *= 0.8;
        this.field_2146 = this.field_2146 + this.field_2147;
        int var6 = (int)((this.field_2146 + 1.0) * this.field_5960.size()) % this.field_5960.size();

        while (var6 < 0) {
            var6 = (var6 + this.field_5960.size()) % this.field_5960.size();
        }

        if (var6 != this.field_5964) {
            this.field_5964 = var6;
            this.field_5959.method_5206(this.field_5962, this.field_5963, (Sprite)this.field_5960.get(this.field_5964), this.field_5961);
        }
    }
}

