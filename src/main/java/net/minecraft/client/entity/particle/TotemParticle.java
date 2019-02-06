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
public class TotemParticle extends AnimatedParticle {
    private TotemParticle(World world, double d, double e, double f, double g, double h, double i, C_9875924 c_9875924) {
        super(world, d, e, f, c_9875924, -0.05F);
        this.velocityX = g;
        this.velocityY = h;
        this.velocityZ = i;
        this.f_2472743 *= 0.75F;
        this.lifetime = 60 + this.random.nextInt(12);
        this.m_2443314(c_9875924);
        if (this.random.nextInt(4) == 0) {
            this.setColor(0.6F + this.random.nextFloat() * 0.2F, 0.6F + this.random.nextFloat() * 0.3F, this.random.nextFloat() * 0.2F);
        } else {
            this.setColor(0.1F + this.random.nextFloat() * 0.2F, 0.4F + this.random.nextFloat() * 0.3F, this.random.nextFloat() * 0.2F);
        }

        this.setFriction(0.6F);
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_0864380;

        public Factory(C_9201077 c_9201077) {
            this.f_0864380 = c_9201077.register(Lists.reverse(C_3535095.f_9563186));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new TotemParticle(world, d, e, f, g, h, i, this.f_0864380);
        }
    }
}

