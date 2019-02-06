package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_2206606;
import net.minecraft.unmapped.C_3465323;
import net.minecraft.unmapped.C_3535095;
import net.minecraft.unmapped.C_9201077;
import net.minecraft.unmapped.C_9875924;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class CriticalHitParticle extends C_3465323 {
    private CriticalHitParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.velocityX *= 0.1F;
        this.velocityY *= 0.1F;
        this.velocityZ *= 0.1F;
        this.velocityX += g * 0.4;
        this.velocityY += h * 0.4;
        this.velocityZ += i * 0.4;
        float j = (float)(Math.random() * 0.3F + 0.6F);
        this.red = j;
        this.green = j;
        this.blue = j;
        this.f_2472743 *= 0.75F;
        this.lifetime = Math.max((int)(6.0 / (Math.random() * 0.8 + 0.6)), 1);
        this.hasPhysics = false;
        this.tick();
    }

    @Override
    public float m_9721070(float f) {
        return this.f_2472743 * MathHelper.clamp((this.age + f) / this.lifetime * 32.0F, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.green = (float)(this.green * 0.96);
            this.blue = (float)(this.blue * 0.9);
            this.velocityX *= 0.7F;
            this.velocityY *= 0.7F;
            this.velocityZ *= 0.7F;
            this.velocityY -= 0.02F;
            if (this.onGround) {
                this.velocityX *= 0.7F;
                this.velocityZ *= 0.7F;
            }
        }
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_2208636;
    }

    @Environment(EnvType.CLIENT)
    public static class DamageFactory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_3384087;

        public DamageFactory(C_9201077 c_9201077) {
            this.f_3384087 = c_9201077.m_6444482(C_3535095.f_0814309);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            CriticalHitParticle criticalHitParticle = new CriticalHitParticle(world, d, e, f, g, h + 1.0, i);
            criticalHitParticle.setLifetime(20);
            criticalHitParticle.m_2412347(this.f_3384087);
            return criticalHitParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_5143798;

        public Factory(C_9201077 c_9201077) {
            this.f_5143798 = c_9201077.m_6444482(C_3535095.f_7890856);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            CriticalHitParticle criticalHitParticle = new CriticalHitParticle(world, d, e, f, g, h, i);
            criticalHitParticle.m_2412347(this.f_5143798);
            return criticalHitParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class MagicFactory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_8637765;

        public MagicFactory(C_9201077 c_9201077) {
            this.f_8637765 = c_9201077.m_6444482(C_3535095.f_9979254);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            CriticalHitParticle criticalHitParticle = new CriticalHitParticle(world, d, e, f, g, h, i);
            criticalHitParticle.red *= 0.3F;
            criticalHitParticle.green *= 0.8F;
            criticalHitParticle.m_2412347(this.f_8637765);
            return criticalHitParticle;
        }
    }
}

