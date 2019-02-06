package net.minecraft.client.entity.particle;

import com.google.common.collect.Lists;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_2206606;
import net.minecraft.unmapped.C_3465323;
import net.minecraft.unmapped.C_3535095;
import net.minecraft.unmapped.C_9201077;
import net.minecraft.unmapped.C_9875924;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class SpellParticle extends C_3465323 {
    private static final Random RANDOM = new Random();
    private final C_9875924 f_3145529;

    private SpellParticle(World world, double d, double e, double f, double g, double h, double i, C_9875924 c_9875924) {
        super(world, d, e, f, 0.5 - RANDOM.nextDouble(), h, 0.5 - RANDOM.nextDouble());
        this.f_3145529 = c_9875924;
        this.velocityY *= 0.2F;
        if (g == 0.0 && i == 0.0) {
            this.velocityX *= 0.1F;
            this.velocityZ *= 0.1F;
        }

        this.f_2472743 *= 0.75F;
        this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.2));
        this.hasPhysics = false;
        this.m_2443314(c_9875924);
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_0247475;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.m_2443314(this.f_3145529);
            this.velocityY += 0.004;
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            if (this.y == this.lastY) {
                this.velocityX *= 1.1;
                this.velocityZ *= 1.1;
            }

            this.velocityX *= 0.96F;
            this.velocityY *= 0.96F;
            this.velocityZ *= 0.96F;
            if (this.onGround) {
                this.velocityX *= 0.7F;
                this.velocityZ *= 0.7F;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class AmbientFactory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_5506511;

        public AmbientFactory(C_9201077 c_9201077) {
            this.f_5506511 = c_9201077.register(Lists.reverse(C_3535095.f_3633638));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            Particle particle = new SpellParticle(world, d, e, f, g, h, i, this.f_5506511);
            particle.setAlpha(0.15F);
            particle.setColor((float)g, (float)h, (float)i);
            return particle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class EffectFactory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_0898323;

        public EffectFactory(C_9201077 c_9201077) {
            this.f_0898323 = c_9201077.register(Lists.reverse(C_3535095.f_3633638));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            Particle particle = new SpellParticle(world, d, e, f, g, h, i, this.f_0898323);
            particle.setColor((float)g, (float)h, (float)i);
            return particle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_3705344;

        public Factory(C_9201077 c_9201077) {
            this.f_3705344 = c_9201077.register(Lists.reverse(C_3535095.f_3633638));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new SpellParticle(world, d, e, f, g, h, i, this.f_3705344);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class InstantEffectFactory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_6807875;

        public InstantEffectFactory(C_9201077 c_9201077) {
            this.f_6807875 = c_9201077.register(Lists.reverse(C_3535095.f_6319227));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new SpellParticle(world, d, e, f, g, h, i, this.f_6807875);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class WitchFactory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_3478426;

        public WitchFactory(C_9201077 c_9201077) {
            this.f_3478426 = c_9201077.register(Lists.reverse(C_3535095.f_6319227));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            SpellParticle spellParticle = new SpellParticle(world, d, e, f, g, h, i, this.f_3478426);
            float j = world.random.nextFloat() * 0.5F + 0.35F;
            spellParticle.setColor(1.0F * j, 0.0F * j, 1.0F * j);
            return spellParticle;
        }
    }
}

