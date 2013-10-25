package net.minecraft.client.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class CompassSprite extends Sprite {
    public double field_2150;
    public double field_2151;

    public CompassSprite(String var1) {
        super(var1);
    }

    @Override
    public void update() {
        MinecraftClient var1 = MinecraftClient.getInstance();
        if (var1.world != null && var1.field_3805 != null) {
            this.method_5241(var1.world, var1.field_3805.x, var1.field_3805.z, var1.field_3805.yaw, false, false);
        } else {
            this.method_5241(null, 0.0, 0.0, 0.0, true, false);
        }
    }

    public void method_5241(World var1, double var2, double var4, double var6, boolean var8, boolean var9) {
        if (!this.frames.isEmpty()) {
            double var10 = 0.0;
            if (var1 != null && !var8) {
                BlockPos var12 = var1.getWorldSpawnPos();
                double var13 = var12.x - var2;
                double var15 = var12.z - var4;
                var6 %= 360.0;
                var10 = -((var6 - 90.0) * Math.PI / 180.0 - Math.atan2(var15, var13));
                if (!var1.dimension.canPlayersSleep()) {
                    var10 = Math.random() * (float) Math.PI * 2.0;
                }
            }

            if (var9) {
                this.field_2150 = var10;
            } else {
                double var18 = var10 - this.field_2150;

                while (var18 < -Math.PI) {
                    var18 += Math.PI * 2;
                }

                while (var18 >= Math.PI) {
                    var18 -= Math.PI * 2;
                }

                if (var18 < -1.0) {
                    var18 = -1.0;
                }

                if (var18 > 1.0) {
                    var18 = 1.0;
                }

                this.field_2151 += var18 * 0.1;
                this.field_2151 *= 0.8;
                this.field_2150 = this.field_2150 + this.field_2151;
            }

            int var19 = (int)((this.field_2150 / (Math.PI * 2) + 1.0) * this.frames.size()) % this.frames.size();

            while (var19 < 0) {
                var19 = (var19 + this.frames.size()) % this.frames.size();
            }

            if (var19 != this.frameIndex) {
                this.frameIndex = var19;
                TextureUtil.method_7027((int[][])this.frames.get(this.frameIndex), this.width, this.height, this.x, this.y, false, false);
            }
        }
    }
}

