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
public class DragonBreathParticle extends C_3465323 {
    private boolean onGround;
    private final C_9875924 f_7066322;

    private DragonBreathParticle(World world, double d, double e, double f, double g, double h, double i, C_9875924 c_9875924) {
        super(world, d, e, f);
        this.velocityX = g;
        this.velocityY = h;
        this.velocityZ = i;
        this.red = MathHelper.nextFloat(this.random, 0.7176471F, 0.8745098F);
        this.green = MathHelper.nextFloat(this.random, 0.0F, 0.0F);
        this.blue = MathHelper.nextFloat(this.random, 0.8235294F, 0.9764706F);
        this.f_2472743 *= 0.75F;
        this.lifetime = (int)(20.0 / (this.random.nextFloat() * 0.8 + 0.2));
        this.onGround = false;
        this.hasPhysics = false;
        this.f_7066322 = c_9875924;
        this.m_2443314(c_9875924);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.m_2443314(this.f_7066322);
            if (this.onGround) {
                this.velocityY = 0.0;
                this.onGround = true;
            }

            if (this.onGround) {
                this.velocityY += 0.002;
            }

            this.move(this.velocityX, this.velocityY, this.velocityZ);
            if (this.y == this.lastY) {
                this.velocityX *= 1.1;
                this.velocityZ *= 1.1;
            }

            this.velocityX *= 0.96F;
            this.velocityZ *= 0.96F;
            if (this.onGround) {
                this.velocityY *= 0.96F;
            }
        }
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_2208636;
    }

    @Override
    public float m_9721070(float f) {
        return this.f_2472743 * MathHelper.clamp((this.age + f) / this.lifetime * 32.0F, 0.0F, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_2684421;

        public Factory(C_9201077 c_9201077) {
            this.f_2684421 = c_9201077.register(C_3535095.f_6762193);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new DragonBreathParticle(world, d, e, f, g, h, i, this.f_2684421);
        }
    }
}

