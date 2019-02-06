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
public class TotemParticle extends AnimatedParticle {
    private TotemParticle(World world, double d, double e, double f, double g, double h, double i, C_89347655 c_89347655) {
        super(world, d, e, f, c_89347655, -0.05F);
        this.velocityX = g;
        this.velocityY = h;
        this.velocityZ = i;
        this.f_76916121 *= 0.75F;
        this.lifetime = 60 + this.random.nextInt(12);
        this.m_74392424(c_89347655);
        if (this.random.nextInt(4) == 0) {
            this.setColor(0.6F + this.random.nextFloat() * 0.2F, 0.6F + this.random.nextFloat() * 0.3F, this.random.nextFloat() * 0.2F);
        } else {
            this.setColor(0.1F + this.random.nextFloat() * 0.2F, 0.4F + this.random.nextFloat() * 0.3F, this.random.nextFloat() * 0.2F);
        }

        this.setFriction(0.6F);
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_08657666;

        public Factory(C_82176092 c_82176092) {
            this.f_08657666 = c_82176092.m_25969236(Lists.reverse(C_27478844.f_12288505));
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new TotemParticle(world, d, e, f, g, h, i, this.f_08657666);
        }
    }
}

