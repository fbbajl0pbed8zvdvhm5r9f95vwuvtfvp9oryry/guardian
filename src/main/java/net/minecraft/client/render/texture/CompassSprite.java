package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class CompassSprite extends TextureAtlasSprite {
    public double angle;
    public double angleDelta;
    public static String name;

    public CompassSprite(String string) {
        super(string);
        name = string;
    }

    @Override
    public void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.world != null && minecraft.player != null) {
            this.tick(minecraft.world, minecraft.player.x, minecraft.player.z, minecraft.player.yaw, false, false);
        } else {
            this.tick(null, 0.0, 0.0, 0.0, true, false);
        }
    }

    public void tick(World world, double d, double e, double f, boolean bl, boolean bl2) {
        if (!this.frames.isEmpty()) {
            double g = 0.0;
            if (world != null && !bl) {
                BlockPos blockPos = world.getSpawnPoint();
                double h = blockPos.getX() - d;
                double i = blockPos.getZ() - e;
                f %= 360.0;
                g = -((f - 90.0) * Math.PI / 180.0 - Math.atan2(i, h));
                if (!world.dimension.isNatural()) {
                    g = Math.random() * (float) Math.PI * 2.0;
                }
            }

            if (bl2) {
                this.angle = g;
            } else {
                double j = g - this.angle;

                while (j < -Math.PI) {
                    j += Math.PI * 2;
                }

                while (j >= Math.PI) {
                    j -= Math.PI * 2;
                }

                j = MathHelper.clamp(j, -1.0, 1.0);
                this.angleDelta += j * 0.1;
                this.angleDelta *= 0.8;
                this.angle = this.angle + this.angleDelta;
            }

            int k = (int)((this.angle / (Math.PI * 2) + 1.0) * this.frames.size()) % this.frames.size();

            while (k < 0) {
                k = (k + this.frames.size()) % this.frames.size();
            }

            if (k != this.activeFrame) {
                this.activeFrame = k;
                TextureUtil.upload(this.frames.get(this.activeFrame), this.width, this.height, this.x, this.y, false, false);
            }
        }
    }
}

