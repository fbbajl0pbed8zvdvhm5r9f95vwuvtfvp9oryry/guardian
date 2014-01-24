package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public class ClockSprite extends TextureAtlasSprite {
    private double angle;
    private double angleDelta;

    public ClockSprite(String var1) {
        super(var1);
    }

    @Override
    public void tick() {
        if (!this.frames.isEmpty()) {
            Minecraft var1 = Minecraft.getInstance();
            double var2 = 0.0;
            if (var1.world != null && var1.player != null) {
                float var4 = var1.world.getTimeOfDay(1.0F);
                var2 = var4;
                if (!var1.world.dimension.isNatural()) {
                    var2 = Math.random();
                }
            }

            double var7 = var2 - this.angle;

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

            this.angleDelta += var7 * 0.1;
            this.angleDelta *= 0.8;
            this.angle = this.angle + this.angleDelta;
            int var6 = (int)((this.angle + 1.0) * this.frames.size()) % this.frames.size();

            while (var6 < 0) {
                var6 = (var6 + this.frames.size()) % this.frames.size();
            }

            if (var6 != this.activeFrame) {
                this.activeFrame = var6;
                TextureUtil.upload((int[][])this.frames.get(this.activeFrame), this.width, this.height, this.x, this.y, false, false);
            }
        }
    }
}

