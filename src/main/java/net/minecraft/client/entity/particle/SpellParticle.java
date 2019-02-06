package net.minecraft.client.entity.particle;

import com.google.common.collect.Lists;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_27478844;
import net.minecraft.unmapped.C_36462708;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.unmapped.C_82176092;
import net.minecraft.unmapped.C_89347655;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class SpellParticle extends C_36462708 {
    private static final Random RANDOM = new Random();
    private final C_89347655 f_22756382;

    private SpellParticle(World world, double d, double e, double f, double g, double h, double i, C_89347655 c_89347655) {
        super(world, d, e, f, 0.5 - RANDOM.nextDouble(), h, 0.5 - RANDOM.nextDouble());
        this.f_22756382 = c_89347655;
        this.velocityY *= 0.2F;
        if (g == 0.0 && i == 0.0) {
            this.velocityX *= 0.1F;
            this.velocityZ *= 0.1F;
        }

        this.f_76916121 *= 0.75F;
        this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.2));
        this.hasPhysics = false;
        this.m_74392424(c_89347655);
    }

    @Override
    public C_47379217 m_14529142() {
        return C_47379217.f_98102352;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.m_74392424(this.f_22756382);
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
        private final C_89347655 f_14332739;

        public AmbientFactory(C_82176092 c_82176092) {
            this.f_14332739 = c_82176092.m_25969236(Lists.reverse(C_27478844.f_23999170));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            Particle particle = new SpellParticle(world, d, e, f, g, h, i, this.f_14332739);
            particle.setAlpha(0.15F);
            particle.setColor((float)g, (float)h, (float)i);
            return particle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class EffectFactory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_51167745;

        public EffectFactory(C_82176092 c_82176092) {
            this.f_51167745 = c_82176092.m_25969236(Lists.reverse(C_27478844.f_23999170));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            Particle particle = new SpellParticle(world, d, e, f, g, h, i, this.f_51167745);
            particle.setColor((float)g, (float)h, (float)i);
            return particle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_59252388;

        public Factory(C_82176092 c_82176092) {
            this.f_59252388 = c_82176092.m_25969236(Lists.reverse(C_27478844.f_23999170));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new SpellParticle(world, d, e, f, g, h, i, this.f_59252388);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class InstantEffectFactory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_26009752;

        public InstantEffectFactory(C_82176092 c_82176092) {
            this.f_26009752 = c_82176092.m_25969236(Lists.reverse(C_27478844.f_50022924));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new SpellParticle(world, d, e, f, g, h, i, this.f_26009752);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class WitchFactory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_51118635;

        public WitchFactory(C_82176092 c_82176092) {
            this.f_51118635 = c_82176092.m_25969236(Lists.reverse(C_27478844.f_50022924));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            SpellParticle spellParticle = new SpellParticle(world, d, e, f, g, h, i, this.f_51118635);
            float j = world.random.nextFloat() * 0.5F + 0.35F;
            spellParticle.setColor(1.0F * j, 0.0F * j, 1.0F * j);
            return spellParticle;
        }
    }
}

