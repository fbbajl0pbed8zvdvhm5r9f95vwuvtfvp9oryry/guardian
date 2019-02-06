package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_3535095;
import net.minecraft.unmapped.C_9201077;
import net.minecraft.unmapped.C_9875924;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class WaterSplashParticle extends RainSplashParticle {
    private WaterSplashParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f);
        this.gravity = 0.04F;
        if (h == 0.0 && (g != 0.0 || i != 0.0)) {
            this.velocityX = g;
            this.velocityY = 0.1;
            this.velocityZ = i;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_4805284;

        public Factory(C_9201077 c_9201077) {
            this.f_4805284 = c_9201077.register(C_3535095.f_5963537);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            WaterSplashParticle waterSplashParticle = new WaterSplashParticle(world, d, e, f, g, h, i);
            waterSplashParticle.m_2412347(this.f_4805284);
            return waterSplashParticle;
        }
    }
}

