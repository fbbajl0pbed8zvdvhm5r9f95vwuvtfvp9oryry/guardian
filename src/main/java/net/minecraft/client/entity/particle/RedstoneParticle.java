package net.minecraft.client.entity.particle;

import com.google.common.collect.Lists;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.DustParticleOptions;
import net.minecraft.unmapped.C_27478844;
import net.minecraft.unmapped.C_36462708;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.unmapped.C_82176092;
import net.minecraft.unmapped.C_89347655;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class RedstoneParticle extends C_36462708 {
    private final C_89347655 f_72877006;

    private RedstoneParticle(
        World world, double d, double e, double f, double g, double h, double i, DustParticleOptions dustParticleOptions, C_89347655 c_89347655
    ) {
        super(world, d, e, f, g, h, i);
        this.f_72877006 = c_89347655;
        this.velocityX *= 0.1F;
        this.velocityY *= 0.1F;
        this.velocityZ *= 0.1F;
        float j = (float)Math.random() * 0.4F + 0.6F;
        this.red = ((float)(Math.random() * 0.2F) + 0.8F) * dustParticleOptions.getRed() * j;
        this.green = ((float)(Math.random() * 0.2F) + 0.8F) * dustParticleOptions.getGreen() * j;
        this.blue = ((float)(Math.random() * 0.2F) + 0.8F) * dustParticleOptions.getBlue() * j;
        this.f_76916121 = this.f_76916121 * (0.75F * dustParticleOptions.getScale());
        int k = (int)(8.0 / (Math.random() * 0.8 + 0.2));
        this.lifetime = (int)Math.max(k * dustParticleOptions.getScale(), 1.0F);
        this.m_74392424(c_89347655);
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
            this.m_74392424(this.f_72877006);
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
    public static class Factory implements ParticleFactory<DustParticleOptions> {
        private final C_89347655 f_75130261;

        public Factory(C_82176092 c_82176092) {
            this.f_75130261 = c_82176092.m_25969236(Lists.reverse(C_27478844.f_43546992));
        }

        public Particle create(DustParticleOptions dustParticleOptions, World world, double d, double e, double f, double g, double h, double i) {
            return new RedstoneParticle(world, d, e, f, g, h, i, dustParticleOptions, this.f_75130261);
        }
    }
}

