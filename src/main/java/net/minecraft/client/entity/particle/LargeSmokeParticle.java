package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_9875924;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class LargeSmokeParticle extends SmokeParticle {
    protected LargeSmokeParticle(World world, double d, double e, double f, double g, double h, double i, C_9875924 c_9875924) {
        super(world, d, e, f, g, h, i, 2.5F, c_9875924);
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_4729395;

        public Factory(C_9875924 c_9875924) {
            this.f_4729395 = c_9875924;
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new LargeSmokeParticle(world, d, e, f, g, h, i, this.f_4729395);
        }
    }
}

