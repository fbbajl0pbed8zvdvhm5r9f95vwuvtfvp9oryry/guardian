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
public class EmotionParticle extends C_36462708 {
    private EmotionParticle(World world, double d, double e, double f) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.velocityX *= 0.01F;
        this.velocityY *= 0.01F;
        this.velocityZ *= 0.01F;
        this.velocityY += 0.1;
        this.f_76916121 *= 1.5F;
        this.lifetime = 16;
        this.hasPhysics = false;
    }

    @Override
    public C_47379217 m_14529142() {
        return C_47379217.f_61215766;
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
            if (this.y == this.lastY) {
                this.velocityX *= 1.1;
                this.velocityZ *= 1.1;
            }

            this.velocityX *= 0.86F;
            this.velocityY *= 0.86F;
            this.velocityZ *= 0.86F;
            if (this.onGround) {
                this.velocityX *= 0.7F;
                this.velocityZ *= 0.7F;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class AngryFactory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_92728502;

        public AngryFactory(C_82176092 c_82176092) {
            this.f_92728502 = c_82176092.m_49994395(C_27478844.f_73931051);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            EmotionParticle emotionParticle = new EmotionParticle(world, d, e + 0.5, f);
            emotionParticle.m_63049113(this.f_92728502);
            emotionParticle.setColor(1.0F, 1.0F, 1.0F);
            return emotionParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_67790677;

        public Factory(C_82176092 c_82176092) {
            this.f_67790677 = c_82176092.m_49994395(C_27478844.f_84926184);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            EmotionParticle emotionParticle = new EmotionParticle(world, d, e, f);
            emotionParticle.m_63049113(this.f_67790677);
            return emotionParticle;
        }
    }
}

