package net.minecraft.client.entity.particle;

import com.google.common.collect.Lists;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_27478844;
import net.minecraft.unmapped.C_82176092;
import net.minecraft.unmapped.C_89347655;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class SpitParticle extends ExplosionParticle {
    private SpitParticle(World world, double d, double e, double f, double g, double h, double i, C_89347655 c_89347655) {
        super(world, d, e, f, g, h, i, c_89347655);
        this.gravity = 0.5F;
    }

    @Override
    public void tick() {
        super.tick();
        this.velocityY = this.velocityY - (0.004 + 0.04 * this.gravity);
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_19639532;

        public Factory(C_82176092 c_82176092) {
            this.f_19639532 = c_82176092.m_25969236(Lists.reverse(C_27478844.f_43546992));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new SpitParticle(world, d, e, f, g, h, i, this.f_19639532);
        }
    }
}

