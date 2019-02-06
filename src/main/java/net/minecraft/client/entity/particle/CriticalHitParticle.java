package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_27478844;
import net.minecraft.unmapped.C_36462708;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.unmapped.C_82176092;
import net.minecraft.unmapped.C_89347655;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class CriticalHitParticle extends C_36462708 {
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
        this.f_76916121 *= 0.75F;
        this.lifetime = Math.max((int)(6.0 / (Math.random() * 0.8 + 0.6)), 1);
        this.hasPhysics = false;
        this.tick();
    }

    @Override
    public float m_30958363(float f) {
        return this.f_76916121 * MathHelper.clamp((this.age + f) / this.lifetime * 32.0F, 0.0F, 1.0F);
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
    public C_47379217 m_14529142() {
        return C_47379217.f_61215766;
    }

    @Environment(EnvType.CLIENT)
    public static class DamageFactory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_25844764;

        public DamageFactory(C_82176092 c_82176092) {
            this.f_25844764 = c_82176092.m_49994395(C_27478844.f_62736454);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            CriticalHitParticle criticalHitParticle = new CriticalHitParticle(world, d, e, f, g, h + 1.0, i);
            criticalHitParticle.setLifetime(20);
            criticalHitParticle.m_63049113(this.f_25844764);
            return criticalHitParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_18618730;

        public Factory(C_82176092 c_82176092) {
            this.f_18618730 = c_82176092.m_49994395(C_27478844.f_34631520);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            CriticalHitParticle criticalHitParticle = new CriticalHitParticle(world, d, e, f, g, h, i);
            criticalHitParticle.m_63049113(this.f_18618730);
            return criticalHitParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class MagicFactory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_97634136;

        public MagicFactory(C_82176092 c_82176092) {
            this.f_97634136 = c_82176092.m_49994395(C_27478844.f_45673896);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            CriticalHitParticle criticalHitParticle = new CriticalHitParticle(world, d, e, f, g, h, i);
            criticalHitParticle.red *= 0.3F;
            criticalHitParticle.green *= 0.8F;
            criticalHitParticle.m_63049113(this.f_97634136);
            return criticalHitParticle;
        }
    }
}

