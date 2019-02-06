package net.minecraft.client.entity.particle;

import com.google.common.collect.Lists;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.DustParticleOptions;
import net.minecraft.unmapped.C_2206606;
import net.minecraft.unmapped.C_3465323;
import net.minecraft.unmapped.C_3535095;
import net.minecraft.unmapped.C_9201077;
import net.minecraft.unmapped.C_9875924;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class RedstoneParticle extends C_3465323 {
    private final C_9875924 f_4488065;

    private RedstoneParticle(
        World world, double d, double e, double f, double g, double h, double i, DustParticleOptions dustParticleOptions, C_9875924 c_9875924
    ) {
        super(world, d, e, f, g, h, i);
        this.f_4488065 = c_9875924;
        this.velocityX *= 0.1F;
        this.velocityY *= 0.1F;
        this.velocityZ *= 0.1F;
        float j = (float)Math.random() * 0.4F + 0.6F;
        this.red = ((float)(Math.random() * 0.2F) + 0.8F) * dustParticleOptions.getRed() * j;
        this.green = ((float)(Math.random() * 0.2F) + 0.8F) * dustParticleOptions.getGreen() * j;
        this.blue = ((float)(Math.random() * 0.2F) + 0.8F) * dustParticleOptions.getBlue() * j;
        this.f_2472743 = this.f_2472743 * (0.75F * dustParticleOptions.getScale());
        int k = (int)(8.0 / (Math.random() * 0.8 + 0.2));
        this.lifetime = (int)Math.max(k * dustParticleOptions.getScale(), 1.0F);
        this.m_2443314(c_9875924);
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_2208636;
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
            this.m_2443314(this.f_4488065);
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
        private final C_9875924 f_6433105;

        public Factory(C_9201077 c_9201077) {
            this.f_6433105 = c_9201077.register(Lists.reverse(C_3535095.f_7857434));
        }

        public Particle create(DustParticleOptions dustParticleOptions, World world, double d, double e, double f, double g, double h, double i) {
            return new RedstoneParticle(world, d, e, f, g, h, i, dustParticleOptions, this.f_6433105);
        }
    }
}

