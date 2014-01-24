package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class CompassSprite extends TextureAtlasSprite {
    public double angle;
    public double angleDelta;

    public CompassSprite(String var1) {
        super(var1);
    }

    @Override
    public void tick() {
        Minecraft var1 = Minecraft.getInstance();
        if (var1.world != null && var1.player != null) {
            this.tick(var1.world, var1.player.x, var1.player.z, var1.player.yaw, false, false);
        } else {
            this.tick(null, 0.0, 0.0, 0.0, true, false);
        }
    }

    public void tick(World var1, double var2, double var4, double var6, boolean var8, boolean var9) {
        if (!this.frames.isEmpty()) {
            double var10 = 0.0;
            if (var1 != null && !var8) {
                BlockPos var12 = var1.getSpawnPoint();
                double var13 = var12.getX() - var2;
                double var15 = var12.getZ() - var4;
                var6 %= 360.0;
                var10 = -((var6 - 90.0) * Math.PI / 180.0 - Math.atan2(var15, var13));
                if (!var1.dimension.isNatural()) {
                    var10 = Math.random() * (float) Math.PI * 2.0;
                }
            }

            if (var9) {
                this.angle = var10;
            } else {
                double var18 = var10 - this.angle;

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

                this.angleDelta += var18 * 0.1;
                this.angleDelta *= 0.8;
                this.angle = this.angle + this.angleDelta;
            }

            int var19 = (int)((this.angle / (Math.PI * 2) + 1.0) * this.frames.size()) % this.frames.size();

            while (var19 < 0) {
                var19 = (var19 + this.frames.size()) % this.frames.size();
            }

            if (var19 != this.activeFrame) {
                this.activeFrame = var19;
                TextureUtil.upload((int[][])this.frames.get(this.activeFrame), this.width, this.height, this.x, this.y, false, false);
            }
        }
    }
}

