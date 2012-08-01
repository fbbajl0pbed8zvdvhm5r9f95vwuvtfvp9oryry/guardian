package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class WaterSplashParticle extends RainSplashParticle {
    public WaterSplashParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6);
        this.gravityStrength = 0.04F;
        this.setMiscTexture(this.method_1291() + 1);
        if (var10 == 0.0 && (var8 != 0.0 || var12 != 0.0)) {
            this.velocityX = var8;
            this.velocityY = var10 + 0.1;
            this.velocityZ = var12;
        }
    }
}

