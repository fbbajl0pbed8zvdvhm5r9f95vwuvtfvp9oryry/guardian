package net.minecraft.client.entity.particle;

import com.google.common.collect.Lists;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_3535095;
import net.minecraft.unmapped.C_9201077;
import net.minecraft.unmapped.C_9875924;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class SpitParticle extends ExplosionParticle {
    private SpitParticle(World world, double d, double e, double f, double g, double h, double i, C_9875924 c_9875924) {
        super(world, d, e, f, g, h, i, c_9875924);
        this.gravity = 0.5F;
    }

    @Override
    public void tick() {
        super.tick();
        this.velocityY = this.velocityY - (0.004 + 0.04 * this.gravity);
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_1005049;

        public Factory(C_9201077 c_9201077) {
            this.f_1005049 = c_9201077.register(Lists.reverse(C_3535095.f_7857434));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new SpitParticle(world, d, e, f, g, h, i, this.f_1005049);
        }
    }
}

