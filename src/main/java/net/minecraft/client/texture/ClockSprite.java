package net.minecraft.client.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ClockSprite extends Sprite {
    private double field_2146;
    private double field_2147;

    public ClockSprite(String var1) {
        super(var1);
    }

    @Override
    public void update() {
        if (!this.frames.isEmpty()) {
            MinecraftClient var1 = MinecraftClient.getInstance();
            double var2 = 0.0;
            if (var1.world != null && var1.player != null) {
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

            var7 = MathHelper.clamp(var7, -1.0, 1.0);
            this.field_2147 += var7 * 0.1;
            this.field_2147 *= 0.8;
            this.field_2146 = this.field_2146 + this.field_2147;
            int var6 = (int)((this.field_2146 + 1.0) * this.frames.size()) % this.frames.size();

            while (var6 < 0) {
                var6 = (var6 + this.frames.size()) % this.frames.size();
            }

            if (var6 != this.frameIndex) {
                this.frameIndex = var6;
                TextureUtil.method_7027((int[][])this.frames.get(this.frameIndex), this.width, this.height, this.x, this.y, false, false);
            }
        }
    }
}

